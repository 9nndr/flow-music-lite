package io.github.aedev.flow.ui.screens.settings.index

import io.github.aedev.flow.ui.components.settings.SettingEntry
import io.github.aedev.flow.ui.screens.equalizer.EqualizerIndex

/** Every option in Settings, in the order the pages show them. */
internal object SettingsIndex {
    val all: List<SettingEntry> by lazy {
        HomeIndex.all +
            AppearanceIndex.all +
            ThemeIndex.all +
            TasteIndex.all +
            DestinationIndex.all +
            LanguageRegionIndex.all +
            PlaybackIndex.all +
            EqualizerIndex.all +
            BufferIndex.all +
            QualityIndex.all +
            TopicsIndex.all +
            IntegrationsIndex.all +
            ScrobblingIndex.all +
            ProfilesIndex.all +
            DownloadsIndex.all +
            LocalMediaIndex.all +
            ChannelAutoDownloadIndex.all +
            NotificationsIndex.all +
            HistoryIndex.all +
            WellbeingIndex.all +
            DiagnosticsIndex.all +
            AboutIndex.all
    }
}
