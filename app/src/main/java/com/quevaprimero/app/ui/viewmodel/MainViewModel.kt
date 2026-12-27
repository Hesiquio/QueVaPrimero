package com.quevaprimero.app.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quevaprimero.app.QueVaPrimeroApp
import com.quevaprimero.app.data.db.ActivityDayEntity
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
import com.quevaprimero.app.data.prefs.ReaderFontOption
import com.quevaprimero.app.data.prefs.ReaderThemeMode
import com.quevaprimero.app.data.prefs.UserPreferences
import com.quevaprimero.app.data.repository.SearchResults
import com.quevaprimero.app.data.seed.BibleAssetLoader
import com.quevaprimero.app.data.seed.MedalDefinition
import com.quevaprimero.app.data.seed.ReadingUnit
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import com.quevaprimero.app.notifications.ReminderWorker
import com.quevaprimero.app.tts.TtsUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ReaderPosition(
    val bookId: String = "1JN",
    val chapter: Int = 1,
    val unitIndex: Int = 0
)

data class ReaderScreenState(
    val bookId: String = "1JN",
    val chapter: Int = 1,
    val unitIndex: Int = 0,
    val unitsInChapter: List<ReadingUnit> = emptyList(),
    val allChapterVerses: List<VerseEntity> = emptyList(),
    val visibleVerses: List<VerseEntity> = emptyList(),
    val highlights: Map<String, HighlightEntity> = emptyMap(),
    val notes: List<NoteEntity> = emptyList(),
    val reflection: ReflectionAnswerEntity? = null,
    val quizAnswer: QuizAnswerEntity? = null,
    val isCurrentUnitCompleted: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as QueVaPrimeroApp
    val repo = app.repository
    private val backupManager = app.backupManager
    val tts = app.ttsController

    private val _isBibleReady = MutableStateFlow(false)
    val isBibleReady: StateFlow<Boolean> = _isBibleReady.asStateFlow()

    private val _showCalmPause = MutableStateFlow(false)
    val showCalmPause: StateFlow<Boolean> = _showCalmPause.asStateFlow()

    private val _isComebackSession = MutableStateFlow(false)
    val isComebackSession: StateFlow<Boolean> = _isComebackSession.asStateFlow()

    val preferences: StateFlow<UserPreferences> = repo.prefs.preferencesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserPreferences()
    )

    val readingProgress: StateFlow<List<ReadingProgressEntity>> = repo.observeReadingProgress().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val highlights: StateFlow<List<HighlightEntity>> = repo.observeAllHighlights().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val notes: StateFlow<List<NoteEntity>> = repo.observeAllNotes().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val quickThoughts: StateFlow<List<QuickThoughtEntity>> = repo.observeQuickThoughts().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val reflections: StateFlow<List<ReflectionAnswerEntity>> = repo.observeReflections().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val quizAnswers: StateFlow<List<QuizAnswerEntity>> = repo.observeQuizAnswers().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val activityDays: StateFlow<List<ActivityDayEntity>> = repo.observeActivityDays().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val unlockedMedals: StateFlow<List<UnlockedMedalEntity>> = repo.observeUnlockedMedals().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val glossaryLookups: StateFlow<List<GlossaryLookupEntity>> = repo.observeGlossaryLookups().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val ttsState: StateFlow<TtsUiState> = tts.state

    private val _readerPosition = MutableStateFlow(ReaderPosition())
    private val _chapterVerses = MutableStateFlow<List<VerseEntity>>(emptyList())

    val readerState: StateFlow<ReaderScreenState> = combine(
        _readerPosition,
        _chapterVerses,
        preferences,
        highlights,
        notes,
        reflections,
        quizAnswers,
        readingProgress
    ) { arr ->
        val pos = arr[0] as ReaderPosition
        @Suppress("UNCHECKED_CAST")
        val verses = arr[1] as List<VerseEntity>
        val prefs = arr[2] as UserPreferences
        @Suppress("UNCHECKED_CAST")
        val allHighlights = arr[3] as List<HighlightEntity>
        @Suppress("UNCHECKED_CAST")
        val allNotes = arr[4] as List<NoteEntity>
        @Suppress("UNCHECKED_CAST")
        val allReflections = arr[5] as List<ReflectionAnswerEntity>
        @Suppress("UNCHECKED_CAST")
        val allQuizzes = arr[6] as List<QuizAnswerEntity>
        @Suppress("UNCHECKED_CAST")
        val allProgress = arr[7] as List<ReadingProgressEntity>

        val units = StudyPlanCatalog.buildUnitsForChapter(
            bookId = pos.bookId,
            chapter = pos.chapter,
            verseCount = verses.size.coerceAtLeast(1),
            microBlocksEnabled = prefs.microBlocksEnabled
        )
        val safeIdx = pos.unitIndex.coerceIn(0, (units.size - 1).coerceAtLeast(0))
        val currentUnit = units.getOrNull(safeIdx)
        val visible = if (currentUnit != null) {
            verses.filter { it.verse in currentUnit.startVerse..currentUnit.endVerse }
        } else verses

        val chapterHighlights = allHighlights
            .filter { it.bookId == pos.bookId && it.chapter == pos.chapter }
            .associateBy { it.verseKey }
        val chapterNotes = allNotes.filter { it.bookId == pos.bookId && it.chapter == pos.chapter }
        val chapterRefl = allReflections.firstOrNull { it.promptKey == "${pos.bookId}:${pos.chapter}" }
        val chapterQuiz = allQuizzes.firstOrNull { it.quizKey == "${pos.bookId}:${pos.chapter}" }
        val doneSet = allProgress.map { it.unitId }.toSet()
        val unitDone = currentUnit?.unitId in doneSet

        ReaderScreenState(
            bookId = pos.bookId,
            chapter = pos.chapter,
            unitIndex = safeIdx,
            unitsInChapter = units,
            allChapterVerses = verses,
            visibleVerses = visible,
            highlights = chapterHighlights,
            notes = chapterNotes,
            reflection = chapterRefl,
            quizAnswer = chapterQuiz,
            isCurrentUnitCompleted = unitDone
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReaderScreenState())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow(SearchResults())
    val searchResults: StateFlow<SearchResults> = _searchResults.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    private val _newMedalEvents = MutableSharedFlow<MedalDefinition>(extraBufferCapacity = 8)
    val newMedalEvents = _newMedalEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            BibleAssetLoader.ensureSeeded(app, app.database)
            val snap = repo.prefs.getSnapshot()
            val today = LocalDate.now().toEpochDay()
            val comeback = repo.prefs.recordAppOpen(today)
            if (comeback) {
                _isComebackSession.value = true
                emitMedals(repo.evaluateMedals())
            }
            if (snap.onboardingCompleted && snap.calmPauseEnabled) {
                _showCalmPause.value = true
            }
            openReading(snap.lastBookId, snap.lastChapter, snap.lastUnitIndex, savePosition = false)
            _isBibleReady.value = true
        }
    }

    fun dismissCalmPause() {
        _showCalmPause.value = false
    }

    fun completeOnboarding(
        microBlocks: Boolean,
        adhdFocus: Boolean,
        kindleDefault: Boolean,
        calmPause: Boolean,
        weeklyGoal: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        viewModelScope.launch {
            repo.prefs.completeOnboarding(
                microBlocks, adhdFocus, kindleDefault, calmPause,
                weeklyGoal, reminderEnabled, reminderHour, reminderMinute
            )
            if (reminderEnabled) {
                ReminderWorker.scheduleDaily(app, reminderHour, reminderMinute)
            } else {
                ReminderWorker.cancel(app)
            }
        }
    }

    fun openReading(bookId: String, chapter: Int, unitIndex: Int = 0, savePosition: Boolean = true) {
        tts.stop()
        viewModelScope.launch {
            val verses = repo.getChapterVerses(bookId, chapter)
            _chapterVerses.value = verses
            _readerPosition.value = ReaderPosition(bookId, chapter, unitIndex)
            if (savePosition) {
                val firstVerse = verses.firstOrNull()?.verse ?: 1
                repo.prefs.updateLastPosition(bookId, chapter, unitIndex, firstVerse)
            }
        }
    }

    fun goToNextUnit(): Boolean {
        val current = readerState.value
        val nextIdx = current.unitIndex + 1
        if (nextIdx < current.unitsInChapter.size) {
            openReading(current.bookId, current.chapter, nextIdx)
            return true
        }
        val book = StudyPlanCatalog.getBook(current.bookId)
        if (current.chapter < book.chapters) {
            openReading(current.bookId, current.chapter + 1, 0)
            return true
        }
        val bookIndex = StudyPlanCatalog.books.indexOfFirst { it.id == current.bookId }
        val nextBook = StudyPlanCatalog.books.getOrNull(bookIndex + 1)
        if (nextBook != null) {
            openReading(nextBook.id, 1, 0)
            return true
        }
        return false
    }

    fun goToPreviousUnit(): Boolean {
        val current = readerState.value
        if (current.unitIndex > 0) {
            openReading(current.bookId, current.chapter, current.unitIndex - 1)
            return true
        }
        if (current.chapter > 1) {
            openReading(current.bookId, current.chapter - 1, 0)
            return true
        }
        val bookIndex = StudyPlanCatalog.books.indexOfFirst { it.id == current.bookId }
        val prevBook = StudyPlanCatalog.books.getOrNull(bookIndex - 1)
        if (prevBook != null) {
            openReading(prevBook.id, prevBook.chapters, 0)
            return true
        }
        return false
    }

    fun markCurrentUnitComplete(onPlanCompleted: () -> Unit = {}) {
        val st = readerState.value
        viewModelScope.launch {
            val unlocked = repo.markUnitCompleted(
                bookId = st.bookId,
                chapter = st.chapter,
                unitIndex = st.unitIndex,
                totalUnitsInChapter = st.unitsInChapter.size.coerceAtLeast(1)
            )
            emitMedals(unlocked)
            if (unlocked.any { it.id == "plan_complete" }) {
                onPlanCompleted()
            } else {
                _toastEvents.tryEmit("¡Lectura completada! Gran paso hoy.")
            }
        }
    }

    fun toggleHighlight(verse: VerseEntity, color: HighlightColor?) {
        viewModelScope.launch {
            emitMedals(repo.toggleHighlight(verse, color))
        }
    }

    fun saveNote(verse: VerseEntity, content: String, existingNoteId: Long = 0L) {
        viewModelScope.launch {
            emitMedals(repo.saveNote(verse, content, existingNoteId))
            _toastEvents.tryEmit("Nota guardada en tu cuaderno")
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch { repo.deleteNote(noteId) }
    }

    fun addQuickThought(content: String, verseNumber: Int? = null) {
        val st = readerState.value
        viewModelScope.launch {
            emitMedals(repo.addQuickThought(st.bookId, st.chapter, verseNumber, content))
            _toastEvents.tryEmit("Pensamiento capturado ⚡")
        }
    }

    fun deleteQuickThought(id: Long) {
        viewModelScope.launch { repo.deleteQuickThought(id) }
    }

    fun saveReflection(question: String, answer: String) {
        val st = readerState.value
        viewModelScope.launch {
            emitMedals(repo.saveReflection(st.bookId, st.chapter, question, answer))
            _toastEvents.tryEmit("Reflexión guardada en tu diario")
        }
    }

    fun submitQuizAnswer(quizKey: String, selectedIndex: Int, correctIndex: Int) {
        val st = readerState.value
        viewModelScope.launch {
            emitMedals(
                repo.saveQuizAnswer(
                    quizKey = quizKey,
                    bookId = st.bookId,
                    chapter = st.chapter,
                    selectedIndex = selectedIndex,
                    isCorrect = selectedIndex == correctIndex
                )
            )
        }
    }

    fun recordGlossaryLookup(termId: String) {
        viewModelScope.launch {
            emitMedals(repo.recordGlossaryLookup(termId))
        }
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _searchResults.value = repo.searchAll(query)
        }
    }

    // Reader & App settings toggles
    fun setKindleMode(enabled: Boolean) = viewModelScope.launch { repo.prefs.setKindleMode(enabled) }
    fun setReaderTheme(theme: ReaderThemeMode) = viewModelScope.launch { repo.prefs.setReaderTheme(theme) }
    fun setTapToPaginate(enabled: Boolean) = viewModelScope.launch { repo.prefs.setTapToPaginate(enabled) }
    fun setDisableAnimations(enabled: Boolean) = viewModelScope.launch { repo.prefs.setDisableAnimations(enabled) }
    fun setReaderBrightness(brightness: Float) = viewModelScope.launch { repo.prefs.setReaderBrightness(brightness) }
    fun setImmersiveReader(enabled: Boolean) = viewModelScope.launch { repo.prefs.setImmersiveReader(enabled) }
    fun setAdhdFocusMode(enabled: Boolean) = viewModelScope.launch { repo.prefs.setAdhdFocusMode(enabled) }
    fun setMicroBlocks(enabled: Boolean) = viewModelScope.launch { repo.prefs.setMicroBlocks(enabled) }
    fun setFontOption(option: ReaderFontOption) = viewModelScope.launch { repo.prefs.setFontOption(option) }
    fun setFontSize(sizeSp: Float) = viewModelScope.launch { repo.prefs.setFontSize(sizeSp) }
    fun setLineHeight(mult: Float) = viewModelScope.launch { repo.prefs.setLineHeight(mult) }
    fun setCalmPause(enabled: Boolean) = viewModelScope.launch { repo.prefs.setCalmPause(enabled) }
    fun setWeeklyGoal(days: Int) = viewModelScope.launch { repo.prefs.setWeeklyGoal(days) }

    fun setTtsSpeed(speed: Float) {
        tts.setSpeed(speed)
        viewModelScope.launch { repo.prefs.setTtsSpeed(speed) }
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repo.prefs.setReminder(enabled, hour, minute)
            if (enabled) {
                ReminderWorker.scheduleDaily(app, hour, minute)
                _toastEvents.tryEmit("Recordatorio diario programado (${String.format("%02d:%02d", hour, minute)})")
            } else {
                ReminderWorker.cancel(app)
                _toastEvents.tryEmit("Recordatorio desactivado")
            }
        }
    }

    fun exportMarkdown(uri: Uri) {
        viewModelScope.launch {
            val res = backupManager.exportMarkdownToUri(uri)
            _toastEvents.tryEmit(
                if (res.isSuccess) "Cuaderno exportado en Markdown (.md) ✓"
                else "Error al exportar: ${res.exceptionOrNull()?.message}"
            )
        }
    }

    fun exportJsonBackup(uri: Uri) {
        viewModelScope.launch {
            val res = backupManager.exportJsonBackupToUri(uri)
            _toastEvents.tryEmit(
                if (res.isSuccess) "Copia de seguridad (.qvp.json) guardada ✓"
                else "Error al respaldar: ${res.exceptionOrNull()?.message}"
            )
        }
    }

    fun importJsonBackup(uri: Uri) {
        viewModelScope.launch {
            val res = backupManager.importJsonBackupFromUri(uri)
            if (res.isSuccess) {
                _toastEvents.tryEmit(res.getOrNull() ?: "Copia restaurada ✓")
                val snap = repo.prefs.getSnapshot()
                openReading(snap.lastBookId, snap.lastChapter, snap.lastUnitIndex, savePosition = false)
            } else {
                _toastEvents.tryEmit("No se pudo restaurar: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    private fun emitMedals(medals: List<MedalDefinition>) {
        medals.forEach { _newMedalEvents.tryEmit(it) }
    }
}
