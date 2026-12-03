package io.github.aedev.flow.ui.screens.settings.misc

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.ui.components.settings.choice
import io.github.aedev.flow.ui.components.shared.FlowChoice
import io.github.aedev.flow.ui.components.shared.FlowChoiceDialog
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import io.github.aedev.flow.R
import io.github.aedev.flow.ui.components.settings.SettingEntry
import io.github.aedev.flow.ui.components.settings.SettingsDestination
import io.github.aedev.flow.ui.components.settings.SettingsPage
import io.github.aedev.flow.ui.components.settings.switch
import io.github.aedev.flow.ui.screens.settings.playback.PlaybackSettingsViewModel

internal object MiscIndex {
    val sleepAfterSongs =
        SettingEntry(
            key = "misc.sleep_after_songs",
            title = R.string.misc_sleep_songs_title,
            summary = R.string.misc_sleep_songs_summary,
            section = R.string.settings_misc_title,
            destination = SettingsDestination.MISC,
        )
    val shakeLevel =
        SettingEntry(
            key = "misc.shake_level",
            title = R.string.misc_shake_level_title,
            section = R.string.settings_misc_title,
            destination = SettingsDestination.MISC,
        )
    val faceDownPause =
        SettingEntry(
            key = "misc.face_down_pause",
            title = R.string.misc_face_down_title,
            summary = R.string.misc_face_down_summary,
            section = R.string.settings_misc_title,
            destination = SettingsDestination.MISC,
        )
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
    var dialog by rememberSaveable { mutableStateOf<Int?>(null) }
    val sleepSongs by viewModel.sleepAfterSongs.collectAsStateWithLifecycle()
    val shakeLevel by viewModel.shakeLevel.collectAsStateWithLifecycle()
    val offLabel = stringResource(R.string.misc_off)
    val songsLabel: (Int) -> String = { if (it == 0) offLabel else "$it" }
    val levelLabel: (Int) -> String =
        {
            when (it) {
                0 -> "\u0639\u0627\u0644\u064a\u0629"
                2 -> "\u0645\u0646\u062e\u0641\u0636\u0629"
                else -> "\u0645\u062a\u0648\u0633\u0637\u0629"
            }
        }
    SettingsPage(
        title = stringResource(R.string.settings_misc_title),
        onBack = onBack,
        highlight = highlight,
    ) {
        group(key = "misc.main", header = R.string.settings_misc_title) {
            switch(MiscIndex.keepOverOtherApps, viewModel.playDuringCalls, viewModel::setPlayDuringCalls)
            switch(MiscIndex.shakeToSkip, viewModel.shakeToSkip, viewModel::setShakeToSkip)
            switch(MiscIndex.keepScreenOn, viewModel.keepScreenOn, viewModel::setKeepScreenOn)
            choice(MiscIndex.shakeLevel, onClick = { dialog = 1 }) { levelLabel(shakeLevel) }
            choice(MiscIndex.sleepAfterSongs, onClick = { dialog = 0 }) { songsLabel(sleepSongs) }
            switch(MiscIndex.faceDownPause, viewModel.faceDownPause, viewModel::setFaceDownPause)
        }
    }

    if (dialog == 0) {
        FlowChoiceDialog(
            title = stringResource(R.string.misc_sleep_songs_title),
            options = listOf(0, 1, 2, 3, 5, 10, 20).map { FlowChoice(it, songsLabel(it)) },
            selected = sleepSongs,
            onSelect = viewModel::setSleepAfterSongs,
            onDismiss = { dialog = null },
        )
    }
    if (dialog == 1) {
        FlowChoiceDialog(
            title = stringResource(R.string.misc_shake_level_title),
            options = listOf(0, 1, 2).map { FlowChoice(it, levelLabel(it)) },
            selected = shakeLevel,
            onSelect = viewModel::setShakeLevel,
            onDismiss = { dialog = null },
        )
    }
}
