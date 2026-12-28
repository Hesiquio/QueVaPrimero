package com.quevaprimero.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quevaprimero.app.audio.AmbientMusicState
import com.quevaprimero.app.data.db.ActivityDayEntity
import com.quevaprimero.app.data.db.ReadingProgressEntity
import com.quevaprimero.app.data.prefs.UserPreferences
import com.quevaprimero.app.data.seed.DailyVerseItem
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import com.quevaprimero.app.data.update.AppUpdateInfo
import com.quevaprimero.app.share.VerseImageSharer
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun HomeScreen(
    prefs: UserPreferences,
    dailyVerse: DailyVerseItem,
    progressList: List<ReadingProgressEntity>,
    activityDays: List<ActivityDayEntity>,
    unlockedMedalCount: Int,
    studiesCount: Int,
    isComeback: Boolean,
    availableUpdate: AppUpdateInfo?,
    musicState: AmbientMusicState,
    onOpenUpdateDialog: () -> Unit,
    onOpenMusicLibrary: () -> Unit,
    onToggleMusicPlayPause: () -> Unit,
    onContinueReading: (String, Int, Int, Int?) -> Unit,
    onShuffleDailyVerse: () -> Unit,
    onCopyToast: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenGlossary: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPlan: () -> Unit,
    onOpenWorkshop: () -> Unit,
    onOpenCelebration: () -> Unit,
    onToggleKindle: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val completedPlanChapters = progressList
        .filter { StudyPlanCatalog.isInGuidedPlan(it.bookId) }
        .map { "${it.bookId}:${it.chapter}" }
        .toSet()
    val totalChapters = 124
    val progressRatio = (completedPlanChapters.size.toFloat() / totalChapters).coerceIn(0f, 1f)

    val currentBook = StudyPlanCatalog.getBook(prefs.lastBookId)
    val currentStage = StudyPlanCatalog.stages.firstOrNull { it.number == currentBook.stageNumber }
        ?: StudyPlanCatalog.stages.first()
    val currentGuide = StudyPlanCatalog.getStudyGuide(prefs.lastBookId, prefs.lastChapter)

    val today = LocalDate.now()
    val monday = today.with(DayOfWeek.MONDAY)
    val activeEpochDays = activityDays.map { it.epochDay }.toSet()
    val daysThisWeek = (0..6).count { monday.plusDays(it.toLong()).toEpochDay() in activeEpochDays }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with motto and quick tools
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "QueVaPrimero",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Dios antes que todo · VBL",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Row {
                    IconButton(onClick = onOpenSearch) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar en toda la Biblia")
                    }
                    IconButton(onClick = onOpenGlossary) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Glosario bíblico")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Ajustes y respaldo")
                    }
                }
            }
        }

        // Optional in-app update banner (shown silently only when a newer GitHub Release exists)
        if (availableUpdate != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenUpdateDialog() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✨", style = MaterialTheme.typography.headlineSmall)
                        Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                            Text(
                                "Nueva versión disponible (v${availableUpdate.latestVersion})",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                "Toca para ver las novedades y descargar la actualización.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Warm guilt-free welcome back banner
        if (isComeback) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💛", style = MaterialTheme.typography.headlineSmall)
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                "¡Qué alegría verte de vuelta!",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                "Aquí no hay culpas ni rachas rotas. Retoma justo donde te quedaste.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        // Primary ZERO-FRICTION Hero Card: "Continuar donde me quedé"
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "Etapa ${currentStage.number} · ${currentStage.title}",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                        Text(
                            text = if (prefs.microBlocksEnabled) "⏱️ 2–4 min" else "⏱️ ~5 min",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF4D35E),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val heroTitle = if (prefs.microBlocksEnabled && prefs.lastUnitIndex > 0) {
                        "${currentBook.name} ${prefs.lastChapter} · Parte ${prefs.lastUnitIndex + 1}"
                    } else {
                        "${currentBook.name} ${prefs.lastChapter}"
                    }
                    Text(
                        text = heroTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = currentGuide.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFD8F3DC)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "¿Dónde íbamos? ${currentGuide.whereWereWe}",
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onContinueReading(prefs.lastBookId, prefs.lastChapter, prefs.lastUnitIndex, null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4D35E),
                            contentColor = Color(0xFF1B2E22)
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Continuar donde me quedé",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        }

        // Daily Verse Card (385+ curated VBL verses, 1 per day + random shuffle!)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "🌅 Versículo del día",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    dailyVerse.g,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        IconButton(
                            onClick = onShuffleDailyVerse,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.Casino,
                                contentDescription = "Otro versículo al azar",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "“${dailyVerse.t}”",
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "— ${dailyVerse.reference} (VBL)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { onContinueReading(dailyVerse.b, dailyVerse.c, 0, dailyVerse.v) },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("Leer capítulo →")
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val text = "“${dailyVerse.t}” — ${dailyVerse.reference} (VBL) · QueVaPrimero"
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Versículo", text))
                                    onCopyToast("Versículo copiado ✓")
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copiar versículo", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = {
                                    VerseImageSharer.shareCustomVerseAsImage(
                                        context = context,
                                        bookId = dailyVerse.b,
                                        bookName = dailyVerse.n,
                                        chapter = dailyVerse.c,
                                        verseNumber = dailyVerse.v,
                                        text = dailyVerse.t,
                                        subtitle = "Versículo del día · Dios antes que todo"
                                    )
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Compartir tarjeta PNG", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Taller de Estudio y Prédica (Exégesis, Hermenéutica, Homilética + Modo Púlpito)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenWorkshop() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔎", style = MaterialTheme.typography.headlineSmall)
                    Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(
                            if (studiesCount > 0) "Taller de Estudio y Prédica ($studiesCount)"
                            else "Taller de Estudio y Prédica",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            "Exégesis, Hermenéutica, Homilética, Modo Púlpito y compartir en PDF / WhatsApp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Ambiente Musical Devocional (32 pistas offline + tu música local)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMusicLibrary() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text("🎵", style = MaterialTheme.typography.headlineSmall)
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                text = if (musicState.currentTrackTitle != null) {
                                    if (musicState.isPlaying) "Sonando: ${musicState.currentTrackTitle}"
                                    else "En pausa: ${musicState.currentTrackTitle}"
                                } else {
                                    "Ambiente Musical Devocional"
                                },
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1
                            )
                            val readyCount = musicState.downloadedIds.size + musicState.localTracks.size
                            Text(
                                text = if (readyCount > 0) {
                                    "$readyCount pista(s) lista(s) offline · Himnos, Guitarra, Piano o tu música"
                                } else {
                                    "32 pistas instrumentales (Himnos, Guitarra, Piano, Lluvia) o tu música"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (musicState.currentTrackId != null) {
                        TextButton(
                            onClick = onToggleMusicPlayPause,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(if (musicState.isPlaying) "Pausar" else "Seguir")
                        }
                    }
                }
            }
        }

        // Quick Battery-Saver toggle pill
        item {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleKindle(!prefs.kindleModeEnabled) },
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Default.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (prefs.kindleModeEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            Text(
                                if (prefs.kindleModeEnabled) "Modo Libro ACTIVADO (ahorro batería)" else "Activar Modo Libro (Ahorro)",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "Fondo negro puro AMOLED y cero animaciones para cuidar tu batería",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (prefs.kindleModeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (prefs.kindleModeEnabled) "ON" else "OFF",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (prefs.kindleModeEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Guilt-free weekly rhythm card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tu ritmo esta semana", fontWeight = FontWeight.SemiBold)
                        Text(
                            "$daysThisWeek / ${prefs.weeklyGoalDays} días · ${activityDays.size} acumulados",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val dayLabels = listOf("L", "M", "X", "J", "V", "S", "D")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        dayLabels.forEachIndexed { idx, label ->
                            val date = monday.plusDays(idx.toLong())
                            val done = date.toEpochDay() in activeEpochDays
                            val isToday = date == today
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                done -> MaterialTheme.colorScheme.primary
                                                isToday -> MaterialTheme.colorScheme.secondaryContainer
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (done) "✓" else label,
                                        color = when {
                                            done -> Color.White
                                            isToday -> MaterialTheme.colorScheme.onSecondaryContainer
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Overall 4-Stage Plan Progress
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPlan() },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Plan Empezar por Jesús", fontWeight = FontWeight.SemiBold)
                        Text(
                            "${completedPlanChapters.size} / $totalChapters cap.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    StudyPlanCatalog.stages.forEach { stage ->
                        val stageBooks = StudyPlanCatalog.books.filter { it.stageNumber == stage.number }
                        val totalStage = stageBooks.sumOf { it.chapters }
                        val doneStage = stageBooks.sumOf { b ->
                            (1..b.chapters).count { "${b.id}:$it" in completedPlanChapters }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${stage.number}. ${stage.title}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (stage.number == currentStage.number) FontWeight.SemiBold else FontWeight.Normal
                            )
                            Text(
                                "$doneStage/$totalStage",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (completedPlanChapters.size >= totalChapters || unlockedMedalCount > 0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCelebration() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                if (completedPlanChapters.size >= totalChapters) "¡Completaste el plan! Ver resumen y celebrar"
                                else "Resumen de tu recorrido ($unlockedMedalCount medallas)",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Revisa tus estadísticas y exporta tu diario de estudio en Markdown",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
