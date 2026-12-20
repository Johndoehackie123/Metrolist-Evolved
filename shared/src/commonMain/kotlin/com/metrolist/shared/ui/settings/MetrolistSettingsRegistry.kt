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

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.icons.styledIcon
import org.jetbrains.compose.resources.stringResource

@Composable
fun rememberMetrolistSettingsRegistry(
    host: SharedSettingsHost,
    @Suppress("UNUSED_PARAMETER") settingsRevision: Int,
): SettingsUiRegistry {
    val builder = SettingsUiRegistryBuilder()
    builder.registerAppearanceSettings(host)
    builder.registerPlaybackSettings(host)
    builder.registerContentSettings(host)
    builder.registerLyricsSettings(host)
    builder.registerPrivacySettings(host)

    @Composable
    fun customPage(
        id: SettingsPageId,
        title: String,
        subtitle: String?,
        icon: ImageVector,
        tone: SettingsTone,
    ) {
        if (id in host.availablePages) {
            val labels =
                when (id) {
                    SettingsPageId.STORAGE -> {
                        buildList {
                            addAll(
                                listOf(
                                    Res.string.downloads,
                                    Res.string.download_location,
                                    Res.string.clear_all_downloads,
                                    Res.string.song_cache,
                                    Res.string.max_song_cache_size,
                                    Res.string.clear_song_cache,
                                    Res.string.image_cache,
                                    Res.string.max_image_cache_size,
                                    Res.string.clear_image_cache,
                                ),
                            )
                            if (host.platform != SettingsPlatform.ANDROID) {
                                add(Res.string.enable_song_cache)
                            }
                            if (host.platform == SettingsPlatform.ANDROID) {
                                addAll(
                                    listOf(
                                        Res.string.song_cache_location,
                                        Res.string.song_cache_directory,
                                        Res.string.music_video_quality,
                                    ),
                                )
                            }
                            if (host.platform == SettingsPlatform.DESKTOP) {
                                add(Res.string.music_video_cache)
                            }
                            if (host.platform == SettingsPlatform.ANDROID || host.platform == SettingsPlatform.DESKTOP) {
                                addAll(
                                    listOf(
                                        Res.string.change_folder,
                                        Res.string.clear_music_video_cache,
                                        Res.string.animated_artwork_cache,
                                        Res.string.max_animated_artwork_cache_size,
                                        Res.string.clear_animated_artwork_cache,
                                    ),
                                )
                            }
                        }
                    }

                    SettingsPageId.BACKUP_RESTORE -> {
                        listOf(
                            Res.string.action_backup,
                            Res.string.action_restore,
                            Res.string.playlist_imports_title,
                            Res.string.import_provider_spotify,
                            Res.string.import_provider_apple_music,
                            Res.string.import_provider_deezer,
                            Res.string.import_provider_tidal,
                            Res.string.import_provider_amazon,
                            Res.string.import_provider_youtube,
                        )
                    }

                    SettingsPageId.ANDROID_AUTO -> {
                        listOf(
                            Res.string.android_auto_templates,
                            Res.string.android_auto_pinned_playlists,
                            Res.string.android_auto_pinned_playlist_mode,
                            Res.string.android_auto_song_playback_mode,
                            Res.string.android_auto_voice_search_name_conflict,
                            Res.string.android_auto_quick_add_playlist,
                        )
                    }

                    SettingsPageId.LIVE_UPDATES -> {
                        listOf(
                            Res.string.live_updates_enable,
                            Res.string.live_updates_playback_capsule,
                            Res.string.live_updates_chip_mode,
                            Res.string.live_updates_lyric_source,
                            Res.string.live_updates_sleep_timer,
                            Res.string.live_updates_progress_tasks,
                            Res.string.live_updates_open_system_settings,
                        )
                    }

                    SettingsPageId.UPDATES -> {
                        listOf(
                            Res.string.updates_auto_check,
                            Res.string.updates_notifications,
                            Res.string.updates_changelogs,
                            Res.string.updates_check,
                        )
                    }

                    SettingsPageId.EQUALIZER -> {
                        listOf(
                            Res.string.metroeq_presets,
                            Res.string.metroeq_profiles,
                            Res.string.equalizer_create_custom,
                            Res.string.import_profile,
                            Res.string.eq_wizard,
                            Res.string.import_from_file,
                        )
                    }

                    SettingsPageId.DEVTOOLS -> {
                        buildList {
                            if (host.platform != SettingsPlatform.IOS) {
                                addAll(
                                    listOf(
                                        Res.string.crash_logs,
                                        Res.string.device_connect_title,
                                    ),
                                )
                            }
                            addAll(
                                listOf(
                                    Res.string.devtools_playback_client,
                                    Res.string.devtools_playback_client_automatic,
                                    Res.string.devtools_playback_client_sabr_first,
                                ),
                            )
                            if (host.platform == SettingsPlatform.ANDROID) {
                                addAll(
                                    listOf(
                                        Res.string.devtools_playback_benchmark_title,
                                        Res.string.devtools_playback_direct_clients,
                                        Res.string.devtools_playback_sabr_clients,
                                    ),
                                )
                            }
                        }
                    }

                    SettingsPageId.ABOUT -> {
                        listOf(
                            Res.string.credits_evolved_section,
                            Res.string.credits_evolved_maintainer,
                            Res.string.credits_creator_section,
                            Res.string.credits_collaborators_section,
                            Res.string.brand_github,
                            Res.string.brand_discord,
                            Res.string.brand_telegram,
                            Res.string.credits_license_name,
                            Res.string.sponsor_developer,
                            Res.string.open_website,
                        )
                    }

                    else -> {
                        emptyList()
                    }
                }
            builder.customPage(id, title, subtitle, icon, tone, labels.map { stringResource(it) })
        }
    }

    val iconStyle = Settings.shared.iconStyle

    customPage(
        SettingsPageId.EQUALIZER,
        stringResource(Res.string.metroeq),
        stringResource(Res.string.settings_equalizer_overview),
        styledIcon(iconStyle, MetrolistIcons.Outlined.BarChart, MetrolistIcons.Filled.BarChart, MetrolistIcons.Rounded.BarChart),
        SettingsTone.PURPLE,
    )
    customPage(
        SettingsPageId.ANDROID_AUTO,
        stringResource(Res.string.android_auto_title),
        stringResource(Res.string.settings_android_auto_overview),
        styledIcon(
            iconStyle,
            MetrolistIcons.Outlined.DirectionsCar,
            MetrolistIcons.Filled.DirectionsCar,
            MetrolistIcons.Rounded.DirectionsCar,
        ),
        SettingsTone.ORANGE,
    )
    customPage(
        SettingsPageId.LIVE_UPDATES,
        stringResource(Res.string.live_updates_title),
        stringResource(Res.string.settings_live_updates_overview),
        styledIcon(
            iconStyle,
            MetrolistIcons.Outlined.MusicNote,
            MetrolistIcons.Filled.MusicNote,
            MetrolistIcons.Rounded.MusicNote,
        ),
        SettingsTone.BLUE,
    )
    customPage(
        SettingsPageId.STORAGE,
        stringResource(Res.string.storage),
        host.storageSummary,
        styledIcon(iconStyle, MetrolistIcons.Outlined.Storage, MetrolistIcons.Filled.Storage, MetrolistIcons.Rounded.Storage),
        SettingsTone.GOLD,
    )
    customPage(
        SettingsPageId.BACKUP_RESTORE,
        stringResource(Res.string.backup_restore_title),
        stringResource(Res.string.settings_backup_restore_description),
        styledIcon(
            iconStyle,
            MetrolistIcons.Outlined.SettingsBackupRestore,
            MetrolistIcons.Filled.SettingsBackupRestore,
            MetrolistIcons.Rounded.SettingsBackupRestore,
        ),
        SettingsTone.GOLD,
    )
    customPage(
        SettingsPageId.UPDATES,
        stringResource(Res.string.settings_updates_title),
        settingsPageSubtitle(stringResource(Res.string.settings_updates_overview), host.updateSummary),
        styledIcon(iconStyle, MetrolistIcons.Outlined.Update, MetrolistIcons.Filled.Update, MetrolistIcons.Rounded.Update),
        SettingsTone.GREEN,
    )
    customPage(
        SettingsPageId.DEVTOOLS,
        stringResource(Res.string.devtools_title),
        stringResource(Res.string.settings_devtools_overview),
        styledIcon(iconStyle, MetrolistIcons.Outlined.Settings, MetrolistIcons.Filled.Settings, MetrolistIcons.Rounded.Settings),
        SettingsTone.NEUTRAL,
    )
    customPage(
        SettingsPageId.ABOUT,
        stringResource(Res.string.settings_about_title),
        stringResource(Res.string.settings_about_overview),
        styledIcon(iconStyle, MetrolistIcons.Outlined.Info, MetrolistIcons.Filled.Info, MetrolistIcons.Rounded.Info),
        SettingsTone.PURPLE,
    )
    customPage(
        SettingsPageId.UPDATE_DETAILS,
        stringResource(Res.string.updates_title),
        stringResource(Res.string.settings_release_overview),
        styledIcon(iconStyle, MetrolistIcons.Outlined.Update, MetrolistIcons.Filled.Update, MetrolistIcons.Rounded.Update),
        SettingsTone.NEUTRAL,
    )
    customPage(
        SettingsPageId.PLAYBACK_BENCHMARK,
        stringResource(Res.string.devtools_playback_benchmark_title),
        stringResource(Res.string.devtools_playback_benchmark_description),
        styledIcon(iconStyle, MetrolistIcons.Outlined.Settings, MetrolistIcons.Filled.Settings, MetrolistIcons.Rounded.Settings),
        SettingsTone.NEUTRAL,
    )
    customPage(
        SettingsPageId.SUPPORTED_LINKS,
        stringResource(Res.string.settings_open_supported_links_title),
        stringResource(Res.string.settings_supported_links_overview),
        styledIcon(iconStyle, MetrolistIcons.Outlined.AddLink, MetrolistIcons.Filled.AddLink, MetrolistIcons.Rounded.AddLink),
        SettingsTone.BLUE,
    )

    builder.rootGroup(
        stringResource(Res.string.settings_interface),
        SettingsPageId.APPEARANCE,
        SettingsPageId.CONTENT,
    )
    builder.rootGroup(
        stringResource(Res.string.settings_playback),
        *listOf(
            SettingsPageId.PLAYER,
            SettingsPageId.LYRICS,
            SettingsPageId.LIVE_UPDATES,
        ).filter { it == SettingsPageId.PLAYER || it == SettingsPageId.LYRICS || it in host.availablePages }
            .toTypedArray(),
    )
    builder.rootGroup(stringResource(Res.string.settings_privacy_security), SettingsPageId.PRIVACY)
    builder.rootGroup(
        stringResource(Res.string.settings_storage_data),
        *listOf(SettingsPageId.STORAGE, SettingsPageId.BACKUP_RESTORE)
            .filter {
                it in host.availablePages
            }.toTypedArray(),
    )
    builder.rootGroup(
        stringResource(Res.string.settings_application_about),
        *listOf(
            SettingsPageId.UPDATES,
            SettingsPageId.ANDROID_AUTO,
            SettingsPageId.SUPPORTED_LINKS,
            SettingsPageId.ABOUT,
            SettingsPageId.DEVTOOLS,
        ).filter { it in host.availablePages }
            .toTypedArray(),
    )
    return organizeSettingsRegistry(builder.build())
}
