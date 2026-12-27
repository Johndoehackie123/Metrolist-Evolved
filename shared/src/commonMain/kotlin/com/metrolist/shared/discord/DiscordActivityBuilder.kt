package com.metrolist.shared.discord

import com.metrolist.shared.backup.isYouTubeVideoId
import com.metrolist.shared.model.QueuePlaylist
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.DiscordLyricPrefix
import com.metrolist.shared.settings.DiscordMemberListDisplay

internal class DiscordTemplateIds(
    song: SongItem?,
) {
    private val remote = song?.takeUnless { it.isLocal || it.id.startsWith("local_") }
    val songId = remote?.id?.takeIf(::isYouTubeVideoId).orEmpty()
    val artistId =
        remote
            ?.artists
            ?.firstOrNull()
            ?.id
            .orEmpty()
    val albumId = remote?.album?.id.orEmpty()
}

/**
 * The `{playlist.name}` value: the mix title in a radio queue, else the playlist the song was queued from, else its album.
 * Other queue titles can be UI words such as "Quick picks", so they are never used.
 */
fun resolveDiscordPlaylistName(
    playlist: QueuePlaylist?,
    albumName: String?,
    queueTitle: String?,
    isRadioQueue: Boolean,
): String? {
    val source = if (isRadioQueue) queueTitle else playlist?.title
    return source?.takeIf(String::isNotBlank) ?: albumName?.takeIf(String::isNotBlank)
}

object DiscordActivityBuilder {
    private const val APP_DISPLAY_NAME = "Metrolist Evolved"

