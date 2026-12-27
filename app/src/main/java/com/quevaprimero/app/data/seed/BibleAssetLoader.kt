package com.quevaprimero.app.data.seed

import android.content.Context
import androidx.room.withTransaction
import com.quevaprimero.app.data.db.AppDatabase
import com.quevaprimero.app.data.db.VerseEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class BibleAssetPayload(
    val translation: String,
    val license: String,
    val source: String,
    val copyright: String,
    val books: List<BibleAssetBook>
)

@Serializable
data class BibleAssetBook(
    val id: String,
    val name: String,
    val order: Int = 0,
    val chapters: List<BibleAssetChapter>
)

@Serializable
data class BibleAssetChapter(
    val c: Int,
    val verses: List<BibleAssetVerse>
)

@Serializable
data class BibleAssetVerse(
    val v: Int,
    val t: String,
    val h: String? = null
)

object BibleAssetLoader {
    private const val PREFS_NAME = "qvp_seed_prefs"
    private const val KEY_VBL_TEXT_REVISION = "vbl_text_revision"
    private const val CURRENT_VBL_TEXT_REVISION = 2
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Safely seeds or refreshes all 66 books (31,086 VBL verses) into Room + FTS4.
     * Revision 2 updates verse texts cleanly from official eBible USFM (fixing missing spaces
     * around stripped footnotes) without touching user highlights, notes, reflections,
     * reading progress, studies, or medals.
     */
    suspend fun ensureSeeded(context: Context, db: AppDatabase) = withContext(Dispatchers.IO) {
        val dao = db.verseDao()
        val seedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedRevision = seedPrefs.getInt(KEY_VBL_TEXT_REVISION, 1)
        val existingCount = dao.count()
        if (existingCount >= 30000 && savedRevision >= CURRENT_VBL_TEXT_REVISION) {
            return@withContext
        }

        val rawJson = context.assets.open("vbl_bible.json").bufferedReader().use { it.readText() }
        val payload = json.decodeFromString<BibleAssetPayload>(rawJson)

        val entities = ArrayList<VerseEntity>(31200)
        for (book in payload.books) {
            for (ch in book.chapters) {
                for (verse in ch.verses) {
                    entities.add(
                        VerseEntity(
                            bookId = book.id,
                            bookName = book.name,
                            chapter = ch.c,
                            verse = verse.v,
                            text = verse.t,
                            heading = verse.h
                        )
                    )
                }
            }
        }

        db.withTransaction {
            entities.chunked(2500).forEach { batch ->
                // REPLACE refreshes verse text + FTS4 index while keeping all user tables untouched
                dao.insertAll(batch)
            }
        }
        seedPrefs.edit().putInt(KEY_VBL_TEXT_REVISION, CURRENT_VBL_TEXT_REVISION).apply()
    }
}
