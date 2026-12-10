package dev.diegoflassa.comiqueta.viewer.ui

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicProgressUseCase
import dev.diegoflassa.comiqueta.viewer.ui.ReadingProgressRecorder.Position
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * The dwell rule for saving the reader's page (KI-08), on virtual time: a page is saved once it has stayed on screen
 * for [ReadingProgressRecorder.PAGE_DWELL_BEFORE_SAVE], and a page replaced or left before then never is.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReadingProgressRecorderTest {

    private val saves = RecordingSaves()

    private fun TestScope.recorder() = ReadingProgressRecorder(backgroundScope, saves.useCase)

    /**
     * Moves virtual time on and runs what is due. `advanceUntilIdle` would not do: it stops once only background
     * work is left, and the recorder's clock runs in `backgroundScope`, as it runs in the view model's scope.
     */
    private fun TestScope.elapse(duration: Duration) {
        advanceTimeBy(duration)
        runCurrent()
    }

    @Test
    fun `the dwell is three seconds`() {
        assertThat(ReadingProgressRecorder.PAGE_DWELL_BEFORE_SAVE).isEqualTo(3.seconds)
    }

    @Test
    fun `a page stayed on for the dwell is saved, and not a moment before`() = runTest {
        val recorder = recorder()

        recorder.onPageShown(PAGE_5)
        advanceTimeBy(DWELL - 1.milliseconds)
        runCurrent()
        assertThat(saves.saved).isEmpty()

        advanceTimeBy(1.milliseconds)
        runCurrent()
        assertThat(saves.saved).containsExactly(PAGE_5)
    }

    @Test
    fun `a page turned before the dwell is never saved`() = runTest {
        val recorder = recorder()

        recorder.onPageShown(PAGE_5)
        advanceTimeBy(1.seconds)
        recorder.onPageShown(PAGE_6)
        elapse(DWELL)

        assertThat(saves.saved).containsExactly(PAGE_6)
    }

    @Test
    fun `pages flicked past are never saved, only the one the reader stops on`() = runTest {
        val recorder = recorder()

        (0..9).forEach { index ->
            recorder.onPageShown(Position(COMIC, index, PAGES))
            advanceTimeBy(300.milliseconds)
        }
        elapse(DWELL)

        assertThat(saves.saved).containsExactly(Position(COMIC, 9, PAGES))
    }

    @Test
    fun `leaving the viewer before the dwell saves nothing`() = runTest {
        val recorder = recorder()

        recorder.onPageShown(PAGE_5)
        advanceTimeBy(DWELL - 1.milliseconds)
        recorder.cancelPending()
        elapse(DWELL)

        assertThat(saves.saved).isEmpty()
    }

    @Test
    fun `the page on screen shown again keeps its clock running`() = runTest {
        val recorder = recorder()

        recorder.onPageShown(PAGE_5)
        advanceTimeBy(2.seconds)
        // A redraw of the same page - a preload setting changing, say - must not restart the dwell.
        recorder.onPageShown(PAGE_5)
        advanceTimeBy(1.seconds)
        runCurrent()

        assertThat(saves.saved).containsExactly(PAGE_5)
    }

    @Test
    fun `returning to the saved page saves nothing new and drops the other page's clock`() = runTest {
        val recorder = recorder()
        recorder.onPageShown(PAGE_5)
        elapse(DWELL)

        recorder.onPageShown(PAGE_6)
        advanceTimeBy(1.seconds)
        recorder.onPageShown(PAGE_5)
        elapse(DWELL)

        assertThat(saves.saved).containsExactly(PAGE_5)
    }

    @Test
    fun `a page the library refused is tried again when the reader comes back to it`() = runTest {
        val recorder = recorder()
        saves.accept = false
        recorder.onPageShown(PAGE_5)
        elapse(DWELL)

        saves.accept = true
        recorder.onPageShown(PAGE_6)
        advanceTimeBy(1.seconds)
        recorder.onPageShown(PAGE_5)
        elapse(DWELL)

        assertThat(saves.attempted).containsExactly(PAGE_5, PAGE_5).inOrder()
        assertThat(saves.saved).containsExactly(PAGE_5)
    }

    @Test
    fun `the same page of another comic is a new position`() = runTest {
        val recorder = recorder()
        recorder.onPageShown(PAGE_5)
        elapse(DWELL)

        val otherComic = PAGE_5.copy(comicPath = "content://comics/other.cbz")
        recorder.onPageShown(otherComic)
        elapse(DWELL)

        assertThat(saves.saved).containsExactly(PAGE_5, otherComic).inOrder()
    }

    /** Every save the recorder attempts, on a mocked use case that answers [accept]. */
    private class RecordingSaves {
        var accept = true
        val attempted = mutableListOf<Position>()
        val saved = mutableListOf<Position>()

        val useCase: UpdateComicProgressUseCase = mock {
            onBlocking { invoke(any(), any(), any()) } doAnswer { call ->
                val position = Position(call.getArgument(0), call.getArgument(1), call.getArgument(2))
                attempted += position
                if (accept) saved += position
                accept
            }
        }
    }

    private companion object {
        const val COMIC = "content://comics/akira.cbz"
        const val PAGES = 22
        val DWELL = ReadingProgressRecorder.PAGE_DWELL_BEFORE_SAVE
        val PAGE_5 = Position(COMIC, 5, PAGES)
        val PAGE_6 = Position(COMIC, 6, PAGES)
    }
}
