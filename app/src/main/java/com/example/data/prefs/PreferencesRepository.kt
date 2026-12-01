package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dhikrDataStore: DataStore<Preferences> by preferencesDataStore(name = "dhikr_preferences")

enum class ThemeMode(val labelAr: String) {
    CHARCOAL_DARK("فحمي"),
    LIGHT("نهاري"),
    SYSTEM("تلقائي")
}

enum class CharcoalTone(val labelAr: String) {
    CLASSIC_CARBON("فحمي أبل"),
    WARM_SLATE("فحمي دافئ"),
    DEEP_NIGHT("ليلي عميق")
}

enum class AccentPalette(val labelAr: String) {
    MINT("أخضر أبل"),
    APPLE_BLUE("أزرق أبل"),
    AMBER("كهرماني"),
    INDIGO("نيلي"),
    TEAL("سماوي")
}

enum class SalawatFormula(
    val shortTitle: String,
    val fullText: String
) {
    MUKHTASARA(
        shortTitle = "الصيغة المختصرة",
        fullText = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ"
    ),
    ALI_MUHAMMAD(
        shortTitle = "على محمد وآل محمد",
        fullText = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ"
    ),
    IBRAHIMIYYA(
        shortTitle = "الصلاة الإبراهيمية",
        fullText = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَىٰ إِبْرَاهِيمَ وَعَلَىٰ آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ"
    )
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.CHARCOAL_DARK,
    val charcoalTone: CharcoalTone = CharcoalTone.CLASSIC_CARBON,
    val accentPalette: AccentPalette = AccentPalette.MINT,
    val fontScale: Float = 1.0f,
    val useAmiriForAdhkar: Boolean = false,
    val showDiacritics: Boolean = true,
    // Daily Salawat Goal & Selected Formula
    val dailySalawatGoal: Int = 100,
    val selectedSalawatFormula: SalawatFormula = SalawatFormula.MUKHTASARA,
    // Default custom audio (MP3/M4A)
    val defaultCustomAudioPath: String = "",
    val defaultCustomAudioName: String = "",
    // Voice / TTS Settings
    val ttsSpeechRate: Float = 0.92f,
    val ttsPitch: Float = 1.0f,
    val respectSilentMode: Boolean = true,
    // Notification Settings
    val notificationsMasterEnabled: Boolean = true,
    val defaultHeadsUp: Boolean = true,
    val defaultVibrate: Boolean = true,
    val showQuickDoneAction: Boolean = true,
    // Quiet Hours (Sleep Mode)
    val quietHoursEnabled: Boolean = true,
    val quietStartHour: Int = 23,
    val quietStartMinute: Int = 0,
    val quietEndHour: Int = 5,
    val quietEndMinute: Int = 0
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CHARCOAL_TONE = stringPreferencesKey("charcoal_tone")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val USE_AMIRI = booleanPreferencesKey("use_amiri_adhkar")
        val SHOW_DIACRITICS = booleanPreferencesKey("show_diacritics")

        val SALAWAT_GOAL = intPreferencesKey("salawat_daily_goal")
        val SALAWAT_FORMULA = stringPreferencesKey("salawat_formula")

        val DEFAULT_AUDIO_PATH = stringPreferencesKey("default_audio_path")
        val DEFAULT_AUDIO_NAME = stringPreferencesKey("default_audio_name")

        val TTS_RATE = floatPreferencesKey("tts_rate")
        val TTS_PITCH = floatPreferencesKey("tts_pitch")
        val RESPECT_SILENT = booleanPreferencesKey("respect_silent")

        val NOTIF_MASTER = booleanPreferencesKey("notif_master")
        val DEFAULT_HEADS_UP = booleanPreferencesKey("default_heads_up")
        val DEFAULT_VIBRATE = booleanPreferencesKey("default_vibrate")
        val SHOW_QUICK_DONE = booleanPreferencesKey("show_quick_done")

        val QUIET_ENABLED = booleanPreferencesKey("quiet_enabled")
        val QUIET_START_H = intPreferencesKey("quiet_start_h")
        val QUIET_START_M = intPreferencesKey("quiet_start_m")
        val QUIET_END_H = intPreferencesKey("quiet_end_h")
        val QUIET_END_M = intPreferencesKey("quiet_end_m")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dhikrDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.CHARCOAL_DARK,
            charcoalTone = prefs[Keys.CHARCOAL_TONE]?.let { runCatching { CharcoalTone.valueOf(it) }.getOrNull() }
                ?: CharcoalTone.CLASSIC_CARBON,
            accentPalette = prefs[Keys.ACCENT_PALETTE]?.let { runCatching { AccentPalette.valueOf(it) }.getOrNull() }
                ?: AccentPalette.MINT,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.40f),
            useAmiriForAdhkar = prefs[Keys.USE_AMIRI] ?: false,
            showDiacritics = prefs[Keys.SHOW_DIACRITICS] ?: true,
            dailySalawatGoal = (prefs[Keys.SALAWAT_GOAL] ?: 100).coerceIn(10, 10000),
            selectedSalawatFormula = prefs[Keys.SALAWAT_FORMULA]?.let {
                runCatching { SalawatFormula.valueOf(it) }.getOrNull()
            } ?: SalawatFormula.MUKHTASARA,
            defaultCustomAudioPath = prefs[Keys.DEFAULT_AUDIO_PATH] ?: "",
            defaultCustomAudioName = prefs[Keys.DEFAULT_AUDIO_NAME] ?: "",
            ttsSpeechRate = (prefs[Keys.TTS_RATE] ?: 0.92f).coerceIn(0.6f, 1.4f),
            ttsPitch = (prefs[Keys.TTS_PITCH] ?: 1.0f).coerceIn(0.75f, 1.25f),
            respectSilentMode = prefs[Keys.RESPECT_SILENT] ?: true,
            notificationsMasterEnabled = prefs[Keys.NOTIF_MASTER] ?: true,
            defaultHeadsUp = prefs[Keys.DEFAULT_HEADS_UP] ?: true,
            defaultVibrate = prefs[Keys.DEFAULT_VIBRATE] ?: true,
            showQuickDoneAction = prefs[Keys.SHOW_QUICK_DONE] ?: true,
            quietHoursEnabled = prefs[Keys.QUIET_ENABLED] ?: true,
            quietStartHour = prefs[Keys.QUIET_START_H] ?: 23,
            quietStartMinute = prefs[Keys.QUIET_START_M] ?: 0,
            quietEndHour = prefs[Keys.QUIET_END_H] ?: 5,
            quietEndMinute = prefs[Keys.QUIET_END_M] ?: 0
        )
    }

    suspend fun getCurrentPreferences(): UserPreferences = preferencesFlow.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dhikrDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCharcoalTone(tone: CharcoalTone) {
        context.dhikrDataStore.edit { it[Keys.CHARCOAL_TONE] = tone.name }
    }

    suspend fun setAccentPalette(palette: AccentPalette) {
        context.dhikrDataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
    }

    suspend fun setFontScale(scale: Float) {
        context.dhikrDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.40f) }
    }

    suspend fun setUseAmiriForAdhkar(enabled: Boolean) {
        context.dhikrDataStore.edit { it[Keys.USE_AMIRI] = enabled }
    }

    suspend fun setShowDiacritics(show: Boolean) {
        context.dhikrDataStore.edit { it[Keys.SHOW_DIACRITICS] = show }
    }

    suspend fun setDailySalawatGoal(goal: Int) {
        context.dhikrDataStore.edit { it[Keys.SALAWAT_GOAL] = goal.coerceIn(10, 10000) }
    }

    suspend fun setSelectedSalawatFormula(formula: SalawatFormula) {
        context.dhikrDataStore.edit { it[Keys.SALAWAT_FORMULA] = formula.name }
    }

    suspend fun setDefaultCustomAudio(path: String, displayName: String) {
        context.dhikrDataStore.edit {
            it[Keys.DEFAULT_AUDIO_PATH] = path
            it[Keys.DEFAULT_AUDIO_NAME] = displayName
        }
    }

    suspend fun setTtsSpeechRate(rate: Float) {
        context.dhikrDataStore.edit { it[Keys.TTS_RATE] = rate.coerceIn(0.6f, 1.4f) }
    }

    suspend fun setRespectSilentMode(enabled: Boolean) {
        context.dhikrDataStore.edit { it[Keys.RESPECT_SILENT] = enabled }
    }

    suspend fun setNotificationsMasterEnabled(enabled: Boolean) {
        context.dhikrDataStore.edit { it[Keys.NOTIF_MASTER] = enabled }
    }

    suspend fun setDefaultHeadsUp(enabled: Boolean) {
        context.dhikrDataStore.edit { it[Keys.DEFAULT_HEADS_UP] = enabled }
    }

    suspend fun setDefaultVibrate(enabled: Boolean) {
        context.dhikrDataStore.edit { it[Keys.DEFAULT_VIBRATE] = enabled }
    }

    suspend fun setShowQuickDoneAction(enabled: Boolean) {
        context.dhikrDataStore.edit { it[Keys.SHOW_QUICK_DONE] = enabled }
    }

    suspend fun setQuietHoursEnabled(enabled: Boolean) {
        context.dhikrDataStore.edit { it[Keys.QUIET_ENABLED] = enabled }
    }

    suspend fun setQuietHoursStart(hour: Int, minute: Int) {
        context.dhikrDataStore.edit {
            it[Keys.QUIET_START_H] = hour
            it[Keys.QUIET_START_M] = minute
        }
    }

    suspend fun setQuietHoursEnd(hour: Int, minute: Int) {
        context.dhikrDataStore.edit {
            it[Keys.QUIET_END_H] = hour
            it[Keys.QUIET_END_M] = minute
        }
    }
}
