package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.CustomReminderEntity
import com.example.data.db.ReminderAudioMode
import com.example.reminder.ImportedAudioFile
import com.example.reminder.ReminderTimeUtils
import com.example.ui.theme.LocalDhikrColors

private val INTERVAL_PRESETS = listOf(5, 10, 15, 30, 45, 60)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderEditorSheet(
    existing: CustomReminderEntity?,
    defaultCustomAudioPath: String,
    defaultCustomAudioName: String,
    defaultVibrate: Boolean,
    defaultHeadsUp: Boolean,
    isPlayingPreview: Boolean,
    onDismiss: () -> Unit,
    onSave: (CustomReminderEntity) -> Unit,
    onDelete: ((CustomReminderEntity) -> Unit)? = null,
    onImportAudioFile: (Uri, (ImportedAudioFile) -> Unit) -> Unit,
    onPreviewLocalFile: (String) -> Unit,
    onTestNow: (
        title: String,
        dhikrText: String,
        audioMode: ReminderAudioMode,
        customAudioPath: String?,
        vibrate: Boolean,
        highPriority: Boolean
    ) -> Unit
) {
    val colors = LocalDhikrColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var dhikrText by remember(existing) { mutableStateOf(existing?.dhikrText ?: "") }
    var isIntervalMode by remember(existing) { mutableStateOf(existing?.isIntervalMode ?: true) }
    var intervalMinutes by remember(existing) { mutableIntStateOf(existing?.intervalMinutes ?: 5) }
    var customMinutesInput by remember(existing) { mutableStateOf((existing?.intervalMinutes ?: 5).toString()) }
    var dailyHour by remember(existing) { mutableIntStateOf(existing?.dailyHour ?: 9) }
    var dailyMinute by remember(existing) { mutableIntStateOf(existing?.dailyMinute ?: 0) }

    var audioMode by remember(existing) {
        mutableStateOf(existing?.resolvedAudioMode ?: ReminderAudioMode.ARABIC_TTS)
    }
    var customAudioPath by remember(existing) { mutableStateOf(existing?.customAudioPath) }
    var customAudioName by remember(existing) { mutableStateOf(existing?.customAudioName) }

    var vibrate by remember(existing) { mutableStateOf(existing?.vibrate ?: defaultVibrate) }
    var highPriority by remember(existing) { mutableStateOf(existing?.highPriority ?: defaultHeadsUp) }
    var showTimePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportAudioFile(uri) { imported ->
                customAudioPath = imported.localPath
                customAudioName = imported.displayName
                audioMode = ReminderAudioMode.CUSTOM_FILE
            }
        }
    }

    val performSave = {
        val cleanText = dhikrText.trim()
        if (cleanText.isEmpty()) {
            validationError = "يرجى كتابة نص الذكر"
        } else {
            val safeInterval = customMinutesInput.toIntOrNull()?.coerceIn(1, 1440)
                ?: intervalMinutes.coerceIn(1, 1440)
            val cleanTitle = title.trim().ifBlank { cleanText.take(28) }
            val result = (existing ?: CustomReminderEntity(
                title = cleanTitle,
                dhikrText = cleanText,
                isEnabled = true
            )).copy(
                title = cleanTitle,
                dhikrText = cleanText,
                isIntervalMode = isIntervalMode,
                intervalMinutes = safeInterval,
                dailyHour = dailyHour,
                dailyMinute = dailyMinute,
                isEnabled = existing?.isEnabled ?: true,
                speakAloud = audioMode != ReminderAudioMode.SILENT_TEXT,
                audioMode = audioMode.name,
                customAudioPath = customAudioPath,
                customAudioName = customAudioName,
                vibrate = vibrate,
                highPriority = highPriority
            )
            onSave(result)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.canvas,
        contentColor = colors.primaryText,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Authentic iOS Sheet Top Bar: Cancel | Title | Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("إلغاء", color = colors.secondaryText, style = MaterialTheme.typography.bodyLarge)
                }
                Text(
                    text = if (existing == null) "منبّه جديد" else "تعديل المنبّه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.primaryText
                )
                TextButton(
                    onClick = performSave,
                    modifier = Modifier.testTag("save_reminder_button")
                ) {
                    Text(
                        text = "حفظ",
                        color = colors.accent,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Text Fields
            AppleGroupedSection(title = "الذكر") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("العنوان") },
                        placeholder = { Text("الصلاة على النبي ﷺ") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.hairline,
                            focusedContainerColor = colors.elevatedSurface,
                            unfocusedContainerColor = colors.elevatedSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_title_input")
                    )

                    OutlinedTextField(
                        value = dhikrText,
                        onValueChange = {
                            dhikrText = it
                            validationError = null
                        },
                        label = { Text("نص الذكر") },
                        placeholder = { Text("اللهم صلِّ وسلِّم على نبينا محمد") },
                        minLines = 2,
                        maxLines = 4,
                        isError = validationError != null,
                        supportingText = validationError?.let { err -> { Text(err, color = colors.destructive) } },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.hairline,
                            focusedContainerColor = colors.elevatedSurface,
                            unfocusedContainerColor = colors.elevatedSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_text_input")
                    )
                }
            }

            // Audio Source Section (Custom MP3/M4A per reminder!)
            AppleGroupedSection(
                title = "صوت التنبيه",
                footer = "يمكنك اختيار ملف صوتي خاص لهذا الذكر من جهازك (MP3 أو M4A) وسيعمل تلقائياً عند كل تنبيه."
            ) {
                ReminderAudioMode.entries.forEachIndexed { idx, modeOption ->
                    if (idx > 0) AppleHairlineDivider(indentStart = 16.dp)
                    val isSelected = audioMode == modeOption
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { audioMode = modeOption }
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                            .testTag("audio_mode_${modeOption.name}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = modeOption.labelAr,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.primaryText
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = audioMode == ReminderAudioMode.CUSTOM_FILE) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppleHairlineDivider(indentStart = 0.dp)

                        val activePath = customAudioPath ?: defaultCustomAudioPath.takeIf { it.isNotBlank() }
                        val activeName = customAudioName ?: defaultCustomAudioName.takeIf { it.isNotBlank() }

                        if (!activePath.isNullOrBlank() && !activeName.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.elevatedSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppleIconBadge(icon = Icons.Rounded.AudioFile, tint = colors.accent)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activeName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.primaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (customAudioPath != null) "ملف خاص بهذا المنبّه" else "الصوت الافتراضي المحفوظ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.secondaryText
                                        )
                                    }
                                    IconButton(
                                        onClick = { onPreviewLocalFile(activePath) },
                                        modifier = Modifier.testTag("preview_editor_audio_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingPreview) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                            contentDescription = "معاينة الصوت",
                                            tint = colors.accent
                                        )
                                    }
                                    if (customAudioPath != null) {
                                        IconButton(
                                            onClick = {
                                                customAudioPath = null
                                                customAudioName = null
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "إزالة الملف",
                                                tint = colors.secondaryText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, colors.accent.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pick_reminder_audio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.UploadFile,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (customAudioPath == null) "اختيار ملف صوتي من الجهاز" else "تغيير الملف الصوتي",
                                color = colors.accent,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Timing Section
            AppleGroupedSection(title = "التوقيت والتكرار") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppleSegmentedControl(
                        options = listOf("تكرار دوري", "وقت يومي"),
                        selectedIndex = if (isIntervalMode) 0 else 1,
                        onOptionSelected = { isIntervalMode = it == 0 },
                        testTagPrefix = "reminder_mode_segment"
                    )

                    if (isIntervalMode) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            INTERVAL_PRESETS.forEach { preset ->
                                FilterChip(
                                    selected = intervalMinutes == preset,
                                    onClick = {
                                        intervalMinutes = preset
                                        customMinutesInput = preset.toString()
                                    },
                                    label = { Text(ReminderTimeUtils.formatIntervalAr(preset)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = colors.elevatedSurface,
                                        selectedContainerColor = colors.accentSoft,
                                        labelColor = colors.primaryText,
                                        selectedLabelColor = colors.accent
                                    ),
                                    modifier = Modifier.testTag("interval_preset_$preset")
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "مدة مخصصة (بالدقائق)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = customMinutesInput,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }.take(4)
                                    customMinutesInput = digits
                                    digits.toIntOrNull()?.takeIf { it >= 1 }?.let { intervalMinutes = it }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.accent,
                                    unfocusedBorderColor = colors.hairline
                                ),
                                modifier = Modifier
                                    .width(92.dp)
                                    .testTag("custom_minutes_input")
                            )
                        }
                    } else {
                        AppleNavigationRow(
                            title = "الوقت اليومي",
                            value = ReminderTimeUtils.formatTimeAr(dailyHour, dailyMinute),
                            icon = Icons.Rounded.AccessTime,
                            onClick = { showTimePicker = true },
                            testTag = "daily_time_picker_row"
                        )
                    }
                }
            }

            // Notification Options
            AppleGroupedSection {
                AppleSwitchRow(
                    title = "اهتزاز خفيف",
                    icon = Icons.Rounded.Vibration,
                    iconTint = colors.secondaryText,
                    checked = vibrate,
                    onCheckedChange = { vibrate = it },
                    testTag = "reminder_vibrate_switch"
                )
                AppleHairlineDivider(indentStart = 60.dp)
                AppleSwitchRow(
                    title = "إشعار منبثق أعلى الشاشة",
                    icon = Icons.Rounded.NotificationsActive,
                    iconTint = colors.accent,
                    checked = highPriority,
                    onCheckedChange = { highPriority = it },
                    testTag = "reminder_priority_switch"
                )
            }

            // Instant Test Button
            AppleGroupedSection {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val previewText = dhikrText.trim().ifBlank { "اللهم صلِّ وسلِّم على نبينا محمد" }
                            onTestNow(
                                title.trim().ifBlank { "تجربة المنبّه" },
                                previewText,
                                audioMode,
                                customAudioPath,
                                vibrate,
                                highPriority
                            )
                        }
                        .padding(vertical = 14.dp, horizontal = 16.dp)
                        .testTag("test_reminder_button"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "تجربة الصوت والإشعار الآن",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = colors.accent
                    )
                }
            }

            // iOS Red Destructive Row when editing
            if (existing != null && onDelete != null) {
                AppleGroupedSection {
                    Text(
                        text = "حذف المنبّه",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = colors.destructive,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDelete(existing) }
                            .padding(vertical = 14.dp)
                            .testTag("delete_reminder_button")
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showTimePicker) {
        AppleTimePickerDialog(
            title = "اختيار الوقت اليومي",
            initialHour = dailyHour,
            initialMinute = dailyMinute,
            onDismiss = { showTimePicker = false },
            onConfirm = { h, m ->
                dailyHour = h
                dailyMinute = m
                showTimePicker = false
            }
        )
    }
}
