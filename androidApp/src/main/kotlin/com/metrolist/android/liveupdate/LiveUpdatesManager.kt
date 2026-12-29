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
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.support.v4.media.session.MediaSessionCompat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.media.app.NotificationCompat.MediaStyle
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.toBitmap
import com.metrolist.android.MainActivity
import com.metrolist.android.R
import com.metrolist.android.playback.MusicService
import com.metrolist.android.ui.theme.extractThemeColor
import com.metrolist.android.utils.startActivitySafely
import com.metrolist.android.widget.EXTRA_WIDGET_COMMAND_TOKEN
import com.metrolist.android.widget.MusicWidgetReceiver
import com.metrolist.android.widget.WIDGET_COMMAND_TOKEN
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.LiveUpdateAccentStyle
import com.metrolist.shared.settings.LiveUpdateActionPreset
import com.metrolist.shared.settings.LiveUpdateArtworkShape
import com.metrolist.shared.settings.LiveUpdateChipMode
import com.metrolist.shared.settings.LiveUpdateContentLayout
import com.metrolist.shared.settings.LiveUpdateNotificationMode
import com.metrolist.shared.settings.LiveUpdateProgressBarMode
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SignatureTheme
import com.metrolist.shared.ui.theme.SignatureThemeCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.min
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
    val thumbnailUrl: String? = null,
    val artworkBitmap: Bitmap? = null,
    val accentColorArgb: Int? = null,
    val isLiked: Boolean = false,
    val canSkipPrevious: Boolean = true,
    val canSkipNext: Boolean = true,
    val mediaSessionToken: MediaSessionCompat.Token? = null,
)

data class LiveUpdateStyleConfig(
    val notificationMode: LiveUpdateNotificationMode = LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION,
    val contentLayout: LiveUpdateContentLayout = LiveUpdateContentLayout.NOW_PLAYING_LYRICS,
    val actionPreset: LiveUpdateActionPreset = LiveUpdateActionPreset.FULL_MEDIA,
    val artworkShape: LiveUpdateArtworkShape = LiveUpdateArtworkShape.ROUNDED,
    val accentStyle: LiveUpdateAccentStyle = LiveUpdateAccentStyle.DYNAMIC_ARTWORK,
    val progressBarMode: LiveUpdateProgressBarMode = LiveUpdateProgressBarMode.STYLED_SEGMENTS,
    val showNextLyric: Boolean = true,
    val showWhenPaused: Boolean = false,
    val chipMode: LiveUpdateChipMode = LiveUpdateChipMode.LYRICS_FIRST,
) {
    companion object {
        fun fromSettings(settings: Settings = Settings.shared): LiveUpdateStyleConfig =
            LiveUpdateStyleConfig(
                notificationMode = settings.liveUpdatesNotificationMode,
                contentLayout = settings.liveUpdatesContentLayout,
                actionPreset = settings.liveUpdatesActionPreset,
                artworkShape = settings.liveUpdatesArtworkShape,
                accentStyle = settings.liveUpdatesAccentStyle,
                progressBarMode = settings.liveUpdatesProgressBarMode,
                showNextLyric = settings.liveUpdatesShowNextLyric,
                showWhenPaused = settings.liveUpdatesShowWhenPaused,
                chipMode = settings.liveUpdatesChipMode,
            )
    }
}

data class ResolvedLiveUpdatePresentation(
    val title: String,
    val text: String,
    val subText: String?,
    val expandedText: String?,
    val chipText: String,
    val progressCurrent: Int?,
    val progressMax: Int?,
)

