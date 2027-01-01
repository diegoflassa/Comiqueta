package dev.diegoflassa.comiqueta.viewer.ui

import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.updateAndGet

/**
 * How the open comic is laid out, in [uiState]: the reading mode, in the window as it is. The page the reader is on, and
 * whether the comic counts as read, do not change because the layout did (KI-08); the zoom belongs to the old layout and
 * goes with it.
 *
 * @param onPagesOnScreen other pages are on screen, by scrolling.
 * @param onNewLayout other pages are on screen, by another layout.
 * @param onEdgesWanted the pages in hand are now wanted with their border colour.
 */
internal class PageArranger(
    private val uiState: MutableStateFlow<ViewerUIState>,
    private val onPagesOnScreen: () -> Unit,
    private val onNewLayout: () -> Unit,
    private val onEdgesWanted: () -> Unit,
) {
    /**
     * What a webtoon's list has on screen, null until it says. The other layouts do not read it - there it follows from
     * the current page - so a list already gone that still says something changes nothing.
     */
    var webtoonPages: IntRange? = null
        private set

    fun reduce(intent: ViewerIntent.Layout) {
        when (intent) {
            is ViewerIntent.WindowChanged -> arrange { it.copy(hasRoomForTwoPages = intent.hasRoomForTwoPages) }
            is ViewerIntent.PagesOnScreen -> {
                webtoonPages = intent.pages
                onPagesOnScreen()
            }
            // ReadingModeViewModel's: ViewerScreen sends it there, and what it saves comes back through follow
            is ViewerIntent.ChooseReadingMode -> Unit
        }
    }

    fun follow(preferences: ViewerPreferences) {
        val wasMatching = uiState.value.isEdgeMatchingEnabled
        arrange {
            it.copy(
                readingMode = preferences.readingMode,
                defaultDirection = preferences.readingDirection,
                isPageFlipSoundEnabled = preferences.isPageFlipSoundEnabled,
                pageFlipSoundVolume = preferences.pageFlipSoundVolume,
                isEdgeMatchingEnabled = preferences.isEdgeMatchingEnabled
            )
        }
        if (preferences.isEdgeMatchingEnabled && !wasMatching) onEdgesWanted()
    }

    /** Another comic is opening: nothing of the last one is on screen. */
    fun forgetPages() {
        webtoonPages = null
    }

    private fun arrange(change: (ViewerUIState) -> ViewerUIState) {
        val before = uiState.value.pageLayout
        val after = uiState.updateAndGet { state ->
            val changed = change(state)
            if (changed.pageLayout == state.pageLayout) changed else changed.laidOutAnew(from = state)
        }
        if (after.pageLayout == before) return
        TimberLogger.logI(TAG, "[Comiqueta][Viewer] Pages laid out as ${after.pageLayout}, from $before: mode=${after.readingMode}")
        webtoonPages = null
        onNewLayout()
    }

    private companion object {
        const val TAG = "PageArranger"
    }
}

private fun ViewerUIState.laidOutAnew(from: ViewerUIState) = copy(
    hasSeenLastPage = pageCount > 0 && from.reachedPage() == pageCount - 1,
    zoomScale = 1f,
    zoomOffsetX = 0f,
    zoomOffsetY = 0f,
)
