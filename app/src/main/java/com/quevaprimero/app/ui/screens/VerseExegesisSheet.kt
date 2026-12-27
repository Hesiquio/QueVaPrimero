package com.quevaprimero.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quevaprimero.app.data.db.VerseEntity
import com.quevaprimero.app.data.packs.InterlinearWord
import com.quevaprimero.app.data.packs.LexiconDetail
import com.quevaprimero.app.data.packs.StudyPackManager
import com.quevaprimero.app.data.packs.VerseExegesisData
import com.quevaprimero.app.data.seed.FullBibleCatalog
import com.quevaprimero.app.data.study.SavedOriginalWord
import com.quevaprimero.app.data.study.SpanishOriginalLexicon
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VerseExegesisSheet(
    verse: VerseEntity,
    packManager: StudyPackManager,
    onDismiss: () -> Unit,
    onOpenPacksSettings: () -> Unit,
    onJumpToRef: (String, Int, Int) -> Unit,
    onStartStudyWithVerse: (VerseEntity, List<SavedOriginalWord>, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    val isOldTestament = remember(verse.bookId) { verse.bookId in FullBibleCatalog.oldTestamentIds }

    // Capture the host Activity's real bottom nav-bar height before entering the ModalBottomSheet Dialog window,
    // because some Android OEMs report 0dp nav insets inside Material 3 bottom-sheet dialogs with 3-button nav bars.
    val density = LocalDensity.current
    val hostNavBottomDp = with(density) {
        maxOf(
            WindowInsets.navigationBarsIgnoringVisibility.getBottom(this),
            WindowInsets.safeDrawing.getBottom(this)
        ).toDp()
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var loading by remember(verse.verseKey) { mutableStateOf(true) }
    var data by remember(verse.verseKey) { mutableStateOf<VerseExegesisData?>(null) }
    var selectedWord by remember { mutableStateOf<InterlinearWord?>(null) }
    var lexiconDetail by remember { mutableStateOf<LexiconDetail?>(null) }
    var loadingLexicon by remember { mutableStateOf(false) }
    var collectedWords by remember(verse.verseKey) { mutableStateOf<List<SavedOriginalWord>>(emptyList()) }

    LaunchedEffect(verse.verseKey) {
        loading = true
        data = packManager.loadVerseExegesis(verse.bookId, verse.chapter, verse.verse, isOldTestament)
        loading = false
    }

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
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            Text(
                text = "🔎 Exégesis · ${verse.bookName} ${verse.chapter}:${verse.verse}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // VBL Base Text
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Versión Biblia Libre (VBL)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("“${verse.text}”", style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (loading) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 10.dp))
                    Text("Cargando originales y comparaciones...", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                val ex = data

                // Parallel Spanish Translations (RV1909, BES, BLM if downloaded)
                if (ex != null && ex.parallelTranslations.isNotEmpty()) {
                    Text("Comparación de Traducciones", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    ex.parallelTranslations.forEach { (shortName, txt) ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(shortName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                Text("“$txt”", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                // Original Hebrew / Greek text
                if (ex?.originalText != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                ex.originalLanguageLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                ex.originalText,
                                fontSize = 18.sp,
                                lineHeight = 26.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Word-by-word Interlinear + Strong's
                if (ex != null && ex.interlinearWords.isNotEmpty()) {
                    Text(
                        "Interlineal palabra por palabra (toca una palabra para ver Strong)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ex.interlinearWords.forEach { w ->
                            val hasSpanish = SpanishOriginalLexicon.lookup(w.strongs) != null
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (hasSpanish) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.clickable {
                                    selectedWord = w
                                    lexiconDetail = null
                                    loadingLexicon = true
                                    scope.launch {
                                        lexiconDetail = packManager.lookupStrongsLexicon(w.strongs)
                                        loadingLexicon = false
                                    }
                                }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Text(w.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    if (w.transliteration.isNotBlank()) {
                                        Text(w.transliteration, style = MaterialTheme.typography.labelSmall, fontStyle = FontStyle.Italic)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (w.strongs.isNotBlank()) {
                                            Text(w.strongs, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                        }
                                        val sp = SpanishOriginalLexicon.lookup(w.strongs)?.spanishMeaning?.substringBefore(",")
                                        Text(
                                            sp ?: w.gloss,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Prompt cleanly to enable optional packs if not downloaded yet
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Paquetes de Idiomas Originales y Traducciones (Opcionales)",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                ex?.errorHint
                                    ?: "Para mantener la app liviana, Reina-Valera 1909, Griego Koiné, Hebreo, Interlineal Strong y Referencias Cruzadas se descargan solo si los necesitas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            OutlinedButton(onClick = {
                                onDismiss()
                                onOpenPacksSettings()
                            }) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null)
                                Text("  Ir a Paquetes y Traducciones")
                            }
                        }
                    }
                }

                // Cross-References (TSK)
                if (ex != null && ex.crossRefs.isNotEmpty()) {
                    HorizontalDivider()
                    Text(
                        "Referencias Cruzadas (la Escritura interpreta a la Escritura)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ex.crossRefs.forEach { cr ->
                            val bName = FullBibleCatalog.getBookOrDefault(cr.book).name
                            val refLabel = if (cr.endVerse != null) "$bName ${cr.chapter}:${cr.verse}-${cr.endVerse}" else "$bName ${cr.chapter}:${cr.verse}"
                            SuggestionChip(
                                onClick = {
                                    onDismiss()
                                    onJumpToRef(cr.book, cr.chapter, cr.verse)
                                },
                                label = { Text(refLabel, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                if (collectedWords.isNotEmpty()) {
                    Text(
                        "✓ ${collectedWords.size} palabra(s) del original listas para enviar a tu estudio.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Primary CTA: Open / Create Study in Taller de Prédicas
                val crossRefSummary = ex?.crossRefs?.joinToString(", ") { cr ->
                    val bName = FullBibleCatalog.getBookOrDefault(cr.book).name
                    "$bName ${cr.chapter}:${cr.verse}"
                }.orEmpty()

                Button(
                    onClick = {
                        onDismiss()
                        onStartStudyWithVerse(verse, collectedWords, crossRefSummary)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null)
                    Text("  Llevar al Taller de Estudio / Prédica")
                }

                Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Strong's Word Detail Dialog
    selectedWord?.let { w ->
        AlertDialog(
            onDismissRequest = { selectedWord = null },
            title = { Text("${w.text} (${w.strongs})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (w.transliteration.isNotBlank()) {
                        Text("Pronunciación: ${w.transliteration}", fontStyle = FontStyle.Italic, fontWeight = FontWeight.Medium)
                    }
                    if (w.parsingFull.isNotBlank()) {
                        Text("Morfología: ${w.parsingFull}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    if (loadingLexicon) {
                        Text("Consultando léxico Strong...", style = MaterialTheme.typography.bodySmall)
                    } else {
                        val det = lexiconDetail
                        if (det?.spanishMeaning != null) {
                            Text("Significado (Español):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(det.spanishMeaning, style = MaterialTheme.typography.bodyMedium)
                            det.spanishNote?.let {
                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (!det?.gloss.isNullOrBlank()) {
                            Text("Glosa léxica (STEPBible): ${det?.gloss}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                        if (!det?.definition.isNullOrBlank()) {
                            Text(det!!.definition, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val det = lexiconDetail
                    val meaning = det?.spanishMeaning ?: det?.gloss?.ifBlank { w.gloss } ?: w.gloss
                    val saved = SavedOriginalWord(
                        strongs = w.strongs,
                        original = w.text,
                        transliteration = w.transliteration,
                        parsing = w.parsingFull.ifBlank { w.parsing },
                        meaning = meaning,
                        verseRef = "${verse.bookName} ${verse.chapter}:${verse.verse}"
                    )
                    if (collectedWords.none { it.strongs == saved.strongs && it.original == saved.original }) {
                        collectedWords = collectedWords + saved
                    }
                    selectedWord = null
                }) {
                    Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                    Text(" Guardar al estudio")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedWord = null }) { Text("Cerrar") }
            }
        )
    }
}
