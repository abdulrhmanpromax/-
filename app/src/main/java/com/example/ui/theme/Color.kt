package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.prefs.AccentPalette
import com.example.data.prefs.CharcoalTone

// Apple iOS 18 Pure OLED Dark & Charcoal Tones
val CarbonCanvas = Color(0xFF000000)          // Pure OLED Black
val CarbonSurface = Color(0xFF1C1C1E)         // iOS Secondary System Grouped Background
val CarbonSurfaceElevated = Color(0xFF2C2C2E) // iOS Tertiary Grouped Background
val CarbonHairline = Color(0x18FFFFFF)        // 0.5px rgba(255,255,255,0.09)

val WarmCanvas = Color(0xFF141312)
val WarmSurface = Color(0xFF201E1C)
val WarmSurfaceElevated = Color(0xFF2C2926)
val WarmHairline = Color(0x1FFFFFFF)

val DeepNightCanvas = Color(0xFF090B0E)
val DeepNightSurface = Color(0xFF15181F)
val DeepNightSurfaceElevated = Color(0xFF212530)
val DeepNightHairline = Color(0x1FFFFFFF)

// iOS Dark Labels
val DarkPrimaryText = Color(0xFFFFFFFF)
val DarkSecondaryText = Color(0xFF8E8E93)
val DarkTertiaryText = Color(0xFF636366)

// iOS Light Mode
val LightCanvas = Color(0xFFF2F2F7)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFE5E5EA)
val LightHairline = Color(0x1A000000)
val LightPrimaryText = Color(0xFF000000)
val LightSecondaryText = Color(0xFF6C6C70)
val LightTertiaryText = Color(0xFFAEAEB2)

// Apple Fitness Ring & Semantic Colors
val RingMorningDark = Color(0xFFFF9F0A)
val RingMorningLight = Color(0xFFE08600)
val RingEveningDark = Color(0xFF5E5CE6)
val RingEveningLight = Color(0xFF5856D6)
val RingPeriodicDark = Color(0xFF30D158)
val RingPeriodicLight = Color(0xFF248A3D)
val FridayGoldDark = Color(0xFFFFD60A)
val FridayGoldLight = Color(0xFFC89600)
val DestructiveDark = Color(0xFFFF453A)
val DestructiveLight = Color(0xFFFF3B30)

fun AccentPalette.primaryColor(isDark: Boolean): Color = when (this) {
    AccentPalette.MINT -> if (isDark) Color(0xFF30D158) else Color(0xFF248A3D)
    AccentPalette.APPLE_BLUE -> if (isDark) Color(0xFF0A84FF) else Color(0xFF007AFF)
    AccentPalette.AMBER -> if (isDark) Color(0xFFFF9F0A) else Color(0xFFC97A00)
    AccentPalette.INDIGO -> if (isDark) Color(0xFF5E5CE6) else Color(0xFF5856D6)
    AccentPalette.TEAL -> if (isDark) Color(0xFF64D2FF) else Color(0xFF0071A4)
}

fun AccentPalette.previewSwatch(): Color = primaryColor(isDark = true)

fun CharcoalTone.canvasColor(): Color = when (this) {
    CharcoalTone.CLASSIC_CARBON -> CarbonCanvas
    CharcoalTone.WARM_SLATE -> WarmCanvas
    CharcoalTone.DEEP_NIGHT -> DeepNightCanvas
}

fun CharcoalTone.surfaceColor(): Color = when (this) {
    CharcoalTone.CLASSIC_CARBON -> CarbonSurface
    CharcoalTone.WARM_SLATE -> WarmSurface
    CharcoalTone.DEEP_NIGHT -> DeepNightSurface
}

fun CharcoalTone.elevatedColor(): Color = when (this) {
    CharcoalTone.CLASSIC_CARBON -> CarbonSurfaceElevated
    CharcoalTone.WARM_SLATE -> WarmSurfaceElevated
    CharcoalTone.DEEP_NIGHT -> DeepNightSurfaceElevated
}

fun CharcoalTone.hairlineColor(): Color = when (this) {
    CharcoalTone.CLASSIC_CARBON -> CarbonHairline
    CharcoalTone.WARM_SLATE -> WarmHairline
    CharcoalTone.DEEP_NIGHT -> DeepNightHairline
}
