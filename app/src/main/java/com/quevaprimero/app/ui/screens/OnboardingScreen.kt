package com.quevaprimero.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quevaprimero.app.data.seed.StudyPlanCatalog

@Composable
fun OnboardingScreen(
    onFinish: (
        microBlocks: Boolean,
        adhdFocus: Boolean,
        kindleDefault: Boolean,
        calmPause: Boolean,
        weeklyGoal: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var microBlocks by remember { mutableStateOf(true) }
    var adhdFocus by remember { mutableStateOf(false) }
    var kindleDefault by remember { mutableStateOf(false) }
    var calmPause by remember { mutableStateOf(true) }
    var weeklyGoal by remember { mutableIntStateOf(4) }
    var reminderEnabled by remember { mutableStateOf(false) }
    var reminderHour by remember { mutableIntStateOf(7) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Step dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(3) { i ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (i == step) 26.dp else 8.dp, 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (i == step) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        when (step) {
            0 -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "QueVaPrimero",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Dios antes que todo",
                        style = MaterialTheme.typography.titleMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Lee el Nuevo Testamento empezando por Jesús, 100% offline con la Versión Biblia Libre (VBL), a tu propio ritmo y sin distracciones.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    StudyPlanCatalog.stages.forEach { stage ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${stage.number}",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Column(modifier = Modifier.padding(start = 12.dp)) {
                                    Text(stage.title, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        stage.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                Column {
                    Text(
                        text = "Diseñada para tu enfoque",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Diseñada para personas que deseamos poner a Dios primero: cero culpa, lecturas breves y ahorro real de batería.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    OnboardingToggleCard(
                        icon = Icons.Default.Psychology,
                        title = "Micro-lecturas (2–4 min)",
                        subtitle = "Divide capítulos largos en bloques breves con tiempo estimado.",
                        checked = microBlocks,
                        onCheckedChange = { microBlocks = it }
                    )
                    OnboardingToggleCard(
                        icon = Icons.Default.Spa,
                        title = "Modo Enfoque",
                        subtitle = "Atenúa versículos vecinos para no perder el renglón + botón de pensamiento rápido.",
                        checked = adhdFocus,
                        onCheckedChange = { adhdFocus = it }
                    )
                    OnboardingToggleCard(
                        icon = Icons.Default.BatteryChargingFull,
                        title = "Iniciar en Modo Libro (Ahorro)",
                        subtitle = "Negro puro AMOLED, paginación por toque y cero animaciones para ahorrar batería.",
                        checked = kindleDefault,
                        onCheckedChange = { kindleDefault = it }
                    )
                    OnboardingToggleCard(
                        icon = Icons.Default.Spa,
                        title = "Pausa breve al abrir (3 seg)",
                        subtitle = "Un respiro con 'Dios antes que todo' antes de empezar a leer.",
                        checked = calmPause,
                        onCheckedChange = { calmPause = it }
                    )
                }
            }

            else -> {
                Column {
                    Text(
                        text = "Tu ritmo, sin presión",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Si un día no puedes leer, no pierdes nada ni se reinicia a cero. Tu progreso se guarda 100% offline y con Auto Backup a tu Google Drive.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Meta semanal amable: $weeklyGoal días por semana",
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = weeklyGoal.toFloat(),
                                onValueChange = { weeklyGoal = it.toInt() },
                                valueRange = 1f..7f,
                                steps = 5
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OnboardingToggleCard(
                        icon = Icons.Default.NotificationsActive,
                        title = "Recordatorio diario suave (${String.format("%02d:30", reminderHour)})",
                        subtitle = "Una notificación tranquila cada mañana para poner a Dios primero.",
                        checked = reminderEnabled,
                        onCheckedChange = { reminderEnabled = it }
                    )

                    if (reminderEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(6, 7, 8, 21).forEach { h ->
                                OutlinedButton(
                                    onClick = { reminderHour = h },
                                    modifier = Modifier.weight(1f),
                                    colors = if (reminderHour == h) ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    ) else ButtonDefaults.outlinedButtonColors()
                                ) {
                                    Text("${h}:30", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Column(modifier = Modifier.padding(start = 12.dp)) {
                                Text(
                                    "Respaldo automático en tu Google Drive",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    "Android Auto Backup está activado para tu base de datos y preferencias. Además puedes exportar a Markdown (.md) en cualquier momento.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Atrás")
                }
            }
            Button(
                onClick = {
                    if (step < 2) {
                        step++
                    } else {
                        onFinish(
                            microBlocks,
                            adhdFocus,
                            kindleDefault,
                            calmPause,
                            weeklyGoal,
                            reminderEnabled,
                            reminderHour,
                            30
                        )
                    }
                },
                modifier = Modifier.weight(1.4f)
            ) {
                Text(if (step < 2) "Siguiente" else "Comenzar ahora")
            }
        }
    }
}

@Composable
private fun OnboardingToggleCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
