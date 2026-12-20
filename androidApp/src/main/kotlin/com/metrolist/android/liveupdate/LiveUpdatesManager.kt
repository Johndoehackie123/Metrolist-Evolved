/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.liveupdate

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.metrolist.android.MainActivity
import com.metrolist.android.R
import com.metrolist.android.playback.MusicService
import com.metrolist.android.utils.startActivitySafely
import com.metrolist.android.widget.EXTRA_WIDGET_COMMAND_TOKEN
import com.metrolist.android.widget.MusicWidgetReceiver
import com.metrolist.android.widget.WIDGET_COMMAND_TOKEN
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.LiveUpdateChipMode
import com.metrolist.shared.settings.Settings
import java.util.Locale
import android.provider.Settings as AndroidSettings

data class PlaybackLiveUpdateInput(
    val songId: String,
    val songTitle: String,
    val artistName: String,
    val isPlaying: Boolean,
    val positionMs: Long,
    val durationMs: Long,
    val playbackSpeed: Float,
    val activeLyricLine: String?,
    val nextLyricLine: String?,
    val sleepTimer: SleepTimerState,
)

enum class LiveUpdateSystemStatus {
    READY,
    NEEDS_NOTIFICATION_PERMISSION,
    PROMOTION_DISABLED_IN_SETTINGS,
    ENHANCED_ONGOING_FALLBACK,
}

object LiveUpdatesManager {
    const val PLAYBACK_LIVE_CHANNEL_ID = "playback_live_updates"
    const val PLAYBACK_LIVE_NOTIFICATION_ID = 1_850
    const val UPDATE_DOWNLOAD_NOTIFICATION_ID = 1_403

    const val ACTION_DISMISS_LIVE_UPDATE = "com.metrolist.android.action.DISMISS_LIVE_UPDATE"
    const val ACTION_CANCEL_SLEEP_TIMER = "com.metrolist.android.action.CANCEL_SLEEP_TIMER"
    const val EXTRA_DISMISSED_SESSION_KEY = "extra_dismissed_session_key"

    private const val ACTION_PROMOTION_SETTINGS = "android.settings.APP_NOTIFICATION_PROMOTION_SETTINGS"
    private const val MAX_CHIP_TEXT_LENGTH = 14
    private const val COMPACT_CHIP_TEXT_LENGTH = 7

    @Volatile
    private var dismissedSessionKey: String? = null

    private fun Context.stringOrDefault(
        resId: Int,
        fallback: String,
    ): String =
        runCatching { getString(resId) }.getOrDefault(fallback)

    private fun Context.stringOrDefault(
        resId: Int,
        arg: Any,
        fallback: String,
    ): String =
        runCatching { getString(resId, arg) }.getOrDefault(fallback)

