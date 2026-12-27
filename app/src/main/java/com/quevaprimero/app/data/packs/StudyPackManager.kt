package com.quevaprimero.app.data.packs

import android.content.Context
import com.quevaprimero.app.data.study.SpanishOriginalLexicon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

enum class PackCategory(val label: String) {
    SPANISH_BIBLE("Traducciones en Español (Opcionales)"),
    ORIGINAL_LANGUAGE("Textos Originales (Hebreo / Griego)"),
    EXEGESIS_DATA("Interlineal, Léxico Strong y Referencias")
}

data class StudyPackInfo(
    val id: String,
    val shortName: String,
    val title: String,
    val description: String,
    val sizeHint: String,
    val licenseNote: String,
    val category: PackCategory,
    val isReadableMainTranslation: Boolean = false
)

data class PackDownloadState(
    val installedIds: Set<String> = emptySet(),
    val downloadingId: String? = null,
    val progressFraction: Float = 0f,
    val statusText: String = "",
    val cacheSizeKb: Long = 0L
)

@Serializable
data class InterlinearWord(
    val pos: Int = 0,
    val language: String = "",
    val text: String = "",
    val transliteration: String = "",
    val parsing: String = "",
    val parsingFull: String = "",
    val strongs: String = "",
    val gloss: String = ""
)

@Serializable
data class CrossRefItem(
    val book: String = "",
    val chapter: Int = 1,
    val verse: Int = 1,
    val endVerse: Int? = null,
    val score: Int = 0
)

@Serializable
data class LexiconDetail(
    val id: String,
    val language: String = "",
    val lemma: String = "",
    val transliteration: String = "",
    val partOfSpeech: String = "",
    val gloss: String = "",
    val definition: String = "",
    val spanishMeaning: String? = null,
    val spanishNote: String? = null
)

data class VerseExegesisData(
    val bookId: String,
    val chapter: Int,
    val verse: Int,
    val originalText: String? = null,
    val originalLanguageLabel: String = "",
    val interlinearWords: List<InterlinearWord> = emptyList(),
    val crossRefs: List<CrossRefItem> = emptyList(),
    val parallelTranslations: List<Pair<String, String>> = emptyList(),
    val loadedFromOfflineCache: Boolean = false,
    val errorHint: String? = null
)

