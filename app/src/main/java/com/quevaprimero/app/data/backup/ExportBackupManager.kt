package com.quevaprimero.app.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.quevaprimero.app.data.db.ActivityDayEntity
import com.quevaprimero.app.data.db.AppDatabase
import com.quevaprimero.app.data.db.GlossaryLookupEntity
import com.quevaprimero.app.data.db.HighlightColor
import com.quevaprimero.app.data.db.HighlightEntity
import com.quevaprimero.app.data.db.NoteEntity
import com.quevaprimero.app.data.db.QuickThoughtEntity
import com.quevaprimero.app.data.db.QuizAnswerEntity
import com.quevaprimero.app.data.db.ReadingProgressEntity
import com.quevaprimero.app.data.db.ReflectionAnswerEntity
import com.quevaprimero.app.data.db.StudyEntity
import com.quevaprimero.app.data.db.UnlockedMedalEntity
import com.quevaprimero.app.data.prefs.ReaderFontOption
import com.quevaprimero.app.data.prefs.ReaderThemeMode
import com.quevaprimero.app.data.prefs.UserPreferences
import com.quevaprimero.app.data.prefs.UserPreferencesRepository
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class BackupPayload(
    val app: String = "QueVaPrimero",
    val formatVersion: Int = 2,
    val exportedAt: Long = System.currentTimeMillis(),
    val preferences: BackupPrefs,
    val highlights: List<BackupHighlight>,
    val notes: List<BackupNote>,
    val quickThoughts: List<BackupQuickThought>,
    val progress: List<BackupProgress>,
    val reflections: List<BackupReflection>,
    val quizzes: List<BackupQuiz>,
    val activityDays: List<BackupActivityDay>,
    val medals: List<BackupMedal>,
    val glossaryLookups: List<BackupGlossaryLookup>,
    val studies: List<BackupStudy> = emptyList()
)