    fun ensurePlaybackChannel(context: Context) {
        NotificationManagerCompat.from(context).createNotificationChannel(
            NotificationChannelCompat
                .Builder(PLAYBACK_LIVE_CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName(context.stringOrDefault(R.string.live_updates_channel_playback, "Playback & Sleep Timer Live Updates"))
                .setDescription(
                    context.stringOrDefault(
                        R.string.live_updates_channel_playback_desc,
                        "Promoted status bar capsules for synced lyrics, track progress, and sleep timer countdowns",
                    ),
                ).build(),
        )
    }

    fun hasNotificationPermission(context: Context): Boolean {
        val granted =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun supportsStatusBarPromotion(): Boolean = Build.VERSION.SDK_INT >= 36

    fun canPostPromotedNotifications(context: Context): Boolean =
        if (supportsStatusBarPromotion()) {
            NotificationManagerCompat.from(context).canPostPromotedNotifications()
        } else {
            false
        }

    fun resolveSystemStatus(context: Context): LiveUpdateSystemStatus {
        if (!hasNotificationPermission(context)) {
            return LiveUpdateSystemStatus.NEEDS_NOTIFICATION_PERMISSION
        }
        if (!supportsStatusBarPromotion()) {
            return LiveUpdateSystemStatus.ENHANCED_ONGOING_FALLBACK
        }
        return if (canPostPromotedNotifications(context)) {
            LiveUpdateSystemStatus.READY
        } else {
            LiveUpdateSystemStatus.PROMOTION_DISABLED_IN_SETTINGS
        }
    }

    fun openSystemPromotionSettings(context: Context) {
        if (supportsStatusBarPromotion()) {
            val promotionIntent =
                Intent(ACTION_PROMOTION_SETTINGS)
                    .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName)
            if (promotionIntent.resolveActivity(context.packageManager) != null) {
                runCatching {
                    context.startActivity(promotionIntent)
                    return
                }
            }
        }
        val notifIntent =
            Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName)
        if (notifIntent.resolveActivity(context.packageManager) != null) {
            runCatching {
                context.startActivity(notifIntent)
                return
            }
        }
        val appDetails =
            Intent(
                AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null),
            )
        context.startActivitySafely(appDetails)
    }

    fun markDismissed(sessionKey: String?) {
        if (!sessionKey.isNullOrBlank()) {
            dismissedSessionKey = sessionKey
        }
    }

    fun resetDismissedSession() {
        dismissedSessionKey = null
    }

    internal fun isSessionDismissed(sessionKey: String): Boolean = dismissedSessionKey == sessionKey

    internal fun computeSessionKey(input: PlaybackLiveUpdateInput): String {
        val timerPart =
            when {
                !input.sleepTimer.isActive -> "none"
                input.sleepTimer.stopAfterCurrentSong -> "song"
                input.sleepTimer.stopAtEndOfPlaylist -> "playlist"
                input.sleepTimer.totalDurationMs != null -> "countdown:${input.sleepTimer.totalDurationMs}"
                else -> "active"
            }
        return "${input.songId}|$timerPart"
    }

    fun applyTaskProgressLiveUpdate(
        builder: NotificationCompat.Builder,
        current: Int,
        max: Int,
        indeterminate: Boolean,
        shortStatus: String? = null,
        enabled: Boolean = Settings.shared.liveUpdatesEnabled && Settings.shared.liveUpdatesProgressTasks,
    ): NotificationCompat.Builder {
        builder.setProgress(max, current, indeterminate)
        if (!enabled) return builder

        builder
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .setShowWhen(false)

        if (!shortStatus.isNullOrBlank()) {
            builder.setShortCriticalText(compactStatusChip(shortStatus))
        } else if (!indeterminate && max > 0) {
            val pct = ((current.coerceIn(0, max).toLong() * 100L) / max.toLong()).coerceIn(0L, 100L)
            builder.setShortCriticalText("$pct%")
        }

        if (!indeterminate && max > 0) {
            val scaledMax = max.coerceIn(1, 10_000)
            val scaledCurrent =
                if (max <= 10_000) {
                    current.coerceIn(0, max)
                } else {
                    ((current.coerceIn(0, max).toLong() * scaledMax.toLong()) / max.toLong()).toInt()
                }
            builder.setStyle(
                NotificationCompat
                    .ProgressStyle()
                    .setStyledByProgress(true)
                    .setProgress(scaledCurrent)
                    .setProgressSegments(
                        listOf(NotificationCompat.ProgressStyle.Segment(scaledMax)),
                    ),
            )
        }
        return builder
    }

    @SuppressLint("MissingPermission")
    fun syncPlaybackLiveUpdate(
        context: Context,
        input: PlaybackLiveUpdateInput?,
        nowWallClockMs: Long = System.currentTimeMillis(),
    ) {
        val settings = Settings.shared
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (!settings.liveUpdatesEnabled || !hasNotificationPermission(context) || input == null) {
            nm.cancel(PLAYBACK_LIVE_NOTIFICATION_ID)
            return
        }

        val showSleepTimer = settings.liveUpdatesSleepTimer && input.sleepTimer.isActive
        val showPlaybackCapsule = settings.liveUpdatesPlaybackCapsule && input.isPlaying

        if (!showSleepTimer && !showPlaybackCapsule) {
            nm.cancel(PLAYBACK_LIVE_NOTIFICATION_ID)
            return
        }

        val sessionKey = computeSessionKey(input)
        if (isSessionDismissed(sessionKey)) {
            nm.cancel(PLAYBACK_LIVE_NOTIFICATION_ID)
            return
        }

        ensurePlaybackChannel(context)
        val notification =
            buildPlaybackNotification(
                context = context,
                input = input,
                sessionKey = sessionKey,
                showSleepTimer = showSleepTimer,
                chipMode = settings.liveUpdatesChipMode,
                nowWallClockMs = nowWallClockMs,
            )
        nm.notify(PLAYBACK_LIVE_NOTIFICATION_ID, notification)
    }

    fun cancelPlaybackLiveUpdate(context: Context) {
        context.getSystemService(NotificationManager::class.java)?.cancel(PLAYBACK_LIVE_NOTIFICATION_ID)
    }

    internal fun buildPlaybackNotification(
        context: Context,
        input: PlaybackLiveUpdateInput,
        sessionKey: String,
        showSleepTimer: Boolean,
        chipMode: LiveUpdateChipMode,
        nowWallClockMs: Long = System.currentTimeMillis(),
    ): Notification {
        val openPlayerIntent =
            PendingIntent.getActivity(
                context,
                PLAYBACK_LIVE_NOTIFICATION_ID,
                Intent(context, MainActivity::class.java).apply {
                    action = MusicService.ACTION_OPEN_PLAYER
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val dismissIntent =
            PendingIntent.getService(
                context,
                PLAYBACK_LIVE_NOTIFICATION_ID + 1,
                Intent(context, MusicService::class.java).apply {
                    action = ACTION_DISMISS_LIVE_UPDATE
                    putExtra(EXTRA_DISMISSED_SESSION_KEY, sessionKey)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val builder =
            NotificationCompat
                .Builder(context, PLAYBACK_LIVE_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(openPlayerIntent)
                .setDeleteIntent(dismissIntent)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setRequestPromotedOngoing(true)

        if (showSleepTimer && !input.isPlaying) {
            return configureSleepTimerOnlyNotification(context, builder, input.sleepTimer, input.songTitle, nowWallClockMs)
        }

        val timerRemainingMs = input.sleepTimer.remainingMs
        val timerTotalMs = input.sleepTimer.totalDurationMs
        if (showSleepTimer && timerRemainingMs != null && timerTotalMs != null) {
            // Active playback + active countdown sleep timer: combine live track/lyrics with timer progress & cancel action
            val remainingMs = timerRemainingMs.coerceAtLeast(0L)
            val totalMs = timerTotalMs.coerceAtLeast(1L)
            val elapsedTimerMs = (totalMs - remainingMs).coerceIn(0L, totalMs)
            val formattedRemaining = formatCompactDuration(remainingMs)
            val lyricLine = input.activeLyricLine?.takeIf { it.isNotBlank() }

            builder
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setContentTitle(
                    context.stringOrDefault(
                        R.string.live_updates_sleep_timer_title,
                        formattedRemaining,
                        "Sleep timer · $formattedRemaining",
                    ),
                ).setContentText(
                    lyricLine ?: "${input.songTitle} · ${input.artistName}",
                ).setSubText(input.songTitle)
                .setWhen(nowWallClockMs + remainingMs)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setShortCriticalText(formattedRemaining)

            val scaledTotal = 1_000
            val scaledProgress = ((elapsedTimerMs * scaledTotal) / totalMs).toInt().coerceIn(0, scaledTotal)
            builder.setProgress(scaledTotal, scaledProgress, false)
            builder.setStyle(
                NotificationCompat
                    .ProgressStyle()
                    .setStyledByProgress(true)
                    .setProgress(scaledProgress)
                    .setProgressSegments(listOf(NotificationCompat.ProgressStyle.Segment(scaledTotal))),
            )

            addPauseAction(context, builder)
            addCancelSleepTimerAction(context, builder)
            return builder.build()
        }

        // Active playback capsule (synced lyrics + track progress)
        val lyricLine = input.activeLyricLine?.takeIf { it.isNotBlank() }
        val subtitleParts =
            buildList {
                if (lyricLine != null) {
                    add(lyricLine)
                } else {
                    add(input.artistName)
                }
                if (showSleepTimer) {
                    when {
                        input.sleepTimer.stopAfterCurrentSong -> {
                            add(
                                context.stringOrDefault(
                                    R.string.live_updates_sleep_timer_end_song,
                                    "Stopping after current song",
                                ),
                            )
                        }

                        input.sleepTimer.stopAtEndOfPlaylist -> {
                            add(
                                context.stringOrDefault(
                                    R.string.live_updates_sleep_timer_end_playlist,
                                    "Stopping at end of playlist",
                                ),
                            )
                        }
                    }
                }
            }
        val primaryText = subtitleParts.joinToString(" · ")
        val chipText =
            resolvePlaybackChipText(
                chipMode = chipMode,
                activeLyric = lyricLine,
                songTitle = input.songTitle,
                positionMs = input.positionMs,
                durationMs = input.durationMs,
            )

        builder
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setContentTitle(input.songTitle)
            .setContentText(primaryText)
            .setSubText(if (lyricLine != null) input.artistName else null)
            .setShowWhen(false)
            .setShortCriticalText(chipText)

        if (input.durationMs > 0L) {
            val clampedPos = input.positionMs.coerceIn(0L, input.durationMs)
            val scaledMax = 1_000
            val scaledPos = ((clampedPos * scaledMax) / input.durationMs).toInt().coerceIn(0, scaledMax)
            builder.setProgress(scaledMax, scaledPos, false)
            builder.setStyle(
                NotificationCompat
                    .ProgressStyle()
                    .setStyledByProgress(true)
                    .setProgress(scaledPos)
                    .setProgressSegments(listOf(NotificationCompat.ProgressStyle.Segment(scaledMax))),
            )
        } else if (lyricLine != null && !input.nextLyricLine.isNullOrBlank()) {
            builder.setStyle(
                NotificationCompat
                    .BigTextStyle()
                    .bigText("$lyricLine\n${input.nextLyricLine}"),
            )
        }

        addPauseAction(context, builder)
        addNextAction(context, builder)
        if (showSleepTimer) {
            addCancelSleepTimerAction(context, builder)
        }
        return builder.build()
    }

    private fun configureSleepTimerOnlyNotification(
        context: Context,
        builder: NotificationCompat.Builder,
        sleepTimer: SleepTimerState,
        songTitle: String,
        nowWallClockMs: Long,
    ): Notification {
        val remainingMs = sleepTimer.remainingMs
        val totalMs = sleepTimer.totalDurationMs
        if (remainingMs != null && totalMs != null && totalMs > 0L) {
            val safeRemaining = remainingMs.coerceAtLeast(0L)
            val formattedRemaining = formatCompactDuration(safeRemaining)
            val scaledTotal = 1_000
            val scaledElapsed = (((totalMs - safeRemaining).coerceIn(0L, totalMs) * scaledTotal) / totalMs).toInt()
            builder
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setContentTitle(
                    context.stringOrDefault(
                        R.string.live_updates_sleep_timer_title,
                        formattedRemaining,
                        "Sleep timer · $formattedRemaining",
                    ),
                ).setContentText(
                    context.stringOrDefault(
                        R.string.live_updates_sleep_timer_subtitle_song,
                        songTitle,
                        "Pausing $songTitle when timer ends",
                    ),
                ).setWhen(nowWallClockMs + safeRemaining)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setShortCriticalText(formattedRemaining)
                .setProgress(scaledTotal, scaledElapsed, false)
                .setStyle(
                    NotificationCompat
                        .ProgressStyle()
                        .setStyledByProgress(true)
                        .setProgress(scaledElapsed)
                        .setProgressSegments(listOf(NotificationCompat.ProgressStyle.Segment(scaledTotal))),
                )
        } else {
            val modeDescription =
                if (sleepTimer.stopAtEndOfPlaylist) {
                    context.stringOrDefault(R.string.live_updates_sleep_timer_end_playlist, "Stopping at end of playlist")
                } else {
                    context.stringOrDefault(R.string.live_updates_sleep_timer_end_song, "Stopping after current song")
                }
            val sleepTimerLabel = context.stringOrDefault(R.string.sleep_timer, "Sleep timer")
            builder
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setContentTitle(sleepTimerLabel)
                .setContentText(modeDescription)
                .setShowWhen(false)
                .setShortCriticalText(compactStatusChip(sleepTimerLabel))
        }
        addCancelSleepTimerAction(context, builder)
        return builder.build()
    }

    private fun addPauseAction(
        context: Context,
        builder: NotificationCompat.Builder,
    ) {
        val pauseIntent =
            PendingIntent.getService(
                context,
                PLAYBACK_LIVE_NOTIFICATION_ID + 2,
                Intent(context, MusicService::class.java).apply {
                    action = MusicWidgetReceiver.ACTION_PLAY_PAUSE
                    putExtra(EXTRA_WIDGET_COMMAND_TOKEN, WIDGET_COMMAND_TOKEN)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        builder.addAction(
            R.drawable.ic_notification_pause,
            context.stringOrDefault(R.string.pause, "Pause"),
            pauseIntent,
        )
    }

    private fun addNextAction(
        context: Context,
        builder: NotificationCompat.Builder,
    ) {
        val nextIntent =
            PendingIntent.getService(
                context,
                PLAYBACK_LIVE_NOTIFICATION_ID + 3,
                Intent(context, MusicService::class.java).apply {
                    action = MusicWidgetReceiver.ACTION_NEXT
                    putExtra(EXTRA_WIDGET_COMMAND_TOKEN, WIDGET_COMMAND_TOKEN)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        builder.addAction(
            R.drawable.ic_notification_skip_next,
            context.stringOrDefault(R.string.next, "Next"),
            nextIntent,
        )
    }

    private fun addCancelSleepTimerAction(
        context: Context,
        builder: NotificationCompat.Builder,
    ) {
        val cancelTimerIntent =
            PendingIntent.getService(
                context,
                PLAYBACK_LIVE_NOTIFICATION_ID + 4,
                Intent(context, MusicService::class.java).apply {
                    action = ACTION_CANCEL_SLEEP_TIMER
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        builder.addAction(
            R.drawable.ic_notification_close,
            context.stringOrDefault(R.string.sleep_timer_cancel, "Cancel timer"),
            cancelTimerIntent,
        )
    }

    internal fun resolvePlaybackChipText(
        chipMode: LiveUpdateChipMode,
        activeLyric: String?,
        songTitle: String,
        positionMs: Long,
        durationMs: Long,
    ): String =
        when (chipMode) {
            LiveUpdateChipMode.LYRICS_FIRST -> {
                val cleanLyric = activeLyric?.let(::compactLyricChip)
                if (!cleanLyric.isNullOrEmpty()) {
                    cleanLyric
                } else if (durationMs > 0L) {
                    "-${formatCompactDuration((durationMs - positionMs).coerceAtLeast(0L))}"
                } else {
                    compactStatusChip(songTitle)
                }
            }

            LiveUpdateChipMode.REMAINING_TIME -> {
                if (durationMs > 0L) {
                    "-${formatCompactDuration((durationMs - positionMs).coerceAtLeast(0L))}"
                } else {
                    formatCompactDuration(positionMs.coerceAtLeast(0L))
                }
            }

            LiveUpdateChipMode.ELAPSED_TIME -> {
                formatCompactDuration(positionMs.coerceAtLeast(0L))
            }

            LiveUpdateChipMode.SONG_TITLE -> {
                compactStatusChip(songTitle)
            }
        }

    internal fun compactLyricChip(line: String): String {
        val normalized = line.trim().replace(Regex("\\s+"), " ")
        if (normalized.isEmpty()) return ""
        return if (normalized.length <= MAX_CHIP_TEXT_LENGTH) {
            normalized
        } else {
            normalized.take(MAX_CHIP_TEXT_LENGTH - 1).trimEnd() + "…"
        }
    }

    internal fun compactStatusChip(text: String): String {
        val normalized = text.trim().replace(Regex("\\s+"), " ")
        if (normalized.isEmpty()) return ""
        return if (normalized.length <= COMPACT_CHIP_TEXT_LENGTH) {
            normalized
        } else if (normalized.length <= MAX_CHIP_TEXT_LENGTH) {
            normalized
        } else {
            normalized.take(MAX_CHIP_TEXT_LENGTH - 1).trimEnd() + "…"
        }
    }

    internal fun formatCompactDuration(ms: Long): String {
        val totalSeconds = (ms.coerceAtLeast(0L) + 500L) / 1_000L
        val hours = totalSeconds / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }
}
