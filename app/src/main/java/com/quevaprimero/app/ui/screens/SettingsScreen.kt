package com.quevaprimero.app.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quevaprimero.app.BuildConfig
import com.quevaprimero.app.data.prefs.ReaderFontOption
import com.quevaprimero.app.data.prefs.ReaderThemeMode
import com.quevaprimero.app.data.prefs.UserPreferences
import com.quevaprimero.app.data.update.AppUpdateInfo

private const val MERCADO_PAGO_URL = "https://link.mercadopago.com.mx/cafedehesiquio"
private const val PAYPAL_URL = "https://www.paypal.com/paypalme/hesiquiozarate"
private const val CONTACT_EMAIL = "hesiquiozarate@gmail.com"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    installedPacksCount: Int,
    activeTranslationLabel: String,
    availableUpdate: AppUpdateInfo?,
    isCheckingUpdate: Boolean,
    onCheckUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onBack: () -> Unit,
    onOpenStudyPacks: () -> Unit,
    onOpenMusicLibrary: () -> Unit,
    onToast: (String) -> Unit,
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
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }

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
                title = {
                    Text(
                        "Ajustes y Respaldo",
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
                    OutlinedButton(
                        onClick = onOpenMusicLibrary,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("🎵 Ambiente Musical (32 pistas + Tu Música)")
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

            // Modo Libro & Reading Defaults
            item {
                SectionCard("Modo Libro y Ahorro de Batería") {
                    SettingSwitch(
                        "Modo Libro (ahorro máximo)",
                        "Fondo negro puro AMOLED, paginación por toque y sin animaciones",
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

            // Focus & Gentle Rhythm
            item {
                SectionCard("Enfoque y Ritmo sin Culpa") {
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

            // Support the project & Feedback contact card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                Icons.Default.LocalCafe,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                "Apoya este proyecto con un café ☕",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            "QueVaPrimero es 100% gratuita, sin anuncios ni suscripciones. Si esta app ha sido de bendición para acercarte a Dios y te nace apoyar para seguir manteniéndola y mejorándola, puedes invitarme un café aquí:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            "“Cada uno dé según lo que haya decidido en su corazón, no de mala gana ni por obligación, porque Dios ama al que da con alegría.” (2 Corintios 9:7)",
                            style = MaterialTheme.typography.labelSmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(MERCADO_PAGO_URL)))
                                    }.onFailure {
                                        onToast("No se pudo abrir el enlace de Mercado Pago")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = null)
                                Text(" Mercado Pago", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PAYPAL_URL)))
                                    }.onFailure {
                                        onToast("No se pudo abrir el enlace de PayPal")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.LocalCafe, contentDescription = null)
                                Text(" PayPal", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            "¿Tienes ideas, sugerencias o encontraste algún detalle?",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:$CONTACT_EMAIL")
                                        putExtra(Intent.EXTRA_SUBJECT, "Opinión sobre QueVaPrimero v${BuildConfig.VERSION_NAME}")
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(mailIntent, "Enviar opinión por correo"))
                                    }.onFailure {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Correo", CONTACT_EMAIL))
                                        onToast("Correo copiado: $CONTACT_EMAIL")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Email, contentDescription = null)
                                Text("  Escribir opinión", style = MaterialTheme.typography.labelMedium)
                            }
                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Correo", CONTACT_EMAIL))
                                    onToast("Correo copiado: $CONTACT_EMAIL ✓")
                                }
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copiar correo",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Text(
                            "Contacto: $CONTACT_EMAIL · ¡Gracias y que Dios te bendiga!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // About QueVaPrimero, Updates & Full Legal Credits
            item {
                SectionCard("Acerca de QueVaPrimero y Créditos") {
                    Text(
                        "QueVaPrimero v${BuildConfig.VERSION_NAME} · Dios antes que todo",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "App nativa 100% offline, diseñada para personas que deseamos poner a Dios primero, con la Biblia completa (66 libros, 31,086 versículos) y el plan guiado 'Empezar por Jesús'.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (availableUpdate != null) {
                        Button(
                            onClick = onOpenUpdateDialog,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("✨ Descargar v${availableUpdate.latestVersion}")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onCheckUpdates,
                            enabled = !isCheckingUpdate,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isCheckingUpdate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Buscando actualizaciones...")
                            } else {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Buscar actualizaciones")
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { showCreditsDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ver créditos y licencias completas")
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Versión Biblia Libre (VBL) · CC BY-SA 4.0 · Paquetes opcionales de Dominio Público y CC BY 4.0 · Tipografías SIL OFL 1.1.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showCreditsDialog) {
        AlertDialog(
            onDismissRequest = { showCreditsDialog = false },
            title = { Text("Créditos y Licencias") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Versión Biblia Libre (VBL / Spanish Free Bible Version)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "Copyright © 2018–2020 Free Bible Ministry, Inc. Traducción: Dr. Jonathan Gallagher y Shelly Barrios de Ávila. Fuente: ebible.org/details.php?id=spavbl. Licencia: Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0 — creativecommons.org/licenses/by-sa/4.0/).",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        "Griego Koiné del Nuevo Testamento (SBLGNT)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "Copyright © 2010 Society of Biblical Literature y Logos Bible Software. Distribuido bajo licencia Creative Commons Attribution 4.0 International (CC BY 4.0).",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        "Léxicos Breves Strong (TBESH / TBESG)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "STEPBible.org / Tyndale House, Cambridge. Distribuido bajo licencia Creative Commons Attribution 4.0 International (CC BY 4.0).",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        "Referencias Cruzadas Bíblicas",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "OpenBible.info / Free Use Bible API (bible.helloao.org). Distribuido bajo licencia Creative Commons Attribution 4.0 International (CC BY 4.0).",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        "Paquetes de Dominio Público (descarga opcional)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "Reina-Valera 1909 (spa_r09), Biblia en Español Sencillo (spa_bes), Biblia Libre para el Mundo (spa_blm), Hebreo Original Westminster Leningrad Codex (hbo_wlc) y BSB Interlinear (bsb-interlinear).",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        "Música instrumental y sonidos ambientales (descarga opcional)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "Pistas vía Wikimedia Commons: Kevin MacLeod (incompetech.com, CC BY 2.0 / CC BY 3.0), Jason Shaw (Audionautix, CC BY 3.0), Aitua (CC BY-SA 4.0), Liam Riley / The Fitzcarraldos (CC BY-SA 3.0), Effib (CC BY-SA 3.0), USAF Band Strolling Strings y Cori Samuel / PDSounds (Dominio Público).",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        "Tipografías open-source incluidas",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "Lexend, Atkinson Hyperlegible y Literata bajo licencia SIL Open Font License 1.1 (OFL-1.1).",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        "Aviso: QueVaPrimero es una aplicación gratuita de lectura y estudio bíblico; no sustituye orientación pastoral, médica ni profesional.",
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showCreditsDialog = false }) { Text("Cerrar") }
            }
        )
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
