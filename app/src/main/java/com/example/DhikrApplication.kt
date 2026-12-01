package com.example

import android.app.Application
import com.example.data.db.AppDatabase
import com.example.data.prefs.PreferencesRepository
import com.example.data.repository.DhikrRepository
import com.example.reminder.NotificationHelper
import com.example.reminder.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DhikrApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }
    val reminderScheduler: ReminderScheduler by lazy { ReminderScheduler(this) }
    val dhikrRepository: DhikrRepository by lazy {
        DhikrRepository(
            database = database,
            preferencesRepository = preferencesRepository,
            reminderScheduler = reminderScheduler
        )
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        applicationScope.launch {
            dhikrRepository.ensureSeededAndFreshDay()
        }
    }
}
