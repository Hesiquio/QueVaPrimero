package com.quevaprimero.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

enum class ReaderThemeMode(val key: String, val label: String, val description: String) {
    LIGHT("LIGHT", "Día", "Papel cálido de alto confort"),
    SEPIA("SEPIA", "Sepia", "Tono crema suave para leer sin fatiga"),
    AMOLED_KINDLE("AMOLED_KINDLE", "AMOLED Ahorro", "Negro puro #000000: máximo ahorro de batería"),
    EINK_KINDLE("EINK_KINDLE", "Papel E-Ink", "Escala de grises mate estilo tinta electrónica");

    val isKindleBatterySaver: Boolean
        get() = this == AMOLED_KINDLE || this == EINK_KINDLE

    companion object {
        fun fromKey(key: String?): ReaderThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class ReaderFontOption(val key: String, val label: String, val hint: String) {
    LEXEND("LEXEND", "Lexend", "Reduce la fatiga visual y ayuda a mantener el renglón"),
    ATKINSON("ATKINSON", "Atkinson", "Ultra legible: letras claramente diferenciadas"),
    LITERATA("LITERATA", "Literata", "Estilo libro clásico de lectura cómoda"),
    SYSTEM("SYSTEM", "Sistema", "Fuente predeterminada de Android");

    companion object {
        fun fromKey(key: String?): ReaderFontOption =
            entries.firstOrNull { it.key == key } ?: LEXEND
    }
}

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val microBlocksEnabled: Boolean = true,
    val readerTheme: ReaderThemeMode = ReaderThemeMode.LIGHT,
    val kindleModeEnabled: Boolean = false,
    val tapToPaginate: Boolean = false,
    val disableAnimations: Boolean = false,
    val readerBrightness: Float = -1f, // -1f = follow system brightness
    val immersiveReader: Boolean = false,
    val adhdFocusMode: Boolean = false,
    val fontOption: ReaderFontOption = ReaderFontOption.LEXEND,
    val fontSizeSp: Float = 19f,
    val lineHeightMultiplier: Float = 1.65f,
    val calmPauseEnabled: Boolean = true,
    val weeklyGoalDays: Int = 4,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 30,
    val ttsSpeed: Float = 1.0f,
    val lastBookId: String = "1JN",
    val lastChapter: Int = 1,
    val lastUnitIndex: Int = 0,
    val lastVerseNumber: Int = 1,
    val lastOpenedEpochDay: Long = 0L,
    val comebackCount: Int = 0,
    val activeTranslationId: String = "spa_vbl"
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val MICRO_BLOCKS = booleanPreferencesKey("micro_blocks")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val KINDLE_MODE = booleanPreferencesKey("kindle_mode")
        val TAP_TO_PAGINATE = booleanPreferencesKey("tap_to_paginate")
        val DISABLE_ANIMATIONS = booleanPreferencesKey("disable_animations")
        val READER_BRIGHTNESS = floatPreferencesKey("reader_brightness")
        val IMMERSIVE_READER = booleanPreferencesKey("immersive_reader")
        val ADHD_FOCUS_MODE = booleanPreferencesKey("adhd_focus_mode")
        val FONT_OPTION = stringPreferencesKey("font_option")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val LINE_HEIGHT = floatPreferencesKey("line_height")
        val CALM_PAUSE = booleanPreferencesKey("calm_pause")
        val WEEKLY_GOAL_DAYS = intPreferencesKey("weekly_goal_days")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val LAST_BOOK_ID = stringPreferencesKey("last_book_id")
        val LAST_CHAPTER = intPreferencesKey("last_chapter")
        val LAST_UNIT_INDEX = intPreferencesKey("last_unit_index")
        val LAST_VERSE = intPreferencesKey("last_verse")
        val LAST_OPENED_DAY = longPreferencesKey("last_opened_day")
        val COMEBACK_COUNT = intPreferencesKey("comeback_count")
        val ACTIVE_TRANSLATION = stringPreferencesKey("active_translation")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            microBlocksEnabled = prefs[Keys.MICRO_BLOCKS] ?: true,
            readerTheme = ReaderThemeMode.fromKey(prefs[Keys.READER_THEME]),
            kindleModeEnabled = prefs[Keys.KINDLE_MODE] ?: false,
            tapToPaginate = prefs[Keys.TAP_TO_PAGINATE] ?: false,
            disableAnimations = prefs[Keys.DISABLE_ANIMATIONS] ?: false,
            readerBrightness = prefs[Keys.READER_BRIGHTNESS] ?: -1f,
            immersiveReader = prefs[Keys.IMMERSIVE_READER] ?: false,
            adhdFocusMode = prefs[Keys.ADHD_FOCUS_MODE] ?: false,
            fontOption = ReaderFontOption.fromKey(prefs[Keys.FONT_OPTION]),
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 19f,
            lineHeightMultiplier = prefs[Keys.LINE_HEIGHT] ?: 1.65f,
            calmPauseEnabled = prefs[Keys.CALM_PAUSE] ?: true,
            weeklyGoalDays = prefs[Keys.WEEKLY_GOAL_DAYS] ?: 4,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 7,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30,
            ttsSpeed = prefs[Keys.TTS_SPEED] ?: 1.0f,
            lastBookId = prefs[Keys.LAST_BOOK_ID] ?: "1JN",
            lastChapter = prefs[Keys.LAST_CHAPTER] ?: 1,
            lastUnitIndex = prefs[Keys.LAST_UNIT_INDEX] ?: 0,
            lastVerseNumber = prefs[Keys.LAST_VERSE] ?: 1,
            lastOpenedEpochDay = prefs[Keys.LAST_OPENED_DAY] ?: 0L,
            comebackCount = prefs[Keys.COMEBACK_COUNT] ?: 0,
            activeTranslationId = prefs[Keys.ACTIVE_TRANSLATION] ?: "spa_vbl"
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun completeOnboarding(
        microBlocks: Boolean,
        adhdFocus: Boolean,
        kindleDefault: Boolean,
        calmPause: Boolean,
        weeklyGoal: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        context.dataStore.edit { p ->
            p[Keys.ONBOARDING_COMPLETED] = true
            p[Keys.MICRO_BLOCKS] = microBlocks
            p[Keys.ADHD_FOCUS_MODE] = adhdFocus
            p[Keys.KINDLE_MODE] = kindleDefault
            if (kindleDefault) {
                p[Keys.READER_THEME] = ReaderThemeMode.AMOLED_KINDLE.key
                p[Keys.DISABLE_ANIMATIONS] = true
            }
            p[Keys.CALM_PAUSE] = calmPause
            p[Keys.WEEKLY_GOAL_DAYS] = weeklyGoal.coerceIn(1, 7)
            p[Keys.REMINDER_ENABLED] = reminderEnabled
            p[Keys.REMINDER_HOUR] = reminderHour
            p[Keys.REMINDER_MINUTE] = reminderMinute
        }
    }

    /**
     * One-time upgrade migration (v1.4.2): older versions auto-enabled tapToPaginate when
     * Modo Libro was toggled. Reset it once so both light and dark modes share the same
     * smooth scroll by default; users can still enable tap-to-paginate independently in TT.
     */
    suspend fun ensurePaginationDecoupledOnce() {
        val migPrefs = context.getSharedPreferences("qvp_prefs_migrations", Context.MODE_PRIVATE)
        if (migPrefs.getBoolean("decoupled_pagination_v142", false)) return
        context.dataStore.edit { p ->
            p[Keys.TAP_TO_PAGINATE] = false
        }
        migPrefs.edit().putBoolean("decoupled_pagination_v142", true).apply()
    }

    suspend fun updateLastPosition(bookId: String, chapter: Int, unitIndex: Int, verseNumber: Int) {
        context.dataStore.edit { p ->
            p[Keys.LAST_BOOK_ID] = bookId
            p[Keys.LAST_CHAPTER] = chapter
            p[Keys.LAST_UNIT_INDEX] = unitIndex
            p[Keys.LAST_VERSE] = verseNumber
        }
    }

    suspend fun setKindleMode(enabled: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.KINDLE_MODE] = enabled
            if (enabled) {
                val current = ReaderThemeMode.fromKey(p[Keys.READER_THEME])
                if (!current.isKindleBatterySaver) {
                    p[Keys.READER_THEME] = ReaderThemeMode.AMOLED_KINDLE.key
                }
                p[Keys.DISABLE_ANIMATIONS] = true
            } else {
                val current = ReaderThemeMode.fromKey(p[Keys.READER_THEME])
                if (current.isKindleBatterySaver) {
                    p[Keys.READER_THEME] = ReaderThemeMode.LIGHT.key
                }
                p[Keys.DISABLE_ANIMATIONS] = false
                p[Keys.IMMERSIVE_READER] = false
                p[Keys.READER_BRIGHTNESS] = -1f
            }
        }
    }

    suspend fun setReaderTheme(theme: ReaderThemeMode) {
        context.dataStore.edit { p ->
            p[Keys.READER_THEME] = theme.key
            p[Keys.KINDLE_MODE] = theme.isKindleBatterySaver
        }
    }

    suspend fun setTapToPaginate(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TAP_TO_PAGINATE] = enabled }
    }

    suspend fun setDisableAnimations(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DISABLE_ANIMATIONS] = enabled }
    }

    suspend fun setReaderBrightness(brightness: Float) {
        context.dataStore.edit { it[Keys.READER_BRIGHTNESS] = brightness }
    }

    suspend fun setImmersiveReader(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IMMERSIVE_READER] = enabled }
    }

    suspend fun setAdhdFocusMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADHD_FOCUS_MODE] = enabled }
    }

    suspend fun setMicroBlocks(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MICRO_BLOCKS] = enabled }
    }

    suspend fun setFontOption(option: ReaderFontOption) {
        context.dataStore.edit { it[Keys.FONT_OPTION] = option.key }
    }

    suspend fun setFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(14f, 30f) }
    }

    suspend fun setLineHeight(multiplier: Float) {
        context.dataStore.edit { it[Keys.LINE_HEIGHT] = multiplier.coerceIn(1.25f, 2.2f) }
    }

    suspend fun setCalmPause(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CALM_PAUSE] = enabled }
    }

    suspend fun setWeeklyGoal(days: Int) {
        context.dataStore.edit { it[Keys.WEEKLY_GOAL_DAYS] = days.coerceIn(1, 7) }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { p ->
            p[Keys.REMINDER_ENABLED] = enabled
            p[Keys.REMINDER_HOUR] = hour
            p[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.6f, 1.8f) }
    }

    suspend fun recordAppOpen(todayEpochDay: Long): Boolean {
        var isComeback = false
        context.dataStore.edit { p ->
            val prev = p[Keys.LAST_OPENED_DAY] ?: 0L
            if (prev > 0L && (todayEpochDay - prev) >= 5L) {
                isComeback = true
                p[Keys.COMEBACK_COUNT] = (p[Keys.COMEBACK_COUNT] ?: 0) + 1
            }
            p[Keys.LAST_OPENED_DAY] = todayEpochDay
        }
        return isComeback
    }

    suspend fun setActiveTranslation(translationId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_TRANSLATION] = translationId }
    }

    suspend fun restoreFromBackup(prefs: UserPreferences) {
        context.dataStore.edit { p ->
            p[Keys.ONBOARDING_COMPLETED] = prefs.onboardingCompleted
            p[Keys.MICRO_BLOCKS] = prefs.microBlocksEnabled
            p[Keys.READER_THEME] = prefs.readerTheme.key
            p[Keys.KINDLE_MODE] = prefs.kindleModeEnabled
            p[Keys.TAP_TO_PAGINATE] = prefs.tapToPaginate
            p[Keys.DISABLE_ANIMATIONS] = prefs.disableAnimations
            p[Keys.READER_BRIGHTNESS] = prefs.readerBrightness
            p[Keys.IMMERSIVE_READER] = prefs.immersiveReader
            p[Keys.ADHD_FOCUS_MODE] = prefs.adhdFocusMode
            p[Keys.FONT_OPTION] = prefs.fontOption.key
            p[Keys.FONT_SIZE_SP] = prefs.fontSizeSp
            p[Keys.LINE_HEIGHT] = prefs.lineHeightMultiplier
            p[Keys.CALM_PAUSE] = prefs.calmPauseEnabled
            p[Keys.WEEKLY_GOAL_DAYS] = prefs.weeklyGoalDays
            p[Keys.REMINDER_ENABLED] = prefs.reminderEnabled
            p[Keys.REMINDER_HOUR] = prefs.reminderHour
            p[Keys.REMINDER_MINUTE] = prefs.reminderMinute
            p[Keys.TTS_SPEED] = prefs.ttsSpeed
            p[Keys.LAST_BOOK_ID] = prefs.lastBookId
            p[Keys.LAST_CHAPTER] = prefs.lastChapter
            p[Keys.LAST_UNIT_INDEX] = prefs.lastUnitIndex
            p[Keys.LAST_VERSE] = prefs.lastVerseNumber
            p[Keys.COMEBACK_COUNT] = prefs.comebackCount
            p[Keys.ACTIVE_TRANSLATION] = prefs.activeTranslationId
        }
    }
}
