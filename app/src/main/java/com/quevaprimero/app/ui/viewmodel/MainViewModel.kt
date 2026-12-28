package com.quevaprimero.app.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quevaprimero.app.BuildConfig
import com.quevaprimero.app.QueVaPrimeroApp
import com.quevaprimero.app.data.update.AppUpdateInfo
import com.quevaprimero.app.data.update.UpdateChecker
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
import com.quevaprimero.app.data.repository.SearchScope
import com.quevaprimero.app.data.seed.BibleAssetLoader
import com.quevaprimero.app.data.seed.DailyVerseItem
import com.quevaprimero.app.data.seed.FullBibleCatalog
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
import kotlin.random.Random

data class ReaderPosition(
    val bookId: String = "1JN",
    val chapter: Int = 1,
    val unitIndex: Int = 0,
    val targetVerse: Int? = null
)

data class ReaderScreenState(
    val bookId: String = "1JN",
    val chapter: Int = 1,
    val unitIndex: Int = 0,
    val targetVerse: Int? = null,
    val isInGuidedPlan: Boolean = true,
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
    val packManager = app.packManager
    private val backupManager = app.backupManager
    val tts = app.ttsController
    val ambientMusic = app.ambientMusic

    val packState = packManager.state
    val musicState = ambientMusic.state

    private val _isBibleReady = MutableStateFlow(false)
    val isBibleReady: StateFlow<Boolean> = _isBibleReady.asStateFlow()

    private val _showCalmPause = MutableStateFlow(false)
    val showCalmPause: StateFlow<Boolean> = _showCalmPause.asStateFlow()

    private val _isComebackSession = MutableStateFlow(false)
    val isComebackSession: StateFlow<Boolean> = _isComebackSession.asStateFlow()

    private var dailyVersePool: List<DailyVerseItem> = emptyList()
    private val _dailyVerse = MutableStateFlow(
        DailyVerseItem(
            b = "MAT", n = "Mateo", c = 6, v = 33,
            t = "Busquen su reino en primer lugar, y su senda de justicia, y todo se les dará.",
            g = "QueVaPrimero"
        )
    )
    val dailyVerse: StateFlow<DailyVerseItem> = _dailyVerse.asStateFlow()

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

    val studies: StateFlow<List<com.quevaprimero.app.data.db.StudyEntity>> = repo.observeStudies().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    private val _editingStudy = MutableStateFlow(
        com.quevaprimero.app.data.db.StudyEntity(title = "", passageRef = "")
    )
    val editingStudy: StateFlow<com.quevaprimero.app.data.db.StudyEntity> = _editingStudy.asStateFlow()

    private val _pulpitStudy = MutableStateFlow(
        com.quevaprimero.app.data.db.StudyEntity(title = "", passageRef = "")
    )
    val pulpitStudy: StateFlow<com.quevaprimero.app.data.db.StudyEntity> = _pulpitStudy.asStateFlow()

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
        // If a targetVerse was requested, auto-pick the unit containing that verse
        val resolvedIdx = if (pos.targetVerse != null) {
            units.indexOfFirst { pos.targetVerse in it.startVerse..it.endVerse }
                .takeIf { it >= 0 } ?: pos.unitIndex
        } else {
            pos.unitIndex
        }
        val safeIdx = resolvedIdx.coerceIn(0, (units.size - 1).coerceAtLeast(0))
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
            targetVerse = pos.targetVerse,
            isInGuidedPlan = StudyPlanCatalog.isInGuidedPlan(pos.bookId),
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

    private val _searchScope = MutableStateFlow(SearchScope.ALL)
    val searchScope: StateFlow<SearchScope> = _searchScope.asStateFlow()

    private val _searchResults = MutableStateFlow(SearchResults())
    val searchResults: StateFlow<SearchResults> = _searchResults.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    private val _newMedalEvents = MutableSharedFlow<MedalDefinition>(extraBufferCapacity = 8)
    val newMedalEvents = _newMedalEvents.asSharedFlow()

    private val _availableUpdate = MutableStateFlow<AppUpdateInfo?>(null)
    val availableUpdate: StateFlow<AppUpdateInfo?> = _availableUpdate.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    init {
        viewModelScope.launch {
            dailyVersePool = FullBibleCatalog.loadDailyVerses(app)
            if (dailyVersePool.isNotEmpty()) {
                val dayIdx = (LocalDate.now().dayOfYear - 1) % dailyVersePool.size
                _dailyVerse.value = dailyVersePool[dayIdx]
            }

            BibleAssetLoader.ensureSeeded(app, app.database)
            repo.prefs.ensurePaginationDecoupledOnce()
            val initialSnap = repo.prefs.getSnapshot()
            val initialVerses = repo.getChapterVerses(initialSnap.lastBookId, initialSnap.lastChapter)
            val initialTotalUnits = StudyPlanCatalog.buildUnitsForChapter(
                bookId = initialSnap.lastBookId,
                chapter = initialSnap.lastChapter,
                verseCount = initialVerses.size.coerceAtLeast(1),
                microBlocksEnabled = initialSnap.microBlocksEnabled
            ).size.coerceAtLeast(1)
            repo.advanceLastPositionIfCompleted(
                bookId = initialSnap.lastBookId,
                chapter = initialSnap.lastChapter,
                unitIndex = initialSnap.lastUnitIndex,
                totalUnitsInChapter = initialTotalUnits
            )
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

            // Silent background update check (at most once per 24h; fails quietly when offline)
            checkForUpdates(manual = false)
        }
        viewModelScope.launch {
            tts.state.collect { ttsUi ->
                ambientMusic.setDucking(ttsUi.isPlaying)
            }
        }
    }

    fun checkForUpdates(manual: Boolean = false) {
        if (_isCheckingUpdate.value) return
        val prefs = app.getSharedPreferences("qvp_update_prefs", Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val lastCheck = prefs.getLong("last_check_ms", 0L)
        val twentyFourHoursMs = 24L * 60L * 60L * 1000L
        if (!manual && (now - lastCheck) < twentyFourHoursMs) {
            return
        }

        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val result = UpdateChecker.checkForUpdate(BuildConfig.VERSION_NAME)
            _isCheckingUpdate.value = false
            result.onSuccess { info ->
                prefs.edit().putLong("last_check_ms", System.currentTimeMillis()).apply()
                _availableUpdate.value = info
                if (manual) {
                    if (info != null) {
                        _toastEvents.tryEmit("✨ Nueva versión v${info.latestVersion} disponible")
                    } else {
                        _toastEvents.tryEmit("Ya tienes la última versión (v${BuildConfig.VERSION_NAME}) ✓")
                    }
                }
            }.onFailure {
                if (manual) {
                    _toastEvents.tryEmit("Sin conexión para buscar actualizaciones")
                }
            }
        }
    }

    fun dismissUpdateBanner() {
        _availableUpdate.value = null
    }

    fun shuffleDailyVerse() {
        if (dailyVersePool.size <= 1) return
        val current = _dailyVerse.value
        var pick = dailyVersePool[Random.nextInt(dailyVersePool.size)]
        if (pick == current) {
            pick = dailyVersePool[(dailyVersePool.indexOf(current) + 1) % dailyVersePool.size]
        }
        _dailyVerse.value = pick
    }

    fun showToast(message: String) {
        _toastEvents.tryEmit(message)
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

    fun openReading(
        bookId: String,
        chapter: Int,
        unitIndex: Int = 0,
        targetVerse: Int? = null,
        savePosition: Boolean = true
    ) {
        tts.stop()
        viewModelScope.launch {
            val baseVerses = repo.getChapterVerses(bookId, chapter)
            val snapPrefs = repo.prefs.getSnapshot()
            val activeTr = snapPrefs.activeTranslationId
            val finalVerses = if (activeTr != "spa_vbl" && packManager.isPackInstalled(activeTr)) {
                val altMap = packManager.getChapterVersesFromPack(activeTr, bookId, chapter)
                if (altMap.isNotEmpty()) {
                    baseVerses.map { v -> altMap[v.verse]?.let { v.copy(text = it) } ?: v }
                } else baseVerses
            } else baseVerses

            _chapterVerses.value = finalVerses
            _readerPosition.value = ReaderPosition(bookId, chapter, unitIndex, targetVerse)
            // Save reading position for Home "Continuar donde me quedé" when reading guided plan books,
            // without rewinding backward when revisiting an already-completed chapter.
            if (savePosition && StudyPlanCatalog.isInGuidedPlan(bookId)) {
                val firstVerse = targetVerse ?: finalVerses.firstOrNull()?.verse ?: 1
                val totalUnits = StudyPlanCatalog.buildUnitsForChapter(
                    bookId = bookId,
                    chapter = chapter,
                    verseCount = finalVerses.size.coerceAtLeast(1),
                    microBlocksEnabled = snapPrefs.microBlocksEnabled
                ).size.coerceAtLeast(1)
                repo.saveGuidedLastPositionIfEligible(
                    bookId = bookId,
                    chapter = chapter,
                    unitIndex = unitIndex,
                    totalUnitsInChapter = totalUnits,
                    firstVerse = firstVerse
                )
            }
        }
    }

    fun downloadPack(packId: String) {
        viewModelScope.launch {
            val res = packManager.downloadPack(packId)
            _toastEvents.tryEmit(
                res.getOrElse { "Error al descargar paquete: ${it.message}" }
            )
        }
    }

    fun removePack(packId: String) {
        viewModelScope.launch {
            packManager.removePack(packId)
            if (repo.prefs.getSnapshot().activeTranslationId == packId) {
                repo.prefs.setActiveTranslation("spa_vbl")
                val pos = _readerPosition.value
                openReading(pos.bookId, pos.chapter, pos.unitIndex, savePosition = false)
            }
            _toastEvents.tryEmit("Paquete eliminado del dispositivo")
        }
    }

    fun setActiveTranslation(translationId: String) {
        viewModelScope.launch {
            repo.prefs.setActiveTranslation(translationId)
            val pos = _readerPosition.value
            openReading(pos.bookId, pos.chapter, pos.unitIndex, pos.targetVerse, savePosition = false)
            _toastEvents.tryEmit("Traducción activa: ${packManager.getTranslationShortLabel(translationId)}")
        }
    }

    fun startBlankStudy() {
        _editingStudy.value = com.quevaprimero.app.data.db.StudyEntity(
            title = "",
            passageRef = ""
        )
    }

    fun startStudyFromVerse(
        verse: VerseEntity,
        words: List<com.quevaprimero.app.data.study.SavedOriginalWord>,
        crossRefs: String
    ) {
        _editingStudy.value = com.quevaprimero.app.data.db.StudyEntity(
            title = "Estudio de ${verse.bookName} ${verse.chapter}:${verse.verse}",
            passageRef = "${verse.bookName} ${verse.chapter}:${verse.verse}",
            passageText = verse.text,
            originalWordsJson = com.quevaprimero.app.data.study.StudyJsonCodec.encodeWords(words),
            crossReferences = crossRefs
        )
    }

    fun openStudyForEditing(study: com.quevaprimero.app.data.db.StudyEntity) {
        _editingStudy.value = study
    }

    fun openStudyInPulpit(study: com.quevaprimero.app.data.db.StudyEntity) {
        _pulpitStudy.value = study
    }

    fun saveStudy(study: com.quevaprimero.app.data.db.StudyEntity) {
        viewModelScope.launch {
            val (savedId, medals) = repo.saveStudy(study)
            _editingStudy.value = study.copy(id = savedId)
            emitMedals(medals)
            _toastEvents.tryEmit("Estudio guardado ✓")
        }
    }

    fun deleteStudy(id: Long) {
        viewModelScope.launch {
            repo.deleteStudy(id)
            _toastEvents.tryEmit("Estudio eliminado")
        }
    }

    fun importStudyFromUri(uri: Uri) {
        viewModelScope.launch {
            val res = com.quevaprimero.app.data.study.StudyExporter.parseImportedStudy(app, uri)
            val entity = res.getOrNull()
            if (entity != null) {
                val (id, medals) = repo.saveStudy(entity)
                _editingStudy.value = entity.copy(id = id)
                emitMedals(medals)
                _toastEvents.tryEmit("Estudio importado: ${entity.title} ✓")
            } else {
                _toastEvents.tryEmit("No se pudo importar el estudio: ${res.exceptionOrNull()?.message}")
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
        if (StudyPlanCatalog.isInGuidedPlan(current.bookId)) {
            val bookIndex = StudyPlanCatalog.books.indexOfFirst { it.id == current.bookId }
            val nextBook = StudyPlanCatalog.books.getOrNull(bookIndex + 1)
            if (nextBook != null) {
                openReading(nextBook.id, 1, 0)
                return true
            }
            return false
        } else {
            val idx = FullBibleCatalog.allBooks.indexOfFirst { it.id == current.bookId }
            val nextBook = FullBibleCatalog.allBooks.getOrNull(idx + 1)
            if (nextBook != null) {
                openReading(nextBook.id, 1, 0)
                return true
            }
            return false
        }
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
        if (StudyPlanCatalog.isInGuidedPlan(current.bookId)) {
            val bookIndex = StudyPlanCatalog.books.indexOfFirst { it.id == current.bookId }
            val prevBook = StudyPlanCatalog.books.getOrNull(bookIndex - 1)
            if (prevBook != null) {
                openReading(prevBook.id, prevBook.chapters, 0)
                return true
            }
            return false
        } else {
            val idx = FullBibleCatalog.allBooks.indexOfFirst { it.id == current.bookId }
            val prevBook = FullBibleCatalog.allBooks.getOrNull(idx - 1)
            if (prevBook != null) {
                openReading(prevBook.id, prevBook.chapters, 0)
                return true
            }
            return false
        }
    }

    fun toggleCurrentUnitComplete(onPlanCompleted: () -> Unit = {}) {
        val st = readerState.value
        val totalUnits = st.unitsInChapter.size.coerceAtLeast(1)
        viewModelScope.launch {
            if (st.isCurrentUnitCompleted) {
                repo.unmarkUnitCompleted(
                    bookId = st.bookId,
                    chapter = st.chapter,
                    unitIndex = st.unitIndex,
                    totalUnitsInChapter = totalUnits
                )
                if (StudyPlanCatalog.isInGuidedPlan(st.bookId)) {
                    repo.setLastPositionAndRefreshWidget(st.bookId, st.chapter, st.unitIndex, 1)
                }
                _toastEvents.tryEmit("Lectura desmarcada")
            } else {
                val unlocked = repo.markUnitCompleted(
                    bookId = st.bookId,
                    chapter = st.chapter,
                    unitIndex = st.unitIndex,
                    totalUnitsInChapter = totalUnits
                )
                val nextTarget = repo.advanceLastPositionIfCompleted(
                    bookId = st.bookId,
                    chapter = st.chapter,
                    unitIndex = st.unitIndex,
                    totalUnitsInChapter = totalUnits
                )
                emitMedals(unlocked)
                if (unlocked.any { it.id == "plan_complete" }) {
                    onPlanCompleted()
                } else if (nextTarget != null) {
                    val nextLabel = if (nextTarget.bookId == st.bookId && nextTarget.chapter == st.chapter) {
                        "Parte ${nextTarget.unitIndex + 1}"
                    } else {
                        "${StudyPlanCatalog.getBook(nextTarget.bookId).name} ${nextTarget.chapter}"
                    }
                    _toastEvents.tryEmit("¡Lectura completada! Siguiente: $nextLabel ✓")
                } else {
                    _toastEvents.tryEmit("¡Lectura completada! Gran paso hoy.")
                }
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
            _searchResults.value = repo.searchAll(query, _searchScope.value)
        }
    }

    fun updateSearchScope(scope: SearchScope) {
        _searchScope.value = scope
        viewModelScope.launch {
            _searchResults.value = repo.searchAll(_searchQuery.value, scope)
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

    fun shareMarkdownDirectly(context: Context) {
        viewModelScope.launch {
            val res = backupManager.createShareableMarkdownFile()
            val file = res.getOrNull()
            if (file != null) {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/markdown"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Mi Cuaderno de Estudio — QueVaPrimero")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Compartir Cuaderno (.md)"))
            } else {
                _toastEvents.tryEmit("No se pudo preparar el archivo .md")
            }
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
                val restoredSnap = repo.prefs.getSnapshot()
                val restoredVerses = repo.getChapterVerses(restoredSnap.lastBookId, restoredSnap.lastChapter)
                val restoredTotalUnits = StudyPlanCatalog.buildUnitsForChapter(
                    bookId = restoredSnap.lastBookId,
                    chapter = restoredSnap.lastChapter,
                    verseCount = restoredVerses.size.coerceAtLeast(1),
                    microBlocksEnabled = restoredSnap.microBlocksEnabled
                ).size.coerceAtLeast(1)
                repo.advanceLastPositionIfCompleted(
                    bookId = restoredSnap.lastBookId,
                    chapter = restoredSnap.lastChapter,
                    unitIndex = restoredSnap.lastUnitIndex,
                    totalUnitsInChapter = restoredTotalUnits
                )
                val snap = repo.prefs.getSnapshot()
                openReading(snap.lastBookId, snap.lastChapter, snap.lastUnitIndex, savePosition = false)
            } else {
                _toastEvents.tryEmit("No se pudo restaurar: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun downloadMusicTrack(trackId: String) {
        viewModelScope.launch {
            val res = ambientMusic.downloadTrack(trackId)
            if (res.isSuccess) {
                _toastEvents.tryEmit("Pista descargada y lista offline ✓")
            } else {
                _toastEvents.tryEmit(res.exceptionOrNull()?.message ?: "Sin conexión para descargar pista")
            }
        }
    }

    fun downloadMusicCategory(category: com.quevaprimero.app.audio.MusicCategory) {
        viewModelScope.launch {
            val res = ambientMusic.downloadCategory(category)
            res.onSuccess { count ->
                _toastEvents.tryEmit(
                    if (count > 0) "✓ $count pista(s) de '${category.title}' descargadas offline"
                    else "Ya tienes todas las pistas de esta categoría ✓"
                )
            }.onFailure {
                _toastEvents.tryEmit("No se pudieron descargar pistas. Revisa tu conexión.")
            }
        }
    }

    fun importLocalMusicUris(uris: List<Uri>) {
        viewModelScope.launch {
            val added = ambientMusic.importLocalAudioUris(uris)
            _toastEvents.tryEmit(
                if (added > 0) "✓ $added canción(es) agregada(s) a Tu Música"
                else "No se agregaron canciones nuevas"
            )
        }
    }

    fun importLocalMusicFolder(treeUri: Uri) {
        viewModelScope.launch {
            val added = ambientMusic.importLocalFolder(treeUri)
            _toastEvents.tryEmit(
                if (added > 0) "✓ $added canción(es) importada(s) de tu carpeta"
                else "No se encontraron archivos de audio nuevos en esa carpeta"
            )
        }
    }

    fun removeMusicTrack(trackId: String) {
        ambientMusic.removeDownloadedTrack(trackId)
        _toastEvents.tryEmit("Descarga eliminada")
    }

    fun clearMusicDownloads() {
        ambientMusic.clearDownloadedCache()
        _toastEvents.tryEmit("Pistas descargadas liberadas")
    }

    fun removeLocalMusicTrack(trackId: String) {
        ambientMusic.removeLocalTrack(trackId)
        _toastEvents.tryEmit("Canción quitada de la lista")
    }

    fun clearLocalMusicTracks() {
        ambientMusic.clearLocalTracks()
        _toastEvents.tryEmit("Lista local vaciada")
    }

    private fun emitMedals(medals: List<MedalDefinition>) {
        medals.forEach { _newMedalEvents.tryEmit(it) }
    }
}
