package com.quevaprimero.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quevaprimero.app.BuildConfig
import com.quevaprimero.app.data.prefs.ReaderFontOption
import com.quevaprimero.app.data.prefs.ReaderThemeMode
import com.quevaprimero.app.data.prefs.UserPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    installedPacksCount: Int,
    activeTranslationLabel: String,
    onBack: () -> Unit,
    onOpenStudyPacks: () -> Unit,
    onToggleKindle: (Boolean) -> Unit,
    onSelectTheme: (ReaderThemeMode) -> Unit,
    onSelectFont: (ReaderFontOption) -> Unit,
    onToggleAdhdFocus: (Boolean) -> Unit,
    onToggleMicroBlocks: (Boolean) -> Unit,
    onToggleCalmPause: (Boolean) -> Unit,
    onWeeklyGoalChange: (Int) -> Unit,
    onReminderChange: (Boolean, Int, Int) -> Unit,
    onExportMarkdown: () -> Unit,
    onShareMarkdown: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onReminderChange(true, prefs.reminderHour, prefs.reminderMinute)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Ajustes y Respaldo") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Optional Downloadable Translations & Original-Language Packs
            item {
                SectionCard("Traducciones y Paquetes de Estudio (Opcionales)") {
                    Text(
                        "Traducción activa: $activeTranslationLabel · $installedPacksCount paquete(s) adicional(es) descargado(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "Descarga solo si los necesitas: Reina-Valera 1909, Español Sencillo, Biblia Libre para el Mundo, Griego Koiné (NT), Hebreo Original (AT), Interlineal Strong y Referencias Cruzadas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenStudyPacks,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("📦 Gestionar Paquetes y Traducciones")
                    }
                }
            }
            // Google Drive Auto Backup + Manual Export/Import + Direct Share
            item {
                SectionCard("Respaldo y Exportación (100% tuyo)") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            Text("Android Auto Backup a tu Google Drive: ACTIVO", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Tu base de datos offline y ajustes se respaldan automáticamente en tu cuenta personal de Google Drive (si tienes activada la copia de seguridad en Android).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onExportMarkdown,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Text(" Guardar .md", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onShareMarkdown,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Text(" Enviar .md", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportJsonBackup,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.SaveAlt, contentDescription = null)
                            Text(" Respaldo .json", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onImportJsonBackup,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null)
                            Text(" Restaurar", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Modo Kindle & Reading Defaults
            item {
                SectionCard("Modo Kindle y Ahorro de Batería") {
                    SettingSwitch(
                        "Modo Kindle (ahorro máximo)",
                        "Fondo negro puro AMOLED, paginación por toque, inmersivo y sin animaciones",
                        prefs.kindleModeEnabled,
                        onToggleKindle
                    )
                    Text("Tema del lector", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        ReaderThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.readerTheme == mode,
                                onClick = { onSelectTheme(mode) },
                                label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Text("Tipografía offline", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        ReaderFontOption.entries.forEach { opt ->
                            FilterChip(
                                selected = prefs.fontOption == opt,
                                onClick = { onSelectFont(opt) },
                                label = { Text(opt.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // ADHD Focus & Gentle Rhythm
            item {
                SectionCard("Enfoque TDAH y Ritmo sin Culpa") {
                    SettingSwitch(
                        "Micro-lecturas (2–4 min)",
                        "Divide capítulos largos en partes cortas",
                        prefs.microBlocksEnabled,
                        onToggleMicroBlocks
                    )
                    SettingSwitch(
                        "Regla de enfoque en el lector",
                        "Atenúa versículos vecinos para mantener el hilo",
                        prefs.adhdFocusMode,
                        onToggleAdhdFocus
                    )
                    SettingSwitch(
                        "Pausa serena al abrir (3 seg)",
                        "Frase 'Dios antes que todo' antes de empezar",
                        prefs.calmPauseEnabled,
                        onToggleCalmPause
                    )
                    Text("Meta semanal flexible: ${prefs.weeklyGoalDays} días", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = prefs.weeklyGoalDays.toFloat(),
                        onValueChange = { onWeeklyGoalChange(it.toInt()) },
                        valueRange = 1f..7f,
                        steps = 5
                    )
                }
            }

            // Local Daily Reminder with native Material 3 TimePicker + Boot Persistence
            item {
                SectionCard("Recordatorio Diario Local") {
                    SettingSwitch(
                        "Recordatorio diario (${String.format("%02d:%02d", prefs.reminderHour, prefs.reminderMinute)})",
                        "Notificación local offline que se mantiene activa incluso al reiniciar el teléfono",
                        prefs.reminderEnabled
                    ) { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onReminderChange(enabled, prefs.reminderHour, prefs.reminderMinute)
                        }
                    }
                    if (prefs.reminderEnabled) {
                        OutlinedButton(
                            onClick = { showTimePicker = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = null)
                            Text("  Cambiar hora (${String.format("%02d:%02d", prefs.reminderHour, prefs.reminderMinute)})")
                        }
                    }
                }
            }

            // VBL Legal Attribution & About QueVaPrimero
            item {
                SectionCard("Acerca de QueVaPrimero y Créditos Bíblicos") {
                    Text(
                        "QueVaPrimero v${BuildConfig.VERSION_NAME} · Dios antes que todo",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "App nativa 100% offline con la Biblia completa (66 libros, 31,086 versículos) y el plan guiado 'Empezar por Jesús'.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Créditos de la traducción bíblica (CC BY-SA 4.0):",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        "Versión Biblia Libre (VBL / Spanish Free Bible Version). Copyright © 2018–2020 Free Bible Ministry, Inc. Traducción: Dr. Jonathan Gallagher y Shelly Barrios de Ávila. Fuente: ebible.org/details.php?id=spavbl. Distribuida bajo licencia Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Tipografías open-source incluidas: Lexend, Atkinson Hyperlegible y Literata (SIL Open Font License).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = prefs.reminderHour,
            initialMinute = prefs.reminderMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Elegir hora del recordatorio") },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                Button(onClick = {
                    onReminderChange(true, pickerState.hour, pickerState.minute)
                    showTimePicker = false
                }) { Text("Guardar hora") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
