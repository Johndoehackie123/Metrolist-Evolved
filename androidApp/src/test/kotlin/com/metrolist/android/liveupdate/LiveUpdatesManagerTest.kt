/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.liveupdate

import android.app.Notification
import androidx.core.app.NotificationCompat
import com.metrolist.android.R
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.LiveUpdateChipMode
import com.metrolist.shared.settings.Settings
import com.russhwolf.settings.MapSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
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
        // Lyrics first uses truncated lyric when present, falls back to remaining time when absent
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

        // Remaining & Elapsed modes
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

        // Song title mode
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
    }

    @Test
    fun buildPlaybackNotificationMeetsLiveUpdatePromotionCriteria() {
        val context = RuntimeEnvironment.getApplication()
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
            )
        val sessionKey = LiveUpdatesManager.computeSessionKey(input)
        val notification =
            LiveUpdatesManager.buildPlaybackNotification(
                context = context,
                input = input,
                sessionKey = sessionKey,
                showSleepTimer = false,
                chipMode = LiveUpdateChipMode.LYRICS_FIRST,
                nowWallClockMs = 1_000_000L,
            )

        // Ongoing + requested promotion + non-empty title + no RemoteViews + not colorized + not group summary
        assertTrue((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        assertTrue(notification.extras.getBoolean(NotificationCompat.EXTRA_REQUEST_PROMOTED_ONGOING))
        assertEquals("Midnight City", notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString())
        assertEquals("Waiting in a car", notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString())
        assertEquals("M83", notification.extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString())
        assertNotNull(notification.deleteIntent)
        assertEquals(2, notification.actions?.size)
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
                chipMode = LiveUpdateChipMode.LYRICS_FIRST,
                nowWallClockMs = 2_000_000L,
            )

        assertTrue((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        assertTrue(notification.extras.getBoolean(NotificationCompat.EXTRA_REQUEST_PROMOTED_ONGOING))
        assertTrue(notification.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER))
        assertEquals(2_300_000L, notification.`when`)
        assertEquals(2, notification.actions?.size)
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
