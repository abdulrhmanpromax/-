package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val IbmPlexArabicFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Bold)
)

val AmiriArabicFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold)
)

private val ARABIC_DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

fun String.formatWithDiacriticsPreference(showDiacritics: Boolean): String {
    return if (showDiacritics) this else this.replace(ARABIC_DIACRITICS_REGEX, "")
}

fun buildDhikrTypography(scale: Float = 1.0f): Typography {
    val s = scale.coerceIn(0.85f, 1.40f)
    return Typography(
        displaySmall = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (32 * s).sp,
            lineHeight = (40 * s).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (26 * s).sp,
            lineHeight = (34 * s).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (22 * s).sp,
            lineHeight = (30 * s).sp
        ),
        titleLarge = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (19 * s).sp,
            lineHeight = (27 * s).sp
        ),
        titleMedium = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16 * s).sp,
            lineHeight = (23 * s).sp
        ),
        titleSmall = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14 * s).sp,
            lineHeight = (20 * s).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16 * s).sp,
            lineHeight = (26 * s).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14 * s).sp,
            lineHeight = (22 * s).sp
        ),
        bodySmall = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12.5f * s).sp,
            lineHeight = (19 * s).sp
        ),
        labelLarge = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14 * s).sp,
            lineHeight = (20 * s).sp
        ),
        labelMedium = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12 * s).sp,
            lineHeight = (16 * s).sp
        ),
        labelSmall = TextStyle(
            fontFamily = IbmPlexArabicFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11 * s).sp,
            lineHeight = (15 * s).sp
        )
    )
}

/**
 * Reading text style with strict 1.9x line-height so Arabic tashkeel/diacritics never collide.
 */
fun dhikrReadingTextStyle(useAmiri: Boolean, fontScale: Float): TextStyle {
    val s = fontScale.coerceIn(0.85f, 1.40f)
    val fontSize = if (useAmiri) (23f * s) else (19.5f * s)
    val lineHeight = fontSize * 1.9f
    return TextStyle(
        fontFamily = if (useAmiri) AmiriArabicFamily else IbmPlexArabicFamily,
        fontWeight = FontWeight.Normal,
        fontSize = fontSize.sp,
        lineHeight = lineHeight.sp
    )
}
