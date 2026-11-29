/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.metrolist.shared.settings.SignatureTheme
import com.metrolist.shared.settings.ThemePaletteStyle

data class SignatureThemeDefinition(
    val theme: SignatureTheme,
    val seedColor: Color,
    val paletteStyle: ThemePaletteStyle,
    val darkSurface: Color,
    val darkSurfaceContainer: Color,
    val darkPrimary: Color,
    val darkSecondary: Color,
    val darkTertiary: Color,
    val lightSurface: Color,
    val lightPrimary: Color,
    val isDeveloperAesthetic: Boolean,
)

val SignatureThemeCatalog: List<SignatureThemeDefinition> =
    listOf(
        // Named Aesthetic & Developer Themes
        SignatureThemeDefinition(
            theme = SignatureTheme.CATPPUCCIN_MOCHA,
            seedColor = Color(0xFFCBA6F7),
            paletteStyle = ThemePaletteStyle.EXPRESSIVE,
            darkSurface = Color(0xFF1E1E2E),
            darkSurfaceContainer = Color(0xFF313244),
            darkPrimary = Color(0xFFCBA6F7),
            darkSecondary = Color(0xFFF5C2E7),
            darkTertiary = Color(0xFF94E2D5),
            lightSurface = Color(0xFFEFF1F5),
            lightPrimary = Color(0xFF8839EF),
            isDeveloperAesthetic = true,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.NORD_FROST,
            seedColor = Color(0xFF88C0D0),
            paletteStyle = ThemePaletteStyle.TONAL_SPOT,
            darkSurface = Color(0xFF2E3440),
            darkSurfaceContainer = Color(0xFF3B4252),
            darkPrimary = Color(0xFF88C0D0),
            darkSecondary = Color(0xFF81A1C1),
            darkTertiary = Color(0xFFA3BE8C),
            lightSurface = Color(0xFFECEFF4),
            lightPrimary = Color(0xFF5E81AC),
            isDeveloperAesthetic = true,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.CYBERPUNK_NEON,
            seedColor = Color(0xFFFF2A85),
            paletteStyle = ThemePaletteStyle.VIBRANT,
            darkSurface = Color(0xFF0B0719),
            darkSurfaceContainer = Color(0xFF1A1230),
            darkPrimary = Color(0xFFFF2A85),
            darkSecondary = Color(0xFF00F0FF),
            darkTertiary = Color(0xFFFCEE0A),
            lightSurface = Color(0xFFFFF5FA),
            lightPrimary = Color(0xFFD4006A),
            isDeveloperAesthetic = true,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.TOKYO_NIGHT,
            seedColor = Color(0xFF7AA2F7),
            paletteStyle = ThemePaletteStyle.EXPRESSIVE,
            darkSurface = Color(0xFF1A1B26),
            darkSurfaceContainer = Color(0xFF24283B),
            darkPrimary = Color(0xFF7AA2F7),
            darkSecondary = Color(0xFFBB9AF7),
            darkTertiary = Color(0xFF7DCFFF),
            lightSurface = Color(0xFFD5D6DB),
            lightPrimary = Color(0xFF2E7DE9),
            isDeveloperAesthetic = true,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.DRACULA,
            seedColor = Color(0xFFBD93F9),
            paletteStyle = ThemePaletteStyle.VIBRANT,
            darkSurface = Color(0xFF282A36),
            darkSurfaceContainer = Color(0xFF343746),
            darkPrimary = Color(0xFFBD93F9),
            darkSecondary = Color(0xFFFF79C6),
            darkTertiary = Color(0xFF50FA7B),
            lightSurface = Color(0xFFF8F8F2),
            lightPrimary = Color(0xFF7C4DFF),
            isDeveloperAesthetic = true,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.ROSE_PINE,
            seedColor = Color(0xFFEBBCBA),
            paletteStyle = ThemePaletteStyle.TONAL_SPOT,
            darkSurface = Color(0xFF191724),
            darkSurfaceContainer = Color(0xFF26233A),
            darkPrimary = Color(0xFFEBBCBA),
            darkSecondary = Color(0xFFC4A7E7),
            darkTertiary = Color(0xFF9CCFD8),
            lightSurface = Color(0xFFFAF4ED),
            lightPrimary = Color(0xFFB4637A),
            isDeveloperAesthetic = true,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.GRUVBOX_WARM,
            seedColor = Color(0xFFFE8019),
            paletteStyle = ThemePaletteStyle.EXPRESSIVE,
            darkSurface = Color(0xFF282828),
            darkSurfaceContainer = Color(0xFF3C3836),
            darkPrimary = Color(0xFFFABD2F),
            darkSecondary = Color(0xFFFE8019),
            darkTertiary = Color(0xFFB8BB26),
            lightSurface = Color(0xFFFBF1C7),
            lightPrimary = Color(0xFFAF3A03),
            isDeveloperAesthetic = true,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.SOLARIZED_OCEAN,
            seedColor = Color(0xFF2AA198),
            paletteStyle = ThemePaletteStyle.TONAL_SPOT,
            darkSurface = Color(0xFF002B36),
            darkSurfaceContainer = Color(0xFF073642),
            darkPrimary = Color(0xFF2AA198),
            darkSecondary = Color(0xFF268BD2),
            darkTertiary = Color(0xFFB58900),
            lightSurface = Color(0xFFFDF6E3),
            lightPrimary = Color(0xFF00796B),
            isDeveloperAesthetic = true,
        ),
        // Atmospheric Mood & Nature Themes
        SignatureThemeDefinition(
            theme = SignatureTheme.AURORA_BOREALIS,
            seedColor = Color(0xFF00E5B0),
            paletteStyle = ThemePaletteStyle.RAINBOW,
            darkSurface = Color(0xFF09161B),
            darkSurfaceContainer = Color(0xFF12262E),
            darkPrimary = Color(0xFF42F5C5),
            darkSecondary = Color(0xFF64B5F6),
            darkTertiary = Color(0xFFB388FF),
            lightSurface = Color(0xFFEFFBF8),
            lightPrimary = Color(0xFF00866B),
            isDeveloperAesthetic = false,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.SUNSET_SYNTHWAVE,
            seedColor = Color(0xFFFF6E40),
            paletteStyle = ThemePaletteStyle.FRUIT_SALAD,
            darkSurface = Color(0xFF160B1E),
            darkSurfaceContainer = Color(0xFF261433),
            darkPrimary = Color(0xFFFF8A65),
            darkSecondary = Color(0xFFFF4081),
            darkTertiary = Color(0xFFFFD54F),
            lightSurface = Color(0xFFFFF4EE),
            lightPrimary = Color(0xFFD84315),
            isDeveloperAesthetic = false,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.SAKURA_BLOSSOM,
            seedColor = Color(0xFFF48FB1),
            paletteStyle = ThemePaletteStyle.EXPRESSIVE,
            darkSurface = Color(0xFF1D1318),
            darkSurfaceContainer = Color(0xFF2C1E25),
            darkPrimary = Color(0xFFFFB2C9),
            darkSecondary = Color(0xFFF8BBD0),
            darkTertiary = Color(0xFFFFCCBC),
            lightSurface = Color(0xFFFFF6F8),
            lightPrimary = Color(0xFFC2185B),
            isDeveloperAesthetic = false,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.DEEP_OCEAN,
            seedColor = Color(0xFF0288D1),
            paletteStyle = ThemePaletteStyle.VIBRANT,
            darkSurface = Color(0xFF07131E),
            darkSurfaceContainer = Color(0xFF102233),
            darkPrimary = Color(0xFF4FC3F7),
            darkSecondary = Color(0xFF26C6DA),
            darkTertiary = Color(0xFF80CBC4),
            lightSurface = Color(0xFFF0F8FF),
            lightPrimary = Color(0xFF0277BD),
            isDeveloperAesthetic = false,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.FOREST_MOSS,
            seedColor = Color(0xFF558B2F),
            paletteStyle = ThemePaletteStyle.TONAL_SPOT,
            darkSurface = Color(0xFF101911),
            darkSurfaceContainer = Color(0xFF1B281C),
            darkPrimary = Color(0xFF9CCC65),
            darkSecondary = Color(0xFFA5D6A7),
            darkTertiary = Color(0xFFFFE082),
            lightSurface = Color(0xFFF3F8F1),
            lightPrimary = Color(0xFF33691E),
            isDeveloperAesthetic = false,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.MIDNIGHT_VIOLET,
            seedColor = Color(0xFF7C4DFF),
            paletteStyle = ThemePaletteStyle.EXPRESSIVE,
            darkSurface = Color(0xFF110D1E),
            darkSurfaceContainer = Color(0xFF1D1632),
            darkPrimary = Color(0xFFB388FF),
            darkSecondary = Color(0xFFEA80FC),
            darkTertiary = Color(0xFF82B1FF),
            lightSurface = Color(0xFFF6F2FF),
            lightPrimary = Color(0xFF5E35B1),
            isDeveloperAesthetic = false,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.CRIMSON_VELVET,
            seedColor = Color(0xFFD32F2F),
            paletteStyle = ThemePaletteStyle.VIBRANT,
            darkSurface = Color(0xFF1B0C10),
            darkSurfaceContainer = Color(0xFF2C151B),
            darkPrimary = Color(0xFFFF8A80),
            darkSecondary = Color(0xFFFF80AB),
            darkTertiary = Color(0xFFFFD180),
            lightSurface = Color(0xFFFFF5F5),
            lightPrimary = Color(0xFFB71C1C),
            isDeveloperAesthetic = false,
        ),
        SignatureThemeDefinition(
            theme = SignatureTheme.DESERT_GOLD,
            seedColor = Color(0xFFD99B26),
            paletteStyle = ThemePaletteStyle.TONAL_SPOT,
            darkSurface = Color(0xFF1A150E),
            darkSurfaceContainer = Color(0xFF292116),
            darkPrimary = Color(0xFFFFD54F),
            darkSecondary = Color(0xFFFFCC80),
            darkTertiary = Color(0xFF80CBC4),
            lightSurface = Color(0xFFFFFBF2),
            lightPrimary = Color(0xFF9E6B00),
            isDeveloperAesthetic = false,
        ),
    )

