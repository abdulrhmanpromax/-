package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DhikrCategory(
    val titleAr: String,
    val subtitleAr: String
) {
    MORNING("أذكار الصباح", "حصن المسلم في بداية اليوم"),
    EVENING("أذكار المساء", "السكينة والحفظ عند إقبال الليل"),
    AFTER_PRAYER("أذكار بعد الصلاة", "الأذكار المشروعة دبر الصلوات المفروضة"),
    SLEEP("أذكار النوم والاستيقاظ", "أذكار الختام قبل النوم وعند القيام"),
    SALAWAT("صيغ الصلاة على النبي ﷺ", "الصيغ المأثورة وفضائل الصلاة على النبي ﷺ"),
    DUA_JAWAMI("جوامع الدعاء والأذكار", "أدعية نبوية جامعة وأذكار مطلقة")
}

enum class ReminderAudioMode(val labelAr: String) {
    CUSTOM_FILE("ملف صوتي خاص"),
    ARABIC_TTS("نطق عربي تلقائي"),
    GENTLE_CHIME("نغمة هادئة"),
    SILENT_TEXT("إشعار نصي فقط")
}

object BuiltInReminderKeys {
    const val SALAWAT = "builtin_salawat"
    const val MORNING = "builtin_morning"
    const val EVENING = "builtin_evening"
    const val SLEEP = "builtin_sleep"
    const val FRIDAY = "builtin_friday"
}

@Entity(tableName = "adhkar")
data class DhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val title: String,
    val text: String,
    val virtue: String,
    val source: String = "",
    val targetCount: Int,
    val currentCount: Int = 0,
    val lastUpdatedDate: String = "",
    val sortOrder: Int = 0
) {
    val remainingCount: Int
        get() = (targetCount - currentCount).coerceAtLeast(0)

    val isCompleted: Boolean
        get() = currentCount >= targetCount
}

@Entity(tableName = "custom_reminders")
data class CustomReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val systemKey: String = "",
    val title: String,
    val dhikrText: String,
    val isIntervalMode: Boolean = true,
    val intervalMinutes: Int = 15,
    val dailyHour: Int = 9,
    val dailyMinute: Int = 0,
    val fridayOnly: Boolean = false,
    val fridayBoost: Boolean = true,
    val isEnabled: Boolean = false,
    val speakAloud: Boolean = true,
    val audioMode: String = ReminderAudioMode.ARABIC_TTS.name,
    val customAudioPath: String? = null,
    val customAudioName: String? = null,
    val vibrate: Boolean = true,
    val highPriority: Boolean = true,
    val nextTriggerAtMillis: Long = 0L,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val resolvedAudioMode: ReminderAudioMode
        get() = runCatching { ReminderAudioMode.valueOf(audioMode) }.getOrDefault(
            if (speakAloud) ReminderAudioMode.ARABIC_TTS else ReminderAudioMode.SILENT_TEXT
        )

    val isBuiltIn: Boolean
        get() = systemKey.isNotBlank()
}

@Entity(tableName = "daily_logs")
data class DailyLogEntity(
    @PrimaryKey val dateKey: String,
    val morningCompletedCount: Int = 0,
    val eveningCompletedCount: Int = 0,
    val salawatCount: Int = 0,
    val periodicCompletedCount: Int = 0,
    val totalTasbihCount: Int = 0
)

@Entity(tableName = "tasbih_items")
data class TasbihItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val phrase: String,
    val targetCount: Int = 33,
    val totalCount: Int = 0,
    val isCustom: Boolean = false
)
