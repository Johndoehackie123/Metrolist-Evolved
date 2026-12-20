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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.metrolist.android.liveupdate.LiveUpdateSystemStatus
import com.metrolist.android.liveupdate.LiveUpdatesManager
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.live_updates_activities_section
import com.metrolist.shared.generated.resources.live_updates_chip_elapsed_time
import com.metrolist.shared.generated.resources.live_updates_chip_lyrics_first
import com.metrolist.shared.generated.resources.live_updates_chip_mode
import com.metrolist.shared.generated.resources.live_updates_chip_mode_desc
import com.metrolist.shared.generated.resources.live_updates_chip_remaining_time
import com.metrolist.shared.generated.resources.live_updates_chip_song_title
import com.metrolist.shared.generated.resources.live_updates_enable
import com.metrolist.shared.generated.resources.live_updates_enable_desc
import com.metrolist.shared.generated.resources.live_updates_lyric_original
import com.metrolist.shared.generated.resources.live_updates_lyric_romanized
import com.metrolist.shared.generated.resources.live_updates_lyric_source
import com.metrolist.shared.generated.resources.live_updates_lyric_source_desc
import com.metrolist.shared.generated.resources.live_updates_lyric_translated
import com.metrolist.shared.generated.resources.live_updates_notifications_permission
import com.metrolist.shared.generated.resources.live_updates_notifications_permission_desc
import com.metrolist.shared.generated.resources.live_updates_open_system_settings
import com.metrolist.shared.generated.resources.live_updates_open_system_settings_desc
import com.metrolist.shared.generated.resources.live_updates_playback_capsule
import com.metrolist.shared.generated.resources.live_updates_playback_capsule_desc
import com.metrolist.shared.generated.resources.live_updates_playback_section
import com.metrolist.shared.generated.resources.live_updates_progress_tasks
import com.metrolist.shared.generated.resources.live_updates_progress_tasks_desc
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
import com.metrolist.shared.settings.DiscordLyricSource
import com.metrolist.shared.settings.LiveUpdateChipMode
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource

@Composable
fun LiveUpdatesScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val settings = Settings.shared

    var systemStatus by remember { mutableStateOf(LiveUpdatesManager.resolveSystemStatus(context)) }
    var enabled by remember { mutableStateOf(settings.liveUpdatesEnabled) }
    var playbackCapsule by remember { mutableStateOf(settings.liveUpdatesPlaybackCapsule) }
    var chipMode by remember { mutableStateOf(settings.liveUpdatesChipMode) }
    var lyricSource by remember { mutableStateOf(settings.liveUpdatesLyricSource) }
    var sleepTimer by remember { mutableStateOf(settings.liveUpdatesSleepTimer) }
    var progressTasks by remember { mutableStateOf(settings.liveUpdatesProgressTasks) }

    LifecycleResumeEffect(context) {
        systemStatus = LiveUpdatesManager.resolveSystemStatus(context)
        onPauseOrDispose { }
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            systemStatus = LiveUpdatesManager.resolveSystemStatus(context)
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
