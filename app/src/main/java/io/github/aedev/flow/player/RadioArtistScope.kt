package io.github.aedev.flow.player

import io.github.aedev.flow.data.music.model.MusicTrack
import io.github.aedev.flow.data.recommendation.music.primaryArtistKey

/**
 * The artist page a station was started from. A station seeded while one of these is pending draws
 * only from that artist's catalogue, so tapping a song on an artist's page keeps playing that
 * artist instead of drifting off into a mix of everyone.
 */
data class RadioArtistScope(
    val channelId: String,
    val name: String,
) {
    private val id = channelId.trim()

    private val nameKey = name.trim().lowercase()

    /** Whether [track] is this artist's own work: any credited artist counts, not only the first. */
    fun owns(track: MusicTrack): Boolean {
        if (id.isNotEmpty() && track.channelId.trim() == id) return true
        if (track.primaryArtistKey() == id || track.primaryArtistKey() == nameKey) return true
        if (track.artist.trim().lowercase() == nameKey) return true
        // A poisoned list can hold untyped maps instead of credits; those simply never match.
        return runCatching {
            track.artists.any { it.id?.trim() == id || it.name.trim().lowercase() == nameKey }
        }.getOrDefault(false)
    }
}
