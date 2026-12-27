package com.quevaprimero.app.data.study

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SavedOriginalWord(
    val strongs: String,
    val original: String,
    val transliteration: String,
    val parsing: String = "",
    val meaning: String = "",
    val verseRef: String = ""
)

@Serializable
data class SermonPoint(
    val title: String = "",
    val supportingVerse: String = "",
    val body: String = "",
    val illustration: String = ""
)

@Serializable
data class ShareableStudyPackage(
    val app: String = "QueVaPrimero-Study",
    val formatVersion: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val title: String,
    val passageRef: String,
    val passageText: String = "",
    val authorAndAudience: String = "",
    val historicalContext: String = "",
    val originalWords: List<SavedOriginalWord> = emptyList(),
    val crossReferences: String = "",
    val centralIdea: String = "",
    val aboutGod: String = "",
    val timelessPrinciple: String = "",
    val introduction: String = "",
    val outlinePoints: List<SermonPoint> = emptyList(),
    val application: String = "",
    val prayerCall: String = "",
    val targetMinutes: Int = 25
)

object StudyJsonCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun decodeWords(raw: String): List<SavedOriginalWord> =
        runCatching { json.decodeFromString<List<SavedOriginalWord>>(raw) }.getOrDefault(emptyList())

    fun encodeWords(words: List<SavedOriginalWord>): String =
        json.encodeToString(words)

    fun decodePoints(raw: String): List<SermonPoint> =
        runCatching { json.decodeFromString<List<SermonPoint>>(raw) }.getOrDefault(emptyList())

    fun encodePoints(points: List<SermonPoint>): String =
        json.encodeToString(points)

    fun encodeShareable(pkg: ShareableStudyPackage): String = json.encodeToString(pkg)

    fun decodeShareable(raw: String): ShareableStudyPackage = json.decodeFromString(raw)
}
