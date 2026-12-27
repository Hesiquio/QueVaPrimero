package com.quevaprimero.app.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.quevaprimero.app.data.db.VerseEntity
import java.io.File
import java.io.FileOutputStream

object VerseImageSharer {

    fun shareVerseAsImage(context: Context, verse: VerseEntity) {
        shareCustomVerseAsImage(
            context = context,
            bookId = verse.bookId,
            bookName = verse.bookName,
            chapter = verse.chapter,
            verseNumber = verse.verse,
            text = verse.text,
            subtitle = "Dios antes que todo"
        )
    }

    fun shareCustomVerseAsImage(
        context: Context,
        bookId: String,
        bookName: String,
        chapter: Int,
        verseNumber: Int,
        text: String,
        subtitle: String = "Dios antes que todo"
    ) {
        val verse = VerseEntity(
            bookId = bookId,
            bookName = bookName,
            chapter = chapter,
            verse = verseNumber,
            text = text
        )
        renderAndShare(context, verse, subtitle)
    }

    private fun renderAndShare(context: Context, verse: VerseEntity, subtitle: String) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Rich forest-emerald background gradient aligned with QueVaPrimero identity
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                Color.parseColor("#163829"),
                Color.parseColor("#0D241A"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle golden border frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = Color.parseColor("#44F4D35E")
        }
        canvas.drawRoundRect(RectF(64f, 64f, width - 64f, height - 64f), 36f, 36f, framePaint)

        // Top tagline: QueVaPrimero · Dios antes que todo
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F4D35E")
            textSize = 36f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        canvas.drawText("QUE VA PRIMERO", width / 2f, 165f, headerPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C8E6D5")
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(subtitle, width / 2f, 215f, subPaint)

        // Verse quote text (auto-sized for long vs short verses)
        val textSizePx = when {
            verse.text.length > 260 -> 40f
            verse.text.length > 160 -> 48f
            else -> 56f
        }
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FAF6EE")
            textSize = textSizePx
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val quoteText = "“${verse.text}”"
        val textWidth = width - 220
        val layout = StaticLayout.Builder.obtain(quoteText, 0, quoteText.length, quotePaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(16f, 1.15f)
            .build()

        val textY = ((height - layout.height) / 2f).coerceIn(290f, 520f)
        canvas.save()
        canvas.translate(110f, textY)
        layout.draw(canvas)
        canvas.restore()

        // Reference pill at bottom
        val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F4D35E")
            textSize = 38f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "${verse.bookName} ${verse.chapter}:${verse.verse} (VBL)",
            width / 2f,
            height - 170f,
            refPaint
        )

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8FB8A2")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Plan Empezar por Jesús · Versión Biblia Libre", width / 2f, height - 118f, footerPaint)

        val dir = File(context.cacheDir, "shared_verses").apply { mkdirs() }
        val file = File(dir, "qvp_${verse.bookId}_${verse.chapter}_${verse.verse}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "“${verse.text}” — ${verse.bookName} ${verse.chapter}:${verse.verse} (VBL) · QueVaPrimero"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartir versículo"))
    }
}
