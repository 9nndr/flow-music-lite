package io.github.aedev.flow.ui.screens.settings.misc

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import io.github.aedev.flow.R
import io.github.aedev.flow.ui.components.settings.SettingEntry
import io.github.aedev.flow.ui.components.settings.SettingsDestination
import io.github.aedev.flow.ui.components.settings.SettingsPage
import io.github.aedev.flow.ui.components.settings.switch
import io.github.aedev.flow.ui.screens.settings.playback.PlaybackSettingsViewModel

internal object MiscIndex {
    val shakeToSkip =
        SettingEntry(
            key = "misc.shake_to_skip",
            title = R.string.misc_shake_title,
            summary = R.string.misc_shake_summary,
            section = R.string.settings_misc_title,
            destination = SettingsDestination.MISC,
        )
    val keepScreenOn =
        SettingEntry(
            key = "misc.keep_screen_on",
            title = R.string.misc_screen_on_title,
            summary = R.string.misc_screen_on_summary,
            section = R.string.settings_misc_title,
            destination = SettingsDestination.MISC,
        )
    val keepOverOtherApps =
        SettingEntry(
            key = "misc.keep_over_other_apps",
            title = R.string.misc_keep_playing_title,
            summary = R.string.misc_keep_playing_summary,
            section = R.string.settings_misc_title,
            destination = SettingsDestination.MISC,
        )
}

/** One page of music toggles, wired to the same saved settings as Player & playback. */
@Composable
internal fun MiscScreen(
    onBack: (() -> Unit)?,
    highlight: String?,
    viewModel: PlaybackSettingsViewModel = hiltViewModel(),
) {
    SettingsPage(
        title = stringResource(R.string.settings_misc_title),
        onBack = onBack,
        highlight = highlight,
    ) {
        group(key = "misc.main", header = R.string.settings_misc_title) {
            switch(MiscIndex.keepOverOtherApps, viewModel.playDuringCalls, viewModel::setPlayDuringCalls)
            switch(MiscIndex.shakeToSkip, viewModel.shakeToSkip, viewModel::setShakeToSkip)
            switch(MiscIndex.keepScreenOn, viewModel.keepScreenOn, viewModel::setKeepScreenOn)
        }
    }
}
