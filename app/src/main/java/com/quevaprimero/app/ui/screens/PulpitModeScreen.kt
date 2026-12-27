package com.quevaprimero.app.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brightness2
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quevaprimero.app.data.db.StudyEntity
import com.quevaprimero.app.data.study.StudyJsonCodec
import kotlinx.coroutines.delay

private tailrec fun Context.pulpitActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.pulpitActivity()
    else -> null
}

/**
 * Modo Púlpito / Enseñar:
 * - Keeps screen awake (FLAG_KEEP_SCREEN_ON) while preaching or leading a Bible study
 * - Discreet live timer vs targetMinutes
 * - High-contrast AMOLED black / Day toggle + large adjustable font size
 * - Interactive checkboxes on every section so ADHD speakers never lose their place
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PulpitModeScreen(
    study: StudyEntity,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.pulpitActivity() }

    // Keep screen awake cleanly during Pulpit Mode
    DisposableEffect(activity) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    var darkAmoled by remember { mutableStateOf(true) }
    var fontSizeSp by remember { mutableFloatStateOf(21f) }
    var timerRunning by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    val checkedSections = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(timerRunning) {
        while (timerRunning) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val bg = if (darkAmoled) Color.Black else Color(0xFFFAF7F0)
    val surface = if (darkAmoled) Color(0xFF111312) else Color.White
    val textPrimary = if (darkAmoled) Color(0xFFF2F2F2) else Color(0xFF1A221D)
    val textSecondary = if (darkAmoled) Color(0xFFA0A8A3) else Color(0xFF55605A)
    val accent = if (darkAmoled) Color(0xFFF4D35E) else Color(0xFF1B4332)

    val targetSec = (study.targetMinutes.coerceAtLeast(5)) * 60
    val progress = (elapsedSeconds.toFloat() / targetSec.toFloat()).coerceIn(0f, 1f)
    val timerColor = when {
        elapsedSeconds >= targetSec -> Color(0xFFE63946)
        progress >= 0.8f -> Color(0xFFE9B44C)
        else -> accent
    }

    val words = remember(study.originalWordsJson) { StudyJsonCodec.decodeWords(study.originalWordsJson) }
    val points = remember(study.outlinePointsJson) { StudyJsonCodec.decodePoints(study.outlinePointsJson) }

    Scaffold(
        containerColor = bg,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = surface,
                    titleContentColor = textPrimary,
                    navigationIconContentColor = textPrimary,
                    actionIconContentColor = textPrimary
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Salir de Modo Púlpito")
                    }
                },
                title = {
                    Column {
                        Text(
                            "Modo Púlpito",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                        Text(
                            "Pantalla siempre encendida",
                            style = MaterialTheme.typography.labelSmall,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(16f) }) {
                        Icon(Icons.Default.TextDecrease, contentDescription = "Reducir letra")
                    }
                    IconButton(onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(32f) }) {
                        Icon(Icons.Default.TextIncrease, contentDescription = "Aumentar letra")
                    }
                    IconButton(onClick = { darkAmoled = !darkAmoled }) {
                        Icon(Icons.Default.Brightness2, contentDescription = "Cambiar tema AMOLED / Día", tint = accent)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(padding)
        ) {
            // Discreet live sermon timer bar
            Surface(color = surface, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val mins = elapsedSeconds / 60
                        val secs = elapsedSeconds % 60
                        Text(
                            text = "⏱️ ${String.format("%02d:%02d", mins, secs)} / ${study.targetMinutes}:00",
                            color = timerColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Row {
                            IconButton(onClick = { timerRunning = !timerRunning }) {
                                Icon(
                                    if (timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Iniciar o pausar cronómetro",
                                    tint = accent
                                )
                            }
                            IconButton(onClick = {
                                timerRunning = false
                                elapsedSeconds = 0
                            }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reiniciar cronómetro", tint = textSecondary)
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = timerColor,
                        modifier = Modifier.fillMaxWidth().height(4.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = study.title.ifBlank { "Estudio Bíblico" },
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = (fontSizeSp + 5f).sp,
                        lineHeight = (fontSizeSp + 10f).sp
                    )
                    if (study.passageRef.isNotBlank()) {
                        Text(
                            text = study.passageRef,
                            color = textSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (fontSizeSp - 2f).sp
                        )
                    }
                    if (study.passageText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = surface) {
                            Text(
                                text = "“${study.passageText}”",
                                modifier = Modifier.padding(14.dp),
                                color = textPrimary,
                                fontStyle = FontStyle.Italic,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.45f).sp
                            )
                        }
                    }
                }

                if (study.centralIdea.isNotBlank()) {
                    item {
                        PulpitCheckCard(
                            key = "idea",
                            label = "💡 IDEA CENTRAL",
                            body = study.centralIdea,
                            checked = checkedSections["idea"] == true,
                            onToggle = { checkedSections["idea"] = !(checkedSections["idea"] == true) },
                            surface = surface,
                            accent = accent,
                            textPrimary = textPrimary,
                            fontSizeSp = fontSizeSp
                        )
                    }
                }

                if (study.introduction.isNotBlank()) {
                    item {
                        PulpitCheckCard(
                            key = "intro",
                            label = "INTRODUCCIÓN",
                            body = study.introduction,
                            checked = checkedSections["intro"] == true,
                            onToggle = { checkedSections["intro"] = !(checkedSections["intro"] == true) },
                            surface = surface,
                            accent = accent,
                            textPrimary = textPrimary,
                            fontSizeSp = fontSizeSp
                        )
                    }
                }

                if (words.isNotEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(14.dp), color = surface) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("PALABRAS DEL ORIGINAL", color = accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                words.forEach { w ->
                                    Text(
                                        "• ${w.original} (${w.transliteration}, ${w.strongs}): ${w.meaning}",
                                        color = textPrimary,
                                        fontSize = (fontSizeSp - 2f).sp,
                                        lineHeight = (fontSizeSp * 1.35f).sp
                                    )
                                }
                            }
                        }
                    }
                }

                points.forEachIndexed { idx, pt ->
                    if (pt.title.isNotBlank() || pt.body.isNotBlank()) {
                        item(key = "pt_$idx") {
                            val key = "pt_$idx"
                            val body = buildString {
                                if (pt.supportingVerse.isNotBlank()) appendLine("📖 ${pt.supportingVerse}")
                                if (pt.body.isNotBlank()) appendLine(pt.body)
                                if (pt.illustration.isNotBlank()) append("💬 Ejemplo: ${pt.illustration}")
                            }.trim()
                            PulpitCheckCard(
                                key = key,
                                label = "${idx + 1}. ${pt.title.ifBlank { "PUNTO ${idx + 1}" }}",
                                body = body,
                                checked = checkedSections[key] == true,
                                onToggle = { checkedSections[key] = !(checkedSections[key] == true) },
                                surface = surface,
                                accent = accent,
                                textPrimary = textPrimary,
                                fontSizeSp = fontSizeSp
                            )
                        }
                    }
                }

                if (study.application.isNotBlank()) {
                    item {
                        PulpitCheckCard(
                            key = "app",
                            label = "APLICACIÓN PRÁCTICA",
                            body = study.application,
                            checked = checkedSections["app"] == true,
                            onToggle = { checkedSections["app"] = !(checkedSections["app"] == true) },
                            surface = surface,
                            accent = accent,
                            textPrimary = textPrimary,
                            fontSizeSp = fontSizeSp
                        )
                    }
                }

                if (study.prayerCall.isNotBlank()) {
                    item {
                        PulpitCheckCard(
                            key = "prayer",
                            label = "🙏 LLAMADO Y ORACIÓN FINAL",
                            body = study.prayerCall,
                            checked = checkedSections["prayer"] == true,
                            onToggle = { checkedSections["prayer"] = !(checkedSections["prayer"] == true) },
                            surface = surface,
                            accent = accent,
                            textPrimary = textPrimary,
                            fontSizeSp = fontSizeSp
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(36.dp)) }
            }
        }
    }
}

@Composable
private fun PulpitCheckCard(
    key: String,
    label: String,
    body: String,
    checked: Boolean,
    onToggle: () -> Unit,
    surface: Color,
    accent: Color,
    textPrimary: Color,
    fontSizeSp: Float
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = surface,
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (checked) 0.48f else 1f)
            .clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(checked = checked, onCheckedChange = { onToggle() })
            Column(modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                Text(label, color = accent, fontWeight = FontWeight.Bold, fontSize = (fontSizeSp - 2f).sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    body,
                    color = textPrimary,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.45f).sp
                )
            }
        }
    }
}
