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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.byValue
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.metrolist.shared.api.artwork.CanvasContentSource
import com.metrolist.shared.api.artwork.isEnabled
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.model.LyricsProvider
import com.metrolist.shared.settings.ArtistArtworkStyle
import com.metrolist.shared.settings.CornerStyle
import com.metrolist.shared.settings.CurrentSongHighlightStyle
import com.metrolist.shared.settings.DensityScale
import com.metrolist.shared.settings.ExpressiveMiniPlayerTone
import com.metrolist.shared.settings.FloatingBarStyle
import com.metrolist.shared.settings.GridItemSize
import com.metrolist.shared.settings.HomeHeroStyle
import com.metrolist.shared.settings.IconStyle
import com.metrolist.shared.settings.MotionStyle
import com.metrolist.shared.settings.NavLabelVisibility
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SignatureTheme
import com.metrolist.shared.settings.SliderStyle
import com.metrolist.shared.settings.SurfaceCardStyle
import com.metrolist.shared.settings.ThemeContrastLevel
import com.metrolist.shared.settings.ThemeMode
import com.metrolist.shared.settings.ThemePaletteStyle
import com.metrolist.shared.settings.TypographyScale
import com.metrolist.shared.ui.components.ExpressiveSwitch
import com.metrolist.shared.ui.components.ReorderMenu
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.components.singleLineMarquee
import com.metrolist.shared.ui.components.sliders.PlaybackProgressSlider
import com.metrolist.shared.ui.haptics.HapticEvent
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.lyricsProviderName
import com.metrolist.shared.ui.theme.SignatureThemeCatalog
import com.metrolist.shared.ui.theme.parseThemeSeedColor
import com.metrolist.shared.ui.theme.themeColorScheme
import org.jetbrains.compose.resources.stringResource
import sh.calvin.reorderable.ReorderableColumn
import kotlin.math.roundToInt

@Composable
fun settingsPageSubtitle(
    summary: String,
    status: String?,
): String = if (status.isNullOrBlank()) summary else stringResource(Res.string.settings_page_status_summary, summary, status)

@Composable
internal fun CanvasContentOrderSetting(
    platform: SettingsPlatform,
    canvasEnabled: Boolean,
    animatedCoversEnabled: Boolean,
) {
    val settings = Settings.shared
    val contentOrder = CanvasContentSource.parseOrder(settings.canvasContentOrder)
    val availableSources =
        contentOrder.filter {
            when (platform) {
                SettingsPlatform.ANDROID -> true
                SettingsPlatform.DESKTOP -> it != CanvasContentSource.YOUTUBE_MUSIC_VIDEO
                SettingsPlatform.IOS -> it == CanvasContentSource.APPLE_MUSIC
            }
        }
    val enabledSources = CanvasContentSource.parseEnabled(settings.canvasEnabledSources)

    fun move(
        source: CanvasContentSource,
        other: CanvasContentSource,
    ) {
        val updated = contentOrder.toMutableList()
        val sourceIndex = updated.indexOf(source)
        val otherIndex = updated.indexOf(other)
        updated[sourceIndex] = other
        updated[otherIndex] = source
        settings.canvasContentOrder = CanvasContentSource.serialize(updated)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        availableSources.forEachIndexed { index, source ->
            val label = canvasContentSourceLabel(source)
            val sourceEnabled =
                source.isEnabled(canvasEnabled, animatedCoversEnabled) &&
                    (source != CanvasContentSource.YOUTUBE_MUSIC_VIDEO || settings.musicVideoPlaybackEnabled)
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (sourceEnabled) 1f else 0.38f),
                    )
                }
                IconButton(
                    onClick = {
                        move(source, availableSources[index - 1])
                    },
                    enabled = sourceEnabled && index > 0,
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(MetrolistIcons.Outlined.KeyboardArrowUp, stringResource(Res.string.move_up))
                }
                IconButton(
                    onClick = {
                        move(source, availableSources[index + 1])
                    },
                    enabled = sourceEnabled && index < availableSources.lastIndex,
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(MetrolistIcons.Outlined.KeyboardArrowDown, stringResource(Res.string.move_down))
                }
                ExpressiveSwitch(
                    checked = source in enabledSources,
                    enabled = sourceEnabled,
                    modifier = Modifier.semantics { contentDescription = label },
                    onCheckedChange = { enabled ->
                        val updated = if (enabled) enabledSources + source else enabledSources - source
                        settings.canvasEnabledSources =
                            if (updated.isEmpty()) "NONE" else contentOrder.filter { it in updated }.joinToString(",") { it.name }
                    },
                )
            }
            if (index < availableSources.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    }
}

@Composable
private fun canvasContentSourceLabel(source: CanvasContentSource): String =
    when (source) {
        CanvasContentSource.SPOTIFY_CANVAS -> stringResource(Res.string.canvas_source_spotify)
        CanvasContentSource.YOUTUBE_MUSIC_VIDEO -> stringResource(Res.string.canvas_source_youtube_music_video)
        CanvasContentSource.APPLE_MUSIC -> stringResource(Res.string.canvas_source_apple_music)
    }

