package com.quevaprimero.app.data.study

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.quevaprimero.app.data.db.StudyEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Exports any Exegesis / Hermeneutics / Homiletics study in 4 formats 100% offline:
 * 1) Clean multi-page PDF ready to print or share via WhatsApp
 * 2) Formatted WhatsApp / Telegram text
 * 3) Clean Markdown (.md)
 * 4) Shareable QueVaPrimero Study package (.qvp-estudio.json) importable by other users
 */
object StudyExporter {

    private fun safeFileName(title: String): String {
        val clean = title.replace(Regex("[^\\p{L}\\p{N}\\s_-]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .take(40)
            .ifEmpty { "Estudio" }
        val date = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        return "QueVaPrimero_${clean}_$date"
    }

    // 1. WhatsApp / Telegram formatted text
    fun buildWhatsAppText(study: StudyEntity): String {
        val words = StudyJsonCodec.decodeWords(study.originalWordsJson)
        val points = StudyJsonCodec.decodePoints(study.outlinePointsJson)
        val sb = StringBuilder()

        sb.appendLine("📖 *${study.title.ifBlank { "Estudio Bíblico" }}*")
        if (study.passageRef.isNotBlank()) {
            sb.appendLine("📌 *Pasaje:* ${study.passageRef}")
        }
        if (study.passageText.isNotBlank()) {
            sb.appendLine("_“${study.passageText}”_")
        }
        sb.appendLine()

        if (study.centralIdea.isNotBlank()) {
            sb.appendLine("💡 *Idea central:* ${study.centralIdea}")
            sb.appendLine()
        }

        if (study.authorAndAudience.isNotBlank() || study.historicalContext.isNotBlank() || words.isNotEmpty() || study.crossReferences.isNotBlank()) {
            sb.appendLine("🔎 *1. EXÉGESIS*")
            if (study.authorAndAudience.isNotBlank()) sb.appendLine("• *Autor y audiencia:* ${study.authorAndAudience}")
            if (study.historicalContext.isNotBlank()) sb.appendLine("• *Contexto:* ${study.historicalContext}")
            if (words.isNotEmpty()) {
                sb.appendLine("• *Palabras del original:*")
                words.forEach { w ->
                    sb.appendLine("   - ${w.original} (_${w.transliteration}_, ${w.strongs}): ${w.meaning}")
                }
            }
            if (study.crossReferences.isNotBlank()) sb.appendLine("• *Referencias cruzadas:* ${study.crossReferences}")
            sb.appendLine()
        }

        if (study.aboutGod.isNotBlank() || study.timelessPrinciple.isNotBlank()) {
            sb.appendLine("🧭 *2. HERMENÉUTICA*")
            if (study.aboutGod.isNotBlank()) sb.appendLine("• *Sobre Dios / Jesús:* ${study.aboutGod}")
            if (study.timelessPrinciple.isNotBlank()) sb.appendLine("• *Principio eterno:* ${study.timelessPrinciple}")
            sb.appendLine()
        }

        if (study.introduction.isNotBlank() || points.isNotEmpty() || study.application.isNotBlank() || study.prayerCall.isNotBlank()) {
            sb.appendLine("🎙️ *3. HOMILÉTICA / BOSQUEJO*")
            if (study.introduction.isNotBlank()) sb.appendLine("• *Introducción:* ${study.introduction}")
            points.forEachIndexed { idx, p ->
                if (p.title.isNotBlank() || p.body.isNotBlank()) {
                    sb.appendLine("*${idx + 1}. ${p.title.ifBlank { "Punto ${idx + 1}" }}*")
                    if (p.supportingVerse.isNotBlank()) sb.appendLine("   📖 _${p.supportingVerse}_")
                    if (p.body.isNotBlank()) sb.appendLine("   ${p.body}")
                    if (p.illustration.isNotBlank()) sb.appendLine("   💬 _Ejemplo:_ ${p.illustration}")
                }
            }
            if (study.application.isNotBlank()) sb.appendLine("• *Aplicación práctica:* ${study.application}")
            if (study.prayerCall.isNotBlank()) sb.appendLine("🙏 *Oración / Llamado:* ${study.prayerCall}")
            sb.appendLine()
        }

        sb.append("— _Preparado en QueVaPrimero · Dios antes que todo_")
        return sb.toString()
    }

    fun shareWhatsAppText(context: Context, study: StudyEntity) {
        val text = buildWhatsAppText(study)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, study.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir estudio / prédica"))
    }

    // 2. Clean Markdown (.md)
    fun buildMarkdown(study: StudyEntity): String {
        val words = StudyJsonCodec.decodeWords(study.originalWordsJson)
        val points = StudyJsonCodec.decodePoints(study.outlinePointsJson)
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("es", "MX"))
        val sb = StringBuilder()

        sb.appendLine("# ${study.title.ifBlank { "Estudio Bíblico" }}")
        sb.appendLine("> **Pasaje:** ${study.passageRef.ifBlank { "Sin pasaje" }} · *QueVaPrimero — Dios antes que todo* (${sdf.format(Date(study.updatedAt))})")
        sb.appendLine()
        if (study.passageText.isNotBlank()) {
            sb.appendLine("> “${study.passageText}”")
            sb.appendLine()
        }

        sb.appendLine("## 1. Exégesis (¿Qué dijo el texto en su origen?)")
        if (study.authorAndAudience.isNotBlank()) sb.appendLine("- **Autor y audiencia:** ${study.authorAndAudience}")
        if (study.historicalContext.isNotBlank()) sb.appendLine("- **Contexto histórico y literario:** ${study.historicalContext}")
        if (words.isNotEmpty()) {
            sb.appendLine("### Palabras clave del original (Griego / Hebreo)")
            words.forEach { w ->
                sb.appendLine("- **${w.original}** (*${w.transliteration}* · `${w.strongs}` ${if (w.parsing.isNotBlank()) "· ${w.parsing}" else ""}): ${w.meaning}")
            }
        }
        if (study.crossReferences.isNotBlank()) sb.appendLine("- **Referencias cruzadas:** ${study.crossReferences}")
        sb.appendLine()

        sb.appendLine("## 2. Hermenéutica (Principio eterno)")
        if (study.centralIdea.isNotBlank()) sb.appendLine("- **Idea central:** ${study.centralIdea}")
        if (study.aboutGod.isNotBlank()) sb.appendLine("- **¿Qué revela de Dios / Jesús?:** ${study.aboutGod}")
        if (study.timelessPrinciple.isNotBlank()) sb.appendLine("- **Principio para hoy:** ${study.timelessPrinciple}")
        sb.appendLine()

        sb.appendLine("## 3. Homilética (Bosquejo para enseñar o predicar)")
        if (study.introduction.isNotBlank()) sb.appendLine("### Introducción\n${study.introduction}\n")
        points.forEachIndexed { idx, p ->
            sb.appendLine("### ${idx + 1}. ${p.title.ifBlank { "Punto ${idx + 1}" }}")
            if (p.supportingVerse.isNotBlank()) sb.appendLine("*Cita de apoyo: ${p.supportingVerse}*")
            if (p.body.isNotBlank()) sb.appendLine(p.body)
            if (p.illustration.isNotBlank()) sb.appendLine("> **Ilustración:** ${p.illustration}")
            sb.appendLine()
        }
        if (study.application.isNotBlank()) sb.appendLine("### Aplicación práctica\n${study.application}\n")
        if (study.prayerCall.isNotBlank()) sb.appendLine("### Llamado y Oración final\n${study.prayerCall}\n")

        sb.appendLine("---")
        sb.appendLine("*Creado con QueVaPrimero (100% offline) · Versión Biblia Libre (VBL, CC BY-SA 4.0).*")
        return sb.toString()
    }

    suspend fun shareMarkdownFile(context: Context, study: StudyEntity) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "shared_studies").apply { mkdirs() }
        val file = File(dir, "${safeFileName(study.title)}.md")
        file.writeText(buildMarkdown(study), Charsets.UTF_8)
        shareFile(context, file, "text/markdown", "Compartir estudio en Markdown (.md)")
    }

    // 3. Shareable QueVaPrimero Study JSON (.qvp-estudio.json)
    fun toShareablePackage(study: StudyEntity): ShareableStudyPackage = ShareableStudyPackage(
        title = study.title,
        passageRef = study.passageRef,
        passageText = study.passageText,
        authorAndAudience = study.authorAndAudience,
        historicalContext = study.historicalContext,
        originalWords = StudyJsonCodec.decodeWords(study.originalWordsJson),
        crossReferences = study.crossReferences,
        centralIdea = study.centralIdea,
        aboutGod = study.aboutGod,
        timelessPrinciple = study.timelessPrinciple,
        introduction = study.introduction,
        outlinePoints = StudyJsonCodec.decodePoints(study.outlinePointsJson),
        application = study.application,
        prayerCall = study.prayerCall,
        targetMinutes = study.targetMinutes
    )

    suspend fun shareStudyJson(context: Context, study: StudyEntity) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "shared_studies").apply { mkdirs() }
        val file = File(dir, "${safeFileName(study.title)}.qvp-estudio.json")
        file.writeText(StudyJsonCodec.encodeShareable(toShareablePackage(study)), Charsets.UTF_8)
        shareFile(context, file, "application/json", "Compartir archivo QueVaPrimero (.qvp-estudio.json)")
    }

    suspend fun parseImportedStudy(context: Context, uri: Uri): Result<StudyEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: error("No se pudo leer el archivo")
            val pkg = StudyJsonCodec.decodeShareable(raw)
            if (!pkg.app.startsWith("QueVaPrimero")) {
                error("El archivo no es un estudio de QueVaPrimero")
            }
            val now = System.currentTimeMillis()
            StudyEntity(
                title = pkg.title.ifBlank { "Estudio importado" },
                passageRef = pkg.passageRef,
                passageText = pkg.passageText,
                authorAndAudience = pkg.authorAndAudience,
                historicalContext = pkg.historicalContext,
                originalWordsJson = StudyJsonCodec.encodeWords(pkg.originalWords),
                crossReferences = pkg.crossReferences,
                centralIdea = pkg.centralIdea,
                aboutGod = pkg.aboutGod,
                timelessPrinciple = pkg.timelessPrinciple,
                introduction = pkg.introduction,
                outlinePointsJson = StudyJsonCodec.encodePoints(pkg.outlinePoints),
                application = pkg.application,
                prayerCall = pkg.prayerCall,
                targetMinutes = pkg.targetMinutes,
                createdAt = now,
                updatedAt = now
            )
        }
    }

    // 4. Multi-page PDF generated natively with Android PdfDocument (100% offline)
    suspend fun generateAndSharePdf(context: Context, study: StudyEntity) = withContext(Dispatchers.IO) {
        val pageWidth = 595 // A4 points
        val pageHeight = 842
        val margin = 44f
        val contentWidth = (pageWidth - margin * 2).toInt()

        val pdf = PdfDocument()
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = margin

        val headerBg = Paint().apply { color = Color.parseColor("#1B4332") }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F4D35E")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1B4332")
            textSize = 13.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2D6A4F")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C231F")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3A4740")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#D8E2DC")
            strokeWidth = 1f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - margin - 24f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = margin
            }
        }

        fun drawWrapped(text: String, paint: TextPaint, indent: Float = 0f, spaceAfter: Float = 6f) {
            if (text.isBlank()) return
            val width = (contentWidth - indent).toInt().coerceAtLeast(100)
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(3f, 1.05f)
                .build()
            ensureSpace(layout.height + spaceAfter)
            canvas.save()
            canvas.translate(margin + indent, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + spaceAfter
        }

        fun drawSectionHeader(title: String) {
            ensureSpace(32f)
            y += 6f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 12f
            drawWrapped(title, sectionPaint, spaceAfter = 6f)
        }

        // Top forest header banner
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerBg)
        canvas.drawText("QUE VA PRIMERO · TALLER DE ESTUDIO Y PRÉDICA", margin, 32f, subtitlePaint)
        val headerTitle = study.title.ifBlank { "Estudio Bíblico" }
        val titleLayout = StaticLayout.Builder.obtain(headerTitle, 0, headerTitle.length, titlePaint, contentWidth)
            .setMaxLines(2)
            .build()
        canvas.save()
        canvas.translate(margin, 42f)
        titleLayout.draw(canvas)
        canvas.restore()
        y = 114f

        if (study.passageRef.isNotBlank()) {
            drawWrapped("Pasaje base: ${study.passageRef}", labelPaint, spaceAfter = 4f)
        }
        if (study.passageText.isNotBlank()) {
            drawWrapped("“${study.passageText}”", quotePaint, indent = 8f, spaceAfter = 10f)
        }

        val words = StudyJsonCodec.decodeWords(study.originalWordsJson)
        val points = StudyJsonCodec.decodePoints(study.outlinePointsJson)

        // Section 1: Exegesis
        if (study.authorAndAudience.isNotBlank() || study.historicalContext.isNotBlank() || words.isNotEmpty() || study.crossReferences.isNotBlank()) {
            drawSectionHeader("1. EXÉGESIS — ¿Qué dijo el texto en su origen?")
            if (study.authorAndAudience.isNotBlank()) {
                drawWrapped("Autor y audiencia:", labelPaint, spaceAfter = 2f)
                drawWrapped(study.authorAndAudience, bodyPaint, indent = 8f)
            }
            if (study.historicalContext.isNotBlank()) {
                drawWrapped("Contexto histórico y literario:", labelPaint, spaceAfter = 2f)
                drawWrapped(study.historicalContext, bodyPaint, indent = 8f)
            }
            if (words.isNotEmpty()) {
                drawWrapped("Palabras clave del original (Hebreo / Griego):", labelPaint, spaceAfter = 3f)
                words.forEach { w ->
                    drawWrapped("• ${w.original} (${w.transliteration}, ${w.strongs}): ${w.meaning}", bodyPaint, indent = 10f, spaceAfter = 4f)
                }
            }
            if (study.crossReferences.isNotBlank()) {
                drawWrapped("Referencias cruzadas:", labelPaint, spaceAfter = 2f)
                drawWrapped(study.crossReferences, bodyPaint, indent = 8f)
            }
        }

        // Section 2: Hermeneutics
        if (study.centralIdea.isNotBlank() || study.aboutGod.isNotBlank() || study.timelessPrinciple.isNotBlank()) {
            drawSectionHeader("2. HERMENÉUTICA — Principio eterno")
            if (study.centralIdea.isNotBlank()) {
                drawWrapped("Idea central:", labelPaint, spaceAfter = 2f)
                drawWrapped(study.centralIdea, bodyPaint, indent = 8f)
            }
            if (study.aboutGod.isNotBlank()) {
                drawWrapped("¿Qué revela sobre Dios / Jesús?:", labelPaint, spaceAfter = 2f)
                drawWrapped(study.aboutGod, bodyPaint, indent = 8f)
            }
            if (study.timelessPrinciple.isNotBlank()) {
                drawWrapped("Principio aplicable hoy:", labelPaint, spaceAfter = 2f)
                drawWrapped(study.timelessPrinciple, bodyPaint, indent = 8f)
            }
        }

        // Section 3: Homiletics
        if (study.introduction.isNotBlank() || points.isNotEmpty() || study.application.isNotBlank() || study.prayerCall.isNotBlank()) {
            drawSectionHeader("3. HOMILÉTICA — Bosquejo para compartir o predicar")
            if (study.introduction.isNotBlank()) {
                drawWrapped("Introducción:", labelPaint, spaceAfter = 2f)
                drawWrapped(study.introduction, bodyPaint, indent = 8f)
            }
            points.forEachIndexed { idx, p ->
                if (p.title.isNotBlank() || p.body.isNotBlank()) {
                    drawWrapped("${idx + 1}. ${p.title.ifBlank { "Punto ${idx + 1}" }}", labelPaint, spaceAfter = 2f)
                    if (p.supportingVerse.isNotBlank()) drawWrapped("Cita: ${p.supportingVerse}", quotePaint, indent = 12f, spaceAfter = 3f)
                    if (p.body.isNotBlank()) drawWrapped(p.body, bodyPaint, indent = 12f, spaceAfter = 3f)
                    if (p.illustration.isNotBlank()) drawWrapped("Ilustración: ${p.illustration}", quotePaint, indent = 12f, spaceAfter = 6f)
                }
            }
            if (study.application.isNotBlank()) {
                drawWrapped("Aplicación práctica:", labelPaint, spaceAfter = 2f)
                drawWrapped(study.application, bodyPaint, indent = 8f)
            }
            if (study.prayerCall.isNotBlank()) {
                drawWrapped("Llamado y Oración final:", labelPaint, spaceAfter = 2f)
                drawWrapped(study.prayerCall, quotePaint, indent = 8f)
            }
        }

        // Footer on last page
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7A8680")
            textSize = 8.5f
        }
        canvas.drawText(
            "QueVaPrimero · Dios antes que todo · Versión Biblia Libre (VBL, CC BY-SA 4.0)",
            margin,
            pageHeight - 22f,
            footerPaint
        )

        pdf.finishPage(page)

        val dir = File(context.cacheDir, "shared_studies").apply { mkdirs() }
        val file = File(dir, "${safeFileName(study.title)}.pdf")
        FileOutputStream(file).use { out -> pdf.writeTo(out) }
        pdf.close()

        shareFile(context, file, "application/pdf", "Compartir estudio en PDF")
    }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(
            Intent.createChooser(intent, chooserTitle).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
