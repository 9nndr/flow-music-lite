package io.github.aedev.flow.ui.screens.library

import io.github.aedev.flow.ui.components.library.LibrarySection

/** Saved Shorts goes with the Shorts content switch as well as its own. */
internal fun visibleContentSections(
    hidden: Set<LibrarySection>,
    separatePlaylistKinds: Boolean,
    shortsEnabled: Boolean,
): List<LibrarySection> =
    LibrarySection
        .content(separatePlaylistKinds)
        .filter { it !in hidden && it !in VideoOnlySections }

/** Notes goes with the notes switch in Content settings as well as its own. */
private val VideoOnlySections = setOf(LibrarySection.SAVED_SHORTS, LibrarySection.WATCH_LATER, LibrarySection.LIKED_VIDEOS, LibrarySection.VIDEO_PLAYLISTS, LibrarySection.LOCAL_MEDIA)

internal fun visibleSettingsSections(
    hidden: Set<LibrarySection>,
    notesEnabled: Boolean,
): List<LibrarySection> = LibrarySection.settingsAndData.filter { it !in hidden && it != LibrarySection.NOTES }
