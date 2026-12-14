package io.github.aedev.flow.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.navigation.NavHostController
import io.github.aedev.flow.R
import io.github.aedev.flow.data.audio.eq.EqState
import io.github.aedev.flow.data.local.MiniBarSwipeAction
import io.github.aedev.flow.data.local.PlayerPreferences
import io.github.aedev.flow.data.model.Video
import io.github.aedev.flow.data.shorts.queue.ShortsQueueSource
import io.github.aedev.flow.player.BackgroundPlaybackPolicy
import io.github.aedev.flow.player.EnhancedMusicPlayerManager
import io.github.aedev.flow.player.EnhancedPlayerManager
import io.github.aedev.flow.player.GlobalPlayerState
import io.github.aedev.flow.ui.components.equalizer.LocalEqualizerState
import io.github.aedev.flow.ui.components.layout.FlowBottomInsets
import io.github.aedev.flow.ui.components.layout.LocalFlowBottomInsets
import io.github.aedev.flow.ui.components.music.sheet.LocalMusicMenus
import io.github.aedev.flow.ui.components.music.sheet.MusicMenuSheets
import io.github.aedev.flow.ui.components.music.sheet.MusicMenus
import io.github.aedev.flow.ui.components.musicplayer.sheet.MusicPlayerSheetState
import io.github.aedev.flow.ui.components.musicplayer.sheet.UnifiedMusicPlayerSheet
import io.github.aedev.flow.ui.components.shared.LocalMediaOpenOrigins
import io.github.aedev.flow.ui.components.shared.MediaMiniBarBounds
import io.github.aedev.flow.ui.components.shared.MediaOpenOrigins
import io.github.aedev.flow.ui.components.shared.quickactions.QuickActionsHost
import io.github.aedev.flow.ui.components.shared.quickactions.sharedQuickActionsViewModel
import io.github.aedev.flow.ui.components.videoplayer.BackgroundQueueTransport
import io.github.aedev.flow.ui.components.videoplayer.MiniPlayerDock
import io.github.aedev.flow.ui.components.videoplayer.PlayerDraggableState
import io.github.aedev.flow.ui.components.videoplayer.PlayerSheetValue
import io.github.aedev.flow.ui.components.videoplayer.SheetOpenOrigin
import io.github.aedev.flow.ui.components.videoplayer.VideoBackgroundBar
import io.github.aedev.flow.ui.components.videoplayer.VideoBarSwipeActions
import io.github.aedev.flow.ui.screens.player.VideoPlayerHost
import io.github.aedev.flow.ui.screens.player.VideoPlayerViewModel
import io.github.aedev.flow.ui.screens.player.dialogs.PlayerQueueSheetHost
import io.github.aedev.flow.ui.screens.player.state.SheetOnNewVideo
import io.github.aedev.flow.ui.screens.player.state.VideoPlayerUiState
import io.github.aedev.flow.ui.screens.player.state.sheetOnNewVideo
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** The music player drawn over every page, with the menus and quick actions that open on top of it. */
@Composable
internal fun FlowPlayerOverlays(
    mediaNavigator: FlowMediaNavigator,
    showMusicSheet: Boolean,
    musicPlayerSheetState: MusicPlayerSheetState,
    containerWidth: Dp,
    containerHeight: Dp,
    miniBarBounds: MediaMiniBarBounds,
    musicMenus: MusicMenus,
    equalizerState: StateFlow<EqState>,
    bottomInsets: FlowBottomInsets,
    openOrigins: MediaOpenOrigins,
    snackbarHostState: androidx.compose.material3.SnackbarHostState,
) {
    val density = LocalDensity.current
    val currentMusicTrack by EnhancedMusicPlayerManager.currentTrack.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val playerPreferences = remember(context) { PlayerPreferences(context) }
    val swipeLeftAction by playerPreferences.miniBarSwipeLeftAction.collectAsState(initial = MiniBarSwipeAction.CLOSE)
    val swipeRightAction by playerPreferences.miniBarSwipeRightAction.collectAsState(initial = MiniBarSwipeAction.CLOSE)
    val lyricsInMiniPlayer by playerPreferences.lyricsInMiniPlayer.collectAsState(initial = false)

    CompositionLocalProvider(
        *mediaNavigationLocals(mediaNavigator),
        LocalMediaOpenOrigins provides openOrigins,
        LocalMusicMenus provides musicMenus,
        LocalEqualizerState provides equalizerState,
        LocalFlowBottomInsets provides bottomInsets,
    ) {
        val track = currentMusicTrack
        if (showMusicSheet && track != null) {
            UnifiedMusicPlayerSheet(
                state = musicPlayerSheetState,
                containerWidth = containerWidth,
                containerHeight = containerHeight,
                miniBounds = miniBarBounds,
                restingBottomPx = { bottomInsets.miniPlayerBaselinePx(density) },
                miniDockShiftPx = bottomInsets::miniPlayerDockShiftPx,
                track = track,
                swipeLeftAction = swipeLeftAction,
                swipeRightAction = swipeRightAction,
                lyricsInMiniPlayer = lyricsInMiniPlayer,
                onDismiss = {
                    EnhancedMusicPlayerManager.stop()
                    EnhancedMusicPlayerManager.clearCurrentTrack()
                },
            )
        }

        MusicMenuSheets(musicMenus)
        QuickActionsHost(snackbarHostState)
    }
}
