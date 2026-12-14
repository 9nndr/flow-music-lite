package io.github.aedev.flow.ui.screens.settings.index

import io.github.aedev.flow.R
import io.github.aedev.flow.ui.components.settings.SettingAvailability
import io.github.aedev.flow.ui.components.settings.SettingEntry
import io.github.aedev.flow.ui.components.settings.SettingsDestination

internal object PlaybackIndex {
    private val page = SettingsDestination.PLAYBACK

    val backgroundPlay =
        SettingEntry(
            key = "playback.background_play",
            title = R.string.player_settings_background_play,
            summary = R.string.player_settings_background_play_subtitle,
            section = R.string.playback_header,
            destination = page,
        )
    val keepPlayingAfterSwipe =
        SettingEntry(
            key = "playback.keep_playing_after_swipe",
            title = R.string.player_settings_keep_playing_after_swipe,
            summary = R.string.player_settings_keep_playing_after_swipe_subtitle,
            section = R.string.playback_header,
            destination = page,
        )
    val autoplay =
        SettingEntry(
            key = "playback.autoplay",
            title = R.string.player_settings_autoplay,
            summary = R.string.player_settings_autoplay_subtitle,
            keywords = R.string.settings_keywords_autoplay,
            section = R.string.playback_header,
            destination = page,
        )
    val queueAutoplay =
        SettingEntry(
            key = "playback.queue_autoplay",
            title = R.string.player_settings_queue_autoplay,
            summary = R.string.player_settings_queue_autoplay_subtitle,
            keywords = R.string.settings_keywords_autoplay,
            section = R.string.playback_header,
            destination = page,
        )
    val speedPresets =
        SettingEntry(
            key = "playback.speed_presets",
            title = R.string.player_settings_custom_speeds_header,
            section = R.string.settings_section_speed,
            revealVia = "playback.custom_speeds",
            destination = page,
        )
    val normalizeVolume =
        SettingEntry(
            key = "playback.normalize_volume",
            title = R.string.player_settings_normalize_volume,
            summary = R.string.player_settings_normalize_volume_summary,
            section = R.string.eq_settings_section,
            destination = page,
        )
    val musicNormalizeVolume =
        SettingEntry(
            key = "playback.music_normalize_volume",
            title = R.string.music_normalize_volume_title,
            summary = R.string.music_normalize_volume_desc,
            section = R.string.settings_section_music,
            destination = page,
        )
    val resumeFromHeadphones =
        SettingEntry(
            key = "playback.resume_from_headphones",
            title = R.string.settings_resume_from_headphones_title,
            summary = R.string.settings_resume_from_headphones_summary,
            section = R.string.settings_section_music,
            destination = page,
        )

    val all =
        listOf(
            backgroundPlay,
            keepPlayingAfterSwipe,
            autoplay,
            queueAutoplay,
            normalizeVolume,
            speedPresets,
        ) +
            PlaybackGesturesIndex.all +
            listOf(
            ) +
            listOf(
                musicNormalizeVolume,
            ) +
            PlaybackCrossfadeIndex.all +
            listOf(
                resumeFromHeadphones,
            ) +
            PlaybackLyricsIndex.all
}
