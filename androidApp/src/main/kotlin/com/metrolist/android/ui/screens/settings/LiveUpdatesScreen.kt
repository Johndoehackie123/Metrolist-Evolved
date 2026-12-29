/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.metrolist.android.liveupdate.LiveUpdateActionKind
import com.metrolist.android.liveupdate.LiveUpdateStyleConfig
import com.metrolist.android.liveupdate.LiveUpdateSystemStatus
import com.metrolist.android.liveupdate.LiveUpdatesManager
import com.metrolist.android.liveupdate.PlaybackLiveUpdateInput
import com.metrolist.android.liveupdate.ResolvedLiveUpdatePresentation
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.discord.DiscordLyricsTracker
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.app_name
import com.metrolist.shared.generated.resources.live_updates_accent_app_theme
import com.metrolist.shared.generated.resources.live_updates_accent_dynamic_artwork
import com.metrolist.shared.generated.resources.live_updates_accent_monochrome
import com.metrolist.shared.generated.resources.live_updates_accent_style
import com.metrolist.shared.generated.resources.live_updates_accent_style_desc
import com.metrolist.shared.generated.resources.live_updates_action_preset
import com.metrolist.shared.generated.resources.live_updates_action_preset_desc
import com.metrolist.shared.generated.resources.live_updates_actions_full_media
import com.metrolist.shared.generated.resources.live_updates_actions_minimal
import com.metrolist.shared.generated.resources.live_updates_actions_pause_like
import com.metrolist.shared.generated.resources.live_updates_actions_pause_next
import com.metrolist.shared.generated.resources.live_updates_actions_transport
import com.metrolist.shared.generated.resources.live_updates_activities_section
import com.metrolist.shared.generated.resources.live_updates_artwork_circle
import com.metrolist.shared.generated.resources.live_updates_artwork_hidden
import com.metrolist.shared.generated.resources.live_updates_artwork_rounded
import com.metrolist.shared.generated.resources.live_updates_artwork_shape
import com.metrolist.shared.generated.resources.live_updates_artwork_shape_desc
import com.metrolist.shared.generated.resources.live_updates_artwork_square
import com.metrolist.shared.generated.resources.live_updates_chip_artist_and_song
import com.metrolist.shared.generated.resources.live_updates_chip_elapsed_time
import com.metrolist.shared.generated.resources.live_updates_chip_lyrics_first
import com.metrolist.shared.generated.resources.live_updates_chip_mode
import com.metrolist.shared.generated.resources.live_updates_chip_mode_desc
import com.metrolist.shared.generated.resources.live_updates_chip_progress_percent
import com.metrolist.shared.generated.resources.live_updates_chip_remaining_time
import com.metrolist.shared.generated.resources.live_updates_chip_song_title
import com.metrolist.shared.generated.resources.live_updates_content_layout
import com.metrolist.shared.generated.resources.live_updates_content_layout_desc
import com.metrolist.shared.generated.resources.live_updates_enable
import com.metrolist.shared.generated.resources.live_updates_enable_desc
import com.metrolist.shared.generated.resources.live_updates_layout_classic_player
import com.metrolist.shared.generated.resources.live_updates_layout_lyrics_hero
import com.metrolist.shared.generated.resources.live_updates_layout_now_playing_lyrics
import com.metrolist.shared.generated.resources.live_updates_layout_section
import com.metrolist.shared.generated.resources.live_updates_lyric_original
import com.metrolist.shared.generated.resources.live_updates_lyric_romanized
import com.metrolist.shared.generated.resources.live_updates_lyric_source
import com.metrolist.shared.generated.resources.live_updates_lyric_source_desc
import com.metrolist.shared.generated.resources.live_updates_lyric_translated
import com.metrolist.shared.generated.resources.live_updates_mode_media_companion
import com.metrolist.shared.generated.resources.live_updates_mode_promoted_capsule
import com.metrolist.shared.generated.resources.live_updates_mode_unified_media
import com.metrolist.shared.generated.resources.live_updates_notification_mode
import com.metrolist.shared.generated.resources.live_updates_notification_mode_desc
import com.metrolist.shared.generated.resources.live_updates_notifications_permission
import com.metrolist.shared.generated.resources.live_updates_notifications_permission_desc
import com.metrolist.shared.generated.resources.live_updates_open_system_settings
import com.metrolist.shared.generated.resources.live_updates_open_system_settings_desc
import com.metrolist.shared.generated.resources.live_updates_playback_capsule
import com.metrolist.shared.generated.resources.live_updates_playback_capsule_desc
import com.metrolist.shared.generated.resources.live_updates_playback_section
import com.metrolist.shared.generated.resources.live_updates_preview_capsule_badge
import com.metrolist.shared.generated.resources.live_updates_preview_card_label
import com.metrolist.shared.generated.resources.live_updates_preview_clear_test
import com.metrolist.shared.generated.resources.live_updates_preview_desc
import com.metrolist.shared.generated.resources.live_updates_preview_media_badge
import com.metrolist.shared.generated.resources.live_updates_preview_sample_artist
import com.metrolist.shared.generated.resources.live_updates_preview_sample_lyric
import com.metrolist.shared.generated.resources.live_updates_preview_sample_next_lyric
import com.metrolist.shared.generated.resources.live_updates_preview_sample_title
import com.metrolist.shared.generated.resources.live_updates_preview_section
import com.metrolist.shared.generated.resources.live_updates_preview_send_test
import com.metrolist.shared.generated.resources.live_updates_preview_statusbar_label
import com.metrolist.shared.generated.resources.live_updates_preview_unified_badge
import com.metrolist.shared.generated.resources.live_updates_progress_classic_bar
import com.metrolist.shared.generated.resources.live_updates_progress_hidden
import com.metrolist.shared.generated.resources.live_updates_progress_mode
import com.metrolist.shared.generated.resources.live_updates_progress_mode_desc
import com.metrolist.shared.generated.resources.live_updates_progress_styled_segments
import com.metrolist.shared.generated.resources.live_updates_progress_tasks
import com.metrolist.shared.generated.resources.live_updates_progress_tasks_desc
import com.metrolist.shared.generated.resources.live_updates_show_next_lyric
import com.metrolist.shared.generated.resources.live_updates_show_next_lyric_desc
import com.metrolist.shared.generated.resources.live_updates_show_when_paused
import com.metrolist.shared.generated.resources.live_updates_show_when_paused_desc
import com.metrolist.shared.generated.resources.live_updates_sleep_timer
import com.metrolist.shared.generated.resources.live_updates_sleep_timer_desc
import com.metrolist.shared.generated.resources.live_updates_system_disabled
import com.metrolist.shared.generated.resources.live_updates_system_disabled_desc
import com.metrolist.shared.generated.resources.live_updates_system_ready
import com.metrolist.shared.generated.resources.live_updates_system_ready_desc
import com.metrolist.shared.generated.resources.live_updates_system_section
import com.metrolist.shared.generated.resources.live_updates_system_unsupported
import com.metrolist.shared.generated.resources.live_updates_system_unsupported_desc
import com.metrolist.shared.generated.resources.live_updates_title
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.DiscordLyricSource
import com.metrolist.shared.settings.LiveUpdateAccentStyle
import com.metrolist.shared.settings.LiveUpdateActionPreset
import com.metrolist.shared.settings.LiveUpdateArtworkShape
import com.metrolist.shared.settings.LiveUpdateChipMode
import com.metrolist.shared.settings.LiveUpdateContentLayout
import com.metrolist.shared.settings.LiveUpdateNotificationMode
import com.metrolist.shared.settings.LiveUpdateProgressBarMode
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.displayNames
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.isLikedAsState
import com.metrolist.shared.ui.icons.MetrolistIcons
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun LiveUpdatesScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val settings = Settings.shared
    val scope = rememberCoroutineScope()
    val playerConnection = LocalPlayerConnection.current

    var systemStatus by remember { mutableStateOf(LiveUpdatesManager.resolveSystemStatus(context)) }
    var enabled by remember { mutableStateOf(settings.liveUpdatesEnabled) }
    var notificationMode by remember { mutableStateOf(settings.liveUpdatesNotificationMode) }
    var playbackCapsule by remember { mutableStateOf(settings.liveUpdatesPlaybackCapsule) }
    var contentLayout by remember { mutableStateOf(settings.liveUpdatesContentLayout) }
    var actionPreset by remember { mutableStateOf(settings.liveUpdatesActionPreset) }
    var artworkShape by remember { mutableStateOf(settings.liveUpdatesArtworkShape) }
    var accentStyle by remember { mutableStateOf(settings.liveUpdatesAccentStyle) }
    var progressBarMode by remember { mutableStateOf(settings.liveUpdatesProgressBarMode) }
    var showNextLyric by remember { mutableStateOf(settings.liveUpdatesShowNextLyric) }
    var showWhenPaused by remember { mutableStateOf(settings.liveUpdatesShowWhenPaused) }
    var chipMode by remember { mutableStateOf(settings.liveUpdatesChipMode) }
    var lyricSource by remember { mutableStateOf(settings.liveUpdatesLyricSource) }
    var sleepTimer by remember { mutableStateOf(settings.liveUpdatesSleepTimer) }
    var progressTasks by remember { mutableStateOf(settings.liveUpdatesProgressTasks) }

    val currentSong by (playerConnection?.currentSong ?: flowOf(null)).collectAsState(initial = null)
    val isPlaying by (playerConnection?.isPlaying ?: flowOf(false)).collectAsState(initial = false)
    val currentPosition by (playerConnection?.currentPosition ?: flowOf(0L)).collectAsState(initial = 0L)
    val currentDuration by (playerConnection?.duration ?: flowOf(0L)).collectAsState(initial = 0L)
    val liveSleepTimer by (playerConnection?.sleepTimerState ?: flowOf(SleepTimerState())).collectAsState(initial = SleepTimerState())
    val lyricsRevision by DiscordLyricsTracker.revision.collectAsState()
    val isCurrentSongLiked = currentSong?.id?.let { SongLikeState.isLikedAsState(it) } ?: true

    var dynamicArtworkAccent by remember { mutableStateOf<Color?>(null) }
    LaunchedEffect(currentSong?.thumbnail, artworkShape) {
        val url = currentSong?.thumbnail
        if (url.isNullOrBlank()) {
            dynamicArtworkAccent = null
        } else {
            val (_, argb) = LiveUpdatesManager.resolveArtworkAndAccent(context, url, artworkShape)
            dynamicArtworkAccent = argb?.let(::Color)
        }
    }

    LifecycleResumeEffect(context) {
        systemStatus = LiveUpdatesManager.resolveSystemStatus(context)
        onPauseOrDispose { }
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            systemStatus = LiveUpdatesManager.resolveSystemStatus(context)
        }

    val sampleTitle = stringResource(Res.string.live_updates_preview_sample_title)
    val sampleArtist = stringResource(Res.string.live_updates_preview_sample_artist)
    val sampleLyric = stringResource(Res.string.live_updates_preview_sample_lyric)
    val sampleNextLyric = stringResource(Res.string.live_updates_preview_sample_next_lyric)

    val styleConfig =
        LiveUpdateStyleConfig(
            notificationMode = notificationMode,
            contentLayout = contentLayout,
            actionPreset = actionPreset,
            artworkShape = artworkShape,
            accentStyle = accentStyle,
            progressBarMode = progressBarMode,
            showNextLyric = showNextLyric,
            showWhenPaused = showWhenPaused,
            chipMode = chipMode,
        )

    val resolvedLiveLyric =
        remember(currentSong?.id, currentPosition / 500L, lyricSource, lyricsRevision) {
            val songId = currentSong?.id ?: return@remember null
            DiscordLyricsTracker.resolveActiveLyric(
                songId = songId,
                positionMs = currentPosition,
                isPlaying = true,
                source = lyricSource,
                globalOffsetMs = settings.globalLyricsOffsetMs,
                showLiveLyrics = true,
            )
        }

    val previewInput =
        if (currentSong != null) {
            val song = checkNotNull(currentSong)
            PlaybackLiveUpdateInput(
                songId = song.id,
                songTitle = song.title,
                artistName = song.artists.displayNames().ifBlank { sampleArtist },
                isPlaying = isPlaying,
                positionMs = currentPosition.coerceAtLeast(0L),
                durationMs = currentDuration.takeIf { it > 0L } ?: ((song.duration ?: 210) * 1_000L),
                playbackSpeed = 1f,
                activeLyricLine = resolvedLiveLyric?.currentLine ?: sampleLyric,
                nextLyricLine = resolvedLiveLyric?.nextLine ?: sampleNextLyric,
                sleepTimer = liveSleepTimer,
                thumbnailUrl = song.thumbnail,
                isLiked = isCurrentSongLiked,
            )
        } else {
            PlaybackLiveUpdateInput(
                songId = "preview-sample",
                songTitle = sampleTitle,
                artistName = sampleArtist,
                isPlaying = true,
                positionMs = 94_000L,
                durationMs = 243_000L,
                playbackSpeed = 1f,
                activeLyricLine = sampleLyric,
                nextLyricLine = sampleNextLyric,
                sleepTimer = SleepTimerState(),
                thumbnailUrl = null,
                isLiked = true,
            )
        }

    val previewShowTimer = sleepTimer && previewInput.sleepTimer.isActive
    val previewPresentation =
        remember(context, previewInput, previewShowTimer, styleConfig) {
            LiveUpdatesManager.resolvePlaybackPresentation(
                context = context,
                input = previewInput,
                showSleepTimer = previewShowTimer,
                styleConfig = styleConfig,
            )
        }

    val statusTitle =
        when (systemStatus) {
            LiveUpdateSystemStatus.READY -> stringResource(Res.string.live_updates_system_ready)
            LiveUpdateSystemStatus.NEEDS_NOTIFICATION_PERMISSION -> stringResource(Res.string.live_updates_notifications_permission)
            LiveUpdateSystemStatus.PROMOTION_DISABLED_IN_SETTINGS -> stringResource(Res.string.live_updates_system_disabled)
            LiveUpdateSystemStatus.ENHANCED_ONGOING_FALLBACK -> stringResource(Res.string.live_updates_system_unsupported)
        }
    val statusDescription =
        when (systemStatus) {
            LiveUpdateSystemStatus.READY -> stringResource(Res.string.live_updates_system_ready_desc)
            LiveUpdateSystemStatus.NEEDS_NOTIFICATION_PERMISSION -> stringResource(Res.string.live_updates_notifications_permission_desc)
            LiveUpdateSystemStatus.PROMOTION_DISABLED_IN_SETTINGS -> stringResource(Res.string.live_updates_system_disabled_desc)
            LiveUpdateSystemStatus.ENHANCED_ONGOING_FALLBACK -> stringResource(Res.string.live_updates_system_unsupported_desc)
        }
    val statusTint =
        when (systemStatus) {
            LiveUpdateSystemStatus.READY -> {
                MaterialTheme.colorScheme.primary
            }

            LiveUpdateSystemStatus.NEEDS_NOTIFICATION_PERMISSION,
            LiveUpdateSystemStatus.PROMOTION_DISABLED_IN_SETTINGS,
            -> {
                MaterialTheme.colorScheme.error
            }

            LiveUpdateSystemStatus.ENHANCED_ONGOING_FALLBACK -> {
                MaterialTheme.colorScheme.secondary
            }
        }

    SettingsSubScreen(
        title = stringResource(Res.string.live_updates_title),
        onNavigateBack = onNavigateBack,
    ) {
        SettingsSubScreenGroup(
            items =
                listOf(
                    switchSettingsItem(
                        title = stringResource(Res.string.live_updates_enable),
                        description = stringResource(Res.string.live_updates_enable_desc),
                        checked = enabled,
                        wrapTitle = true,
                        onCheckedChange = { next ->
                            enabled = next
                            settings.liveUpdatesEnabled = next
                            LiveUpdatesManager.resetDismissedSession()
                            if (!next) {
                                LiveUpdatesManager.cancelPlaybackLiveUpdate(context)
                            }
                        },
                    ),
                ),
        )

        SettingsSubScreenGroup(
            title = stringResource(Res.string.live_updates_preview_section),
            description = stringResource(Res.string.live_updates_preview_desc),
        ) {
            LiveUpdateInteractivePreview(
                input = previewInput,
                presentation = previewPresentation,
                styleConfig = styleConfig,
                showSleepTimer = previewShowTimer,
                dynamicArtworkAccent = dynamicArtworkAccent,
                enabled = enabled,
                hasLivePlayer = currentSong != null && playerConnection != null,
                onPlayPauseClick = {
                    val conn = playerConnection ?: return@LiveUpdateInteractivePreview
                    if (isPlaying) conn.pause() else conn.play()
                },
                onPreviousClick = { playerConnection?.seekToPrevious() },
                onNextClick = { playerConnection?.seekToNext() },
                onLikeClick = { currentSong?.let(SongLikeState::toggleLike) },
                onSendTestNotification = {
                    if (
                        !LiveUpdatesManager.hasNotificationPermission(context) &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        scope.launch {
                            val (artBmp, artAccent) =
                                LiveUpdatesManager.resolveArtworkAndAccent(
                                    context = context,
                                    thumbnailUrl = previewInput.thumbnailUrl,
                                    artworkShape = styleConfig.artworkShape,
                                )
                            LiveUpdatesManager.postPreviewTestNotification(
                                context = context,
                                input =
                                    previewInput.copy(
                                        artworkBitmap = artBmp,
                                        accentColorArgb = artAccent,
                                    ),
                                styleConfig = styleConfig,
                                showSleepTimer = previewShowTimer,
                            )
                        }
                    }
                },
                onClearTestNotification = {
                    LiveUpdatesManager.cancelPlaybackLiveUpdate(context)
                },
            )
        }

        SettingsSubScreenGroup(
            title = stringResource(Res.string.live_updates_system_section),
            items =
                buildList {
                    add(
                        SettingsSubScreenItem(
                            title = statusTitle,
                            description = statusDescription,
                            icon = MetrolistIcons.Outlined.NotificationsNone,
                            iconTint = statusTint,
                            wrapTitle = true,
                            onClick = {
                                if (
                                    systemStatus == LiveUpdateSystemStatus.NEEDS_NOTIFICATION_PERMISSION &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    LiveUpdatesManager.openSystemPromotionSettings(context)
                                }
                            },
                        ),
                    )
                    if (LiveUpdatesManager.supportsStatusBarPromotion()) {
                        add(
                            SettingsSubScreenItem(
                                title = stringResource(Res.string.live_updates_open_system_settings),
                                description = stringResource(Res.string.live_updates_open_system_settings_desc),
                                icon = MetrolistIcons.Outlined.Settings,
                                wrapTitle = true,
                                onClick = { LiveUpdatesManager.openSystemPromotionSettings(context) },
                            ),
                        )
                    }
                },
        )

        SettingsSubScreenGroup(
            title = stringResource(Res.string.live_updates_playback_section),
            items =
                listOf(
                    listChooserSettingsItem(
                        title = stringResource(Res.string.live_updates_notification_mode),
                        description = stringResource(Res.string.live_updates_notification_mode_desc),
                        options = LiveUpdateNotificationMode.entries,
                        selectedOption = notificationMode,
                        enabled = enabled,
                        optionToString = { mode ->
                            when (mode) {
                                LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER -> {
                                    stringResource(Res.string.live_updates_mode_unified_media)
                                }

                                LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION -> {
                                    stringResource(Res.string.live_updates_mode_media_companion)
                                }

                                LiveUpdateNotificationMode.PROMOTED_CAPSULE -> {
                                    stringResource(Res.string.live_updates_mode_promoted_capsule)
                                }
                            }
                        },
                        onOptionSelected = { mode ->
                            notificationMode = mode
                            settings.liveUpdatesNotificationMode = mode
                            LiveUpdatesManager.resetDismissedSession()
                        },
                    ),
                    switchSettingsItem(
                        title = stringResource(Res.string.live_updates_playback_capsule),
                        description = stringResource(Res.string.live_updates_playback_capsule_desc),
                        checked = playbackCapsule,
                        enabled = enabled,
                        wrapTitle = true,
                        onCheckedChange = { next ->
                            playbackCapsule = next
                            settings.liveUpdatesPlaybackCapsule = next
                            LiveUpdatesManager.resetDismissedSession()
                        },
                    ),
                    listChooserSettingsItem(
                        title = stringResource(Res.string.live_updates_chip_mode),
                        description = stringResource(Res.string.live_updates_chip_mode_desc),
                        options = LiveUpdateChipMode.entries,
                        selectedOption = chipMode,
                        enabled = enabled && playbackCapsule,
                        optionToString = { mode ->
                            when (mode) {
                                LiveUpdateChipMode.LYRICS_FIRST -> stringResource(Res.string.live_updates_chip_lyrics_first)
                                LiveUpdateChipMode.REMAINING_TIME -> stringResource(Res.string.live_updates_chip_remaining_time)
                                LiveUpdateChipMode.ELAPSED_TIME -> stringResource(Res.string.live_updates_chip_elapsed_time)
                                LiveUpdateChipMode.SONG_TITLE -> stringResource(Res.string.live_updates_chip_song_title)
                                LiveUpdateChipMode.ARTIST_AND_SONG -> stringResource(Res.string.live_updates_chip_artist_and_song)
                                LiveUpdateChipMode.PROGRESS_PERCENT -> stringResource(Res.string.live_updates_chip_progress_percent)
                            }
                        },
                        onOptionSelected = { mode ->
                            chipMode = mode
                            settings.liveUpdatesChipMode = mode
                        },
                    ),
                    listChooserSettingsItem(
                        title = stringResource(Res.string.live_updates_lyric_source),
                        description = stringResource(Res.string.live_updates_lyric_source_desc),
                        options = DiscordLyricSource.entries,
                        selectedOption = lyricSource,
                        enabled = enabled && playbackCapsule,
                        optionToString = { source ->
                            when (source) {
                                DiscordLyricSource.ORIGINAL -> stringResource(Res.string.live_updates_lyric_original)
                                DiscordLyricSource.TRANSLATED -> stringResource(Res.string.live_updates_lyric_translated)
                                DiscordLyricSource.ROMANIZED -> stringResource(Res.string.live_updates_lyric_romanized)
                            }
                        },
                        onOptionSelected = { source ->
                            lyricSource = source
                            settings.liveUpdatesLyricSource = source
                        },
                    ),
                ),
        )

        val companionCustomizationsEnabled =
            enabled && playbackCapsule && notificationMode != LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER

        SettingsSubScreenGroup(
            title = stringResource(Res.string.live_updates_layout_section),
            items =
                listOf(
                    listChooserSettingsItem(
                        title = stringResource(Res.string.live_updates_content_layout),
                        description = stringResource(Res.string.live_updates_content_layout_desc),
                        options = LiveUpdateContentLayout.entries,
                        selectedOption = contentLayout,
                        enabled = companionCustomizationsEnabled,
                        optionToString = { layout ->
                            when (layout) {
                                LiveUpdateContentLayout.LYRICS_HERO -> {
                                    stringResource(Res.string.live_updates_layout_lyrics_hero)
                                }

                                LiveUpdateContentLayout.NOW_PLAYING_LYRICS -> {
                                    stringResource(Res.string.live_updates_layout_now_playing_lyrics)
                                }

                                LiveUpdateContentLayout.CLASSIC_PLAYER -> {
                                    stringResource(Res.string.live_updates_layout_classic_player)
                                }
                            }
                        },
                        onOptionSelected = { layout ->
                            contentLayout = layout
                            settings.liveUpdatesContentLayout = layout
                        },
                    ),
                    listChooserSettingsItem(
                        title = stringResource(Res.string.live_updates_action_preset),
                        description = stringResource(Res.string.live_updates_action_preset_desc),
                        options = LiveUpdateActionPreset.entries,
                        selectedOption = actionPreset,
                        enabled = companionCustomizationsEnabled,
                        optionToString = { preset ->
                            when (preset) {
                                LiveUpdateActionPreset.FULL_MEDIA -> stringResource(Res.string.live_updates_actions_full_media)
                                LiveUpdateActionPreset.TRANSPORT -> stringResource(Res.string.live_updates_actions_transport)
                                LiveUpdateActionPreset.PAUSE_NEXT -> stringResource(Res.string.live_updates_actions_pause_next)
                                LiveUpdateActionPreset.PAUSE_LIKE -> stringResource(Res.string.live_updates_actions_pause_like)
                                LiveUpdateActionPreset.MINIMAL -> stringResource(Res.string.live_updates_actions_minimal)
                            }
                        },
                        onOptionSelected = { preset ->
                            actionPreset = preset
                            settings.liveUpdatesActionPreset = preset
                        },
                    ),
                    listChooserSettingsItem(
                        title = stringResource(Res.string.live_updates_artwork_shape),
                        description = stringResource(Res.string.live_updates_artwork_shape_desc),
                        options = LiveUpdateArtworkShape.entries,
                        selectedOption = artworkShape,
                        enabled = companionCustomizationsEnabled,
                        optionToString = { shape ->
                            when (shape) {
                                LiveUpdateArtworkShape.ROUNDED -> stringResource(Res.string.live_updates_artwork_rounded)
                                LiveUpdateArtworkShape.CIRCLE -> stringResource(Res.string.live_updates_artwork_circle)
                                LiveUpdateArtworkShape.SQUARE -> stringResource(Res.string.live_updates_artwork_square)
                                LiveUpdateArtworkShape.HIDDEN -> stringResource(Res.string.live_updates_artwork_hidden)
                            }
                        },
                        onOptionSelected = { shape ->
                            artworkShape = shape
                            settings.liveUpdatesArtworkShape = shape
                        },
                    ),
                    listChooserSettingsItem(
                        title = stringResource(Res.string.live_updates_accent_style),
                        description = stringResource(Res.string.live_updates_accent_style_desc),
                        options = LiveUpdateAccentStyle.entries,
                        selectedOption = accentStyle,
                        enabled = enabled && playbackCapsule,
                        optionToString = { style ->
                            when (style) {
                                LiveUpdateAccentStyle.DYNAMIC_ARTWORK -> {
                                    stringResource(Res.string.live_updates_accent_dynamic_artwork)
                                }

                                LiveUpdateAccentStyle.APP_THEME -> {
                                    stringResource(Res.string.live_updates_accent_app_theme)
                                }

                                LiveUpdateAccentStyle.MONOCHROME -> {
                                    stringResource(Res.string.live_updates_accent_monochrome)
                                }
                            }
                        },
                        onOptionSelected = { style ->
                            accentStyle = style
                            settings.liveUpdatesAccentStyle = style
                        },
                    ),
                    listChooserSettingsItem(
                        title = stringResource(Res.string.live_updates_progress_mode),
                        description = stringResource(Res.string.live_updates_progress_mode_desc),
                        options = LiveUpdateProgressBarMode.entries,
                        selectedOption = progressBarMode,
                        enabled = companionCustomizationsEnabled,
                        optionToString = { mode ->
                            when (mode) {
                                LiveUpdateProgressBarMode.STYLED_SEGMENTS -> {
                                    stringResource(Res.string.live_updates_progress_styled_segments)
                                }

                                LiveUpdateProgressBarMode.CLASSIC_BAR -> {
                                    stringResource(Res.string.live_updates_progress_classic_bar)
                                }

                                LiveUpdateProgressBarMode.HIDDEN -> {
                                    stringResource(Res.string.live_updates_progress_hidden)
                                }
                            }
                        },
                        onOptionSelected = { mode ->
                            progressBarMode = mode
                            settings.liveUpdatesProgressBarMode = mode
                        },
                    ),
                    switchSettingsItem(
                        title = stringResource(Res.string.live_updates_show_next_lyric),
                        description = stringResource(Res.string.live_updates_show_next_lyric_desc),
                        checked = showNextLyric,
                        enabled = companionCustomizationsEnabled,
                        wrapTitle = true,
                        onCheckedChange = { next ->
                            showNextLyric = next
                            settings.liveUpdatesShowNextLyric = next
                        },
                    ),
                    switchSettingsItem(
                        title = stringResource(Res.string.live_updates_show_when_paused),
                        description = stringResource(Res.string.live_updates_show_when_paused_desc),
                        checked = showWhenPaused,
                        enabled = enabled && playbackCapsule,
                        wrapTitle = true,
                        onCheckedChange = { next ->
                            showWhenPaused = next
                            settings.liveUpdatesShowWhenPaused = next
                            LiveUpdatesManager.resetDismissedSession()
                        },
                    ),
                ),
        )

        SettingsSubScreenGroup(
            title = stringResource(Res.string.live_updates_activities_section),
            items =
                listOf(
                    switchSettingsItem(
                        title = stringResource(Res.string.live_updates_sleep_timer),
                        description = stringResource(Res.string.live_updates_sleep_timer_desc),
                        checked = sleepTimer,
                        enabled = enabled,
                        wrapTitle = true,
                        onCheckedChange = { next ->
                            sleepTimer = next
                            settings.liveUpdatesSleepTimer = next
                            LiveUpdatesManager.resetDismissedSession()
                        },
                    ),
                    switchSettingsItem(
                        title = stringResource(Res.string.live_updates_progress_tasks),
                        description = stringResource(Res.string.live_updates_progress_tasks_desc),
                        checked = progressTasks,
                        enabled = enabled,
                        wrapTitle = true,
                        onCheckedChange = { next ->
                            progressTasks = next
                            settings.liveUpdatesProgressTasks = next
                        },
                    ),
                ),
        )
    }
}