    fun build(
        song: SongItem,
        artistName: String,
        albumName: String?,
        artistThumbnail: String?,
        songTitle: String,
        startTimestamp: Long,
        endTimestamp: Long?,
        advancedMode: Boolean,
        activityType: Int = DiscordActivity.TYPE_LISTENING,
        activityName: String? = null,
        stateTemplate: String = DiscordDefaults.STATE_TEMPLATE,
        detailsTemplate: String = DiscordDefaults.DETAILS_TEMPLATE,
        btn1Enabled: Boolean = true,
        btn1Label: String = DiscordDefaults.BUTTON1_LABEL,
        btn1Url: String = DiscordDefaults.BUTTON1_URL_TEMPLATE,
        btn2Enabled: Boolean = true,
        btn2Label: String = DiscordDefaults.BUTTON2_LABEL,
        btn2Url: String = DiscordDefaults.BUTTON2_URL,
        basicBtn1Label: String = DiscordDefaults.BUTTON1_LABEL,
        basicBtn2Label: String = DiscordDefaults.BUTTON2_LABEL,
        unknownAlbum: String = "",
        albumTemplate: String = DiscordDefaults.ALBUM_TEMPLATE,
        playlistName: String? = null,
        showLiveLyrics: Boolean = false,
        activeLyric: DiscordActiveLyricSnapshot? = null,
        lyricPrefix: DiscordLyricPrefix = DiscordLyricPrefix.NOTE,
        showNextLyricLine: Boolean = false,
        memberListDisplay: DiscordMemberListDisplay = DiscordMemberListDisplay.LYRIC_OR_DETAILS,
    ): DiscordActivity {
        val state: String
        val details: String?
        val renderedBtn1Label: String?
        val renderedBtn1Url: String?
        val renderedBtn2Label: String?
        val renderedBtn2Url: String?

        val ids = DiscordTemplateIds(song)
        val songId = ids.songId
        val songUrl = songId.takeIf { it.isNotEmpty() }?.let { "${DiscordDefaults.YOUTUBE_WATCH_URL}$it" }
        val artistId = ids.artistId
        val albumId = ids.albumId

        val formattedLyric =
            if (showLiveLyrics && activeLyric != null) {
                DiscordLyricsTracker.formatLyricLine(activeLyric.currentLine, lyricPrefix).takeIf { it.isNotBlank() }
            } else {
                null
            }
        val rawNextLyric = if (showLiveLyrics) activeLyric?.nextLine?.trim().orEmpty() else ""
        val lyricDisplayLine =
            if (formattedLyric != null && showNextLyricLine && rawNextLyric.isNotEmpty()) {
                "$formattedLyric · $rawNextLyric"
            } else {
                formattedLyric
            }
        val artistSongSummary =
            if (artistName.isNotBlank()) {
                "$artistName — $songTitle"
            } else {
                songTitle
            }

        fun renderTemplate(tpl: String): String =
            DiscordTemplateRenderer.render(
                template = tpl,
                title = songTitle,
                artist = artistName,
                album = albumName,
                songId = songId,
                artistId = artistId,
                albumId = albumId,
                unknownAlbum = unknownAlbum,
                playlist = playlistName,
                lyric = formattedLyric ?: songTitle,
                nextLyric = rawNextLyric,
            )

        if (advancedMode) {
            val effectiveStateTpl = stateTemplate.ifEmpty { DiscordDefaults.STATE_TEMPLATE }
            val effectiveDetailsTpl = detailsTemplate.ifEmpty { DiscordDefaults.DETAILS_TEMPLATE }
            val customUsesLyricToken =
                effectiveStateTpl.contains("{lyric") ||
                    effectiveDetailsTpl.contains("{lyric") ||
                    activityName.orEmpty().contains("{lyric") ||
                    albumTemplate.contains("{lyric")

            if (lyricDisplayLine != null && !customUsesLyricToken) {
                // Apply Lyric-on-Top, Artist — Song below when Live Lyrics is enabled without manual {lyric} tokens.
                details = lyricDisplayLine
                state = artistSongSummary
            } else {
                state = renderTemplate(effectiveStateTpl)
                details = renderTemplate(effectiveDetailsTpl)
            }
            renderedBtn1Label =
                if (btn1Enabled) {
                    renderTemplate(btn1Label.ifEmpty { DiscordDefaults.BUTTON1_LABEL })
                } else {
                    null
                }
            renderedBtn1Url =
                if (btn1Enabled) {
                    renderTemplate(btn1Url.ifEmpty { DiscordDefaults.BUTTON1_URL_TEMPLATE })
                } else {
                    null
                }
            renderedBtn2Label =
                if (btn2Enabled) {
                    renderTemplate(btn2Label.ifEmpty { DiscordDefaults.BUTTON2_LABEL })
                } else {
                    null
                }
            renderedBtn2Url =
                if (btn2Enabled) {
                    renderTemplate(btn2Url.ifEmpty { DiscordDefaults.BUTTON2_URL })
                } else {
                    null
                }
        } else {
            if (lyricDisplayLine != null) {
                details = lyricDisplayLine
                state = artistSongSummary
            } else {
                details = songTitle
                state = artistName
            }
            renderedBtn1Label = basicBtn1Label
            renderedBtn1Url = songUrl
            renderedBtn2Label = basicBtn2Label
            renderedBtn2Url = DiscordDefaults.BUTTON2_URL
        }

        val defaultActivityName =
            when (memberListDisplay) {
                DiscordMemberListDisplay.APP_NAME -> APP_DISPLAY_NAME
                else -> songTitle
            }

        val renderedName =
            if (advancedMode && !activityName.isNullOrEmpty()) {
                renderTemplate(activityName)
            } else {
                activityName?.takeIf { it.isNotEmpty() } ?: defaultActivityName
            }

        val statusDisplayType =
            when (memberListDisplay) {
                DiscordMemberListDisplay.LYRIC_OR_DETAILS -> DiscordActivity.STATUS_DISPLAY_DETAILS
                DiscordMemberListDisplay.SONG_TITLE -> DiscordActivity.STATUS_DISPLAY_NAME
                DiscordMemberListDisplay.ARTIST_OR_STATE -> DiscordActivity.STATUS_DISPLAY_STATE
                DiscordMemberListDisplay.APP_NAME -> DiscordActivity.STATUS_DISPLAY_NAME
            }

        val baseLargeText =
            if (advancedMode) {
                renderTemplate(albumTemplate.ifEmpty { DiscordDefaults.ALBUM_TEMPLATE })
            } else {
                albumName
            }
        val largeText =
            if (lyricDisplayLine != null && showNextLyricLine && rawNextLyric.isNotEmpty() && baseLargeText.isNullOrBlank()) {
                "Next: $rawNextLyric"
            } else {
                baseLargeText
            }

        return DiscordActivity(
            activityType = activityType,
            name = renderedName,
            state = state,
            details = details,
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp,
            largeImage = song.thumbnail,
            largeText = largeText,
            smallImage = artistThumbnail,
            smallText = artistName,
            button1Label = renderedBtn1Label,
            button1Url = renderedBtn1Url,
            button2Label = renderedBtn2Label,
            button2Url = renderedBtn2Url,
            songUrl = songUrl,
            statusDisplayType = statusDisplayType,
        )
    }
}
