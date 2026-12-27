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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quevaprimero.app.data.db.ActivityDayEntity
import com.quevaprimero.app.data.db.GlossaryLookupEntity
import com.quevaprimero.app.data.db.HighlightEntity
import com.quevaprimero.app.data.db.NoteEntity
import com.quevaprimero.app.data.db.QuickThoughtEntity
import com.quevaprimero.app.data.db.QuizAnswerEntity
import com.quevaprimero.app.data.db.ReadingProgressEntity
import com.quevaprimero.app.data.db.ReflectionAnswerEntity
import com.quevaprimero.app.data.db.UnlockedMedalEntity
import com.quevaprimero.app.data.seed.FullBibleCatalog
import com.quevaprimero.app.data.seed.MedalCategory
import com.quevaprimero.app.data.seed.MedalDefinition
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import com.quevaprimero.app.share.VerseImageSharer

@Composable
fun MedalsScreen(
    unlockedMedals: List<UnlockedMedalEntity>,
    progressList: List<ReadingProgressEntity>,
    activityDays: List<ActivityDayEntity>,
    highlights: List<HighlightEntity>,
    notes: List<NoteEntity>,
    reflections: List<ReflectionAnswerEntity>,
    quickThoughts: List<QuickThoughtEntity>,
    quizzes: List<QuizAnswerEntity>,
    glossaryLookups: List<GlossaryLookupEntity>,
    studiesCount: Int,
    comebackCount: Int,
    onOpenPromiseChapter: (String, Int, Int) -> Unit,
    onCopyToast: (String) -> Unit
) {
    val context = LocalContext.current
    val unlockedSet = unlockedMedals.map { it.medalId }.toSet()
    val completedChapters = progressList.map { "${it.bookId}:${it.chapter}" }.toSet()
    var selectedPromiseMedal by remember { mutableStateOf<MedalDefinition?>(null) }

    fun stageDone(stageNum: Int): Int {
        return StudyPlanCatalog.books.filter { it.stageNumber == stageNum }.sumOf { b ->
            (1..b.chapters).count { "${b.id}:$it" in completedChapters }
        }
    }

    val touchedBookIds = remember(progressList, highlights, notes, reflections) {
        (progressList.map { it.bookId } +
            highlights.map { it.bookId } +
            notes.map { it.bookId } +
            reflections.map { it.bookId }).toSet()
    }

    val currentCounts = mapOf(
        "first_step" to progressList.size.coerceAtMost(1),
        "stage_1" to stageDone(1),
        "stage_2" to stageDone(2),
        "stage_3" to stageDone(3),
        "stage_4" to stageDone(4),
        "plan_complete" to completedChapters.count { it.substringBefore(":") in StudyPlanCatalog.booksById },
        "early_bird" to activityDays.count { it.earliestHour < 9 },
        "comeback" to comebackCount,
        "steady_7" to activityDays.size,
        "steady_30" to activityDays.size,
        "scribe" to notes.size,
        "rainbow" to highlights.map { it.colorKey }.toSet().size,
        "reflective" to reflections.size,
        "explorer" to glossaryLookups.size,
        "quick_mind" to quickThoughts.size,
        "quiz_master" to quizzes.size,
        "ot_explorer" to touchedBookIds.count { it in FullBibleCatalog.oldTestamentIds },
        "full_bible" to touchedBookIds.count { !StudyPlanCatalog.isInGuidedPlan(it) },
        "exegete" to studiesCount,
        "preacher" to studiesCount
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Medallas y Promesas",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "${unlockedSet.size} de ${StudyPlanCatalog.medals.size} desbloqueadas · Cada medalla desbloquea una promesa bíblica como ancla de esperanza.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "🕊️ ${StudyPlanCatalog.PROMISE_HOPE_DISCLAIMER}",
                    modifier = Modifier.padding(10.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        MedalCategory.entries.forEach { category ->
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    category.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            val list = StudyPlanCatalog.medals.filter { it.category == category }
            items(list.size) { index ->
                val medal = list[index]
                val isUnlocked = medal.id in unlockedSet
                val current = (currentCounts[medal.id] ?: 0).coerceAtMost(medal.targetCount)
                val ratio = (current.toFloat() / medal.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isUnlocked) 1f else 0.78f)
                        .then(
                            if (isUnlocked) Modifier.clickable { selectedPromiseMedal = medal }
                            else Modifier
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUnlocked) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isUnlocked) MaterialTheme.colorScheme.secondaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(medal.emoji, style = MaterialTheme.typography.headlineSmall)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(medal.title, fontWeight = FontWeight.Bold)
                                    Text(
                                        if (isUnlocked) "Desbloqueada ✓" else "$current/${medal.targetCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    medal.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { if (isUnlocked) 1f else ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }

                        if (isUnlocked) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        "✨ Promesa de esperanza · ${medal.promiseRef}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "“${medal.promiseText}”",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic
                                    )
                                    Text(
                                        "Toca para leer el capítulo o compartir tarjeta →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "🔒 Desbloquea esta medalla para descubrir su promesa de esperanza (${medal.promiseRef})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    selectedPromiseMedal?.let { medal ->
        AlertDialog(
            onDismissRequest = { selectedPromiseMedal = null },
            title = { Text("${medal.emoji} ${medal.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Promesa y esperanza · ${medal.promiseRef} (VBL)",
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
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText(
                                        "Promesa",
                                        "“${medal.promiseText}” — ${medal.promiseRef} (VBL) · QueVaPrimero"
                                    )
                                )
                                onCopyToast("Promesa copiada ✓")
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Copiar", style = MaterialTheme.typography.labelSmall) }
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
                        ) { Text("Tarjeta", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    selectedPromiseMedal = null
                    onOpenPromiseChapter(medal.promiseBookId, medal.promiseChapter, medal.promiseVerse)
                }) { Text("Leer capítulo") }
            },
            dismissButton = {
                TextButton(onClick = { selectedPromiseMedal = null }) { Text("Cerrar") }
            }
        )
    }
}
