package com.quevaprimero.app.data.repository

import android.content.Context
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
import com.quevaprimero.app.data.db.UnlockedMedalEntity
import com.quevaprimero.app.data.db.VerseEntity
import com.quevaprimero.app.data.prefs.UserPreferencesRepository
import com.quevaprimero.app.data.seed.FullBibleCatalog
import com.quevaprimero.app.data.seed.MedalDefinition
import com.quevaprimero.app.data.seed.ParsedScriptureRef
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import com.quevaprimero.app.widget.QueVaPrimeroWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime

enum class SearchScope(val label: String) {
    ALL("Toda la Biblia"),
    PLAN_ONLY("Solo Plan"),
    OLD_TESTAMENT("Antiguo Test."),
    NEW_TESTAMENT("Nuevo Test.")
}

data class SearchResults(
    val directRef: ParsedScriptureRef? = null,
    val verses: List<VerseEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val reflections: List<ReflectionAnswerEntity> = emptyList(),
    val quickThoughts: List<QuickThoughtEntity> = emptyList()
)

class QueVaPrimeroRepository(
    private val context: Context,
    private val db: AppDatabase,
    val prefs: UserPreferencesRepository
) {
    private val verseDao = db.verseDao()
    private val userDao = db.userDataDao()

    fun observeChapterVerses(bookId: String, chapter: Int): Flow<List<VerseEntity>> =
        verseDao.observeChapterVerses(bookId, chapter)

    suspend fun getChapterVerses(bookId: String, chapter: Int): List<VerseEntity> =
        verseDao.getChapterVerses(bookId, chapter)

    suspend fun getChapterVerseCount(bookId: String, chapter: Int): Int =
        verseDao.getChapterVerseCount(bookId, chapter)

    fun observeChapterHighlights(bookId: String, chapter: Int) =
        userDao.observeChapterHighlights(bookId, chapter)

    fun observeAllHighlights() = userDao.observeAllHighlights()

    fun observeChapterNotes(bookId: String, chapter: Int) =
        userDao.observeChapterNotes(bookId, chapter)

    fun observeAllNotes() = userDao.observeAllNotes()

    fun observeQuickThoughts() = userDao.observeQuickThoughts()

    fun observeReadingProgress() = userDao.observeReadingProgress()

    fun observeReflections() = userDao.observeReflections()

    fun observeChapterReflections(bookId: String, chapter: Int) =
        userDao.observeChapterReflections(bookId, chapter)

    fun observeQuizAnswers() = userDao.observeQuizAnswers()

    fun observeActivityDays() = userDao.observeActivityDays()

    fun observeUnlockedMedals() = userDao.observeUnlockedMedals()

    fun observeGlossaryLookups() = userDao.observeGlossaryLookups()

    fun observeStudies() = userDao.observeStudies()

    suspend fun getStudyById(id: Long) = withContext(Dispatchers.IO) {
        userDao.getStudyById(id)
    }

    suspend fun saveStudy(study: com.quevaprimero.app.data.db.StudyEntity): Pair<Long, List<MedalDefinition>> =
        withContext(Dispatchers.IO) {
            val id = userDao.upsertStudy(study.copy(updatedAt = System.currentTimeMillis()))
            val medals = evaluateMedals()
            id to medals
        }

    suspend fun deleteStudy(id: Long) = withContext(Dispatchers.IO) {
        userDao.deleteStudy(id)
    }

    suspend fun toggleHighlight(verse: VerseEntity, color: HighlightColor?): List<MedalDefinition> =
        withContext(Dispatchers.IO) {
            if (color == null) {
                userDao.deleteHighlight(verse.verseKey)
            } else {
                userDao.upsertHighlight(
                    HighlightEntity(
                        verseKey = verse.verseKey,
                        bookId = verse.bookId,
                        bookName = verse.bookName,
                        chapter = verse.chapter,
                        verse = verse.verse,
                        colorKey = color.key,
                        verseText = verse.text,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            evaluateMedals()
        }

    suspend fun saveNote(verse: VerseEntity, content: String, existingNoteId: Long = 0L): List<MedalDefinition> =
        withContext(Dispatchers.IO) {
            val trimmed = content.trim()
            if (trimmed.isEmpty()) return@withContext emptyList()
            val now = System.currentTimeMillis()
            userDao.upsertNote(
                NoteEntity(
                    id = existingNoteId,
                    verseKey = verse.verseKey,
                    bookId = verse.bookId,
                    bookName = verse.bookName,
                    chapter = verse.chapter,
                    verse = verse.verse,
                    content = trimmed,
                    createdAt = now,
                    updatedAt = now
                )
            )
            evaluateMedals()
        }

    suspend fun deleteNote(noteId: Long) = withContext(Dispatchers.IO) {
        userDao.deleteNote(noteId)
    }

    suspend fun addQuickThought(bookId: String, chapter: Int, verse: Int?, content: String): List<MedalDefinition> =
        withContext(Dispatchers.IO) {
            val trimmed = content.trim()
            if (trimmed.isEmpty()) return@withContext emptyList()
            val bookName = StudyPlanCatalog.getBook(bookId).name
            userDao.insertQuickThought(
                QuickThoughtEntity(
                    bookId = bookId,
                    bookName = bookName,
                    chapter = chapter,
                    verse = verse,
                    content = trimmed,
                    createdAt = System.currentTimeMillis()
                )
            )
            evaluateMedals()
        }

    suspend fun deleteQuickThought(id: Long) = withContext(Dispatchers.IO) {
        userDao.deleteQuickThought(id)
    }

    suspend fun saveReflection(bookId: String, chapter: Int, question: String, answer: String): List<MedalDefinition> =
        withContext(Dispatchers.IO) {
            val trimmed = answer.trim()
            if (trimmed.isEmpty()) return@withContext emptyList()
            userDao.upsertReflection(
                ReflectionAnswerEntity(
                    promptKey = "$bookId:$chapter",
                    bookId = bookId,
                    chapter = chapter,
                    question = question,
                    answer = trimmed,
                    updatedAt = System.currentTimeMillis()
                )
            )
            evaluateMedals()
        }

    suspend fun saveQuizAnswer(
        quizKey: String,
        bookId: String,
        chapter: Int,
        selectedIndex: Int,
        isCorrect: Boolean
    ): List<MedalDefinition> = withContext(Dispatchers.IO) {
        userDao.upsertQuizAnswer(
            QuizAnswerEntity(
                quizKey = quizKey,
                bookId = bookId,
                chapter = chapter,
                selectedIndex = selectedIndex,
                isCorrect = isCorrect,
                answeredAt = System.currentTimeMillis()
            )
        )
        evaluateMedals()
    }

    suspend fun recordGlossaryLookup(termId: String): List<MedalDefinition> = withContext(Dispatchers.IO) {
        userDao.insertGlossaryLookup(GlossaryLookupEntity(termId, System.currentTimeMillis()))
        evaluateMedals()
    }

    suspend fun markUnitCompleted(
        bookId: String,
        chapter: Int,
        unitIndex: Int,
        totalUnitsInChapter: Int
    ): List<MedalDefinition> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val hour = LocalTime.now().hour
        val today = LocalDate.now().toEpochDay()

        userDao.upsertProgress(
            ReadingProgressEntity(
                unitId = "$bookId:$chapter:$unitIndex",
                bookId = bookId,
                chapter = chapter,
                unitIndex = unitIndex,
                completedAt = now,
                completedHour = hour
            )
        )
        if (totalUnitsInChapter == 1 || unitIndex == totalUnitsInChapter - 1) {
            for (i in 0 until totalUnitsInChapter) {
                userDao.upsertProgress(
                    ReadingProgressEntity(
                        unitId = "$bookId:$chapter:$i",
                        bookId = bookId,
                        chapter = chapter,
                        unitIndex = i,
                        completedAt = now,
                        completedHour = hour
                    )
                )
            }
        }

        val existingDay = userDao.getActivityDay(today)
        if (existingDay == null) {
            userDao.upsertActivityDay(ActivityDayEntity(today, 1, hour))
        } else {
            userDao.upsertActivityDay(
                existingDay.copy(
                    unitsCompleted = existingDay.unitsCompleted + 1,
                    earliestHour = minOf(existingDay.earliestHour, hour)
                )
            )
        }

        val unlocked = evaluateMedals()
        QueVaPrimeroWidgetUpdater.requestUpdate(context)
        unlocked
    }

    suspend fun unmarkUnitCompleted(
        bookId: String,
        chapter: Int,
        unitIndex: Int,
        totalUnitsInChapter: Int
    ) = withContext(Dispatchers.IO) {
        if (totalUnitsInChapter <= 1) {
            for (i in 0..3) {
                userDao.deleteProgress("$bookId:$chapter:$i")
            }
        } else {
            userDao.deleteProgress("$bookId:$chapter:$unitIndex")
        }
        QueVaPrimeroWidgetUpdater.requestUpdate(context)
    }

    /**
     * If the given guided-plan position is already marked completed, advances the persisted
     * "Continuar donde me quedé" pointer (and home widget) to the next uncompleted unit/chapter.
     */
    suspend fun advanceLastPositionIfCompleted(
        bookId: String,
        chapter: Int,
        unitIndex: Int,
        totalUnitsInChapter: Int
    ): com.quevaprimero.app.data.seed.GuidedPlanTarget? = withContext(Dispatchers.IO) {
        if (!StudyPlanCatalog.isInGuidedPlan(bookId)) return@withContext null
        val allProgress = userDao.getAllProgressSync()
        val completedUnitIds = allProgress.map { it.unitId }.toSet()
        val completedChapters = allProgress
            .filter { StudyPlanCatalog.isInGuidedPlan(it.bookId) }
            .map { "${it.bookId}:${it.chapter}" }
            .toSet()

        val isDone = ("$bookId:$chapter:$unitIndex" in completedUnitIds) ||
            (totalUnitsInChapter <= 1 && "$bookId:$chapter" in completedChapters)
        if (!isDone) return@withContext null

        val next = StudyPlanCatalog.nextUncompletedTarget(
            fromBookId = bookId,
            fromChapter = chapter,
            fromUnitIndex = unitIndex,
            totalUnitsInChapter = totalUnitsInChapter.coerceAtLeast(1),
            completedUnitIds = completedUnitIds,
            completedChapters = completedChapters
        )
        if (next != null) {
            prefs.updateLastPosition(next.bookId, next.chapter, next.unitIndex, 1)
            QueVaPrimeroWidgetUpdater.requestUpdate(context)
        }
        next
    }

    /**
     * Saves the opened guided-plan chapter as "Continuar donde me quedé" only if it is NOT
     * already completed (or if the entire 124-chapter plan is already completed), so revisiting
     * an older finished chapter to review a note never rewinds the user's progress pointer.
     */
    suspend fun saveGuidedLastPositionIfEligible(
        bookId: String,
        chapter: Int,
        unitIndex: Int,
        totalUnitsInChapter: Int,
        firstVerse: Int
    ) = withContext(Dispatchers.IO) {
        if (!StudyPlanCatalog.isInGuidedPlan(bookId)) return@withContext
        val allProgress = userDao.getAllProgressSync()
        val completedUnitIds = allProgress.map { it.unitId }.toSet()
        val completedChapters = allProgress
            .filter { StudyPlanCatalog.isInGuidedPlan(it.bookId) }
            .map { "${it.bookId}:${it.chapter}" }
            .toSet()

        val isDone = ("$bookId:$chapter:$unitIndex" in completedUnitIds) ||
            (totalUnitsInChapter <= 1 && "$bookId:$chapter" in completedChapters)
        val totalPlanChapters = StudyPlanCatalog.books.sumOf { it.chapters }
        if (!isDone || completedChapters.size >= totalPlanChapters) {
            prefs.updateLastPosition(bookId, chapter, unitIndex, firstVerse)
            QueVaPrimeroWidgetUpdater.requestUpdate(context)
        }
    }

    suspend fun setLastPositionAndRefreshWidget(
        bookId: String,
        chapter: Int,
        unitIndex: Int,
        verseNumber: Int = 1
    ) = withContext(Dispatchers.IO) {
        prefs.updateLastPosition(bookId, chapter, unitIndex, verseNumber)
        QueVaPrimeroWidgetUpdater.requestUpdate(context)
    }

    suspend fun searchAll(rawQuery: String, scope: SearchScope = SearchScope.ALL): SearchResults =
        withContext(Dispatchers.IO) {
            val q = rawQuery.trim()
            if (q.length < 2) return@withContext SearchResults()

            val directRef = FullBibleCatalog.parseReference(q)

            val cleanTokens = q.replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
                .trim()
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }

            val rawVerses = if (cleanTokens.isNotEmpty()) {
                val ftsQuery = cleanTokens.joinToString(" ") { "$it*" }
                runCatching { verseDao.searchVersesFts(ftsQuery) }
                    .getOrElse { verseDao.searchVersesLike(q) }
                    .ifEmpty { verseDao.searchVersesLike(q) }
            } else {
                verseDao.searchVersesLike(q)
            }

            val filteredVerses = when (scope) {
                SearchScope.ALL -> rawVerses
                SearchScope.PLAN_ONLY -> rawVerses.filter { StudyPlanCatalog.isInGuidedPlan(it.bookId) }
                SearchScope.OLD_TESTAMENT -> rawVerses.filter { it.bookId in FullBibleCatalog.oldTestamentIds }
                SearchScope.NEW_TESTAMENT -> rawVerses.filter { it.bookId in FullBibleCatalog.newTestamentIds }
            }

            SearchResults(
                directRef = directRef,
                verses = filteredVerses,
                notes = userDao.searchNotes(q),
                reflections = userDao.searchReflections(q),
                quickThoughts = userDao.searchQuickThoughts(q)
            )
        }

    suspend fun evaluateMedals(): List<MedalDefinition> = withContext(Dispatchers.IO) {
        val progress = userDao.getAllProgressSync()
        val completedChapterKeys = progress.map { "${it.bookId}:${it.chapter}" }.toSet()
        val highlights = userDao.getAllHighlightsSync()
        val notes = userDao.getAllNotesSync()
        val thoughts = userDao.getAllQuickThoughtsSync()
        val reflections = userDao.getAllReflectionsSync()
        val quizzes = userDao.getAllQuizAnswersSync()
        val days = userDao.getAllActivityDaysSync()
        val lookups = userDao.getGlossaryLookupsSync()
        val studies = userDao.getAllStudiesSync()
        val snapshot = prefs.getSnapshot()

        fun stageChaptersDone(stageNum: Int): Int {
            val stageBooks = StudyPlanCatalog.books.filter { it.stageNumber == stageNum }
            var count = 0
            for (b in stageBooks) {
                for (c in 1..b.chapters) {
                    if ("${b.id}:$c" in completedChapterKeys) count++
                }
            }
            return count
        }

        val stage1Done = stageChaptersDone(1)
        val stage2Done = stageChaptersDone(2)
        val stage3Done = stageChaptersDone(3)
        val stage4Done = stageChaptersDone(4)
        val totalPlanChaptersDone = stage1Done + stage2Done + stage3Done + stage4Done

        val earlyDays = days.count { it.earliestHour < 9 }
        val distinctHighlightColors = highlights.map { it.colorKey }.toSet().size

        val touchedBookIds = (
            progress.map { it.bookId } +
                highlights.map { it.bookId } +
                notes.map { it.bookId } +
                reflections.map { it.bookId }
            ).toSet()

        val otTouched = touchedBookIds.count { it in FullBibleCatalog.oldTestamentIds }
        val nonPlanBooksTouched = touchedBookIds.count { !StudyPlanCatalog.isInGuidedPlan(it) }

        val checks = mapOf(
            "first_step" to (progress.isNotEmpty()),
            "stage_1" to (stage1Done >= 7),
            "stage_2" to (stage2Done >= 21),
            "stage_3" to (stage3Done >= 68),
            "stage_4" to (stage4Done >= 28),
            "plan_complete" to (totalPlanChaptersDone >= 124),
            "early_bird" to (earlyDays >= 5),
            "comeback" to (snapshot.comebackCount >= 1),
            "steady_7" to (days.size >= 7),
            "steady_30" to (days.size >= 30),
            "scribe" to (notes.size >= 10),
            "rainbow" to (distinctHighlightColors >= 4),
            "reflective" to (reflections.size >= 15),
            "explorer" to (lookups.size >= 10),
            "quick_mind" to (thoughts.size >= 5),
            "quiz_master" to (quizzes.size >= 5),
            "ot_explorer" to (otTouched >= 1),
            "full_bible" to (nonPlanBooksTouched >= 3),
            "exegete" to (studies.isNotEmpty()),
            "preacher" to (studies.size >= 3)
        )

        val newlyUnlocked = mutableListOf<MedalDefinition>()
        val now = System.currentTimeMillis()
        for (def in StudyPlanCatalog.medals) {
            if (checks[def.id] == true) {
                val insertedId = userDao.insertMedal(UnlockedMedalEntity(def.id, now))
                if (insertedId != -1L) {
                    newlyUnlocked.add(def)
                }
            }
        }
        newlyUnlocked
    }
}
