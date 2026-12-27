package com.quevaprimero.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.quevaprimero.app.data.seed.MedalDefinition
import com.quevaprimero.app.ui.screens.CalmPauseScreen
import com.quevaprimero.app.ui.screens.CelebrationScreen
import com.quevaprimero.app.ui.screens.GlossaryScreen
import com.quevaprimero.app.ui.screens.HomeScreen
import com.quevaprimero.app.ui.screens.MedalsScreen
import com.quevaprimero.app.ui.screens.NotebookScreen
import com.quevaprimero.app.ui.screens.OnboardingScreen
import com.quevaprimero.app.ui.screens.PlanScreen
import com.quevaprimero.app.ui.screens.ReaderScreen
import com.quevaprimero.app.ui.screens.SearchScreen
import com.quevaprimero.app.ui.screens.SettingsScreen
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
            QueVaPrimeroTheme(darkTheme = prefs.kindleModeEnabled && prefs.readerTheme.key == "AMOLED_KINDLE") {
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
    const val NOTEBOOK = "notebook"
    const val MEDALS = "medals"
    const val READER = "reader"
    const val SEARCH = "search"
    const val GLOSSARY = "glossary"
    const val SETTINGS = "settings"
    const val CELEBRATION = "celebration"
}

@Composable
private fun QueVaPrimeroRoot(
    viewModel: MainViewModel,
    openContinueDirectly: Boolean,
    onConsumeOpenContinue: () -> Unit
) {
    val isBibleReady by viewModel.isBibleReady.collectAsState()
    val prefs by viewModel.preferences.collectAsState()
    val showCalmPause by viewModel.showCalmPause.collectAsState()
    val isComeback by viewModel.isComebackSession.collectAsState()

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
    val ttsState by viewModel.ttsState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var newlyUnlockedMedal by remember { mutableStateOf<MedalDefinition?>(null) }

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
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(14.dp))
                Text("Preparando QueVaPrimero (VBL offline)...", style = MaterialTheme.typography.bodyMedium)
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
        Triple(Routes.NOTEBOOK, "Cuaderno", Icons.Default.Book),
        Triple(Routes.MEDALS, "Medallas", Icons.Default.EmojiEvents)
    )
    val showBottomBar = currentRoute in bottomTabs.map { it.first }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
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
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(if (showBottomBar) innerPadding else androidx.compose.foundation.layout.PaddingValues())
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    prefs = prefs,
                    progressList = progressList,
                    activityDays = activityDays,
                    unlockedMedalCount = unlockedMedals.size,
                    isComeback = isComeback,
                    onContinueReading = { b, c, u ->
                        viewModel.openReading(b, c, u)
                        navController.navigate(Routes.READER)
                    },
                    onOpenSearch = { navController.navigate(Routes.SEARCH) },
                    onOpenGlossary = { navController.navigate(Routes.GLOSSARY) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenPlan = { navController.navigate(Routes.PLAN) },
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

            composable(Routes.NOTEBOOK) {
                NotebookScreen(
                    highlights = highlights,
                    notes = notes,
                    reflections = reflections,
                    quickThoughts = quickThoughts,
                    onOpenPassage = { b, c ->
                        viewModel.openReading(b, c, 0)
                        navController.navigate(Routes.READER)
                    },
                    onDeleteNote = viewModel::deleteNote,
                    onDeleteThought = viewModel::deleteQuickThought,
                    onExportMarkdown = {
                        exportMarkdownLauncher.launch("QueVaPrimero_Cuaderno_$dateTag.md")
                    }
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
                    comebackCount = prefs.comebackCount
                )
            }

            composable(Routes.READER) {
                ReaderScreen(
                    state = readerState,
                    prefs = prefs,
                    ttsState = ttsState,
                    onBack = {
                        viewModel.tts.stop()
                        navController.popBackStack()
                    },
                    onSelectUnit = { idx ->
                        viewModel.openReading(readerState.bookId, readerState.chapter, idx)
                    },
                    onNextUnit = {
                        val moved = viewModel.goToNextUnit()
                        if (!moved) navController.navigate(Routes.CELEBRATION)
                    },
                    onPrevUnit = { viewModel.goToPreviousUnit() },
                    onMarkCompleted = {
                        viewModel.markCurrentUnitComplete(
                            onPlanCompleted = { navController.navigate(Routes.CELEBRATION) }
                        )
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
                    results = searchResults,
                    onQueryChange = viewModel::updateSearch,
                    onOpenPassage = { b, c ->
                        viewModel.openReading(b, c, 0)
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
                    onBack = { navController.popBackStack() },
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
                    onExportJsonBackup = {
                        exportJsonLauncher.launch("QueVaPrimero_Respaldo_$dateTag.qvp.json")
                    },
                    onImportJsonBackup = {
                        importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                    }
                )
            }

            composable(Routes.CELEBRATION) {
                val completedChapters = progressList.map { "${it.bookId}:${it.chapter}" }.toSet().size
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

    // Celebratory Medal Unlocked Dialog
    newlyUnlockedMedal?.let { medal ->
        AlertDialog(
            onDismissRequest = { newlyUnlockedMedal = null },
            title = { Text("${medal.emoji} ¡Nueva Medalla!") },
            text = {
                Column {
                    Text(medal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(medal.subtitle)
                }
            },
            confirmButton = {
                Button(onClick = { newlyUnlockedMedal = null }) { Text("¡Seguir adelante!") }
            }
        )
    }
}
