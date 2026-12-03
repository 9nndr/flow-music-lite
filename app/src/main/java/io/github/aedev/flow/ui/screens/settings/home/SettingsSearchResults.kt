package io.github.aedev.flow.ui.screens.settings.home

import android.content.res.Resources
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.aedev.flow.BuildConfig
import io.github.aedev.flow.R
import io.github.aedev.flow.ui.components.settings.LocalNewSettings
import io.github.aedev.flow.ui.components.settings.SettingEntry
import io.github.aedev.flow.ui.components.settings.SettingsDestination
import io.github.aedev.flow.ui.components.settings.SettingsListScope
import io.github.aedev.flow.ui.components.shared.FlowEmptyState
import io.github.aedev.flow.ui.components.shared.FlowNavRow
import io.github.aedev.flow.ui.components.shared.LocalDpadNavigation
import io.github.aedev.flow.ui.screens.settings.index.DestinationIndex
import io.github.aedev.flow.ui.screens.settings.index.SearchableSetting
import io.github.aedev.flow.ui.screens.settings.index.SettingsIndex

private const val BREADCRUMB_SEPARATOR = " › "

private val HiddenDestinations =
    setOf(
        SettingsDestination.TASTE,
        SettingsDestination.TOPICS,
        SettingsDestination.LANGUAGE_REGION,
        SettingsDestination.HISTORY,
        SettingsDestination.WELLBEING,
        SettingsDestination.MISC,
        SettingsDestination.PROFILES,
        SettingsDestination.LOCAL_MEDIA,
        SettingsDestination.CHANNEL_AUTO_DOWNLOAD,
        SettingsDestination.ABOUT,
        SettingsDestination.DIAGNOSTICS,
    )

private val HiddenKeyPrefixes =
    listOf(
        "home.support", "appearance.video_card_style", "appearance.card_", "player_appearance.video", "player_appearance.shorts", "downloads.video", "downloads.quick", "downloads.codec", "downloads.subtitle", "downloads.channel", "downloads.local", "playback.long_press", "playback.related_videos", "playback.watch_actions", "playback.comments", "playback.comment", "playback.captions", "playback.subtitle", "playback.auto_captions", "playback.pip", "playback.auto_pip", "playback.cast", "playback.open_fullscreen", "playback.tilt_fullscreen", "playback.pause_video", "playback.speed_per_channel", "playback.continue_watching", "playback.music_video_switch", "date_time.override.watch", "navigation_bar.home", "navigation_bar.shorts", "navigation_bar.music", "navigation_bar.search", "navigation_bar.explore", "navigation_bar.downloads", "navigation_bar.local_media", "content.home", "content.subs", "content.shorts", "content.watch", "content.notes", "content.channel", "quality.shorts", "quality.video", "quality.thumb", "integrations.sponsor", "integrations.dearrow", "integrations.dislikes", "notifications.newVideos", "notifications.shorts", "home.deep", "home.persona",
        "about.website", "about.github", "about.reddit", "about.creator",
        "about.license", "about.newpipe", "about.notices", "about.changelog",
    )

/** Every option this build and device can show, with its strings resolved for the current locale. */
@Composable
internal fun rememberSearchableSettings(): List<SearchableSetting> {
    val resources = LocalContext.current.resources
    val configuration = LocalConfiguration.current
    val onTv = LocalDpadNavigation.current
    return remember(configuration, onTv) {
        SettingsIndex.all
            .filter { it.availability.isAvailable(githubFeatures = BuildConfig.UPDATER_ENABLED, sdk = Build.VERSION.SDK_INT, tv = onTv) }
            .filter { DestinationIndex.isReachable(it, onTv) }
            .filter { entry ->
                entry.destination !in HiddenDestinations &&
                    entry.destination.path.none { it in HiddenDestinations } &&
                    HiddenKeyPrefixes.none { entry.key.startsWith(it) }
            }
            .map { it.resolve(resources) }
    }
}

private fun SettingEntry.resolve(resources: Resources): SearchableSetting {
    val pageTitles =
        destination.path
            .filter { it != SettingsDestination.HOME }
            .map { resources.getString(it.titleRes) }
    val sectionTitle = section?.let(resources::getString)
    val crumbs = (pageTitles + listOfNotNull(sectionTitle)).ifEmpty { listOf(resources.getString(R.string.settings_title)) }
    return SearchableSetting(
        entry = this,
        title = resources.getString(title),
        summary = summary?.let(resources::getString),
        keywords =
            keywords
                ?.let(resources::getString)
                ?.split(',')
                ?.map(String::trim)
                ?.filter(String::isNotEmpty)
                .orEmpty(),
        breadcrumb = crumbs.joinToString(BREADCRUMB_SEPARATOR),
    )
}

/** The ranked results for a settings search, or an empty state when nothing matches. */
internal fun SettingsListScope.searchResults(
    query: String,
    results: List<SearchableSetting>,
    onResultClick: (SettingEntry) -> Unit,
) {
    if (results.isEmpty()) {
        item("search#empty") {
            FlowEmptyState(
                title = stringResource(R.string.settings_search_no_results, query),
                icon = Icons.Outlined.SearchOff,
            )
        }
        return
    }
    group(key = "search#results") {
        results.forEach { result ->
            row(result.entry.key) { shape ->
                FlowNavRow(
                    title = result.title,
                    supportingText = result.breadcrumb,
                    onClick = { onResultClick(result.entry) },
                    shape = shape,
                    titleBadge = result.entry.key in LocalNewSettings.current,
                )
            }
        }
    }
}
