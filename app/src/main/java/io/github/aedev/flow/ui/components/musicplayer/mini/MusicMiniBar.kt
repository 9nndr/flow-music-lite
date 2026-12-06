package io.github.aedev.flow.ui.components.musicplayer.mini

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.aedev.flow.data.music.model.MusicTrack
import io.github.aedev.flow.ui.components.musicplayer.lyrics.SyncedLines

/**
 * The music mini bar as one composable: the bar's surface in the user's chosen background with the
 * collapsed player on it. The shell's music sheet draws it as the collapsed layer, and the
 * appearance preview draws the same thing inside its own page, so both hosts show one bar rather
 * than two drawings of one.
 */
@Composable
internal fun MusicMiniBar(
    track: MusicTrack,
    look: MiniPlayerLook,
    controlScheme: ColorScheme,
    appScheme: ColorScheme,
    modifier: Modifier = Modifier,
    animationsEnabled: Boolean = true,
    showPrevious: Boolean = false,
    lyrics: SyncedLines? = null,
    actions: MiniBarActions? = null,
) {
    MiniBarSurface(look.background, track.listThumbnailUrl, controlScheme, appScheme, modifier) {
        MiniPlayerContent(
            track = track,
            animationsEnabled = animationsEnabled,
            showPrevious = showPrevious,
            lyrics = lyrics,
            look = look,
            actions = actions,
        )
    }
}
