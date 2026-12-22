package io.github.aedev.flow.player

import io.github.aedev.flow.data.music.model.MusicArtist
import io.github.aedev.flow.data.music.model.MusicTrack
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** An artist station must never pick up someone else's song. */
class RadioArtistScopeTest {
    private val scope = RadioArtistScope(channelId = "UCamrdiab", name = "Amr Diab")

    private fun track(
        id: String,
        artist: String,
        channelId: String = "",
        artists: List<MusicArtist> = emptyList(),
    ) = MusicTrack(
        videoId = id,
        title = id,
        artist = artist,
        thumbnailUrl = "",
        duration = 200,
        channelId = channelId,
        artists = artists,
    )

    @Test
    fun `a song on the artist's own channel belongs to them`() {
        assertTrue(scope.owns(track("a", "Amr Diab", channelId = "UCamrdiab")))
    }

    @Test
    fun `a song credited to the artist by name belongs to them`() {
        assertTrue(scope.owns(track("b", "Amr Diab")))
    }

    @Test
    fun `a song credited to the artist in its artists list belongs to them`() {
        assertTrue(scope.owns(track("c", "Various", artists = listOf(MusicArtist("Amr Diab", "UCamrdiab")))))
    }

    @Test
    fun `another artist's song does not belong to them`() {
        assertFalse(scope.owns(track("d", "Tamer Hosny", channelId = "UCtamer")))
    }

    @Test
    fun `a name that only contains the artist's is not the artist`() {
        assertFalse(scope.owns(track("e", "Amr Diab Tribute Band")))
    }
}
