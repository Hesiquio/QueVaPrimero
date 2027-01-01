package com.quevaprimero.app

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.quevaprimero.app.data.seed.FullBibleCatalog
import com.quevaprimero.app.data.seed.MedalDefinition
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import com.quevaprimero.app.share.VerseImageSharer
import com.quevaprimero.app.ui.screens.AmbientMusicScreen
import com.quevaprimero.app.ui.screens.BibleBrowserScreen
import com.quevaprimero.app.ui.screens.CalmPauseScreen
import com.quevaprimero.app.ui.screens.CelebrationScreen
import com.quevaprimero.app.ui.screens.GlossaryScreen
import com.quevaprimero.app.ui.screens.HomeScreen
import com.quevaprimero.app.ui.screens.MedalsScreen
import com.quevaprimero.app.ui.screens.NotebookScreen
import com.quevaprimero.app.ui.screens.OnboardingScreen
import com.quevaprimero.app.ui.screens.PlanScreen
import com.quevaprimero.app.ui.screens.PulpitModeScreen
import com.quevaprimero.app.ui.screens.ReaderScreen
import com.quevaprimero.app.ui.screens.SearchScreen
import com.quevaprimero.app.ui.screens.SettingsScreen
import com.quevaprimero.app.ui.screens.StudyEditorScreen
import com.quevaprimero.app.ui.screens.StudyPacksScreen
import com.quevaprimero.app.ui.screens.StudyWorkshopListScreen
import com.quevaprimero.app.ui.theme.QueVaPrimeroTheme
import com.quevaprimero.app.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val openContinueDirectly = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent?.getBooleanExtra(EXTRA_OPEN_CONTINUE, false) == true) {
            openContinueDirectly.value = true
        }

        setContent {
            val prefs by viewModel.preferences.collectAsState()
            val isAmoledDark = prefs.kindleModeEnabled && prefs.readerTheme.key == "AMOLED_KINDLE"

            DisposableEffect(isAmoledDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isAmoledDark) {
                        SystemBarStyle.dark(AndroidColor.BLACK)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isAmoledDark) {
                        SystemBarStyle.dark(AndroidColor.BLACK)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            QueVaPrimeroTheme(darkTheme = isAmoledDark) {
                QueVaPrimeroRoot(
                    viewModel = viewModel,
                    openContinueDirectly = openContinueDirectly.value,
                    onConsumeOpenContinue = { openContinueDirectly.value = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_CONTINUE, false)) {
            openContinueDirectly.value = true
        }
    }

    companion object {
        const val EXTRA_OPEN_CONTINUE = "extra_open_continue"
    }
}

private object Routes {
    const val HOME = "home"
    const val PLAN = "plan"
    const val BIBLE = "bible"
    const val NOTEBOOK = "notebook"
    const val MEDALS = "medals"
    const val READER = "reader"
    const val SEARCH = "search"
    const val GLOSSARY = "glossary"
    const val SETTINGS = "settings"
    const val PACKS = "packs"
    const val MUSIC = "music"
    const val WORKSHOP = "workshop"
    const val STUDY_EDITOR = "study_editor"
    const val PULPIT = "pulpit"
    const val CELEBRATION = "celebration"
}

@Composable
private fun QueVaPrimeroRoot(
    viewModel: MainViewModel,
    openContinueDirectly: Boolean,
    onConsumeOpenContinue: () -> Unit
) {
    val context = LocalContext.current
    val isBibleReady by viewModel.isBibleReady.collectAsState()
    val prefs by viewModel.preferences.collectAsState()
    val showCalmPause by viewModel.showCalmPause.collectAsState()
    val isComeback by viewModel.isComebackSession.collectAsState()
    val dailyVerse by viewModel.dailyVerse.collectAsState()

    val readerState by viewModel.readerState.collectAsState()
    val progressList by viewModel.readingProgress.collectAsState()
    val highlights by viewModel.highlights.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val quickThoughts by viewModel.quickThoughts.collectAsState()
    val reflections by viewModel.reflections.collectAsState()
    val quizzes by viewModel.quizAnswers.collectAsState()
    val activityDays by viewModel.activityDays.collectAsState()
    val unlockedMedals by viewModel.unlockedMedals.collectAsState()
    val glossaryLookups by viewModel.glossaryLookups.collectAsState()
    val studies by viewModel.studies.collectAsState()
    val editingStudy by viewModel.editingStudy.collectAsState()
    val pulpitStudy by viewModel.pulpitStudy.collectAsState()
    val packState by viewModel.packState.collectAsState()
    val ttsState by viewModel.ttsState.collectAsState()
    val musicState by viewModel.musicState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchScope by viewModel.searchScope.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val availableUpdate by viewModel.availableUpdate.collectAsState()
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var newlyUnlockedMedal by remember { mutableStateOf<MedalDefinition?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    val dateTag = remember { SimpleDateFormat("yyyyMMdd", Locale.US).format(Date()) }

    val exportMarkdownLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri != null) viewModel.exportMarkdown(uri)
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportJsonBackup(uri)
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importJsonBackup(uri)
    }

    val importStudyLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importStudyFromUri(uri)
    }

    val pickMusicFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) viewModel.importLocalMusicFolder(treeUri)
    }

    val pickMusicSongsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.importLocalMusicUris(uris)
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.newMedalEvents.collect { medal ->
            newlyUnlockedMedal = medal
        }
    }

    if (!isBibleReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(14.dp))
                Text("Preparando Biblia completa (VBL offline)...", style = MaterialTheme.typography.bodyMedium)
            }
        }
        return
    }

    if (!prefs.onboardingCompleted) {
        OnboardingScreen(onFinish = viewModel::completeOnboarding)
        return
    }

    if (showCalmPause) {
        CalmPauseScreen(
            isKindleMode = prefs.kindleModeEnabled,
            onContinue = viewModel::dismissCalmPause
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    // Handle 1-tap open from Glance Home Screen Widget or Daily Notification
    LaunchedEffect(openContinueDirectly, isBibleReady) {
        if (openContinueDirectly && isBibleReady) {
            viewModel.openReading(prefs.lastBookId, prefs.lastChapter, prefs.lastUnitIndex, savePosition = false)
            navController.navigate(Routes.READER) { launchSingleTop = true }
            onConsumeOpenContinue()
        }
    }

    val bottomTabs = listOf(
        Triple(Routes.HOME, "Inicio", Icons.Default.Home),
        Triple(Routes.PLAN, "Plan", Icons.Default.Map),
        Triple(Routes.BIBLE, "Biblia", Icons.AutoMirrored.Filled.MenuBook),
        Triple(Routes.NOTEBOOK, "Cuaderno", Icons.Default.Book),
        Triple(Routes.MEDALS, "Medallas", Icons.Default.EmojiEvents)
    )
    val showBottomBar = currentRoute in bottomTabs.map { it.first }
    val showGlobalMiniMusicBar = musicState.currentTrackId != null &&
        currentRoute != Routes.READER &&
        currentRoute != Routes.MUSIC &&
        currentRoute != Routes.PULPIT
    val activeTranslationShort = viewModel.packManager.getTranslationShortLabel(prefs.activeTranslationId)

    Scaffold(
        contentWindowInsets = if (showBottomBar) WindowInsets.safeDrawing else WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar || showGlobalMiniMusicBar) {
                Column(
                    modifier = if (!showBottomBar) Modifier.navigationBarsPadding() else Modifier
                ) {
                    if (showGlobalMiniMusicBar) {
                        GlobalMiniMusicBar(
                            musicState = musicState,
                            onOpenLibrary = { navController.navigate(Routes.MUSIC) { launchSingleTop = true } },
                            onTogglePlayPause = { viewModel.ambientMusic.togglePlayPause() },
                            onNext = { viewModel.ambientMusic.playNext() },
                            onStop = { viewModel.ambientMusic.stop() }
                        )
                    }
                    if (showBottomBar) {
                        NavigationBar {
                            bottomTabs.forEach { (route, label, icon) ->
                                NavigationBarItem(
                                    selected = currentRoute == route,
                                    onClick = {
                                        if (currentRoute != route) {
                                            navController.navigate(route) {
                                                popUpTo(Routes.HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val hostPadding = when {
            showBottomBar -> innerPadding
            showGlobalMiniMusicBar -> PaddingValues(bottom = innerPadding.calculateBottomPadding())
            else -> PaddingValues()
        }
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(hostPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    prefs = prefs,
                    dailyVerse = dailyVerse,
                    progressList = progressList,
                    activityDays = activityDays,
                    unlockedMedalCount = unlockedMedals.size,
                    studiesCount = studies.size,
                    isComeback = isComeback,
                    availableUpdate = availableUpdate,
                    musicState = musicState,
                    onOpenUpdateDialog = { showUpdateDialog = true },
                    onOpenMusicLibrary = { navController.navigate(Routes.MUSIC) },
                    onToggleMusicPlayPause = { viewModel.ambientMusic.togglePlayPause() },
                    onContinueReading = { b, c, u, v ->
                        viewModel.openReading(b, c, u, targetVerse = v)
                        navController.navigate(Routes.READER)
                    },
                    onShuffleDailyVerse = viewModel::shuffleDailyVerse,
                    onCopyToast = viewModel::showToast,
                    onOpenSearch = { navController.navigate(Routes.SEARCH) },
                    onOpenGlossary = { navController.navigate(Routes.GLOSSARY) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenPlan = { navController.navigate(Routes.PLAN) },
                    onOpenWorkshop = { navController.navigate(Routes.WORKSHOP) },
                    onOpenCelebration = { navController.navigate(Routes.CELEBRATION) },
                    onToggleKindle = viewModel::setKindleMode
                )
            }

            composable(Routes.PLAN) {
                PlanScreen(
                    progressList = progressList,
                    currentBookId = prefs.lastBookId,
                    currentChapter = prefs.lastChapter,
                    onOpenChapter = { b, c ->
                        viewModel.openReading(b, c, 0)
                        navController.navigate(Routes.READER)
                    }
                )
            }

            composable(Routes.BIBLE) {
                BibleBrowserScreen(
                    progressList = progressList,
                    onOpenChapter = { b, c, v ->
                        viewModel.openReading(b, c, 0, targetVerse = v)
                        navController.navigate(Routes.READER)
                    }
                )
            }

            composable(Routes.NOTEBOOK) {
                NotebookScreen(
                    highlights = highlights,
                    notes = notes,
                    reflections = reflections,
                    quickThoughts = quickThoughts,
                    onOpenPassage = { b, c, v ->
                        viewModel.openReading(b, c, 0, targetVerse = v)
                        navController.navigate(Routes.READER)
                    },
                    onDeleteNote = viewModel::deleteNote,
                    onDeleteThought = viewModel::deleteQuickThought,
                    onExportMarkdown = {
                        exportMarkdownLauncher.launch("QueVaPrimero_Cuaderno_$dateTag.md")
                    },
                    onShareMarkdown = { viewModel.shareMarkdownDirectly(context) }
                )
            }

            composable(Routes.MEDALS) {
                MedalsScreen(
                    unlockedMedals = unlockedMedals,
                    progressList = progressList,
                    activityDays = activityDays,
                    highlights = highlights,
                    notes = notes,
                    reflections = reflections,
                    quickThoughts = quickThoughts,
                    quizzes = quizzes,
                    glossaryLookups = glossaryLookups,
                    studiesCount = studies.size,
                    comebackCount = prefs.comebackCount,
                    onOpenPromiseChapter = { b, c, v ->
                        viewModel.openReading(b, c, 0, targetVerse = v)
                        navController.navigate(Routes.READER)
                    },
                    onCopyToast = viewModel::showToast
                )
            }

            composable(Routes.READER) {
                ReaderScreen(
                    state = readerState,
                    prefs = prefs,
                    ttsState = ttsState,
                    musicState = musicState,
                    packManager = viewModel.packManager,
                    activeTranslationLabel = activeTranslationShort,
                    onBack = {
                        viewModel.tts.stop()
                        navController.popBackStack()
                    },
                    onOpenMusicLibrary = { navController.navigate(Routes.MUSIC) },
                    onToggleMusicPlayPause = { viewModel.ambientMusic.togglePlayPause() },
                    onMusicNext = { viewModel.ambientMusic.playNext() },
                    onMusicPrev = { viewModel.ambientMusic.playPrevious() },
                    onMusicStop = { viewModel.ambientMusic.stop() },
                    onMusicVolumeChange = { viewModel.ambientMusic.setVolume(it) },
                    onSelectUnit = { idx ->
                        viewModel.openReading(readerState.bookId, readerState.chapter, idx)
                    },
                    onNextUnit = {
                        val moved = viewModel.goToNextUnit()
                        if (!moved) navController.navigate(Routes.CELEBRATION)
                    },
                    onPrevUnit = { viewModel.goToPreviousUnit() },
                    onMarkCompleted = {
                        viewModel.toggleCurrentUnitComplete(
                            onPlanCompleted = { navController.navigate(Routes.CELEBRATION) }
                        )
                    },
                    onCopyToast = viewModel::showToast,
                    onOpenPacksSettings = { navController.navigate(Routes.PACKS) },
                    onStartStudyWithVerse = { verse, words, xrefs ->
                        viewModel.startStudyFromVerse(verse, words, xrefs)
                        navController.navigate(Routes.STUDY_EDITOR)
                    },
                    onToggleHighlight = viewModel::toggleHighlight,
                    onSaveNote = { v, txt -> viewModel.saveNote(v, txt) },
                    onAddQuickThought = viewModel::addQuickThought,
                    onSaveReflection = viewModel::saveReflection,
                    onSubmitQuiz = viewModel::submitQuizAnswer,
                    onLookupGlossary = viewModel::recordGlossaryLookup,
                    onJumpToBookChapter = { b, c -> viewModel.openReading(b, c, 0) },
                    onToggleTts = { verses, start -> viewModel.tts.togglePlayPause(verses, start) },
                    onTtsNext = { viewModel.tts.nextVerse() },
                    onTtsPrev = { viewModel.tts.previousVerse() },
                    onTtsSpeed = viewModel::setTtsSpeed,
                    onToggleKindle = viewModel::setKindleMode,
                    onSelectTheme = viewModel::setReaderTheme,
                    onToggleTapPaginate = viewModel::setTapToPaginate,
                    onToggleDisableAnimations = viewModel::setDisableAnimations,
                    onBrightnessChange = viewModel::setReaderBrightness,
                    onToggleImmersive = viewModel::setImmersiveReader,
                    onToggleAdhdFocus = viewModel::setAdhdFocusMode,
                    onToggleMicroBlocks = viewModel::setMicroBlocks,
                    onSelectFont = viewModel::setFontOption,
                    onFontSizeChange = viewModel::setFontSize,
                    onLineHeightChange = viewModel::setLineHeight
                )
            }

            composable(Routes.SEARCH) {
                SearchScreen(
                    query = searchQuery,
                    scope = searchScope,
                    results = searchResults,
                    onQueryChange = viewModel::updateSearch,
                    onScopeChange = viewModel::updateSearchScope,
                    onOpenPassage = { b, c, v ->
                        viewModel.openReading(b, c, 0, targetVerse = v)
                        navController.navigate(Routes.READER)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.GLOSSARY) {
                GlossaryScreen(
                    onLookupTerm = viewModel::recordGlossaryLookup,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    prefs = prefs,
                    installedPacksCount = packState.installedIds.size,
                    activeTranslationLabel = activeTranslationShort,
                    availableUpdate = availableUpdate,
                    isCheckingUpdate = isCheckingUpdate,
                    onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
                    onOpenUpdateDialog = { showUpdateDialog = true },
                    onBack = { navController.popBackStack() },
                    onOpenStudyPacks = { navController.navigate(Routes.PACKS) },
                    onOpenMusicLibrary = { navController.navigate(Routes.MUSIC) },
                    onToast = viewModel::showToast,
                    onToggleKindle = viewModel::setKindleMode,
                    onSelectTheme = viewModel::setReaderTheme,
                    onSelectFont = viewModel::setFontOption,
                    onToggleAdhdFocus = viewModel::setAdhdFocusMode,
                    onToggleMicroBlocks = viewModel::setMicroBlocks,
                    onToggleCalmPause = viewModel::setCalmPause,
                    onWeeklyGoalChange = viewModel::setWeeklyGoal,
                    onReminderChange = viewModel::setReminder,
                    onExportMarkdown = {
                        exportMarkdownLauncher.launch("QueVaPrimero_Cuaderno_$dateTag.md")
                    },
                    onShareMarkdown = { viewModel.shareMarkdownDirectly(context) },
                    onExportJsonBackup = {
                        exportJsonLauncher.launch("QueVaPrimero_Respaldo_$dateTag.qvp.json")
                    },
                    onImportJsonBackup = {
                        importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                    }
                )
            }

            composable(Routes.PACKS) {
                StudyPacksScreen(
                    catalog = viewModel.packManager.catalog,
                    packState = packState,
                    activeTranslationId = prefs.activeTranslationId,
                    installedTranslations = viewModel.packManager.getInstalledReadableTranslations(),
                    onSelectActiveTranslation = viewModel::setActiveTranslation,
                    onDownloadPack = viewModel::downloadPack,
                    onRemovePack = viewModel::removePack,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.MUSIC) {
                AmbientMusicScreen(
                    musicState = musicState,
                    onBack = { navController.popBackStack() },
                    onPlayCatalogTrack = { viewModel.ambientMusic.playCatalogTrack(it) },
                    onDownloadCatalogTrack = viewModel::downloadMusicTrack,
                    onDownloadCategory = viewModel::downloadMusicCategory,
                    onRemoveCatalogTrack = viewModel::removeMusicTrack,
                    onClearDownloads = viewModel::clearMusicDownloads,
                    onPickLocalFolder = { pickMusicFolderLauncher.launch(null) },
                    onPickLocalSongs = { pickMusicSongsLauncher.launch(arrayOf("audio/*")) },
                    onPlayLocalTrack = { viewModel.ambientMusic.playLocalTrack(it) },
                    onPlayAllLocal = { viewModel.ambientMusic.playAllLocalTracks() },
                    onRemoveLocalTrack = viewModel::removeLocalMusicTrack,
                    onClearLocalTracks = viewModel::clearLocalMusicTracks,
                    onTogglePlayPause = { viewModel.ambientMusic.togglePlayPause() },
                    onNext = { viewModel.ambientMusic.playNext() },
                    onPrevious = { viewModel.ambientMusic.playPrevious() },
                    onStop = { viewModel.ambientMusic.stop() },
                    onVolumeChange = { viewModel.ambientMusic.setVolume(it) },
                    onCycleMode = { viewModel.ambientMusic.cyclePlaybackMode() }
                )
            }

            composable(Routes.WORKSHOP) {
                StudyWorkshopListScreen(
                    studies = studies,
                    onBack = { navController.popBackStack() },
                    onCreateNew = {
                        viewModel.startBlankStudy()
                        navController.navigate(Routes.STUDY_EDITOR)
                    },
                    onOpenStudy = { st ->
                        viewModel.openStudyForEditing(st)
                        navController.navigate(Routes.STUDY_EDITOR)
                    },
                    onOpenPulpit = { st ->
                        viewModel.openStudyInPulpit(st)
                        navController.navigate(Routes.PULPIT)
                    },
                    onDeleteStudy = viewModel::deleteStudy,
                    onImportStudyFile = {
                        importStudyLauncher.launch(arrayOf("application/json", "*/*"))
                    }
                )
            }

            composable(Routes.STUDY_EDITOR) {
                StudyEditorScreen(
                    initialStudy = editingStudy,
                    onBack = { navController.popBackStack() },
                    onSave = viewModel::saveStudy,
                    onOpenPulpit = { st ->
                        viewModel.openStudyInPulpit(st)
                        navController.navigate(Routes.PULPIT)
                    }
                )
            }

            composable(Routes.PULPIT) {
                PulpitModeScreen(
                    study = pulpitStudy,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CELEBRATION) {
                val completedChapters = progressList
                    .filter { StudyPlanCatalog.isInGuidedPlan(it.bookId) }
                    .map { "${it.bookId}:${it.chapter}" }
                    .toSet().size
                CelebrationScreen(
                    completedChaptersCount = completedChapters,
                    daysCount = activityDays.size,
                    highlightsCount = highlights.size,
                    notesCount = notes.size,
                    reflectionsCount = reflections.size,
                    medalsCount = unlockedMedals.size,
                    onExportMarkdown = {
                        exportMarkdownLauncher.launch("QueVaPrimero_Libro_de_Estudio_$dateTag.md")
                    },
                    onStartSecondPass = {
                        viewModel.openReading("1JN", 1, 0)
                        navController.navigate(Routes.READER)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }

    // Celebratory Medal Unlocked Dialog with Promise & Hope Verse
    newlyUnlockedMedal?.let { medal ->
        AlertDialog(
            onDismissRequest = { newlyUnlockedMedal = null },
            title = { Text("${medal.emoji} ¡Nueva Medalla!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(medal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(medal.subtitle, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "✨ Promesa de esperanza · ${medal.promiseRef} (VBL)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "“${medal.promiseText}”",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic
                    )
                    Text(
                        medal.hopeNote,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        StudyPlanCatalog.PROMISE_HOPE_DISCLAIMER,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val bName = FullBibleCatalog.getBookOrDefault(medal.promiseBookId).name
                                VerseImageSharer.shareCustomVerseAsImage(
                                    context = context,
                                    bookId = medal.promiseBookId,
                                    bookName = bName,
                                    chapter = medal.promiseChapter,
                                    verseNumber = medal.promiseVerse,
                                    text = medal.promiseText,
                                    subtitle = "Promesa de esperanza · ${medal.title}"
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Compartir tarjeta", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { newlyUnlockedMedal = null }) { Text("¡Amén, seguir!") }
            },
            dismissButton = {
                TextButton(onClick = {
                    val b = medal.promiseBookId
                    val c = medal.promiseChapter
                    val v = medal.promiseVerse
                    newlyUnlockedMedal = null
                    viewModel.openReading(b, c, 0, targetVerse = v)
                    navController.navigate(Routes.READER)
                }) { Text("Leer capítulo") }
            }
        )
    }

    // In-App Update Dialog (links directly to signed GitHub Release APK)
    if (showUpdateDialog && availableUpdate != null) {
        val update = availableUpdate!!
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            title = { Text("✨ Nueva versión v${update.latestVersion}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        update.releaseTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Versión instalada: v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (update.releaseNotes.isNotBlank()) {
                        Text(
                            update.releaseNotes,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        "Al instalar el APK encima de tu app actual, conservas todos tus resaltados, notas, estudios y medallas.",
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.releasePageUrl)))
                            }.onFailure {
                                viewModel.showToast("No se pudo abrir la página de GitHub")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver novedades en GitHub", style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showUpdateDialog = false
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.directApkUrl)))
                    }.onFailure {
                        viewModel.showToast("No se pudo iniciar la descarga del APK")
                    }
                }) { Text("Descargar APK") }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateDialog = false }) { Text("Más tarde") }
            }
        )
    }
}

@Composable
private fun GlobalMiniMusicBar(
    musicState: com.quevaprimero.app.audio.AmbientMusicState,
    onOpenLibrary: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenLibrary)
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = musicState.currentTrackTitle ?: "Música devocional",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (musicState.isPlaying) {
                            "Sonando · toca para abrir biblioteca"
                        } else {
                            "En pausa · toca para abrir biblioteca"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        if (musicState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (musicState.isPlaying) "Pausar música" else "Reanudar música",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(
                        Icons.Default.SkipNext,
                        contentDescription = "Siguiente pista",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onStop) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Detener música",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

