package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.db.DhikrCategory
import com.example.data.db.DhikrEntity
import com.example.data.prefs.UserPreferences
import com.example.ui.components.AppleIconBadge
import com.example.ui.components.IosCollapsingTopBar
import com.example.ui.components.ShareCardBottomSheet
import com.example.ui.theme.FridayGoldDark
import com.example.ui.theme.FridayGoldLight
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.theme.dhikrReadingTextStyle
import com.example.ui.theme.formatWithDiacriticsPreference
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AdhkarScreen(
    activeCategory: DhikrCategory?,
    allAdhkar: List<DhikrEntity>,
    preferences: UserPreferences,
    playingKey: String?,
    onSelectCategory: (DhikrCategory?) -> Unit,
    onOpenTasbihSheet: () -> Unit,
    onTapDhikr: (Int, (() -> Unit)?) -> Unit,
    onResetCategory: (DhikrCategory) -> Unit,
    onSpeakDhikr: (key: String, text: String) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetShowDiacritics: (Boolean) -> Unit,
    onShareImage: (DhikrEntity) -> Unit,
    onShareText: (DhikrEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeCategory == null) {
        AdhkarCategoriesLibraryView(
            allAdhkar = allAdhkar,
            onSelectCategory = { onSelectCategory(it) },
            onOpenTasbihSheet = onOpenTasbihSheet,
            modifier = modifier
        )
    } else {
        BackHandler {
            onSelectCategory(null)
        }
        val categoryItems = remember(allAdhkar, activeCategory) {
            allAdhkar.filter { it.category == activeCategory.name }.sortedBy { it.sortOrder }
        }
        AppleBooksFocusReaderView(
            category = activeCategory,
            items = categoryItems,
            preferences = preferences,
            playingKey = playingKey,
            onBack = { onSelectCategory(null) },
            onTapDhikr = onTapDhikr,
            onResetCategory = { onResetCategory(activeCategory) },
            onSpeakDhikr = onSpeakDhikr,
            onSetFontScale = onSetFontScale,
            onSetShowDiacritics = onSetShowDiacritics,
            onShareImage = onShareImage,
            onShareText = onShareText,
            modifier = modifier
        )
    }
}

