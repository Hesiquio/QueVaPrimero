package com.quevaprimero.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.quevaprimero.app.MainActivity
import com.quevaprimero.app.data.db.AppDatabase
import com.quevaprimero.app.data.prefs.UserPreferencesRepository
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QueVaPrimeroWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val (bookName, chapter, completedCount, totalDays) = withContext(Dispatchers.IO) {
            val prefs = UserPreferencesRepository(context).getSnapshot()
            val db = AppDatabase.getInstance(context)
            val progress = db.userDataDao().getAllProgressSync()
            val days = db.userDataDao().getAllActivityDaysSync()
            val chaptersDone = progress.map { "${it.bookId}:${it.chapter}" }.toSet().size
            val bName = StudyPlanCatalog.getBook(prefs.lastBookId).name
            WidgetSnapshot(bName, prefs.lastChapter, chaptersDone, days.size)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_CONTINUE, true)
        }

        provideContent {
            WidgetContent(
                bookName = bookName,
                chapter = chapter,
                completedChapters = completedCount,
                daysCount = totalDays,
                intent = launchIntent
            )
        }
    }

    private data class WidgetSnapshot(
        val bookName: String,
        val chapter: Int,
        val completedCount: Int,
        val totalDays: Int
    )

    @Composable
    private fun WidgetContent(
        bookName: String,
        chapter: Int,
        completedChapters: Int,
        daysCount: Int,
        intent: Intent
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF1B4332))
                .cornerRadius(20.dp)
                .clickable(actionStartActivity(intent))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "QUE VA PRIMERO · Dios antes que todo",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFF4D35E)),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = "Continuar: $bookName $chapter",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFFFFFFF)),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "$completedChapters/124 capítulos · $daysCount días · Toca para leer (3 min)",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFD8F3DC)),
                    fontSize = 12.sp
                )
            )
        }
    }
}

class QueVaPrimeroWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QueVaPrimeroWidget()
}

object QueVaPrimeroWidgetUpdater {
    suspend fun requestUpdate(context: Context) {
        runCatching {
            QueVaPrimeroWidget().updateAll(context)
        }
    }
}