fun SignatureTheme.definitionOrNull(): SignatureThemeDefinition? =
    if (this == SignatureTheme.DYNAMIC) null else SignatureThemeCatalog.firstOrNull { it.theme == this }

fun signatureColorScheme(
    signatureTheme: SignatureTheme,
    isDark: Boolean,
    contrastLevel: Double = 0.0,
): ColorScheme? {
    val definition = signatureTheme.definitionOrNull() ?: return null
    val generated =
        themeColorScheme(
            seedColor = definition.seedColor,
            isDark = isDark,
            paletteStyle = definition.paletteStyle,
            contrastLevel = contrastLevel,
        )
    return if (isDark) {
        val low = lerp(definition.darkSurface, definition.darkSurfaceContainer, 0.45f)
        val high = lerp(definition.darkSurfaceContainer, Color.White, 0.06f)
        val highest = lerp(definition.darkSurfaceContainer, Color.White, 0.12f)
        generated.copy(
            primary = definition.darkPrimary,
            secondary = definition.darkSecondary,
            tertiary = definition.darkTertiary,
            background = definition.darkSurface,
            surface = definition.darkSurface,
            surfaceDim = lerp(definition.darkSurface, Color.Black, 0.25f),
            surfaceBright = highest,
            surfaceContainerLowest = lerp(definition.darkSurface, Color.Black, 0.35f),
            surfaceContainerLow = low,
            surfaceContainer = definition.darkSurfaceContainer,
            surfaceContainerHigh = high,
            surfaceContainerHighest = highest,
            primaryContainer = lerp(definition.darkSurfaceContainer, definition.darkPrimary, 0.28f),
            onPrimaryContainer = lerp(definition.darkPrimary, Color.White, 0.65f),
            secondaryContainer = lerp(definition.darkSurfaceContainer, definition.darkSecondary, 0.24f),
            onSecondaryContainer = lerp(definition.darkSecondary, Color.White, 0.68f),
            tertiaryContainer = lerp(definition.darkSurfaceContainer, definition.darkTertiary, 0.24f),
            onTertiaryContainer = lerp(definition.darkTertiary, Color.White, 0.68f),
        )
    } else {
        val container = lerp(definition.lightSurface, definition.lightPrimary, 0.07f)
        val containerHigh = lerp(definition.lightSurface, definition.lightPrimary, 0.12f)
        val containerHighest = lerp(definition.lightSurface, definition.lightPrimary, 0.17f)
        generated.copy(
            primary = definition.lightPrimary,
            background = definition.lightSurface,
            surface = definition.lightSurface,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = lerp(definition.lightSurface, Color.White, 0.45f),
            surfaceContainer = container,
            surfaceContainerHigh = containerHigh,
            surfaceContainerHighest = containerHighest,
        )
    }
}
