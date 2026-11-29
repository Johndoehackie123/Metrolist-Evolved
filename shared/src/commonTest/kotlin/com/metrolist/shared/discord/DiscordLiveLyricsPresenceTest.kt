/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.discord

import com.metrolist.shared.model.AlbumTiny
import com.metrolist.shared.model.ArtistTiny
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.DiscordLyricPrefix
import com.metrolist.shared.settings.DiscordLyricSource
import com.metrolist.shared.settings.DiscordMemberListDisplay
import com.metrolist.shared.settings.Settings
import com.russhwolf.settings.MapSettings
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DiscordLiveLyricsPresenceTest {
    private val sampleSong =
        SongItem(
            id = "vid123",
            title = "Midnight City",
            artists = listOf(ArtistTiny(id = "art1", name = "M83")),
            album = AlbumTiny(id = "alb1", name = "Hurry Up, We're Dreaming"),
            duration = 243L,
            thumbnail = "https://example.com/cover.jpg",
        )

    @Test
    fun lyricPrefixFormatsAllStylesCleanly() {
        assertEquals(
            "♪ Waiting in a car",
            DiscordLyricsTracker.formatLyricLine("  Waiting   in a car ", DiscordLyricPrefix.NOTE),
        )
        assertEquals(
            "❝ Waiting in a car ❞",
            DiscordLyricsTracker.formatLyricLine("Waiting in a car", DiscordLyricPrefix.QUOTES),
        )
        assertEquals(
            "🎤 Waiting in a car",
            DiscordLyricsTracker.formatLyricLine("Waiting in a car", DiscordLyricPrefix.MICROPHONE),
        )
        assertEquals(
            "Waiting in a car",
            DiscordLyricsTracker.formatLyricLine("Waiting in a car", DiscordLyricPrefix.PLAIN),
        )
        assertEquals("", DiscordLyricsTracker.formatLyricLine("   ", DiscordLyricPrefix.NOTE))
    }

    @Test
    fun resolveFromEntriesHandlesInstrumentalIntroTranslatedRomanizedAndSmartFallback() {
        val entries =
            listOf(
                LyricsEntry(time = 2_000L, text = "[Instrumental]"),
                LyricsEntry(
                    time = 8_000L,
                    text = "夜に駆ける",
                    translatedText = "Racing into the night",
                    romanizedText = "Yoru ni kakeru",
                ),
                LyricsEntry(
                    time = 13_000L,
                    text = "♪ ♫",
                ),
                LyricsEntry(
                    time = 18_000L,
                    text = "沈むように溶けてゆくように",
                    translatedText = "Like sinking and melting away",
                    romanizedText = "Shizumu you ni tokete yuku you ni",
                ),
            )

        // Before first timed line or during [Instrumental] -> smart fallback (null)
        assertNull(DiscordLyricsTracker.resolveFromEntries(entries, positionMs = 500L))
        assertNull(DiscordLyricsTracker.resolveFromEntries(entries, positionMs = 4_000L))

        // Active line -> original, translated, romanized, skipping instrumental next line
        val original = DiscordLyricsTracker.resolveFromEntries(entries, positionMs = 9_500L, source = DiscordLyricSource.ORIGINAL)
        assertEquals("夜に駆ける", original?.currentLine)
        assertEquals("沈むように溶けてゆくように", original?.nextLine)

        val translated = DiscordLyricsTracker.resolveFromEntries(entries, positionMs = 9_500L, source = DiscordLyricSource.TRANSLATED)
        assertEquals("Racing into the night", translated?.currentLine)
        assertEquals("Like sinking and melting away", translated?.nextLine)

        val romanized = DiscordLyricsTracker.resolveFromEntries(entries, positionMs = 9_500L, source = DiscordLyricSource.ROMANIZED)
        assertEquals("Yoru ni kakeru", romanized?.currentLine)
        assertEquals("Shizumu you ni tokete yuku you ni", romanized?.nextLine)

        // Musical note interlude -> smart fallback (null)
        assertNull(DiscordLyricsTracker.resolveFromEntries(entries, positionMs = 14_000L))

        // Long outro past final line duration + 1,500ms grace -> smart fallback (null)
        assertNull(DiscordLyricsTracker.resolveFromEntries(entries, positionMs = 40_000L))

        // Unsynced lyrics (all 0ms timestamps) -> smart fallback (null)
        val unsynced =
            listOf(
                LyricsEntry(time = 0L, text = "Line one"),
                LyricsEntry(time = 0L, text = "Line two"),
            )
        assertNull(DiscordLyricsTracker.resolveFromEntries(unsynced, positionMs = 5_000L))
    }

    @Test
    fun activityBuilderPlacesLyricOnTopAndSongBelowAndMapsMemberListStatus() {
        val snapshot = DiscordActiveLyricSnapshot(currentLine = "Waiting in a car", nextLine = "Waiting for a ride in the dark")

        val liveActivity =
            DiscordActivityBuilder.build(
                song = sampleSong,
                artistName = "M83",
                albumName = "Hurry Up, We're Dreaming",
                artistThumbnail = null,
                songTitle = "Midnight City",
                startTimestamp = 1_000L,
                endTimestamp = 244_000L,
                advancedMode = false,
                showLiveLyrics = true,
                activeLyric = snapshot,
                lyricPrefix = DiscordLyricPrefix.NOTE,
                showNextLyricLine = true,
                memberListDisplay = DiscordMemberListDisplay.LYRIC_OR_DETAILS,
            )

        assertEquals("♪ Waiting in a car · Waiting for a ride in the dark", liveActivity.details)
        assertEquals("M83 — Midnight City", liveActivity.state)
        assertEquals("Midnight City", liveActivity.name)
        assertEquals(DiscordActivity.STATUS_DISPLAY_DETAILS, liveActivity.statusDisplayType)

        // App Name member-list mode sets name = "Metrolist Evolved" and statusDisplayType = NAME (0)
        val appNameActivity =
            DiscordActivityBuilder.build(
                song = sampleSong,
                artistName = "M83",
                albumName = "Hurry Up, We're Dreaming",
                artistThumbnail = null,
                songTitle = "Midnight City",
                startTimestamp = 1_000L,
                endTimestamp = 244_000L,
                advancedMode = false,
                showLiveLyrics = true,
                activeLyric = snapshot,
                lyricPrefix = DiscordLyricPrefix.QUOTES,
                showNextLyricLine = false,
                memberListDisplay = DiscordMemberListDisplay.APP_NAME,
            )

        assertEquals("❝ Waiting in a car ❞", appNameActivity.details)
        assertEquals("M83 — Midnight City", appNameActivity.state)
        assertEquals("Metrolist Evolved", appNameActivity.name)
        assertEquals(DiscordActivity.STATUS_DISPLAY_NAME, appNameActivity.statusDisplayType)

        // Smart fallback when activeLyric is null reverts cleanly to Song Title + Artist
        val fallbackActivity =
            DiscordActivityBuilder.build(
                song = sampleSong,
                artistName = "M83",
                albumName = "Hurry Up, We're Dreaming",
                artistThumbnail = null,
                songTitle = "Midnight City",
                startTimestamp = 1_000L,
                endTimestamp = 244_000L,
                advancedMode = false,
                showLiveLyrics = true,
                activeLyric = null,
                memberListDisplay = DiscordMemberListDisplay.ARTIST_OR_STATE,
            )

        assertEquals("Midnight City", fallbackActivity.details)
        assertEquals("M83", fallbackActivity.state)
        assertEquals(DiscordActivity.STATUS_DISPLAY_STATE, fallbackActivity.statusDisplayType)
    }

    @Test
    fun templateRendererAndGatewayJsonSerializeLyricTokensAndStatusDisplayType() {
        val rendered =
            DiscordTemplateRenderer.render(
                template = "{lyric} // next: {next_lyric} ({song.name})",
                title = "Midnight City",
                artist = "M83",
                album = "Hurry Up, We're Dreaming",
                songId = "vid123",
                artistId = "art1",
                albumId = "alb1",
                lyric = "♪ Waiting in a car",
                nextLyric = "Waiting for a ride",
            )
        assertEquals("♪ Waiting in a car // next: Waiting for a ride (Midnight City)", rendered)

        val payload =
            DiscordPresence.buildActivity(
                name = "Midnight City",
                type = ActivityType.Listening,
                details = "♪ Waiting in a car",
                state = "M83 — Midnight City",
                statusDisplayType = DiscordActivity.STATUS_DISPLAY_DETAILS,
            )
        val wireJson =
            DiscordPresence.buildPresenceUpdate(
                status = PresenceStatus.Online,
                activities = listOf(payload),
            )
        val parsed = Json.parseToJsonElement(wireJson).jsonObject
        val activityObj =
            parsed["d"]!!
                .jsonObject["activities"]!!
                .jsonArray[0]
                .jsonObject
        assertEquals(2, activityObj["status_display_type"]?.jsonPrimitive?.int)
        assertEquals("♪ Waiting in a car", activityObj["details"]?.jsonPrimitive?.content)
        assertEquals("M83 — Midnight City", activityObj["state"]?.jsonPrimitive?.content)
    }

    @Test
    fun discordLiveLyricsSettingsRoundTripInPortableExportImport() {
        val source =
            Settings(MapSettings()).apply {
                discordShowLiveLyrics = true
                discordLyricPrefix = DiscordLyricPrefix.QUOTES
                discordShowNextLyricLine = true
                discordLyricSource = DiscordLyricSource.TRANSLATED
                discordMemberListDisplay = DiscordMemberListDisplay.APP_NAME
            }
        val exported = source.exportPortableSettings()

        val restored = Settings(MapSettings())
        restored.importPortableSettings(exported, clearExisting = true)

        assertEquals(true, restored.discordShowLiveLyrics)
        assertEquals(DiscordLyricPrefix.QUOTES, restored.discordLyricPrefix)
        assertEquals(true, restored.discordShowNextLyricLine)
        assertEquals(DiscordLyricSource.TRANSLATED, restored.discordLyricSource)
        assertEquals(DiscordMemberListDisplay.APP_NAME, restored.discordMemberListDisplay)
    }
}