@Composable
internal fun LyricsProviderOrderSetting() {
    val settings = Settings.shared
    val haptics = rememberMetrolistHaptics()
    val providerOrder = settings.orderedLyricsProviders
    val enabledProviders = settings.enabledLyricsProviders

    fun move(
        from: Int,
        to: Int,
        feedback: Boolean = true,
    ) {
        if (from == to) return
        if (feedback) haptics.perform(HapticEvent.DRAG_SNAP)
        settings.lyricsProviderOrder = providerOrder.toMutableList().apply { add(to, removeAt(from)) }.joinToString(",") { it.name }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(stringResource(Res.string.lyrics_provider_user), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(Res.string.lyrics_provider_user_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ReorderableColumn(
            list = providerOrder,
            onSettle = { from, to -> move(from, to, feedback = false) },
            onMove = { haptics.perform(HapticEvent.DRAG_SNAP) },
            modifier = Modifier.fillMaxWidth(),
        ) { index, provider, _ ->
            key(provider) {
                val label = lyricsProviderName(provider)
                ReorderableItem {
                    Column(Modifier.background(MaterialTheme.colorScheme.settingsRowContainerColor())) {
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ReorderMenu(
                                onMoveUp = if (index > 0) ({ move(index, index - 1) }) else null,
                                onMoveDown = if (index < providerOrder.lastIndex) ({ move(index, index + 1) }) else null,
                                onMoveToTop = if (index > 0) ({ move(index, 0) }) else null,
                                onMoveToBottom = if (index < providerOrder.lastIndex) ({ move(index, providerOrder.lastIndex) }) else null,
                                dragHandleModifier = Modifier.draggableHandle(onDragStarted = { haptics.perform(HapticEvent.DRAG_START) }),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(label, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    lyricsProviderDescription(provider),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            ExpressiveSwitch(
                                checked = provider in enabledProviders,
                                modifier = Modifier.semantics { contentDescription = label },
                                onCheckedChange = { settings.setLyricsProviderEnabled(provider, it) },
                            )
                        }
                        if (index < providerOrder.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun lyricsProviderDescription(provider: LyricsProvider): String =
    stringResource(
        when (provider) {
            LyricsProvider.LYPRIO -> Res.string.lyrics_provider_lyrics_plus_description
            LyricsProvider.BETTERLYRICS -> Res.string.lyrics_provider_better_lyrics_description
            LyricsProvider.LRCRED -> Res.string.lyrics_provider_lrcred_description
            LyricsProvider.UNISON -> Res.string.lyrics_provider_unison_description
            LyricsProvider.LIMUSIC -> Res.string.lyrics_provider_limusic_description
            LyricsProvider.LRCLIB -> Res.string.lyrics_provider_lrclib_description
            LyricsProvider.KUGOU -> Res.string.lyrics_provider_kugou_description
            LyricsProvider.PAXSENIX -> Res.string.lyrics_provider_paxsenix_description
            LyricsProvider.YOUTUBESUBTITLE -> Res.string.lyrics_provider_youtube_captions_description
            LyricsProvider.YOUTUBE -> Res.string.lyrics_provider_youtube_music_description
            LyricsProvider.SIMPMUSIC -> Res.string.lyrics_provider_simpmusic_description
            else -> Res.string.lyrics_provider_unknown_description
        },
    )

@Composable
internal fun lyricsAiProviderLabel(provider: String): String =
    when (provider) {
        "OpenRouter" -> stringResource(Res.string.brand_openrouter)
        "OpenAI" -> stringResource(Res.string.brand_openai)
        "OpenAI-compatible" -> stringResource(Res.string.ai_provider_compatible, stringResource(Res.string.brand_openai))
        "Anthropic" -> stringResource(Res.string.brand_anthropic)
        "Anthropic-compatible" -> stringResource(Res.string.ai_provider_compatible, stringResource(Res.string.brand_anthropic))
        "Gemini" -> stringResource(Res.string.brand_gemini)
        "Gemini-compatible" -> stringResource(Res.string.ai_provider_compatible, stringResource(Res.string.brand_gemini))
        "Perplexity" -> stringResource(Res.string.brand_perplexity)
        "Mistral" -> stringResource(Res.string.brand_mistral)
        "XAi" -> stringResource(Res.string.brand_xai)
        "OpenCodeZen" -> stringResource(Res.string.brand_opencode_zen)
        "OpenCodeGo" -> stringResource(Res.string.brand_opencode_go)
        "Kilo" -> stringResource(Res.string.ai_provider_keyless, stringResource(Res.string.brand_kilo))
        "Groq" -> stringResource(Res.string.brand_groq)
        "DeepSeek" -> stringResource(Res.string.brand_deepseek)
        "Inception" -> stringResource(Res.string.brand_inception)
        "DeepL" -> stringResource(Res.string.brand_deepl)
        "DeepL (keyless)" -> stringResource(Res.string.ai_provider_keyless, stringResource(Res.string.brand_deepl))
        "Google Translate" -> stringResource(Res.string.brand_google_translate)
        "Custom" -> stringResource(Res.string.ai_provider_compatible, stringResource(Res.string.brand_openai))
        else -> provider
    }

internal fun parseRomanizationLanguages(value: String): Map<String, Boolean> =
    value
        .split(',')
        .mapNotNull { part ->
            val pieces = part.split(':', limit = 2)
            val language = pieces.firstOrNull()?.trim()?.takeIf(String::isNotBlank) ?: return@mapNotNull null
            language to (pieces.getOrNull(1)?.toBooleanStrictOrNull() ?: true)
        }.toMap(LinkedHashMap())

@Composable
internal fun romanizationLanguageLabel(language: String): String =
    when (language) {
        "Japanese" -> stringResource(Res.string.language_japanese)
        "Korean" -> stringResource(Res.string.language_korean)
        "Chinese" -> stringResource(Res.string.language_chinese)
        "Arabic" -> stringResource(Res.string.language_arabic)
        "Hindi" -> stringResource(Res.string.language_hindi)
        "Punjabi" -> stringResource(Res.string.language_punjabi)
        "Thai" -> stringResource(Res.string.language_thai)
        "Russian" -> stringResource(Res.string.language_russian)
        "Ukrainian" -> stringResource(Res.string.language_ukrainian)
        "Serbian" -> stringResource(Res.string.language_serbian)
        "Bulgarian" -> stringResource(Res.string.language_bulgarian)
        "Belarusian" -> stringResource(Res.string.language_belarusian)
        "Kyrgyz" -> stringResource(Res.string.language_kyrgyz)
        "Macedonian" -> stringResource(Res.string.language_macedonian)
        else -> language
    }

@Composable
internal fun ThemeModePreview(
    mode: ThemeMode,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(8.dp)
    val light = Color(0xFFF4F1EC)
    val dark = Color(0xFF292725)
    Row(modifier.width(72.dp).height(32.dp).clip(shape)) {
        when (mode) {
            ThemeMode.AUTO -> {
                Box(Modifier.weight(1f).fillMaxHeight().background(light))
                Box(Modifier.weight(1f).fillMaxHeight().background(dark))
            }

            ThemeMode.LIGHT -> {
                Box(Modifier.fillMaxSize().background(light))
            }

            ThemeMode.DARK -> {
                Box(Modifier.fillMaxSize().background(dark))
            }

            ThemeMode.PURE_BLACK -> {
                Box(Modifier.fillMaxSize().background(Color.Black))
            }
        }
    }
}

@Composable
internal fun sliderStyleChoices(): List<SettingsChoice> =
    buildList {
        add(
            SettingsChoice(
                SliderStyle.DEFAULT.name,
                stringResource(Res.string.slider_standard),
                preview = { SliderStylePreview(SliderStyle.DEFAULT) },
            ),
        )
        add(
            SettingsChoice(
                SliderStyle.DEFAULT_BUFFERED.name,
                stringResource(Res.string.slider_standard_buffered),
                preview = { SliderStylePreview(SliderStyle.DEFAULT_BUFFERED, bufferedFraction = 0.85f) },
            ),
        )
        add(
            SettingsChoice(
                SliderStyle.WAVY.name,
                stringResource(Res.string.wavy),
                preview = { SliderStylePreview(SliderStyle.WAVY) },
            ),
        )
        add(
            SettingsChoice(
                SliderStyle.SLIM.name,
                stringResource(Res.string.slim),
                preview = { SliderStylePreview(SliderStyle.SLIM) },
            ),
        )
        add(
            SettingsChoice(
                SliderStyle.SQUIGGLY.name,
                stringResource(Res.string.squiggly),
                preview = { SliderStylePreview(SliderStyle.SQUIGGLY) },
            ),
        )
        if (Settings.shared.metroEasterEggUnlocked || Settings.shared.sliderStyle == SliderStyle.METRO) {
            add(
                SettingsChoice(
                    SliderStyle.METRO.name,
                    stringResource(Res.string.metro_easter_egg_title),
                    preview = { SliderStylePreview(SliderStyle.METRO) },
                ),
            )
        }
    }

@Composable
internal fun SliderStylePreview(
    style: SliderStyle,
    modifier: Modifier = Modifier.width(72.dp),
    trackThicknessDp: Float = Settings.shared.sliderTrackThicknessDp,
    bufferedFraction: Float = 0f,
) {
    val defaultColors = SliderDefaults.colors()
    val colors =
        SliderDefaults.colors(
            disabledThumbColor = defaultColors.thumbColor,
            disabledActiveTrackColor = defaultColors.activeTrackColor,
            disabledActiveTickColor = defaultColors.activeTickColor,
            disabledInactiveTrackColor = defaultColors.inactiveTrackColor,
            disabledInactiveTickColor = defaultColors.inactiveTickColor,
        )
    PlaybackProgressSlider(
        value = 0.6f,
        onValueChange = {},
        onValueChangeFinished = {},
        modifier = modifier.clearAndSetSemantics {},
        style = style,
        colors = colors,
        isPlaying = true,
        bufferedFraction = bufferedFraction,
        trackThicknessDp = trackThicknessDp,
        enabled = false,
    )
}

@Composable
internal fun ThemeSeedColorSetting(
    title: String,
    description: String,
    selectedValue: Long,
    onColorSelected: (Long) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val selectedColor = parseThemeSeedColor(selectedValue)
    val hex = remember { TextFieldState(selectedColor.toHexRgb()) }
    val latestSelectedColor by rememberUpdatedState(selectedColor)
    val latestOnColorSelected by rememberUpdatedState(onColorSelected)
    LaunchedEffect(selectedValue) {
        val selectedHex = selectedColor.toHexRgb()
        if (hex.text.toString() != selectedHex) hex.setTextAndPlaceCursorAtEnd(selectedHex)
    }
    LaunchedEffect(hex) {
        snapshotFlow { hex.text.toString() }.collect { text ->
            val rgb = text.toLongOrNull(16)?.takeIf { text.length == 6 } ?: return@collect
            val color = Color(color = 0xFF000000L or rgb)
            if (color != latestSelectedColor) latestOnColorSelected(color.value.toLong())
        }
    }
    val presets =
        remember {
            listOf(
                Color(0xFF5B63F6) to Res.string.theme_color_indigo,
                Color(0xFF6750A4) to Res.string.theme_color_purple,
                Color(0xFF1E6CEB) to Res.string.theme_color_blue,
                Color(0xFF006A6A) to Res.string.theme_color_teal,
                Color(0xFF00838F) to Res.string.theme_color_cyan,
                Color(0xFF386A20) to Res.string.theme_color_green,
                Color(0xFF2E7D32) to Res.string.theme_color_emerald,
                Color(0xFF765A00) to Res.string.theme_color_gold,
                Color(0xFFE65100) to Res.string.theme_color_amber,
                Color(0xFF8C4A60) to Res.string.theme_color_rose,
                Color(0xFF9C4146) to Res.string.theme_color_red,
                Color(0xFF455A64) to Res.string.theme_color_slate,
            )
        }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
        val paletteStyle = Settings.shared.themePaletteStyle
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            presets.forEach { (color, labelResource) ->
                val label = stringResource(labelResource)
                val isSelected = color.toHexRgb() == selectedColor.toHexRgb()
                val scheme = remember(color, isDark, paletteStyle) { themeColorScheme(color, isDark, paletteStyle) }
                Surface(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .semantics {
                                contentDescription = label
                                selected = isSelected
                            }.border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape,
                            ),
                    shape = CircleShape,
                    color = scheme.surfaceContainerHighest,
                    onClick = {
                        hex.setTextAndPlaceCursorAtEnd(color.toHexRgb())
                        onColorSelected(color.value.toLong())
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    },
                ) {
                    Canvas(Modifier.fillMaxSize().padding(if (isSelected) 6.dp else 4.dp)) {
                        drawArc(scheme.primary, 180f, 180f, useCenter = true)
                        drawArc(scheme.secondary, 90f, 90f, useCenter = true)
                        drawArc(scheme.tertiary, 0f, 90f, useCenter = true)
                    }
                }
            }
        }
        val hexText = hex.text.toString()
        val isFullValidHex = hexText.length == 6 && hexText.toLongOrNull(16) != null

        OutlinedTextField(
            state = hex,
            inputTransformation =
                InputTransformation.byValue { _, proposed ->
                    proposed
                        .toString()
                        .filter { character -> character in '0'..'9' || character.lowercaseChar() in 'a'..'f' }
                        .take(6)
                        .uppercase()
                },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(Res.string.settings_color_hex)) },
            prefix = { Text("#") },
            trailingIcon = {
                if (isFullValidHex) {
                    IconButton(
                        onClick = {
                            hex.text.toString().toLongOrNull(16)?.let { rgb ->
                                val color = Color(color = 0xFF000000L or rgb)
                                onColorSelected(color.value.toLong())
                            }
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Filled.Check,
                            contentDescription = stringResource(Res.string.done),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onKeyboardAction = {
                val text = hex.text.toString()
                text.toLongOrNull(16)?.takeIf { text.length == 6 }?.let { rgb ->
                    val color = Color(color = 0xFF000000L or rgb)
                    onColorSelected(color.value.toLong())
                }
                focusManager.clearFocus()
                keyboardController?.hide()
            },
        )
    }
}

private fun Color.toHexRgb(): String {
    if (red.isNaN() || green.isNaN() || blue.isNaN()) return "000000"
    val redComponent = (red.coerceIn(0f, 1f) * 255).roundToInt().toString(16).padStart(2, '0')
    val greenComponent = (green.coerceIn(0f, 1f) * 255).roundToInt().toString(16).padStart(2, '0')
    val blueComponent = (blue.coerceIn(0f, 1f) * 255).roundToInt().toString(16).padStart(2, '0')
    return "$redComponent$greenComponent$blueComponent".uppercase()
}

internal enum class AppearancePresetId {
    EXPRESSIVE_M3,
    FROSTED_GLASS,
    CLASSIC_MATERIAL,
    SLEEK_MINIMAL,
    EDITORIAL_VINYL,
    AMOLED_HIGH_CONTRAST,
    COMPACT_DENSE,
}

internal fun Settings.matchesAppearancePreset(preset: AppearancePresetId): Boolean =
    when (preset) {
        AppearancePresetId.EXPRESSIVE_M3 -> {
            uiEnhancements &&
                cornerStyle == CornerStyle.EXPRESSIVE &&
                surfaceCardStyle == SurfaceCardStyle.EXPRESSIVE &&
                iconStyle == IconStyle.EXPRESSIVE &&
                artistArtworkStyle == ArtistArtworkStyle.EXPRESSIVE_POLYGONS &&
                currentSongHighlightStyle == CurrentSongHighlightStyle.EXPRESSIVE_PILL &&
                motionStyle == MotionStyle.EXPRESSIVE &&
                spinningNowPlayingArtwork &&
                !playerVinylArtwork
        }

        AppearancePresetId.FROSTED_GLASS -> {
            uiEnhancements &&
                cornerStyle == CornerStyle.SQUIRCLE &&
                surfaceCardStyle == SurfaceCardStyle.GLASS &&
                floatingBarStyle == FloatingBarStyle.FROSTED_GLASS &&
                expressiveMiniPlayerTone == ExpressiveMiniPlayerTone.SURFACE_GLASS &&
                playerGlassControlDock
        }

        AppearancePresetId.CLASSIC_MATERIAL -> {
            cornerStyle == CornerStyle.ROUNDED &&
                surfaceCardStyle == SurfaceCardStyle.TONAL &&
                iconStyle == IconStyle.ROUNDED &&
                artistArtworkStyle == ArtistArtworkStyle.CIRCLE &&
                currentSongHighlightStyle == CurrentSongHighlightStyle.ROUNDED_CARD &&
                motionStyle == MotionStyle.STANDARD &&
                !spinningNowPlayingArtwork
        }

        AppearancePresetId.SLEEK_MINIMAL -> {
            cornerStyle == CornerStyle.SHARP &&
                surfaceCardStyle == SurfaceCardStyle.OUTLINED &&
                iconStyle == IconStyle.OUTLINED &&
                artistArtworkStyle == ArtistArtworkStyle.ROUNDED_SQUARE &&
                currentSongHighlightStyle == CurrentSongHighlightStyle.SUBTLE_TINT &&
                navLabelVisibility == NavLabelVisibility.SELECTED_ONLY &&
                !spinningNowPlayingArtwork
        }

        AppearancePresetId.EDITORIAL_VINYL -> {
            uiEnhancements &&
                typographyScale == TypographyScale.EDITORIAL &&
                boldHeadings &&
                playerVinylArtwork &&
                homeHeroStyle == HomeHeroStyle.MINIMAL_GREETING &&
                cornerStyle == CornerStyle.ROUNDED
        }

        AppearancePresetId.AMOLED_HIGH_CONTRAST -> {
            themeMode == ThemeMode.PURE_BLACK &&
                themeContrastLevel == ThemeContrastLevel.HIGH &&
                surfaceCardStyle == SurfaceCardStyle.OUTLINED &&
                currentSongHighlightStyle == CurrentSongHighlightStyle.EXPRESSIVE_PILL
        }

        AppearancePresetId.COMPACT_DENSE -> {
            gridItemSize == GridItemSize.SMALL &&
                densityScaleFactor == DensityScale.SLIGHTLY_COMPACT.value &&
                navLabelVisibility == NavLabelVisibility.HIDDEN &&
                cornerStyle == CornerStyle.ROUNDED
        }
    }

internal fun Settings.applyAppearancePreset(preset: AppearancePresetId) {
    when (preset) {
        AppearancePresetId.EXPRESSIVE_M3 -> {
            uiEnhancements = true
            themePaletteStyle = ThemePaletteStyle.EXPRESSIVE
            themeContrastLevel = ThemeContrastLevel.SYSTEM
            cornerStyle = CornerStyle.EXPRESSIVE
            surfaceCardStyle = SurfaceCardStyle.EXPRESSIVE
            typographyScale = TypographyScale.STANDARD
            boldHeadings = false
            iconStyle = IconStyle.EXPRESSIVE
            navLabelVisibility = NavLabelVisibility.ALWAYS
            floatingBarStyle = FloatingBarStyle.TONAL
            slimNavBar = false
            artistArtworkStyle = ArtistArtworkStyle.EXPRESSIVE_POLYGONS
            currentSongHighlightStyle = CurrentSongHighlightStyle.EXPRESSIVE_PILL
            motionStyle = MotionStyle.EXPRESSIVE
            spinningNowPlayingArtwork = true
            playerVinylArtwork = false
            homeHeroStyle = HomeHeroStyle.EXPRESSIVE_BANNER
            expressiveMiniPlayerTone = ExpressiveMiniPlayerTone.PRIMARY_CONTAINER
            gridItemSize = GridItemSize.BIG
        }

        AppearancePresetId.FROSTED_GLASS -> {
            uiEnhancements = true
            cornerStyle = CornerStyle.SQUIRCLE
            surfaceCardStyle = SurfaceCardStyle.GLASS
            floatingBarStyle = FloatingBarStyle.FROSTED_GLASS
            expressiveMiniPlayerTone = ExpressiveMiniPlayerTone.SURFACE_GLASS
            playerGlassControlDock = true
            playerAmbientGlow = true
            playerAmbientGlowIntensity = 58f
            floatingNavBar = true
            iconStyle = IconStyle.ROUNDED
            motionStyle = MotionStyle.EXPRESSIVE
        }

        AppearancePresetId.CLASSIC_MATERIAL -> {
            uiEnhancements = true
            themePaletteStyle = ThemePaletteStyle.TONAL_SPOT
            themeContrastLevel = ThemeContrastLevel.STANDARD
            cornerStyle = CornerStyle.ROUNDED
            surfaceCardStyle = SurfaceCardStyle.TONAL
            typographyScale = TypographyScale.STANDARD
            boldHeadings = false
            iconStyle = IconStyle.ROUNDED
            navLabelVisibility = NavLabelVisibility.ALWAYS
            floatingBarStyle = FloatingBarStyle.TONAL
            slimNavBar = false
            artistArtworkStyle = ArtistArtworkStyle.CIRCLE
            currentSongHighlightStyle = CurrentSongHighlightStyle.ROUNDED_CARD
            motionStyle = MotionStyle.STANDARD
            spinningNowPlayingArtwork = false
            playerVinylArtwork = false
            gridItemSize = GridItemSize.BIG
        }

        AppearancePresetId.SLEEK_MINIMAL -> {
            uiEnhancements = true
            cornerStyle = CornerStyle.SHARP
            surfaceCardStyle = SurfaceCardStyle.OUTLINED
            iconStyle = IconStyle.OUTLINED
            navLabelVisibility = NavLabelVisibility.SELECTED_ONLY
            floatingBarStyle = FloatingBarStyle.MINIMAL_FLAT
            slimNavBar = false
            artistArtworkStyle = ArtistArtworkStyle.ROUNDED_SQUARE
            currentSongHighlightStyle = CurrentSongHighlightStyle.SUBTLE_TINT
            homeHeroStyle = HomeHeroStyle.MINIMAL_GREETING
            motionStyle = MotionStyle.STANDARD
            spinningNowPlayingArtwork = false
            playerVinylArtwork = false
        }

        AppearancePresetId.EDITORIAL_VINYL -> {
            uiEnhancements = true
            cornerStyle = CornerStyle.ROUNDED
            surfaceCardStyle = SurfaceCardStyle.ELEVATED
            typographyScale = TypographyScale.EDITORIAL
            boldHeadings = true
            playerVinylArtwork = true
            playerAmbientGlow = true
            playerAmbientGlowIntensity = 54f
            homeHeroStyle = HomeHeroStyle.MINIMAL_GREETING
            expressiveMiniPlayerTone = ExpressiveMiniPlayerTone.PURE_SURFACE
            artistArtworkStyle = ArtistArtworkStyle.CIRCLE
            motionStyle = MotionStyle.EXPRESSIVE
        }

        AppearancePresetId.AMOLED_HIGH_CONTRAST -> {
            uiEnhancements = true
            themeMode = ThemeMode.PURE_BLACK
            autoPureBlack = true
            themeContrastLevel = ThemeContrastLevel.HIGH
            cornerStyle = CornerStyle.EXPRESSIVE
            surfaceCardStyle = SurfaceCardStyle.OUTLINED
            floatingBarStyle = FloatingBarStyle.ACCENT_OUTLINE
            iconStyle = IconStyle.FILLED
            currentSongHighlightStyle = CurrentSongHighlightStyle.EXPRESSIVE_PILL
            motionStyle = MotionStyle.EXPRESSIVE
        }

        AppearancePresetId.COMPACT_DENSE -> {
            uiEnhancements = true
            cornerStyle = CornerStyle.ROUNDED
            surfaceCardStyle = SurfaceCardStyle.EXPRESSIVE
            typographyScale = TypographyScale.COMPACT
            homeHeroStyle = HomeHeroStyle.COMPACT_STRIP
            navLabelVisibility = NavLabelVisibility.HIDDEN
            slimNavBar = true
            gridItemSize = GridItemSize.SMALL
            densityScaleFactor = DensityScale.SLIGHTLY_COMPACT.value
            currentSongHighlightStyle = CurrentSongHighlightStyle.ROUNDED_CARD
        }
    }
}

@Composable
internal fun AppearancePresetsSetting(onSettingValueChanged: () -> Unit) {
    val settings = Settings.shared
    val haptics = rememberMetrolistHaptics()
    val presets =
        listOf(
            Triple(
                AppearancePresetId.EXPRESSIVE_M3,
                stringResource(Res.string.appearance_preset_expressive),
                stringResource(Res.string.appearance_preset_expressive_desc),
            ),
            Triple(
                AppearancePresetId.FROSTED_GLASS,
                stringResource(Res.string.appearance_preset_frosted_glass),
                stringResource(Res.string.appearance_preset_frosted_glass_desc),
            ),
            Triple(
                AppearancePresetId.CLASSIC_MATERIAL,
                stringResource(Res.string.appearance_preset_classic),
                stringResource(Res.string.appearance_preset_classic_desc),
            ),
            Triple(
                AppearancePresetId.SLEEK_MINIMAL,
                stringResource(Res.string.appearance_preset_minimal),
                stringResource(Res.string.appearance_preset_minimal_desc),
            ),
            Triple(
                AppearancePresetId.EDITORIAL_VINYL,
                stringResource(Res.string.appearance_preset_editorial_vinyl),
                stringResource(Res.string.appearance_preset_editorial_vinyl_desc),
            ),
            Triple(
                AppearancePresetId.AMOLED_HIGH_CONTRAST,
                stringResource(Res.string.appearance_preset_amoled),
                stringResource(Res.string.appearance_preset_amoled_desc),
            ),
            Triple(
                AppearancePresetId.COMPACT_DENSE,
                stringResource(Res.string.appearance_preset_compact),
                stringResource(Res.string.appearance_preset_compact_desc),
            ),
        )
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(Res.string.appearance_presets), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(Res.string.appearance_presets_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            presets.forEach { (preset, label, subtitle) ->
                val active = settings.matchesAppearancePreset(preset)
                Surface(
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        settings.applyAppearancePreset(preset)
                        onSettingValueChanged()
                    },
                    shape = MaterialTheme.shapes.medium,
                    color =
                        if (active) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                    border =
                        BorderStroke(
                            width = if (active) 1.5.dp else 1.dp,
                            color =
                                if (active) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                },
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (active) {
                                Icon(
                                    imageVector = MetrolistIcons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                color =
                                    if (active) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                            )
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color =
                                if (active) {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun signatureThemeTitle(theme: SignatureTheme): String =
    when (theme) {
        SignatureTheme.DYNAMIC -> stringResource(Res.string.signature_theme_dynamic)
        SignatureTheme.CATPPUCCIN_MOCHA -> stringResource(Res.string.signature_theme_catppuccin_mocha)
        SignatureTheme.NORD_FROST -> stringResource(Res.string.signature_theme_nord_frost)
        SignatureTheme.CYBERPUNK_NEON -> stringResource(Res.string.signature_theme_cyberpunk_neon)
        SignatureTheme.DRACULA -> stringResource(Res.string.signature_theme_dracula)
        SignatureTheme.TOKYO_NIGHT -> stringResource(Res.string.signature_theme_tokyo_night)
        SignatureTheme.ROSE_PINE -> stringResource(Res.string.signature_theme_rose_pine)
        SignatureTheme.SOLARIZED_OCEAN -> stringResource(Res.string.signature_theme_solarized)
        SignatureTheme.GRUVBOX_WARM -> stringResource(Res.string.signature_theme_gruvbox)
        SignatureTheme.AURORA_BOREALIS -> stringResource(Res.string.signature_theme_aurora_borealis)
        SignatureTheme.SUNSET_SYNTHWAVE -> stringResource(Res.string.signature_theme_sunset_synthwave)
        SignatureTheme.DEEP_OCEAN -> stringResource(Res.string.signature_theme_deep_ocean)
        SignatureTheme.FOREST_MOSS -> stringResource(Res.string.signature_theme_forest_moss)
        SignatureTheme.MIDNIGHT_VIOLET -> stringResource(Res.string.signature_theme_midnight_violet)
        SignatureTheme.SAKURA_BLOSSOM -> stringResource(Res.string.signature_theme_sakura_blossom)
        SignatureTheme.CRIMSON_VELVET -> stringResource(Res.string.signature_theme_crimson_velvet)
        SignatureTheme.DESERT_GOLD -> stringResource(Res.string.signature_theme_desert_gold)
        SignatureTheme.EVERFOREST_SAGE -> stringResource(Res.string.signature_theme_everforest_sage)
        SignatureTheme.KANAGAWA_WAVE -> stringResource(Res.string.signature_theme_kanagawa_wave)
        SignatureTheme.MONOKAI_SPECTRUM -> stringResource(Res.string.signature_theme_monokai_spectrum)
        SignatureTheme.MATCHA_LATTE -> stringResource(Res.string.signature_theme_matcha_latte)
    }

@Composable
private fun signatureThemeSubtitle(theme: SignatureTheme): String =
    when (theme) {
        SignatureTheme.DYNAMIC -> stringResource(Res.string.signature_theme_dynamic_subtitle)
        SignatureTheme.CATPPUCCIN_MOCHA -> stringResource(Res.string.signature_theme_catppuccin_mocha_subtitle)
        SignatureTheme.NORD_FROST -> stringResource(Res.string.signature_theme_nord_frost_subtitle)
        SignatureTheme.CYBERPUNK_NEON -> stringResource(Res.string.signature_theme_cyberpunk_neon_subtitle)
        SignatureTheme.DRACULA -> stringResource(Res.string.signature_theme_dracula_subtitle)
        SignatureTheme.TOKYO_NIGHT -> stringResource(Res.string.signature_theme_tokyo_night_subtitle)
        SignatureTheme.ROSE_PINE -> stringResource(Res.string.signature_theme_rose_pine_subtitle)
        SignatureTheme.SOLARIZED_OCEAN -> stringResource(Res.string.signature_theme_solarized_subtitle)
        SignatureTheme.GRUVBOX_WARM -> stringResource(Res.string.signature_theme_gruvbox_subtitle)
        SignatureTheme.AURORA_BOREALIS -> stringResource(Res.string.signature_theme_aurora_borealis_subtitle)
        SignatureTheme.SUNSET_SYNTHWAVE -> stringResource(Res.string.signature_theme_sunset_synthwave_subtitle)
        SignatureTheme.DEEP_OCEAN -> stringResource(Res.string.signature_theme_deep_ocean_subtitle)
        SignatureTheme.FOREST_MOSS -> stringResource(Res.string.signature_theme_forest_moss_subtitle)
        SignatureTheme.MIDNIGHT_VIOLET -> stringResource(Res.string.signature_theme_midnight_violet_subtitle)
        SignatureTheme.SAKURA_BLOSSOM -> stringResource(Res.string.signature_theme_sakura_blossom_subtitle)
        SignatureTheme.CRIMSON_VELVET -> stringResource(Res.string.signature_theme_crimson_velvet_subtitle)
        SignatureTheme.DESERT_GOLD -> stringResource(Res.string.signature_theme_desert_gold_subtitle)
        SignatureTheme.EVERFOREST_SAGE -> stringResource(Res.string.signature_theme_everforest_sage_subtitle)
        SignatureTheme.KANAGAWA_WAVE -> stringResource(Res.string.signature_theme_kanagawa_wave_subtitle)
        SignatureTheme.MONOKAI_SPECTRUM -> stringResource(Res.string.signature_theme_monokai_spectrum_subtitle)
        SignatureTheme.MATCHA_LATTE -> stringResource(Res.string.signature_theme_matcha_latte_subtitle)
    }

@Composable
internal fun SignatureThemeGallerySetting(onSettingValueChanged: () -> Unit) {
    val settings = Settings.shared
    val haptics = rememberMetrolistHaptics()
    val scheme = MaterialTheme.colorScheme
    val isDarkPreview = scheme.surface.luminance() < 0.5f
    var selectedDeveloperFilter by remember { mutableStateOf<Boolean?>(null) }

    val filterOptions: List<Pair<Boolean?, String>> =
        listOf(
            null to stringResource(Res.string.signature_theme_category_all),
            true to stringResource(Res.string.signature_theme_category_aesthetic),
            false to stringResource(Res.string.signature_theme_category_atmospheric),
        )

    val displayedDefs =
        remember(selectedDeveloperFilter) {
            when (selectedDeveloperFilter) {
                null -> SignatureThemeCatalog
                else -> SignatureThemeCatalog.filter { it.isDeveloperAesthetic == selectedDeveloperFilter }
            }
        }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.signature_theme_gallery_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(Res.string.signature_theme_gallery_description),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )

        // Category Filter Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            filterOptions.forEach { (category, label) ->
                val active = selectedDeveloperFilter == category
                Surface(
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        selectedDeveloperFilter = category
                    },
                    shape = CircleShape,
                    color = if (active) scheme.primaryContainer else scheme.surfaceContainerHigh,
                    border =
                        BorderStroke(
                            width = 1.dp,
                            color = if (active) scheme.primary else scheme.outlineVariant.copy(alpha = 0.5f),
                        ),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Live Preview Theme Cards
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (selectedDeveloperFilter == null) {
                val dynamicActive = settings.signatureTheme == SignatureTheme.DYNAMIC
                SignatureThemePreviewCard(
                    title = signatureThemeTitle(SignatureTheme.DYNAMIC),
                    subtitle = signatureThemeSubtitle(SignatureTheme.DYNAMIC),
                    active = dynamicActive,
                    previewBg = scheme.surfaceContainerLowest,
                    previewCard = scheme.surfaceContainerHigh,
                    primaryDot = scheme.primary,
                    secondaryDot = scheme.secondary,
                    tertiaryDot = scheme.tertiary,
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        settings.signatureTheme = SignatureTheme.DYNAMIC
                        onSettingValueChanged()
                    },
                )
            }
            displayedDefs.forEach { def ->
                val active = settings.signatureTheme == def.theme
                val lightCard = lerp(def.lightSurface, def.lightPrimary, 0.14f)
                SignatureThemePreviewCard(
                    title = signatureThemeTitle(def.theme),
                    subtitle = signatureThemeSubtitle(def.theme),
                    active = active,
                    previewBg = if (isDarkPreview) def.darkSurface else def.lightSurface,
                    previewCard = if (isDarkPreview) def.darkSurfaceContainer else lightCard,
                    primaryDot = if (isDarkPreview) def.darkPrimary else def.lightPrimary,
                    secondaryDot = def.darkSecondary,
                    tertiaryDot = def.darkTertiary,
                    onClick = {
                        haptics.perform(HapticEvent.PRESS)
                        settings.signatureTheme = def.theme
                        onSettingValueChanged()
                    },
                )
            }
        }
    }
}

@Composable
private fun SignatureThemePreviewCard(
    title: String,
    subtitle: String,
    active: Boolean,
    previewBg: Color,
    previewCard: Color,
    primaryDot: Color,
    secondaryDot: Color,
    tertiaryDot: Color,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.width(156.dp),
        shape = MaterialTheme.shapes.medium,
        color = if (active) scheme.primaryContainer.copy(alpha = 0.42f) else scheme.surfaceContainerHigh,
        border =
            BorderStroke(
                width = if (active) 2.dp else 1.dp,
                color = if (active) scheme.primary else scheme.outlineVariant.copy(alpha = 0.45f),
            ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Mini UI preview canvas
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(previewBg)
                        .border(1.dp, primaryDot.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
                        .padding(8.dp),
            ) {
                // Mini top pill + mock player bar
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(primaryDot))
                        Box(Modifier.size(10.dp).clip(CircleShape).background(secondaryDot))
                        Box(Modifier.size(10.dp).clip(CircleShape).background(tertiaryDot))
                    }
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(CircleShape)
                                .background(previewCard)
                                .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .width(48.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(primaryDot.copy(alpha = 0.85f)),
                        )
                        Box(
                            modifier =
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(tertiaryDot),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (active) {
                        Icon(
                            imageVector = MetrolistIcons.Filled.Check,
                            contentDescription = null,
                            tint = scheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                        color = scheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.singleLineMarquee(),
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.singleLineMarquee(),
                )
            }
        }
    }
}

@Composable
fun SettingsMainSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptics = rememberMetrolistHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val labelHeight =
        with(density) {
            MaterialTheme.typography.titleLarge.lineHeight
                .toDp()
        }
    val height = if (density.fontScale > 1f) (labelHeight + 32.dp).coerceAtLeast(64.dp) else 64.dp
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(height)
                .clip(CircleShape)
                .background(if (checked) colors.primaryContainer else colors.settingsRowContainerColor())
                .focusOutline(CircleShape)
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    interactionSource = interactionSource,
                    indication = ripple(enableFocusIndication = false),
                    onValueChange = {
                        haptics.toggle(it)
                        onCheckedChange(it)
                    },
                ).padding(start = 32.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(23.dp),
    ) {
        Text(
            title,
            modifier = Modifier.weight(1f).singleLineMarquee(),
            maxLines = 1,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium,
            color = (if (checked) colors.onPrimaryContainer else colors.onSurface).copy(alpha = if (enabled) 1f else 0.38f),
        )
        ExpressiveSwitch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            modifier = Modifier.height(32.dp).clearAndSetSemantics {},
        )
    }
}