@Composable
private fun AdhkarCategoriesLibraryView(
    allAdhkar: List<DhikrEntity>,
    onSelectCategory: (DhikrCategory) -> Unit,
    onOpenTasbihSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val listState = rememberLazyListState()

    Column(modifier = modifier.fillMaxSize()) {
        IosCollapsingTopBar(
            title = "الأذكار",
            listState = listState,
            trailingAction = {
                TextButton(
                    onClick = onOpenTasbihSheet,
                    modifier = Modifier.testTag("top_tasbih_button")
                ) {
                    Text("المسبحة", color = colors.accent, fontWeight = FontWeight.SemiBold)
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "الأذكار",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.primaryText
                            )
                            Text(
                                text = "اختر قسماً للدخول في وضع القراءة الغامر",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.secondaryText
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.accentSoft,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenTasbihSheet() }
                                .testTag("header_tasbih_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "المسبحة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                items(DhikrCategory.entries, key = { it.name }) { category ->
                    val catItems = allAdhkar.filter { it.category == category.name }
                    val done = catItems.count { it.isCompleted }
                    val total = catItems.size.coerceAtLeast(1)
                    val progress = done.toFloat() / total.toFloat()
                    val (icon, tint) = categoryVisuals(category)

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardSurface,
                        border = if (colors.isDark) BorderStroke(0.5.dp, colors.hairline) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectCategory(category) }
                            .testTag("category_card_${category.name}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppleIconBadge(
                                    icon = icon,
                                    tint = tint,
                                    size = 42.dp
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = category.titleAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primaryText
                                    )
                                    Text(
                                        text = category.subtitleAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.secondaryText
                                    )
                                }
                                Text(
                                    text = "$done / $total",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (done == total) colors.accent else colors.secondaryText
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = colors.tertiaryText
                                )
                            }

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = tint,
                                trackColor = colors.elevatedSurface,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppleBooksFocusReaderView(
    category: DhikrCategory,
    items: List<DhikrEntity>,
    preferences: UserPreferences,
    playingKey: String?,
    onBack: () -> Unit,
    onTapDhikr: (Int, (() -> Unit)?) -> Unit,
    onResetCategory: () -> Unit,
    onSpeakDhikr: (key: String, text: String) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetShowDiacritics: (Boolean) -> Unit,
    onShareImage: (DhikrEntity) -> Unit,
    onShareText: (DhikrEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val (_, categoryTint) = categoryVisuals(category)

    var currentIndex by rememberSaveable(category) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val currentDhikr = items.getOrNull(safeIndex)

    var showVirtueSheet by remember { mutableStateOf(false) }
    var shareTargetDhikr by remember { mutableStateOf<DhikrEntity?>(null) }

    // Jump to first incomplete Dhikr on initial open if some are already done
    LaunchedEffect(category) {
        val firstIncomplete = items.indexOfFirst { !it.isCompleted }
        if (firstIncomplete >= 0) {
            currentIndex = firstIncomplete
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Reader Top Bar (Back + Category Title + Reset)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.testTag("reader_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "رجوع",
                    tint = colors.accent
                )
                Text("الأذكار", color = colors.accent, fontWeight = FontWeight.SemiBold)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = category.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryText
                )
                if (items.isNotEmpty()) {
                    Text(
                        text = "${safeIndex + 1} من ${items.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondaryText
                    )
                }
            }

            IconButton(
                onClick = {
                    onResetCategory()
                    currentIndex = 0
                },
                modifier = Modifier.testTag("reset_adhkar_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "تصفير القسم",
                    tint = colors.secondaryText
                )
            }
        }

        // 2. Quick Reading Toolbar (A+, A-, Tashkeel, Audio, Virtue, Share Card)
        currentDhikr?.let { dhikr ->
            val speakKey = "focus_dhikr_${dhikr.id}"
            val isPlaying = playingKey == speakKey

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.cardSurface,
                border = if (colors.isDark) BorderStroke(0.5.dp, colors.hairline) else null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Font scale controls
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.elevatedSurface,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSetFontScale((preferences.fontScale + 0.08f).coerceAtMost(1.40f)) }
                                .testTag("reader_font_increase")
                        ) {
                            Text(
                                text = "أ+",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.elevatedSurface,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSetFontScale((preferences.fontScale - 0.08f).coerceAtLeast(0.85f)) }
                                .testTag("reader_font_decrease")
                        ) {
                            Text(
                                text = "أ-",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.secondaryText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Diacritics (Tashkeel) quick toggle
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (preferences.showDiacritics) colors.accentSoft else colors.elevatedSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSetShowDiacritics(!preferences.showDiacritics) }
                            .testTag("reader_diacritics_toggle")
                    ) {
                        Text(
                            text = if (preferences.showDiacritics) "التشكيل ✓" else "بدون تشكيل",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (preferences.showDiacritics) colors.accent else colors.secondaryText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    // Audio, Virtue Sheet, Share Luxury Card
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onSpeakDhikr(speakKey, dhikr.text) },
                            modifier = Modifier.testTag("reader_speak_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                contentDescription = "استماع",
                                tint = if (isPlaying) colors.accent else colors.secondaryText
                            )
                        }
                        IconButton(
                            onClick = { showVirtueSheet = true },
                            modifier = Modifier.testTag("reader_virtue_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "الفضل والمصدر",
                                tint = colors.secondaryText
                            )
                        }
                        IconButton(
                            onClick = { shareTargetDhikr = dhikr },
                            modifier = Modifier.testTag("reader_share_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.IosShare,
                                contentDescription = "مشاركة كبطاقة فخمة",
                                tint = colors.accent
                            )
                        }
                    }
                }
            }
        }

        // 3. Full-Screen Immersive Reading Card (Tap anywhere to count + smooth auto-advance)
        if (currentDhikr != null) {
            AnimatedContent(
                targetState = currentDhikr.id,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "focus_reader_card"
            ) { targetId ->
                val dhikr = items.firstOrNull { it.id == targetId } ?: currentDhikr
                val isDone = dhikr.isCompleted
                val progress = dhikr.currentCount.toFloat() / dhikr.targetCount.coerceAtLeast(1).toFloat()
                val animRing by animateFloatAsState(
                    targetValue = progress.coerceIn(0f, 1f),
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "focus_ring"
                )
                val formattedText = remember(dhikr.text, preferences.showDiacritics) {
                    dhikr.text.formatWithDiacriticsPreference(preferences.showDiacritics)
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(
                        width = if (isDone) 1.2.dp else 0.5.dp,
                        color = if (isDone) colors.accent.copy(alpha = 0.55f) else colors.hairline
                    ),
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!isDone) {
                                val finishing = dhikr.currentCount + 1 >= dhikr.targetCount
                                haptic.performHapticFeedback(
                                    if (finishing) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                                )
                                onTapDhikr(dhikr.id) {
                                    // Smooth Auto-Advance to next Dhikr after brief checkmark pause
                                    if (safeIndex < items.size - 1) {
                                        scope.launch {
                                            delay(420L)
                                            currentIndex = (safeIndex + 1).coerceAtMost(items.size - 1)
                                        }
                                    }
                                }
                            } else if (safeIndex < items.size - 1) {
                                currentIndex = safeIndex + 1
                            }
                        }
                        .testTag("focus_dhikr_card_${dhikr.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 22.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Pill Title Badge
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = categoryTint.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = dhikr.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = categoryTint,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        // Scrollable Vocalized Arabic Reading Area (1.9x line height)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .verticalScroll(rememberScrollState()),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = formattedText,
                                style = dhikrReadingTextStyle(
                                    useAmiri = preferences.useAmiriForAdhkar,
                                    fontScale = preferences.fontScale
                                ),
                                color = colors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Bottom Circular Remaining Counter Ring + Prev/Next Controls
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { if (safeIndex > 0) currentIndex = safeIndex - 1 },
                                    enabled = safeIndex > 0,
                                    modifier = Modifier.testTag("reader_prev_button")
                                ) {
                                    Text(
                                        text = "السابق",
                                        color = if (safeIndex > 0) colors.secondaryText else colors.tertiaryText
                                    )
                                }

                                // Circular Progress Ring around Remaining Count
                                Box(
                                    modifier = Modifier.size(76.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = 6.dp.toPx()
                                        drawArc(
                                            color = categoryTint.copy(alpha = 0.16f),
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = if (isDone) colors.accent else categoryTint,
                                            startAngle = -90f,
                                            sweepAngle = animRing * 360f,
                                            useCenter = false,
                                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                                        )
                                    }
                                    if (isDone) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(colors.accent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "مكتمل",
                                                tint = Color(0xFF0A0A0C),
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "${dhikr.remainingCount}",
                                                style = MaterialTheme.typography.headlineMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.primaryText
                                            )
                                            Text(
                                                text = "من ${dhikr.targetCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.secondaryText
                                            )
                                        }
                                    }
                                }

                                TextButton(
                                    onClick = { if (safeIndex < items.size - 1) currentIndex = safeIndex + 1 },
                                    enabled = safeIndex < items.size - 1,
                                    modifier = Modifier.testTag("reader_next_button")
                                ) {
                                    Text(
                                        text = "التالي",
                                        color = if (safeIndex < items.size - 1) colors.accent else colors.tertiaryText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Text(
                                text = if (isDone) "اكتمل الذكر • اضغط للانتقال للتالي"
                                else "اضغط في أي مكان على البطاقة للعد",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.tertiaryText
                            )
                        }
                    }
                }
            }
        }
    }

    // iOS Bottom Sheet for Virtue & Source (Keeps reading view 100% pure)
    if (showVirtueSheet && currentDhikr != null) {
        ModalBottomSheet(
            onDismissRequest = { showVirtueSheet = false },
            containerColor = colors.cardSurface,
            contentColor = colors.primaryText,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "الفضل والمصدر • ${currentDhikr.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.accent
                )
                Text(
                    text = currentDhikr.virtue.ifBlank { "ذكر نبوي مأثور." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.primaryText
                )
                if (currentDhikr.source.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.elevatedSurface
                    ) {
                        Text(
                            text = "المصدر: ${currentDhikr.source}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Luxury Share Card Generator Sheet
    shareTargetDhikr?.let { target ->
        ShareCardBottomSheet(
            dhikr = target,
            useAmiri = preferences.useAmiriForAdhkar,
            onDismiss = { shareTargetDhikr = null },
            onShareImage = onShareImage,
            onShareText = onShareText
        )
    }
}

@Composable
private fun categoryVisuals(category: DhikrCategory): Pair<ImageVector, Color> {
    val colors = LocalDhikrColors.current
    val gold = if (colors.isDark) FridayGoldDark else FridayGoldLight
    return when (category) {
        DhikrCategory.MORNING -> Icons.Rounded.WbSunny to colors.ringMorning
        DhikrCategory.EVENING -> Icons.Rounded.Bedtime to colors.ringEvening
        DhikrCategory.AFTER_PRAYER -> Icons.Rounded.Mosque to colors.accent
        DhikrCategory.SLEEP -> Icons.Rounded.Bedtime to Color(0xFF64D2FF)
        DhikrCategory.SALAWAT -> Icons.Rounded.AutoAwesome to gold
        DhikrCategory.DUA_JAWAMI -> Icons.Rounded.MenuBook to colors.accent
    }
}
