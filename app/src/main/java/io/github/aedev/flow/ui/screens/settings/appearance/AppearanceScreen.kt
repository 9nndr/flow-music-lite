package io.github.aedev.flow.ui.screens.settings.appearance

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.aedev.flow.R
import io.github.aedev.flow.data.local.LoadingAnimation
import io.github.aedev.flow.platform.AppUiMode
import io.github.aedev.flow.ui.components.settings.SettingsDestination
import io.github.aedev.flow.ui.components.settings.SettingsPage
import io.github.aedev.flow.ui.components.settings.SettingsTarget
import io.github.aedev.flow.ui.components.settings.choice
import io.github.aedev.flow.ui.components.settings.nav
import io.github.aedev.flow.ui.components.shared.FlowChoice
import io.github.aedev.flow.ui.components.shared.FlowChoiceDialog
import io.github.aedev.flow.ui.screens.settings.index.AppearanceIndex
import io.github.aedev.flow.ui.screens.settings.index.DestinationIndex
import io.github.aedev.flow.ui.theme.ThemeCatalog
import io.github.aedev.flow.ui.theme.ThemeMode

/** How Flow looks: the theme, the screen size, the interface mode and the loading animation. */
@Composable
internal fun AppearanceScreen(
    onBack: (() -> Unit)?,
    highlight: String?,
    onNavigate: (SettingsTarget) -> Unit,
    viewModel: AppearanceViewModel = hiltViewModel(),
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val themeVariant by viewModel.themeVariant.collectAsStateWithLifecycle()
    val interfaceMode by viewModel.interfaceMode.collectAsStateWithLifecycle()
    val uiScale by viewModel.uiScalePercent.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showUiScaleDialog by rememberSaveable { mutableStateOf(false) }
    var showInterfaceDialog by rememberSaveable { mutableStateOf(false) }
    var showLoadingAnimationDialog by rememberSaveable { mutableStateOf(false) }

    val themeSummary =
        if (themeMode == ThemeMode.SYSTEM) {
            stringResource(R.string.theme_name_system_default)
        } else {
            stringResource(
                R.string.settings_value_pair,
                stringResource(ThemeCatalog.nameRes(themeMode)),
                stringResource(themeVariantLabel(themeVariant)),
            )
        }
    val interfaceSummary = stringResource(interfaceModeLabel(interfaceMode))

    SettingsPage(
        title = stringResource(R.string.appearance_title),
        onBack = onBack,
        highlight = highlight,
        snackbarHostState = snackbarHostState,
    ) {
        group(key = "appearance.style", header = R.string.settings_section_style) {
            nav(
                DestinationIndex.entry(SettingsDestination.THEME),
                value = themeSummary,
                icon = Icons.Outlined.Palette,
                onClick = { onNavigate(SettingsTarget(SettingsDestination.THEME)) },
            )
            nav(
                AppearanceIndex.uiScale,
                value = "$uiScale%",
                icon = Icons.Outlined.TextFields,
                showChevron = false,
                onClick = { showUiScaleDialog = true },
            )
            nav(
                AppearanceIndex.interfaceMode,
                value = interfaceSummary,
                icon = Icons.Outlined.Tv,
                showChevron = false,
                onClick = { showInterfaceDialog = true },
            )
            choice(AppearanceIndex.loadingAnimation, onClick = { showLoadingAnimationDialog = true }, icon = Icons.Outlined.Animation) {
                val animation by viewModel.loadingAnimation.collectAsStateWithLifecycle()
                stringResource(loadingAnimationLabel(animation))
            }
        }
    }

    if (showUiScaleDialog) {
        FlowChoiceDialog(
            title = stringResource(R.string.settings_ui_scale_title),
            options = listOf(60, 70, 80, 90, 100).map { FlowChoice(it, "$it%") },
            selected = uiScale,
            onSelect = viewModel::setUiScalePercent,
            onDismiss = { showUiScaleDialog = false },
        )
    }

    if (showLoadingAnimationDialog) {
        val animation by viewModel.loadingAnimation.collectAsStateWithLifecycle()
        FlowChoiceDialog(
            title = stringResource(R.string.settings_loading_animation_title),
            options = LoadingAnimation.entries.map { FlowChoice(it, stringResource(loadingAnimationLabel(it))) },
            selected = animation,
            onSelect = viewModel::setLoadingAnimation,
            onDismiss = { showLoadingAnimationDialog = false },
        )
    }

    if (showInterfaceDialog) {
        FlowChoiceDialog(
            title = stringResource(R.string.interface_mode_title),
            options =
                AppUiMode.entries.map { mode ->
                    FlowChoice(mode, stringResource(interfaceModeLabel(mode)), stringResource(interfaceModeSummary(mode)))
                },
            selected = interfaceMode,
            onSelect = viewModel::setInterfaceMode,
            onDismiss = { showInterfaceDialog = false },
        )
    }
}

private fun loadingAnimationLabel(animation: LoadingAnimation): Int =
    when (animation) {
        LoadingAnimation.PULSE -> R.string.loading_animation_pulse
        LoadingAnimation.SUBTLE_PULSE -> R.string.loading_animation_subtle_pulse
        LoadingAnimation.SHIMMER -> R.string.loading_animation_shimmer
    }

private fun interfaceModeLabel(mode: AppUiMode): Int =
    when (mode) {
        AppUiMode.AUTOMATIC -> R.string.interface_mode_automatic
        AppUiMode.MOBILE -> R.string.interface_mode_mobile
        AppUiMode.TV -> R.string.interface_mode_tv
    }

private fun interfaceModeSummary(mode: AppUiMode): Int =
    when (mode) {
        AppUiMode.AUTOMATIC -> R.string.interface_mode_automatic_summary
        AppUiMode.MOBILE -> R.string.interface_mode_mobile_summary
        AppUiMode.TV -> R.string.interface_mode_tv_summary
    }
