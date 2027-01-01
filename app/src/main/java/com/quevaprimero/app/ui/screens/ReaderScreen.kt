package com.quevaprimero.app.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.quevaprimero.app.data.db.HighlightColor
import com.quevaprimero.app.data.db.NoteEntity
import com.quevaprimero.app.data.db.VerseEntity
import com.quevaprimero.app.data.prefs.ReaderFontOption
import com.quevaprimero.app.data.prefs.ReaderThemeMode
import com.quevaprimero.app.data.prefs.UserPreferences
import com.quevaprimero.app.data.seed.GlossaryTerm
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import com.quevaprimero.app.share.VerseImageSharer
import com.quevaprimero.app.tts.TtsUiState
import com.quevaprimero.app.ui.theme.ReaderPalette
import com.quevaprimero.app.ui.theme.toFontFamily
import com.quevaprimero.app.ui.theme.toPalette
import com.quevaprimero.app.ui.viewmodel.ReaderScreenState

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReaderScreen(
    state: ReaderScreenState,
    prefs: UserPreferences,
    ttsState: TtsUiState,
    musicState: com.quevaprimero.app.audio.AmbientMusicState,
    packManager: com.quevaprimero.app.data.packs.StudyPackManager,
    activeTranslationLabel: String,
    onBack: () -> Unit,
    onOpenMusicLibrary: () -> Unit,
    onToggleMusicPlayPause: () -> Unit,
    onMusicNext: () -> Unit,
    onMusicPrev: () -> Unit,
    onMusicStop: () -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onSelectUnit: (Int) -> Unit,
    onNextUnit: () -> Unit,
    onPrevUnit: () -> Unit,
    onMarkCompleted: () -> Unit,
    onCopyToast: (String) -> Unit,
    onOpenPacksSettings: () -> Unit,
    onStartStudyWithVerse: (VerseEntity, List<com.quevaprimero.app.data.study.SavedOriginalWord>, String) -> Unit,
    onToggleHighlight: (VerseEntity, HighlightColor?) -> Unit,
    onSaveNote: (VerseEntity, String) -> Unit,
    onAddQuickThought: (String, Int?) -> Unit,
    onSaveReflection: (String, String) -> Unit,
    onSubmitQuiz: (String, Int, Int) -> Unit,
    onLookupGlossary: (String) -> Unit,
    onJumpToBookChapter: (String, Int) -> Unit,
    onToggleTts: (List<VerseEntity>, Int?) -> Unit,
    onTtsNext: () -> Unit,
    onTtsPrev: () -> Unit,
    onTtsSpeed: (Float) -> Unit,
    onToggleKindle: (Boolean) -> Unit,
    onSelectTheme: (ReaderThemeMode) -> Unit,
    onToggleTapPaginate: (Boolean) -> Unit,
    onToggleDisableAnimations: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onToggleImmersive: (Boolean) -> Unit,
    onToggleAdhdFocus: (Boolean) -> Unit,
    onToggleMicroBlocks: (Boolean) -> Unit,
    onSelectFont: (ReaderFontOption) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onLineHeightChange: (Float) -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val palette = prefs.readerTheme.toPalette()
    val fontFamily = prefs.fontOption.toFontFamily()
    val currentUnit = state.unitsInChapter.getOrNull(state.unitIndex)
    val guide = remember(state.bookId, state.chapter) {
        StudyPlanCatalog.getStudyGuide(state.bookId, state.chapter)
    }
    val book = remember(state.bookId) { StudyPlanCatalog.getBook(state.bookId) }

    var selectedVerse by remember(state.bookId, state.chapter, state.unitIndex) {
        mutableStateOf<VerseEntity?>(null)
    }
    var focusedVerseNumber by remember(state.bookId, state.chapter, state.unitIndex, state.targetVerse) {
        mutableStateOf<Int?>(state.targetVerse ?: state.visibleVerses.firstOrNull()?.verse)
    }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showNoteDialogFor by remember { mutableStateOf<VerseEntity?>(null) }
    var exegesisVerse by remember { mutableStateOf<VerseEntity?>(null) }
    var showQuickThoughtDialog by remember { mutableStateOf(false) }
    var activeGlossaryTerm by remember { mutableStateOf<GlossaryTerm?>(null) }
    var showTtsControls by remember { mutableStateOf(false) }
    var showMusicControls by remember { mutableStateOf(false) }
    var chromeVisible by remember { mutableStateOf(true) }

    val shouldHideBars = prefs.immersiveReader && !showAppearanceSheet && exegesisVerse == null

    // Apply dedicated reader brightness & immersive Kindle fullscreen cleanly
    DisposableEffect(activity, prefs.readerBrightness, shouldHideBars) {
        val window = activity?.window
        val prevBrightness = window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        if (window != null) {
            if (prefs.readerBrightness >= 0f) {
                val lp = window.attributes
                lp.screenBrightness = prefs.readerBrightness.coerceIn(0.05f, 1.0f)
                window.attributes = lp
            }
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (shouldHideBars) {
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            if (window != null) {
                val lp = window.attributes
                lp.screenBrightness = prevBrightness
                window.attributes = lp
                WindowCompat.getInsetsController(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Sync focused verse with active TTS utterance
    LaunchedEffect(ttsState.currentVerseNumber) {
        if (ttsState.currentVerseNumber != null) {
            focusedVerseNumber = ttsState.currentVerseNumber
        }
    }

    val detectedTerms = remember(state.visibleVerses) {
        val combined = state.visibleVerses.joinToString(" ") { it.text }
        StudyPlanCatalog.findTermsInText(combined).take(6)
    }

    // For Kindle Tap-to-Paginate mode: split visible verses into clean pages
    val versesPerPage = remember(prefs.fontSizeSp) {
        when {
            prefs.fontSizeSp >= 25f -> 3
            prefs.fontSizeSp >= 21f -> 4
            else -> 6
        }
    }
    val pages = remember(state.visibleVerses, versesPerPage) {
        if (state.visibleVerses.isEmpty()) emptyList()
        else state.visibleVerses.chunked(versesPerPage)
    }
    val initialPageForTarget = remember(pages, state.targetVerse) {
        val tv = state.targetVerse ?: return@remember 0
        pages.indexOfFirst { page -> page.any { it.verse == tv } }.coerceAtLeast(0)
    }
    var currentPageIndex by remember(state.bookId, state.chapter, state.unitIndex, pages.size, initialPageForTarget) {
        mutableIntStateOf(initialPageForTarget)
    }

    val listState = rememberLazyListState()
    val pageListState = rememberLazyListState()

    // Capture host Activity nav bar height before any ModalBottomSheet dialog opens
    val density = LocalDensity.current
    val hostNavBottomDp = with(density) {
        maxOf(
            WindowInsets.navigationBarsIgnoringVisibility.getBottom(this),
            WindowInsets.safeDrawing.getBottom(this)
        ).toDp()
    }

    // Auto-advance focused verse smoothly as the user scrolls in BOTH Continuous Scroll and Modo Libro
    val activeScrollState = if (prefs.tapToPaginate) pageListState else listState
    LaunchedEffect(activeScrollState, state.visibleVerses, prefs.adhdFocusMode) {
        if (!prefs.adhdFocusMode || state.visibleVerses.isEmpty()) return@LaunchedEffect
        val keyToVerse = state.visibleVerses.associate { it.verseKey to it.verse }
        snapshotFlow {
            val layout = activeScrollState.layoutInfo
            val targetOffset = (layout.viewportStartOffset + (layout.viewportEndOffset - layout.viewportStartOffset) * 0.28f).toInt()
            val visibleVerses = layout.visibleItemsInfo.filter { it.key in keyToVerse }
            visibleVerses.minByOrNull { item ->
                val center = item.offset + item.size / 2
                kotlin.math.abs(center - targetOffset)
            }?.key?.let { keyToVerse[it] }
        }.collect { autoVerse ->
            if (autoVerse != null && activeScrollState.isScrollInProgress && selectedVerse == null && !ttsState.isPlaying) {
                focusedVerseNumber = autoVerse
            }
        }
    }

    // Sync focused verse & scroll position to top when turning pages in Modo Libro
    LaunchedEffect(state.bookId, state.chapter, state.unitIndex, currentPageIndex, pages, prefs.tapToPaginate) {
        if (prefs.tapToPaginate && currentPageIndex in pages.indices) {
            pageListState.scrollToItem(0)
            val pageVerses = pages[currentPageIndex]
            if (focusedVerseNumber == null || pageVerses.none { it.verse == focusedVerseNumber }) {
                focusedVerseNumber = pageVerses.firstOrNull()?.verse
            }
        }
    }

    // Auto-scroll to requested targetVerse in continuous scroll mode
    LaunchedEffect(state.visibleVerses, state.targetVerse) {
        val tv = state.targetVerse ?: return@LaunchedEffect
        val idx = state.visibleVerses.indexOfFirst { it.verse == tv }
        if (idx >= 0) {
            focusedVerseNumber = tv
            // Account for optional header items above verses
            val headerOffset = if (state.unitsInChapter.size > 1) 2 else 1
            listState.scrollToItem((idx + headerOffset).coerceAtLeast(0))
        }
    }

    Scaffold(
        containerColor = palette.background,
        contentWindowInsets = if (shouldHideBars) WindowInsets(0) else WindowInsets.safeDrawing,
        topBar = {
            if (!shouldHideBars || chromeVisible) {
                Column(modifier = Modifier.background(palette.surface)) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = palette.surface,
                            titleContentColor = palette.textPrimary,
                            navigationIconContentColor = palette.textPrimary,
                            actionIconContentColor = palette.textPrimary
                        ),
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        },
                        title = {
                            Column {
                                Text(
                                    text = "${book.name} ${state.chapter}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = currentUnit?.let { "⏱️ ${it.estimatedMinutes} min · $activeTranslationLabel" } ?: activeTranslationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                if (musicState.currentTrackId != null) {
                                    showMusicControls = !showMusicControls
                                } else {
                                    onOpenMusicLibrary()
                                }
                            }) {
                                Icon(
                                    Icons.Default.MusicNote,
                                    contentDescription = "Ambiente musical",
                                    tint = if (musicState.isPlaying || showMusicControls) palette.accent else palette.textPrimary
                                )
                            }
                            IconButton(onClick = { showTtsControls = !showTtsControls }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Audio lectura offline",
                                    tint = if (ttsState.isPlaying || showTtsControls) palette.accent else palette.textPrimary
                                )
                            }
                            IconButton(onClick = { onToggleKindle(!prefs.kindleModeEnabled) }) {
                                Icon(
                                    Icons.Default.BatteryChargingFull,
                                    contentDescription = "Modo Libro ahorro de batería",
                                    tint = if (prefs.kindleModeEnabled) palette.accent else palette.textPrimary
                                )
                            }
                            IconButton(onClick = { showAppearanceSheet = true }) {
                                Icon(Icons.Default.FormatSize, contentDescription = "Tipografía, Modo Libro y Enfoque")
                            }
                        }
                    )
                    HorizontalDivider(color = palette.textSecondary.copy(alpha = 0.14f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onPrevUnit,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "← Anterior",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = if (state.isCurrentUnitCompleted) {
                                "✓ Cap. ${state.chapter}/${book.chapters}"
                            } else {
                                "Cap. ${state.chapter} / ${book.chapters}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isCurrentUnitCompleted) palette.accent else palette.textSecondary,
                            fontWeight = if (state.isCurrentUnitCompleted) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        TextButton(
                            onClick = onNextUnit,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Siguiente →",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    HorizontalDivider(color = palette.textSecondary.copy(alpha = 0.14f))
                }
            }
        },
        floatingActionButton = {
            if (selectedVerse == null) {
                SmallFloatingActionButton(
                    onClick = { showQuickThoughtDialog = true },
                    containerColor = palette.accent,
                    contentColor = if (palette.isDark) Color.Black else Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 2.dp
                    ),
                    modifier = Modifier
                        .padding(bottom = if (prefs.tapToPaginate && pages.isNotEmpty()) 52.dp else 0.dp)
                        .alpha(0.42f)
                ) {
                    Icon(
                        Icons.Default.Bolt,
                        contentDescription = "Capturar pensamiento rápido",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .background(palette.surface)
                    .then(
                        if (!shouldHideBars) Modifier.windowInsetsPadding(WindowInsets.navigationBarsIgnoringVisibility)
                        else Modifier
                    )
            ) {
                // Compact Ambient Music control bar (when active and expanded)
                if (showMusicControls && musicState.currentTrackId != null) {
                    HorizontalDivider(color = palette.textSecondary.copy(alpha = 0.2f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = musicState.currentTrackTitle.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onMusicPrev, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.SkipPrevious, contentDescription = "Pista anterior", tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = onToggleMusicPlayPause, modifier = Modifier.size(34.dp)) {
                                    Icon(
                                        if (musicState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = "Pausar o reproducir música",
                                        tint = palette.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(onClick = onMusicNext, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.SkipNext, contentDescription = "Siguiente pista", tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                                }
                                IconButton(
                                    onClick = {
                                        onMusicStop()
                                        showMusicControls = false
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = "Detener música", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                TextButton(
                                    onClick = onOpenMusicLibrary,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                ) {
                                    Text("Elegir", color = palette.accent, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Vol. ${(musicState.volume * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                            Slider(
                                value = musicState.volume,
                                onValueChange = onMusicVolumeChange,
                                valueRange = 0.05f..1.0f,
                                modifier = Modifier.weight(1f).height(28.dp)
                            )
                            IconButton(onClick = { showMusicControls = false }, modifier = Modifier.size(26.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Ocultar barra musical", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Offline synchronized TTS audio bar
                if (showTtsControls || ttsState.isPlaying) {
                    HorizontalDivider(color = palette.textSecondary.copy(alpha = 0.2f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onTtsPrev) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = palette.textPrimary)
                            }
                            IconButton(onClick = { onToggleTts(state.visibleVerses, focusedVerseNumber) }) {
                                Icon(
                                    if (ttsState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Reproducir o pausar",
                                    tint = palette.accent
                                )
                            }
                            IconButton(onClick = onTtsNext) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = palette.textPrimary)
                            }
                        }
                        Text(
                            text = ttsState.currentVerseNumber?.let { "Leyendo v.$it" } ?: "Audio offline",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = {
                                val nextSpeed = when {
                                    prefs.ttsSpeed < 0.9f -> 1.0f
                                    prefs.ttsSpeed < 1.15f -> 1.25f
                                    prefs.ttsSpeed < 1.4f -> 1.5f
                                    else -> 0.8f
                                }
                                onTtsSpeed(nextSpeed)
                            }) {
                                Text("${String.format("%.1f", prefs.ttsSpeed)}x", color = palette.accent)
                            }
                            IconButton(onClick = { showTtsControls = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar audio", tint = palette.textSecondary)
                            }
                        }
                    }
                }

                // Selected Verse Action Bar (4 Highlight Colors, Note, Copy, Share Card, TTS, Estudiar/Exégesis)
                selectedVerse?.let { v ->
                    val existingHighlight = state.highlights[v.verseKey]
                    HorizontalDivider(color = palette.textSecondary.copy(alpha = 0.25f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${v.bookName} ${v.chapter}:${v.verse}",
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = {
                                        exegesisVerse = v
                                        selectedVerse = null
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("🔎 Original / Exégesis", color = palette.accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { selectedVerse = null }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = palette.textSecondary)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HighlightColor.entries.forEach { color ->
                                val isSelected = existingHighlight?.colorKey == color.key
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable {
                                        onToggleHighlight(v, if (isSelected) null else color)
                                    }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(color.swatchHex))
                                            .then(
                                                if (isSelected) Modifier.border(2.5.dp, palette.textPrimary, CircleShape)
                                                else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Text("✓", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                    Text(
                                        text = color.label.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showNoteDialogFor = v },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(" Nota", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val text = "“${v.text}” — ${v.bookName} ${v.chapter}:${v.verse} (VBL) · QueVaPrimero"
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Versículo", text))
                                    onCopyToast("Versículo copiado ✓")
                                    selectedVerse = null
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(" Copiar", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    VerseImageSharer.shareVerseAsImage(context, v)
                                    selectedVerse = null
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                Text(" Tarjeta", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    showTtsControls = true
                                    onToggleTts(state.visibleVerses, v.verse)
                                    selectedVerse = null
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(" Oír", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (prefs.tapToPaginate && pages.isNotEmpty()) {
            // KINDLE TAP-TO-PAGINATE MODE (Zero scroll fatigue, tap left/right edges to turn pages)
            val totalPages = pages.size + 1 // Extra final page for Active Learning & Completion
            val safePage = currentPageIndex.coerceIn(0, totalPages - 1)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background)
                    .padding(padding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    if (safePage == 0 && state.unitsInChapter.size > 1) {
                        UnitSelectorRow(
                            units = state.unitsInChapter,
                            selectedIndex = state.unitIndex,
                            palette = palette,
                            onSelect = onSelectUnit
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    if (safePage < pages.size) {
                        val pageVerses = pages[safePage]
                        LazyColumn(
                            state = pageListState,
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (safePage == 0) {
                                item(key = "modo_libro_header") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = guide.title,
                                            fontFamily = fontFamily,
                                            fontSize = (prefs.fontSizeSp + 2f).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (prefs.adhdFocusMode) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = palette.surface,
                                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                                                modifier = Modifier.clickable { onToggleAdhdFocus(false) }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.Default.Visibility,
                                                        contentDescription = "Desactivar regla de enfoque",
                                                        tint = palette.accent,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        " Enfoque ON",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = palette.accent
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else if (prefs.adhdFocusMode) {
                                item(key = "modo_libro_focus_pill") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = palette.surface,
                                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                                            modifier = Modifier.clickable { onToggleAdhdFocus(false) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Visibility,
                                                    contentDescription = "Desactivar regla de enfoque",
                                                    tint = palette.accent,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    " Enfoque ON",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.accent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            items(pageVerses, key = { it.verseKey }) { verse ->
                                VerseItemRow(
                                    verse = verse,
                                    highlightColor = state.highlights[verse.verseKey]?.let { HighlightColor.fromKey(it.colorKey) },
                                    verseNotes = state.notes.filter { it.verseKey == verse.verseKey },
                                    palette = palette,
                                    fontFamily = fontFamily,
                                    fontSizeSp = prefs.fontSizeSp,
                                    lineHeightMult = prefs.lineHeightMultiplier,
                                    isDimmed = prefs.adhdFocusMode && focusedVerseNumber != null && focusedVerseNumber != verse.verse,
                                    isTtsActive = ttsState.isPlaying && ttsState.currentVerseNumber == verse.verse,
                                    isSelected = selectedVerse?.verseKey == verse.verseKey,
                                    onTap = {
                                        focusedVerseNumber = verse.verse
                                        selectedVerse = if (selectedVerse?.verseKey == verse.verseKey) null else verse
                                    }
                                )
                            }
                            item(key = "modo_libro_bottom_spacer") {
                                Spacer(modifier = Modifier.height(48.dp))
                            }
                        }
                    } else {
                        // Final page of Kindle tap mode: Active learning + completion
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ActiveLearningSection(
                                state = state,
                                guide = guide,
                                detectedTerms = detectedTerms,
                                palette = palette,
                                onSelectGlossaryTerm = {
                                    activeGlossaryTerm = it
                                    onLookupGlossary(it.id)
                                },
                                onSubmitQuiz = onSubmitQuiz,
                                onSaveReflection = onSaveReflection,
                                onJumpToBookChapter = onJumpToBookChapter,
                                onMarkCompleted = onMarkCompleted,
                                onNextUnit = onNextUnit,
                                onPrevUnit = onPrevUnit
                            )
                        }
                    }

                    // Kindle bottom page footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                if (safePage > 0) currentPageIndex = safePage - 1
                                else onPrevUnit()
                            }
                        ) {
                            Text("← Anterior", color = palette.textSecondary)
                        }
                        Text(
                            text = "Pág. ${safePage + 1} / $totalPages",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.clickable {
                                if (prefs.immersiveReader) chromeVisible = !chromeVisible
                            }
                        )
                        TextButton(
                            onClick = {
                                if (safePage + 1 < totalPages) currentPageIndex = safePage + 1
                                else onNextUnit()
                            }
                        ) {
                            Text("Siguiente →", color = palette.accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Invisible Kindle left/right edge tap zones for effortless one-handed page turning
                if (safePage < pages.size && selectedVerse == null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(34.dp)
                            .fillMaxHeight(0.75f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                if (safePage > 0) currentPageIndex = safePage - 1
                            }
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(34.dp)
                            .fillMaxHeight(0.75f)
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                if (safePage + 1 < totalPages) currentPageIndex = safePage + 1
                            }
                    )
                }
            }
        } else {
            // CONTINUOUS SCROLL READER MODE
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.background)
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Unit micro-block selector when chapter has multiple micro-units
                if (state.unitsInChapter.size > 1) {
                    item {
                        UnitSelectorRow(
                            units = state.unitsInChapter,
                            selectedIndex = state.unitIndex,
                            palette = palette,
                            onSelect = onSelectUnit
                        )
                    }
                }

                // Brief context header ("Antes de leer")
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.textSecondary.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = guide.title,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.accent,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (prefs.adhdFocusMode) palette.accent.copy(alpha = 0.14f) else Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (prefs.adhdFocusMode) palette.accent else palette.textSecondary.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier.clickable { onToggleAdhdFocus(!prefs.adhdFocusMode) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Visibility,
                                            contentDescription = "Alternar regla de enfoque",
                                            tint = if (prefs.adhdFocusMode) palette.accent else palette.textSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (prefs.adhdFocusMode) " Enfoque ON" else " Enfoque",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (prefs.adhdFocusMode) palette.accent else palette.textSecondary
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = guide.contextSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }

                // Verses list
                items(state.visibleVerses, key = { it.verseKey }) { verse ->
                    VerseItemRow(
                        verse = verse,
                        highlightColor = state.highlights[verse.verseKey]?.let { HighlightColor.fromKey(it.colorKey) },
                        verseNotes = state.notes.filter { it.verseKey == verse.verseKey },
                        palette = palette,
                        fontFamily = fontFamily,
                        fontSizeSp = prefs.fontSizeSp,
                        lineHeightMult = prefs.lineHeightMultiplier,
                        isDimmed = prefs.adhdFocusMode && focusedVerseNumber != null && focusedVerseNumber != verse.verse,
                        isTtsActive = ttsState.isPlaying && ttsState.currentVerseNumber == verse.verse,
                        isSelected = selectedVerse?.verseKey == verse.verseKey,
                        onTap = {
                            focusedVerseNumber = verse.verse
                            selectedVerse = if (selectedVerse?.verseKey == verse.verseKey) null else verse
                        }
                    )
                }

                // Active learning section at end of passage
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    ActiveLearningSection(
                        state = state,
                        guide = guide,
                        detectedTerms = detectedTerms,
                        palette = palette,
                        onSelectGlossaryTerm = {
                            activeGlossaryTerm = it
                            onLookupGlossary(it.id)
                        },
                        onSubmitQuiz = onSubmitQuiz,
                        onSaveReflection = onSaveReflection,
                        onJumpToBookChapter = onJumpToBookChapter,
                        onMarkCompleted = onMarkCompleted,
                        onNextUnit = onNextUnit,
                        onPrevUnit = onPrevUnit
                    )
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }

    // Appearance, Modo Libro & Focus Bottom Sheet
    if (showAppearanceSheet) {
        val appearanceSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAppearanceSheet = false },
            sheetState = appearanceSheetState,
            contentWindowInsets = { WindowInsets(0) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(bottom = maxOf(hostNavBottomDp, 24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                Text("Lectura, Modo Libro y Enfoque", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                // Theme selector (Día, Sepia, AMOLED Ahorro, Papel E-Ink)
                Text("Tema de lectura", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReaderThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.readerTheme == mode,
                            onClick = { onSelectTheme(mode) },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Font family selector (Lexend, Atkinson, Literata, Sistema)
                Text("Tipografía offline", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReaderFontOption.entries.forEach { opt ->
                        FilterChip(
                            selected = prefs.fontOption == opt,
                            onClick = { onSelectFont(opt) },
                            label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Font size & line height sliders
                Text("Tamaño de letra: ${prefs.fontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = prefs.fontSizeSp,
                    onValueChange = onFontSizeChange,
                    valueRange = 14f..28f
                )

                Text("Espaciado entre líneas: ${String.format("%.2f", prefs.lineHeightMultiplier)}x", style = MaterialTheme.typography.labelMedium)
                Slider(
                    value = prefs.lineHeightMultiplier,
                    onValueChange = onLineHeightChange,
                    valueRange = 1.3f..2.1f
                )

                // Dedicated in-reader brightness slider
                val brightnessLabel = if (prefs.readerBrightness < 0f) "Brillo del sistema"
                else "Brillo solo en lector: ${(prefs.readerBrightness * 100).toInt()}%"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(brightnessLabel, style = MaterialTheme.typography.labelMedium)
                    if (prefs.readerBrightness >= 0f) {
                        TextButton(onClick = { onBrightnessChange(-1f) }) { Text("Automático") }
                    }
                }
                Slider(
                    value = if (prefs.readerBrightness < 0f) 0.5f else prefs.readerBrightness,
                    onValueChange = onBrightnessChange,
                    valueRange = 0.05f..1.0f
                )

                HorizontalDivider()

                SheetSwitchRow("Modo Libro (ahorro batería)", "Fondo negro puro AMOLED y sin animaciones", prefs.kindleModeEnabled, onToggleKindle)
                SheetSwitchRow("Paginación por toque (opcional)", "Cambia el scroll por páginas tocando los bordes", prefs.tapToPaginate, onToggleTapPaginate)
                SheetSwitchRow("Modo inmersivo", "Oculta barra de notificaciones mientras lees", prefs.immersiveReader, onToggleImmersive)
                SheetSwitchRow("Regla de enfoque", "Atenúa versículos vecinos para no perder la línea", prefs.adhdFocusMode, onToggleAdhdFocus)
                SheetSwitchRow("Micro-lecturas (2–4 min)", "Divide capítulos largos en bloques cortos", prefs.microBlocksEnabled, onToggleMicroBlocks)
                SheetSwitchRow("Desactivar animaciones", "Menor consumo energético y cero distracciones", prefs.disableAnimations, onToggleDisableAnimations)

                Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }

    // Verse Note Dialog
    showNoteDialogFor?.let { verse ->
        var noteText by remember(verse.verseKey) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNoteDialogFor = null },
            title = { Text("Nota en ${verse.bookName} ${verse.chapter}:${verse.verse}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "“${verse.text}”",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Tu nota o aplicación") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (noteText.isNotBlank()) {
                        onSaveNote(verse, noteText)
                        showNoteDialogFor = null
                        selectedVerse = null
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialogFor = null }) { Text("Cancelar") }
            }
        )
    }

    // ADHD Quick Thought Capture Dialog
    if (showQuickThoughtDialog) {
        var thought by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showQuickThoughtDialog = false },
            title = { Text("⚡ Pensamiento rápido") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Anota esa idea o pregunta en 3 segundos y sigue leyendo sin perder el hilo.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = thought,
                        onValueChange = { thought = it },
                        placeholder = { Text("Ej. Recordar orar por..., investigar esto después...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (thought.isNotBlank()) {
                        onAddQuickThought(thought, focusedVerseNumber)
                        showQuickThoughtDialog = false
                    }
                }) { Text("Capturar") }
            },
            dismissButton = {
                TextButton(onClick = { showQuickThoughtDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Inline Glossary Term Popup
    activeGlossaryTerm?.let { term ->
        AlertDialog(
            onDismissRequest = { activeGlossaryTerm = null },
            title = { Text(term.term) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(term.shortDefinition, fontWeight = FontWeight.SemiBold)
                    Text(term.deeperContext, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Referencias: ${term.sampleRef}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(onClick = { activeGlossaryTerm = null }) { Text("Entendido") }
            }
        )
    }

    // Verse Exegesis & Original Languages Sheet
    exegesisVerse?.let { v ->
        VerseExegesisSheet(
            verse = v,
            packManager = packManager,
            onDismiss = { exegesisVerse = null },
            onOpenPacksSettings = onOpenPacksSettings,
            onJumpToRef = { b, c, _ -> onJumpToBookChapter(b, c) },
            onStartStudyWithVerse = onStartStudyWithVerse
        )
    }
}

@Composable
private fun UnitSelectorRow(
    units: List<com.quevaprimero.app.data.seed.ReadingUnit>,
    selectedIndex: Int,
    palette: ReaderPalette,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        units.forEachIndexed { idx, u ->
            val selected = idx == selectedIndex
            Surface(
                shape = RoundedCornerShape(50),
                color = if (selected) palette.accent else palette.surface,
                border = BorderStroke(1.dp, palette.textSecondary.copy(alpha = 0.25f)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(idx) }
            ) {
                Text(
                    text = "Parte ${idx + 1} (v.${u.startVerse}-${u.endVerse})",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) (if (palette.isDark) Color.Black else Color.White) else palette.textPrimary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun VerseItemRow(
    verse: VerseEntity,
    highlightColor: HighlightColor?,
    verseNotes: List<NoteEntity>,
    palette: ReaderPalette,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    fontSizeSp: Float,
    lineHeightMult: Float,
    isDimmed: Boolean,
    isTtsActive: Boolean,
    isSelected: Boolean,
    onTap: () -> Unit
) {
    val bgColor = when {
        isTtsActive -> palette.accent.copy(alpha = 0.22f)
        highlightColor != null -> Color(if (palette.isDark) highlightColor.darkBgHex else highlightColor.lightBgHex)
        isSelected -> palette.accent.copy(alpha = 0.12f)
        else -> Color.Transparent
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isDimmed && !isTtsActive && !isSelected) palette.dimmedAlpha else 1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(
                if (isSelected || isTtsActive) Modifier.border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                else Modifier
            )
            .clickable { onTap() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        verse.heading?.let { h ->
            Text(
                text = h,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (fontSizeSp - 1f).sp,
                color = palette.accent,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = palette.verseNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = (fontSizeSp * 0.78f).sp
                    )
                ) {
                    append("${verse.verse}  ")
                }
                withStyle(
                    SpanStyle(
                        color = palette.textPrimary,
                        fontSize = fontSizeSp.sp
                    )
                ) {
                    append(verse.text)
                }
            },
            fontFamily = fontFamily,
            lineHeight = (fontSizeSp * lineHeightMult).sp
        )
        if (verseNotes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            verseNotes.forEach { n ->
                Text(
                    text = "📝 ${n.content}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveLearningSection(
    state: ReaderScreenState,
    guide: com.quevaprimero.app.data.seed.ChapterStudyGuide,
    detectedTerms: List<GlossaryTerm>,
    palette: ReaderPalette,
    onSelectGlossaryTerm: (GlossaryTerm) -> Unit,
    onSubmitQuiz: (String, Int, Int) -> Unit,
    onSaveReflection: (String, String) -> Unit,
    onJumpToBookChapter: (String, Int) -> Unit,
    onMarkCompleted: () -> Unit,
    onNextUnit: () -> Unit,
    onPrevUnit: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Inline Glossary Terms found in this passage
        if (detectedTerms.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.textSecondary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Glosario rápido en este pasaje (toca para ver)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        detectedTerms.forEach { term ->
                            SuggestionChip(
                                onClick = { onSelectGlossaryTerm(term) },
                                label = { Text(term.term, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }
        }

        // Cross-book Connection Card
        guide.connection?.let { conn ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "🔗 ${conn.title} · ${conn.targetRef}",
                        fontWeight = FontWeight.Bold,
                        color = palette.accent,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(conn.note, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                    TextButton(
                        onClick = { onJumpToBookChapter(conn.targetBookId, conn.targetChapter) },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Ir a ${conn.targetRef} →", color = palette.accent)
                    }
                }
            }
        }

        // Comprehension Check Card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.textSecondary.copy(alpha = 0.18f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "🎯 Pregunta rápida de comprensión",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
                Text(guide.quiz.question, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                val answered = state.quizAnswer
                guide.quiz.options.forEachIndexed { idx, opt ->
                    val isPicked = answered?.selectedIndex == idx
                    val isRight = idx == guide.quiz.correctIndex
                    val borderColor = when {
                        answered == null -> palette.textSecondary.copy(alpha = 0.3f)
                        isRight -> Color(0xFF2D6A4F)
                        isPicked -> Color(0xFFC1121F)
                        else -> palette.textSecondary.copy(alpha = 0.15f)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (answered != null && isRight) Color(0xFF2D6A4F).copy(alpha = 0.15f) else Color.Transparent,
                        border = BorderStroke(1.5.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSubmitQuiz(guide.quiz.key, idx, guide.quiz.correctIndex)
                            }
                    ) {
                        Text(
                            text = opt,
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary
                        )
                    }
                }
                if (answered != null) {
                    Text(
                        text = (if (answered.isCorrect) "¡Exacto! " else "Para recordar: ") + guide.quiz.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.accent,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Personal Reflection Journal Card
        var reflectionText by remember(state.bookId, state.chapter, state.reflection?.answer) {
            mutableStateOf(state.reflection?.answer ?: "")
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.textSecondary.copy(alpha = 0.18f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "🪞 Reflexión personal (se guarda en tu Cuaderno)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
                Text(guide.reflectionPrompt, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                OutlinedTextField(
                    value = reflectionText,
                    onValueChange = { reflectionText = it },
                    placeholder = { Text("Escribe lo que Dios habló hoy a tu corazón...") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(
                        onClick = { onSaveReflection(guide.reflectionPrompt, reflectionText) },
                        enabled = reflectionText.isNotBlank()
                    ) {
                        Text("Guardar reflexión")
                    }
                }
            }
        }

        // Complete & Next navigation buttons
        Button(
            onClick = onMarkCompleted,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.isCurrentUnitCompleted) Color(0xFF2D6A4F) else palette.accent,
                contentColor = if (palette.isDark && !state.isCurrentUnitCompleted) Color.Black else Color.White
            )
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                if (state.isCurrentUnitCompleted) "Lectura completada ✓ (toca para desmarcar)" else "Marcar lectura como completada",
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onPrevUnit) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(" Anterior")
            }
            OutlinedButton(onClick = onNextUnit) {
                Text("Siguiente ")
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SheetSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
