/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.FloatingBarStyle
import com.metrolist.shared.settings.Settings

private val FloatingBarElementSize = 48.dp
private val FloatingBarElementShadow = 6.dp

@Composable
private fun floatingCapsuleContainerColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return when (Settings.shared.floatingBarStyle) {
        FloatingBarStyle.FROSTED_GLASS -> {
            scheme.surfaceContainerHigh.copy(alpha = 0.84f)
        }

        FloatingBarStyle.MINIMAL_FLAT -> {
            scheme.surfaceContainer
        }

        FloatingBarStyle.TONAL,
        FloatingBarStyle.ACCENT_OUTLINE,
        -> {
            scheme.surfaceContainerHigh
        }
    }
}

@Composable
private fun floatingCapsuleBorderColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return when (Settings.shared.floatingBarStyle) {
        FloatingBarStyle.FROSTED_GLASS -> scheme.primary.copy(alpha = 0.32f)
        FloatingBarStyle.ACCENT_OUTLINE -> scheme.primary.copy(alpha = 0.55f)
        FloatingBarStyle.MINIMAL_FLAT -> scheme.outlineVariant.copy(alpha = 0.45f)
        FloatingBarStyle.TONAL -> scheme.outlineVariant.copy(alpha = 0.35f)
    }
}

private fun floatingCapsuleShadow(): Dp {
    val style = Settings.shared.floatingBarStyle
    return if (style == FloatingBarStyle.MINIMAL_FLAT) 0.dp else FloatingBarElementShadow
}

/** Modifier that makes any 48dp action (such as the account button) look like a floating circle. */
@Composable
fun Modifier.floatingBarCircle(): Modifier {
    val borderWidth = if (Settings.shared.floatingBarStyle == FloatingBarStyle.ACCENT_OUTLINE) 1.5.dp else 1.dp
    return this
        .size(FloatingBarElementSize)
        .shadow(floatingCapsuleShadow(), CircleShape)
        .background(floatingCapsuleContainerColor(), CircleShape)
        .border(borderWidth, floatingCapsuleBorderColor(), CircleShape)
}

/**
 * Icon button used by the top bar. Renders as a plain [IconButton] in the classic top bar,
 * and as a separate floating circle in the floating top bar.
 */
@Composable
fun TopBarIconButton(
    onClick: () -> Unit,
    floating: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (floating) {
        val borderWidth = if (Settings.shared.floatingBarStyle == FloatingBarStyle.ACCENT_OUTLINE) 1.5.dp else 1.dp
        FilledTonalIconButton(
            onClick = onClick,
            modifier =
                modifier
                    .size(FloatingBarElementSize)
                    .shadow(floatingCapsuleShadow(), CircleShape)
                    .border(borderWidth, floatingCapsuleBorderColor(), CircleShape),
            shape = CircleShape,
            colors =
                IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = floatingCapsuleContainerColor(),
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            content = content,
        )
    } else {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            shapes = IconButtonDefaults.shapes(),
            content = content,
        )
    }
}

/**
 * Floating top bar: a rounded title pill followed by separate circular action buttons,
 * all floating above the content.
 */
@Composable
fun FloatingTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit,
) {
    val borderWidth = if (Settings.shared.floatingBarStyle == FloatingBarStyle.ACCENT_OUTLINE) 1.5.dp else 1.dp
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(TopAppBarDefaults.windowInsets.exclude(WindowInsets.captionBar))
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.weight(1f).height(FloatingBarElementSize),
            shape = CircleShape,
            color = floatingCapsuleContainerColor(),
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(borderWidth, floatingCapsuleBorderColor()),
            shadowElevation = floatingCapsuleShadow(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                title()
                CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
                    // The pill has a fixed height, so the subtitle takes only the space left after the title.
                    Row(modifier = Modifier.weight(1f, fill = false).padding(start = 8.dp)) { subtitle() }
                }
            }
        }
        actions()
    }
}