@Composable
private fun LiveUpdateInteractivePreview(
    input: PlaybackLiveUpdateInput,
    presentation: ResolvedLiveUpdatePresentation,
    styleConfig: LiveUpdateStyleConfig,
    showSleepTimer: Boolean,
    dynamicArtworkAccent: Color?,
    enabled: Boolean,
    hasLivePlayer: Boolean,
    onPlayPauseClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onLikeClick: () -> Unit,
    onSendTestNotification: () -> Unit,
    onClearTestNotification: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val rawAccent =
        when (styleConfig.accentStyle) {
            LiveUpdateAccentStyle.DYNAMIC_ARTWORK -> dynamicArtworkAccent ?: scheme.primary
            LiveUpdateAccentStyle.APP_THEME -> scheme.primary
            LiveUpdateAccentStyle.MONOCHROME -> scheme.onSurfaceVariant
        }
    val accentColor by animateColorAsState(targetValue = rawAccent, label = "liveUpdateAccent")
    val cardBackground by animateColorAsState(
        targetValue =
            when (styleConfig.notificationMode) {
                LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER,
                LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION,
                -> {
                    lerp(scheme.surfaceContainerHigh, accentColor, 0.16f)
                }

                LiveUpdateNotificationMode.PROMOTED_CAPSULE -> {
                    scheme.surfaceContainerHigh
                }
            },
        label = "liveUpdateCardBg",
    )

    val modeBadgeText =
        when (styleConfig.notificationMode) {
            LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER -> {
                stringResource(Res.string.live_updates_preview_unified_badge)
            }

            LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION -> {
                stringResource(Res.string.live_updates_preview_media_badge)
            }

            LiveUpdateNotificationMode.PROMOTED_CAPSULE -> {
                stringResource(Res.string.live_updates_preview_capsule_badge)
            }
        }

    val artworkShapeUi: Shape? =
        when (styleConfig.artworkShape) {
            LiveUpdateArtworkShape.ROUNDED -> RoundedCornerShape(14.dp)
            LiveUpdateArtworkShape.CIRCLE -> CircleShape
            LiveUpdateArtworkShape.SQUARE -> RoundedCornerShape(4.dp)
            LiveUpdateArtworkShape.HIDDEN -> null
        }

    val previewActions =
        remember(styleConfig.actionPreset, styleConfig.notificationMode, showSleepTimer) {
            if (styleConfig.notificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER) {
                LiveUpdatesManager.resolveActionKinds(LiveUpdateActionPreset.FULL_MEDIA, showSleepTimer)
            } else {
                LiveUpdatesManager.resolveActionKinds(styleConfig.actionPreset, showSleepTimer)
            }
        }

    val progressFraction =
        if (presentation.progressCurrent != null && presentation.progressMax != null && presentation.progressMax > 0) {
            (presentation.progressCurrent.toFloat() / presentation.progressMax.toFloat()).coerceIn(0f, 1f)
        } else if (input.durationMs > 0L) {
            (input.positionMs.toFloat() / input.durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0.38f
        }

    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerLow,
        border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Simulated Android 16 Status Bar with Promoted Live Update Chip
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(scheme.surfaceContainerLowest)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "9:41",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = scheme.onSurface,
                    )
                    Surface(
                        shape = CircleShape,
                        color = lerp(scheme.surfaceContainerHighest, accentColor, if (enabled) 0.28f else 0.05f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = if (enabled) 0.55f else 0.2f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.Filled.MusicNote,
                                contentDescription = null,
                                tint = if (enabled) accentColor else scheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = presentation.chipText.ifBlank { input.songTitle },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (enabled) scheme.onSurface else scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(Res.string.live_updates_preview_statusbar_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }

            // Card mode badge header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(Res.string.live_updates_preview_card_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = scheme.onSurfaceVariant,
                )
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = modeBadgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            // Notification / Media Player Card Simulation
            val isMediaLook =
                styleConfig.notificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER ||
                    styleConfig.notificationMode == LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = cardBackground,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors =
                                        listOf(
                                            accentColor.copy(alpha = if (isMediaLook) 0.14f else 0.06f),
                                            Color.Transparent,
                                        ),
                                ),
                            ).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Header row: small icon + app name + subtext / live lyric
                    val headerSubText =
                        if (styleConfig.notificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER) {
                            input.activeLyricLine ?: presentation.subText
                        } else {
                            presentation.subText
                        }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(accentColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = MetrolistIcons.Filled.MusicNote,
                                contentDescription = null,
                                tint = scheme.surface,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                        Text(
                            text = stringResource(Res.string.app_name),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = scheme.onSurfaceVariant,
                        )
                        if (!headerSubText.isNullOrBlank()) {
                            Text(
                                text = "·",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant,
                            )
                            Text(
                                text = headerSubText,
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Body row: Title + Subtitle + Optional Next Lyric + Shaped Artwork
                    val displayTitle =
                        if (styleConfig.notificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER) {
                            input.songTitle
                        } else {
                            presentation.title
                        }
                    val displaySubtitle =
                        if (styleConfig.notificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER) {
                            input.artistName
                        } else {
                            presentation.text
                        }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = displayTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = displaySubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (
                                styleConfig.notificationMode != LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER &&
                                styleConfig.showNextLyric &&
                                !input.nextLyricLine.isNullOrBlank() &&
                                styleConfig.contentLayout != LiveUpdateContentLayout.LYRICS_HERO
                            ) {
                                Text(
                                    text = input.nextLyricLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        val effectiveShape =
                            if (styleConfig.notificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER) {
                                RoundedCornerShape(14.dp)
                            } else {
                                artworkShapeUi
                            }

                        if (effectiveShape != null) {
                            PreviewArtworkThumbnail(
                                thumbnailUrl = input.thumbnailUrl,
                                shape = effectiveShape,
                                accentColor = accentColor,
                            )
                        }
                    }

                    // Progress bar & timestamps
                    val showProgress =
                        styleConfig.notificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER ||
                            styleConfig.progressBarMode != LiveUpdateProgressBarMode.HIDDEN

                    if (showProgress) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val isSegmented =
                                styleConfig.notificationMode != LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER &&
                                    styleConfig.progressBarMode == LiveUpdateProgressBarMode.STYLED_SEGMENTS

                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(if (isSegmented) 6.dp else 4.dp)
                                        .clip(CircleShape)
                                        .background(scheme.onSurface.copy(alpha = 0.14f)),
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth(progressFraction)
                                            .height(if (isSegmented) 6.dp else 4.dp)
                                            .clip(CircleShape)
                                            .background(accentColor),
                                )
                            }

                            if (isMediaLook && input.durationMs > 0L) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = LiveUpdatesManager.formatCompactDuration(input.positionMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = LiveUpdatesManager.formatCompactDuration(input.durationMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    // Media transport / action buttons row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            if (isMediaLook) {
                                Arrangement.SpaceEvenly
                            } else {
                                Arrangement.spacedBy(8.dp, Alignment.End)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        previewActions.forEach { action ->
                            val isPrimaryPlayPause = action == LiveUpdateActionKind.PLAY_PAUSE && isMediaLook
                            val icon =
                                when (action) {
                                    LiveUpdateActionKind.LIKE -> {
                                        if (input.isLiked) {
                                            MetrolistIcons.Filled.Favorite
                                        } else {
                                            MetrolistIcons.Outlined.FavoriteBorder
                                        }
                                    }

                                    LiveUpdateActionKind.PREVIOUS -> {
                                        MetrolistIcons.Rounded.SkipPrevious
                                    }

                                    LiveUpdateActionKind.PLAY_PAUSE -> {
                                        if (input.isPlaying) {
                                            MetrolistIcons.Filled.Pause
                                        } else {
                                            MetrolistIcons.Filled.PlayArrow
                                        }
                                    }

                                    LiveUpdateActionKind.NEXT -> {
                                        MetrolistIcons.Rounded.SkipNext
                                    }

                                    LiveUpdateActionKind.CANCEL_SLEEP_TIMER -> {
                                        MetrolistIcons.Outlined.Close
                                    }
                                }

                            val clickHandler: () -> Unit =
                                when (action) {
                                    LiveUpdateActionKind.LIKE -> onLikeClick
                                    LiveUpdateActionKind.PREVIOUS -> onPreviousClick
                                    LiveUpdateActionKind.PLAY_PAUSE -> onPlayPauseClick
                                    LiveUpdateActionKind.NEXT -> onNextClick
                                    LiveUpdateActionKind.CANCEL_SLEEP_TIMER -> ({})
                                }

                            if (isPrimaryPlayPause) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(accentColor)
                                            .clickable(enabled = hasLivePlayer, onClick = clickHandler),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = scheme.surface,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            } else {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isMediaLook) {
                                                    Color.Transparent
                                                } else {
                                                    scheme.surfaceContainerHighest
                                                },
                                            ).clickable(enabled = hasLivePlayer, onClick = clickHandler),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint =
                                            if (action == LiveUpdateActionKind.LIKE && input.isLiked) {
                                                accentColor
                                            } else {
                                                scheme.onSurface
                                            },
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action row to send/clear a real live notification preview to Android's status bar & shade
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = onSendTestNotification,
                    enabled = enabled,
                    modifier = Modifier.weight(1f),
                    colors =
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = accentColor.copy(alpha = 0.18f),
                            contentColor = scheme.onSurface,
                        ),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Outlined.NotificationsNone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.live_updates_preview_send_test),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onClearTestNotification,
                ) {
                    Text(text = stringResource(Res.string.live_updates_preview_clear_test))
                }
            }
        }
    }
}

@Composable
private fun PreviewArtworkThumbnail(
    thumbnailUrl: String?,
    shape: Shape,
    accentColor: Color,
) {
    val scheme = MaterialTheme.colorScheme
    if (!thumbnailUrl.isNullOrBlank()) {
        AsyncImage(
            url = thumbnailUrl,
            contentDescription = null,
            shape = shape,
            modifier = Modifier.size(56.dp),
        )
    } else {
        Box(
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    accentColor.copy(alpha = 0.85f),
                                    lerp(accentColor, scheme.tertiary, 0.55f),
                                ),
                        ),
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MetrolistIcons.Filled.Lyrics,
                contentDescription = null,
                tint = scheme.surface,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}
