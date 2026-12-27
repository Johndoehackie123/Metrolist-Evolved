/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@file:Suppress("FunctionName", "ktlint:standard:no-wildcard-imports")

package com.metrolist.shared.ui.settings

import androidx.compose.foundation.background
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.settings.AndroidRefreshRateMode
import com.metrolist.shared.settings.AnimatedCoverResolution
import com.metrolist.shared.settings.AppLayout
import com.metrolist.shared.settings.ArtistArtworkStyle
import com.metrolist.shared.settings.CornerStyle
import com.metrolist.shared.settings.CurrentSongHighlightStyle
import com.metrolist.shared.settings.DensityScale
import com.metrolist.shared.settings.ExpressiveMiniPlayerTone
import com.metrolist.shared.settings.FloatingBarStyle
import com.metrolist.shared.settings.GridItemSize
import com.metrolist.shared.settings.HomeHeroStyle
import com.metrolist.shared.settings.IconStyle
import com.metrolist.shared.settings.LibraryGridColumnsRange
import com.metrolist.shared.settings.MiniPlayerType
import com.metrolist.shared.settings.MotionStyle
import com.metrolist.shared.settings.MusicVideoQuality
import com.metrolist.shared.settings.NavLabelVisibility
import com.metrolist.shared.settings.PlayerBackgroundStyle
import com.metrolist.shared.settings.PlayerThumbnailStyle
import com.metrolist.shared.settings.PlayerType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SignatureTheme
import com.metrolist.shared.settings.SliderStyle
import com.metrolist.shared.settings.SurfaceCardStyle
import com.metrolist.shared.settings.ThemeContrastLevel
import com.metrolist.shared.settings.ThemeMode
import com.metrolist.shared.settings.ThemePaletteStyle
import com.metrolist.shared.settings.TypographyScale
import com.metrolist.shared.settings.desktopDefaultOpenTab
import com.metrolist.shared.settings.desktopDefaultOpenTabs
import com.metrolist.shared.settings.isDesktopMac
import com.metrolist.shared.settings.normalizeDefaultOpenTab
import com.metrolist.shared.settings.updateDefaultOpenTab
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.styledIcon
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

