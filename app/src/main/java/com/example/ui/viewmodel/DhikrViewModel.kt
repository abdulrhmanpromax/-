package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.DhikrApplication
import com.example.data.db.CustomReminderEntity
import com.example.data.db.DailyLogEntity
import com.example.data.db.DhikrCategory
import com.example.data.db.DhikrEntity
import com.example.data.db.ReminderAudioMode
import com.example.data.db.TasbihItemEntity
import com.example.data.prefs.AccentPalette
import com.example.data.prefs.CharcoalTone
import com.example.data.prefs.SalawatFormula
import com.example.data.prefs.ThemeMode
import com.example.data.prefs.UserPreferences
import com.example.reminder.CustomAudioManager
import com.example.reminder.DhikrAudioPlayer
import com.example.reminder.ImportedAudioFile
import com.example.reminder.NotificationHelper
import com.example.reminder.ShareCardGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DynamicIslandMessage(
    val id: Long = System.currentTimeMillis(),
    val title: String,
    val subtitle: String? = null,
    val isNotificationPreview: Boolean = false
)

class DhikrViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as DhikrApplication
    private val repository = app.dhikrRepository
    private val prefsRepo = app.preferencesRepository
    private val scheduler = app.reminderScheduler

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPreferences()
    )

    val allAdhkar: StateFlow<List<DhikrEntity>> = repository.observeAllAdhkar().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val reminders: StateFlow<List<CustomReminderEntity>> = repository.observeAllReminders().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val tasbihItems: StateFlow<List<TasbihItemEntity>> = repository.observeAllTasbihItems().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val todayLog: StateFlow<DailyLogEntity> = repository.observeTodayLog().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DailyLogEntity(dateKey = repository.todayKey())
    )

    val streakDays: StateFlow<Int> = repository.observeStreakDays().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    private val _playingKey = MutableStateFlow<String?>(null)
    val playingKey: StateFlow<String?> = _playingKey.asStateFlow()

    // Active reader category (null = show 6-category library grid)
    private val _activeReaderCategory = MutableStateFlow<DhikrCategory?>(null)
    val activeReaderCategory: StateFlow<DhikrCategory?> = _activeReaderCategory.asStateFlow()

    private val _showTasbihSheet = MutableStateFlow(false)
    val showTasbihSheet: StateFlow<Boolean> = _showTasbihSheet.asStateFlow()

    private val _islandMessage = MutableStateFlow<DynamicIslandMessage?>(null)
    val islandMessage: StateFlow<DynamicIslandMessage?> = _islandMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeededAndFreshDay()
        }
    }

    fun showToast(title: String, subtitle: String? = null, isPreview: Boolean = false) {
        _islandMessage.value = DynamicIslandMessage(
            title = title,
            subtitle = subtitle,
            isNotificationPreview = isPreview
        )
    }

    fun dismissToast() {
        _islandMessage.value = null
    }

    fun openReaderCategory(category: DhikrCategory?) {
        stopAudio()
        _activeReaderCategory.value = category
    }

    fun setShowTasbihSheet(show: Boolean) {
        _showTasbihSheet.value = show
    }

    fun canUseExactAlarms(): Boolean = scheduler.canUseExactAlarms()

    // Adhkar & Salawat counter actions
    fun incrementDhikr(dhikrId: Int, onJustCompleted: (() -> Unit)? = null) {
        viewModelScope.launch {
            val completed = repository.incrementDhikrCount(dhikrId)
            if (completed) {
                onJustCompleted?.invoke()
            }
        }
    }

    fun resetAdhkarCategory(category: DhikrCategory) {
        viewModelScope.launch {
            repository.resetCategory(category)
            showToast("تم تصفير قسم ${category.titleAr}")
        }
    }

    fun resetAllDailyProgress() {
        viewModelScope.launch {
            repository.resetAllDailyProgress()
            showToast("تمت إعادة ضبط التقدم اليومي بالكامل")
        }
    }

    fun recordSalawatTap() {
        viewModelScope.launch {
            val newCount = repository.recordSalawatTap(1)
            val goal = preferences.value.dailySalawatGoal
            if (newCount == goal) {
                showToast("ما شاء الله! أتممت هدف الصلاة على النبي ﷺ ($goal)")
            }
        }
    }

    fun cycleSalawatFormula() {
        val all = SalawatFormula.entries
        val current = preferences.value.selectedSalawatFormula
        val next = all[(all.indexOf(current) + 1) % all.size]
        viewModelScope.launch {
            prefsRepo.setSelectedSalawatFormula(next)
        }
    }

    // Minimalist Tasbih Sheet actions
    fun tapTasbihItem(item: TasbihItemEntity) {
        viewModelScope.launch {
            repository.recordTasbihTap(item)
        }
    }

    fun addCustomTasbih(phrase: String, target: Int) {
        viewModelScope.launch {
            repository.addCustomTasbih(phrase, target)
            showToast("تمت إضافة الذكر إلى المسبحة")
        }
    }

    fun resetTasbihItem(item: TasbihItemEntity) {
        viewModelScope.launch {
            repository.resetTasbihItem(item)
        }
    }

    fun deleteTasbihItem(item: TasbihItemEntity) {
        viewModelScope.launch {
            repository.deleteTasbihItem(item)
        }
    }

    // Share Card Generator actions
    fun shareDhikrAsImage(dhikr: DhikrEntity) {
        viewModelScope.launch {
            val ok = ShareCardGenerator.shareDhikrAsLuxuryImage(
                context = app,
                title = dhikr.title,
                dhikrText = dhikr.text,
                virtue = dhikr.virtue,
                source = dhikr.source
            )
            if (!ok) {
                ShareCardGenerator.shareDhikrAsText(
                    context = app,
                    title = dhikr.title,
                    dhikrText = dhikr.text,
                    virtue = dhikr.virtue,
                    source = dhikr.source
                )
            }
        }
    }

    fun shareDhikrAsText(dhikr: DhikrEntity) {
        ShareCardGenerator.shareDhikrAsText(
            context = app,
            title = dhikr.title,
            dhikrText = dhikr.text,
            virtue = dhikr.virtue,
            source = dhikr.source
        )
    }

    // Custom audio import helpers
    fun importDefaultCustomAudio(uri: Uri, alsoAttachToSalawatReminder: Boolean = true) {
        viewModelScope.launch {
            val imported = CustomAudioManager.importAudioFromUri(app, uri)
            if (imported == null) {
                showToast("تعذّر قراءة الملف الصوتي، اختر ملف MP3 أو M4A")
                return@launch
            }
            val oldPath = preferences.value.defaultCustomAudioPath
            prefsRepo.setDefaultCustomAudio(imported.localPath, imported.displayName)
            if (oldPath.isNotBlank() && oldPath != imported.localPath) {
                CustomAudioManager.deleteLocalFileQuietly(oldPath)
            }

            if (alsoAttachToSalawatReminder) {
                val salawatRem = repository.getBuiltInSalawatReminder()
                if (salawatRem != null) {
                    repository.saveReminder(
                        salawatRem.copy(
                            audioMode = ReminderAudioMode.CUSTOM_FILE.name,
                            customAudioPath = imported.localPath,
                            customAudioName = imported.displayName,
                            speakAloud = true,
                            isEnabled = true
                        )
                    )
                }
            }
            showToast("تم حفظ الصوت الخاص", imported.displayName)
        }
    }

    fun clearDefaultCustomAudio() {
        viewModelScope.launch {
            val oldPath = preferences.value.defaultCustomAudioPath
            prefsRepo.setDefaultCustomAudio("", "")
            CustomAudioManager.deleteLocalFileQuietly(oldPath)
            showToast("تمت إزالة الملف الصوتي الافتراضي")
        }
    }

    fun importAudioForReminder(uri: Uri, onImported: (ImportedAudioFile) -> Unit) {
        viewModelScope.launch {
            val imported = CustomAudioManager.importAudioFromUri(app, uri)
            if (imported == null) {
                showToast("تعذّر قراءة الملف الصوتي")
                return@launch
            }
            onImported(imported)
            showToast("تم اختيار الصوت", imported.displayName)
        }
    }

    // Audio playback preview
    fun toggleSpeakText(key: String, text: String) {
        if (_playingKey.value == key) {
            stopAudio()
            return
        }
        _playingKey.value = key
        DhikrAudioPlayer.playReminderAudio(
            context = app,
            mode = ReminderAudioMode.ARABIC_TTS,
            customAudioPath = null,
            dhikrText = text,
            prefs = preferences.value,
            isExplicitUserPreview = true,
            onComplete = {
                if (_playingKey.value == key) _playingKey.value = null
            }
        )
    }

    fun togglePlayCustomAudio(key: String, path: String) {
        if (_playingKey.value == key) {
            stopAudio()
            return
        }
        if (!CustomAudioManager.exists(path)) {
            showToast("الملف الصوتي غير موجود")
            return
        }
        _playingKey.value = key
        DhikrAudioPlayer.playLocalAudioFile(
            context = app,
            filePath = path,
            isPreview = true,
            onComplete = {
                if (_playingKey.value == key) _playingKey.value = null
            }
        )
    }

    fun stopAudio() {
        DhikrAudioPlayer.stopAll()
        _playingKey.value = null
    }

    fun testReminderNow(
        title: String,
        dhikrText: String,
        audioMode: ReminderAudioMode,
        customAudioPath: String?,
        vibrate: Boolean,
        highPriority: Boolean
    ) {
        val prefs = preferences.value
        NotificationHelper.showDhikrNotification(
            context = app,
            notificationId = 8888,
            title = title.ifBlank { "ذَكِّر" },
            dhikrText = dhikrText,
            highPriority = highPriority,
            vibrate = vibrate,
            showQuickDone = prefs.showQuickDoneAction,
            audioMode = audioMode,
            customAudioPath = customAudioPath,
            openTab = 2
        )
        _playingKey.value = "test_preview"
        DhikrAudioPlayer.playReminderAudio(
            context = app,
            mode = audioMode,
            customAudioPath = customAudioPath,
            dhikrText = dhikrText,
            prefs = prefs,
            isExplicitUserPreview = true,
            onComplete = {
                if (_playingKey.value == "test_preview") _playingKey.value = null
            }
        )
        showToast(
            title = title.ifBlank { "تذكير ذَكِّر" },
            subtitle = dhikrText,
            isPreview = true
        )
    }

    // Reminder CRUD
    fun saveReminder(reminder: CustomReminderEntity) {
        viewModelScope.launch {
            repository.saveReminder(reminder)
            showToast("تم حفظ إعدادات المنبّه")
        }
    }

    fun toggleReminder(reminder: CustomReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleReminder(reminder, enabled)
            showToast(
                if (enabled) "تم تفعيل «${reminder.title}»" else "تم إيقاف «${reminder.title}»"
            )
        }
    }

    fun deleteReminder(reminder: CustomReminderEntity) {
        viewModelScope.launch {
            val path = reminder.customAudioPath
            if (!path.isNullOrBlank() && path != preferences.value.defaultCustomAudioPath) {
                CustomAudioManager.deleteLocalFileQuietly(path)
            }
            repository.deleteReminder(reminder)
            showToast("تم حذف المنبّه")
        }
    }

    // Preferences updates
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    fun setCharcoalTone(tone: CharcoalTone) = viewModelScope.launch { prefsRepo.setCharcoalTone(tone) }
    fun setAccentPalette(palette: AccentPalette) = viewModelScope.launch { prefsRepo.setAccentPalette(palette) }
    fun setFontScale(scale: Float) = viewModelScope.launch { prefsRepo.setFontScale(scale) }
    fun setUseAmiriForAdhkar(enabled: Boolean) = viewModelScope.launch { prefsRepo.setUseAmiriForAdhkar(enabled) }
    fun setShowDiacritics(show: Boolean) = viewModelScope.launch { prefsRepo.setShowDiacritics(show) }
    fun setDailySalawatGoal(goal: Int) = viewModelScope.launch {
        prefsRepo.setDailySalawatGoal(goal)
        showToast("تم ضبط الهدف اليومي: $goal صلاة على النبي ﷺ")
    }

    fun setTtsSpeechRate(rate: Float) = viewModelScope.launch { prefsRepo.setTtsSpeechRate(rate) }
    fun setRespectSilentMode(enabled: Boolean) = viewModelScope.launch { prefsRepo.setRespectSilentMode(enabled) }

    fun setNotificationsMasterEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setNotificationsMasterEnabled(enabled)
        repository.rescheduleAllEnabledReminders()
    }

    fun setDefaultHeadsUp(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDefaultHeadsUp(enabled) }
    fun setDefaultVibrate(enabled: Boolean) = viewModelScope.launch { prefsRepo.setDefaultVibrate(enabled) }
    fun setShowQuickDoneAction(enabled: Boolean) = viewModelScope.launch { prefsRepo.setShowQuickDoneAction(enabled) }

    fun setQuietHoursEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setQuietHoursEnabled(enabled) }
    fun setQuietHoursStart(hour: Int, minute: Int) = viewModelScope.launch { prefsRepo.setQuietHoursStart(hour, minute) }
    fun setQuietHoursEnd(hour: Int, minute: Int) = viewModelScope.launch { prefsRepo.setQuietHoursEnd(hour, minute) }

    override fun onCleared() {
        super.onCleared()
        DhikrAudioPlayer.stopAll()
    }
}
