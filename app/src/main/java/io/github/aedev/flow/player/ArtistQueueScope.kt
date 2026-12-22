package io.github.aedev.flow.player

import io.github.aedev.flow.data.music.model.MusicTrack

/**
 * Playback started on an artist's page: that page's whole song list, in its order. The queue plays
 * it straight through and then starts the same list again, so no other artist is ever pulled in.
 */
data class ArtistQueueScope(
    val name: String,
    val tracks: List<MusicTrack>,
)
