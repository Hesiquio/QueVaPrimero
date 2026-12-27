package com.quevaprimero.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.quevaprimero.app.R
import com.quevaprimero.app.data.prefs.ReaderFontOption
import com.quevaprimero.app.data.prefs.ReaderThemeMode

// Brand colors — serene forest olive, warm parchment, soft gold
val ForestDeep = Color(0xFF1B4332)
val ForestMedium = Color(0xFF2D6A4F)
val ForestSoft = Color(0xFFD8F3DC)
val GoldWarm = Color(0xFFD4A017)
val GoldLight = Color(0xFFFFF3CC)
val ParchmentBg = Color(0xFFFAF7F0)
val ParchmentSurface = Color(0xFFFFFFFF)
val ParchmentVariant = Color(0xFFF1EBDD)
val InkDark = Color(0xFF1C231F)
val InkMuted = Color(0xFF5A655F)

val LexendFontFamily = FontFamily(
    Font(R.font.lexend_regular, FontWeight.Normal),
    Font(R.font.lexend_bold, FontWeight.SemiBold),
    Font(R.font.lexend_bold, FontWeight.Bold)
)

val AtkinsonFontFamily = FontFamily(
    Font(R.font.atkinson_regular, FontWeight.Normal),
    Font(R.font.atkinson_bold, FontWeight.SemiBold),
    Font(R.font.atkinson_bold, FontWeight.Bold)
)

val LiterataFontFamily = FontFamily(
    Font(R.font.literata_regular, FontWeight.Normal),
    Font(R.font.literata_bold, FontWeight.SemiBold),
    Font(R.font.literata_bold, FontWeight.Bold)
)

fun ReaderFontOption.toFontFamily(): FontFamily = when (this) {
    ReaderFontOption.LEXEND -> LexendFontFamily
    ReaderFontOption.ATKINSON -> AtkinsonFontFamily
    ReaderFontOption.LITERATA -> LiterataFontFamily
    ReaderFontOption.SYSTEM -> FontFamily.SansSerif
}

data class ReaderPalette(
    val background: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val verseNumber: Color,
    val accent: Color,
    val dimmedAlpha: Float,
    val isDark: Boolean
)

fun ReaderThemeMode.toPalette(): ReaderPalette = when (this) {
    ReaderThemeMode.LIGHT -> ReaderPalette(
        background = Color(0xFFFAF7F0),
        surface = Color(0xFFFFFFFF),
        textPrimary = Color(0xFF1C231F),
        textSecondary = Color(0xFF5A655F),
        verseNumber = Color(0xFF2D6A4F),
        accent = Color(0xFF1B4332),
        dimmedAlpha = 0.50f,
        isDark = false
    )
    ReaderThemeMode.SEPIA -> ReaderPalette(
        background = Color(0xFFF4ECD8),
        surface = Color(0xFFEDE2C8),
        textPrimary = Color(0xFF33291E),
        textSecondary = Color(0xFF6B5B47),
        verseNumber = Color(0xFF8B5E34),
        accent = Color(0xFF6F4E2E),
        dimmedAlpha = 0.50f,
        isDark = false
    )
    ReaderThemeMode.AMOLED_KINDLE -> ReaderPalette(
        background = Color(0xFF000000), // Pure black turns off AMOLED pixels for real battery saving
        surface = Color(0xFF0D0D0D),
        textPrimary = Color(0xFFDCDCDC),
        textSecondary = Color(0xFF8C8C8C),
        verseNumber = Color(0xFFC9A227),
        accent = Color(0xFFE0B84D),
        dimmedAlpha = 0.45f,
        isDark = true
    )
    ReaderThemeMode.EINK_KINDLE -> ReaderPalette(
        background = Color(0xFFEBEAE4), // Matte low-glare e-ink paper tone
        surface = Color(0xFFE2E1DB),
        textPrimary = Color(0xFF161616),
        textSecondary = Color(0xFF555555),
        verseNumber = Color(0xFF3A3A3A),
        accent = Color(0xFF222222),
        dimmedAlpha = 0.48f,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = ForestDeep,
    onPrimary = Color.White,
    primaryContainer = ForestSoft,
    onPrimaryContainer = ForestDeep,
    secondary = GoldWarm,
    onSecondary = Color.White,
    secondaryContainer = GoldLight,
    onSecondaryContainer = Color(0xFF473300),
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentSurface,
    onSurface = InkDark,
    surfaceVariant = ParchmentVariant,
    onSurfaceVariant = InkMuted
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8AD8A8),
    onPrimary = Color(0xFF062918),
    primaryContainer = Color(0xFF173D2B),
    onPrimaryContainer = Color(0xFFD8F3DC),
    secondary = Color(0xFFE9C46A),
    onSecondary = Color(0xFF362700),
    secondaryContainer = Color(0xFF4C3A0B),
    onSecondaryContainer = Color(0xFFFFF3CC),
    background = Color(0xFF000000),
    onBackground = Color(0xFFE4E4E4),
    surface = Color(0xFF111312),
    onSurface = Color(0xFFE4E4E4),
    surfaceVariant = Color(0xFF1C211E),
    onSurfaceVariant = Color(0xFFA0ABA4)
)

@Composable
fun QueVaPrimeroTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val base = Typography()
    val customTypography = Typography(
        displayLarge = base.displayLarge.copy(fontFamily = LexendFontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = LexendFontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = LexendFontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = LexendFontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = LexendFontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = LexendFontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = LexendFontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = LexendFontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = LexendFontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = LexendFontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = LexendFontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = LexendFontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = LexendFontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = LexendFontFamily)
    )

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = customTypography,
        content = content
    )
}
