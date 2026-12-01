package com.example.data.repository

import com.example.data.db.AdhkarSeedData
import com.example.data.db.AppDatabase
import com.example.data.db.BuiltInReminderKeys
import com.example.data.db.CustomReminderEntity
import com.example.data.db.DailyLogEntity
import com.example.data.db.DhikrCategory
import com.example.data.db.DhikrEntity
import com.example.data.db.TasbihItemEntity
import com.example.data.prefs.PreferencesRepository
import com.example.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DhikrRepository(
    private val database: AppDatabase,
    private val preferencesRepository: PreferencesRepository,
    private val reminderScheduler: ReminderScheduler
) {
    private val dhikrDao = database.dhikrDao()
    private val reminderDao = database.customReminderDao()
    private val dailyLogDao = database.dailyLogDao()
    private val tasbihDao = database.tasbihDao()

    fun todayKey(): String = formatDateKey(Date())

    fun observeAllAdhkar(): Flow<List<DhikrEntity>> = dhikrDao.observeAll()

    fun observeByCategory(category: DhikrCategory): Flow<List<DhikrEntity>> =
        dhikrDao.observeByCategory(category.name)

    fun observeAllReminders(): Flow<List<CustomReminderEntity>> =
        reminderDao.observeAll()

    fun observeAllTasbihItems(): Flow<List<TasbihItemEntity>> =
        tasbihDao.observeAll()

    fun observeTodayLog(): Flow<DailyLogEntity> =
        dailyLogDao.observeLog(todayKey()).map { it ?: DailyLogEntity(dateKey = todayKey()) }

    fun observeStreakDays(): Flow<Int> =
        dailyLogDao.observeRecentLogs(30).map { logs ->
            val activeKeys = logs.filter {
                (it.morningCompletedCount + it.eveningCompletedCount + it.salawatCount + it.periodicCompletedCount + it.totalTasbihCount) > 0
            }.map { it.dateKey }.toSet()

            var streak = 0
            val cal = Calendar.getInstance()
            val todayStr = formatDateKey(cal.time)
            if (todayStr !in activeKeys) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            while (formatDateKey(cal.time) in activeKeys) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            }
            streak
        }

    suspend fun ensureSeededAndFreshDay() {
        val today = todayKey()
        if (dhikrDao.getCount() == 0) {
            dhikrDao.insertAll(AdhkarSeedData.allCategoriesSeed(today))
        } else {
            dhikrDao.resetAllIfDateChanged(today)
        }

        if (reminderDao.getCount() == 0) {
            reminderDao.insertAll(AdhkarSeedData.defaultBuiltInAndCustomReminders())
        } else {
            // Ensure all 5 built-in system keys exist
            for (builtIn in AdhkarSeedData.defaultBuiltInAndCustomReminders()) {
                if (reminderDao.getBySystemKey(builtIn.systemKey) == null) {
                    reminderDao.insert(builtIn)
                }
            }
        }

        if (tasbihDao.getCount() == 0) {
            tasbihDao.insertAll(AdhkarSeedData.defaultTasbihItems())
        }

        rescheduleAllEnabledReminders()
    }

    suspend fun incrementDhikrCount(dhikrId: Int): Boolean {
        val item = dhikrDao.getById(dhikrId) ?: return false
        if (item.isCompleted) return false
        val today = todayKey()
        val newCount = (item.currentCount + 1).coerceAtMost(item.targetCount)
        val updated = item.copy(currentCount = newCount, lastUpdatedDate = today)
        dhikrDao.update(updated)

        val currentLog = dailyLogDao.getLog(today) ?: DailyLogEntity(dateKey = today)
        val justCompleted = newCount >= item.targetCount
        val isSalawatCategory = item.category == DhikrCategory.SALAWAT.name ||
            item.title.contains("الصلاة على النبي")

        val updatedLog = currentLog.copy(
            morningCompletedCount = if (justCompleted && item.category == DhikrCategory.MORNING.name) {
                currentLog.morningCompletedCount + 1
            } else {
                currentLog.morningCompletedCount
            },
            eveningCompletedCount = if (justCompleted && item.category == DhikrCategory.EVENING.name) {
                currentLog.eveningCompletedCount + 1
            } else {
                currentLog.eveningCompletedCount
            },
            salawatCount = if (isSalawatCategory) {
                currentLog.salawatCount + 1
            } else {
                currentLog.salawatCount
            },
            totalTasbihCount = currentLog.totalTasbihCount + 1
        )
        dailyLogDao.upsert(updatedLog)
        return justCompleted
    }

    suspend fun resetCategory(category: DhikrCategory) {
        dhikrDao.resetCategory(category.name, todayKey())
    }

    suspend fun resetAllDailyProgress() {
        val today = todayKey()
        dhikrDao.resetAll(today)
        dailyLogDao.upsert(DailyLogEntity(dateKey = today))
        tasbihDao.resetAllCounts()
    }

    suspend fun recordSalawatTap(step: Int = 1): Int {
        val today = todayKey()
        val current = dailyLogDao.getLog(today) ?: DailyLogEntity(dateKey = today)
        val newSalawat = current.salawatCount + step
        dailyLogDao.upsert(
            current.copy(
                salawatCount = newSalawat,
                totalTasbihCount = current.totalTasbihCount + step
            )
        )
        return newSalawat
    }

    suspend fun recordTasbihTap(item: TasbihItemEntity) {
        tasbihDao.update(item.copy(totalCount = item.totalCount + 1))
        val today = todayKey()
        val current = dailyLogDao.getLog(today) ?: DailyLogEntity(dateKey = today)
        val isSalawat = item.phrase.contains("صَلِّ") || item.phrase.contains("صلِّ") || item.phrase.contains("محمد")
        dailyLogDao.upsert(
            current.copy(
                salawatCount = if (isSalawat) current.salawatCount + 1 else current.salawatCount,
                totalTasbihCount = current.totalTasbihCount + 1
            )
        )
    }

    suspend fun addCustomTasbih(phrase: String, target: Int) {
        val clean = phrase.trim()
        if (clean.isEmpty()) return
        tasbihDao.insert(
            TasbihItemEntity(
                phrase = clean,
                targetCount = target.coerceIn(1, 10000),
                totalCount = 0,
                isCustom = true
            )
        )
    }

    suspend fun deleteTasbihItem(item: TasbihItemEntity) {
        if (!item.isCustom) return
        tasbihDao.delete(item)
    }

    suspend fun resetTasbihItem(item: TasbihItemEntity) {
        tasbihDao.update(item.copy(totalCount = 0))
    }

    suspend fun recordPeriodicCompletion() {
        val today = todayKey()
        val current = dailyLogDao.getLog(today) ?: DailyLogEntity(dateKey = today)
        dailyLogDao.upsert(
            current.copy(
                periodicCompletedCount = current.periodicCompletedCount + 1,
                salawatCount = current.salawatCount + 1,
                totalTasbihCount = current.totalTasbihCount + 1
            )
        )
    }

    suspend fun getBuiltInSalawatReminder(): CustomReminderEntity? =
        reminderDao.getBySystemKey(BuiltInReminderKeys.SALAWAT)

    suspend fun saveReminder(reminder: CustomReminderEntity) {
        val prefs = preferencesRepository.getCurrentPreferences()
        val savedId = if (reminder.id == 0) {
            reminderDao.insert(reminder).toInt()
        } else {
            reminderDao.update(reminder)
            reminder.id
        }
        val persisted = reminder.copy(id = savedId)
        if (persisted.isEnabled && prefs.notificationsMasterEnabled) {
            val next = reminderScheduler.scheduleCustomReminder(persisted)
            reminderDao.updateNextTrigger(persisted.id, next)
        } else {
            reminderScheduler.cancelCustomReminder(persisted.id)
            reminderDao.updateNextTrigger(persisted.id, 0L)
        }
    }

    suspend fun toggleReminder(reminder: CustomReminderEntity, enabled: Boolean) {
        saveReminder(reminder.copy(isEnabled = enabled))
    }

    suspend fun deleteReminder(reminder: CustomReminderEntity) {
        if (reminder.isBuiltIn) return
        reminderScheduler.cancelCustomReminder(reminder.id)
        reminderDao.delete(reminder)
    }

    suspend fun rescheduleAllEnabledReminders() {
        val prefs = preferencesRepository.getCurrentPreferences()
        val enabled = reminderDao.getAllEnabled()
        if (!prefs.notificationsMasterEnabled) {
            reminderScheduler.cancelAllCustom(enabled)
            return
        }
        for (reminder in enabled) {
            val next = reminderScheduler.scheduleCustomReminder(reminder)
            reminderDao.updateNextTrigger(reminder.id, next)
        }
    }

    private fun formatDateKey(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
}
