package dev.diegoflassa.comiqueta.viewer.ui

import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.IUpdateComicProgressUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Saves the page the reader stays on (KI-08). A page is recorded only after it has been on screen for [dwell]
 * without another page replacing it, so pages flicked past, or glanced at through the thumbnails, never become the
 * place the comic reopens at. Leaving the viewer before [dwell] saves nothing.
 */
class ReadingProgressRecorder(
    private val scope: CoroutineScope,
    private val updateComicProgress: IUpdateComicProgressUseCase,
    private val dwell: Duration = PAGE_DWELL_BEFORE_SAVE,
) {
    /** Where the reader is: page [pageIndex] (0-based) of the [pageCount] pages of the comic at [comicPath]. */
    data class Position(val comicPath: String, val pageIndex: Int, val pageCount: Int)

    private var pending: Job? = null
    private var pendingPosition: Position? = null
    private var lastSaved: Position? = null

    /**
     * The reader now shows [position]. Its clock starts unless it is already running for this same position, so a
     * redraw of the page the reader is on - a preload setting changing, say - does not restart it.
     */
    fun onPageShown(position: Position) {
        if (position == pendingPosition && pending?.isActive == true) return
        pending?.cancel()
        pendingPosition = position
        if (position == lastSaved) {
            pending = null
            return
        }
        pending = scope.launch {
            delay(dwell)
            save(position)
        }
    }

    /** The reader left, or another comic is opening: the page on screen has not been stayed on, so it is not saved. */
    fun cancelPending() {
        pending?.cancel()
        pending = null
        pendingPosition = null
    }

    private suspend fun save(position: Position) {
        try {
            if (updateComicProgress(position.comicPath, position.pageIndex, position.pageCount)) {
                lastSaved = position
                TimberLogger.logI(
                    TAG,
                    "[Comiqueta][Viewer] reading progress saved after the dwell: page ${position.pageIndex + 1} of ${position.pageCount}"
                )
            } else {
                TimberLogger.logW(TAG, "[Comiqueta][Viewer] reading progress not saved: the comic is not in the library")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
            TimberLogger.logE(TAG, "[Comiqueta][Viewer] failed to save reading progress", e)
        }
    }

    companion object {
        private const val TAG = "ReadingProgressRecorder"

        /**
         * How long a page must stay on screen before it is saved. Turning or flicking a page takes well under a
         * second, and reading one takes ten seconds or more, a splash page a few; three seconds sits between the
         * two, so browsing never moves the saved place, while the cost of a page read faster than that is only to
         * reopen one page earlier.
         */
        val PAGE_DWELL_BEFORE_SAVE: Duration = 3.seconds
    }
}
