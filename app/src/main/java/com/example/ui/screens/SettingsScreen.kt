package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.prefs.AccentPalette
import com.example.data.prefs.CharcoalTone
import com.example.data.prefs.ThemeMode
import com.example.data.prefs.UserPreferences
import com.example.ui.components.AppleGroupedSection
import com.example.ui.components.AppleHairlineDivider
import com.example.ui.components.AppleIconBadge
import com.example.ui.components.AppleNavigationRow
import com.example.ui.components.AppleSegmentedControl
import com.example.ui.components.AppleSwitchRow
import com.example.ui.components.IosAlertDialog
import com.example.ui.components.IosCollapsingTopBar
import com.example.ui.components.IosSlider
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.theme.canvasColor
import com.example.ui.theme.dhikrReadingTextStyle
import com.example.ui.theme.formatWithDiacriticsPreference
import com.example.ui.theme.previewSwatch
import kotlin.math.roundToInt

private val DAILY_SALAWAT_GOALS = listOf(50, 100, 300, 500, 1000)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    streakDays: Int,
    todaySalawatCount: Int,
    playingKey: String?,
    onImportDefaultAudio: (Uri) -> Unit,
    onClearDefaultAudio: () -> Unit,
    onPreviewDefaultAudio: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetCharcoalTone: (CharcoalTone) -> Unit,
    onSetAccentPalette: (AccentPalette) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetUseAmiri: (Boolean) -> Unit,
    onSetShowDiacritics: (Boolean) -> Unit,
    onSetDailySalawatGoal: (Int) -> Unit,
    onResetDailyProgress: () -> Unit,
    onSetTtsRate: (Float) -> Unit,
    onSetRespectSilent: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val listState = rememberLazyListState()
    var showResetConfirmAlert by remember { mutableStateOf(false) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) onImportDefaultAudio(uri)
    }

    val hasDefaultAudio = preferences.defaultCustomAudioPath.isNotBlank() &&
        preferences.defaultCustomAudioName.isNotBlank()

    Column(modifier = modifier.fillMaxSize()) {
        IosCollapsingTopBar(
            title = "الإعدادات",
            listState = listState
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
                item {
                    Text(
                        text = "الإعدادات",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.primaryText
                    )
                }

                // 1. Voice & Audio Group
                item {
                    AppleGroupedSection(title = "الصوت والنطق") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { audioPicker.launch(arrayOf("audio/*")) }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("settings_pick_default_audio_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppleIconBadge(icon = Icons.Rounded.AudioFile, tint = colors.accent)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "الملف الصوتي الافتراضي (MP3 / M4A)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.primaryText
                                )
                                Text(
                                    text = if (hasDefaultAudio) preferences.defaultCustomAudioName else "اضغط لاختيار ملف صوتي من جهازك",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hasDefaultAudio) colors.accent else colors.secondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (hasDefaultAudio) {
                                val isPlaying = playingKey == "settings_default_audio"
                                IconButton(onClick = onPreviewDefaultAudio) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = "معاينة الصوت",
                                        tint = colors.accent
                                    )
                                }
                                IconButton(onClick = onClearDefaultAudio) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف الملف",
                                        tint = colors.destructive,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        AppleHairlineDivider(indentStart = 60.dp)

                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("سرعة النطق العربي", style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                                Text(
                                    text = when {
                                        preferences.ttsSpeechRate < 0.82f -> "هادئة"
                                        preferences.ttsSpeechRate > 1.08f -> "سريعة"
                                        else -> "متوازنة"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.secondaryText
                                )
                            }
                            IosSlider(
                                value = preferences.ttsSpeechRate,
                                onValueChange = onSetTtsRate,
                                valueRange = 0.65f..1.35f,
                                modifier = Modifier.testTag("tts_rate_slider")
                            )
                        }

                        AppleHairlineDivider(indentStart = 60.dp)

                        AppleSwitchRow(
                            title = "احترام الوضع الصامت",
                            icon = Icons.Rounded.VolumeOff,
                            iconTint = colors.secondaryText,
                            checked = preferences.respectSilentMode,
                            onCheckedChange = onSetRespectSilent,
                            testTag = "respect_silent_switch"
                        )

                        AppleHairlineDivider(indentStart = 16.dp)

                        Text(
                            text = "تجربة النطق العربي",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.accent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onTestVoice)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("test_arabic_voice_button")
                        )
                    }
                }

                // 2. Appearance & Typography Group (with Live Preview Card)
                item {
                    AppleGroupedSection(title = "المظهر والخط") {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            AppleSegmentedControl(
                                options = ThemeMode.entries.map { it.labelAr },
                                selectedIndex = ThemeMode.entries.indexOf(preferences.themeMode),
                                onOptionSelected = { idx -> onSetThemeMode(ThemeMode.entries[idx]) },
                                testTagPrefix = "theme_mode_segment"
                            )

                            AnimatedVisibility(visible = preferences.themeMode != ThemeMode.LIGHT) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CharcoalTone.entries.forEach { tone ->
                                        val selected = preferences.charcoalTone == tone
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = tone.canvasColor(),
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 0.5.dp,
                                                color = if (selected) colors.accent else colors.hairline
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onSetCharcoalTone(tone) }
                                                .testTag("charcoal_tone_${tone.name}")
                                        ) {
                                            Text(
                                                text = tone.labelAr,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFFF2F2F7),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AccentPalette.entries.forEach { palette ->
                                    val selected = preferences.accentPalette == palette
                                    val swatch = palette.previewSwatch()
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable { onSetAccentPalette(palette) }
                                            .testTag("accent_swatch_${palette.name}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(if (selected) 36.dp else 30.dp)
                                                .clip(CircleShape)
                                                .background(swatch)
                                                .then(
                                                    if (selected) Modifier.border(2.dp, colors.primaryText, CircleShape)
                                                    else Modifier
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = palette.labelAr,
                                                    tint = Color(0xFF0A0A0C),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AppleHairlineDivider(indentStart = 16.dp)

                        // iOS Font Scale Slider + Live Preview Card
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("حجم خط الأذكار", style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                                Text(
                                    text = "${(preferences.fontScale * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.accent
                                )
                            }

                            IosSlider(
                                value = preferences.fontScale,
                                onValueChange = onSetFontScale,
                                valueRange = 0.85f..1.40f,
                                modifier = Modifier.testTag("font_scale_slider")
                            )

                            val previewSample = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ"
                                .formatWithDiacriticsPreference(preferences.showDiacritics)

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.elevatedSurface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = previewSample,
                                    style = dhikrReadingTextStyle(
                                        useAmiri = preferences.useAmiriForAdhkar,
                                        fontScale = preferences.fontScale
                                    ),
                                    color = colors.primaryText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp, horizontal = 14.dp)
                                )
                            }
                        }

                        AppleHairlineDivider(indentStart = 60.dp)

                        AppleSwitchRow(
                            title = "خط النسخ الأميري لنصوص الأذكار",
                            subtitle = "إيقافه يعتمد خط الواجهة الحديث الواضح",
                            icon = Icons.Rounded.FontDownload,
                            iconTint = colors.secondaryText,
                            checked = preferences.useAmiriForAdhkar,
                            onCheckedChange = onSetUseAmiri,
                            testTag = "use_amiri_switch"
                        )

                        AppleHairlineDivider(indentStart = 60.dp)

                        AppleSwitchRow(
                            title = "إظهار التشكيل (الحركات)",
                            icon = Icons.Rounded.TextFields,
                            iconTint = colors.accent,
                            checked = preferences.showDiacritics,
                            onCheckedChange = onSetShowDiacritics,
                            testTag = "show_diacritics_switch"
                        )
                    }
                }

                // 3. Goals & Data Group (Salawat Daily Goal, Streak, iOS Alert Reset)
                item {
                    AppleGroupedSection(title = "الأهداف والبيانات") {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AppleIconBadge(icon = Icons.Rounded.Flag, tint = colors.accent)
                                Column {
                                    Text(
                                        text = "الهدف اليومي للصلاة على النبي ﷺ",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.primaryText
                                    )
                                    Text(
                                        text = "إنجاز اليوم: $todaySalawatCount من ${preferences.dailySalawatGoal}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.secondaryText
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DAILY_SALAWAT_GOALS.forEach { goal ->
                                    FilterChip(
                                        selected = preferences.dailySalawatGoal == goal,
                                        onClick = { onSetDailySalawatGoal(goal) },
                                        label = { Text("$goal مرة") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = colors.elevatedSurface,
                                            selectedContainerColor = colors.accentSoft,
                                            labelColor = colors.primaryText,
                                            selectedLabelColor = colors.accent
                                        ),
                                        modifier = Modifier.testTag("salawat_goal_chip_$goal")
                                    )
                                }
                            }
                        }

                        AppleHairlineDivider(indentStart = 60.dp)

                        AppleNavigationRow(
                            title = "سلسلة الالتزام اليومية (Streak)",
                            value = "$streakDays يوم متتالي",
                            icon = Icons.Rounded.LocalFireDepartment,
                            iconTint = colors.ringMorning,
                            showChevron = false
                        )

                        AppleHairlineDivider(indentStart = 60.dp)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showResetConfirmAlert = true }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("reset_daily_progress_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppleIconBadge(icon = Icons.Rounded.Refresh, tint = colors.destructive)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "إعادة ضبط التقدم اليومي",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.destructive,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // 4. About App & Developer Credit (عبد الرحمن الذرحاني)
                item {
                    AppleGroupedSection(title = "عن التطبيق") {
                        AppleNavigationRow(
                            title = "تطبيق ذَكِّر",
                            value = stringResource(R.string.app_version_label),
                            icon = Icons.Rounded.Verified,
                            iconTint = colors.accent,
                            showChevron = false
                        )
                        AppleHairlineDivider(indentStart = 60.dp)
                        AppleNavigationRow(
                            title = stringResource(R.string.developer_label),
                            value = stringResource(R.string.developer_name),
                            icon = Icons.Rounded.Person,
                            iconTint = colors.accent,
                            showChevron = false,
                            testTag = "developer_credit_row"
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showResetConfirmAlert) {
        IosAlertDialog(
            title = "إعادة ضبط التقدم اليومي",
            message = "هل أنت متأكد من تصفير عدّادات أذكار اليوم وعدّاد الصلاة على النبي ﷺ؟",
            confirmText = "إعادة الضبط",
            confirmDestructive = true,
            onDismiss = { showResetConfirmAlert = false },
            onConfirm = {
                onResetDailyProgress()
                showResetConfirmAlert = false
            }
        )
    }
}
