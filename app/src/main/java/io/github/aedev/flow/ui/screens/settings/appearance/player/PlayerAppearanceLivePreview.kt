package io.github.aedev.flow.ui.screens.settings.appearance.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.data.music.model.MusicTrack
import io.github.aedev.flow.player.EnhancedMusicPlayerManager
import io.github.aedev.flow.ui.MusicSheetOpenRequest
import io.github.aedev.flow.ui.components.musicplayer.common.rememberMusicPlayerAppearance
import io.github.aedev.flow.ui.components.musicplayer.full.FullMusicPlayerContent
import io.github.aedev.flow.ui.components.musicplayer.mini.MiniBarActionSheets
import io.github.aedev.flow.ui.components.musicplayer.mini.MusicMiniBar
import io.github.aedev.flow.ui.components.musicplayer.mini.rememberMiniBarActions
import io.github.aedev.flow.ui.components.musicplayer.mini.rememberMiniPlayerLook
import io.github.aedev.flow.ui.components.musicplayer.sheet.previewMusicBarSheetState
import io.github.aedev.flow.ui.components.shared.MediaMiniBarDefaults

private val PreviewPlayerHeight = 520.dp
private val PreviewPlayerCorner = 16.dp
private const val PREVIEW_TRACK_MILLIS = 200_000

/**
 * The song the preview draws: the real one while music is loaded, otherwise a sample with the app's
 * own icon as its cover. Nothing here touches the player; it only decides what the bar shows.
 */
@Composable
private fun previewTrack(): MusicTrack {
    val context = LocalContext.current
    val real by EnhancedMusicPlayerManager.currentTrack.collectAsStateWithLifecycle()
    real?.let { return it }
    val sampleTitle = stringResource(R.string.player_appearance_preview_dummy_title)
    val sampleArtist = stringResource(R.string.player_appearance_preview_dummy_artist)
    val sampleArtwork = remember(context) { "android.resource://${context.packageName}/${R.drawable.ic_launcher_foreground}" }
    return remember(sampleTitle, sampleArtist, sampleArtwork) {
        MusicTrack(
            videoId = "",
            title = sampleTitle,
            artist = sampleArtist,
            thumbnailUrl = sampleArtwork,
            duration = PREVIEW_TRACK_MILLIS,
        )
    }
}

/**
 * The mini player itself, pinned above the page: the same [MusicMiniBar] the shell shows at the
 * bottom of the music screen, reading the same settings, with the same buttons. Tapping it asks the
 * shell for its music player, so the real full player opens over this page and Back returns here
 * with the bar still live. It starts nothing and builds no player of its own.
 */
@Composable
internal fun PlayerAppearanceMiniBarPreview() {
    val track = previewTrack()
    val playing = EnhancedMusicPlayerManager.currentTrack.collectAsStateWithLifecycle().value != null
    val look = rememberMiniPlayerLook()
    val appearance = rememberMusicPlayerAppearance(track.highResThumbnailUrl)
    val sheetState = remember { previewMusicBarSheetState() }
    val actions = rememberMiniBarActions(sheetState, onClose = {})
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
                text = track.title,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(MediaMiniBarDefaults.Height)
                    .clip(RoundedCornerShape(MediaMiniBarDefaults.CornerRadius))
                    .clickable(enabled = playing) { MusicSheetOpenRequest.request() },
        ) {
            MusicMiniBar(
                track = track,
                look = look,
                controlScheme = appearance.controlScheme,
                appScheme = scheme,
                showPrevious = true,
                actions = actions,
            )
        }
        Text(
            text =
                stringResource(
                    if (playing) {
                        R.string.player_appearance_preview_bar_note
                    } else {
                        R.string.player_appearance_preview_bar_sample_note
                    },
                ),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
        )
    }

    MiniBarActionSheets(actions, track)
}

/**
 * The full player itself, hosted inside the page so the settings that shape it — background,
 * artwork, lyrics, transport — change in front of the reader. It is the same composable the shell's
 * sheet draws, on the same shared player, so it is a second host of one player and not a copy.
 */
@Composable
internal fun PlayerAppearanceFullPlayerPreview() {
    val track = previewTrack()
    val appearance = rememberMusicPlayerAppearance(track.highResThumbnailUrl)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(PreviewPlayerHeight)
                    .clip(RoundedCornerShape(PreviewPlayerCorner)),
        ) {
            MaterialTheme(colorScheme = appearance.playerScheme) {
                FullMusicPlayerContent(
                    track = track,
                    isPlayerSheetExpanded = true,
                    palette = appearance.palette,
                    backdrop = appearance.backdrop,
                    backgroundStyle = appearance.backgroundStyle,
                    hideArtwork = appearance.hideArtwork,
                    sleepTimerButton = appearance.sleepTimerButton,
                    splitTransport = appearance.splitTransport,
                    lyricsOnCover = appearance.lyricsOnCover,
                    controlScheme = appearance.controlScheme,
                    previewMode = true,
                )
            }
        }
        Text(
            text = stringResource(R.string.player_appearance_preview_full_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
