package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.GetComicUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicCoverUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicProgressUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.viewer.data.DecodeComicPageUseCase
import dev.diegoflassa.comiqueta.viewer.data.GetComicInfoUseCase
import dev.diegoflassa.comiqueta.viewer.model.ComicInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * The viewer's half of the reading progress (KI-08): a comic opens on the page last stayed on, and a page is saved
 * only after the reader has stayed on it for the dwell - opened, turned to or reopened alike - and never once the
 * viewer has closed.
 *
 * Runs under Robolectric because `ViewerUIState` defaults `comicPath` to `Uri.EMPTY`, which is null in the stub
 * `android.jar`. The SDK is pinned one below `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelReadingProgressTest {

    private val testDispatcher = StandardTestDispatcher()

    private val getComicInfoUseCase: GetComicInfoUseCase = mock()
    private val decodeComicPageUseCase: DecodeComicPageUseCase = mock()
    private val getComicUseCase: GetComicUseCase = mock()
    private val updateComicProgressUseCase: UpdateComicProgressUseCase = mock()
    private val updateComicCoverUseCase: UpdateComicCoverUseCase = mock()
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val getViewerPreferencesUseCase: GetViewerPreferencesUseCase = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(ViewerPreferences()))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `a comic opens on the page last stayed on`() = runTest(testDispatcher) {
        val viewModel = openedComic(lastPageRead = 5)

        assertThat(viewModel.uiState.value.currentPage).isEqualTo(5)
    }

    @Test
    fun `the page a comic opens on is saved once the reader stays on it for the dwell`() = runTest(testDispatcher) {
        openedComic(lastPageRead = 5)

        elapse(DWELL - 1.milliseconds)
        verify(updateComicProgressUseCase, never()).invoke(any(), any(), any())

        elapse(1.milliseconds)
        verify(updateComicProgressUseCase).invoke(PATH, 5, PAGES)
    }

    @Test
    fun `a page turned past before the dwell is never saved`() = runTest(testDispatcher) {
        val viewModel = openedComic(lastPageRead = 5)

        elapse(1.seconds)
        viewModel.reduce(ViewerIntent.GoToPage(6))
        elapse(1.seconds)
        viewModel.reduce(ViewerIntent.GoToPage(7))
        elapse(DWELL)

        verify(updateComicProgressUseCase, never()).invoke(PATH, 5, PAGES)
        verify(updateComicProgressUseCase, never()).invoke(PATH, 6, PAGES)
        verify(updateComicProgressUseCase).invoke(PATH, 7, PAGES)
    }

    @Test
    fun `closing the viewer before the dwell saves nothing`() = runTest(testDispatcher) {
        val viewModel = openedComic(lastPageRead = 5)

        elapse(DWELL - 1.milliseconds)
        viewModel.reduce(ViewerIntent.ViewerClosed)
        elapse(DWELL * 2)

        verify(updateComicProgressUseCase, never()).invoke(any(), any(), any())
    }

    @Test
    fun `reopening the comic still loaded starts the dwell again on the page it shows`() = runTest(testDispatcher) {
        val viewModel = openedComic(lastPageRead = 5)
        elapse(1.seconds)
        viewModel.reduce(ViewerIntent.ViewerClosed)

        viewModel.reduce(ViewerIntent.LoadComic(PATH))
        elapse(DWELL)

        verify(updateComicProgressUseCase, times(1)).invoke(PATH, 5, PAGES)
        // Reopening reuses what is loaded: the comic is not read from the library again.
        verify(getComicUseCase, times(1)).invoke(PATH)
    }

    @Test
    fun `two pages to a spread, the last spread saves the last page, which marks the comic read`() =
        runTest(testDispatcher) {
            readTwoPagesAtATime()
            val viewModel = openedComic(lastPageRead = 0)

            // The curl asks for the spread's left-hand page; page 22 is on screen beside it.
            viewModel.reduce(ViewerIntent.GoToPage(PAGES - 2))
            elapse(DWELL)

            verify(updateComicProgressUseCase).invoke(PATH, PAGES - 1, PAGES)
            assertThat(viewModel.uiState.value.currentPage).isEqualTo(PAGES - 2)
        }

    @Test
    fun `two pages to a spread, any other spread saves the page the reader is on`() = runTest(testDispatcher) {
        readTwoPagesAtATime()
        openedComic(lastPageRead = PAGES - 4)

        elapse(DWELL)

        verify(updateComicProgressUseCase).invoke(PATH, PAGES - 4, PAGES)
    }

    @Test
    fun `two pages to a spread, a finished comic opened again stays finished`() = runTest(testDispatcher) {
        readTwoPagesAtATime()
        val viewModel = openedComic(lastPageRead = PAGES - 1)
        viewModel.reduce(ViewerIntent.ViewerClosed)
        viewModel.reduce(ViewerIntent.LoadComic(PATH))

        elapse(DWELL)

        verify(updateComicProgressUseCase, times(1)).invoke(any(), any(), any())
        verify(updateComicProgressUseCase).invoke(PATH, PAGES - 1, PAGES)
    }

    private fun readTwoPagesAtATime() {
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(ViewerPreferences(readingMode = ReadingMode.DOUBLE)))
    }

    /** The viewer opened on a comic whose saved page is [lastPageRead], with the comic loaded and shown. */
    private suspend fun TestScope.openedComic(lastPageRead: Int): ViewerViewModel {
        whenever(getComicUseCase.invoke(PATH)).thenReturn(Comic(filePath = PATH, lastPageRead = lastPageRead))
        whenever(getComicInfoUseCase.invoke(Uri.parse(PATH))).thenReturn(
            ComicInfo("Akira", PAGES, List(PAGES) { "%03d.png".format(it + 1) }, ComicFileType.CBZ)
        )
        whenever(updateComicProgressUseCase.invoke(any(), any(), any())).thenReturn(true)
        val viewModel = ViewerViewModel(
            getComicInfoUseCase,
            decodeComicPageUseCase,
            getComicUseCase,
            updateComicProgressUseCase,
            updateComicCoverUseCase,
            mock(),
            application,
            getViewerPreferencesUseCase,
            mock()
        )
        viewModel.reduce(ViewerIntent.LoadComic(PATH))
        runCurrent()
        return viewModel
    }

    private fun TestScope.elapse(duration: Duration) {
        advanceTimeBy(duration)
        runCurrent()
    }

    private companion object {
        const val PATH = "content://comics/akira.cbz"
        const val PAGES = 22
        val DWELL = ReadingProgressRecorder.PAGE_DWELL_BEFORE_SAVE
    }
}
