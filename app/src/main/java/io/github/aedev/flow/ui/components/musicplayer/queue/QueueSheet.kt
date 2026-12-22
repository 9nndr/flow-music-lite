package io.github.aedev.flow.ui.components.musicplayer.queue

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.data.music.model.MusicTrack
import io.github.aedev.flow.player.RepeatMode

/** The pull-up queue sheet used where there is no room for a side pane. */
@Composable
internal fun QueueSheet(
    sheetCornerRadius: Dp,
    queue: List<MusicTrack>,
    currentIndex: Int,
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    radioEnabled: Boolean,
    downloadedTrackIds: Set<String>,
    swipes: QueueSwipes,
    actions: QueueActions,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier = Modifier,
) {
    val selection = remember { QueueSelection() }
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = sheetCornerRadius, topEnd = sheetCornerRadius),
        shadowElevation = 24.dp,
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .then(dragHandleModifier),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(width = 42.dp, height = 4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
                    )
                }
                QueueHeader(
                    trackCount = queue.size,
                    shuffleEnabled = shuffleEnabled,
                    repeatMode = repeatMode,
                    radioEnabled = radioEnabled,
                    onShuffleQueue = actions.onShuffleQueue,
                    onCycleRepeat = actions.onCycleRepeat,
                    onToggleRadio = actions.onToggleRadio,
                    onSelect = { selection.start() },
                )
            }

            QueueList(
                queue = queue,
                currentIndex = currentIndex,
                isPlaying = isPlaying,
                downloadedTrackIds = downloadedTrackIds,
                swipes = swipes,
                actions = actions,
                modifier = Modifier.weight(1f),
                selection = selection,
            )
        }
    }
}
