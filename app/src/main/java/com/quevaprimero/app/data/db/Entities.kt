package com.quevaprimero.app.data.db

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "verses",
    indices = [
        Index(value = ["bookId", "chapter", "verse"], unique = true),
        Index(value = ["bookId", "chapter"])
    ]
)
data class VerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookId: String,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val heading: String? = null
) {
    val verseKey: String get() = "$bookId:$chapter:$verse"
}

@Fts4(contentEntity = VerseEntity::class)
@Entity(tableName = "verses_fts")
data class VerseFtsEntity(
    val bookName: String,
    val text: String
)

enum class HighlightColor(
    val key: String,
    val label: String,
    val meaning: String,
    val lightBgHex: Long,
    val darkBgHex: Long,
    val swatchHex: Long
) {
    YELLOW(
        key = "YELLOW",
        label = "Promesa o verdad",
        meaning = "Promesas de Dios y verdades clave",
        lightBgHex = 0xFFFFF3B0,
        darkBgHex = 0xFF4A4218,
        swatchHex = 0xFFE9C46A
    ),
    BLUE(
        key = "BLUE",
        label = "Quién es Jesús",
        meaning = "Identidad, carácter y 'Yo Soy' de Jesús",
        lightBgHex = 0xFFD8EEFE,
        darkBgHex = 0xFF1A3A4F,
        swatchHex = 0xFF4EA8DE
    ),
    GREEN(
        key = "GREEN",
        label = "Aplicación práctica",
        meaning = "Pasos concretos para vivir hoy",
        lightBgHex = 0xFFD8F3DC,
        darkBgHex = 0xFF1E4028,
        swatchHex = 0xFF52B788
    ),
    PINK(
        key = "PINK",
        label = "Amor y gracia",
        meaning = "Amor de Dios, gracia y mandamientos",
        lightBgHex = 0xFFFFDDE6,
        darkBgHex = 0xFF4D2332,
        swatchHex = 0xFFE56B8D
    );

    companion object {
        fun fromKey(key: String): HighlightColor =
            entries.firstOrNull { it.key == key } ?: YELLOW
    }
}

@Entity(tableName = "highlights")
data class HighlightEntity(
    @PrimaryKey val verseKey: String,
    val bookId: String,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val colorKey: String,
    val verseText: String,
    val createdAt: Long
)

@Entity(
    tableName = "notes",
    indices = [Index(value = ["verseKey"])]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val verseKey: String,
    val bookId: String,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "quick_thoughts")
data class QuickThoughtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: String,
    val bookName: String,
    val chapter: Int,
    val verse: Int?,
    val content: String,
    val createdAt: Long
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val unitId: String,
    val bookId: String,
    val chapter: Int,
    val unitIndex: Int,
    val completedAt: Long,
    val completedHour: Int
)

@Entity(tableName = "reflection_answers")
data class ReflectionAnswerEntity(
    @PrimaryKey val promptKey: String,
    val bookId: String,
    val chapter: Int,
    val question: String,
    val answer: String,
    val updatedAt: Long
)

@Entity(tableName = "quiz_answers")
data class QuizAnswerEntity(
    @PrimaryKey val quizKey: String,
    val bookId: String,
    val chapter: Int,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val answeredAt: Long
)

@Entity(tableName = "activity_days")
data class ActivityDayEntity(
    @PrimaryKey val epochDay: Long,
    val unitsCompleted: Int,
    val earliestHour: Int
)

@Entity(tableName = "unlocked_medals")
data class UnlockedMedalEntity(
    @PrimaryKey val medalId: String,
    val unlockedAt: Long
)

@Entity(tableName = "glossary_lookups")
data class GlossaryLookupEntity(
    @PrimaryKey val termId: String,
    val lookedUpAt: Long
)

@Entity(tableName = "studies")
data class StudyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val passageRef: String,
    val passageText: String = "",
    // Paso 1: Exégesis
    val authorAndAudience: String = "",
    val historicalContext: String = "",
    val originalWordsJson: String = "[]",
    val crossReferences: String = "",
    // Paso 2: Hermenéutica
    val centralIdea: String = "",
    val aboutGod: String = "",
    val timelessPrinciple: String = "",
    // Paso 3: Homilética
    val introduction: String = "",
    val outlinePointsJson: String = "[]",
    val application: String = "",
    val prayerCall: String = "",
    val targetMinutes: Int = 25,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

