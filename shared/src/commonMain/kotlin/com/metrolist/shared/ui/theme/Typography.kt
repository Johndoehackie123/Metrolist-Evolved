/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.sp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.TypographyScale
import com.metrolist.shared.settings.resolveAppLanguageTag
import com.metrolist.shared.state.GlobalYouTube

@Composable
fun currentAppLocaleList(): LocaleList = resolveAppLocaleList(Settings.shared.appLanguage, systemLocaleList())

@Composable
internal expect fun systemLocaleList(): LocaleList

internal fun resolveAppLocaleList(
    configuredLanguage: String,
    systemLocales: LocaleList,
): LocaleList {
    if (configuredLanguage.isBlank() || configuredLanguage.equals(GlobalYouTube.SYSTEM, ignoreCase = true)) {
        return systemLocales
    }
    val primaryTag = resolveAppLanguageTag(configuredLanguage, systemLocales.map { it.toLanguageTag() })
    if (primaryTag.isBlank()) return systemLocales
    val primary = Locale(primaryTag)
    val fallbacks = systemLocales.localeList.filterNot { it.toLanguageTag().equals(primaryTag, ignoreCase = true) }
    return LocaleList(listOf(primary) + fallbacks)
}

@Composable
expect fun localeAwareSystemFontFamily(languageTag: String): FontFamily

@Composable
fun MetrolistTypography(
    localeList: LocaleList = currentAppLocaleList(),
    font: FontFamily = localeAwareSystemFontFamily(localeList[0].toLanguageTag()),
): Typography {
    val typographyScale = Settings.shared.typographyScale
    val boldHeadings = Settings.shared.boldHeadings
    return remember(localeList, font, typographyScale, boldHeadings) {
        val scale = typographyScale.scaleMultiplier
        val editorial = typographyScale == TypographyScale.EDITORIAL
        val headingScale = if (editorial) scale * 1.06f else scale
        val displayWeight = if (boldHeadings || editorial) FontWeight.ExtraBold else FontWeight.Bold
        val titleWeight = if (boldHeadings) FontWeight.Bold else FontWeight.SemiBold
        val headingTrackingDelta = if (editorial) (-0.25f) else 0f

        Typography(
            fontFamily = font,
            displayLarge =
                TextStyle(
                    fontFamily = font,
                    fontWeight = displayWeight,
                    localeList = localeList,
                    fontSize = (57f * headingScale).sp,
                    lineHeight = (64f * headingScale).sp,
                    letterSpacing = (-0.25f + headingTrackingDelta).sp,
                ),
            displayMedium =
                TextStyle(
                    fontFamily = font,
                    fontWeight = displayWeight,
                    fontSize = (45f * headingScale).sp,
                    localeList = localeList,
                    lineHeight = (52f * headingScale).sp,
                    letterSpacing = headingTrackingDelta.sp,
                ),
            displaySmall =
                TextStyle(
                    fontFamily = font,
                    fontWeight = displayWeight,
                    fontSize = (36f * headingScale).sp,
                    localeList = localeList,
                    lineHeight = (44f * headingScale).sp,
                    letterSpacing = headingTrackingDelta.sp,
                ),
            headlineLarge =
                TextStyle(
                    fontFamily = font,
                    fontWeight = displayWeight,
                    fontSize = (32f * headingScale).sp,
                    localeList = localeList,
                    lineHeight = (40f * headingScale).sp,
                    letterSpacing = headingTrackingDelta.sp,
                ),
            headlineMedium =
                TextStyle(
                    fontFamily = font,
                    fontWeight = displayWeight,
                    fontSize = (28f * headingScale).sp,
                    localeList = localeList,
                    lineHeight = (36f * headingScale).sp,
                    letterSpacing = headingTrackingDelta.sp,
                ),
            headlineSmall =
                TextStyle(
                    fontFamily = font,
                    fontWeight = displayWeight,
                    fontSize = (24f * headingScale).sp,
                    localeList = localeList,
                    lineHeight = (32f * headingScale).sp,
                    letterSpacing = headingTrackingDelta.sp,
                ),
            titleLarge =
                TextStyle(
                    fontFamily = font,
                    fontWeight = titleWeight,
                    localeList = localeList,
                    fontSize = (22f * headingScale).sp,
                    lineHeight = (28f * headingScale).sp,
                    letterSpacing = 0.sp,
                ),
            titleMedium =
                TextStyle(
                    fontFamily = font,
                    fontWeight = titleWeight,
                    fontSize = (16f * scale).sp,
                    localeList = localeList,
                    lineHeight = (24f * scale).sp,
                    letterSpacing = 0.15.sp,
                ),
            titleSmall =
                TextStyle(
                    fontFamily = font,
                    fontWeight = titleWeight,
                    fontSize = (14f * scale).sp,
                    localeList = localeList,
                    lineHeight = (20f * scale).sp,
                    letterSpacing = 0.1.sp,
                ),
            bodyLarge =
                TextStyle(
                    fontFamily = font,
                    fontWeight = FontWeight.Normal,
                    fontSize = (16f * scale).sp,
                    localeList = localeList,
                    lineHeight = (24f * scale).sp,
                    letterSpacing = 0.5.sp,
                ),
            bodyMedium =
                TextStyle(
                    fontFamily = font,
                    fontWeight = FontWeight.Normal,
                    fontSize = (14f * scale).sp,
                    localeList = localeList,
                    lineHeight = (20f * scale).sp,
                    letterSpacing = 0.25.sp,
                ),
            bodySmall =
                TextStyle(
                    fontFamily = font,
                    fontWeight = FontWeight.Normal,
                    fontSize = (12f * scale).sp,
                    localeList = localeList,
                    lineHeight = (16f * scale).sp,
                    letterSpacing = 0.4.sp,
                ),
            labelLarge =
                TextStyle(
                    fontFamily = font,
                    fontWeight = if (boldHeadings) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = (14f * scale).sp,
                    localeList = localeList,
                    lineHeight = (20f * scale).sp,
                    letterSpacing = 0.1.sp,
                ),
            labelMedium =
                TextStyle(
                    fontFamily = font,
                    fontWeight = FontWeight.Medium,
                    fontSize = (12f * scale).sp,
                    localeList = localeList,
                    lineHeight = (16f * scale).sp,
                    letterSpacing = 0.5.sp,
                ),
            labelSmall =
                TextStyle(
                    fontFamily = font,
                    fontWeight = FontWeight.Medium,
                    fontSize = (11f * scale).sp,
                    localeList = localeList,
                    lineHeight = (16f * scale).sp,
                    letterSpacing = 0.5.sp,
                ),
        )
    }
}