@Composable
internal fun SettingsUiRegistryBuilder.registerAppearanceSettings(host: SharedSettingsHost) {
    val settings = Settings.shared
    val themeChoices =
        listOf(
            SettingsChoice(
                ThemeMode.AUTO.name,
                stringResource(Res.string.audio_quality_auto),
                preview = { ThemeModePreview(ThemeMode.AUTO) },
            ),
            SettingsChoice(
                ThemeMode.LIGHT.name,
                stringResource(Res.string.theme_mode_light),
                preview = { ThemeModePreview(ThemeMode.LIGHT) },
            ),
            SettingsChoice(
                ThemeMode.DARK.name,
                stringResource(Res.string.theme_mode_dark),
                preview = { ThemeModePreview(ThemeMode.DARK) },
            ),
            SettingsChoice(
                ThemeMode.PURE_BLACK.name,
                stringResource(Res.string.pure_black),
                preview = { ThemeModePreview(ThemeMode.PURE_BLACK) },
            ),
        )
    val selectedThemeMode = settings.themeMode
    val paletteChoices =
        listOf(
            SettingsChoice(ThemePaletteStyle.DYNAMIC.name, stringResource(Res.string.theme_palette_dynamic)),
            SettingsChoice(ThemePaletteStyle.TONAL_SPOT.name, stringResource(Res.string.theme_palette_tonal_spot)),
            SettingsChoice(ThemePaletteStyle.VIBRANT.name, stringResource(Res.string.theme_palette_vibrant)),
            SettingsChoice(ThemePaletteStyle.EXPRESSIVE.name, stringResource(Res.string.expressive_style)),
            SettingsChoice(ThemePaletteStyle.RAINBOW.name, stringResource(Res.string.theme_palette_rainbow)),
            SettingsChoice(ThemePaletteStyle.FRUIT_SALAD.name, stringResource(Res.string.theme_palette_fruit_salad)),
            SettingsChoice(ThemePaletteStyle.MONOCHROME.name, stringResource(Res.string.theme_palette_monochrome)),
            SettingsChoice(ThemePaletteStyle.NEUTRAL.name, stringResource(Res.string.theme_palette_neutral)),
            SettingsChoice(ThemePaletteStyle.CONTENT.name, stringResource(Res.string.theme_palette_content)),
        )
    val selectedPalette = paletteChoices.first { it.id == settings.themePaletteStyle.name }.label
    val contrastChoices =
        listOf(
            SettingsChoice(ThemeContrastLevel.SYSTEM.name, stringResource(Res.string.theme_contrast_system)),
            SettingsChoice(ThemeContrastLevel.STANDARD.name, stringResource(Res.string.theme_contrast_standard)),
            SettingsChoice(ThemeContrastLevel.MEDIUM.name, stringResource(Res.string.theme_contrast_medium)),
            SettingsChoice(ThemeContrastLevel.HIGH.name, stringResource(Res.string.theme_contrast_high)),
        )
    val cornerChoices =
        listOf(
            SettingsChoice(CornerStyle.EXPRESSIVE.name, stringResource(Res.string.corner_style_expressive)),
            SettingsChoice(CornerStyle.SQUIRCLE.name, stringResource(Res.string.corner_style_squircle)),
            SettingsChoice(CornerStyle.ROUNDED.name, stringResource(Res.string.corner_style_rounded)),
            SettingsChoice(CornerStyle.SHARP.name, stringResource(Res.string.corner_style_sharp)),
            SettingsChoice(CornerStyle.PILL.name, stringResource(Res.string.corner_style_pill)),
            SettingsChoice(CornerStyle.CUSTOM.name, stringResource(Res.string.corner_style_custom)),
        )
    val typographyScaleChoices =
        listOf(
            SettingsChoice(TypographyScale.COMPACT.name, stringResource(Res.string.typography_scale_compact)),
            SettingsChoice(TypographyScale.STANDARD.name, stringResource(Res.string.typography_scale_standard)),
            SettingsChoice(TypographyScale.COMFORTABLE.name, stringResource(Res.string.typography_scale_comfortable)),
            SettingsChoice(TypographyScale.EDITORIAL.name, stringResource(Res.string.typography_scale_editorial)),
        )
    val homeHeroStyleChoices =
        listOf(
            SettingsChoice(HomeHeroStyle.EXPRESSIVE_BANNER.name, stringResource(Res.string.home_hero_style_banner)),
            SettingsChoice(HomeHeroStyle.COMPACT_STRIP.name, stringResource(Res.string.home_hero_style_compact)),
            SettingsChoice(HomeHeroStyle.MINIMAL_GREETING.name, stringResource(Res.string.home_hero_style_minimal)),
        )
    val floatingBarStyleChoices =
        listOf(
            SettingsChoice(FloatingBarStyle.TONAL.name, stringResource(Res.string.floating_bar_style_tonal)),
            SettingsChoice(FloatingBarStyle.FROSTED_GLASS.name, stringResource(Res.string.floating_bar_style_glass)),
            SettingsChoice(FloatingBarStyle.ACCENT_OUTLINE.name, stringResource(Res.string.floating_bar_style_accent_outline)),
            SettingsChoice(FloatingBarStyle.MINIMAL_FLAT.name, stringResource(Res.string.floating_bar_style_minimal_flat)),
        )
    val cardStyleChoices =
        listOf(
            SettingsChoice(SurfaceCardStyle.EXPRESSIVE.name, stringResource(Res.string.card_style_expressive)),
            SettingsChoice(SurfaceCardStyle.GLASS.name, stringResource(Res.string.card_style_glass)),
            SettingsChoice(SurfaceCardStyle.TONAL.name, stringResource(Res.string.card_style_tonal)),
            SettingsChoice(SurfaceCardStyle.OUTLINED.name, stringResource(Res.string.card_style_outlined)),
            SettingsChoice(SurfaceCardStyle.ELEVATED.name, stringResource(Res.string.card_style_elevated)),
            SettingsChoice(SurfaceCardStyle.FLAT.name, stringResource(Res.string.card_style_flat)),
        )
    val artistShapeChoices =
        listOf(
            SettingsChoice(ArtistArtworkStyle.EXPRESSIVE_POLYGONS.name, stringResource(Res.string.artist_shape_polygons)),
            SettingsChoice(ArtistArtworkStyle.CIRCLE.name, stringResource(Res.string.artist_shape_circle)),
            SettingsChoice(ArtistArtworkStyle.ROUNDED_SQUARE.name, stringResource(Res.string.artist_shape_rounded_square)),
            SettingsChoice(ArtistArtworkStyle.TEARDROP.name, stringResource(Res.string.artist_shape_teardrop)),
        )
    val currentSongChoices =
        listOf(
            SettingsChoice(CurrentSongHighlightStyle.EXPRESSIVE_PILL.name, stringResource(Res.string.current_song_style_pill)),
            SettingsChoice(CurrentSongHighlightStyle.ROUNDED_CARD.name, stringResource(Res.string.current_song_style_card)),
            SettingsChoice(CurrentSongHighlightStyle.SUBTLE_TINT.name, stringResource(Res.string.current_song_style_subtle)),
        )
    val iconStyleChoices =
        listOf(
            SettingsChoice(IconStyle.EXPRESSIVE.name, stringResource(Res.string.icon_style_expressive)),
            SettingsChoice(IconStyle.ROUNDED.name, stringResource(Res.string.icon_style_rounded)),
            SettingsChoice(IconStyle.OUTLINED.name, stringResource(Res.string.icon_style_outlined)),
            SettingsChoice(IconStyle.FILLED.name, stringResource(Res.string.icon_style_filled)),
        )
    val motionStyleChoices =
        listOf(
            SettingsChoice(MotionStyle.EXPRESSIVE.name, stringResource(Res.string.motion_style_expressive)),
            SettingsChoice(MotionStyle.STANDARD.name, stringResource(Res.string.motion_style_standard)),
            SettingsChoice(MotionStyle.REDUCED.name, stringResource(Res.string.motion_style_reduced)),
        )
    val gridItemSizeChoices =
        listOf(
            SettingsChoice(GridItemSize.BIG.name, stringResource(Res.string.grid_item_size_large)),
            SettingsChoice(GridItemSize.SMALL.name, stringResource(Res.string.grid_item_size_compact)),
        )
    val navLabelChoices =
        listOf(
            SettingsChoice(NavLabelVisibility.ALWAYS.name, stringResource(Res.string.nav_labels_always)),
            SettingsChoice(NavLabelVisibility.SELECTED_ONLY.name, stringResource(Res.string.nav_labels_selected)),
            SettingsChoice(NavLabelVisibility.HIDDEN.name, stringResource(Res.string.nav_labels_hidden)),
        )
    page(
        id = SettingsPageId.APPEARANCE,
        title = stringResource(Res.string.appearance_title),
        icon =
            styledIcon(
                settings.iconStyle,
                MetrolistIcons.Outlined.Palette,
                MetrolistIcons.Filled.Palette,
                MetrolistIcons.Rounded.Palette,
            ),
        tone = SettingsTone.ORANGE,
        subtitle = stringResource(Res.string.settings_appearance_overview),
    ) {
        group("presets", stringResource(Res.string.appearance_presets)) {
            custom(
                id = "appearancePresets",
                title = stringResource(Res.string.appearance_presets),
                description = stringResource(Res.string.appearance_presets_description),
            ) { onChanged ->
                AppearancePresetsSetting(onChanged)
            }
        }
        group("theme", stringResource(Res.string.appearance_theme)) {
            choice(
                id = "themeMode",
                title = stringResource(Res.string.theme_mode),
                valueLabel = themeChoices.first { it.id == selectedThemeMode.name }.label,
                choices = themeChoices,
                selectedChoiceId = selectedThemeMode.name,
            ) { id ->
                settings.themeMode = ThemeMode.valueOf(id)
            }
            if (selectedThemeMode == ThemeMode.AUTO) {
                switch(
                    id = "autoPureBlack",
                    title = stringResource(Res.string.auto_pure_black),
                    description = stringResource(Res.string.auto_pure_black_description),
                    checked = settings.autoPureBlack,
                ) { settings.autoPureBlack = it }
            }
            custom(
                id = "signatureThemeGallery",
                title = stringResource(Res.string.signature_theme_gallery_title),
                description = stringResource(Res.string.signature_theme_gallery_description),
            ) { onChanged ->
                SignatureThemeGallerySetting(onChanged)
            }
            val signatureOverride = settings.signatureTheme != SignatureTheme.DYNAMIC
            val appIconChoices = host.hostChoices[SettingsHostChoice.APP_ICON].orEmpty()
            if (appIconChoices.isNotEmpty()) {
                val selectedIconLabel =
                    host.hostChoiceLabels[SettingsHostChoice.APP_ICON]
                        ?: appIconChoices.firstOrNull { it.id == settings.appIcon }?.label
                val onAppIconClick = host.onAppIconClick
                if (onAppIconClick != null) {
                    action(
                        id = "appIcon",
                        title = stringResource(Res.string.appearance_app_icon),
                        valueLabel = selectedIconLabel,
                        choices = appIconChoices,
                        onClick = onAppIconClick,
                    )
                } else {
                    choice(
                        id = "appIcon",
                        title = stringResource(Res.string.appearance_app_icon),
                        description = stringResource(Res.string.appearance_app_icon_credit),
                        valueLabel = selectedIconLabel,
                        choices = appIconChoices,
                        selectedChoiceId = settings.appIcon,
                    ) { host.onHostChoiceSelected(SettingsHostChoice.APP_ICON, it) }
                }
            }
            if (host.platform == SettingsPlatform.DESKTOP) {
                switch(
                    id = "matugen",
                    title = stringResource(Res.string.matugen_colors),
                    description = stringResource(Res.string.matugen_colors_description),
                    checked = settings.matugenTheme,
                ) { settings.matugenTheme = it }
            }
            val matugenActive = host.platform == SettingsPlatform.DESKTOP && settings.matugenTheme
            switch(
                id = "materialYou",
                title = stringResource(Res.string.material_you),
                description = stringResource(Res.string.material_you_description),
                checked = settings.materialYouEnabled,
                enabled = !matugenActive && !signatureOverride,
            ) { settings.materialYouEnabled = it }
            switch(
                id = "uiEnhancements",
                title = stringResource(Res.string.ui_enhancements),
                description = stringResource(Res.string.ui_enhancements_description),
                checked = settings.uiEnhancements,
            ) { settings.uiEnhancements = it }
            if (!settings.materialYouEnabled && !matugenActive && !signatureOverride) {
                custom(
                    id = "themeColor",
                    title = stringResource(Res.string.settings_theme_color),
                    description = stringResource(Res.string.settings_theme_color_description),
                ) {
                    ThemeSeedColorSetting(
                        title = stringResource(Res.string.settings_theme_color),
                        description = stringResource(Res.string.settings_theme_color_description),
                        selectedValue = settings.selectedThemeColor,
                        onColorSelected = { color ->
                            settings.selectedThemeColor = color
                            host.onSeedColorSelected(color)
                        },
                    )
                }
            }
            switch(
                id = "dynamicTheme",
                title = stringResource(Res.string.song_artwork_colors),
                description = stringResource(Res.string.song_artwork_colors_description),
                checked = settings.dynamicTheme,
                enabled = settings.materialYouEnabled && !matugenActive && !signatureOverride,
            ) { settings.dynamicTheme = it }
            choice(
                id = "paletteStyle",
                title = stringResource(Res.string.theme_palette_style),
                valueLabel = selectedPalette,
                choices = paletteChoices,
                selectedChoiceId = settings.themePaletteStyle.name,
                description = stringResource(Res.string.settings_palette_style_summary),
                enabled = !matugenActive && !signatureOverride,
            ) { settings.themePaletteStyle = ThemePaletteStyle.valueOf(it) }
            choice(
                id = "contrastLevel",
                title = stringResource(Res.string.theme_contrast_level),
                description = stringResource(Res.string.theme_contrast_level_description),
                valueLabel = contrastChoices.first { it.id == settings.themeContrastLevel.name }.label,
                choices = contrastChoices,
                selectedChoiceId = settings.themeContrastLevel.name,
                enabled = !matugenActive,
            ) { settings.themeContrastLevel = ThemeContrastLevel.valueOf(it) }
            if (SettingsPageId.FONTS in host.availablePages) {
                navigation(
                    id = "fonts",
                    title = stringResource(Res.string.fonts),
                    destination = SettingsPageId.FONTS,
                    description = stringResource(Res.string.settings_fonts_overview),
                )
            }
            choice(
                id = "typographyScale",
                title = stringResource(Res.string.typography_scale),
                description = stringResource(Res.string.typography_scale_description),
                valueLabel = typographyScaleChoices.first { it.id == settings.typographyScale.name }.label,
                choices = typographyScaleChoices,
                selectedChoiceId = settings.typographyScale.name,
            ) { settings.typographyScale = TypographyScale.valueOf(it) }
            switch(
                id = "boldHeadings",
                title = stringResource(Res.string.bold_headings),
                description = stringResource(Res.string.bold_headings_description),
                checked = settings.boldHeadings,
            ) { settings.boldHeadings = it }
        }
        group("shapesAndCards", stringResource(Res.string.appearance_shapes_and_cards)) {
            choice(
                id = "cornerStyle",
                title = stringResource(Res.string.corner_style),
                description = stringResource(Res.string.corner_style_description),
                valueLabel = cornerChoices.first { it.id == settings.cornerStyle.name }.label,
                choices = cornerChoices,
                selectedChoiceId = settings.cornerStyle.name,
                enabled = settings.uiEnhancements,
            ) { settings.cornerStyle = CornerStyle.valueOf(it) }
            if (settings.cornerStyle == CornerStyle.CUSTOM && settings.uiEnhancements) {
                inlineSlider(
                    id = "customCornerRadius",
                    title = stringResource(Res.string.custom_corner_radius),
                    description = stringResource(Res.string.custom_corner_radius_description),
                    valueLabel = "${settings.customCornerRadiusDp.roundToInt()} dp",
                    value = settings.customCornerRadiusDp.coerceIn(0f, 36f),
                    defaultValue = settings.defaultValue(settings::customCornerRadiusDp),
                    range = 0f..36f,
                    steps = 35,
                ) { settings.customCornerRadiusDp = it.roundToInt().toFloat() }
            }
            choice(
                id = "surfaceCardStyle",
                title = stringResource(Res.string.surface_card_style),
                description = stringResource(Res.string.surface_card_style_description),
                valueLabel = cardStyleChoices.first { it.id == settings.surfaceCardStyle.name }.label,
                choices = cardStyleChoices,
                selectedChoiceId = settings.surfaceCardStyle.name,
            ) { settings.surfaceCardStyle = SurfaceCardStyle.valueOf(it) }
            choice(
                id = "artistArtworkStyle",
                title = stringResource(Res.string.artist_artwork_style),
                description = stringResource(Res.string.artist_artwork_style_description),
                valueLabel = artistShapeChoices.first { it.id == settings.artistArtworkStyle.name }.label,
                choices = artistShapeChoices,
                selectedChoiceId = settings.artistArtworkStyle.name,
                enabled = settings.uiEnhancements,
            ) { settings.artistArtworkStyle = ArtistArtworkStyle.valueOf(it) }
            choice(
                id = "currentSongHighlightStyle",
                title = stringResource(Res.string.current_song_highlight_style),
                description = stringResource(Res.string.current_song_highlight_style_description),
                valueLabel = currentSongChoices.first { it.id == settings.currentSongHighlightStyle.name }.label,
                choices = currentSongChoices,
                selectedChoiceId = settings.currentSongHighlightStyle.name,
            ) { settings.currentSongHighlightStyle = CurrentSongHighlightStyle.valueOf(it) }
            switch(
                id = "spinningNowPlayingArtwork",
                title = stringResource(Res.string.spinning_now_playing_artwork),
                description = stringResource(Res.string.spinning_now_playing_artwork_description),
                checked = settings.spinningNowPlayingArtwork,
                enabled = settings.uiEnhancements,
            ) { settings.spinningNowPlayingArtwork = it }
            switch(
                id = "showHomeHeroHeader",
                title = stringResource(Res.string.show_home_hero_header),
                description = stringResource(Res.string.show_home_hero_header_description),
                checked = settings.showHomeHeroHeader,
                enabled = settings.uiEnhancements,
            ) { settings.showHomeHeroHeader = it }
            if (settings.showHomeHeroHeader && settings.uiEnhancements) {
                choice(
                    id = "homeHeroStyle",
                    title = stringResource(Res.string.home_hero_style),
                    description = stringResource(Res.string.home_hero_style_description),
                    valueLabel = homeHeroStyleChoices.first { it.id == settings.homeHeroStyle.name }.label,
                    choices = homeHeroStyleChoices,
                    selectedChoiceId = settings.homeHeroStyle.name,
                ) { settings.homeHeroStyle = HomeHeroStyle.valueOf(it) }
            }
            switch(
                id = "multilineSongTitles",
                title = stringResource(Res.string.multiline_song_titles),
                description = stringResource(Res.string.multiline_song_titles_description),
                checked = settings.multilineSongTitles,
            ) { settings.multilineSongTitles = it }
            choice(
                id = "gridItemSize",
                title = stringResource(Res.string.grid_item_size),
                description = stringResource(Res.string.grid_item_size_description),
                valueLabel = gridItemSizeChoices.first { it.id == settings.gridItemSize.name }.label,
                choices = gridItemSizeChoices,
                selectedChoiceId = settings.gridItemSize.name,
            ) { settings.gridItemSize = GridItemSize.valueOf(it) }
        }
        group("motionAndIcons", stringResource(Res.string.appearance_motion_and_icons)) {
            choice(
                id = "iconStyle",
                title = stringResource(Res.string.icon_style),
                description = stringResource(Res.string.icon_style_description),
                valueLabel = iconStyleChoices.first { it.id == settings.iconStyle.name }.label,
                choices = iconStyleChoices,
                selectedChoiceId = settings.iconStyle.name,
            ) { settings.iconStyle = IconStyle.valueOf(it) }
            choice(
                id = "motionStyle",
                title = stringResource(Res.string.motion_style),
                description = stringResource(Res.string.motion_style_description),
                valueLabel = motionStyleChoices.first { it.id == settings.motionStyle.name }.label,
                choices = motionStyleChoices,
                selectedChoiceId = settings.motionStyle.name,
            ) { settings.motionStyle = MotionStyle.valueOf(it) }
        }
        if (host.platform == SettingsPlatform.DESKTOP) {
            group("libraryGrid", stringResource(Res.string.library)) {
                choice(
                    id = "libraryGridColumns",
                    title = stringResource(Res.string.settings_library_grid_columns),
                    valueLabel = settings.libraryGridColumns.toString(),
                    choices = LibraryGridColumnsRange.map { SettingsChoice(it.toString(), it.toString()) },
                    selectedChoiceId = settings.libraryGridColumns.toString(),
                    description = stringResource(Res.string.settings_library_density_summary),
                ) { settings.libraryGridColumns = it.toInt() }
            }
        }
        if (host.platform == SettingsPlatform.ANDROID || host.platform == SettingsPlatform.DESKTOP ||
            host.platform == SettingsPlatform.IOS
        ) {
            val densityChoices =
                DensityScale.entries.map { scale ->
                    SettingsChoice(
                        scale.name,
                        stringResource(
                            when (scale) {
                                DensityScale.MASSIVE -> Res.string.density_massive
                                DensityScale.HUGE -> Res.string.density_huge
                                DensityScale.EXTRA_LARGE -> Res.string.density_extra_large
                                DensityScale.LARGE -> Res.string.density_large
                                DensityScale.SLIGHTLY_LARGE -> Res.string.density_slightly_large
                                DensityScale.NATIVE -> Res.string.density_native
                                DensityScale.SLIGHTLY_COMPACT -> Res.string.density_slightly_compact
                                DensityScale.COMPACT -> Res.string.density_compact
                                DensityScale.VERY_COMPACT -> Res.string.density_very_compact
                                DensityScale.ULTRA_COMPACT -> Res.string.density_ultra_compact
                            },
                        ),
                    )
                }
            val selectedDensity = DensityScale.fromValue(settings.densityScaleFactor)
            group("displayDensity", stringResource(Res.string.display_settings)) {
                if (host.platform == SettingsPlatform.ANDROID) {
                    val refreshRateChoices =
                        listOf(
                            SettingsChoice(AndroidRefreshRateMode.SYSTEM.name, stringResource(Res.string.refresh_rate_system)),
                            SettingsChoice(AndroidRefreshRateMode.MAXIMUM.name, stringResource(Res.string.refresh_rate_maximum)),
                            SettingsChoice(AndroidRefreshRateMode.HZ_90.name, stringResource(Res.string.refresh_rate_90)),
                            SettingsChoice(AndroidRefreshRateMode.HZ_120.name, stringResource(Res.string.refresh_rate_120)),
                            SettingsChoice(AndroidRefreshRateMode.HZ_144.name, stringResource(Res.string.refresh_rate_144)),
                            SettingsChoice(AndroidRefreshRateMode.HZ_165.name, stringResource(Res.string.refresh_rate_165)),
                            SettingsChoice(AndroidRefreshRateMode.HZ_185.name, stringResource(Res.string.refresh_rate_185)),
                        )
                    val selectedRefreshRate = settings.androidRefreshRateMode
                    choice(
                        id = "androidRefreshRate",
                        title = stringResource(Res.string.refresh_rate_title),
                        valueLabel = refreshRateChoices.first { it.id == selectedRefreshRate.name }.label,
                        choices = refreshRateChoices,
                        selectedChoiceId = selectedRefreshRate.name,
                        description = stringResource(Res.string.refresh_rate_description),
                    ) { settings.androidRefreshRateMode = AndroidRefreshRateMode.valueOf(it) }
                }
                choice(
                    id = "densityScaleFactor",
                    title = stringResource(Res.string.display_density),
                    valueLabel = densityChoices.first { it.id == selectedDensity.name }.label,
                    choices = densityChoices,
                    selectedChoiceId = selectedDensity.name,
                    description = stringResource(Res.string.settings_interface_density_summary),
                ) { settings.densityScaleFactor = DensityScale.valueOf(it).value }
                if (host.platform == SettingsPlatform.ANDROID) {
                    switch(
                        id = "enableLandscapeScaling",
                        title = stringResource(Res.string.enable_landscape_scaling),
                        description = stringResource(Res.string.enable_landscape_scaling_desc),
                        checked = settings.enableLandscapeScaling,
                    ) { settings.enableLandscapeScaling = it }
                }
            }
        }
        if (host.platform == SettingsPlatform.DESKTOP) {
            group("tabs", stringResource(Res.string.appearance_navigation_tabs)) {
                val tabChoices =
                    settings.desktopDefaultOpenTabs().map { tab ->
                        SettingsChoice(
                            tab,
                            stringResource(
                                when (tab) {
                                    "HOME" -> Res.string.home
                                    "SEARCH" -> Res.string.search
                                    "TRACKS" -> Res.string.tracks
                                    "FAVORITES" -> Res.string.favorites
                                    "DOWNLOADS" -> Res.string.downloads
                                    "ARTISTS" -> Res.string.artists
                                    "ALBUMS" -> Res.string.albums
                                    "PLAYLISTS" -> Res.string.playlists
                                    "PODCASTS" -> Res.string.podcasts
                                    else -> Res.string.library
                                },
                            ),
                        )
                    }
                val selectedTab = settings.desktopDefaultOpenTab()
                choice(
                    id = "defaultOpenTab",
                    title = stringResource(Res.string.appearance_default_open_tab),
                    valueLabel = tabChoices.first { it.id == selectedTab }.label,
                    choices = tabChoices,
                    selectedChoiceId = selectedTab,
                    description = stringResource(Res.string.settings_initial_tab_summary),
                ) { settings.updateDefaultOpenTab(it) }

                switch(
                    id = "forceBottomNavBar",
                    title = stringResource(Res.string.force_bottom_navbar),
                    checked = settings.forceBottomNavBar,
                    description = stringResource(Res.string.settings_bottom_navigation_summary),
                ) { settings.forceBottomNavBar = it }
                host.onEditSidebar?.let { onEditSidebar ->
                    action(
                        id = "editSidebar",
                        title = stringResource(Res.string.edit_sidebar),
                        description = stringResource(Res.string.edit_sidebar_summary),
                        enabled = host.editSidebarEnabled,
                        onClick = onEditSidebar,
                    )
                }
            }
        }
        if (host.platform == SettingsPlatform.DESKTOP) {
            val appLayoutChoices =
                listOf(
                    SettingsChoice(AppLayout.EXPRESS.name, stringResource(Res.string.settings_layout_canvas)),
                    SettingsChoice(AppLayout.FOCUSED.name, stringResource(Res.string.settings_layout_stage)),
                )
            val selectedAppLayout =
                when (settings.appLayout) {
                    AppLayout.COMFORTABLE -> AppLayout.EXPRESS
                    AppLayout.DYNAMIC -> AppLayout.FOCUSED
                    else -> settings.appLayout
                }
            group("desktopLayouts", stringResource(Res.string.settings_layouts)) {
                choice(
                    id = "appLayout",
                    title = stringResource(Res.string.settings_app_layout),
                    valueLabel = appLayoutChoices.first { it.id == selectedAppLayout.name }.label,
                    choices = appLayoutChoices,
                    selectedChoiceId = selectedAppLayout.name,
                    description = stringResource(Res.string.settings_app_layout_summary),
                ) { settings.appLayout = AppLayout.valueOf(it) }
                switch(
                    id = "floatingSearch",
                    title = stringResource(Res.string.settings_floating_search),
                    description = stringResource(Res.string.settings_floating_search_description),
                    checked = settings.floatingSearch,
                ) { settings.floatingSearch = it }
                switch(
                    id = "systemWindowFrame",
                    title = stringResource(Res.string.settings_system_window_frame),
                    description = stringResource(Res.string.settings_system_window_frame_description),
                    checked = settings.enableSystemWindowFrame,
                ) {
                    settings.enableSystemWindowFrame = it
                    host.onSettingChanged(SettingsChangeEffect.RESTART, null)
                }
                switch(
                    id = "disableWaylandScaleFix",
                    title = stringResource(Res.string.settings_disable_wayland_fix),
                    description = stringResource(Res.string.settings_disable_wayland_fix_description),
                    checked = settings.disableWaylandScaleFix,
                ) {
                    settings.disableWaylandScaleFix = it
                    host.onSettingChanged(SettingsChangeEffect.RESTART, null)
                }
                switch(
                    id = "minimizeToTrayOnClose",
                    title = stringResource(Res.string.desktop_minimize_to_tray),
                    description = stringResource(Res.string.desktop_minimize_to_tray_desc),
                    checked = settings.minimizeToTrayOnClose,
                ) { settings.minimizeToTrayOnClose = it }
                switch(
                    id = "desktopTrayToggleOnClick",
                    title = stringResource(Res.string.desktop_tray_toggle_on_click),
                    description =
                        stringResource(
                            if (isDesktopMac()) {
                                Res.string.desktop_tray_toggle_on_click_desc_mac
                            } else {
                                Res.string.desktop_tray_toggle_on_click_desc
                            },
                        ),
                    checked = settings.desktopTrayToggleOnClick,
                ) { settings.desktopTrayToggleOnClick = it }
                switch(
                    id = "showTaskbarProgress",
                    title = stringResource(Res.string.desktop_show_taskbar_progress),
                    description = stringResource(Res.string.desktop_show_taskbar_progress_desc),
                    checked = settings.showTaskbarProgress,
                ) { settings.showTaskbarProgress = it }
            }
            if (host.supportsHyprlandMiniplayerPin) {
                group("desktopMiniplayer", stringResource(Res.string.miniplayer)) {
                    switch(
                        id = "pinMiniplayerOnHyprland",
                        title = stringResource(Res.string.pin_miniplayer_on_hyprland),
                        description = stringResource(Res.string.pin_miniplayer_on_hyprland_description),
                        checked = settings.pinMiniplayerOnHyprland,
                    ) { settings.pinMiniplayerOnHyprland = it }
                }
            }
        }
        if (host.platform != SettingsPlatform.DESKTOP) {
            group("playerAppearance", stringResource(Res.string.appearance_player)) {
                if (SettingsPageId.PLAYER_STYLE in host.availablePages) {
                    navigation(
                        id = "playerStyle",
                        title = stringResource(Res.string.appearance_player_style),
                        destination = SettingsPageId.PLAYER_STYLE,
                        description = stringResource(Res.string.appearance_player_style_description),
                    )
                }
                if (SettingsPageId.PLAYER_ARTWORK in host.availablePages) {
                    navigation(
                        id = "playerArtwork",
                        title = stringResource(Res.string.artwork),
                        destination = SettingsPageId.PLAYER_ARTWORK,
                        description = stringResource(Res.string.settings_artwork_overview),
                    )
                }
                if (SettingsPageId.MINI_PLAYER_STYLE in host.availablePages) {
                    navigation(
                        id = "miniPlayerStyle",
                        title = stringResource(Res.string.appearance_mini_player),
                        destination = SettingsPageId.MINI_PLAYER_STYLE,
                        description = stringResource(Res.string.settings_mini_player_overview),
                    )
                }
                switch(
                    id = "playVideosInMiniPlayer",
                    title = stringResource(Res.string.appearance_play_videos_in_mini_player),
                    description =
                        stringResource(
                            if (settings.musicVideoPlaybackEnabled) {
                                Res.string.appearance_play_videos_in_mini_player_desc
                            } else {
                                Res.string.mini_player_video_prerequisite
                            },
                        ),
                    enabled = settings.musicVideoPlaybackEnabled,
                    checked = settings.playVideosInMiniPlayer,
                ) { settings.playVideosInMiniPlayer = it }
            }
            group("tabs", stringResource(Res.string.appearance_navigation_tabs)) {
                switch(
                    id = "showHomeTab",
                    title = stringResource(Res.string.appearance_show_home_tab),
                    checked = settings.showBottomNavHome,
                ) {
                    settings.showBottomNavHome = it
                    settings.defaultOpenTab =
                        normalizeDefaultOpenTab(settings.defaultOpenTab, it, settings.showBottomNavSearch, settings.showBottomNavLibrary)
                }
                switch(
                    id = "showSearchTab",
                    title = stringResource(Res.string.appearance_show_search_tab),
                    checked = settings.showBottomNavSearch,
                ) {
                    settings.showBottomNavSearch = it
                    settings.defaultOpenTab =
                        normalizeDefaultOpenTab(settings.defaultOpenTab, settings.showBottomNavHome, it, settings.showBottomNavLibrary)
                }
                switch(
                    id = "showLibraryTab",
                    title = stringResource(Res.string.appearance_show_library_tab),
                    checked = settings.showBottomNavLibrary,
                ) {
                    settings.showBottomNavLibrary = it
                    settings.defaultOpenTab =
                        normalizeDefaultOpenTab(settings.defaultOpenTab, settings.showBottomNavHome, settings.showBottomNavSearch, it)
                }
                val tabChoices =
                    buildList {
                        if (settings.showBottomNavHome) add(SettingsChoice("HOME", stringResource(Res.string.home)))
                        if (settings.showBottomNavSearch) add(SettingsChoice("SEARCH", stringResource(Res.string.search)))
                        if (settings.showBottomNavLibrary) {
                            add(SettingsChoice("LIBRARY", stringResource(Res.string.library)))
                            if (host.platform == SettingsPlatform.ANDROID) {
                                add(SettingsChoice("TRACKS", stringResource(Res.string.tracks)))
                                add(SettingsChoice("FAVORITES", stringResource(Res.string.favorites)))
                            }
                            add(SettingsChoice("DOWNLOADS", stringResource(Res.string.downloads)))
                            add(SettingsChoice("ARTISTS", stringResource(Res.string.artists)))
                            add(SettingsChoice("ALBUMS", stringResource(Res.string.albums)))
                            add(SettingsChoice("PLAYLISTS", stringResource(Res.string.playlists)))
                            if (!settings.hidePodcasts) {
                                add(SettingsChoice("PODCASTS", stringResource(Res.string.podcasts)))
                            }
                        }
                        if (isEmpty()) add(SettingsChoice("MYSTERIOUS", stringResource(Res.string.mysterious_fourth_tab)))
                    }
                val normalized =
                    normalizeDefaultOpenTab(
                        settings.defaultOpenTab,
                        settings.showBottomNavHome,
                        settings.showBottomNavSearch,
                        settings.showBottomNavLibrary,
                        settings.hidePodcasts,
                    )
                choice(
                    id = "defaultOpenTab",
                    title = stringResource(Res.string.appearance_default_open_tab),
                    valueLabel = tabChoices.firstOrNull { it.id == normalized }?.label,
                    choices = tabChoices,
                    selectedChoiceId = normalized,
                    description = stringResource(Res.string.settings_initial_tab_summary),
                ) { settings.updateDefaultOpenTab(it) }
                val effectiveNavLabels =
                    if (settings.slimNavBar && settings.navLabelVisibility == NavLabelVisibility.ALWAYS) {
                        NavLabelVisibility.HIDDEN
                    } else {
                        settings.navLabelVisibility
                    }
                choice(
                    id = "navLabelVisibility",
                    title = stringResource(Res.string.nav_label_visibility),
                    description = stringResource(Res.string.nav_label_visibility_description),
                    valueLabel = navLabelChoices.first { it.id == effectiveNavLabels.name }.label,
                    choices = navLabelChoices,
                    selectedChoiceId = effectiveNavLabels.name,
                ) {
                    val chosen = NavLabelVisibility.valueOf(it)
                    settings.navLabelVisibility = chosen
                    settings.slimNavBar = chosen == NavLabelVisibility.HIDDEN
                }
                switch(
                    id = "slimNavigation",
                    title = stringResource(Res.string.appearance_slim_bottom_nav),
                    description = stringResource(Res.string.appearance_slim_bottom_nav_description),
                    checked = settings.slimNavBar || settings.navLabelVisibility == NavLabelVisibility.HIDDEN,
                    enabled = !settings.floatingNavBar,
                ) {
                    settings.slimNavBar = it
                    settings.navLabelVisibility = if (it) NavLabelVisibility.HIDDEN else NavLabelVisibility.ALWAYS
                }
                switch(
                    id = "floatingNavigation",
                    title = stringResource(Res.string.appearance_floating_bottom_nav),
                    description = stringResource(Res.string.appearance_floating_bottom_nav_description),
                    checked = settings.floatingNavBar,
                ) { settings.floatingNavBar = it }
                if (host.platform == SettingsPlatform.ANDROID) {
                    switch(
                        id = "floatingTopBar",
                        title = stringResource(Res.string.appearance_floating_top_bar),
                        description = stringResource(Res.string.appearance_floating_top_bar_description),
                        checked = settings.floatingTopBar,
                    ) { settings.floatingTopBar = it }
                }
                if (settings.floatingNavBar || (host.platform == SettingsPlatform.ANDROID && settings.floatingTopBar)) {
                    choice(
                        id = "floatingBarStyle",
                        title = stringResource(Res.string.floating_bar_style),
                        description = stringResource(Res.string.floating_bar_style_description),
                        valueLabel = floatingBarStyleChoices.first { it.id == settings.floatingBarStyle.name }.label,
                        choices = floatingBarStyleChoices,
                        selectedChoiceId = settings.floatingBarStyle.name,
                    ) { settings.floatingBarStyle = FloatingBarStyle.valueOf(it) }
                }
                if (host.platform == SettingsPlatform.ANDROID) {
                    switch(
                        id = "forceBottomNavBar",
                        title = stringResource(Res.string.force_bottom_navbar),
                        checked = settings.forceBottomNavBar,
                        description = stringResource(Res.string.settings_bottom_navigation_summary),
                    ) { settings.forceBottomNavBar = it }
                    switch(
                        id = "voiceSearch",
                        title = stringResource(Res.string.voice_search),
                        description = stringResource(Res.string.voice_search_setting_desc),
                        checked = settings.voiceSearchEnabled,
                    ) { settings.voiceSearchEnabled = it }
                }
            }
        }
        if (host.platform == SettingsPlatform.DESKTOP) {
            group("playerAppearance", stringResource(Res.string.appearance_player)) {
                if (SettingsPageId.PLAYER_STYLE in host.availablePages) {
                    navigation(
                        id = "playerStyle",
                        title = stringResource(Res.string.appearance_player_style),
                        destination = SettingsPageId.PLAYER_STYLE,
                        description = stringResource(Res.string.appearance_player_style_description),
                    )
                }
                if (SettingsPageId.PLAYER_ARTWORK in host.availablePages) {
                    navigation(
                        id = "playerArtwork",
                        title = stringResource(Res.string.artwork),
                        destination = SettingsPageId.PLAYER_ARTWORK,
                        description = stringResource(Res.string.settings_artwork_overview),
                    )
                }
            }
        }
        if (host.platform != SettingsPlatform.DESKTOP) {
            group("gestures", stringResource(Res.string.song_gestures)) {
                // Applies to both the player artwork swipe and the mini player swipe.
                inlineSlider(
                    id = "swipeSensitivity",
                    title = stringResource(Res.string.appearance_mini_player_swipe_sensitivity),
                    valueLabel = "${settings.swipeSensitivity.roundToInt()}${stringResource(Res.string.percent_symbol)}",
                    value = settings.swipeSensitivity,
                    defaultValue = settings.defaultValue(settings::swipeSensitivity),
                    range = 0f..100f,
                    steps = 99,
                    description = stringResource(Res.string.settings_swipe_sensitivity_summary),
                ) { settings.swipeSensitivity = it }
                switch(
                    id = "swipeThumbnail",
                    title = stringResource(Res.string.appearance_enable_swipe_to_change_track),
                    checked = settings.swipeThumbnail,
                ) { settings.swipeThumbnail = it }
                switch(
                    id = "swipeToSong",
                    title = stringResource(Res.string.appearance_swipe_song_gesture),
                    description = stringResource(Res.string.appearance_swipe_song_gesture_description),
                    checked = settings.swipeToSong,
                ) { settings.swipeToSong = it }
                switch(
                    id = "swipeToRemoveSong",
                    title = stringResource(Res.string.appearance_swipe_song_gesture_playlists),
                    description = stringResource(Res.string.appearance_swipe_song_gesture_playlists_description),
                    checked = settings.swipeToRemoveSong,
                ) { settings.swipeToRemoveSong = it }
                switch(
                    id = "swipeToRemoveFromQueue",
                    title = stringResource(Res.string.appearance_swipe_song_gesture_queue),
                    description = stringResource(Res.string.appearance_swipe_song_gesture_queue_description),
                    checked = settings.swipeToRemoveFromQueue,
                ) { settings.swipeToRemoveFromQueue = it }
            }
        }
        group("misc", stringResource(Res.string.appearance_misc)) {
            if (host.platform != SettingsPlatform.DESKTOP) {
                switch(
                    id = "haptics",
                    title = stringResource(Res.string.appearance_enable_haptic_feedback),
                    description = stringResource(Res.string.appearance_enable_haptic_feedback_description),
                    checked = settings.enableHapticFeedback,
                ) { settings.enableHapticFeedback = it }
            }
            action(
                id = "resetAppearance",
                title = stringResource(Res.string.reset_appearance_title),
                description = stringResource(Res.string.reset_appearance_description),
                confirmationMessage = stringResource(Res.string.reset_appearance_confirm),
                onClick = {
                    settings.resetAppearanceSettings()
                    host.onSeedColorSelected(0L)
                },
            )
        }
    }

    if (SettingsPageId.FONTS in host.availablePages && (host.fontPrimaryActions.isNotEmpty() || host.fontDownloadActions.isNotEmpty())) {
        page(
            id = SettingsPageId.FONTS,
            title = stringResource(Res.string.fonts),
            subtitle = stringResource(Res.string.settings_fonts_overview),
            icon = MetrolistIcons.Outlined.Tune,
            tone = SettingsTone.ORANGE,
        ) {
            if (host.fontPrimaryActions.isNotEmpty()) {
                group("fonts", stringResource(Res.string.fonts)) {
                    host.fontPrimaryActions.forEach { item ->
                        action(
                            item.id,
                            item.title,
                            item.description,
                            confirmationMessage = item.confirmationMessage,
                            enabled = item.enabled,
                            onClick = item.onClick,
                        )
                    }
                }
            }
            if (host.fontDownloadActions.isNotEmpty()) {
                group("downloads", stringResource(Res.string.app_font_downloads)) {
                    host.fontDownloadActions.forEach { item ->
                        action(
                            item.id,
                            item.title,
                            item.description,
                            confirmationMessage = item.confirmationMessage,
                            enabled = item.enabled,
                            onClick = item.onClick,
                        )
                    }
                }
            }
        }
    }

    if (SettingsPageId.PLAYER_STYLE in host.availablePages) {
        val thumbnailChoices =
            listOf(
                SettingsChoice(PlayerThumbnailStyle.COMPACT.name, stringResource(Res.string.compact_rounded)),
                SettingsChoice(PlayerThumbnailStyle.FULLSCREEN.name, stringResource(Res.string.full_screen)),
            )
        val selectedThumbnailStyle =
            settings.playerThumbnailStyle.takeIf { style -> thumbnailChoices.any { it.id == style.name } }
                ?: PlayerThumbnailStyle.COMPACT
        val playerTypeChoices =
            listOf(
                SettingsChoice(PlayerType.MODERN.name, stringResource(Res.string.player_type_modern)),
                SettingsChoice(PlayerType.VINTAGE.name, stringResource(Res.string.player_type_vintage)),
                SettingsChoice(PlayerType.CLASSIC.name, stringResource(Res.string.player_type_classic)),
            )
        val selectedPlayerType = settings.playerType
        val playerBackgroundChoices =
            buildList {
                add(SettingsChoice(PlayerBackgroundStyle.BLURRED_ARTWORK.name, stringResource(Res.string.blurred_artwork)))
                add(SettingsChoice(PlayerBackgroundStyle.SOLID.name, stringResource(Res.string.settings_solid)))
                add(SettingsChoice(PlayerBackgroundStyle.GRADIENT.name, stringResource(Res.string.gradient)))
                add(SettingsChoice(PlayerBackgroundStyle.ANIMATED_GRADIENT.name, stringResource(Res.string.animated_gradient)))
                add(SettingsChoice(PlayerBackgroundStyle.LIQUID.name, stringResource(Res.string.liquid)))
            }
        val selectedBackground = settings.playerBackgroundStyle
        val selectedSliderStyle =
            when (settings.sliderStyle) {
                SliderStyle.LINEAR -> SliderStyle.SLIM
                SliderStyle.LINEAR_WAVY -> SliderStyle.WAVY
                else -> settings.sliderStyle
            }
        val sliderChoices = sliderStyleChoices()
        page(
            id = SettingsPageId.PLAYER_STYLE,
            title = stringResource(Res.string.appearance_player_style),
            subtitle = stringResource(Res.string.appearance_player_style_description),
            icon = MetrolistIcons.Outlined.Tune,
            tone = SettingsTone.ROSE,
        ) {
            group("layout", stringResource(Res.string.layout)) {
                if (host.platform != SettingsPlatform.DESKTOP) {
                    switch(
                        id = "showPlayerCollapseButton",
                        title = stringResource(Res.string.show_player_collapse_button),
                        checked = settings.showPlayerCollapseButton,
                    ) { settings.showPlayerCollapseButton = it }
                }
                switch(
                    id = "showPlayerCastButton",
                    title = stringResource(Res.string.show_player_cast_button),
                    checked = settings.showPlayerCastButton,
                    enabled = settings.castEnabled,
                    description = stringResource(Res.string.settings_player_control_summary),
                ) { settings.showPlayerCastButton = it }
                if (host.platform != SettingsPlatform.IOS) videoPlaybackSettings(host)
                switch(
                    id = "showPlayerVideoButton",
                    title = stringResource(Res.string.show_player_video_button),
                    checked = settings.showPlayerVideoButton,
                    enabled = settings.musicVideoPlaybackEnabled,
                    description = stringResource(Res.string.settings_player_control_summary),
                ) { settings.showPlayerVideoButton = it }

                choice(
                    id = "playerThumbnailStyle",
                    title = stringResource(Res.string.player_thumbnail_style),
                    valueLabel = thumbnailChoices.first { it.id == selectedThumbnailStyle.name }.label,
                    choices = thumbnailChoices,
                    selectedChoiceId = selectedThumbnailStyle.name,
                    description = stringResource(Res.string.settings_thumbnail_shape_summary),
                ) { selected ->
                    val style = PlayerThumbnailStyle.valueOf(selected)
                    settings.playerThumbnailStyle = style
                }
                choice(
                    id = "playerType",
                    title = stringResource(Res.string.player_type),
                    description = stringResource(Res.string.settings_player_layout_summary),
                    valueLabel =
                        playerTypeChoices.firstOrNull { it.id == selectedPlayerType.name }?.label ?: playerTypeChoices.first().label,
                    choices = playerTypeChoices,
                    selectedChoiceId = selectedPlayerType.name,
                ) {
                    val type = PlayerType.valueOf(it)
                    settings.playerType = type
                    if (type == PlayerType.CLASSIC) {
                        settings.monochromePlayerControls = true
                    }
                }
                // The desktop player has its own layout.
                if (host.platform != SettingsPlatform.DESKTOP) {
                    switch(
                        id = "playerActionsAtBottom",
                        title = stringResource(Res.string.player_actions_at_bottom),
                        description = stringResource(Res.string.player_actions_at_bottom_description),
                        checked = settings.playerActionsAtBottom,
                        enabled = selectedPlayerType != PlayerType.CLASSIC,
                    ) { settings.playerActionsAtBottom = it }
                }
                if (host.platform != SettingsPlatform.DESKTOP) {
                    switch(
                        id = "immersivePlayer",
                        title = stringResource(Res.string.immersive_player),
                        description = stringResource(Res.string.immersive_player_description),
                        checked = settings.immersivePlayer,
                    ) { settings.immersivePlayer = it }
                }
                if (selectedPlayerType == PlayerType.MODERN) {
                    switch(
                        id = "roundedPlayButton",
                        title = stringResource(Res.string.use_rounded_rect_play_button),
                        checked = settings.useRoundedRectPlayButton,
                    ) { settings.useRoundedRectPlayButton = it }
                }
                switch(
                    id = "monochromePlayerControls",
                    title = stringResource(Res.string.monochrome_player_controls),
                    description = stringResource(Res.string.monochrome_player_controls_description),
                    checked = settings.monochromePlayerControls,
                ) { settings.monochromePlayerControls = it }
                if (host.platform == SettingsPlatform.DESKTOP) {
                    switch(
                        id = "cropAlbumArt",
                        title = stringResource(Res.string.settings_crop_album_art),
                        description = stringResource(Res.string.settings_crop_album_art_description),
                        checked = settings.cropAlbumArt,
                    ) { settings.cropAlbumArt = it }
                    switch(
                        id = "swapPlayerControls",
                        title = stringResource(Res.string.settings_swap_player_controls),
                        description = stringResource(Res.string.settings_swap_player_controls_description),
                        checked = settings.swapPlayerControls,
                    ) { settings.swapPlayerControls = it }
                }
            }
            group("background", stringResource(Res.string.background)) {
                choice(
                    id = "playerBackground",
                    title = stringResource(Res.string.player_background_style),
                    valueLabel = playerBackgroundChoices.first { it.id == selectedBackground.name }.label,
                    choices = playerBackgroundChoices,
                    selectedChoiceId = selectedBackground.name,
                ) { settings.playerBackgroundStyle = PlayerBackgroundStyle.valueOf(it) }
            }
            group("visualEffects", stringResource(Res.string.player_visual_enhancements_group)) {
                switch(
                    id = "playerAmbientGlow",
                    title = stringResource(Res.string.player_ambient_glow),
                    description = stringResource(Res.string.player_ambient_glow_description),
                    checked = settings.playerAmbientGlow,
                    enabled = settings.uiEnhancements,
                ) { settings.playerAmbientGlow = it }
                if (settings.playerAmbientGlow && settings.uiEnhancements) {
                    inlineSlider(
                        id = "playerAmbientGlowIntensity",
                        title = stringResource(Res.string.player_ambient_glow_intensity),
                        description = stringResource(Res.string.player_ambient_glow_intensity_description),
                        valueLabel = "${settings.playerAmbientGlowIntensity.roundToInt()}${stringResource(Res.string.percent_symbol)}",
                        value = settings.playerAmbientGlowIntensity.coerceIn(10f, 90f),
                        defaultValue = settings.defaultValue(settings::playerAmbientGlowIntensity),
                        range = 10f..90f,
                        steps = 15,
                    ) { settings.playerAmbientGlowIntensity = it.roundToInt().toFloat() }
                }
                switch(
                    id = "playerVinylArtwork",
                    title = stringResource(Res.string.player_vinyl_artwork),
                    description = stringResource(Res.string.player_vinyl_artwork_description),
                    checked = settings.playerVinylArtwork,
                    enabled = settings.uiEnhancements,
                ) { settings.playerVinylArtwork = it }
                switch(
                    id = "playerVisualizerBadge",
                    title = stringResource(Res.string.player_visualizer_badge),
                    description = stringResource(Res.string.player_visualizer_badge_description),
                    checked = settings.playerVisualizerBadge,
                    enabled = settings.uiEnhancements,
                ) { settings.playerVisualizerBadge = it }
                switch(
                    id = "playerGlassControlDock",
                    title = stringResource(Res.string.player_glass_control_dock),
                    description = stringResource(Res.string.player_glass_control_dock_description),
                    checked = settings.playerGlassControlDock,
                    enabled = settings.uiEnhancements,
                ) { settings.playerGlassControlDock = it }
            }
            group("progress", stringResource(Res.string.progress_bar)) {
                choice(
                    id = "sliderStyle",
                    title = stringResource(Res.string.slider_style),
                    valueLabel = sliderChoices.firstOrNull { it.id == selectedSliderStyle.name }?.label ?: sliderChoices.first().label,
                    choices = sliderChoices,
                    selectedChoiceId = selectedSliderStyle.name,
                ) { selected ->
                    val newStyle =
                        when (SliderStyle.valueOf(selected)) {
                            SliderStyle.WAVY -> SliderStyle.LINEAR_WAVY
                            SliderStyle.SLIM -> SliderStyle.LINEAR
                            else -> SliderStyle.valueOf(selected)
                        }
                    settings.sliderStyle = newStyle
                }
                inlineSlider(
                    id = "sliderThickness",
                    enabled = !selectedSliderStyle.isStock && selectedSliderStyle != SliderStyle.METRO,
                    title = stringResource(Res.string.slider_track_thickness),
                    valueLabel = settings.sliderTrackThicknessDp.roundToInt().toString(),
                    value = settings.sliderTrackThicknessDp.coerceIn(2f, 10f),
                    defaultValue = settings.defaultValue(settings::sliderTrackThicknessDp),
                    range = 2f..10f,
                    steps = 7,
                ) { settings.sliderTrackThicknessDp = it.roundToInt().toFloat() }
                if (settings.metroEasterEggUnlocked) {
                    switch(
                        id = "metroEasterEgg",
                        title = stringResource(Res.string.metro_easter_egg_title),
                        description = stringResource(Res.string.metro_easter_egg_description),
                        checked = selectedSliderStyle == SliderStyle.METRO,
                    ) { enabled ->
                        settings.sliderStyle = if (enabled) SliderStyle.METRO else SliderStyle.DEFAULT
                    }
                }
            }
        }
    }

    if (SettingsPageId.PLAYER_ARTWORK in host.availablePages) {
        val resolutionChoices =
            AnimatedCoverResolution.entries.map { resolution ->
                SettingsChoice(
                    resolution.name,
                    stringResource(
                        when (resolution) {
                            AnimatedCoverResolution.LOW_360 -> Res.string.animated_cover_resolution_low
                            AnimatedCoverResolution.MEDIUM_720 -> Res.string.animated_cover_resolution_medium
                            AnimatedCoverResolution.HIGH_1080 -> Res.string.animated_cover_resolution_high
                            AnimatedCoverResolution.ORIGINAL -> Res.string.animated_cover_resolution_original
                        },
                    ),
                )
            }
        page(
            id = SettingsPageId.PLAYER_ARTWORK,
            title = stringResource(Res.string.artwork),
            subtitle = stringResource(Res.string.settings_artwork_overview),
            icon = MetrolistIcons.Outlined.Palette,
            tone = SettingsTone.ROSE,
        ) {
            val isAndroid = host.platform == SettingsPlatform.ANDROID
            val canvasEnabled = settings.isCanvasEnabled
            group("animatedCovers", stringResource(Res.string.settings_playback)) {
                if (isAndroid) {
                    switch(
                        id = "playerCanvasEnabled",
                        title = stringResource(Res.string.canvas),
                        description = stringResource(Res.string.player_canvas_desc),
                        checked = settings.playerCanvasEnabled,
                    ) { settings.playerCanvasEnabled = it }
                }
                switch(
                    id = "animatedCovers",
                    title = stringResource(Res.string.enable_animated_covers),
                    description = stringResource(Res.string.enable_animated_covers_desc),
                    checked = settings.enableAnimatedCovers,
                ) { settings.enableAnimatedCovers = it }
                if (host.platform != SettingsPlatform.DESKTOP) {
                    switch(
                        id = "disableAnimatedArtworkOnMobileData",
                        title = stringResource(Res.string.disable_animated_artwork_on_mobile_data),
                        description = stringResource(Res.string.disable_animated_artwork_on_mobile_data_desc),
                        checked = settings.disableAnimatedArtworkOnMobileData,
                    ) { settings.disableAnimatedArtworkOnMobileData = it }
                }
                choice(
                    id = "animatedCoverResolution",
                    title = stringResource(Res.string.animated_cover_resolution),
                    description = stringResource(Res.string.animated_cover_resolution_desc),
                    valueLabel = resolutionChoices.first { it.id == settings.animatedCoverResolution.name }.label,
                    choices = resolutionChoices,
                    selectedChoiceId = settings.animatedCoverResolution.name,
                    enabled = settings.enableAnimatedCovers,
                ) { settings.animatedCoverResolution = AnimatedCoverResolution.valueOf(it) }
            }
            group(
                "sources",
                stringResource(Res.string.artwork_sources),
                stringResource(Res.string.canvas_content_order_desc),
                enabled = canvasEnabled || settings.enableAnimatedCovers,
            ) {
                custom(
                    id = "canvasContentOrder",
                    title = stringResource(Res.string.canvas_content_order),
                ) {
                    CanvasContentOrderSetting(host.platform, canvasEnabled, settings.enableAnimatedCovers)
                }
            }
            if (host.platform != SettingsPlatform.IOS) {
                group("artistArtwork", stringResource(Res.string.settings_artist_sources)) {
                    switch(
                        id = "appleMusicArtistImages",
                        title = stringResource(Res.string.apple_music_artist_images_title),
                        description = stringResource(Res.string.apple_music_artist_images_description),
                        checked = settings.enableAppleMusicArtistImages,
                    ) { settings.enableAppleMusicArtistImages = it }
                    switch(
                        id = "appleMusicArtistVideos",
                        title = stringResource(Res.string.apple_music_artist_videos_title),
                        description = stringResource(Res.string.apple_music_artist_videos_description),
                        checked = settings.enableAppleMusicArtistVideos,
                    ) { settings.enableAppleMusicArtistVideos = it }
                    choice(
                        id = "appleMusicArtistVideoResolution",
                        title = stringResource(Res.string.apple_music_artist_video_quality_title),
                        description = stringResource(Res.string.apple_music_artist_video_quality_description),
                        valueLabel = resolutionChoices.first { it.id == settings.appleMusicArtistVideoResolution.name }.label,
                        choices = resolutionChoices,
                        selectedChoiceId = settings.appleMusicArtistVideoResolution.name,
                    ) { settings.appleMusicArtistVideoResolution = AnimatedCoverResolution.valueOf(it) }
                }
            }
            if (host.platform == SettingsPlatform.ANDROID) {
                group(
                    "youtubeCanvas",
                    stringResource(Res.string.youtube_video_canvas),
                    enabled = settings.isCanvasEnabled && settings.musicVideoPlaybackEnabled,
                ) {
                    val canvasQualityChoices =
                        MusicVideoQuality.entries.map { quality ->
                            SettingsChoice(
                                quality.name,
                                if (quality == MusicVideoQuality.AUTO) {
                                    stringResource(Res.string.music_video_quality_auto)
                                } else {
                                    stringResource(Res.string.music_video_quality_resolution, quality.name.drop(1))
                                },
                            )
                        }
                    choice(
                        id = "youtubeCanvasQuality",
                        title = stringResource(Res.string.youtube_canvas_quality),
                        description = stringResource(Res.string.youtube_canvas_quality_desc),
                        valueLabel = canvasQualityChoices.first { it.id == settings.youtubeCanvasQuality.name }.label,
                        choices = canvasQualityChoices,
                        selectedChoiceId = settings.youtubeCanvasQuality.name,
                    ) { settings.youtubeCanvasQuality = MusicVideoQuality.valueOf(it) }
                }
            }
        }
    }

    if (SettingsPageId.MINI_PLAYER_STYLE in host.availablePages) {
        val miniPlayerTypeChoices =
            listOf(
                SettingsChoice(MiniPlayerType.EXPRESSIVE.name, stringResource(Res.string.player_type_expressive)),
                SettingsChoice(MiniPlayerType.MODERN.name, stringResource(Res.string.player_type_modern)),
                SettingsChoice(MiniPlayerType.VINTAGE.name, stringResource(Res.string.player_type_vintage)),
            )
        val expressiveToneChoices =
            listOf(
                SettingsChoice(
                    ExpressiveMiniPlayerTone.PRIMARY_CONTAINER.name,
                    stringResource(Res.string.mini_player_tone_primary),
                ),
                SettingsChoice(
                    ExpressiveMiniPlayerTone.SECONDARY_CONTAINER.name,
                    stringResource(Res.string.mini_player_tone_secondary),
                ),
                SettingsChoice(
                    ExpressiveMiniPlayerTone.SURFACE_GLASS.name,
                    stringResource(Res.string.mini_player_tone_glass),
                ),
                SettingsChoice(
                    ExpressiveMiniPlayerTone.PURE_SURFACE.name,
                    stringResource(Res.string.mini_player_tone_surface),
                ),
            )
        val miniPlayerBackgroundChoices =
            listOf(
                SettingsChoice("DEFAULT", stringResource(Res.string.themed)),
                SettingsChoice("BLURRED_ARTWORK", stringResource(Res.string.blurred_artwork)),
                SettingsChoice("GRADIENT", stringResource(Res.string.gradient)),
                SettingsChoice("SOLID_BLACK", stringResource(Res.string.solid_black)),
            )
        val selectedMiniPlayerBackground =
            settings.miniPlayerBackgroundStyle.takeIf { selected -> miniPlayerBackgroundChoices.any { it.id == selected } } ?: "DEFAULT"
        page(
            id = SettingsPageId.MINI_PLAYER_STYLE,
            title = stringResource(Res.string.appearance_mini_player),
            subtitle = stringResource(Res.string.settings_mini_player_overview),
            icon = MetrolistIcons.Outlined.PlayArrow,
            tone = SettingsTone.ROSE,
        ) {
            group("style", stringResource(Res.string.appearance_style)) {
                choice(
                    id = "miniPlayerType",
                    title = stringResource(Res.string.appearance_mini_player_type),
                    description = stringResource(Res.string.settings_player_layout_summary),
                    valueLabel = miniPlayerTypeChoices.first { it.id == settings.miniPlayerType.name }.label,
                    choices = miniPlayerTypeChoices,
                    selectedChoiceId = settings.miniPlayerType.name,
                ) { settings.miniPlayerType = MiniPlayerType.valueOf(it) }
                if (settings.miniPlayerType == MiniPlayerType.EXPRESSIVE) {
                    choice(
                        id = "expressiveMiniPlayerTone",
                        title = stringResource(Res.string.mini_player_tone_title),
                        description = stringResource(Res.string.mini_player_tone_description),
                        valueLabel = expressiveToneChoices.first { it.id == settings.expressiveMiniPlayerTone.name }.label,
                        choices = expressiveToneChoices,
                        selectedChoiceId = settings.expressiveMiniPlayerTone.name,
                    ) { settings.expressiveMiniPlayerTone = ExpressiveMiniPlayerTone.valueOf(it) }
                } else {
                    choice(
                        id = "miniPlayerBackground",
                        title = stringResource(Res.string.player_background_style),
                        valueLabel = miniPlayerBackgroundChoices.first { it.id == selectedMiniPlayerBackground }.label,
                        choices = miniPlayerBackgroundChoices,
                        selectedChoiceId = selectedMiniPlayerBackground,
                    ) { settings.miniPlayerBackgroundStyle = it }
                }
            }
            if (settings.miniPlayerType == MiniPlayerType.EXPRESSIVE) {
                group("expressiveControls", stringResource(Res.string.menu_controls)) {
                    switch(
                        id = "miniPlayerVinylArtwork",
                        title = stringResource(Res.string.player_vinyl_artwork),
                        description = stringResource(Res.string.player_vinyl_artwork_description),
                        checked = settings.playerVinylArtwork,
                        enabled = settings.uiEnhancements,
                    ) { settings.playerVinylArtwork = it }
                    switch(
                        id = "miniPlayerVisualizerBadge",
                        title = stringResource(Res.string.player_visualizer_badge),
                        description = stringResource(Res.string.player_visualizer_badge_description),
                        checked = settings.playerVisualizerBadge,
                        enabled = settings.uiEnhancements,
                    ) { settings.playerVisualizerBadge = it }
                    switch(
                        id = "expressiveMiniPlayerCookieArtwork",
                        title = stringResource(Res.string.mini_player_cookie_artwork),
                        checked = settings.expressiveMiniPlayerCookieArtwork,
                        enabled = !settings.playerVinylArtwork,
                    ) { settings.expressiveMiniPlayerCookieArtwork = it }
                    if (settings.expressiveMiniPlayerCookieArtwork) {
                        switch(
                            id = "expressiveMiniPlayerShapeMotion",
                            title = stringResource(Res.string.mini_player_shape_motion),
                            checked = settings.expressiveMiniPlayerShapeMotion,
                        ) { settings.expressiveMiniPlayerShapeMotion = it }
                    }
                    switch(
                        id = "showExpressiveMiniPlayerProgress",
                        title = stringResource(Res.string.mini_player_progress_overlay),
                        checked = settings.showExpressiveMiniPlayerProgress,
                        description = stringResource(Res.string.settings_mini_player_progress_summary),
                    ) { settings.showExpressiveMiniPlayerProgress = it }
                    switch(
                        id = "expressiveMiniPlayerArtworkPlayback",
                        title = stringResource(Res.string.mini_player_artwork_playback),
                        checked = settings.expressiveMiniPlayerArtworkPlayback,
                    ) { settings.expressiveMiniPlayerArtworkPlayback = it }
                    switch(
                        id = "showExpressiveMiniPlayerPreviousButton",
                        title = stringResource(Res.string.previous),
                        checked = settings.showExpressiveMiniPlayerPreviousButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerPreviousButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerPlayPauseButton",
                        title = stringResource(Res.string.mini_player_play_pause_button),
                        checked = settings.showExpressiveMiniPlayerPlayPauseButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerPlayPauseButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerNextButton",
                        title = stringResource(Res.string.next),
                        checked = settings.showExpressiveMiniPlayerNextButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerNextButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerPlaylistButton",
                        title = stringResource(Res.string.add_to_playlist),
                        checked = settings.showExpressiveMiniPlayerPlaylistButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerPlaylistButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerSubscribeButton",
                        title = stringResource(Res.string.subscribe),
                        checked = settings.showExpressiveMiniPlayerSubscribeButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerSubscribeButton = it }
                    switch(
                        id = "showExpressiveMiniPlayerLikeButton",
                        title = stringResource(Res.string.action_like),
                        checked = settings.showExpressiveMiniPlayerLikeButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showExpressiveMiniPlayerLikeButton = it }
                }
            }
            if (settings.miniPlayerType == MiniPlayerType.MODERN) {
                group("controls", stringResource(Res.string.menu_controls)) {
                    switch(
                        id = "showMiniPlayerPlaylistButton",
                        title = stringResource(Res.string.add_to_playlist),
                        checked = settings.showMiniPlayerPlaylistButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showMiniPlayerPlaylistButton = it }
                    switch(
                        id = "showMiniPlayerLikeButton",
                        title = stringResource(Res.string.action_like),
                        checked = settings.showMiniPlayerLikeButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showMiniPlayerLikeButton = it }
                    switch(
                        id = "showMiniPlayerSubscribeButton",
                        title = stringResource(Res.string.subscribe),
                        checked = settings.showMiniPlayerSubscribeButton,
                        description = stringResource(Res.string.settings_mini_player_control_summary),
                    ) { settings.showMiniPlayerSubscribeButton = it }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupRegistryBuilder.videoPlaybackSettings(host: SharedSettingsHost) {
    val settings = Settings.shared
    val musicVideoQualityChoices =
        MusicVideoQuality.entries.map { quality ->
            SettingsChoice(
                quality.name,
                if (quality == MusicVideoQuality.AUTO) {
                    stringResource(Res.string.music_video_quality_auto)
                } else {
                    stringResource(Res.string.music_video_quality_resolution, quality.name.drop(1))
                },
            )
        }
    switch(
        id = "musicVideoPlaybackEnabled",
        title = stringResource(Res.string.play_music_videos),
        description = stringResource(Res.string.play_music_videos_description),
        checked = settings.musicVideoPlaybackEnabled,
    ) { enabled ->
        settings.musicVideoPlaybackEnabled = enabled
        host.onSettingChanged(SettingsChangeEffect.VIDEO_PLAYBACK, enabled)
    }
    choice(
        id = "musicVideoQuality",
        title = stringResource(Res.string.music_video_quality),
        description = stringResource(Res.string.music_video_quality_desc),
        valueLabel = musicVideoQualityChoices.firstOrNull { it.id == settings.musicVideoQuality.name }?.label,
        choices = musicVideoQualityChoices,
        selectedChoiceId = settings.musicVideoQuality.name,
        enabled = settings.musicVideoPlaybackEnabled,
    ) { choiceId ->
        runCatching { MusicVideoQuality.valueOf(choiceId) }.getOrNull()?.let {
            settings.musicVideoQuality = it
        }
    }
}
