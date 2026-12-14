package io.github.aedev.flow.ui.screens.settings.index

import io.github.aedev.flow.R
import io.github.aedev.flow.ui.components.settings.SettingAvailability
import io.github.aedev.flow.ui.components.settings.SettingEntry
import io.github.aedev.flow.ui.components.settings.SettingsDestination

internal object IntegrationsIndex {
    private val page = SettingsDestination.INTEGRATIONS

    val aiListBlock =
        SettingEntry(
            key = "integrations.ai_list.block",
            title = R.string.ai_list_block_title,
            summary = R.string.ai_list_block_summary,
            keywords = R.string.settings_keywords_ai_list,
            section = R.string.ai_list_title,
            destination = page,
        )
    val aiListWarn =
        SettingEntry(
            key = "integrations.ai_list.warn",
            title = R.string.ai_list_warn_title,
            summary = R.string.ai_list_warn_summary,
            keywords = R.string.settings_keywords_ai_list,
            section = R.string.ai_list_title,
            destination = page,
        )
    val aiMusicBlock =
        SettingEntry(
            key = "integrations.ai_music.block",
            title = R.string.ai_music_block_title,
            summary = R.string.ai_music_block_summary,
            keywords = R.string.settings_keywords_ai_list,
            section = R.string.ai_list_title,
            destination = page,
        )
    val aiHidden =
        SettingEntry(
            key = "integrations.ai_list.hidden",
            title = R.string.ai_hidden_title,
            summary = R.string.ai_hidden_summary,
            keywords = R.string.settings_keywords_ai_list,
            section = R.string.ai_list_title,
            destination = page,
        )
    val aiListServer =
        SettingEntry(
            key = "integrations.ai_list.server",
            title = R.string.ai_list_source_title,
            keywords = R.string.settings_keywords_ai_list,
            section = R.string.ai_list_title,
            destination = page,
        )
    val aiMusicSoulSource =
        SettingEntry(
            key = "integrations.ai_music.source.soul",
            title = R.string.ai_music_attribution_soul_title,
            summary = R.string.ai_music_attribution_soul_summary,
            keywords = R.string.settings_keywords_ai_list,
            section = R.string.ai_list_title,
            destination = page,
        )
    val aiMusicBlockerSource =
        SettingEntry(
            key = "integrations.ai_music.source.blocker",
            title = R.string.ai_music_attribution_blocker_title,
            summary = R.string.ai_music_attribution_blocker_summary,
            keywords = R.string.settings_keywords_ai_list,
            section = R.string.ai_list_title,
            destination = page,
        )
    val aiListSource =
        SettingEntry(
            key = "integrations.ai_list.source",
            title = R.string.ai_list_attribution_title,
            summary = R.string.ai_list_attribution_summary,
            keywords = R.string.settings_keywords_ai_list,
            section = R.string.ai_list_title,
            destination = page,
        )
    val discord =
        SettingEntry(
            key = "integrations.discord",
            title = R.string.discord_presence_enable,
            summary = R.string.discord_presence_enable_description,
            keywords = R.string.settings_keywords_discord,
            section = R.string.discord_presence_title,
            availability = SettingAvailability.GithubOnly,
            destination = page,
        )
    val discordAccount =
        SettingEntry(
            key = "integrations.discord.account",
            title = R.string.discord_presence_account,
            keywords = R.string.settings_keywords_discord,
            section = R.string.discord_presence_title,
            availability = SettingAvailability.GithubOnly,
            destination = page,
        )

    val all =
        listOf(
            aiListBlock,
            aiListWarn,
            aiMusicBlock,
            aiHidden,
            aiListServer,
            aiListSource,
            aiMusicSoulSource,
            aiMusicBlockerSource,
            discord,
            discordAccount,
        )
}
