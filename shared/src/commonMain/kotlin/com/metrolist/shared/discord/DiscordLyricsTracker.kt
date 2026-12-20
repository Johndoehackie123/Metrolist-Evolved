/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.discord

import com.metrolist.shared.api.lyrics.LyricsUtils
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.isVideoSong
import com.metrolist.shared.repository.LyricsRepository
import com.metrolist.shared.settings.DiscordLyricPrefix
import com.metrolist.shared.settings.DiscordLyricSource
import com.metrolist.shared.settings.Settings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DiscordActiveLyricSnapshot(
    val currentLine: String,
    val nextLine: String?,
)

object DiscordLyricsTracker {
    private val INSTRUMENTAL_LINE_REGEX =
        Regex(
            """^\s*(?:\[?(?:instrumental|music|intro|outro|interlude|solo|break)\]?|[♪♫♬♩\s….\-—~]+)\s*$""",
            RegexOption.IGNORE_CASE,
        )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private data class CachedSongLyrics(
        val songId: String,
        val entries: List<LyricsEntry>,
        val offsetMs: Int,
        val isSynced: Boolean,
    )

    private val _cachedLyrics = MutableStateFlow<CachedSongLyrics?>(null)
    private val _revision = MutableStateFlow(0L)
    val revision: StateFlow<Long> = _revision.asStateFlow()

    private var fetchJob: Job? = null
    private var fetchingSongId: String? = null

    fun updateFromPlayerUi(
        songId: String?,
        entries: List<LyricsEntry>,
        offsetMs: Int,
    ) {
        if (songId == null || entries.isEmpty()) return
        val synced = LyricsUtils.hasPlaybackTiming(entries)
        val existing = _cachedLyrics.value
        // Prefer enriched UI entries (which may include live translations/romanization).
        if (existing?.songId == songId && existing.entries == entries && existing.offsetMs == offsetMs) return
        _cachedLyrics.value =
            CachedSongLyrics(
                songId = songId,
                entries = entries,
                offsetMs = offsetMs,
                isSynced = synced,
            )
        _revision.value += 1L
    }

    fun ensureLoaded(
        song: SongItem?,
        repositoryProvider: () -> LyricsRepository?,
    ) {
        ensureLoaded(song = song, force = false, repositoryProvider = repositoryProvider)
    }

