package com.quevaprimero.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quevaprimero.app.data.db.StudyEntity
import com.quevaprimero.app.data.study.SavedOriginalWord
import com.quevaprimero.app.data.study.SermonPoint
import com.quevaprimero.app.data.study.SpanishOriginalLexicon
import com.quevaprimero.app.data.study.StudyExporter
import com.quevaprimero.app.data.study.StudyJsonCodec
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyWorkshopListScreen(
    studies: List<StudyEntity>,
    onBack: () -> Unit,
    onCreateNew: () -> Unit,
    onOpenStudy: (StudyEntity) -> Unit,
    onOpenPulpit: (StudyEntity) -> Unit,
    onDeleteStudy: (Long) -> Unit,
    onImportStudyFile: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var shareTarget by remember { mutableStateOf<StudyEntity?>(null) }
    val sdf = remember { SimpleDateFormat("dd MMM yyyy", Locale("es", "MX")) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Taller de Estudio y Prédica",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "Exégesis · Hermenéutica · Homilética",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onImportStudyFile) {
                        Icon(Icons.Default.FileOpen, contentDescription = "Importar estudio .qvp-estudio.json")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateNew,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo estudio o prédica")
            }
        }
    ) { padding ->
        if (studies.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding)
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🔎", style = MaterialTheme.typography.displayMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Tu Taller de Exégesis y Prédicas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Prepara estudios profundos en 3 pasos claros (Exégesis, Hermenéutica y Homilética), predica en Modo Púlpito y compártelos en PDF, WhatsApp, Markdown o archivo QueVaPrimero.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(onClick = onCreateNew, shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("  Crear primer estudio")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onImportStudyFile, shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.FileOpen, contentDescription = null)
                    Text("  Importar estudio recibido (.json)")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(studies, key = { it.id }) { study ->
                    val pointsCount = StudyJsonCodec.decodePoints(study.outlinePointsJson).count { it.title.isNotBlank() || it.body.isNotBlank() }
                    val wordsCount = StudyJsonCodec.decodeWords(study.originalWordsJson).size

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenStudy(study) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        study.title.ifBlank { "Estudio sin título" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (study.passageRef.isNotBlank()) {
                                        Text(
                                            study.passageRef,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        "${sdf.format(Date(study.updatedAt))} · $wordsCount palabras Strong · $pointsCount puntos",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteStudy(study.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar estudio")
                                }
                            }
                            if (study.centralIdea.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "💡 ${study.centralIdea}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onOpenPulpit(study) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null)
                                    Text(" Modo Púlpito", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { shareTarget = study },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null)
                                    Text(" Compartir (4)", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    shareTarget?.let { study ->
        StudyShareSheet(
            study = study,
            onDismiss = { shareTarget = null },
            onSharePdf = {
                scope.launch { StudyExporter.generateAndSharePdf(context, study) }
                shareTarget = null
            },
            onShareWhatsApp = {
                StudyExporter.shareWhatsAppText(context, study)
                shareTarget = null
            },
            onShareMarkdown = {
                scope.launch { StudyExporter.shareMarkdownFile(context, study) }
                shareTarget = null
            },
            onShareJson = {
                scope.launch { StudyExporter.shareStudyJson(context, study) }
                shareTarget = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyEditorScreen(
    initialStudy: StudyEntity,
    onBack: () -> Unit,
    onSave: (StudyEntity) -> Unit,
    onOpenPulpit: (StudyEntity) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(initialStudy.id) { mutableStateOf(initialStudy.title) }
    var passageRef by remember(initialStudy.id) { mutableStateOf(initialStudy.passageRef) }
    var passageText by remember(initialStudy.id) { mutableStateOf(initialStudy.passageText) }

    // Paso 1: Exégesis
    var authorAndAudience by remember(initialStudy.id) { mutableStateOf(initialStudy.authorAndAudience) }
    var historicalContext by remember(initialStudy.id) { mutableStateOf(initialStudy.historicalContext) }
    var originalWords by remember(initialStudy.id) {
        mutableStateOf(StudyJsonCodec.decodeWords(initialStudy.originalWordsJson))
    }
    var crossReferences by remember(initialStudy.id) { mutableStateOf(initialStudy.crossReferences) }

    // Paso 2: Hermenéutica
    var centralIdea by remember(initialStudy.id) { mutableStateOf(initialStudy.centralIdea) }
    var aboutGod by remember(initialStudy.id) { mutableStateOf(initialStudy.aboutGod) }
    var timelessPrinciple by remember(initialStudy.id) { mutableStateOf(initialStudy.timelessPrinciple) }

    // Paso 3: Homilética
    var introduction by remember(initialStudy.id) { mutableStateOf(initialStudy.introduction) }
    var outlinePoints by remember(initialStudy.id) {
        mutableStateOf(
            StudyJsonCodec.decodePoints(initialStudy.outlinePointsJson).ifEmpty {
                listOf(SermonPoint(title = "Punto 1"), SermonPoint(title = "Punto 2"))
            }
        )
    }
    var application by remember(initialStudy.id) { mutableStateOf(initialStudy.application) }
    var prayerCall by remember(initialStudy.id) { mutableStateOf(initialStudy.prayerCall) }
    var targetMinutes by remember(initialStudy.id) { mutableIntStateOf(initialStudy.targetMinutes) }

    var activeStep by remember { mutableIntStateOf(0) }
    var showShareSheet by remember { mutableStateOf(false) }
    var showLexiconPicker by remember { mutableStateOf(false) }

    fun buildCurrentEntity(): StudyEntity = initialStudy.copy(
        title = title.ifBlank { passageRef.ifBlank { "Estudio Bíblico" } },
        passageRef = passageRef,
        passageText = passageText,
        authorAndAudience = authorAndAudience,
        historicalContext = historicalContext,
        originalWordsJson = StudyJsonCodec.encodeWords(originalWords),
        crossReferences = crossReferences,
        centralIdea = centralIdea,
        aboutGod = aboutGod,
        timelessPrinciple = timelessPrinciple,
        introduction = introduction,
        outlinePointsJson = StudyJsonCodec.encodePoints(outlinePoints),
        application = application,
        prayerCall = prayerCall,
        targetMinutes = targetMinutes,
        updatedAt = System.currentTimeMillis()
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        title.ifBlank { "Nuevo Estudio" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        onSave(buildCurrentEntity())
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Guardar y volver")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val saved = buildCurrentEntity()
                        onSave(saved)
                        onOpenPulpit(saved)
                    }) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = "Modo Púlpito")
                    }
                    IconButton(onClick = {
                        onSave(buildCurrentEntity())
                        showShareSheet = true
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir en 4 formatos")
                    }
                    IconButton(onClick = { onSave(buildCurrentEntity()) }) {
                        Icon(Icons.Default.Save, contentDescription = "Guardar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = activeStep) {
                listOf("1. Exégesis", "2. Hermenéutica", "3. Homilética").forEachIndexed { idx, label ->
                    Tab(
                        selected = activeStep == idx,
                        onClick = { activeStep = idx },
                        text = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Title + Passage shared across steps
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título del estudio o prédica") },
                    placeholder = { Text("Ej. Jesús, la Luz que vence la oscuridad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = passageRef,
                    onValueChange = { passageRef = it },
                    label = { Text("Pasaje base (versículo o capítulo)") },
                    placeholder = { Text("Ej. Juan 1:1-14 o Salmos 23") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                when (activeStep) {
                    0 -> {
                        StepHintCard("🔎 Paso 1 — Exégesis", "¿Qué dijo el autor original a sus primeros lectores? Observa el texto con cuidado antes de interpretarlo.")
                        OutlinedTextField(
                            value = passageText,
                            onValueChange = { passageText = it },
                            label = { Text("Texto bíblico base") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = authorAndAudience,
                            onValueChange = { authorAndAudience = it },
                            label = { Text("Autor y destinatarios originales") },
                            placeholder = { Text("¿Quién escribió? ¿A quiénes? ¿Qué situación vivían?") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = historicalContext,
                            onValueChange = { historicalContext = it },
                            label = { Text("Contexto histórico y literario") },
                            placeholder = { Text("¿Qué ocurre antes y después del pasaje? ¿Es carta, evangelio, salmo...?") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Original Greek / Hebrew Words Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Palabras del original (${originalWords.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            TextButton(onClick = { showLexiconPicker = true }) {
                                Text("+ Agregar palabra Strong")
                            }
                        }
                        if (originalWords.isEmpty()) {
                            Text(
                                "Toca cualquier versículo en el lector → 'Estudiar' para traer palabras del griego/hebreo, o agrégalas desde el léxico español aquí.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            originalWords.forEachIndexed { idx, w ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "${w.original} (${w.transliteration} · ${w.strongs})",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            if (w.parsing.isNotBlank()) {
                                                Text(w.parsing, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                            }
                                            Text(w.meaning, style = MaterialTheme.typography.bodySmall)
                                        }
                                        IconButton(onClick = {
                                            originalWords = originalWords.toMutableList().also { it.removeAt(idx) }
                                        }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Quitar")
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = crossReferences,
                            onValueChange = { crossReferences = it },
                            label = { Text("Referencias cruzadas") },
                            placeholder = { Text("Otros pasajes que iluminan o confirman este texto...") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    1 -> {
                        StepHintCard("🧭 Paso 2 — Hermenéutica", "¿Cuál es la verdad eterna de Dios en este texto, fiel a su contexto original?")
                        OutlinedTextField(
                            value = centralIdea,
                            onValueChange = { centralIdea = it },
                            label = { Text("Idea central (en 1 sola frase clara)") },
                            placeholder = { Text("Resume el corazón del pasaje en una oración...") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = aboutGod,
                            onValueChange = { aboutGod = it },
                            label = { Text("¿Qué revela sobre Dios y sobre Jesús?") },
                            placeholder = { Text("Su carácter, gracia, santidad, fidelidad, misión...") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = timelessPrinciple,
                            onValueChange = { timelessPrinciple = it },
                            label = { Text("Puente hacia hoy (principio eterno)") },
                            placeholder = { Text("¿Cómo aplica esta verdad hoy sin forzar ni sacar el texto de contexto?") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    else -> {
                        StepHintCard("🎙️ Paso 3 — Homilética", "Organiza el mensaje con claridad para compartirlo en un grupo, estudio bíblico o púlpito.")
                        OutlinedTextField(
                            value = introduction,
                            onValueChange = { introduction = it },
                            label = { Text("Introducción / Gancho") },
                            placeholder = { Text("Pregunta, historia o necesidad cotidiana para abrir el mensaje...") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Puntos del bosquejo (${outlinePoints.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            TextButton(onClick = {
                                outlinePoints = outlinePoints + SermonPoint(title = "Punto ${outlinePoints.size + 1}")
                            }) { Text("+ Añadir punto") }
                        }

                        outlinePoints.forEachIndexed { idx, pt ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Punto ${idx + 1}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        if (outlinePoints.size > 1) {
                                            IconButton(onClick = {
                                                outlinePoints = outlinePoints.toMutableList().also { it.removeAt(idx) }
                                            }) { Icon(Icons.Default.DeleteOutline, contentDescription = "Quitar punto") }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = pt.title,
                                        onValueChange = { v ->
                                            outlinePoints = outlinePoints.toMutableList().also { it[idx] = pt.copy(title = v) }
                                        },
                                        label = { Text("Título del punto") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = pt.supportingVerse,
                                        onValueChange = { v ->
                                            outlinePoints = outlinePoints.toMutableList().also { it[idx] = pt.copy(supportingVerse = v) }
                                        },
                                        label = { Text("Versículo de apoyo") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = pt.body,
                                        onValueChange = { v ->
                                            outlinePoints = outlinePoints.toMutableList().also { it[idx] = pt.copy(body = v) }
                                        },
                                        label = { Text("Desarrollo / Explicación") },
                                        minLines = 2,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = pt.illustration,
                                        onValueChange = { v ->
                                            outlinePoints = outlinePoints.toMutableList().also { it[idx] = pt.copy(illustration = v) }
                                        },
                                        label = { Text("Ilustración o ejemplo cotidiano") },
                                        minLines = 1,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = application,
                            onValueChange = { application = it },
                            label = { Text("Aplicación práctica esta semana") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = prayerCall,
                            onValueChange = { prayerCall = it },
                            label = { Text("Llamado y Oración final") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Meta de tiempo para Modo Púlpito: $targetMinutes min", style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = targetMinutes.toFloat(),
                            onValueChange = { targetMinutes = it.toInt() },
                            valueRange = 5f..60f,
                            steps = 10
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val saved = buildCurrentEntity()
                            onSave(saved)
                            onOpenPulpit(saved)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null)
                        Text("  Modo Púlpito")
                    }
                    OutlinedButton(
                        onClick = {
                            onSave(buildCurrentEntity())
                            showShareSheet = true
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Text("  Compartir (4)")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showShareSheet) {
        val current = buildCurrentEntity()
        StudyShareSheet(
            study = current,
            onDismiss = { showShareSheet = false },
            onSharePdf = {
                scope.launch { StudyExporter.generateAndSharePdf(context, current) }
                showShareSheet = false
            },
            onShareWhatsApp = {
                StudyExporter.shareWhatsAppText(context, current)
                showShareSheet = false
            },
            onShareMarkdown = {
                scope.launch { StudyExporter.shareMarkdownFile(context, current) }
                showShareSheet = false
            },
            onShareJson = {
                scope.launch { StudyExporter.shareStudyJson(context, current) }
                showShareSheet = false
            }
        )
    }

    if (showLexiconPicker) {
        var lexFilter by remember { mutableStateOf("") }
        val entries = remember(lexFilter) {
            val q = lexFilter.trim().lowercase()
            SpanishOriginalLexicon.allEntries().filter {
                q.isEmpty() || it.transliteration.lowercase().contains(q) ||
                    it.spanishMeaning.lowercase().contains(q) ||
                    it.strongs.lowercase().contains(q)
            }
        }
        AlertDialog(
            onDismissRequest = { showLexiconPicker = false },
            title = { Text("Léxico Griego / Hebreo (Offline)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = lexFilter,
                        onValueChange = { lexFilter = it },
                        placeholder = { Text("Buscar (ej. agape, logos, shalom, G5485)...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(modifier = Modifier.height(280.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(entries) { entry ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        originalWords = originalWords + SavedOriginalWord(
                                            strongs = entry.strongs,
                                            original = entry.original,
                                            transliteration = entry.transliteration,
                                            parsing = entry.language,
                                            meaning = "${entry.spanishMeaning}. ${entry.theologicalNote}"
                                        )
                                        showLexiconPicker = false
                                    }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${entry.original} (${entry.transliteration} · ${entry.strongs})", fontWeight = FontWeight.Bold)
                                    Text(entry.spanishMeaning, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLexiconPicker = false }) { Text("Cerrar") } }
        )
    }
}

@Composable
private fun StepHintCard(title: String, desc: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun StudyShareSheet(
    study: StudyEntity,
    onDismiss: () -> Unit,
    onSharePdf: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onShareMarkdown: () -> Unit,
    onShareJson: () -> Unit
) {
    val density = LocalDensity.current
    val hostNavBottomDp = with(density) {
        maxOf(
            WindowInsets.navigationBarsIgnoringVisibility.getBottom(this),
            WindowInsets.safeDrawing.getBottom(this)
        ).toDp()
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { WindowInsets(0) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(bottom = maxOf(hostNavBottomDp, 24.dp))
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Compartir: ${study.title}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Elige el formato que mejor sirva para tu grupo o iglesia:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Button(onClick = onSharePdf, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("1. PDF elegante (imprimir o WhatsApp)")
            }
            OutlinedButton(onClick = onShareWhatsApp, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("2. Texto formateado para WhatsApp / Telegram")
            }
            OutlinedButton(onClick = onShareMarkdown, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Description, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("3. Markdown (.md) para Obsidian / Notion")
            }
            OutlinedButton(onClick = onShareJson, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.FileOpen, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("4. Archivo QueVaPrimero (.qvp-estudio.json)")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
