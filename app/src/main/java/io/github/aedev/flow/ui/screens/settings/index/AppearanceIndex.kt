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

    val followSystem =
        SettingEntry(
            key = "theme.follow_system",
            title = R.string.settings_theme_follow_system,
            summary = R.string.settings_theme_follow_system_summary,
            keywords = R.string.settings_keywords_theme,
            destination = page,
        )
    val lightModeTheme =
        SettingEntry(
            key = "theme.light_mode_theme",
            title = R.string.appearance_system_light_theme,
            destination = page,
            revealVia = followSystem.key,
        )
    val darkModeTheme =
        SettingEntry(
            key = "theme.dark_mode_theme",
            title = R.string.appearance_system_dark_theme,
            destination = page,
            revealVia = followSystem.key,
        )
    val darkModeStyle =
        SettingEntry(
            key = "theme.dark_mode_style",
            title = R.string.appearance_system_dark_surface,
            keywords = R.string.settings_keywords_style,
            destination = page,
            revealVia = followSystem.key,
        )
    val style =
        SettingEntry(
            key = "theme.style",
            title = R.string.appearance_variant_title,
            keywords = R.string.settings_keywords_style,
            destination = page,
        )
    val palettes =
        SettingEntry(
            key = "theme.palettes",
            title = R.string.settings_theme_palettes,
            keywords = R.string.settings_keywords_theme,
            destination = page,
        )
    val materialYou =
        SettingEntry(
            key = "theme.material_you",
            title = R.string.theme_name_material_you,
            summary = R.string.theme_desc_material_you,
            destination = page,
            revealVia = palettes.key,
            availability = SettingAvailability.MinSdk(android.os.Build.VERSION_CODES.S),
        )

    val all = listOf(followSystem, lightModeTheme, darkModeTheme, darkModeStyle, style, palettes, materialYou)
}