    fun ensureLoaded(
        song: SongItem?,
        force: Boolean,
        repositoryProvider: () -> LyricsRepository?,
    ) {
        if (song == null || (!force && !Settings.shared.discordShowLiveLyrics)) return
        val current = _cachedLyrics.value
        if (current?.songId == song.id || (fetchingSongId == song.id && fetchJob?.isActive == true)) return

        fetchJob?.cancel()
        fetchingSongId = song.id
        fetchJob =
            scope.launch {
                try {
                    val repo = repositoryProvider() ?: return@launch
                    val artist = song.artists.joinToString { it.name }
                    val durationMs = song.duration?.times(1000L)
                    val offsetMs = runCatching { repo.getLyricsOffset(song.id) }.getOrDefault(0)

                    val publish: suspend (String) -> Unit = { raw ->
                        val parsed = LyricsUtils.parseLyrics(raw)
                        if (parsed.isNotEmpty()) {
                            val enriched =
                                runCatching {
                                    repo.enrichLyricsEntries(
                                        videoId = song.id,
                                        entries = parsed,
                                        forceAiTranslation = false,
                                        allowRemoteTranslation = false,
                                    )
                                }.getOrDefault(parsed)
                            val latest = _cachedLyrics.value
                            if (latest?.songId != song.id || (!latest.isSynced && LyricsUtils.hasPlaybackTiming(enriched))) {
                                _cachedLyrics.value =
                                    CachedSongLyrics(
                                        songId = song.id,
                                        entries = enriched,
                                        offsetMs = offsetMs,
                                        isSynced = LyricsUtils.hasPlaybackTiming(enriched),
                                    )
                                _revision.value += 1L
                            }
                        }
                    }

                    repo.getCachedLyrics(song.id, isVideoContext = song.isVideoSong)?.let { cached ->
                        publish(cached.lyrics)
                        if (_cachedLyrics.value?.songId == song.id && _cachedLyrics.value?.isSynced == true) {
                            return@launch
                        }
                    }

                    val fetched =
                        repo.getLyrics(
                            videoId = song.id,
                            title = song.title,
                            artist = artist,
                            duration = durationMs,
                            album = song.album?.name,
                            isVideoContext = song.isVideoSong,
                            onLyricsAvailable = { candidate -> publish(candidate.lyrics) },
                        )
                    if (fetched != null) {
                        publish(fetched.lyrics)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // Ignore background lyric fetch errors for Discord presence; fallback to song/artist applies.
                }
            }
    }

    fun resolveActiveLyric(
        songId: String?,
        positionMs: Long,
        isPlaying: Boolean,
        source: DiscordLyricSource = Settings.shared.discordLyricSource,
        globalOffsetMs: Int = Settings.shared.globalLyricsOffsetMs,
        showLiveLyrics: Boolean = Settings.shared.discordShowLiveLyrics,
    ): DiscordActiveLyricSnapshot? {
        if (!isPlaying || songId == null || !showLiveLyrics) return null
        val cached = _cachedLyrics.value?.takeIf { it.songId == songId && it.isSynced } ?: return null
        return resolveFromEntries(
            entries = cached.entries,
            positionMs = positionMs,
            songOffsetMs = cached.offsetMs,
            globalOffsetMs = globalOffsetMs,
            source = source,
        )
    }

    internal fun resolveFromEntries(
        entries: List<LyricsEntry>,
        positionMs: Long,
        songOffsetMs: Int = 0,
        globalOffsetMs: Int = 0,
        source: DiscordLyricSource = DiscordLyricSource.ORIGINAL,
    ): DiscordActiveLyricSnapshot? {
        if (entries.isEmpty() || !LyricsUtils.hasPlaybackTiming(entries)) return null

        val combinedOffset = LyricsUtils.combinedLyricsOffsetMs(songOffsetMs, globalOffsetMs)
        val adjustedPos = LyricsUtils.lyricsPositionForOffset(positionMs, combinedOffset)
        val idx = LyricsUtils.findCurrentLineIndex(entries, adjustedPos)
        if (idx !in entries.indices) return null

        val activeEntry = entries[idx]
        val nextEntry = entries.getOrNull(idx + 1)
        val lineEnd = LyricsUtils.getLineEndTime(activeEntry, nextEntry, LyricsUtils.FINAL_DYNAMIC_LINE_DURATION_MS)
        // If playback is past the end of a timed line (e.g. long instrumental interlude or outro), fall back cleanly.
        if (adjustedPos > lineEnd + 1_500L) return null

        val currentText = selectLineText(activeEntry, source)?.takeUnless(::isInstrumentalOrBlank) ?: return null
        val upcomingText =
            entries
                .drop(idx + 1)
                .firstNotNullOfOrNull { candidate ->
                    selectLineText(candidate, source)?.takeUnless(::isInstrumentalOrBlank)
                }

        return DiscordActiveLyricSnapshot(
            currentLine = currentText,
            nextLine = upcomingText,
        )
    }

    fun formatLyricLine(
        line: String,
        prefix: DiscordLyricPrefix,
    ): String {
        val clean = line.trim().replace(Regex("\\s+"), " ")
        if (clean.isEmpty()) return ""
        return when (prefix) {
            DiscordLyricPrefix.NOTE -> "♪ $clean"
            DiscordLyricPrefix.QUOTES -> "❝ $clean ❞"
            DiscordLyricPrefix.MICROPHONE -> "🎤 $clean"
            DiscordLyricPrefix.PLAIN -> clean
        }
    }

    private fun selectLineText(
        entry: LyricsEntry,
        source: DiscordLyricSource,
    ): String? {
        val chosen =
            when (source) {
                DiscordLyricSource.TRANSLATED -> {
                    entry.translatedText?.takeIf { it.isNotBlank() } ?: entry.text
                }

                DiscordLyricSource.ROMANIZED -> {
                    entry.romanizedText?.takeIf { it.isNotBlank() } ?: entry.text
                }

                DiscordLyricSource.ORIGINAL -> {
                    entry.text
                }
            }
        return chosen.trim().takeIf { it.isNotEmpty() }
    }

    private fun isInstrumentalOrBlank(text: String): Boolean = text.isBlank() || INSTRUMENTAL_LINE_REGEX.matches(text)
}