@Serializable
data class BackupStudy(
    val title: String,
    val passageRef: String,
    val passageText: String = "",
    val authorAndAudience: String = "",
    val historicalContext: String = "",
    val originalWordsJson: String = "[]",
    val crossReferences: String = "",
    val centralIdea: String = "",
    val aboutGod: String = "",
    val timelessPrinciple: String = "",
    val introduction: String = "",
    val outlinePointsJson: String = "[]",
    val application: String = "",
    val prayerCall: String = "",
    val targetMinutes: Int = 25,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

@Serializable
data class BackupPrefs(
    val onboardingCompleted: Boolean = true,
    val microBlocksEnabled: Boolean = true,
    val readerTheme: String = ReaderThemeMode.LIGHT.key,
    val kindleModeEnabled: Boolean = false,
    val tapToPaginate: Boolean = false,
    val disableAnimations: Boolean = false,
    val readerBrightness: Float = -1f,
    val immersiveReader: Boolean = false,
    val adhdFocusMode: Boolean = true,
    val fontOption: String = ReaderFontOption.LEXEND.key,
    val fontSizeSp: Float = 19f,
    val lineHeightMultiplier: Float = 1.65f,
    val calmPauseEnabled: Boolean = true,
    val weeklyGoalDays: Int = 4,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 30,
    val ttsSpeed: Float = 1.0f,
    val lastBookId: String = "1JN",
    val lastChapter: Int = 1,
    val lastUnitIndex: Int = 0,
    val lastVerseNumber: Int = 1,
    val comebackCount: Int = 0
)

@Serializable
data class BackupHighlight(
    val verseKey: String, val bookId: String, val bookName: String,
    val chapter: Int, val verse: Int, val colorKey: String,
    val verseText: String, val createdAt: Long
)

@Serializable
data class BackupNote(
    val verseKey: String, val bookId: String, val bookName: String,
    val chapter: Int, val verse: Int, val content: String,
    val createdAt: Long, val updatedAt: Long
)

@Serializable
data class BackupQuickThought(
    val bookId: String, val bookName: String, val chapter: Int,
    val verse: Int?, val content: String, val createdAt: Long
)

@Serializable
data class BackupProgress(
    val unitId: String, val bookId: String, val chapter: Int,
    val unitIndex: Int, val completedAt: Long, val completedHour: Int
)

@Serializable
data class BackupReflection(
    val promptKey: String, val bookId: String, val chapter: Int,
    val question: String, val answer: String, val updatedAt: Long
)

@Serializable
data class BackupQuiz(
    val quizKey: String, val bookId: String, val chapter: Int,
    val selectedIndex: Int, val isCorrect: Boolean, val answeredAt: Long
)

@Serializable
data class BackupActivityDay(
    val epochDay: Long, val unitsCompleted: Int, val earliestHour: Int
)

@Serializable
data class BackupMedal(val medalId: String, val unlockedAt: Long)

@Serializable
data class BackupGlossaryLookup(val termId: String, val lookedUpAt: Long)

class ExportBackupManager(
    private val context: Context,
    private val db: AppDatabase,
    private val prefsRepo: UserPreferencesRepository
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun formatDate(ts: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "MX"))
        return sdf.format(Date(ts))
    }

    suspend fun generateMarkdownReport(): String = withContext(Dispatchers.IO) {
        val dao = db.userDataDao()
        val highlights = dao.getAllHighlightsSync()
        val notes = dao.getAllNotesSync()
        val thoughts = dao.getAllQuickThoughtsSync()
        val progress = dao.getAllProgressSync()
        val reflections = dao.getAllReflectionsSync()
        val days = dao.getAllActivityDaysSync()
        val medals = dao.getUnlockedMedalsSync()

        val completedChapters = progress.map { "${it.bookId}:${it.chapter}" }.toSet()
        val sb = StringBuilder()

        sb.appendLine("# QueVaPrimero — Mi Cuaderno de Estudio")
        sb.appendLine("> *Dios antes que todo* · Plan *Empezar por Jesús* (Versión Biblia Libre - VBL)")
        sb.appendLine("> Exportado el ${formatDate(System.currentTimeMillis())}")
        sb.appendLine()
        sb.appendLine("## Resumen del Recorrido")
        sb.appendLine("- **Capítulos tocados/completados:** ${completedChapters.size} de 124")
        sb.appendLine("- **Días de lectura acumulados:** ${days.size}")
        sb.appendLine("- **Versículos resaltados:** ${highlights.size}")
        sb.appendLine("- **Notas personales:** ${notes.size}")
        sb.appendLine("- **Reflexiones guardadas:** ${reflections.size}")
        sb.appendLine("- **Pensamientos rápidos:** ${thoughts.size}")
        sb.appendLine("- **Medallas desbloqueadas:** ${medals.size} de ${StudyPlanCatalog.medals.size}")
        sb.appendLine()

        if (medals.isNotEmpty()) {
            sb.appendLine("## Medallas Desbloqueadas")
            val unlockedMap = medals.associateBy { it.medalId }
            StudyPlanCatalog.medals.forEach { def ->
                val unlocked = unlockedMap[def.id]
                if (unlocked != null) {
                    sb.appendLine("- ${def.emoji} **${def.title}** — ${def.subtitle} *(${formatDate(unlocked.unlockedAt)})*")
                }
            }
            sb.appendLine()
        }

        if (highlights.isNotEmpty()) {
            sb.appendLine("## Versículos Resaltados")
            val grouped = highlights.groupBy { HighlightColor.fromKey(it.colorKey) }
            HighlightColor.entries.forEach { color ->
                val list = grouped[color].orEmpty()
                if (list.isNotEmpty()) {
                    sb.appendLine("### ${color.label} (${list.size})")
                    list.forEach { h ->
                        sb.appendLine("- **${h.bookName} ${h.chapter}:${h.verse}** — \"${h.verseText}\"")
                    }
                    sb.appendLine()
                }
            }
        }

        if (notes.isNotEmpty()) {
            sb.appendLine("## Notas por Versículo")
            notes.forEach { n ->
                sb.appendLine("### ${n.bookName} ${n.chapter}:${n.verse} *(${formatDate(n.updatedAt)})*")
                sb.appendLine(n.content)
                sb.appendLine()
            }
        }

        if (reflections.isNotEmpty()) {
            sb.appendLine("## Respuestas de Reflexión")
            reflections.forEach { r ->
                val bookName = StudyPlanCatalog.getBook(r.bookId).name
                sb.appendLine("### $bookName ${r.chapter}")
                sb.appendLine("**Pregunta:** ${r.question}")
                sb.appendLine()
                sb.appendLine(r.answer)
                sb.appendLine()
            }
        }

        if (thoughts.isNotEmpty()) {
            sb.appendLine("## Pensamientos Rápidos")
            thoughts.forEach { t ->
                val ref = if (t.verse != null) "${t.bookName} ${t.chapter}:${t.verse}" else "${t.bookName} ${t.chapter}"
                sb.appendLine("- **[$ref · ${formatDate(t.createdAt)}]** ${t.content}")
            }
            sb.appendLine()
        }

        sb.appendLine("---")
        sb.appendLine("*Texto bíblico: Versión Biblia Libre (VBL), Copyright © 2018-2020 Free Bible Ministry, Inc., licencia CC BY-SA 4.0 (ebible.org/details.php?id=spavbl).*")
        sb.toString()
    }

    suspend fun exportMarkdownToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val md = generateMarkdownReport()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(md.toByteArray(Charsets.UTF_8))
            } ?: error("No se pudo abrir el archivo de destino")
        }
    }

    suspend fun createShareableMarkdownFile(): Result<java.io.File> = withContext(Dispatchers.IO) {
        runCatching {
            val md = generateMarkdownReport()
            val dir = java.io.File(context.cacheDir, "shared_markdown").apply { mkdirs() }
            val dateTag = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
            val file = java.io.File(dir, "QueVaPrimero_Cuaderno_$dateTag.md")
            file.writeText(md, Charsets.UTF_8)
            file
        }
    }

    suspend fun exportJsonBackupToUri(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val dao = db.userDataDao()
            val p = prefsRepo.getSnapshot()
            val payload = BackupPayload(
                preferences = BackupPrefs(
                    onboardingCompleted = p.onboardingCompleted,
                    microBlocksEnabled = p.microBlocksEnabled,
                    readerTheme = p.readerTheme.key,
                    kindleModeEnabled = p.kindleModeEnabled,
                    tapToPaginate = p.tapToPaginate,
                    disableAnimations = p.disableAnimations,
                    readerBrightness = p.readerBrightness,
                    immersiveReader = p.immersiveReader,
                    adhdFocusMode = p.adhdFocusMode,
                    fontOption = p.fontOption.key,
                    fontSizeSp = p.fontSizeSp,
                    lineHeightMultiplier = p.lineHeightMultiplier,
                    calmPauseEnabled = p.calmPauseEnabled,
                    weeklyGoalDays = p.weeklyGoalDays,
                    reminderEnabled = p.reminderEnabled,
                    reminderHour = p.reminderHour,
                    reminderMinute = p.reminderMinute,
                    ttsSpeed = p.ttsSpeed,
                    lastBookId = p.lastBookId,
                    lastChapter = p.lastChapter,
                    lastUnitIndex = p.lastUnitIndex,
                    lastVerseNumber = p.lastVerseNumber,
                    comebackCount = p.comebackCount
                ),
                highlights = dao.getAllHighlightsSync().map {
                    BackupHighlight(it.verseKey, it.bookId, it.bookName, it.chapter, it.verse, it.colorKey, it.verseText, it.createdAt)
                },
                notes = dao.getAllNotesSync().map {
                    BackupNote(it.verseKey, it.bookId, it.bookName, it.chapter, it.verse, it.content, it.createdAt, it.updatedAt)
                },
                quickThoughts = dao.getAllQuickThoughtsSync().map {
                    BackupQuickThought(it.bookId, it.bookName, it.chapter, it.verse, it.content, it.createdAt)
                },
                progress = dao.getAllProgressSync().map {
                    BackupProgress(it.unitId, it.bookId, it.chapter, it.unitIndex, it.completedAt, it.completedHour)
                },
                reflections = dao.getAllReflectionsSync().map {
                    BackupReflection(it.promptKey, it.bookId, it.chapter, it.question, it.answer, it.updatedAt)
                },
                quizzes = dao.getAllQuizAnswersSync().map {
                    BackupQuiz(it.quizKey, it.bookId, it.chapter, it.selectedIndex, it.isCorrect, it.answeredAt)
                },
                activityDays = dao.getAllActivityDaysSync().map {
                    BackupActivityDay(it.epochDay, it.unitsCompleted, it.earliestHour)
                },
                medals = dao.getUnlockedMedalsSync().map {
                    BackupMedal(it.medalId, it.unlockedAt)
                },
                glossaryLookups = dao.getGlossaryLookupsSync().map {
                    BackupGlossaryLookup(it.termId, it.lookedUpAt)
                },
                studies = dao.getAllStudiesSync().map {
                    BackupStudy(
                        it.title, it.passageRef, it.passageText, it.authorAndAudience,
                        it.historicalContext, it.originalWordsJson, it.crossReferences,
                        it.centralIdea, it.aboutGod, it.timelessPrinciple, it.introduction,
                        it.outlinePointsJson, it.application, it.prayerCall,
                        it.targetMinutes, it.createdAt, it.updatedAt
                    )
                }
            )
            val encoded = json.encodeToString(payload)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(encoded.toByteArray(Charsets.UTF_8))
            } ?: error("No se pudo guardar la copia de seguridad")
        }
    }

    suspend fun importJsonBackupFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: error("No se pudo leer el archivo seleccionado")
            val payload = json.decodeFromString<BackupPayload>(raw)
            if (payload.app != "QueVaPrimero") {
                error("El archivo no corresponde a una copia de QueVaPrimero")
            }

            val dao = db.userDataDao()
            db.withTransaction {
                dao.clearHighlights()
                dao.clearNotes()
                dao.clearQuickThoughts()
                dao.clearProgress()
                dao.clearReflections()
                dao.clearQuizAnswers()
                dao.clearActivityDays()
                dao.clearMedals()
                dao.clearGlossaryLookups()
                dao.clearStudies()

                dao.insertHighlights(payload.highlights.map {
                    HighlightEntity(it.verseKey, it.bookId, it.bookName, it.chapter, it.verse, it.colorKey, it.verseText, it.createdAt)
                })
                dao.insertNotes(payload.notes.map {
                    NoteEntity(0L, it.verseKey, it.bookId, it.bookName, it.chapter, it.verse, it.content, it.createdAt, it.updatedAt)
                })
                dao.insertQuickThoughts(payload.quickThoughts.map {
                    QuickThoughtEntity(0L, it.bookId, it.bookName, it.chapter, it.verse, it.content, it.createdAt)
                })
                dao.insertProgressList(payload.progress.map {
                    ReadingProgressEntity(it.unitId, it.bookId, it.chapter, it.unitIndex, it.completedAt, it.completedHour)
                })
                dao.insertReflections(payload.reflections.map {
                    ReflectionAnswerEntity(it.promptKey, it.bookId, it.chapter, it.question, it.answer, it.updatedAt)
                })
                dao.insertQuizAnswers(payload.quizzes.map {
                    QuizAnswerEntity(it.quizKey, it.bookId, it.chapter, it.selectedIndex, it.isCorrect, it.answeredAt)
                })
                dao.insertActivityDays(payload.activityDays.map {
                    ActivityDayEntity(it.epochDay, it.unitsCompleted, it.earliestHour)
                })
                dao.insertMedals(payload.medals.map {
                    UnlockedMedalEntity(it.medalId, it.unlockedAt)
                })
                dao.insertGlossaryLookups(payload.glossaryLookups.map {
                    GlossaryLookupEntity(it.termId, it.lookedUpAt)
                })
                dao.insertStudies(payload.studies.map {
                    StudyEntity(
                        0L, it.title, it.passageRef, it.passageText, it.authorAndAudience,
                        it.historicalContext, it.originalWordsJson, it.crossReferences,
                        it.centralIdea, it.aboutGod, it.timelessPrinciple, it.introduction,
                        it.outlinePointsJson, it.application, it.prayerCall,
                        it.targetMinutes, it.createdAt, it.updatedAt
                    )
                })
            }

            val bp = payload.preferences
            prefsRepo.restoreFromBackup(
                UserPreferences(
                    onboardingCompleted = bp.onboardingCompleted,
                    microBlocksEnabled = bp.microBlocksEnabled,
                    readerTheme = ReaderThemeMode.fromKey(bp.readerTheme),
                    kindleModeEnabled = bp.kindleModeEnabled,
                    tapToPaginate = bp.tapToPaginate,
                    disableAnimations = bp.disableAnimations,
                    readerBrightness = bp.readerBrightness,
                    immersiveReader = bp.immersiveReader,
                    adhdFocusMode = bp.adhdFocusMode,
                    fontOption = ReaderFontOption.fromKey(bp.fontOption),
                    fontSizeSp = bp.fontSizeSp,
                    lineHeightMultiplier = bp.lineHeightMultiplier,
                    calmPauseEnabled = bp.calmPauseEnabled,
                    weeklyGoalDays = bp.weeklyGoalDays,
                    reminderEnabled = bp.reminderEnabled,
                    reminderHour = bp.reminderHour,
                    reminderMinute = bp.reminderMinute,
                    ttsSpeed = bp.ttsSpeed,
                    lastBookId = bp.lastBookId,
                    lastChapter = bp.lastChapter,
                    lastUnitIndex = bp.lastUnitIndex,
                    lastVerseNumber = bp.lastVerseNumber,
                    comebackCount = bp.comebackCount
                )
            )

            "Restaurado: ${payload.progress.size} lecturas, ${payload.highlights.size} subrayados y ${payload.notes.size} notas."
        }
    }
}