class StudyPackManager(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val packsRoot: File get() = File(context.filesDir, "packs").apply { mkdirs() }
    private val exegesisCacheDir: File get() = File(packsRoot, "exegesis_cache").apply { mkdirs() }

    private val _state = MutableStateFlow(PackDownloadState())
    val state: StateFlow<PackDownloadState> = _state.asStateFlow()

    val catalog: List<StudyPackInfo> = listOf(
        StudyPackInfo(
            id = "spa_r09",
            shortName = "RV1909",
            title = "Reina-Valera 1909",
            description = "Traducción clásica y literal de dominio público. Ideal para comparar con VBL al hacer exégesis.",
            sizeHint = "~6 MB",
            licenseNote = "Dominio público · eBible.org",
            category = PackCategory.SPANISH_BIBLE,
            isReadableMainTranslation = true
        ),
        StudyPackInfo(
            id = "spa_bes",
            shortName = "BES",
            title = "Biblia en Español Sencillo",
            description = "Lenguaje claro y accesible para comparar expresiones y preparar enseñanzas sencillas.",
            sizeHint = "~6.7 MB",
            licenseNote = "Licencia abierta · Free Use Bible API",
            category = PackCategory.SPANISH_BIBLE,
            isReadableMainTranslation = true
        ),
        StudyPackInfo(
            id = "spa_blm",
            shortName = "BLM",
            title = "Biblia Libre para el Mundo",
            description = "Traducción española fiel de dominio público (World Bible).",
            sizeHint = "~8.6 MB",
            licenseNote = "Dominio público · eBible.org",
            category = PackCategory.SPANISH_BIBLE,
            isReadableMainTranslation = true
        ),
        StudyPackInfo(
            id = "grc_sbl",
            shortName = "SBLGNT",
            title = "Griego Koiné Original (Nuevo Testamento)",
            description = "Texto crítico griego SBLGNT de todo el Nuevo Testamento para consulta 100% offline.",
            sizeHint = "~2.9 MB",
            licenseNote = "CC BY 4.0 · SBLGNT",
            category = PackCategory.ORIGINAL_LANGUAGE
        ),
        StudyPackInfo(
            id = "hbo_wlc",
            shortName = "WLC",
            title = "Hebreo Original (Antiguo Testamento)",
            description = "Códice de Leningrado (Westminster Leningrad Codex) de todo el Antiguo Testamento offline.",
            sizeHint = "~6.8 MB",
            licenseNote = "Dominio público · WLC",
            category = PackCategory.ORIGINAL_LANGUAGE
        ),
        StudyPackInfo(
            id = "exegesis_tools",
            shortName = "Strong",
            title = "Interlineal + Strong + Referencias Cruzadas",
            description = "Activa el análisis palabra por palabra (BSB Interlinear), léxico STEPBible Strong y referencias TSK con caché automático offline.",
            sizeHint = "Bajo demanda + caché",
            licenseNote = "CC BY 4.0 · STEPBible & Open Cross-Ref",
            category = PackCategory.EXEGESIS_DATA
        )
    )

    init {
        refreshInstalledState()
    }

    fun refreshInstalledState() {
        val installed = mutableSetOf<String>()
        for (p in catalog) {
            if (isPackInstalled(p.id)) installed.add(p.id)
        }
        val bytes = computeDirSize(packsRoot)
        _state.value = _state.value.copy(
            installedIds = installed,
            cacheSizeKb = bytes / 1024L
        )
    }

    fun isPackInstalled(packId: String): Boolean {
        if (packId == "spa_vbl") return true
        val dir = File(packsRoot, packId)
        return File(dir, ".ready").exists()
    }

    fun getInstalledReadableTranslations(): List<Pair<String, String>> {
        val list = mutableListOf("spa_vbl" to "Versión Biblia Libre (VBL)")
        catalog.filter { it.isReadableMainTranslation && isPackInstalled(it.id) }.forEach {
            list.add(it.id to "${it.title} (${it.shortName})")
        }
        return list
    }

    fun getTranslationShortLabel(translationId: String): String {
        if (translationId == "spa_vbl") return "VBL"
        return catalog.firstOrNull { it.id == translationId }?.shortName ?: "VBL"
    }

    suspend fun downloadPack(packId: String): Result<String> = withContext(Dispatchers.IO) {
        if (_state.value.downloadingId != null) {
            return@withContext Result.failure(IllegalStateException("Ya hay una descarga en curso"))
        }
        val pack = catalog.firstOrNull { it.id == packId }
            ?: return@withContext Result.failure(IllegalArgumentException("Paquete desconocido"))

        if (packId == "exegesis_tools") {
            val dir = File(packsRoot, packId).apply { mkdirs() }
            File(dir, ".ready").writeText("enabled")
            refreshInstalledState()
            return@withContext Result.success("Herramientas Exegéticas activadas (se guardan offline al consultar cada pasaje)")
        }

        _state.value = _state.value.copy(
            downloadingId = packId,
            progressFraction = 0.05f,
            statusText = "Descargando ${pack.title}..."
        )

        val result = runCatching {
            val url = "https://bible.helloao.org/api/$packId/complete.simple.json"
            val rawBytes = downloadBytesWithProgress(url) { frac ->
                _state.value = _state.value.copy(
                    progressFraction = (frac * 0.75f).coerceIn(0.05f, 0.75f),
                    statusText = "Descargando ${pack.shortName}... ${(frac * 100).toInt()}%"
                )
            }

            _state.value = _state.value.copy(
                progressFraction = 0.82f,
                statusText = "Indexando ${pack.shortName} para uso 100% offline..."
            )

            val rootObj = json.parseToJsonElement(rawBytes.toString(Charsets.UTF_8)).jsonObject
            val booksArray = rootObj["books"]?.jsonArray ?: error("Formato inesperado de traducción")
            val packDir = File(packsRoot, packId).apply {
                deleteRecursively()
                mkdirs()
            }

            for ((idx, bookEl) in booksArray.withIndex()) {
                val bObj = bookEl.jsonObject
                val bid = bObj["id"]?.jsonPrimitive?.content ?: continue
                val chaptersArr = bObj["chapters"]?.jsonArray ?: continue
                val bookChaptersMap = mutableMapOf<Int, Map<Int, String>>()

                for (chEl in chaptersArr) {
                    val chWrap = chEl.jsonObject
                    val chObj = chWrap["chapter"]?.jsonObject ?: continue
                    val chNum = chObj["number"]?.jsonPrimitive?.intOrNull ?: continue
                    val contentArr = chObj["content"]?.jsonArray ?: continue
                    val versesMap = mutableMapOf<Int, String>()
                    for (entryEl in contentArr) {
                        val eObj = entryEl.jsonObject
                        if (eObj["type"]?.jsonPrimitive?.content == "verse") {
                            val vNum = eObj["number"]?.jsonPrimitive?.intOrNull ?: continue
                            val text = eObj["text"]?.jsonPrimitive?.content?.trim().orEmpty()
                            if (text.isNotEmpty()) {
                                versesMap[vNum] = text
                            }
                        }
                    }
                    if (versesMap.isNotEmpty()) {
                        bookChaptersMap[chNum] = versesMap
                    }
                }
                File(packDir, "$bid.json").writeText(json.encodeToString(bookChaptersMap), Charsets.UTF_8)
                if (idx % 10 == 0) {
                    _state.value = _state.value.copy(
                        progressFraction = 0.82f + (idx.toFloat() / booksArray.size.coerceAtLeast(1)) * 0.16f
                    )
                }
            }

            File(packDir, ".ready").writeText("ok")
            "${pack.title} instalada (100% offline ✓)"
        }

        _state.value = _state.value.copy(downloadingId = null, progressFraction = 0f, statusText = "")
        refreshInstalledState()
        result
    }

    suspend fun removePack(packId: String) = withContext(Dispatchers.IO) {
        File(packsRoot, packId).deleteRecursively()
        if (packId == "exegesis_tools") {
            exegesisCacheDir.deleteRecursively()
        }
        refreshInstalledState()
    }

    /**
     * Reads a chapter from an installed optional translation pack (RV1909, BES, BLM, Greek, Hebrew).
     */
    suspend fun getChapterVersesFromPack(packId: String, bookId: String, chapter: Int): Map<Int, String> =
        withContext(Dispatchers.IO) {
            if (!isPackInstalled(packId)) return@withContext emptyMap()
            val file = File(File(packsRoot, packId), "$bookId.json")
            if (!file.exists()) return@withContext emptyMap()
            runCatching {
                val parsed = json.decodeFromString<Map<Int, Map<Int, String>>>(file.readText(Charsets.UTF_8))
                parsed[chapter].orEmpty()
            }.getOrDefault(emptyMap())
        }

    suspend fun getSingleVerseFromPack(packId: String, bookId: String, chapter: Int, verse: Int): String? {
        return getChapterVersesFromPack(packId, bookId, chapter)[verse]
    }

    /**
     * Loads complete Verse Exegesis data:
     * 1) Parallel Spanish translations (all installed optional Spanish packs)
     * 2) Original Greek NT (grc_sbl) or Hebrew OT (hbo_wlc) if installed
     * 3) Word-by-word Interlinear + Strong's + Cross-References (from local cache or HelloAO when exegesis_tools enabled)
     */
    suspend fun loadVerseExegesis(
        bookId: String,
        chapter: Int,
        verse: Int,
        isOldTestament: Boolean
    ): VerseExegesisData = withContext(Dispatchers.IO) {
        val parallels = mutableListOf<Pair<String, String>>()
        for (p in catalog.filter { it.isReadableMainTranslation && isPackInstalled(it.id) }) {
            val txt = getSingleVerseFromPack(p.id, bookId, chapter, verse)
            if (!txt.isNullOrBlank()) {
                parallels.add(p.shortName to txt)
            }
        }

        val origPackId = if (isOldTestament) "hbo_wlc" else "grc_sbl"
        val origLabel = if (isOldTestament) "Hebreo Original (WLC)" else "Griego Koiné Original (SBLGNT)"
        val originalVerseText = getSingleVerseFromPack(origPackId, bookId, chapter, verse)

        var interlinearWords = emptyList<InterlinearWord>()
        var crossRefs = emptyList<CrossRefItem>()
        var fromCache = false
        var errorHint: String? = null

        val exegesisEnabled = isPackInstalled("exegesis_tools")
        val interFile = File(exegesisCacheDir, "inter_${bookId}_$chapter.json")
        val xrefFile = File(exegesisCacheDir, "xref_${bookId}_$chapter.json")

        if (interFile.exists()) {
            fromCache = true
            interlinearWords = parseInterlinearForVerse(interFile.readText(Charsets.UTF_8), verse)
        } else if (exegesisEnabled) {
            runCatching {
                val raw = fetchString("https://bible.helloao.org/api/d/bsb-interlinear/$bookId/$chapter.json")
                interFile.writeText(raw, Charsets.UTF_8)
                interlinearWords = parseInterlinearForVerse(raw, verse)
                refreshInstalledState()
            }.onFailure {
                errorHint = "Sin conexión para descargar el interlineal de este capítulo (los capítulos ya consultados sí están disponibles offline)."
            }
        }

        if (xrefFile.exists()) {
            crossRefs = parseCrossRefsForVerse(xrefFile.readText(Charsets.UTF_8), verse)
        } else if (exegesisEnabled) {
            runCatching {
                val raw = fetchString("https://bible.helloao.org/api/d/open-cross-ref/$bookId/$chapter.json")
                xrefFile.writeText(raw, Charsets.UTF_8)
                crossRefs = parseCrossRefsForVerse(raw, verse)
                refreshInstalledState()
            }
        }

        // If original text pack wasn't downloaded separately, reconstruct original line from interlinear words!
        val fallbackOriginal = if (originalVerseText.isNullOrBlank() && interlinearWords.isNotEmpty()) {
            interlinearWords.joinToString(" ") { it.text }
        } else originalVerseText

        VerseExegesisData(
            bookId = bookId,
            chapter = chapter,
            verse = verse,
            originalText = fallbackOriginal,
            originalLanguageLabel = origLabel,
            interlinearWords = interlinearWords,
            crossRefs = crossRefs.sortedByDescending { it.score }.take(10),
            parallelTranslations = parallels,
            loadedFromOfflineCache = fromCache,
            errorHint = errorHint
        )
    }

    /**
     * Looks up a Strong's entry (e.g. G3056, H2617):
     * - Immediately enriches with our built-in 100% offline SpanishOriginalLexicon
     * - Also loads/caches full STEPBible lexicon definition on disk when online & exegesis_tools enabled
     */
    suspend fun lookupStrongsLexicon(rawCode: String): LexiconDetail = withContext(Dispatchers.IO) {
        val code = SpanishOriginalLexicon.normalizeCode(rawCode)
        val spanish = SpanishOriginalLexicon.lookup(code)
        val cacheFile = File(exegesisCacheDir, "lex_$code.json")

        var remoteObj: JsonObject? = null
        if (cacheFile.exists()) {
            remoteObj = runCatching { json.parseToJsonElement(cacheFile.readText(Charsets.UTF_8)).jsonObject }.getOrNull()
        } else if (isPackInstalled("exegesis_tools")) {
            // Try exact code (e.g. G3056) and stripped leading zeros (e.g. G746)
            val candidates = listOf(code, "${code.first()}${code.drop(1).trimStart('0').ifEmpty { "0" }}")
            for (cand in candidates.distinct()) {
                val fetched = runCatching {
                    fetchString("https://bible.helloao.org/api/d/stepbible-lexicon/lexicon/$cand.json")
                }.getOrNull()
                if (fetched != null) {
                    cacheFile.writeText(fetched, Charsets.UTF_8)
                    remoteObj = runCatching { json.parseToJsonElement(fetched).jsonObject }.getOrNull()
                    break
                }
            }
        }

        val firstSense = remoteObj?.get("entry")?.jsonObject
            ?.get("senses")?.jsonArray
            ?.firstOrNull()?.jsonObject

        LexiconDetail(
            id = code,
            language = spanish?.language ?: (firstSense?.get("language")?.jsonPrimitive?.content ?: ""),
            lemma = spanish?.original ?: (firstSense?.get("lemma")?.jsonPrimitive?.content ?: ""),
            transliteration = spanish?.transliteration ?: (firstSense?.get("transliteration")?.jsonPrimitive?.content ?: ""),
            partOfSpeech = firstSense?.get("partOfSpeech")?.jsonPrimitive?.content ?: "",
            gloss = firstSense?.get("gloss")?.jsonPrimitive?.content ?: "",
            definition = firstSense?.get("definition")?.jsonPrimitive?.content?.take(600) ?: "",
            spanishMeaning = spanish?.spanishMeaning,
            spanishNote = spanish?.theologicalNote
        )
    }

    private fun parseInterlinearForVerse(rawJson: String, targetVerse: Int): List<InterlinearWord> {
        return runCatching {
            val root = json.parseToJsonElement(rawJson).jsonObject
            val content = root["chapter"]?.jsonObject?.get("content")?.jsonArray ?: return emptyList()
            val vObj = content.firstOrNull {
                it.jsonObject["verse"]?.jsonPrimitive?.intOrNull == targetVerse
            }?.jsonObject ?: return emptyList()
            val words = vObj["words"]?.jsonArray ?: return emptyList()
            words.map { wEl ->
                val w = wEl.jsonObject
                InterlinearWord(
                    pos = w["pos"]?.jsonPrimitive?.intOrNull ?: 0,
                    language = w["language"]?.jsonPrimitive?.content ?: "",
                    text = w["text"]?.jsonPrimitive?.content ?: "",
                    transliteration = w["transliteration"]?.jsonPrimitive?.content ?: "",
                    parsing = w["parsing"]?.jsonPrimitive?.content ?: "",
                    parsingFull = w["parsingFull"]?.jsonPrimitive?.content ?: "",
                    strongs = w["strongs"]?.jsonPrimitive?.content ?: "",
                    gloss = w["gloss"]?.jsonPrimitive?.content ?: ""
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun parseCrossRefsForVerse(rawJson: String, targetVerse: Int): List<CrossRefItem> {
        return runCatching {
            val root = json.parseToJsonElement(rawJson).jsonObject
            val content = root["chapter"]?.jsonObject?.get("content")?.jsonArray ?: return emptyList()
            val vObj = content.firstOrNull {
                it.jsonObject["verse"]?.jsonPrimitive?.intOrNull == targetVerse
            }?.jsonObject ?: return emptyList()
            val refs = vObj["references"]?.jsonArray ?: return emptyList()
            refs.mapNotNull { rEl ->
                val r = rEl.jsonObject
                val book = r["book"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val ch = r["chapter"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                val v = r["verse"]?.jsonPrimitive?.intOrNull ?: return@mapNotNull null
                CrossRefItem(
                    book = book,
                    chapter = ch,
                    verse = v,
                    endVerse = r["endVerse"]?.jsonPrimitive?.intOrNull,
                    score = r["score"]?.jsonPrimitive?.intOrNull ?: 0
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun fetchString(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12000
            readTimeout = 20000
            setRequestProperty("User-Agent", "QueVaPrimero/1.2")
        }
        try {
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode}")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun downloadBytesWithProgress(urlStr: String, onProgress: (Float) -> Unit): ByteArray {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 45000
            setRequestProperty("User-Agent", "QueVaPrimero/1.2")
        }
        try {
            if (conn.responseCode !in 200..299) {
                error("Error de red HTTP ${conn.responseCode}")
            }
            val total = conn.contentLengthLong.coerceAtLeast(1L)
            val baos = ByteArrayOutputStream()
            BufferedInputStream(conn.inputStream).use { input ->
                val buffer = ByteArray(16384)
                var downloaded = 0L
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    baos.write(buffer, 0, read)
                    downloaded += read
                    if (total > 1L) {
                        onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            return baos.toByteArray()
        } finally {
            conn.disconnect()
        }
    }

    private fun computeDirSize(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }
}
