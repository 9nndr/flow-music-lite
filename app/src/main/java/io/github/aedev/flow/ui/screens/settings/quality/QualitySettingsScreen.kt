package io.github.aedev.flow.ui.screens.settings.quality

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.MusicAudioQuality
import io.github.aedev.flow.ui.components.settings.SettingsPage
import io.github.aedev.flow.ui.components.settings.option
import io.github.aedev.flow.ui.screens.settings.index.QualityIndex

/** The quality music is fetched at. */
@Composable
internal fun QualitySettingsScreen(
    onBack: (() -> Unit)?,
    highlight: String?,
    tab: String?,
    viewModel: QualitySettingsViewModel = hiltViewModel(),
) {
    val music by viewModel.music.collectAsStateWithLifecycle()
    val musicLabels = MusicQualities.associateWith { stringResource(musicQualityLabel(it)) }
    val musicAutoSummary = stringResource(R.string.settings_music_quality_auto_summary)

    SettingsPage(
        title = stringResource(R.string.quality),
        onBack = onBack,
        highlight = highlight,
    ) {
        group(key = QualityIndex.music.key, header = R.string.music_quality_header) {
            MusicQualities.forEach { quality ->
                option(
                    key = "quality.music.${quality.name}",
                    label = musicLabels.getValue(quality),
                    supportingText = musicAutoSummary.takeIf { quality == MusicAudioQuality.AUTO },
                    selected = music == quality,
                    onClick = { viewModel.setMusic(quality) },
                )
            }
        }
    }
}
