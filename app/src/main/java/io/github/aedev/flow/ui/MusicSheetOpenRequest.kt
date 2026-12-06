package io.github.aedev.flow.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * A request to open the shell's music player from a screen that shows only the bar, such as the
 * appearance preview. The shell's own sheet opens, so the app still has one player, one session and
 * one notification; nothing here starts playback or builds a second player.
 */
internal object MusicSheetOpenRequest {
    private var counter by mutableIntStateOf(0)

    /** Read in composition: it changes whenever [request] is called. */
    val requests: Int get() = counter

    fun request() {
        counter += 1
    }
}
