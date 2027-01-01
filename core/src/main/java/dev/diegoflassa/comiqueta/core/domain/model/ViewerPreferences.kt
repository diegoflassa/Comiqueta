package dev.diegoflassa.comiqueta.core.domain.model

/**
 * The reading preferences the viewer applies and Settings edits. A preference never set reads as its default here,
 * so a fresh install shows one page at a time, read left to right, every switch off, preloads one page, and has the page
 * sound at half volume.
 */
data class ViewerPreferences(
    val pagesToPreloadAhead: Int = DEFAULT_PAGES_TO_PRELOAD_AHEAD,
    // For a comic with no direction of its own
    val readingDirection: ReadingDirection = ReadingDirection.LEFT_TO_RIGHT,
    val readingMode: ReadingMode = ReadingMode.SINGLE,
    val isPageFlipSoundEnabled: Boolean = false,
    // In percent of the phone's system volume; used while the sound is on
    val pageFlipSoundVolume: Int = DEFAULT_PAGE_FLIP_SOUND_VOLUME,
    val isEdgeMatchingEnabled: Boolean = false,
) {
    companion object {
        const val DEFAULT_PAGES_TO_PRELOAD_AHEAD = 1
        const val DEFAULT_PAGE_FLIP_SOUND_VOLUME = 50
        // Below this it is hardly heard; silence is what the switch is for
        const val MIN_PAGE_FLIP_SOUND_VOLUME = 10
        const val MAX_PAGE_FLIP_SOUND_VOLUME = 100
    }
}

/**
 * One change to [ViewerPreferences], as Settings or the reader makes it.
 */
sealed interface ViewerPreferenceUpdate {
    /** How many pages the viewer decodes ahead; a negative count is kept as 0. */
    data class PagesToPreloadAhead(val count: Int) : ViewerPreferenceUpdate
    data class Reading(val mode: ReadingMode) : ViewerPreferenceUpdate
    /** Which way to read a comic with no direction of its own. */
    data class Direction(val direction: ReadingDirection) : ViewerPreferenceUpdate
    data class PageFlipSound(val enabled: Boolean) : ViewerPreferenceUpdate
    /** A volume outside the allowed range is kept at its nearest end. */
    data class PageFlipSoundVolume(val percent: Int) : ViewerPreferenceUpdate
    /** Whether the space round a page takes the colour of the page's own border. */
    data class EdgeMatching(val enabled: Boolean) : ViewerPreferenceUpdate
}
