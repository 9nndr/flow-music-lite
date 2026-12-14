package io.github.aedev.flow.ui.screens.settings.index

import io.github.aedev.flow.R
import io.github.aedev.flow.ui.components.settings.SettingAvailability
import io.github.aedev.flow.ui.components.settings.SettingEntry
import io.github.aedev.flow.ui.components.settings.SettingsDestination

internal object AppearanceIndex {
    private val page = SettingsDestination.APPEARANCE

    val interfaceMode =
        SettingEntry(
            key = "appearance.interface_mode",
            title = R.string.settings_item_interface_mode,
            summary = R.string.settings_item_interface_mode_subtitle,
            keywords = R.string.settings_keywords_interface_mode,
            section = R.string.settings_section_style,
            destination = page,
        )
    val uiScale =
        SettingEntry(
            key = "appearance.ui_scale",
            title = R.string.settings_ui_scale_title,
            section = R.string.settings_section_style,
            destination = page,
        )
    val loadingAnimation =
        SettingEntry(
            key = "appearance.loading_animation",
            title = R.string.settings_loading_animation_title,
            section = R.string.settings_section_style,
            destination = page,
        )

    val all = listOf(interfaceMode, uiScale, loadingAnimation)
}

internal object ThemeIndex {
    private val page = SettingsDestination.THEME


    val all = listOf(followSystem, lightModeTheme, darkModeTheme, darkModeStyle, style, palettes, materialYou)
}
