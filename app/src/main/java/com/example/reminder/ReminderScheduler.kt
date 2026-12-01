package com.example.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import android.os.Build
import com.example.data.db.CustomReminderEntity
import com.example.data.db.DhikrCategory
import com.example.data.prefs.UserPreferences
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class SmartContextualSuggestion(
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val targetCategory: DhikrCategory,
    val isFridaySpecial: Boolean
)

object ReminderTimeUtils {

    private val HIJRI_MONTHS_AR = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun formatHijriAndGregorianDate(date: Date = Date()): Pair<String, String> {
        val gregorian = runCatching {
            val fmt = SimpleDateFormat("EEEE، d MMMM yyyy", Locale.forLanguageTag("ar"))
            fmt.format(date)
        }.getOrDefault("")

        val hijri = runCatching {
            val islamicCal = IslamicCalendar(ULocale("ar_SA@calendar=islamic-umalqura"))
            islamicCal.time = date
            val day = islamicCal.get(IslamicCalendar.DAY_OF_MONTH)
            val month = islamicCal.get(IslamicCalendar.MONTH).coerceIn(0, 11)
            val year = islamicCal.get(IslamicCalendar.YEAR)
            "$day ${HIJRI_MONTHS_AR[month]} $year هـ"
        }.getOrDefault("")

        return hijri to gregorian
    }

    /**
     * Islamic Friday window runs from Thursday Maghrib (~17:30) through Friday Maghrib (~18:30).
     */
    fun isFridayWindow(now: Calendar = Calendar.getInstance()): Boolean {
        val dow = now.get(Calendar.DAY_OF_WEEK)
        val hour = now.get(Calendar.HOUR_OF_DAY)
        return (dow == Calendar.THURSDAY && hour >= 17) ||
            (dow == Calendar.FRIDAY && hour < 19)
    }

    fun isFridayDay(now: Calendar = Calendar.getInstance()): Boolean {
        return now.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    }

    fun getSmartContextualSuggestion(now: Calendar = Calendar.getInstance()): SmartContextualSuggestion {
        val hour = now.get(Calendar.HOUR_OF_DAY)
        if (isFridayWindow(now)) {
            return SmartContextualSuggestion(
                title = "سنن يوم الجمعة والصلاة على النبي ﷺ",
                subtitle = "«أكثروا عليّ من الصلاة يوم الجمعة وليلة الجمعة فإن صلاتكم معروضة عليّ»",
                badgeText = "يوم الجمعة المبارك",
                targetCategory = DhikrCategory.SALAWAT,
                isFridaySpecial = true
            )
        }
        return when (hour) {
            in 4..11 -> SmartContextualSuggestion(
                title = "أذكار الصباح",
                subtitle = "ابدأ صباحك بحصن المسلم والسكينة والطمأنينة",
                badgeText = "الآن • وقت الصباح",
                targetCategory = DhikrCategory.MORNING,
                isFridaySpecial = false
            )
            in 15..20 -> SmartContextualSuggestion(
                title = "أذكار المساء",
                subtitle = "حصّن مساءك بالمعوذات وأذكار المساء المأثورة",
                badgeText = "الآن • وقت المساء",
                targetCategory = DhikrCategory.EVENING,
                isFridaySpecial = false
            )
            in 21..23, in 0..3 -> SmartContextualSuggestion(
                title = "أذكار النوم",
                subtitle = "اختم يومك بأذكار النوم على طهارة وسكينة",
                badgeText = "الآن • قبل النوم",
                targetCategory = DhikrCategory.SLEEP,
                isFridaySpecial = false
            )
            else -> SmartContextualSuggestion(
                title = "أذكار بعد الصلاة وجوامع الدعاء",
                subtitle = "رتّب لسانك بذكر الله دبر الصلوات وفي وسط يومك",
                badgeText = "ذكر وسط النهار",
                targetCategory = DhikrCategory.AFTER_PRAYER,
                isFridaySpecial = false
            )
        }
    }

    fun isInQuietHours(prefs: UserPreferences, now: Calendar = Calendar.getInstance()): Boolean {
        if (!prefs.quietHoursEnabled) return false
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val startMinutes = prefs.quietStartHour * 60 + prefs.quietStartMinute
        val endMinutes = prefs.quietEndHour * 60 + prefs.quietEndMinute

        return if (startMinutes == endMinutes) {
            false
        } else if (startMinutes > endMinutes) {
            nowMinutes >= startMinutes || nowMinutes < endMinutes
        } else {
            nowMinutes in startMinutes until endMinutes
        }
    }

    fun formatTimeAr(hour24: Int, minute: Int): String {
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, period)
    }

    fun formatIntervalAr(minutes: Int): String = when {
        minutes == 1 -> "كل دقيقة"
        minutes == 2 -> "كل دقيقتين"
        minutes in 3..10 -> "كل $minutes دقائق"
        minutes == 15 -> "كل ١٥ دقيقة"
        minutes == 30 -> "كل نصف ساعة"
        minutes == 60 -> "كل ساعة"
        minutes == 120 -> "كل ساعتين"
        minutes % 60 == 0 -> "كل ${minutes / 60} ساعات"
        else -> "كل $minutes دقيقة"
    }

    fun nextDailyTriggerMillis(
        hour: Int,
        minute: Int,
        fridayOnly: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis + 1_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
            if (fridayOnly) {
                while (get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        }
        return cal.timeInMillis
    }

    fun nextIntervalTriggerMillis(
        intervalMinutes: Int,
        fridayBoost: Boolean = false,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val baseMinutes = intervalMinutes.coerceAtLeast(1)
        val effectiveMinutes = if (fridayBoost && isFridayWindow(Calendar.getInstance().apply { timeInMillis = nowMillis })) {
            (baseMinutes / 2).coerceAtLeast(1)
        } else {
            baseMinutes
        }
        return nowMillis + effectiveMinutes * 60_000L
    }
}

class ReminderScheduler(private val context: Context) {

    companion object {
        const val EXTRA_TYPE = "extra_reminder_type"
        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val TYPE_CUSTOM = "custom"
        private const val REQ_CUSTOM_BASE = 10000
    }

    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canUseExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleCustomReminder(reminder: CustomReminderEntity): Long {
        cancelCustomReminder(reminder.id)
        if (!reminder.isEnabled) return 0L

        val triggerAt = if (reminder.isIntervalMode) {
            ReminderTimeUtils.nextIntervalTriggerMillis(
                intervalMinutes = reminder.intervalMinutes,
                fridayBoost = reminder.fridayBoost
            )
        } else {
            ReminderTimeUtils.nextDailyTriggerMillis(
                hour = reminder.dailyHour,
                minute = reminder.dailyMinute,
                fridayOnly = reminder.fridayOnly
            )
        }

        val pendingIntent = buildCustomPendingIntent(reminder.id)
        scheduleAlarmAt(triggerAt, pendingIntent)
        return triggerAt
    }

    fun cancelCustomReminder(reminderId: Int) {
        val pendingIntent = buildCustomPendingIntent(reminderId)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun cancelAllCustom(reminders: List<CustomReminderEntity>) {
        reminders.forEach { cancelCustomReminder(it.id) }
    }

    private fun scheduleAlarmAt(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        runCatching {
            if (canUseExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        }
    }

    private fun buildCustomPendingIntent(reminderId: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_CUSTOM)
            putExtra(EXTRA_REMINDER_ID, reminderId)
        }
        return PendingIntent.getBroadcast(
            context,
            REQ_CUSTOM_BASE + reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
