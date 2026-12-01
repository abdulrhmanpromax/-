package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.db.DailyLogEntity
import com.example.data.db.DhikrCategory
import com.example.data.db.DhikrEntity
import com.example.data.prefs.UserPreferences
import com.example.reminder.ReminderTimeUtils
import com.example.ui.components.AppleFitnessRingsCanvas
import com.example.ui.components.AppleGroupedSection
import com.example.ui.components.AppleIconBadge
import com.example.ui.components.IosCollapsingTopBar
import com.example.ui.theme.FridayGoldDark
import com.example.ui.theme.FridayGoldLight
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.theme.dhikrReadingTextStyle
import com.example.ui.theme.formatWithDiacriticsPreference
import java.util.Calendar

@Composable
fun TodayScreen(
    preferences: UserPreferences,
    allAdhkar: List<DhikrEntity>,
    todayLog: DailyLogEntity,
    streakDays: Int,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenCategory: (DhikrCategory) -> Unit,
    onOpenTasbihSheet: () -> Unit,
    onTapSalawat: () -> Unit,
    onCycleSalawatFormula: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greeting = when (currentHour) {
        in 4..11 -> "صباح الخير والسكينة"
        in 12..16 -> "طاب يومك بذكر الله"
        else -> "مساء الطمأنينة والذكر"
    }
    val (hijriDate, gregorianDate) = remember { ReminderTimeUtils.formatHijriAndGregorianDate() }
    val smartCard = remember { ReminderTimeUtils.getSmartContextualSuggestion() }

    val morningItems = remember(allAdhkar) { allAdhkar.filter { it.category == DhikrCategory.MORNING.name } }
    val eveningItems = remember(allAdhkar) { allAdhkar.filter { it.category == DhikrCategory.EVENING.name } }
    val targetCategoryItems = remember(allAdhkar, smartCard.targetCategory) {
        allAdhkar.filter { it.category == smartCard.targetCategory.name }
    }

    val morningDone = morningItems.count { it.isCompleted }
    val morningTotal = morningItems.size.coerceAtLeast(1)
    val eveningDone = eveningItems.count { it.isCompleted }
    val eveningTotal = eveningItems.size.coerceAtLeast(1)

    val morningProgress = morningDone.toFloat() / morningTotal.toFloat()
    val eveningProgress = eveningDone.toFloat() / eveningTotal.toFloat()
    val salawatGoal = preferences.dailySalawatGoal.coerceAtLeast(1)
    val salawatProgress = (todayLog.salawatCount.toFloat() / salawatGoal.toFloat()).coerceIn(0f, 1f)

    var pulseTrigger by remember { mutableIntStateOf(0) }
    val pulseScale by animateFloatAsState(
        targetValue = if (pulseTrigger % 2 == 1) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "salawat_pulse"
    )

    Column(modifier = modifier.fillMaxSize()) {
        IosCollapsingTopBar(
            title = "اليوم",
            listState = listState,
            trailingAction = {
                if (streakDays > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = colors.ringMorning,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$streakDays",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.ringMorning
                        )
                    }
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
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 1. iOS Large Title + Hijri & Gregorian Date Header
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (hijriDate.isNotBlank()) "$hijriDate • $gregorianDate" else gregorianDate,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.secondaryText
                            )
                            if (streakDays > 0) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.ringMorning.copy(alpha = 0.15f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = "سلسلة الالتزام",
                                            tint = colors.ringMorning,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "$streakDays يوم",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.ringMorning
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "اليوم",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryText
                        )
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    }
                }

                // Notification Permission Banner if not granted
                if (!hasNotificationPermission) {
                    item {
                        AppleGroupedSection {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AppleIconBadge(icon = Icons.Rounded.NotificationsActive, tint = colors.accent)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تفعيل إشعارات التذكير",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primaryText
                                    )
                                    Text(
                                        text = "اسمح بالإشعارات ليذكّرك التطبيق بالصلاة على النبي ﷺ والأذكار.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.secondaryText
                                    )
                                }
                                TextButton(
                                    onClick = onRequestNotificationPermission,
                                    modifier = Modifier.testTag("grant_notification_permission_button")
                                ) {
                                    Text("سماح", color = colors.accent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 2. Smart Contextual Time / Friday Card
                item {
                    val goldColor = if (colors.isDark) FridayGoldDark else FridayGoldLight
                    val cardTint = if (smartCard.isFridaySpecial) goldColor else colors.accent
                    val catDone = targetCategoryItems.count { it.isCompleted }
                    val catTotal = targetCategoryItems.size.coerceAtLeast(1)
                    val catProgress = catDone.toFloat() / catTotal.toFloat()

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(
                            width = if (smartCard.isFridaySpecial) 1.2.dp else 0.6.dp,
                            color = if (smartCard.isFridaySpecial) goldColor.copy(alpha = 0.55f) else colors.hairline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onOpenCategory(smartCard.targetCategory) }
                            .testTag("smart_time_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            cardTint.copy(alpha = if (colors.isDark) 0.14f else 0.10f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = cardTint.copy(alpha = 0.18f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (smartCard.isFridaySpecial) Icons.Rounded.AutoAwesome
                                            else if (smartCard.targetCategory == DhikrCategory.MORNING) Icons.Rounded.WbSunny
                                            else Icons.Rounded.Bedtime,
                                            contentDescription = null,
                                            tint = cardTint,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = smartCard.badgeText,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = cardTint
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "ابدأ القراءة",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = cardTint
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                        contentDescription = null,
                                        tint = cardTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = smartCard.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primaryText
                                )
                                Text(
                                    text = smartCard.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.secondaryText
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                LinearProgressIndicator(
                                    progress = { catProgress },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = cardTint,
                                    trackColor = colors.elevatedSurface,
                                    strokeCap = StrokeCap.Round
                                )
                                Text(
                                    text = "$catDone / $catTotal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.secondaryText
                                )
                            }
                        }
                    }
                }

                // 3. Interactive Quick Salawat Counter Card
                item {
                    val formula = preferences.selectedSalawatFormula
                    val displayFormulaText = formula.fullText.formatWithDiacriticsPreference(preferences.showDiacritics)
                    val animSalawatRing by animateFloatAsState(
                        targetValue = salawatProgress,
                        animationSpec = spring(stiffness = Spring.StiffnessLow),
                        label = "salawat_ring_card"
                    )

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = colors.cardSurface,
                        border = if (colors.isDark) BorderStroke(0.5.dp, colors.hairline) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(pulseScale)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pulseTrigger++
                                onTapSalawat()
                            }
                            .testTag("quick_salawat_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppleIconBadge(
                                        icon = Icons.Rounded.TouchApp,
                                        tint = colors.accent
                                    )
                                    Column {
                                        Text(
                                            text = "الصلاة على النبي ﷺ",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.primaryText
                                        )
                                        Text(
                                            text = "المس البطاقة في أي مكان للعد",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.secondaryText
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.elevatedSurface,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onCycleSalawatFormula() }
                                        .testTag("cycle_salawat_formula_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapHoriz,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = formula.shortTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primaryText
                                        )
                                    }
                                }
                            }

                            Text(
                                text = displayFormulaText,
                                style = dhikrReadingTextStyle(
                                    useAmiri = preferences.useAmiriForAdhkar,
                                    fontScale = preferences.fontScale
                                ),
                                color = colors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${todayLog.salawatCount} من $salawatGoal",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accent
                                    )
                                    Text(
                                        text = if (todayLog.salawatCount >= salawatGoal) "اكتمل هدفك اليومي المبارك ✓"
                                        else "الهدف اليومي للصلاة على النبي ﷺ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.secondaryText
                                    )
                                }

                                Box(
                                    modifier = Modifier.size(62.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = 6.dp.toPx()
                                        drawArc(
                                            color = colors.accent.copy(alpha = 0.16f),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = colors.accent,
                                            startAngle = -90f,
                                            sweepAngle = animSalawatRing * 360f,
                                            useCenter = false,
                                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                                        )
                                    }
                                    Text(
                                        text = "+١",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accent
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Apple Fitness Daily Rings Card (Calm, zero clutter)
                item {
                    AppleGroupedSection(title = "حلقات الإنجاز اليومي") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(114.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AppleFitnessRingsCanvas(
                                    morningProgress = morningProgress,
                                    eveningProgress = eveningProgress,
                                    salawatProgress = salawatProgress,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${todayLog.totalTasbihCount}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primaryText
                                    )
                                    Text(
                                        text = "ذكر",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.secondaryText
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RingLegendRow(
                                    label = "الصلاة على النبي ﷺ",
                                    value = "${todayLog.salawatCount} / $salawatGoal",
                                    dotColor = colors.accent,
                                    onClick = { onOpenCategory(DhikrCategory.SALAWAT) }
                                )
                                RingLegendRow(
                                    label = "أذكار الصباح",
                                    value = "$morningDone / $morningTotal",
                                    dotColor = colors.ringMorning,
                                    onClick = { onOpenCategory(DhikrCategory.MORNING) }
                                )
                                RingLegendRow(
                                    label = "أذكار المساء",
                                    value = "$eveningDone / $eveningTotal",
                                    dotColor = colors.ringEvening,
                                    onClick = { onOpenCategory(DhikrCategory.EVENING) }
                                )
                            }
                        }
                    }
                }

                // 5. Quick Shortcut to Full-Screen Tasbih Sheet
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardSurface,
                        border = if (colors.isDark) BorderStroke(0.5.dp, colors.hairline) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenTasbihSheet() }
                            .testTag("open_tasbih_sheet_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "المسبحة الذكية باللمس الشامل",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primaryText
                                )
                                Text(
                                    text = "سبّح باللمس في أي مكان على الشاشة دون النظر إليها",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.secondaryText
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = colors.tertiaryText
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun RingLegendRow(
    label: String,
    value: String,
    dotColor: Color,
    onClick: () -> Unit
) {
    val colors = LocalDhikrColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.primaryText
        )
    }
}
