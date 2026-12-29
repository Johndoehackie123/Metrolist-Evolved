/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.liveupdate

import android.app.Notification
import android.graphics.Color
import androidx.core.app.NotificationCompat
import androidx.core.graphics.createBitmap
import com.metrolist.android.R
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.LiveUpdateAccentStyle
import com.metrolist.shared.settings.LiveUpdateActionPreset
import com.metrolist.shared.settings.LiveUpdateArtworkShape
import com.metrolist.shared.settings.LiveUpdateChipMode
import com.metrolist.shared.settings.LiveUpdateContentLayout
import com.metrolist.shared.settings.LiveUpdateNotificationMode
import com.metrolist.shared.settings.LiveUpdateProgressBarMode
import com.metrolist.shared.settings.Settings
import com.russhwolf.settings.MapSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34])
class LiveUpdatesManagerTest {
    @Before
    fun setUp() {
        Settings.replaceSharedForTest(Settings(MapSettings()))
        LiveUpdatesManager.resetDismissedSession()
    }

    @Test
    fun formatCompactDurationFormatsMinutesAndHoursCleanly() {
        assertEquals("0:00", LiveUpdatesManager.formatCompactDuration(0L))
        assertEquals("0:42", LiveUpdatesManager.formatCompactDuration(42_000L))
        assertEquals("3:05", LiveUpdatesManager.formatCompactDuration(185_000L))
        assertEquals("1:02:09", LiveUpdatesManager.formatCompactDuration(3_729_000L))
    }

    @Test
    fun resolvePlaybackChipTextHandlesAllChipModesAndFallbacks() {
        assertEquals(
            "Waiting in a…",
            LiveUpdatesManager.resolvePlaybackChipText(
                chipMode = LiveUpdateChipMode.LYRICS_FIRST,
                activeLyric = "Waiting in a car under city lights",
                songTitle = "Midnight City",
                positionMs = 60_000L,
                durationMs = 240_000L,
            ),
        )
        assertEquals(
            "-3:00",
            LiveUpdatesManager.resolvePlaybackChipText(
                chipMode = LiveUpdateChipMode.LYRICS_FIRST,
                activeLyric = null,
                songTitle = "Midnight City",
                positionMs = 60_000L,
                durationMs = 240_000L,
            ),
        )

        assertEquals(
            "-1:15",
            LiveUpdatesManager.resolvePlaybackChipText(
                chipMode = LiveUpdateChipMode.REMAINING_TIME,
                activeLyric = "Hello",
                songTitle = "Midnight City",
                positionMs = 165_000L,
                durationMs = 240_000L,
            ),
        )
        assertEquals(
            "2:45",
            LiveUpdatesManager.resolvePlaybackChipText(
                chipMode = LiveUpdateChipMode.ELAPSED_TIME,
                activeLyric = "Hello",
                songTitle = "Midnight City",
                positionMs = 165_000L,
                durationMs = 240_000L,
            ),
        )

        assertEquals(
            "Midnight City",
            LiveUpdatesManager.resolvePlaybackChipText(
                chipMode = LiveUpdateChipMode.SONG_TITLE,
                activeLyric = "Hello",
                songTitle = "Midnight City",
                positionMs = 165_000L,
                durationMs = 240_000L,
            ),
        )

        assertEquals(
            "M83 - Midnigh…",
            LiveUpdatesManager.resolvePlaybackChipText(
                chipMode = LiveUpdateChipMode.ARTIST_AND_SONG,
                activeLyric = "Hello",
                songTitle = "Midnight City",
                artistName = "M83",
                positionMs = 60_000L,
                durationMs = 240_000L,
            ),
        )

        assertEquals(
            "50%",
            LiveUpdatesManager.resolvePlaybackChipText(
                chipMode = LiveUpdateChipMode.PROGRESS_PERCENT,
                activeLyric = "Hello",
                songTitle = "Midnight City",
                positionMs = 120_000L,
                durationMs = 240_000L,
            ),
        )
    }

