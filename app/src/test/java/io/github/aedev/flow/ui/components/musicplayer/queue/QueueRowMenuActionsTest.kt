package io.github.aedev.flow.ui.components.musicplayer.queue

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class QueueRowMenuActionsTest {
    @Test
    fun `a middle row moves either way`() {
        assertThat(queueRowMenuActions(index = 2, lastIndex = 5))
            .containsExactly(
                QueueRowMenuAction.PLAY_NEXT,
                QueueRowMenuAction.MOVE_UP,
                QueueRowMenuAction.MOVE_DOWN,
                QueueRowMenuAction.MOVE_TO_END,
                QueueRowMenuAction.REMOVE,
                QueueRowMenuAction.SELECT,
            ).inOrder()
    }

    @Test
    fun `the first row can't move up and the last can't move down`() {
        assertThat(queueRowMenuActions(index = 0, lastIndex = 3)).doesNotContain(QueueRowMenuAction.MOVE_UP)
        assertThat(queueRowMenuActions(index = 3, lastIndex = 3))
            .containsExactly(QueueRowMenuAction.PLAY_NEXT, QueueRowMenuAction.MOVE_UP, QueueRowMenuAction.REMOVE, QueueRowMenuAction.SELECT)
            .inOrder()
    }
}
