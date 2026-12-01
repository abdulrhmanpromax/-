package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.prefs.ThemeMode
import com.example.data.prefs.UserPreferences

@Immutable
data class DhikrExtendedColors(
    val isDark: Boolean,
    val canvas: Color,
    val cardSurface: Color,
    val elevatedSurface: Color,
    val hairline: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val tertiaryText: Color,
    val accent: Color,
    val accentSoft: Color,
    val ringMorning: Color,
    val ringEvening: Color,
    val ringPeriodic: Color,
    val destructive: Color
)

val LocalDhikrColors = staticCompositionLocalOf {
    DhikrExtendedColors(
        isDark = true,
        canvas = CarbonCanvas,
        cardSurface = CarbonSurface,
        elevatedSurface = CarbonSurfaceElevated,
        hairline = CarbonHairline,
        primaryText = DarkPrimaryText,
        secondaryText = DarkSecondaryText,
        tertiaryText = DarkTertiaryText,
        accent = Color(0xFF30D158),
        accentSoft = Color(0x2630D158),
        ringMorning = RingMorningDark,
        ringEvening = RingEveningDark,
        ringPeriodic = RingPeriodicDark,
        destructive = DestructiveDark
    )
}

private val AppleShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DhikrTheme(
    preferences: UserPreferences,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (preferences.themeMode) {
        ThemeMode.CHARCOAL_DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    val accent = preferences.accentPalette.primaryColor(isDark)
    val accentSoft = accent.copy(alpha = if (isDark) 0.17f else 0.12f)

    val extendedColors = if (isDark) {
        DhikrExtendedColors(
            isDark = true,
            canvas = preferences.charcoalTone.canvasColor(),
            cardSurface = preferences.charcoalTone.surfaceColor(),
            elevatedSurface = preferences.charcoalTone.elevatedColor(),
            hairline = preferences.charcoalTone.hairlineColor(),
            primaryText = DarkPrimaryText,
            secondaryText = DarkSecondaryText,
            tertiaryText = DarkTertiaryText,
            accent = accent,
            accentSoft = accentSoft,
            ringMorning = RingMorningDark,
            ringEvening = RingEveningDark,
            ringPeriodic = RingPeriodicDark,
            destructive = DestructiveDark
        )
    } else {
        DhikrExtendedColors(
            isDark = false,
            canvas = LightCanvas,
            cardSurface = LightSurface,
            elevatedSurface = LightSurfaceElevated,
            hairline = LightHairline,
            primaryText = LightPrimaryText,
            secondaryText = LightSecondaryText,
            tertiaryText = LightTertiaryText,
            accent = accent,
            accentSoft = accentSoft,
            ringMorning = RingMorningLight,
            ringEvening = RingEveningLight,
            ringPeriodic = RingPeriodicLight,
            destructive = DestructiveLight
        )
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF0A0A0C),
            primaryContainer = accentSoft,
            onPrimaryContainer = accent,
            secondary = extendedColors.ringEvening,
            onSecondary = Color.White,
            background = extendedColors.canvas,
            onBackground = extendedColors.primaryText,
            surface = extendedColors.cardSurface,
            onSurface = extendedColors.primaryText,
            surfaceVariant = extendedColors.elevatedSurface,
            onSurfaceVariant = extendedColors.secondaryText,
            outline = extendedColors.hairline,
            outlineVariant = extendedColors.hairline,
            error = extendedColors.destructive,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accentSoft,
            onPrimaryContainer = accent,
            secondary = extendedColors.ringEvening,
            onSecondary = Color.White,
            background = extendedColors.canvas,
            onBackground = extendedColors.primaryText,
            surface = extendedColors.cardSurface,
            onSurface = extendedColors.primaryText,
            surfaceVariant = extendedColors.elevatedSurface,
            onSurfaceVariant = extendedColors.secondaryText,
            outline = extendedColors.hairline,
            outlineVariant = extendedColors.hairline,
            error = extendedColors.destructive,
            onError = Color.White
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalDhikrColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildDhikrTypography(preferences.fontScale),
            shapes = AppleShapes,
            content = content
        )
    }
}
