package com.quevaprimero.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quevaprimero.app.data.packs.PackCategory
import com.quevaprimero.app.data.packs.PackDownloadState
import com.quevaprimero.app.data.packs.StudyPackInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPacksScreen(
    catalog: List<StudyPackInfo>,
    packState: PackDownloadState,
    activeTranslationId: String,
    installedTranslations: List<Pair<String, String>>,
    onSelectActiveTranslation: (String) -> Unit,
    onDownloadPack: (String) -> Unit,
    onRemovePack: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Paquetes y Traducciones",
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Descargas 100% opcionales",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "QueVaPrimero viene limpia con la Versión Biblia Libre (VBL) offline. Aquí puedes descargar traducciones adicionales (como Reina-Valera 1909) y textos originales en Griego/Hebreo solo si los necesitas. Una vez descargados, funcionan 100% offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (packState.cacheSizeKb > 0) {
                            val mb = packState.cacheSizeKb / 1024f
                            Text(
                                "Espacio usado por paquetes opcionales: ${String.format("%.1f", mb)} MB",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Active Spanish translation switcher (when 1+ extra Spanish translations installed)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Traducción principal del lector",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        installedTranslations.forEach { (id, label) ->
                            FilterChip(
                                selected = activeTranslationId == id,
                                onClick = { onSelectActiveTranslation(id) },
                                label = { Text(label) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Active download progress banner
            if (packState.downloadingId != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(packState.statusText, fontWeight = FontWeight.SemiBold)
                            LinearProgressIndicator(
                                progress = { packState.progressFraction },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            PackCategory.entries.forEach { cat ->
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        cat.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                val packs = catalog.filter { it.category == cat }
                items(packs, key = { it.id }) { pack ->
                    val installed = pack.id in packState.installedIds
                    val isBusy = packState.downloadingId != null

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pack.title, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${pack.sizeHint} · ${pack.licenseNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                if (installed) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Instalado",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                pack.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (installed) {
                                    OutlinedButton(
                                        onClick = { onRemovePack(pack.id) },
                                        enabled = !isBusy
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = null)
                                        Text(" Eliminar")
                                    }
                                } else {
                                    Button(
                                        onClick = { onDownloadPack(pack.id) },
                                        enabled = !isBusy
                                    ) {
                                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                                        Text(if (pack.id == "exegesis_tools") " Activar" else " Descargar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
