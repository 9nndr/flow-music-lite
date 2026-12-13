package io.github.aedev.flow.ui.screens.settings.index

import io.github.aedev.flow.R
import io.github.aedev.flow.ui.components.settings.SettingEntry
import io.github.aedev.flow.ui.components.settings.SettingsDestination

internal object PlaybackLyricsIndex {
    private val page = SettingsDestination.PLAYBACK

    val lyricsOnLockScreenTiming =
        SettingEntry(
            key = "playback.lyrics_on_lock_screen_timing",
            title = R.string.lyrics_on_lock_screen_timing,
            summary = R.string.lyrics_on_lock_screen_timing_summary,
            section = R.string.settings_section_music,
            destination = page,
        )
    val lyricsProviders =
        SettingEntry(
            key = "playback.lyrics_providers",
            title = R.string.lyrics_provider_title,
            summary = R.string.lyrics_provider_subtitle,
            section = R.string.settings_section_music,
            destination = page,
        )

    val all =
        listOf(
            lyricsOnLockScreen,
            lyricsOnLockScreenTiming,
            lyricsInMiniPlayer,
            lyricsSponsorBlockTiming,
            lyricsOnDemand,
            lyricsProviders,
        )
}
