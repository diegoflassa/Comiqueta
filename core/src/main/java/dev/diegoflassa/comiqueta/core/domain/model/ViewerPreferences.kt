package dev.diegoflassa.comiqueta.core.domain.model

/**
 * The reading preferences the viewer applies and Settings edits. A preference never set reads as its default here,
 * so a fresh install shows one page at a time, every switch off, and preloads one page.
 */
data class ViewerPreferences(
    val pagesToPreloadAhead: Int = DEFAULT_PAGES_TO_PRELOAD_AHEAD,
    val isMangaMode: Boolean = false,
    val readingMode: ReadingMode = ReadingMode.SINGLE,
    val isPageFlipSoundEnabled: Boolean = false,
    val isEdgeMatchingEnabled: Boolean = false,
) {
    companion object {
        const val DEFAULT_PAGES_TO_PRELOAD_AHEAD = 1
    }
}

/**
 * One change to [ViewerPreferences], as Settings or the reader makes it. Manga mode has no case: nothing in the app sets it.
 */
sealed interface ViewerPreferenceUpdate {
    /** How many pages the viewer decodes ahead; a negative count is kept as 0. */
    data class PagesToPreloadAhead(val count: Int) : ViewerPreferenceUpdate
    data class Reading(val mode: ReadingMode) : ViewerPreferenceUpdate
    data class PageFlipSound(val enabled: Boolean) : ViewerPreferenceUpdate
    /** Whether the space round a page takes the colour of the page's own border. */
    data class EdgeMatching(val enabled: Boolean) : ViewerPreferenceUpdate
}
