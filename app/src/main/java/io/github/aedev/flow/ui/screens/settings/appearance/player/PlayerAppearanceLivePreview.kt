package io.github.aedev.flow.ui.screens.settings.appearance.player

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.IdleProgressBar
import io.github.aedev.flow.data.local.ScrubPreviewStyle
import io.github.aedev.flow.data.local.SliderStyle
import io.github.aedev.flow.player.EnhancedMusicPlayerManager

private val LivePreviewCorner = 16.dp
private val LivePreviewFrameHeight = 92.dp
private val LivePreviewStripHeight = 2.dp
private val LivePreviewSampleHeight = 3.dp
private val LivePreviewFrameSize = 22.dp
private val LivePreviewFrameGap = 2.dp

/**
 * The player as the settings on this page shape it, pinned above the list so a change shows up
 * without leaving the page. It draws the real seek bar composable in the chosen style, at the chosen
 * width, with the idle strip where the portrait player puts it, the scrub bubble in the chosen
 * preview style and the frame-step arrows when they are on. The current song's title and artist
 * stand in for the artwork; with nothing playing it shows placeholder text instead.
 *
 * What it cannot show is listed in its note: the music background, artwork, lyrics, gesture overlay,
 * queue and mini bar settings are drawn by screens of their own, not by the seek bar.
 */
@Composable
internal fun PlayerAppearanceLivePreview(
    sliderStyle: SliderStyle,
    portraitPadding: Dp,
    fullscreenPadding: Dp,
    idleProgressBar: IdleProgressBar,
    scrubPreview: ScrubPreviewStyle,
    frameStep: Boolean,
) {
    val track by EnhancedMusicPlayerManager.currentTrack.collectAsStateWithLifecycle()
    val progress by
        rememberInfiniteTransition(label = "playerAppearancePreview").animateFloat(
            initialValue = 0.18f,
            targetValue = 0.88f,
            animationSpec = infiniteRepeatable(tween(9_000, easing = LinearEasing), RepeatMode.Restart),
            label = "playerAppearancePreviewProgress",
        )
    val title = track?.title?.takeIf { it.isNotBlank() } ?: stringResource(R.string.player_appearance_preview_dummy_title)
    val artist = track?.artist?.takeIf { it.isNotBlank() } ?: stringResource(R.string.player_appearance_preview_dummy_artist)
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.player_appearance_preview_live),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.primary,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(LivePreviewFrameHeight)
                        .clip(RoundedCornerShape(LivePreviewCorner))
                        .background(scheme.surfaceContainerHigh),
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = artist,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Box(Modifier.fillMaxWidth().padding(horizontal = portraitPadding.coerceAtLeast(0.dp))) {
                        SliderStylePreview(sliderStyle, progress)
                    }
                }
                if (idleProgressBar == IdleProgressBar.ON_VIDEO) {
                    PreviewProgressLine(
                        progress = progress,
                        modifier =
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = portraitPadding.coerceAtLeast(0.dp) + 12.dp, vertical = 3.dp),
                    )
                }
            }
            if (idleProgressBar == IdleProgressBar.BELOW_VIDEO) {
                PreviewProgressLine(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = portraitPadding.coerceAtLeast(0.dp) + 12.dp),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.player_appearance_preview_fullscreen),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
            Box(Modifier.weight(1f).padding(horizontal = fullscreenPadding.coerceAtLeast(0.dp))) {
                PreviewProgressLine(progress = progress)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (frameStep) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = null, tint = scheme.onSurfaceVariant)
            }
            Box(
                modifier =
                    Modifier
                        .height(LivePreviewFrameSize + 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(scheme.surfaceContainerHighest)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(LivePreviewFrameGap)) {
                    val frames = if (scrubPreview == ScrubPreviewStyle.FRAME) 1 else 3
                    repeat(frames) {
                        Box(
                            modifier =
                                Modifier
                                    .size(LivePreviewFrameSize)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(scheme.outlineVariant),
                        )
                    }
                }
            }
            Text(
                text =
                    stringResource(
                        if (scrubPreview == ScrubPreviewStyle.FRAME) {
                            R.string.player_appearance_scrub_preview_frame
                        } else {
                            R.string.player_appearance_scrub_preview_strip
                        },
                    ),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            if (frameStep) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = scheme.onSurfaceVariant)
            }
        }

        Text(
            text =
                stringResource(
                    if (track == null) {
                        R.string.player_appearance_preview_dummy_note
                    } else {
                        R.string.player_appearance_preview_note
                    },
                ),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

/** The thin progress line the portrait player keeps: the played part in the theme colour. */
@Composable
private fun PreviewProgressLine(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .height(LivePreviewSampleHeight)
                .clip(RoundedCornerShape(LivePreviewStripHeight))
                .background(MaterialTheme.colorScheme.outlineVariant),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary),
        )
    }
}
