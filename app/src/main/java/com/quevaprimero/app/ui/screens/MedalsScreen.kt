package com.quevaprimero.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
import com.quevaprimero.app.data.seed.MedalCategory
import com.quevaprimero.app.data.seed.StudyPlanCatalog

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
    comebackCount: Int
) {
    val unlockedSet = unlockedMedals.map { it.medalId }.toSet()
    val completedChapters = progressList.map { "${it.bookId}:${it.chapter}" }.toSet()

    fun stageDone(stageNum: Int): Int {
        return StudyPlanCatalog.books.filter { it.stageNumber == stageNum }.sumOf { b ->
            (1..b.chapters).count { "${b.id}:$it" in completedChapters }
        }
    }

    val currentCounts = mapOf(
        "first_step" to progressList.size.coerceAtMost(1),
        "stage_1" to stageDone(1),
        "stage_2" to stageDone(2),
        "stage_3" to stageDone(3),
        "stage_4" to stageDone(4),
        "plan_complete" to completedChapters.size,
        "early_bird" to activityDays.count { it.earliestHour < 9 },
        "comeback" to comebackCount,
        "steady_7" to activityDays.size,
        "steady_30" to activityDays.size,
        "scribe" to notes.size,
        "rainbow" to highlights.map { it.colorKey }.toSet().size,
        "reflective" to reflections.size,
        "explorer" to glossaryLookups.size,
        "quick_mind" to quickThoughts.size,
        "quiz_master" to quizzes.size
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
                "Medallas con Propósito",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "${unlockedSet.size} de ${StudyPlanCatalog.medals.size} desbloqueadas · Celebran tu aprendizaje y tu constancia sin culpa.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
                        .alpha(if (isUnlocked) 1f else 0.78f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUnlocked) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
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
                }
            }
        }
    }
}
