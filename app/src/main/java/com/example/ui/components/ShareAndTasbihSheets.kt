package com.example.ui.components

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.DhikrEntity
import com.example.data.db.TasbihItemEntity
import com.example.ui.theme.LocalDhikrColors
import com.example.ui.theme.dhikrReadingTextStyle

/**
 * Apple-Style Share Card Preview & Instant Image/Text Share Bottom Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCardBottomSheet(
    dhikr: DhikrEntity,
    useAmiri: Boolean,
    onDismiss: () -> Unit,
    onShareImage: (DhikrEntity) -> Unit,
    onShareText: (DhikrEntity) -> Unit
) {
    val colors = LocalDhikrColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.canvas,
        contentColor = colors.primaryText,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "مشاركة كبطاقة فخمة",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.primaryText
            )

            // Live Visual Preview of Luxury Share Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF161618),
                border = BorderStroke(1.dp, Color(0xFF2E2E32)),
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.accent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = dhikr.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = dhikr.text,
                        style = dhikrReadingTextStyle(useAmiri = useAmiri, fontScale = 0.96f),
                        color = Color(0xFFF5F5F7),
                        textAlign = TextAlign.Center,
                        maxLines = 7,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (dhikr.virtue.isNotBlank()) {
                        HorizontalDivider(
                            modifier = Modifier.width(120.dp),
                            thickness = 0.5.dp,
                            color = Color(0xFF2C2C2E)
                        )
                        Text(
                            text = dhikr.virtue,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA1A1A6),
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = "تطبيق ذَكِّر • ألا بذكر الله تطمئن القلوب",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF636366),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onShareText(dhikr)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, colors.hairline),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("share_card_as_text_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = colors.primaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("مشاركة كنص", color = colors.primaryText)
                }

                Button(
                    onClick = {
                        onShareImage(dhikr)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = if (colors.isDark) Color(0xFF0A0A0C) else Color.White
                    ),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(50.dp)
                        .testTag("share_card_as_image_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("مشاركة كبطاقة صورة", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

/**
 * Minimalist Full-Screen Touch Tasbih Sheet (Count without looking at the screen + custom phrases).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinimalistTasbihSheet(
    items: List<TasbihItemEntity>,
    onDismiss: () -> Unit,
    onTapItem: (TasbihItemEntity) -> Unit,
    onResetItem: (TasbihItemEntity) -> Unit,
    onAddCustomItem: (phrase: String, target: Int) -> Unit,
    onDeleteItem: (TasbihItemEntity) -> Unit
) {
    val colors = LocalDhikrColors.current
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedId by remember(items) {
        mutableIntStateOf(items.firstOrNull()?.id ?: 0)
    }
    val activeItem = items.firstOrNull { it.id == selectedId } ?: items.firstOrNull()

    var showAddForm by remember { mutableStateOf(false) }
    var customPhraseInput by remember { mutableStateOf("") }
    var customTargetInput by remember { mutableStateOf("100") }

    var tapPulse by remember { mutableIntStateOf(0) }
    val ringScale by animateFloatAsState(
        targetValue = if (tapPulse % 2 == 1) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tasbih_pulse"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.canvas,
        contentColor = colors.primaryText,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "إغلاق", tint = colors.secondaryText)
                }
                Text(
                    text = "المسبحة الذكية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryText
                )
                IconButton(
                    onClick = { showAddForm = !showAddForm },
                    modifier = Modifier.testTag("add_custom_tasbih_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "إضافة ذكر مخصص",
                        tint = colors.accent
                    )
                }
            }

            if (showAddForm) {
                AppleGroupedSection(title = "إضافة ذكر مخصص للمسبحة") {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = customPhraseInput,
                            onValueChange = { customPhraseInput = it },
                            label = { Text("نص الذكر") },
                            placeholder = { Text("مثال: سبحان الله وبحمده") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.accent,
                                unfocusedBorderColor = colors.hairline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = customTargetInput,
                                onValueChange = { raw ->
                                    customTargetInput = raw.filter { it.isDigit() }.take(4)
                                },
                                label = { Text("الهدف") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.width(110.dp)
                            )
                            Button(
                                onClick = {
                                    val clean = customPhraseInput.trim()
                                    if (clean.isNotEmpty()) {
                                        onAddCustomItem(clean, customTargetInput.toIntOrNull() ?: 100)
                                        customPhraseInput = ""
                                        showAddForm = false
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.accent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text("إضافة", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Phrase selector chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val isSelected = activeItem?.id == item.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) colors.accentSoft else colors.cardSurface,
                        border = BorderStroke(
                            0.6.dp,
                            if (isSelected) colors.accent else colors.hairline
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedId = item.id }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = item.phrase,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) colors.accent else colors.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.isCustom) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "حذف",
                                    tint = colors.destructive,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onDeleteItem(item) }
                                )
                            }
                        }
                    }
                }
            }

            // Full-Screen Touch Surface (Eyes-Free Counting)
            activeItem?.let { current ->
                val target = current.targetCount.coerceAtLeast(1)
                val progress = ((current.totalCount % target).toFloat() / target.toFloat()).let {
                    if (current.totalCount > 0 && current.totalCount % target == 0) 1f else it
                }
                val animProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "tasbih_ring_progress"
                )

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(0.8.dp, colors.accent.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            val hitCycle = (current.totalCount + 1) % target == 0
                            haptic.performHapticFeedback(
                                if (hitCycle) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                            )
                            tapPulse++
                            onTapItem(current)
                        }
                        .testTag("eyes_free_tasbih_surface")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = current.phrase,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryText,
                            textAlign = TextAlign.Center
                        )

                        Box(
                            modifier = Modifier
                                .size(190.dp)
                                .scale(ringScale),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 10.dp.toPx()
                                drawArc(
                                    color = colors.accent.copy(alpha = 0.14f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = colors.accent,
                                    startAngle = -90f,
                                    sweepAngle = animProgress * 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${current.totalCount}",
                                    fontSize = 52.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primaryText
                                )
                                Text(
                                    text = "الهدف: $target",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.secondaryText
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "المس في أي مكان على المساحة للعد",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.tertiaryText
                            )
                            TextButton(onClick = { onResetItem(current) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = colors.secondaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("تصفير", color = colors.secondaryText)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}
