package com.quevaprimero.app.data.seed

import android.content.Context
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
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureSeeded(context: Context, db: AppDatabase) = withContext(Dispatchers.IO) {
        val dao = db.verseDao()
        if (dao.count() >= 4800) return@withContext

        val rawJson = context.assets.open("vbl_bible.json").bufferedReader().use { it.readText() }
        val payload = json.decodeFromString<BibleAssetPayload>(rawJson)

        val entities = ArrayList<VerseEntity>(5000)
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
        dao.insertAll(entities)
    }
}
