package dev.diegoflassa.comiqueta.viewer.ui

import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.updateAndGet

/**
 * How the open comic is laid out, in [uiState]: the reading mode, in the window as it is, and the direction it is read in.
 * The page the reader is on, and whether the comic counts as read, do not change because the layout or the direction did
 * (KI-08); the zoom belongs to the old one and goes with it.
 *
 * @param onPagesOnScreen other pages are on screen, by scrolling.
 * @param onNewLayout other pages are on screen, by another layout.
 * @param onEdgesWanted the pages in hand are now wanted with their border colour.
 * @param onDirectionChosen a direction was chosen for the open comic: it is to be saved, and comes back through
 * [direct].
 */
internal class PageArranger(
    private val uiState: MutableStateFlow<ViewerUIState>,
    private val onPagesOnScreen: () -> Unit,
    private val onNewLayout: () -> Unit,
    private val onEdgesWanted: () -> Unit,
    private val onDirectionChosen: (ReadingDirection) -> Unit,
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
            is ViewerIntent.ChooseReadingDirection -> onDirectionChosen(intent.direction)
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

    /** The open comic is read in [direction] from now on, whatever its file and the default say. */
    fun direct(direction: ReadingDirection) = arrange { it.copy(chosenDirection = direction) }

    /** Another comic is opening: nothing of the last one is on screen. */
    fun forgetPages() {
        webtoonPages = null
    }

    private fun arrange(change: (ViewerUIState) -> ViewerUIState) {
        val before = uiState.value
        val after = uiState.updateAndGet { state ->
            val changed = change(state)
            when {
                changed.pageLayout != state.pageLayout -> changed.laidOutAnew(from = state)
                // The same pages are on screen, but the zoom may be over the one that changes places
                changed.readingDirection != state.readingDirection -> changed.atFit()
                else -> changed
            }
        }
        if (after.readingDirection != before.readingDirection) {
            TimberLogger.logI(TAG, "[Comiqueta][Viewer] Pages read ${after.readingDirection}, from ${before.readingDirection}")
        }
        if (after.pageLayout == before.pageLayout) return
        TimberLogger.logI(
            TAG,
            "[Comiqueta][Viewer] Pages laid out as ${after.pageLayout}, from ${before.pageLayout}: mode=${after.readingMode}"
        )
        webtoonPages = null
        onNewLayout()
    }

    private companion object {
        const val TAG = "PageArranger"
    }
}

private fun ViewerUIState.laidOutAnew(from: ViewerUIState) =
    atFit().copy(hasSeenLastPage = pageCount > 0 && from.reachedPage() == pageCount - 1)

private fun ViewerUIState.atFit() = copy(zoomScale = 1f, zoomOffsetX = 0f, zoomOffsetY = 0f)
