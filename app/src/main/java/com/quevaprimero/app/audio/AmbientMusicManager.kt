package com.quevaprimero.app.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.random.Random

data class AmbientMusicState(
    val downloadedIds: Set<String> = emptySet(),
    val downloadingId: String? = null,
    val downloadProgress: Float = 0f,
    val downloadingCategory: MusicCategory? = null,
    val localTracks: List<LocalAudioTrack> = emptyList(),
    val currentTrackId: String? = null,
    val currentTrackTitle: String? = null,
    val currentTrackArtist: String? = null,
    val currentTrackIsLocal: Boolean = false,
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val volume: Float = 0.35f,
    val playbackMode: MusicPlaybackMode = MusicPlaybackMode.PLAYLIST,
    val isDuckedForTts: Boolean = false,
    val cacheSizeKb: Long = 0L,
    val lastError: String? = null
)

class AmbientMusicManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val musicDir = File(context.filesDir, "ambient_music").apply { mkdirs() }
    private val localTracksFile = File(musicDir, "local_tracks.json")
    private val prefs = context.getSharedPreferences("qvp_ambient_music", Context.MODE_PRIVATE)

    private var mediaPlayer: MediaPlayer? = null
    private var currentVolume: Float = prefs.getFloat("volume", 0.35f).coerceIn(0.05f, 1.0f)
    private var isDucked: Boolean = false

    private val _state = MutableStateFlow(
        AmbientMusicState(
            volume = currentVolume,
            playbackMode = MusicPlaybackMode.fromKey(prefs.getString("playback_mode", null))
        )
    )
    val state: StateFlow<AmbientMusicState> = _state.asStateFlow()

    init {
        refreshLocalAndCacheState()
    }

    private fun trackFile(track: CatalogTrack): File =
        File(musicDir, "${track.id}.${track.fileExtension}")

    fun isTrackDownloaded(trackId: String): Boolean {
        val t = AmbientMusicCatalog.byId[trackId] ?: return false
        val f = trackFile(t)
        return f.exists() && f.length() > 10_000L
    }

    private fun loadSavedLocalTracks(): List<LocalAudioTrack> {
        if (!localTracksFile.exists()) return emptyList()
        return runCatching {
            json.decodeFromString<List<LocalAudioTrack>>(localTracksFile.readText(Charsets.UTF_8))
        }.getOrDefault(emptyList())
    }

    private fun saveLocalTracks(list: List<LocalAudioTrack>) {
        runCatching {
            localTracksFile.writeText(json.encodeToString(list), Charsets.UTF_8)
        }
    }

    fun refreshLocalAndCacheState() {
        val downloaded = AmbientMusicCatalog.tracks
            .filter { isTrackDownloaded(it.id) }
            .map { it.id }
            .toSet()
        val totalBytes = musicDir.listFiles()
            ?.filter { it.isFile && it.name != localTracksFile.name && !it.name.endsWith(".tmp") }
            ?.sumOf { it.length() } ?: 0L
        val locals = loadSavedLocalTracks()
        _state.value = _state.value.copy(
            downloadedIds = downloaded,
            localTracks = locals,
            cacheSizeKb = totalBytes / 1024L
        )
    }

    suspend fun downloadTrack(trackId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val track = AmbientMusicCatalog.byId[trackId]
            ?: return@withContext Result.failure(IllegalArgumentException("Pista desconocida"))
        if (isTrackDownloaded(trackId)) {
            return@withContext Result.success(Unit)
        }

        _state.value = _state.value.copy(
            downloadingId = trackId,
            downloadProgress = 0f,
            lastError = null
        )

        val target = trackFile(track)
        val tmp = File(musicDir, "${track.id}.tmp")
        val urls = AmbientMusicCatalog.buildWikimediaUrls(track.wikimediaFileName)
        var lastException: Exception? = null

        for (rawUrl in urls) {
            try {
                downloadWithRedirects(rawUrl, tmp) { progress ->
                    _state.value = _state.value.copy(downloadProgress = progress)
                }
                if (tmp.exists() && tmp.length() > 10_000L) {
                    if (target.exists()) target.delete()
                    tmp.renameTo(target)
                    refreshLocalAndCacheState()
                    _state.value = _state.value.copy(
                        downloadingId = null,
                        downloadProgress = 0f,
                        lastError = null
                    )
                    return@withContext Result.success(Unit)
                }
            } catch (e: Exception) {
                lastException = e
                tmp.delete()
            }
        }

        _state.value = _state.value.copy(
            downloadingId = null,
            downloadProgress = 0f,
            lastError = "No se pudo descargar '${track.title}'. Revisa tu conexión."
        )
        Result.failure(lastException ?: IllegalStateException("Error al descargar pista"))
    }

    suspend fun downloadCategory(category: MusicCategory): Result<Int> = withContext(Dispatchers.IO) {
        val list = AmbientMusicCatalog.tracksForCategory(category)
        val missing = list.filter { !isTrackDownloaded(it.id) }
        if (missing.isEmpty()) return@withContext Result.success(0)

        _state.value = _state.value.copy(downloadingCategory = category, lastError = null)
        var count = 0
        for (t in missing) {
            val res = downloadTrack(t.id)
            if (res.isSuccess) count++
        }
        _state.value = _state.value.copy(downloadingCategory = null)
        if (count > 0) Result.success(count)
        else Result.failure(IllegalStateException("Sin conexión para descargar pistas"))
    }

    fun removeDownloadedTrack(trackId: String) {
        val track = AmbientMusicCatalog.byId[trackId] ?: return
        if (_state.value.currentTrackId == trackId && !_state.value.currentTrackIsLocal) {
            stop()
        }
        trackFile(track).delete()
        refreshLocalAndCacheState()
    }

    fun clearDownloadedCache() {
        if (!_state.value.currentTrackIsLocal) stop()
        AmbientMusicCatalog.tracks.forEach { trackFile(it).delete() }
        refreshLocalAndCacheState()
    }

    suspend fun importLocalAudioUris(uris: List<Uri>): Int = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext 0
        val existing = loadSavedLocalTracks().toMutableList()
        val existingUris = existing.map { it.uriString }.toMutableSet()
        var added = 0

        for (uri in uris) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val uriStr = uri.toString()
            if (uriStr in existingUris) continue
            val displayName = resolveDisplayName(uri) ?: "Canción ${existing.size + 1}"
            val cleanTitle = stripAudioExtension(displayName)
            existing.add(
                LocalAudioTrack(
                    id = "local_${UUID.randomUUID().toString().take(8)}",
                    title = cleanTitle,
                    uriString = uriStr,
                    folderName = "Tu teléfono"
                )
            )
            existingUris.add(uriStr)
            added++
        }

        if (added > 0) {
            saveLocalTracks(existing)
            refreshLocalAndCacheState()
        }
        added
    }

    suspend fun importLocalFolder(treeUri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
            ?: return@withContext 0
        val folderDisplayName = rootDocId.substringAfterLast(':').substringAfterLast('/').ifBlank { "Carpeta" }

        val existing = loadSavedLocalTracks().toMutableList()
        val existingUris = existing.map { it.uriString }.toMutableSet()
        var added = 0
        val maxImport = 500

        fun scanDir(parentDocId: String, depth: Int) {
            if (depth > 4 || added >= maxImport) return
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            )
            runCatching {
                context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    while (cursor.moveToNext() && added < maxImport) {
                        val docId = if (idCol >= 0) cursor.getString(idCol) else continue
                        val name = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else ""
                        val mime = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else ""

                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            scanDir(docId, depth + 1)
                        } else if (isSupportedAudioFile(name, mime)) {
                            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                            val uriStr = docUri.toString()
                            if (uriStr !in existingUris) {
                                existing.add(
                                    LocalAudioTrack(
                                        id = "local_${UUID.randomUUID().toString().take(8)}",
                                        title = stripAudioExtension(name.ifBlank { "Audio" }),
                                        uriString = uriStr,
                                        folderName = folderDisplayName
                                    )
                                )
                                existingUris.add(uriStr)
                                added++
                            }
                        }
                    }
                }
            }
        }

        scanDir(rootDocId, 0)
        if (added > 0) {
            saveLocalTracks(existing)
            refreshLocalAndCacheState()
        }
        added
    }

    fun removeLocalTrack(trackId: String) {
        if (_state.value.currentTrackId == trackId && _state.value.currentTrackIsLocal) {
            stop()
        }
        val updated = loadSavedLocalTracks().filterNot { it.id == trackId }
        saveLocalTracks(updated)
        refreshLocalAndCacheState()
    }

    fun clearLocalTracks() {
        if (_state.value.currentTrackIsLocal) stop()
        saveLocalTracks(emptyList())
        refreshLocalAndCacheState()
    }

    fun playCatalogTrack(trackId: String) {
        val track = AmbientMusicCatalog.byId[trackId] ?: return
        scope.launch {
            if (!isTrackDownloaded(trackId)) {
                val res = downloadTrack(trackId)
                if (res.isFailure) return@launch
            }
            val file = trackFile(track)
            if (!file.exists()) return@launch
            startMediaPlayer(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                isLocal = false,
                filePath = file.absolutePath,
                contentUri = null
            )
        }
    }

    fun playLocalTrack(trackId: String) {
        val local = _state.value.localTracks.firstOrNull { it.id == trackId } ?: return
        scope.launch {
            startMediaPlayer(
                trackId = local.id,
                title = local.title,
                artist = local.folderName,
                isLocal = true,
                filePath = null,
                contentUri = Uri.parse(local.uriString)
            )
        }
    }

    fun playAllLocalTracks() {
        val first = _state.value.localTracks.firstOrNull() ?: return
        playLocalTrack(first.id)
    }

    private suspend fun startMediaPlayer(
        trackId: String,
        title: String,
        artist: String,
        isLocal: Boolean,
        filePath: String?,
        contentUri: Uri?
    ) {
        _state.value = _state.value.copy(
            currentTrackId = trackId,
            currentTrackTitle = title,
            currentTrackArtist = artist,
            currentTrackIsLocal = isLocal,
            isPreparing = true,
            lastError = null
        )

        val preparedPlayer = withContext(Dispatchers.IO) {
            releasePlayerInternal()
            runCatching {
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    if (filePath != null) {
                        setDataSource(filePath)
                    } else if (contentUri != null) {
                        setDataSource(context, contentUri)
                    }
                    isLooping = (_state.value.playbackMode == MusicPlaybackMode.REPEAT_ONE)
                    prepare()
                }
            }
        }

        preparedPlayer.onSuccess { mp ->
            mediaPlayer = mp
            applyEffectiveVolume()
            mp.setOnCompletionListener {
                handleTrackCompleted()
            }
            mp.setOnErrorListener { _, _, _ ->
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isPreparing = false,
                    lastError = "No se pudo reproducir '$title'"
                )
                true
            }
            mp.start()
            _state.value = _state.value.copy(
                isPlaying = true,
                isPreparing = false,
                lastError = null
            )
        }.onFailure {
            _state.value = _state.value.copy(
                isPlaying = false,
                isPreparing = false,
                lastError = "No se pudo abrir '$title' (verifica que el archivo siga disponible)"
            )
        }
    }

    private fun handleTrackCompleted() {
        val st = _state.value
        if (st.playbackMode == MusicPlaybackMode.REPEAT_ONE) {
            runCatching {
                mediaPlayer?.seekTo(0)
                mediaPlayer?.start()
            }
        } else {
            playNext()
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) {
                    mp.pause()
                    _state.value = _state.value.copy(isPlaying = false)
                } else {
                    applyEffectiveVolume()
                    mp.start()
                    _state.value = _state.value.copy(isPlaying = true)
                }
            }
            return
        }
        // Nothing active yet: play first downloaded catalog track or first local track
        val firstDownloaded = _state.value.downloadedIds.firstOrNull()
        val firstLocal = _state.value.localTracks.firstOrNull()
        when {
            firstDownloaded != null -> playCatalogTrack(firstDownloaded)
            firstLocal != null -> playLocalTrack(firstLocal.id)
        }
    }

    private fun buildCurrentQueue(): List<Pair<String, Boolean>> {
        val st = _state.value
        val downloadedQueue = AmbientMusicCatalog.tracks
            .filter { it.id in st.downloadedIds }
            .map { it.id to false }
        val localQueue = st.localTracks.map { it.id to true }
        return if (st.currentTrackIsLocal && localQueue.isNotEmpty()) {
            localQueue
        } else if (!st.currentTrackIsLocal && downloadedQueue.isNotEmpty()) {
            downloadedQueue
        } else {
            downloadedQueue + localQueue
        }
    }

    fun playNext() {
        val queue = buildCurrentQueue()
        if (queue.isEmpty()) {
            stop()
            return
        }
        val st = _state.value
        val nextItem = if (st.playbackMode == MusicPlaybackMode.SHUFFLE && queue.size > 1) {
            val candidates = queue.filterNot { it.first == st.currentTrackId }
            candidates[Random.nextInt(candidates.size)]
        } else {
            val idx = queue.indexOfFirst { it.first == st.currentTrackId }
            val nextIdx = if (idx < 0) 0 else (idx + 1) % queue.size
            queue[nextIdx]
        }
        if (nextItem.second) playLocalTrack(nextItem.first)
        else playCatalogTrack(nextItem.first)
    }

    fun playPrevious() {
        val queue = buildCurrentQueue()
        if (queue.isEmpty()) return
        val st = _state.value
        val idx = queue.indexOfFirst { it.first == st.currentTrackId }
        val prevIdx = if (idx <= 0) queue.lastIndex else idx - 1
        val prevItem = queue[prevIdx]
        if (prevItem.second) playLocalTrack(prevItem.first)
        else playCatalogTrack(prevItem.first)
    }

    fun stop() {
        releasePlayerInternal()
        _state.value = _state.value.copy(
            isPlaying = false,
            isPreparing = false,
            currentTrackId = null,
            currentTrackTitle = null,
            currentTrackArtist = null
        )
    }

    fun setVolume(vol: Float) {
        currentVolume = vol.coerceIn(0.05f, 1.0f)
        prefs.edit().putFloat("volume", currentVolume).apply()
        _state.value = _state.value.copy(volume = currentVolume)
        applyEffectiveVolume()
    }

    fun cyclePlaybackMode() {
        val nextMode = _state.value.playbackMode.next()
        prefs.edit().putString("playback_mode", nextMode.key).apply()
        _state.value = _state.value.copy(playbackMode = nextMode)
        runCatching {
            mediaPlayer?.isLooping = (nextMode == MusicPlaybackMode.REPEAT_ONE)
        }
    }

    /**
     * Softly lowers background music volume to 25% whenever Bible TTS reading is speaking.
     */
    fun setDucking(ducked: Boolean) {
        if (isDucked == ducked) return
        isDucked = ducked
        _state.value = _state.value.copy(isDuckedForTts = ducked)
        applyEffectiveVolume()
    }

    private fun applyEffectiveVolume() {
        val effective = if (isDucked) (currentVolume * 0.25f).coerceAtLeast(0.03f) else currentVolume
        runCatching {
            mediaPlayer?.setVolume(effective, effective)
        }
    }

    private fun releasePlayerInternal() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun shutdown() {
        releasePlayerInternal()
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    private fun downloadWithRedirects(
        startUrl: String,
        target: File,
        onProgress: (Float) -> Unit
    ) {
        var currentUrl = startUrl
        var redirects = 0
        while (redirects < 5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty(
                    "User-Agent",
                    "QueVaPrimero/1.4.0 (Android; https://github.com/Hesiquio/QueVaPrimero; hesiquiozarate@gmail.com)"
                )
            }
            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val loc = conn.getHeaderField("Location") ?: error("Redirect sin Location")
                    currentUrl = URL(URL(currentUrl), loc).toString()
                    redirects++
                    continue
                }
                if (code !in 200..299) {
                    error("HTTP $code")
                }
                val totalLen = conn.contentLengthLong
                var downloaded = 0L
                conn.inputStream.use { input ->
                    FileOutputStream(target).use { out ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            out.write(buf, 0, read)
                            downloaded += read
                            if (totalLen > 0) {
                                onProgress((downloaded.toFloat() / totalLen.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
                onProgress(1f)
                return
            } finally {
                conn.disconnect()
            }
        }
        error("Demasiadas redirecciones")
    }

    companion object {
        private val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "ogg", "oga", "opus", "wav", "flac", "aac")

        fun isSupportedAudioFile(name: String, mimeType: String): Boolean {
            if (mimeType.startsWith("audio/", ignoreCase = true)) return true
            val ext = name.substringAfterLast('.', "").lowercase()
            return ext in AUDIO_EXTENSIONS
        }

        fun stripAudioExtension(name: String): String {
            val dot = name.lastIndexOf('.')
            return if (dot > 0) name.substring(0, dot) else name
        }
    }
}
