package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessAlarms
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.BuiltInReminderKeys
import com.example.data.db.CustomReminderEntity
import com.example.data.db.ReminderAudioMode
import com.example.data.prefs.UserPreferences
import com.example.reminder.ImportedAudioFile
import com.example.reminder.ReminderTimeUtils
import com.example.ui.components.AppleGroupedSection
import com.example.ui.components.AppleHairlineDivider
import com.example.ui.components.AppleIconBadge
import com.example.ui.components.AppleNavigationRow
import com.example.ui.components.AppleSwitchRow
import com.example.ui.components.AppleTimePickerDialog
import com.example.ui.components.IosCollapsingTopBar
import com.example.ui.components.IosSwitch
import com.example.ui.components.ReminderEditorSheet
import com.example.ui.theme.FridayGoldDark
import com.example.ui.theme.FridayGoldLight
import com.example.ui.theme.LocalDhikrColors

private val SALAWAT_INTERVAL_PRESETS = listOf(5, 15, 30, 60, 120)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
    preferences: UserPreferences,
    reminders: List<CustomReminderEntity>,
    playingKey: String?,
    hasNotificationPermission: Boolean,
    canUseExactAlarms: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onImportAudioForReminder: (Uri, (ImportedAudioFile) -> Unit) -> Unit,
    onPreviewLocalFile: (key: String, path: String) -> Unit,
    onToggleReminder: (CustomReminderEntity, Boolean) -> Unit,
    onSaveReminder: (CustomReminderEntity) -> Unit,
    onDeleteReminder: (CustomReminderEntity) -> Unit,
    onSetQuietHoursEnabled: (Boolean) -> Unit,
    onSetQuietHoursStart: (Int, Int) -> Unit,
    onSetQuietHoursEnd: (Int, Int) -> Unit,
    onTestReminderNow: (
        title: String,
        dhikrText: String,
        audioMode: ReminderAudioMode,
        customAudioPath: String?,
        vibrate: Boolean,
        highPriority: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val salawatReminder = remember(reminders) {
        reminders.firstOrNull { it.systemKey == BuiltInReminderKeys.SALAWAT }
    }
    val dailyAdhkarReminders = remember(reminders) {
        val order = listOf(
            BuiltInReminderKeys.MORNING,
            BuiltInReminderKeys.EVENING,
            BuiltInReminderKeys.SLEEP,
            BuiltInReminderKeys.FRIDAY
        )
        order.mapNotNull { key -> reminders.firstOrNull { it.systemKey == key } }
    }
    val userCustomReminders = remember(reminders) {
        reminders.filter { !it.isBuiltIn }
    }

    var editingReminder by remember { mutableStateOf<CustomReminderEntity?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var timePickerTargetReminder by remember { mutableStateOf<CustomReminderEntity?>(null) }
    var audioPickerTargetReminder by remember { mutableStateOf<CustomReminderEntity?>(null) }

    var showQuietStartPicker by remember { mutableStateOf(false) }
    var showQuietEndPicker by remember { mutableStateOf(false) }

    val perReminderAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val target = audioPickerTargetReminder
        if (uri != null && target != null) {
            onImportAudioForReminder(uri) { imported ->
                onSaveReminder(
                    target.copy(
                        audioMode = ReminderAudioMode.CUSTOM_FILE.name,
                        customAudioPath = imported.localPath,
                        customAudioName = imported.displayName,
                        speakAloud = true,
                        isEnabled = true
                    )
                )
            }
        }
        audioPickerTargetReminder = null
    }

    Column(modifier = modifier.fillMaxSize()) {
        IosCollapsingTopBar(
            title = "المنبّهات",
            listState = listState,
            trailingAction = {
                IconButton(
                    onClick = { showCreateSheet = true },
                    modifier = Modifier.testTag("top_add_reminder_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "إضافة منبّه",
                        tint = colors.accent
                    )
                }
            }
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "المنبّهات",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.primaryText
                            )
                            Text(
                                text = "محرك تذكير بالصلاة على النبي ﷺ والأذكار بصوتك الخاص",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryText
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = colors.accentSoft,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .clickable { showCreateSheet = true }
                                .testTag("add_reminder_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "إضافة منبّه",
                                    tint = colors.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Exact Alarm / Notification Permission Banners
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !canUseExactAlarms) {
                    item {
                        AppleGroupedSection {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AppleIconBadge(icon = Icons.Rounded.AccessAlarms, tint = colors.ringMorning)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تفعيل دقة المنبّه في الخلفية",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primaryText
                                    )
                                    Text(
                                        text = "يضمن وصول تذكير الصلاة على النبي ﷺ في وقته تماماً.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.secondaryText
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        runCatching {
                                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                            context.startActivity(intent)
                                        }
                                    },
                                    modifier = Modifier.testTag("exact_alarm_settings_button")
                                ) {
                                    Text("إعدادات", color = colors.ringMorning, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 1. Dedicated Salawat Reminder Engine Card
                salawatReminder?.let { salawat ->
                    item {
                        val gold = if (colors.isDark) FridayGoldDark else FridayGoldLight
                        val hasCustomAudio = !salawat.customAudioPath.isNullOrBlank() &&
                            !salawat.customAudioName.isNullOrBlank()
                        val effectiveAudioName = when {
                            hasCustomAudio -> salawat.customAudioName!!
                            preferences.defaultCustomAudioName.isNotBlank() -> preferences.defaultCustomAudioName
                            else -> null
                        }

                        AppleGroupedSection(
                            title = "منبّه الصلاة على النبي ﷺ",
                            footer = "يمكنك رفع ملف صوتي خاص (MP3 أو M4A) للصلاة على النبي ﷺ أو استخدام النطق العربي أو نغمة هادئة."
                        ) {
                            AppleSwitchRow(
                                title = "تفعيل منبّه الصلاة على النبي ﷺ",
                                subtitle = ReminderTimeUtils.formatIntervalAr(salawat.intervalMinutes),
                                icon = Icons.Rounded.AutoAwesome,
                                iconTint = colors.accent,
                                checked = salawat.isEnabled,
                                onCheckedChange = { onToggleReminder(salawat, it) },
                                testTag = "salawat_master_switch"
                            )

                            AppleHairlineDivider(indentStart = 16.dp)

                            // Interval Chips + Custom editor trigger
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "فترة التكرار",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.secondaryText
                                    )
                                    Text(
                                        text = "فترة مخصصة...",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.accent,
                                        modifier = Modifier
                                            .clickable { editingReminder = salawat }
                                            .testTag("salawat_custom_interval_button")
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SALAWAT_INTERVAL_PRESETS.forEach { mins ->
                                        FilterChip(
                                            selected = salawat.intervalMinutes == mins,
                                            onClick = {
                                                onSaveReminder(salawat.copy(intervalMinutes = mins, isIntervalMode = true))
                                            },
                                            label = { Text(ReminderTimeUtils.formatIntervalAr(mins)) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = colors.elevatedSurface,
                                                selectedContainerColor = colors.accentSoft,
                                                labelColor = colors.primaryText,
                                                selectedLabelColor = colors.accent
                                            ),
                                            modifier = Modifier.testTag("salawat_interval_$mins")
                                        )
                                    }
                                }
                            }

                            AppleHairlineDivider(indentStart = 60.dp)

                            // Friday Boost Toggle
                            AppleSwitchRow(
                                title = "مضاعفة التذكير يوم الجمعة",
                                subtitle = "يضاعف وتيرة التذكير تلقائياً من مغرب الخميس إلى مغرب الجمعة",
                                icon = Icons.Rounded.AutoAwesome,
                                iconTint = gold,
                                checked = salawat.fridayBoost,
                                onCheckedChange = { boost ->
                                    onSaveReminder(salawat.copy(fridayBoost = boost))
                                },
                                testTag = "salawat_friday_boost_switch"
                            )

                            AppleHairlineDivider(indentStart = 16.dp)

                            // Audio Mode & Custom MP3/M4A Upload for Salawat
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        AppleIconBadge(icon = Icons.Rounded.AudioFile, tint = colors.accent)
                                        Column {
                                            Text(
                                                text = effectiveAudioName ?: salawat.resolvedAudioMode.labelAr,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.primaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (effectiveAudioName != null) "ملف صوتي مرفق للصلاة على النبي ﷺ"
                                                else "اضغط لرفع ملف MP3 / M4A أو تغيير نوع الصوت",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.secondaryText
                                            )
                                        }
                                    }

                                    val activeAudioPath = salawat.customAudioPath
                                        ?: preferences.defaultCustomAudioPath.takeIf { it.isNotBlank() }
                                    if (!activeAudioPath.isNullOrBlank()) {
                                        val isPlaying = playingKey == "salawat_audio_preview"
                                        IconButton(
                                            onClick = { onPreviewLocalFile("salawat_audio_preview", activeAudioPath) }
                                        ) {
                                            Icon(
                                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                contentDescription = "تشغيل الصوت",
                                                tint = colors.accent
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            audioPickerTargetReminder = salawat
                                            perReminderAudioPicker.launch(arrayOf("audio/*"))
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.accent,
                                            contentColor = if (colors.isDark) Color(0xFF0A0A0C) else Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("pick_salawat_audio_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.UploadFile,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (effectiveAudioName != null) "تغيير الصوت" else "إضافة صوتي الخاص",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            onTestReminderNow(
                                                salawat.title,
                                                salawat.dhikrText,
                                                salawat.resolvedAudioMode,
                                                salawat.customAudioPath,
                                                salawat.vibrate,
                                                salawat.highPriority
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(0.8.dp, colors.hairline),
                                        modifier = Modifier
                                            .height(44.dp)
                                            .testTag("test_salawat_reminder_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VolumeUp,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("تجربة الصوت والإشعار", color = colors.primaryText)
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Daily Adhkar Reminders (Morning, Evening, Sleep, Friday Kahf/Sunan)
                item {
                    AppleGroupedSection(
                        title = "منبّهات الأذكار اليومية",
                        footer = "اضغط على أي منبّه لتعديل وقته أو تخصيص ملف صوتي مستقل (MP3/M4A) خاص به."
                    ) {
                        dailyAdhkarReminders.forEachIndexed { idx, item ->
                            if (idx > 0) AppleHairlineDivider(indentStart = 60.dp)
                            DailyBuiltInReminderRow(
                                reminder = item,
                                onToggle = { enabled -> onToggleReminder(item, enabled) },
                                onTimeClick = { timePickerTargetReminder = item },
                                onPickCustomAudio = {
                                    audioPickerTargetReminder = item
                                    perReminderAudioPicker.launch(arrayOf("audio/*"))
                                },
                                onEditFull = { editingReminder = item },
                                onTest = {
                                    onTestReminderNow(
                                        item.title,
                                        item.dhikrText,
                                        item.resolvedAudioMode,
                                        item.customAudioPath,
                                        item.vibrate,
                                        item.highPriority
                                    )
                                }
                            )
                        }
                    }
                }

                // 3. Quiet Hours Section
                item {
                    AppleGroupedSection(
                        title = "ساعات الهدوء (وقت النوم)",
                        footer = "تتوقف التنبيهات الصوتية تلقائياً أثناء النوم وتعود في الصباح."
                    ) {
                        AppleSwitchRow(
                            title = "إيقاف التنبيهات وقت النوم",
                            subtitle = if (preferences.quietHoursEnabled) {
                                "من ${ReminderTimeUtils.formatTimeAr(preferences.quietStartHour, preferences.quietStartMinute)} إلى ${ReminderTimeUtils.formatTimeAr(preferences.quietEndHour, preferences.quietEndMinute)}"
                            } else {
                                "التنبيهات تعمل على مدار الساعة"
                            },
                            icon = Icons.Rounded.Bedtime,
                            iconTint = colors.ringEvening,
                            checked = preferences.quietHoursEnabled,
                            onCheckedChange = onSetQuietHoursEnabled,
                            testTag = "reminders_quiet_hours_switch"
                        )

                        AnimatedVisibility(visible = preferences.quietHoursEnabled) {
                            Column {
                                AppleHairlineDivider(indentStart = 60.dp)
                                AppleNavigationRow(
                                    title = "بداية الهدوء",
                                    value = ReminderTimeUtils.formatTimeAr(
                                        preferences.quietStartHour,
                                        preferences.quietStartMinute
                                    ),
                                    icon = Icons.Rounded.WbTwilight,
                                    iconTint = colors.ringEvening,
                                    onClick = { showQuietStartPicker = true }
                                )
                                AppleHairlineDivider(indentStart = 60.dp)
                                AppleNavigationRow(
                                    title = "نهاية الهدوء",
                                    value = ReminderTimeUtils.formatTimeAr(
                                        preferences.quietEndHour,
                                        preferences.quietEndMinute
                                    ),
                                    icon = Icons.Rounded.WbSunny,
                                    iconTint = colors.ringMorning,
                                    onClick = { showQuietEndPicker = true }
                                )
                            }
                        }
                    }
                }

                // 4. User-Created Additional Reminders (if any)
                if (userCustomReminders.isNotEmpty()) {
                    item {
                        AppleGroupedSection(title = "منبّهات مخصصة إضافية") {
                            userCustomReminders.forEachIndexed { idx, reminder ->
                                if (idx > 0) AppleHairlineDivider(indentStart = 16.dp)
                                CustomReminderRow(
                                    reminder = reminder,
                                    onToggle = { enabled -> onToggleReminder(reminder, enabled) },
                                    onEdit = { editingReminder = reminder },
                                    onTest = {
                                        onTestReminderNow(
                                            reminder.title,
                                            reminder.dhikrText,
                                            reminder.resolvedAudioMode,
                                            reminder.customAudioPath,
                                            reminder.vibrate,
                                            reminder.highPriority
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showCreateSheet || editingReminder != null) {
        ReminderEditorSheet(
            existing = editingReminder,
            defaultCustomAudioPath = preferences.defaultCustomAudioPath,
            defaultCustomAudioName = preferences.defaultCustomAudioName,
            defaultVibrate = preferences.defaultVibrate,
            defaultHeadsUp = preferences.defaultHeadsUp,
            isPlayingPreview = playingKey == "editor_audio_preview",
            onDismiss = {
                showCreateSheet = false
                editingReminder = null
            },
            onSave = { updated ->
                onSaveReminder(updated)
                showCreateSheet = false
                editingReminder = null
            },
            onDelete = if (editingReminder?.isBuiltIn == true) null else { toDelete ->
                onDeleteReminder(toDelete)
                editingReminder = null
            },
            onImportAudioFile = onImportAudioForReminder,
            onPreviewLocalFile = { path -> onPreviewLocalFile("editor_audio_preview", path) },
            onTestNow = onTestReminderNow
        )
    }

    timePickerTargetReminder?.let { target ->
        AppleTimePickerDialog(
            title = "توقيت ${target.title}",
            initialHour = target.dailyHour,
            initialMinute = target.dailyMinute,
            onDismiss = { timePickerTargetReminder = null },
            onConfirm = { h, m ->
                onSaveReminder(target.copy(dailyHour = h, dailyMinute = m, isIntervalMode = false))
                timePickerTargetReminder = null
            }
        )
    }

    if (showQuietStartPicker) {
        AppleTimePickerDialog(
            title = "بداية ساعات الهدوء",
            initialHour = preferences.quietStartHour,
            initialMinute = preferences.quietStartMinute,
            onDismiss = { showQuietStartPicker = false },
            onConfirm = { h, m ->
                onSetQuietHoursStart(h, m)
                showQuietStartPicker = false
            }
        )
    }

    if (showQuietEndPicker) {
        AppleTimePickerDialog(
            title = "نهاية ساعات الهدوء",
            initialHour = preferences.quietEndHour,
            initialMinute = preferences.quietEndMinute,
            onDismiss = { showQuietEndPicker = false },
            onConfirm = { h, m ->
                onSetQuietHoursEnd(h, m)
                showQuietEndPicker = false
            }
        )
    }
}

@Composable
private fun DailyBuiltInReminderRow(
    reminder: CustomReminderEntity,
    onToggle: (Boolean) -> Unit,
    onTimeClick: () -> Unit,
    onPickCustomAudio: () -> Unit,
    onEditFull: () -> Unit,
    onTest: () -> Unit
) {
    val colors = LocalDhikrColors.current
    val gold = if (colors.isDark) FridayGoldDark else FridayGoldLight
    val (icon, tint) = when (reminder.systemKey) {
        BuiltInReminderKeys.MORNING -> Icons.Rounded.WbSunny to colors.ringMorning
        BuiltInReminderKeys.EVENING -> Icons.Rounded.WbTwilight to colors.ringEvening
        BuiltInReminderKeys.SLEEP -> Icons.Rounded.Bedtime to Color(0xFF64D2FF)
        else -> Icons.Rounded.AutoAwesome to gold
    }

    val timeLabel = if (reminder.fridayOnly) {
        "كل جمعة • ${ReminderTimeUtils.formatTimeAr(reminder.dailyHour, reminder.dailyMinute)}"
    } else {
        "يومياً • ${ReminderTimeUtils.formatTimeAr(reminder.dailyHour, reminder.dailyMinute)}"
    }

    val audioLabel = if (reminder.resolvedAudioMode == ReminderAudioMode.CUSTOM_FILE &&
        !reminder.customAudioName.isNullOrBlank()
    ) {
        "صوت: ${reminder.customAudioName}"
    } else {
        reminder.resolvedAudioMode.labelAr
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEditFull)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("builtin_reminder_${reminder.systemKey}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppleIconBadge(icon = icon, tint = tint)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primaryText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = tint,
                        modifier = Modifier.clickable { onTimeClick() }
                    )
                    Text(
                        text = "• $audioLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { onPickCustomAudio() }
                    )
                }
            }
            IconButton(
                onClick = onTest,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = "تجربة",
                    tint = colors.secondaryText,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.width(6.dp))
            IosSwitch(
                checked = reminder.isEnabled,
                onCheckedChange = onToggle
            )
        }
    }
}

@Composable
private fun CustomReminderRow(
    reminder: CustomReminderEntity,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onTest: () -> Unit
) {
    val colors = LocalDhikrColors.current
    val scheduleText = if (reminder.isIntervalMode) {
        ReminderTimeUtils.formatIntervalAr(reminder.intervalMinutes)
    } else {
        ReminderTimeUtils.formatTimeAr(reminder.dailyHour, reminder.dailyMinute)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("reminder_card_${reminder.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = scheduleText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.primaryText
            )
            Text(
                text = reminder.dhikrText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onTest) {
            Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = "تجربة",
                tint = colors.secondaryText,
                modifier = Modifier.size(20.dp)
            )
        }
        IosSwitch(
            checked = reminder.isEnabled,
            onCheckedChange = onToggle
        )
    }
}