enum class LiveUpdateActionKind {
    LIKE,
    PREVIOUS,
    PLAY_PAUSE,
    NEXT,
    CANCEL_SLEEP_TIMER,
}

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
    private const val ARTWORK_SIZE_PX = 256

    @Volatile
    private var dismissedSessionKey: String? = null

    @Volatile
    private var latestUnifiedState: PlaybackLiveUpdateInput? = null

    @Volatile
    private var cachedArtworkUrl: String? = null

    @Volatile
    private var cachedRawArtwork: Bitmap? = null

    @Volatile
    private var cachedArtworkAccentArgb: Int? = null

    @Volatile
    private var cachedShapedKey: Pair<String, LiveUpdateArtworkShape>? = null

    @Volatile
    private var cachedShapedBitmap: Bitmap? = null

    private fun Context.stringOrDefault(
        resId: Int,
        fallback: String,
    ): String = runCatching { getString(resId) }.getOrDefault(fallback)

    private fun Context.stringOrDefault(
        resId: Int,
        arg: Any,
        fallback: String,
    ): String = runCatching { getString(resId, arg) }.getOrDefault(fallback)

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

    suspend fun resolveArtworkAndAccent(
        context: Context,
        thumbnailUrl: String?,
        artworkShape: LiveUpdateArtworkShape,
    ): Pair<Bitmap?, Int?> {
        if (thumbnailUrl.isNullOrBlank()) {
            return null to null
        }
        val raw =
            if (thumbnailUrl == cachedArtworkUrl && cachedRawArtwork != null) {
                cachedRawArtwork
            } else {
                val loaded =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            val request =
                                ImageRequest
                                    .Builder(context)
                                    .data(thumbnailUrl)
                                    .size(ARTWORK_SIZE_PX, ARTWORK_SIZE_PX)
                                    .allowHardware(false)
                                    .crossfade(false)
                                    .build()
                            val result = context.imageLoader.execute(request)
                            result.image?.toBitmap()
                        }.getOrNull()
                    }
                cachedArtworkUrl = thumbnailUrl
                cachedRawArtwork = loaded
                cachedArtworkAccentArgb =
                    loaded?.let { bmp ->
                        withContext(Dispatchers.Default) {
                            runCatching { bmp.extractThemeColor().toArgb() }.getOrNull()
                        }
                    }
                cachedShapedKey = null
                cachedShapedBitmap = null
                loaded
            }
        val accent = cachedArtworkAccentArgb
        if (raw == null || artworkShape == LiveUpdateArtworkShape.HIDDEN) {
            return null to accent
        }
        val shapedKey = thumbnailUrl to artworkShape
        val shaped =
            if (cachedShapedKey == shapedKey && cachedShapedBitmap != null) {
                cachedShapedBitmap
            } else {
                withContext(Dispatchers.Default) {
                    shapeArtworkBitmap(raw, artworkShape)
                }.also {
                    cachedShapedKey = shapedKey
                    cachedShapedBitmap = it
                }
            }
        return shaped to accent
    }

    internal fun shapeArtworkBitmap(
        source: Bitmap,
        shape: LiveUpdateArtworkShape,
    ): Bitmap? {
        if (shape == LiveUpdateArtworkShape.HIDDEN) return null
        val edge = min(source.width, source.height).coerceIn(1, ARTWORK_SIZE_PX)
        val cropped =
            if (source.width == source.height && source.width <= ARTWORK_SIZE_PX) {
                source
            } else {
                val left = ((source.width - edge) / 2).coerceAtLeast(0)
                val top = ((source.height - edge) / 2).coerceAtLeast(0)
                val square = Bitmap.createBitmap(source, left, top, min(edge, source.width - left), min(edge, source.height - top))
                if (square.width > ARTWORK_SIZE_PX) square.scale(ARTWORK_SIZE_PX, ARTWORK_SIZE_PX, true) else square
            }
        if (shape == LiveUpdateArtworkShape.SQUARE) return cropped

        val size = cropped.width.coerceAtLeast(1)
        val output = createBitmap(size, size)
        val canvas = Canvas(output)
        val shader = BitmapShader(cropped, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                isFilterBitmap = true
                this.shader = shader
            }
        when (shape) {
            LiveUpdateArtworkShape.CIRCLE -> {
                val radius = size / 2f
                canvas.drawCircle(radius, radius, radius, paint)
            }

            LiveUpdateArtworkShape.ROUNDED -> {
                val corner = size * 0.20f
                canvas.drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), corner, corner, paint)
            }

            LiveUpdateArtworkShape.SQUARE,
            LiveUpdateArtworkShape.HIDDEN,
            -> {
                Unit
            }
        }
        return output
    }

    internal fun resolveAccentColorArgb(
        styleConfig: LiveUpdateStyleConfig,
        artworkAccentArgb: Int?,
        settings: Settings = Settings.shared,
    ): Int? =
        when (styleConfig.accentStyle) {
            LiveUpdateAccentStyle.DYNAMIC_ARTWORK -> {
                artworkAccentArgb ?: resolveAppThemeSeedArgb(settings)
            }

            LiveUpdateAccentStyle.APP_THEME -> {
                resolveAppThemeSeedArgb(settings)
            }

            LiveUpdateAccentStyle.MONOCHROME -> {
                null
            }
        }

    private fun resolveAppThemeSeedArgb(settings: Settings): Int {
        val signature = settings.signatureTheme
        if (signature != SignatureTheme.DYNAMIC) {
            SignatureThemeCatalog.firstOrNull { it.theme == signature }?.let { return it.seedColor.toArgb() }
        }
        val selected = settings.selectedThemeColor
        if (selected != 0L) {
            return Color(selected.toULong()).toArgb()
        }
        return Color(0xFF4285F4).toArgb()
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

    fun shouldUseUnifiedMediaPlayer(settings: Settings = Settings.shared): Boolean =
        settings.liveUpdatesEnabled &&
            settings.liveUpdatesNotificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER

    /**
     * Decorates the primary Media3 [Notification] in Unified Media Player mode so there is only ONE
     * media player notification that also carries Live Update status-bar chip text, synced lyric subtext,
     * sleep-timer countdown state, and custom accent tinting.
     *
     * Returns `true` when the unified Live Update metadata changed compared to the previous pass.
     */
    fun applyToMediaSessionNotification(
        context: Context,
        notification: Notification,
        settings: Settings = Settings.shared,
        nowWallClockMs: Long = System.currentTimeMillis(),
    ): Boolean {
        if (!shouldUseUnifiedMediaPlayer(settings)) return false
        val input = latestUnifiedState ?: return false
        val styleConfig = LiveUpdateStyleConfig.fromSettings(settings)
        val showSleepTimer = settings.liveUpdatesSleepTimer && input.sleepTimer.isActive
        val showPlayback = settings.liveUpdatesPlaybackCapsule && (input.isPlaying || styleConfig.showWhenPaused)
        if (!showSleepTimer && !showPlayback) return false

        val presentation =
            resolvePlaybackPresentation(
                context = context,
                input = input,
                showSleepTimer = showSleepTimer,
                styleConfig = styleConfig,
            )

        val previousChip = notification.extras.getCharSequence(NotificationCompat.EXTRA_SHORT_CRITICAL_TEXT)?.toString()
        val previousSubText = notification.extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()

        val lyricLine = input.activeLyricLine?.takeIf { it.isNotBlank() }
        val timerRemainingMs = input.sleepTimer.remainingMs
        val unifiedSubText =
            buildList {
                if (lyricLine != null && settings.liveUpdatesPlaybackCapsule) {
                    add(lyricLine)
                }
                if (showSleepTimer) {
                    if (timerRemainingMs != null) {
                        add(
                            context.stringOrDefault(
                                R.string.live_updates_sleep_timer_title,
                                formatCompactDuration(timerRemainingMs.coerceAtLeast(0L)),
                                "Sleep timer · ${formatCompactDuration(timerRemainingMs.coerceAtLeast(0L))}",
                            ),
                        )
                    } else if (input.sleepTimer.stopAfterCurrentSong) {
                        add(context.stringOrDefault(R.string.live_updates_sleep_timer_end_song, "Stopping after current song"))
                    } else if (input.sleepTimer.stopAtEndOfPlaylist) {
                        add(context.stringOrDefault(R.string.live_updates_sleep_timer_end_playlist, "Stopping at end of playlist"))
                    }
                }
            }.joinToString(" · ").ifBlank { presentation.subText }

        if (!unifiedSubText.isNullOrBlank()) {
            notification.extras.putCharSequence(Notification.EXTRA_SUB_TEXT, unifiedSubText)
        }
        notification.extras.putCharSequence(NotificationCompat.EXTRA_SHORT_CRITICAL_TEXT, presentation.chipText)
        if (Build.VERSION.SDK_INT >= 36) {
            notification.extras.putBoolean(NotificationCompat.EXTRA_REQUEST_PROMOTED_ONGOING, true)
            runCatching {
                Notification.Builder
                    .recoverBuilder(context, notification)
                    .setShortCriticalText(presentation.chipText)
                    .apply {
                        if (!unifiedSubText.isNullOrBlank()) {
                            setSubText(unifiedSubText)
                        }
                    }.build()
            }.getOrNull()?.let { rebuilt ->
                notification.extras.putAll(rebuilt.extras)
            }
        }

        resolveAccentColorArgb(styleConfig, input.accentColorArgb, settings)?.let { color ->
            notification.color = color
        }

        if (showSleepTimer && timerRemainingMs != null && !input.isPlaying) {
            notification.`when` = nowWallClockMs + timerRemainingMs.coerceAtLeast(0L)
        }

        return previousChip != presentation.chipText || previousSubText != unifiedSubText
    }

    @SuppressLint("MissingPermission")
    fun syncPlaybackLiveUpdate(
        context: Context,
        input: PlaybackLiveUpdateInput?,
        settings: Settings = Settings.shared,
        nowWallClockMs: Long = System.currentTimeMillis(),
        onUnifiedStateChanged: (() -> Unit)? = null,
    ) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (!settings.liveUpdatesEnabled || !hasNotificationPermission(context) || input == null) {
            latestUnifiedState = null
            nm.cancel(PLAYBACK_LIVE_NOTIFICATION_ID)
            return
        }

        val styleConfig = LiveUpdateStyleConfig.fromSettings(settings)
        if (styleConfig.notificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER) {
            val prev = latestUnifiedState
            latestUnifiedState = input
            // Ensure no duplicate companion notification remains visible when Unified Media Player is active
            nm.cancel(PLAYBACK_LIVE_NOTIFICATION_ID)
            val meaningfulChange =
                prev == null ||
                    prev.songId != input.songId ||
                    prev.activeLyricLine != input.activeLyricLine ||
                    prev.isPlaying != input.isPlaying ||
                    prev.isLiked != input.isLiked ||
                    prev.sleepTimer.isActive != input.sleepTimer.isActive ||
                    (
                        styleConfig.chipMode in
                            setOf(
                                LiveUpdateChipMode.REMAINING_TIME,
                                LiveUpdateChipMode.ELAPSED_TIME,
                                LiveUpdateChipMode.PROGRESS_PERCENT,
                            ) &&
                            (prev.positionMs / 1_000L) != (input.positionMs / 1_000L)
                    )
            if (meaningfulChange) {
                onUnifiedStateChanged?.invoke()
            }
            return
        }

        latestUnifiedState = null
        val showSleepTimer = settings.liveUpdatesSleepTimer && input.sleepTimer.isActive
        val showPlaybackCapsule =
            settings.liveUpdatesPlaybackCapsule && (input.isPlaying || styleConfig.showWhenPaused)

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
                styleConfig = styleConfig,
                nowWallClockMs = nowWallClockMs,
            )
        nm.notify(PLAYBACK_LIVE_NOTIFICATION_ID, notification)
    }

    @SuppressLint("MissingPermission")
    fun postPreviewTestNotification(
        context: Context,
        input: PlaybackLiveUpdateInput,
        styleConfig: LiveUpdateStyleConfig,
        showSleepTimer: Boolean,
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        val nm = context.getSystemService(NotificationManager::class.java) ?: return false
        ensurePlaybackChannel(context)
        val effectiveConfig =
            if (styleConfig.notificationMode == LiveUpdateNotificationMode.UNIFIED_MEDIA_PLAYER) {
                styleConfig.copy(notificationMode = LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION)
            } else {
                styleConfig
            }
        val notification =
            buildPlaybackNotification(
                context = context,
                input = input,
                sessionKey = "preview-test",
                showSleepTimer = showSleepTimer,
                styleConfig = effectiveConfig,
            )
        nm.notify(PLAYBACK_LIVE_NOTIFICATION_ID, notification)
        return true
    }

    fun cancelPlaybackLiveUpdate(context: Context) {
        latestUnifiedState = null
        context.getSystemService(NotificationManager::class.java)?.cancel(PLAYBACK_LIVE_NOTIFICATION_ID)
    }

    internal fun buildPlaybackNotification(
        context: Context,
        input: PlaybackLiveUpdateInput,
        sessionKey: String,
        showSleepTimer: Boolean,
        chipMode: LiveUpdateChipMode,
        nowWallClockMs: Long = System.currentTimeMillis(),
    ): Notification =
        buildPlaybackNotification(
            context = context,
            input = input,
            sessionKey = sessionKey,
            showSleepTimer = showSleepTimer,
            styleConfig = LiveUpdateStyleConfig.fromSettings().copy(chipMode = chipMode),
            nowWallClockMs = nowWallClockMs,
        )

    internal fun buildPlaybackNotification(
        context: Context,
        input: PlaybackLiveUpdateInput,
        sessionKey: String,
        showSleepTimer: Boolean,
        styleConfig: LiveUpdateStyleConfig,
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

        val isOngoing = input.isPlaying || showSleepTimer
        val builder =
            NotificationCompat
                .Builder(context, PLAYBACK_LIVE_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentIntent(openPlayerIntent)
                .setDeleteIntent(dismissIntent)
                .setOngoing(isOngoing)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setRequestPromotedOngoing(true)

        val artwork =
            if (styleConfig.artworkShape == LiveUpdateArtworkShape.HIDDEN) {
                null
            } else {
                input.artworkBitmap
            }
        if (artwork != null) {
            builder.setLargeIcon(artwork)
        }

        resolveAccentColorArgb(styleConfig, input.accentColorArgb)?.let { accent ->
            builder.setColor(accent)
        }

        if (showSleepTimer && !input.isPlaying && !styleConfig.showWhenPaused) {
            return configureSleepTimerOnlyNotification(
                context = context,
                builder = builder,
                sleepTimer = input.sleepTimer,
                songTitle = input.songTitle,
                progressBarMode = styleConfig.progressBarMode,
                nowWallClockMs = nowWallClockMs,
            )
        }

        val presentation =
            resolvePlaybackPresentation(
                context = context,
                input = input,
                showSleepTimer = showSleepTimer,
                styleConfig = styleConfig,
            )

        val timerRemainingMs = input.sleepTimer.remainingMs
        val timerTotalMs = input.sleepTimer.totalDurationMs
        val isCountdownTimerActive = showSleepTimer && timerRemainingMs != null && timerTotalMs != null

        builder
            .setContentTitle(presentation.title)
            .setContentText(presentation.text)
            .setSubText(presentation.subText)
            .setShortCriticalText(presentation.chipText)

        if (isCountdownTimerActive) {
            val remainingMs = timerRemainingMs.coerceAtLeast(0L)
            builder
                .setCategory(
                    if (styleConfig.notificationMode == LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION) {
                        NotificationCompat.CATEGORY_TRANSPORT
                    } else {
                        NotificationCompat.CATEGORY_PROGRESS
                    },
                ).setWhen(nowWallClockMs + remainingMs)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        } else {
            builder
                .setCategory(
                    if (styleConfig.notificationMode == LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION) {
                        NotificationCompat.CATEGORY_TRANSPORT
                    } else {
                        NotificationCompat.CATEGORY_STATUS
                    },
                ).setShowWhen(false)
        }

        val progressCurrent = presentation.progressCurrent
        val progressMax = presentation.progressMax
        val useMediaStyle = styleConfig.notificationMode == LiveUpdateNotificationMode.MEDIA_STYLE_COMPANION

        if (progressCurrent != null && progressMax != null && styleConfig.progressBarMode != LiveUpdateProgressBarMode.HIDDEN) {
            builder.setProgress(progressMax, progressCurrent, false)
            if (!useMediaStyle && styleConfig.progressBarMode == LiveUpdateProgressBarMode.STYLED_SEGMENTS) {
                builder.setStyle(
                    NotificationCompat
                        .ProgressStyle()
                        .setStyledByProgress(true)
                        .setProgress(progressCurrent)
                        .setProgressSegments(listOf(NotificationCompat.ProgressStyle.Segment(progressMax))),
                )
            } else if (!useMediaStyle && !presentation.expandedText.isNullOrBlank()) {
                builder.setStyle(NotificationCompat.BigTextStyle().bigText(presentation.expandedText))
            }
        } else if (!useMediaStyle && !presentation.expandedText.isNullOrBlank()) {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(presentation.expandedText))
        }

        val actions = resolveActionKinds(styleConfig.actionPreset, showSleepTimer, input.canSkipPrevious, input.canSkipNext)
        actions.forEach { actionKind ->
            when (actionKind) {
                LiveUpdateActionKind.LIKE -> addLikeAction(context, builder, input.isLiked)
                LiveUpdateActionKind.PREVIOUS -> addPreviousAction(context, builder)
                LiveUpdateActionKind.PLAY_PAUSE -> addPlayPauseAction(context, builder, input.isPlaying)
                LiveUpdateActionKind.NEXT -> addNextAction(context, builder)
                LiveUpdateActionKind.CANCEL_SLEEP_TIMER -> addCancelSleepTimerAction(context, builder)
            }
        }

        if (useMediaStyle) {
            val compactIndices = computeCompactActionIndices(actions)
            val mediaStyle =
                MediaStyle().also { style ->
                    if (compactIndices.isNotEmpty()) {
                        style.setShowActionsInCompactView(*compactIndices)
                    }
                    // Attach MediaSession token only when explicitly provided and not competing with the primary session card
                    input.mediaSessionToken?.let(style::setMediaSession)
                }
            builder.setStyle(mediaStyle)
        }

        return builder.build()
    }

    fun resolveActionKinds(
        preset: LiveUpdateActionPreset,
        showSleepTimer: Boolean,
        canSkipPrevious: Boolean = true,
        canSkipNext: Boolean = true,
    ): List<LiveUpdateActionKind> =
        buildList {
            when (preset) {
                LiveUpdateActionPreset.FULL_MEDIA -> {
                    add(LiveUpdateActionKind.LIKE)
                    if (canSkipPrevious) add(LiveUpdateActionKind.PREVIOUS)
                    add(LiveUpdateActionKind.PLAY_PAUSE)
                    if (canSkipNext) add(LiveUpdateActionKind.NEXT)
                }

                LiveUpdateActionPreset.TRANSPORT -> {
                    if (canSkipPrevious) add(LiveUpdateActionKind.PREVIOUS)
                    add(LiveUpdateActionKind.PLAY_PAUSE)
                    if (canSkipNext) add(LiveUpdateActionKind.NEXT)
                }

                LiveUpdateActionPreset.PAUSE_NEXT -> {
                    add(LiveUpdateActionKind.PLAY_PAUSE)
                    if (canSkipNext) add(LiveUpdateActionKind.NEXT)
                }

                LiveUpdateActionPreset.PAUSE_LIKE -> {
                    add(LiveUpdateActionKind.LIKE)
                    add(LiveUpdateActionKind.PLAY_PAUSE)
                    if (canSkipNext) add(LiveUpdateActionKind.NEXT)
                }

                LiveUpdateActionPreset.MINIMAL -> {
                    add(LiveUpdateActionKind.PLAY_PAUSE)
                }
            }
            if (showSleepTimer && size < 4) {
                add(LiveUpdateActionKind.CANCEL_SLEEP_TIMER)
            } else if (showSleepTimer) {
                set(lastIndex, LiveUpdateActionKind.CANCEL_SLEEP_TIMER)
            }
        }

    private fun computeCompactActionIndices(actions: List<LiveUpdateActionKind>): IntArray {
        if (actions.isEmpty()) return intArrayOf()
        if (actions.size <= 3) return IntArray(actions.size) { it }
        val playIndex = actions.indexOf(LiveUpdateActionKind.PLAY_PAUSE).takeIf { it >= 0 } ?: 0
        val prevOrLike =
            actions.indexOf(LiveUpdateActionKind.PREVIOUS).takeIf { it >= 0 }
                ?: actions.indexOf(LiveUpdateActionKind.LIKE).takeIf { it >= 0 }
        val nextOrTimer =
            actions.indexOf(LiveUpdateActionKind.NEXT).takeIf { it >= 0 }
                ?: actions.indexOf(LiveUpdateActionKind.CANCEL_SLEEP_TIMER).takeIf { it >= 0 }
        return listOfNotNull(prevOrLike, playIndex, nextOrTimer)
            .distinct()
            .sorted()
            .take(3)
            .toIntArray()
    }

    fun resolvePlaybackPresentation(
        context: Context,
        input: PlaybackLiveUpdateInput,
        showSleepTimer: Boolean,
        styleConfig: LiveUpdateStyleConfig,
    ): ResolvedLiveUpdatePresentation {
        val lyricLine = input.activeLyricLine?.takeIf { it.isNotBlank() }
        val nextLyric = input.nextLyricLine?.takeIf { it.isNotBlank() && styleConfig.showNextLyric }
        val timerRemainingMs = input.sleepTimer.remainingMs
        val timerTotalMs = input.sleepTimer.totalDurationMs

        if (showSleepTimer && timerRemainingMs != null && timerTotalMs != null) {
            val remainingMs = timerRemainingMs.coerceAtLeast(0L)
            val totalMs = timerTotalMs.coerceAtLeast(1L)
            val elapsedTimerMs = (totalMs - remainingMs).coerceIn(0L, totalMs)
            val formattedRemaining = formatCompactDuration(remainingMs)
            val scaledTotal = 1_000
            val scaledProgress = ((elapsedTimerMs * scaledTotal) / totalMs).toInt().coerceIn(0, scaledTotal)

            val title =
                when (styleConfig.contentLayout) {
                    LiveUpdateContentLayout.LYRICS_HERO -> {
                        lyricLine ?: context.stringOrDefault(
                            R.string.live_updates_sleep_timer_title,
                            formattedRemaining,
                            "Sleep timer · $formattedRemaining",
                        )
                    }

                    LiveUpdateContentLayout.NOW_PLAYING_LYRICS,
                    LiveUpdateContentLayout.CLASSIC_PLAYER,
                    -> {
                        context.stringOrDefault(
                            R.string.live_updates_sleep_timer_title,
                            formattedRemaining,
                            "Sleep timer · $formattedRemaining",
                        )
                    }
                }
            val text =
                when (styleConfig.contentLayout) {
                    LiveUpdateContentLayout.LYRICS_HERO -> "${input.songTitle} · ${input.artistName}"
                    LiveUpdateContentLayout.NOW_PLAYING_LYRICS -> lyricLine ?: "${input.songTitle} · ${input.artistName}"
                    LiveUpdateContentLayout.CLASSIC_PLAYER -> "${input.songTitle} · ${input.artistName}"
                }
            val subText =
                when (styleConfig.contentLayout) {
                    LiveUpdateContentLayout.LYRICS_HERO -> {
                        context.stringOrDefault(
                            R.string.live_updates_sleep_timer_title,
                            formattedRemaining,
                            "Sleep timer · $formattedRemaining",
                        )
                    }

                    LiveUpdateContentLayout.NOW_PLAYING_LYRICS -> {
                        input.songTitle
                    }

                    LiveUpdateContentLayout.CLASSIC_PLAYER -> {
                        lyricLine ?: input.artistName
                    }
                }
            val expanded =
                if (lyricLine != null && nextLyric != null) {
                    "$lyricLine\n$nextLyric"
                } else {
                    null
                }
            return ResolvedLiveUpdatePresentation(
                title = title,
                text = text,
                subText = subText,
                expandedText = expanded,
                chipText = formattedRemaining,
                progressCurrent = if (styleConfig.progressBarMode == LiveUpdateProgressBarMode.HIDDEN) null else scaledProgress,
                progressMax = if (styleConfig.progressBarMode == LiveUpdateProgressBarMode.HIDDEN) null else scaledTotal,
            )
        }

        val sleepStatusSuffix =
            if (showSleepTimer) {
                when {
                    input.sleepTimer.stopAfterCurrentSong -> {
                        context.stringOrDefault(R.string.live_updates_sleep_timer_end_song, "Stopping after current song")
                    }

                    input.sleepTimer.stopAtEndOfPlaylist -> {
                        context.stringOrDefault(R.string.live_updates_sleep_timer_end_playlist, "Stopping at end of playlist")
                    }

                    else -> {
                        null
                    }
                }
            } else {
                null
            }

        val title: String
        val baseText: String
        val subText: String?

        when (styleConfig.contentLayout) {
            LiveUpdateContentLayout.LYRICS_HERO -> {
                if (lyricLine != null) {
                    title = lyricLine
                    baseText = "${input.songTitle} · ${input.artistName}"
                    subText = nextLyric
                } else {
                    title = input.songTitle
                    baseText = input.artistName
                    subText = null
                }
            }

            LiveUpdateContentLayout.NOW_PLAYING_LYRICS -> {
                title = input.songTitle
                baseText = lyricLine ?: input.artistName
                subText = if (lyricLine != null) input.artistName else null
            }

            LiveUpdateContentLayout.CLASSIC_PLAYER -> {
                title = input.songTitle
                baseText = input.artistName
                subText = lyricLine
            }
        }

        val combinedText =
            if (sleepStatusSuffix != null) {
                "$baseText · $sleepStatusSuffix"
            } else {
                baseText
            }
        val expanded =
            if (lyricLine != null && nextLyric != null) {
                "$lyricLine\n$nextLyric"
            } else {
                null
            }

        val chipText =
            resolvePlaybackChipText(
                chipMode = styleConfig.chipMode,
                activeLyric = lyricLine,
                songTitle = input.songTitle,
                artistName = input.artistName,
                positionMs = input.positionMs,
                durationMs = input.durationMs,
            )

        val progressPair =
            if (input.durationMs > 0L && styleConfig.progressBarMode != LiveUpdateProgressBarMode.HIDDEN) {
                val clampedPos = input.positionMs.coerceIn(0L, input.durationMs)
                val scaledMax = 1_000
                val scaledPos = ((clampedPos * scaledMax) / input.durationMs).toInt().coerceIn(0, scaledMax)
                scaledPos to scaledMax
            } else {
                null
            }

        return ResolvedLiveUpdatePresentation(
            title = title,
            text = combinedText,
            subText = subText,
            expandedText = expanded,
            chipText = chipText,
            progressCurrent = progressPair?.first,
            progressMax = progressPair?.second,
        )
    }

    private fun configureSleepTimerOnlyNotification(
        context: Context,
        builder: NotificationCompat.Builder,
        sleepTimer: SleepTimerState,
        songTitle: String,
        progressBarMode: LiveUpdateProgressBarMode,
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

            if (progressBarMode != LiveUpdateProgressBarMode.HIDDEN) {
                builder.setProgress(scaledTotal, scaledElapsed, false)
                if (progressBarMode == LiveUpdateProgressBarMode.STYLED_SEGMENTS) {
                    builder.setStyle(
                        NotificationCompat
                            .ProgressStyle()
                            .setStyledByProgress(true)
                            .setProgress(scaledElapsed)
                            .setProgressSegments(listOf(NotificationCompat.ProgressStyle.Segment(scaledTotal))),
                    )
                }
            }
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

    private fun addPlayPauseAction(
        context: Context,
        builder: NotificationCompat.Builder,
        isPlaying: Boolean,
    ) {
        val playPauseIntent =
            PendingIntent.getService(
                context,
                PLAYBACK_LIVE_NOTIFICATION_ID + 2,
                Intent(context, MusicService::class.java).apply {
                    action = MusicWidgetReceiver.ACTION_PLAY_PAUSE
                    putExtra(EXTRA_WIDGET_COMMAND_TOKEN, WIDGET_COMMAND_TOKEN)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val icon = if (isPlaying) R.drawable.ic_notification_pause else R.drawable.ic_notification_play
        val label =
            if (isPlaying) {
                context.stringOrDefault(R.string.pause, "Pause")
            } else {
                context.stringOrDefault(R.string.play, "Play")
            }
        builder.addAction(icon, label, playPauseIntent)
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

    private fun addPreviousAction(
        context: Context,
        builder: NotificationCompat.Builder,
    ) {
        val prevIntent =
            PendingIntent.getService(
                context,
                PLAYBACK_LIVE_NOTIFICATION_ID + 5,
                Intent(context, MusicService::class.java).apply {
                    action = MusicWidgetReceiver.ACTION_PREVIOUS
                    putExtra(EXTRA_WIDGET_COMMAND_TOKEN, WIDGET_COMMAND_TOKEN)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        builder.addAction(
            R.drawable.ic_notification_skip_previous,
            context.stringOrDefault(R.string.previous, "Previous"),
            prevIntent,
        )
    }

    private fun addLikeAction(
        context: Context,
        builder: NotificationCompat.Builder,
        isLiked: Boolean,
    ) {
        val likeIntent =
            PendingIntent.getService(
                context,
                PLAYBACK_LIVE_NOTIFICATION_ID + 6,
                Intent(context, MusicService::class.java).apply {
                    action = MusicWidgetReceiver.ACTION_LIKE
                    putExtra(EXTRA_WIDGET_COMMAND_TOKEN, WIDGET_COMMAND_TOKEN)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val icon = if (isLiked) R.drawable.ic_notification_heart else R.drawable.ic_notification_heart_outline
        val label =
            if (isLiked) {
                context.stringOrDefault(R.string.remove_from_favorites, "Unlike")
            } else {
                context.stringOrDefault(R.string.add_to_favorites, "Like")
            }
        builder.addAction(icon, label, likeIntent)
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
        artistName: String = "",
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

            LiveUpdateChipMode.ARTIST_AND_SONG -> {
                val combined =
                    if (artistName.isNotBlank()) {
                        "${artistName.trim()} - ${songTitle.trim()}"
                    } else {
                        songTitle
                    }
                compactStatusChip(combined)
            }

            LiveUpdateChipMode.PROGRESS_PERCENT -> {
                if (durationMs > 0L) {
                    val pct = ((positionMs.coerceIn(0L, durationMs) * 100L) / durationMs).coerceIn(0L, 100L)
                    "$pct%"
                } else {
                    formatCompactDuration(positionMs.coerceAtLeast(0L))
                }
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