    @Test
    fun buildPlaybackNotificationSupportsMediaStyleAndPromotedCapsuleModes() {
        val context = RuntimeEnvironment.getApplication()
        val art = createBitmap(64, 64).apply { eraseColor(Color.MAGENTA) }
        val input =
            PlaybackLiveUpdateInput(
                songId = "song-1",
                songTitle = "Midnight City",
                artistName = "M83",
                isPlaying = true,
                positionMs = 120_000L,
                durationMs = 240_000L,
                playbackSpeed = 1f,
                activeLyricLine = "Waiting in a car",
                nextLyricLine = "Waiting for a ride in the dark",
                sleepTimer = SleepTimerState(),
                artworkBitmap = art,
                accentColorArgb = Color.MAGENTA,
                isLiked = true,
            )
        val sessionKey = LiveUpdatesManager.computeSessionKey(input)

        val mediaCompanion =
            LiveUpdatesManager.buildPlaybackNotification(
                context = context,
                input = input,
                sessionKey = sessionKey,
                showSleepTimer = false,
                styleConfig =
                    LiveUpdateStyleConfig(
                        notificationMode = LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION,
                        contentLayout = LiveUpdateContentLayout.NOW_PLAYING_LYRICS,
                        actionPreset = LiveUpdateActionPreset.FULL_MEDIA,
                    ),
                nowWallClockMs = 1_000_000L,
            )

        assertTrue((mediaCompanion.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        assertTrue(mediaCompanion.extras.getBoolean(NotificationCompat.EXTRA_REQUEST_PROMOTED_ONGOING))
        assertEquals("Midnight City", mediaCompanion.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString())
        assertEquals("Waiting in a car", mediaCompanion.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString())
        assertEquals("M83", mediaCompanion.extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString())
        assertNotNull(mediaCompanion.deleteIntent)
        assertEquals(4, mediaCompanion.actions?.size)

        val lyricsHeroCapsule =
            LiveUpdatesManager.buildPlaybackNotification(
                context = context,
                input = input,
                sessionKey = sessionKey,
                showSleepTimer = false,
                styleConfig =
                    LiveUpdateStyleConfig(
                        notificationMode = LiveUpdateNotificationMode.PROMOTED_CAPSULE,
                        contentLayout = LiveUpdateContentLayout.LYRICS_HERO,
                        actionPreset = LiveUpdateActionPreset.PAUSE_NEXT,
                        artworkShape = LiveUpdateArtworkShape.HIDDEN,
                        accentStyle = LiveUpdateAccentStyle.MONOCHROME,
                        progressBarMode = LiveUpdateProgressBarMode.STYLED_SEGMENTS,
                    ),
                nowWallClockMs = 1_000_000L,
            )

        assertEquals("Waiting in a car", lyricsHeroCapsule.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString())
        assertEquals("Midnight City · M83", lyricsHeroCapsule.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString())
        assertEquals(2, lyricsHeroCapsule.actions?.size)
        assertEquals(0, lyricsHeroCapsule.color)
    }

    @Test
    fun unifiedMediaPlayerModeDecoratesMediaSessionNotificationWithoutPostingDuplicate() {
        val context = RuntimeEnvironment.getApplication()
        Shadows.shadowOf(context).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        val settings = Settings.shared
        settings.liveUpdatesEnabled = true
        settings.liveUpdatesNotificationMode = LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER
        settings.liveUpdatesChipMode = LiveUpdateChipMode.LYRICS_FIRST

        val input =
            PlaybackLiveUpdateInput(
                songId = "song-u1",
                songTitle = "Digital Love",
                artistName = "Daft Punk",
                isPlaying = true,
                positionMs = 45_000L,
                durationMs = 300_000L,
                playbackSpeed = 1f,
                activeLyricLine = "Last night I had a dream about you",
                nextLyricLine = "In this dream I'm dancing right beside you",
                sleepTimer = SleepTimerState(),
                accentColorArgb = Color.CYAN,
            )

        var unifiedCallbackCount = 0
        LiveUpdatesManager.syncPlaybackLiveUpdate(
            context = context,
            input = input,
            settings = settings,
            onUnifiedStateChanged = { unifiedCallbackCount++ },
        )
        assertEquals(1, unifiedCallbackCount)

        val mediaNotification =
            NotificationCompat
                .Builder(context, "playback")
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Digital Love")
                .setContentText("Daft Punk")
                .build()

        val changed = LiveUpdatesManager.applyToMediaSessionNotification(context, mediaNotification, settings)
        assertTrue(changed)
        assertEquals(
            "Last night I…",
            mediaNotification.extras.getCharSequence(NotificationCompat.EXTRA_SHORT_CRITICAL_TEXT)?.toString(),
        )
        assertEquals(
            "Last night I had a dream about you",
            mediaNotification.extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString(),
        )
    }

    @Test
    fun shapeArtworkBitmapHandlesRoundedCircleSquareAndHidden() {
        val raw = createBitmap(120, 80).apply { eraseColor(Color.BLUE) }
        assertNull(LiveUpdatesManager.shapeArtworkBitmap(raw, LiveUpdateArtworkShape.HIDDEN))

        val square = LiveUpdatesManager.shapeArtworkBitmap(raw, LiveUpdateArtworkShape.SQUARE)
        assertNotNull(square)
        assertEquals(80, square?.width)
        assertEquals(80, square?.height)

        val circle = LiveUpdatesManager.shapeArtworkBitmap(raw, LiveUpdateArtworkShape.CIRCLE)
        assertNotNull(circle)
        assertEquals(80, circle?.width)

        val rounded = LiveUpdatesManager.shapeArtworkBitmap(raw, LiveUpdateArtworkShape.ROUNDED)
        assertNotNull(rounded)
        assertEquals(80, rounded?.width)
    }

    @Test
    fun buildPlaybackNotificationConfiguresSleepTimerCountdownChronometer() {
        val context = RuntimeEnvironment.getApplication()
        val input =
            PlaybackLiveUpdateInput(
                songId = "song-1",
                songTitle = "Starlight",
                artistName = "Muse",
                isPlaying = true,
                positionMs = 30_000L,
                durationMs = 240_000L,
                playbackSpeed = 1f,
                activeLyricLine = "Far away",
                nextLyricLine = null,
                sleepTimer =
                    SleepTimerState(
                        isActive = true,
                        remainingMs = 300_000L,
                        totalDurationMs = 600_000L,
                    ),
            )
        val notification =
            LiveUpdatesManager.buildPlaybackNotification(
                context = context,
                input = input,
                sessionKey = LiveUpdatesManager.computeSessionKey(input),
                showSleepTimer = true,
                styleConfig = LiveUpdateStyleConfig(actionPreset = LiveUpdateActionPreset.PAUSE_NEXT),
                nowWallClockMs = 2_000_000L,
            )

        assertTrue((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        assertTrue(notification.extras.getBoolean(NotificationCompat.EXTRA_REQUEST_PROMOTED_ONGOING))
        assertTrue(notification.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER))
        assertEquals(2_300_000L, notification.`when`)
        assertEquals(3, notification.actions?.size)
    }

    @Test
    fun dismissedSessionPreventsRepostUntilSongOrTimerChanges() {
        val input1 =
            PlaybackLiveUpdateInput(
                songId = "song-a",
                songTitle = "Track A",
                artistName = "Artist",
                isPlaying = true,
                positionMs = 10_000L,
                durationMs = 100_000L,
                playbackSpeed = 1f,
                activeLyricLine = null,
                nextLyricLine = null,
                sleepTimer = SleepTimerState(),
            )
        val key1 = LiveUpdatesManager.computeSessionKey(input1)
        assertFalse(LiveUpdatesManager.isSessionDismissed(key1))

        LiveUpdatesManager.markDismissed(key1)
        assertTrue(LiveUpdatesManager.isSessionDismissed(key1))

        val input2 = input1.copy(songId = "song-b")
        assertFalse(LiveUpdatesManager.isSessionDismissed(LiveUpdatesManager.computeSessionKey(input2)))
    }

    @Test
    fun applyTaskProgressLiveUpdatePromotesWhenEnabledAndSkipsWhenDisabled() {
        val context = RuntimeEnvironment.getApplication()

        val promoted =
            LiveUpdatesManager
                .applyTaskProgressLiveUpdate(
                    builder =
                        NotificationCompat
                            .Builder(context, "downloads")
                            .setSmallIcon(R.drawable.ic_notification)
                            .setContentTitle("Downloading"),
                    current = 45,
                    max = 100,
                    indeterminate = false,
                    shortStatus = "45%",
                    enabled = true,
                ).build()
        assertTrue((promoted.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        assertTrue(promoted.extras.getBoolean(NotificationCompat.EXTRA_REQUEST_PROMOTED_ONGOING))

        val unpromoted =
            LiveUpdatesManager
                .applyTaskProgressLiveUpdate(
                    builder =
                        NotificationCompat
                            .Builder(context, "downloads")
                            .setSmallIcon(R.drawable.ic_notification)
                            .setContentTitle("Paused"),
                    current = 45,
                    max = 100,
                    indeterminate = false,
                    shortStatus = null,
                    enabled = false,
                ).build()
        assertFalse(unpromoted.extras.getBoolean(NotificationCompat.EXTRA_REQUEST_PROMOTED_ONGOING))
    }
}
