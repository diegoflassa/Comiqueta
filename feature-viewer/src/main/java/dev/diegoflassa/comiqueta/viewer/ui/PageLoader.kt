package dev.diegoflassa.comiqueta.viewer.ui

import androidx.compose.ui.graphics.Color
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.viewer.model.DecodedPage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/**
 * The pages of the open comic, in [uiState]: which are decoded, which are on their way and which could not be had.
 * [wanted] says which pages a current page calls for. A page no longer wanted is let go, failure included, so that it is
 * tried again when it comes back, and so is its border colour.
 */
internal class PageLoader(
    private val scope: CoroutineScope,
    private val uiState: MutableStateFlow<ViewerUIState>,
    private val decode: suspend (Int) -> DecodedPage?,
    private val wanted: (ViewerUIState, Int) -> Set<Int>,
) {
    private val jobs = mutableMapOf<Int, Job>()

    /** Makes [currentPage] the current one, keeps the decoded pages it calls for and decodes those that are missing. */
    fun load(currentPage: Int) {
        val relevant = wanted(uiState.value, currentPage)
        jobs.filterKeys { it !in relevant }.forEach { (page, job) ->
            job.cancelJob("Page $page no longer relevant for target $currentPage")
            jobs.remove(page)
        }

        // A page already decoded stays: decoded again it would be a placeholder for a moment, and move a webtoon's list
        val decoded = uiState.value.loadedPages.filter { (page, bitmap) -> page in relevant && bitmap != null }
        // A page that failed waits for Retry, or to leave and come back
        val failed = uiState.value.failedPages.filterTo(mutableSetOf()) { it in relevant }
        val missing = relevant - decoded.keys - failed
        // Shown without the border colour now asked for: read again for it, and shown as they are until then
        val colorless = if (uiState.value.matchesEdges) decoded.keys - uiState.value.pageEdgeColors.keys else emptySet()
        uiState.update {
            it.copy(
                currentPage = currentPage,
                hasSeenLastPage = it.hasSeenLastPage && currentPage == it.currentPage,
                loadedPages = decoded,
                isLoadingPage = missing,
                failedPages = failed,
                pageEdgeColors = it.pageEdgeColors.filterKeys { page -> page in decoded }
            )
        }

        (missing + colorless).filterNot { jobs[it]?.isActive == true }.forEach(::decodePage)
    }

    /** Tries a page that failed again. It is no longer failed from here, so a second tap finds nothing to do. */
    fun retry(page: Int) {
        if (page !in uiState.value.failedPages) {
            TimberLogger.logI(TAG, "[Comiqueta][Viewer] Retry of page $page ignored: it has not failed")
            return
        }
        TimberLogger.logI(TAG, "[Comiqueta][Viewer] Retry of page $page")
        uiState.update { it.copy(failedPages = it.failedPages - page) }
        load(uiState.value.currentPage)
    }

    fun cancelAll(reason: String) = jobs.cancelAll(reason)

    private fun decodePage(page: Int) {
        jobs[page] = scope.launch {
            try {
                val decoded = decode(page)
                if (isActive) settle(page, decoded)
            } catch (cex: CancellationException) {
                // The page is no longer wanted: not a failure, to report or to show
                throw cex
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][Viewer] Error loading page $page", ex)
                if (isActive) settle(page, null)
            } finally {
                jobs.remove(page, coroutineContext.job)
            }
        }
    }

    /** What came of a decode: the artwork, or none to be had. Either counts only while the page is still wanted. */
    private fun settle(page: Int, decoded: DecodedPage?) {
        if (decoded == null) TimberLogger.logW(TAG, "[Comiqueta][Viewer] Page $page could not be decoded")
        uiState.update { state ->
            val loading = state.isLoadingPage - page
            when {
                page !in wanted(state, state.currentPage) -> state.copy(isLoadingPage = loading)
                // Read again for its border colour and not had this time: the page on screen has not failed
                decoded == null && state.loadedPages[page] != null -> state.copy(isLoadingPage = loading)
                decoded == null -> state.copy(isLoadingPage = loading, failedPages = state.failedPages + page)
                else -> state.copy(
                    isLoadingPage = loading,
                    loadedPages = state.loadedPages + (page to decoded.bitmap),
                    pageEdgeColors = state.pageEdgeColors.with(page, decoded.edgeColor)
                )
            }
        }
    }

    private companion object {
        const val TAG = "PageLoader"
    }
}

private fun Map<Int, Color>.with(page: Int, color: Color?) = if (color == null) this else this + (page to color)
