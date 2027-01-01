package dev.diegoflassa.comiqueta.viewer.ui

import androidx.compose.ui.graphics.ImageBitmap
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlin.coroutines.cancellation.CancellationException

/** How wide a thumbnail is decoded: its cell in the bar is 60 dp wide, 210 pixels on the densest phones. */
internal const val THUMBNAIL_WIDTH = 200

/**
 * The thumbnails of the open comic, in [uiState]. Only those near the last one asked for are kept, so a comic of
 * hundreds of pages takes no more memory than a short one, and only a few are decoded at a time.
 */
internal class ThumbnailLoader(
    private val scope: CoroutineScope,
    private val uiState: MutableStateFlow<ViewerUIState>,
    private val decode: suspend (Int) -> ImageBitmap?,
) {
    private val jobs = mutableMapOf<Int, Job>()
    private val decoding = Semaphore(PARALLEL_DECODES)

    /** The bar brought [page]'s cell on screen. */
    fun load(page: Int) {
        // A comic still opening has no pages, and the bar of the one left before is drawn for a frame (KI-12)
        if (page >= uiState.value.pageCount) return
        keepOnlyAround(page)
        if (uiState.value.loadedThumbnails.containsKey(page) || jobs.containsKey(page)) return

        uiState.update { it.copy(isLoadingThumbnail = it.isLoadingThumbnail + page) }
        val job = scope.launch(start = CoroutineStart.LAZY) {
            try {
                val thumbnail = decoding.withPermit { decode(page) }
                ensureActive()
                if (thumbnail != null) {
                    uiState.update { it.copy(loadedThumbnails = it.loadedThumbnails + (page to thumbnail)) }
                }
            } catch (cex: CancellationException) {
                // The viewer was left, or the thumbnail is no longer wanted: not a failure to report.
                throw cex
            } catch (e: Exception) {
                FirebaseCrashlytics.getInstance().recordException(e)
                TimberLogger.logE(TAG, "[Comiqueta][Viewer] Error loading thumbnail for page $page", e)
            } finally {
                // Another comic's thumbnail may be loading under this number by now
                if (jobs.remove(page, coroutineContext.job)) {
                    uiState.update { it.copy(isLoadingThumbnail = it.isLoadingThumbnail - page) }
                }
            }
        }
        jobs[page] = job
        job.start()
    }

    /** Stops loading. What is loaded is the state's, and leaves with it. */
    fun cancelAll(reason: String) = jobs.cancelAll(reason)

    private fun keepOnlyAround(page: Int) {
        val near = page - KEPT_EITHER_SIDE..page + KEPT_EITHER_SIDE
        jobs.filterKeys { it !in near }.forEach { (index, job) ->
            jobs.remove(index)
            job.cancelJob("Thumbnail $index is far from $page")
        }
        uiState.update { state ->
            state.copy(
                loadedThumbnails = state.loadedThumbnails.filterKeys { it in near },
                isLoadingThumbnail = state.isLoadingThumbnail.filterTo(mutableSetOf()) { it in near }
            )
        }
    }

    private companion object {
        const val TAG = "ThumbnailLoader"

        /** More than any screen shows from one edge to the other, because the last cell asked for is at an edge. */
        const val KEPT_EITHER_SIDE = 40

        /** Each decode holds a whole page's file in memory, so the bar does not start one for every cell at once. */
        const val PARALLEL_DECODES = 3
    }
}
