/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.favorites
import com.metrolist.shared.generated.resources.home_greeting_afternoon
import com.metrolist.shared.generated.resources.home_greeting_evening
import com.metrolist.shared.generated.resources.home_greeting_morning
import com.metrolist.shared.generated.resources.home_greeting_night
import com.metrolist.shared.generated.resources.home_greeting_subtitle
import com.metrolist.shared.generated.resources.home_quick_resume
import com.metrolist.shared.generated.resources.library
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.previewThumbnailUrl
import com.metrolist.shared.settings.HomeHeroStyle
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SurfaceCardStyle
import com.metrolist.shared.settings.displayName
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.cornerScaledDp
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpressiveHomeHeroCard(
    currentSong: SongItem?,
    isPlaying: Boolean,
    onTogglePlay: (() -> Unit)?,
    onOpenPlayer: (() -> Unit)?,
    onShuffleClick: () -> Unit,
    onFavoritesClick: (() -> Unit)? = null,
    onLibraryClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (!Settings.shared.showHomeHeroHeader || !Settings.shared.uiEnhancements) return

    val hour =
        remember {
            runCatching {
                Clock.System
                    .now()
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                    .hour
            }.getOrDefault(12)
        }
    val greeting =
        when (hour) {
            in 5..11 -> stringResource(Res.string.home_greeting_morning)
            in 12..16 -> stringResource(Res.string.home_greeting_afternoon)
            in 17..21 -> stringResource(Res.string.home_greeting_evening)
            else -> stringResource(Res.string.home_greeting_night)
        }

    val heroStyle = Settings.shared.homeHeroStyle
    val scheme = MaterialTheme.colorScheme

    if (heroStyle == HomeHeroStyle.MINIMAL_GREETING) {
        Row(
            modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface,
                )
                Text(
                    text = stringResource(Res.string.home_greeting_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(
                    onClick = onShuffleClick,
                    modifier = Modifier.size(38.dp),
                    shapes = IconButtonDefaults.shapes(shape = CircleShape),
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Rounded.Shuffle,
                        contentDescription = stringResource(Res.string.shuffle),
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (onFavoritesClick != null) {
                    FilledTonalIconButton(
                        onClick = onFavoritesClick,
                        modifier = Modifier.size(38.dp),
                        shapes = IconButtonDefaults.shapes(shape = CircleShape),
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Rounded.Favorite,
                            contentDescription = stringResource(Res.string.favorites),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
        return
    }

    val cardShape = RoundedCornerShape(cornerScaledDp(14.dp, 24.dp, rounded = 18.dp, sharp = 8.dp, pill = 30.dp))
    val cardStyle = Settings.shared.surfaceCardStyle
    val borderStroke =
        when (cardStyle) {
            SurfaceCardStyle.GLASS -> BorderStroke(1.dp, scheme.primary.copy(alpha = 0.34f))
            SurfaceCardStyle.OUTLINED -> BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.7f))
            SurfaceCardStyle.FLAT -> null
            else -> BorderStroke(1.dp, scheme.primary.copy(alpha = 0.22f))
        }

    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        shape = cardShape,
        color =
            if (cardStyle == SurfaceCardStyle.GLASS) {
                scheme.surfaceContainerHigh.copy(alpha = 0.65f)
            } else {
                scheme.surfaceContainer
            },
        border = borderStroke,
        shadowElevation = if (cardStyle == SurfaceCardStyle.ELEVATED) 3.dp else 0.dp,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    scheme.primaryContainer.copy(alpha = 0.42f),
                                    scheme.secondaryContainer.copy(alpha = 0.24f),
                                    scheme.tertiaryContainer.copy(alpha = 0.20f),
                                ),
                        ),
                    ).padding(
                        horizontal = 16.dp,
                        vertical = if (heroStyle == HomeHeroStyle.COMPACT_STRIP) 10.dp else 14.dp,
                    ),
        ) {
            if (heroStyle == HomeHeroStyle.COMPACT_STRIP) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier =
                            Modifier
                                .weight(1f)
                                .then(
                                    if (currentSong != null && onOpenPlayer != null) {
                                        Modifier.clickable(onClick = onOpenPlayer)
                                    } else {
                                        Modifier
                                    },
                                ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (currentSong != null) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(currentSongArtworkShape()),
                            ) {
                                AsyncImage(
                                    url = currentSong.previewThumbnailUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = currentSong?.title ?: stringResource(Res.string.home_greeting_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (currentSong != null) scheme.primary else scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (currentSong != null && onTogglePlay != null) {
                            FilledIconButton(
                                onClick = onTogglePlay,
                                modifier = Modifier.size(36.dp),
                                shapes = IconButtonDefaults.shapes(shape = CircleShape),
                                colors =
                                    IconButtonDefaults.filledIconButtonColors(
                                        containerColor = scheme.primary,
                                        contentColor = scheme.onPrimary,
                                    ),
                            ) {
                                Icon(
                                    imageVector =
                                        if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                                    contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        HeroActionPill(
                            icon = MetrolistIcons.Rounded.Shuffle,
                            label = stringResource(Res.string.shuffle),
                            highlighted = currentSong == null,
                            onClick = onShuffleClick,
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.headlineSmallEmphasized,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onSurface,
                            )
                            Text(
                                text = stringResource(Res.string.home_greeting_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (currentSong != null) {
                        val pillShape = RoundedCornerShape(cornerScaledDp(12.dp, 18.dp, rounded = 14.dp, sharp = 6.dp, pill = 28.dp))
                        Surface(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clip(pillShape)
                                    .then(if (onOpenPlayer != null) Modifier.clickable(onClick = onOpenPlayer) else Modifier),
                            shape = pillShape,
                            color = scheme.surface.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, scheme.primary.copy(alpha = 0.28f)),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier.size(42.dp).clip(currentSongArtworkShape()),
                                ) {
                                    AsyncImage(
                                        url = currentSong.previewThumbnailUrl,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.home_quick_resume),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = scheme.primary,
                                        )
                                        if (Settings.shared.playerVisualizerBadge) {
                                            AudioVisualizerBars(
                                                isPlaying = isPlaying,
                                                color = scheme.primary,
                                                barCount = 3,
                                                barWidth = 2.5.dp,
                                                maxHeight = 11.dp,
                                            )
                                        }
                                    }
                                    Text(
                                        text = currentSong.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = scheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val artistLine = currentSong.artists.joinToString { it.displayName }
                                    if (artistLine.isNotBlank()) {
                                        Text(
                                            text = artistLine,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = scheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (onTogglePlay != null) {
                                    Spacer(Modifier.width(8.dp))
                                    FilledIconButton(
                                        onClick = onTogglePlay,
                                        modifier = Modifier.size(38.dp),
                                        shapes = IconButtonDefaults.shapes(shape = CircleShape),
                                        colors =
                                            IconButtonDefaults.filledIconButtonColors(
                                                containerColor = scheme.primary,
                                                contentColor = scheme.onPrimary,
                                            ),
                                    ) {
                                        Icon(
                                            imageVector =
                                                if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                                            contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HeroActionPill(
                            icon = MetrolistIcons.Rounded.Shuffle,
                            label = stringResource(Res.string.shuffle),
                            highlighted = true,
                            onClick = onShuffleClick,
                        )
                        if (onFavoritesClick != null) {
                            HeroActionPill(
                                icon = MetrolistIcons.Rounded.Favorite,
                                label = stringResource(Res.string.favorites),
                                highlighted = false,
                                onClick = onFavoritesClick,
                            )
                        }
                        if (onLibraryClick != null) {
                            HeroActionPill(
                                icon = MetrolistIcons.Rounded.LibraryMusic,
                                label = stringResource(Res.string.library),
                                highlighted = false,
                                onClick = onLibraryClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroActionPill(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (highlighted) scheme.primary else scheme.surface.copy(alpha = 0.72f),
        contentColor = if (highlighted) scheme.onPrimary else scheme.onSurface,
        border =
            if (highlighted) {
                null
            } else {
                BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.55f))
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}
