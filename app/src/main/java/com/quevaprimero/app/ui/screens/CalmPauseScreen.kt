package com.quevaprimero.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.quevaprimero.app.data.seed.StudyPlanCatalog
import com.quevaprimero.app.ui.theme.ForestDeep
import com.quevaprimero.app.ui.theme.GoldWarm
import kotlinx.coroutines.delay

@Composable
fun CalmPauseScreen(
    isKindleMode: Boolean,
    onContinue: () -> Unit
) {
    val phrase = remember { StudyPlanCatalog.mottoPhrases.random() }

    LaunchedEffect(Unit) {
        delay(2800L)
        onContinue()
    }

    val bg = if (isKindleMode) Color.Black else ForestDeep
    val titleColor = if (isKindleMode) Color(0xFFE0B84D) else Color(0xFFF4D35E)
    val bodyColor = Color(0xFFFAF6EE)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .systemBarsPadding()
            .clickable { onContinue() }
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "QUE VA PRIMERO",
                style = MaterialTheme.typography.labelLarge,
                color = titleColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = phrase,
                style = MaterialTheme.typography.headlineSmall,
                color = bodyColor,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Respira hondo · Toca para continuar",
                style = MaterialTheme.typography.bodySmall,
                color = if (isKindleMode) Color(0xFF8C8C8C) else GoldWarm.copy(alpha = 0.85f),
                fontStyle = FontStyle.Italic
            )
        }
    }
}
