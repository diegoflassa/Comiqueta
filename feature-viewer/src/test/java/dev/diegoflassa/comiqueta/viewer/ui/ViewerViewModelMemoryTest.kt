package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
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
import dev.diegoflassa.comiqueta.viewer.data.ReplaceComicCoverUseCase
import dev.diegoflassa.comiqueta.viewer.model.ComicInfo
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What the reader keeps in memory: its images while the comic is on screen, and none once it is left - this view model
 * outlives the screen -, and of a long comic's thumbnails only those near where the reader is (KI-TBD #70).
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelMemoryTest {

    private val testDispatcher = StandardTestDispatcher()

    private val getComicInfoUseCase: GetComicInfoUseCase = mock()
    private val decodeComicPageUseCase: DecodeComicPageUseCase = mock()
    private val getComicUseCase: GetComicUseCase = mock()
    private val updateComicProgressUseCase: UpdateComicProgressUseCase = mock()
    private val updateComicCoverUseCase: UpdateComicCoverUseCase = mock()
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val getViewerPreferencesUseCase: GetViewerPreferencesUseCase = mock()

    private val preferences = MutableStateFlow(ViewerPreferences())
    private val page: ImageBitmap = mock()

    /** The page of every decode, in order. */
    private val decoded = mutableListOf<Int>()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `leaving the viewer lets go of its images, and coming back loads the page again`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        viewModel.reduce(ViewerIntent.GoToPage(9))
        viewModel.reduce(ViewerIntent.LoadThumbnail(9))
        runCurrent()
        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(8, 9, 10)
        assertThat(viewModel.uiState.value.loadedThumbnails.keys).containsExactly(9)

        viewModel.reduce(ViewerIntent.ReleaseComic(FIRST))
        runCurrent()
        assertThat(viewModel.uiState.value.loadedPages).isEmpty()
        assertThat(viewModel.uiState.value.loadedThumbnails).isEmpty()
        verify(decodeComicPageUseCase).releaseComic()

        viewModel.reduce(ViewerIntent.LoadComic(PATH, SECOND))
        runCurrent()
        assertThat(viewModel.uiState.value.currentPage).isEqualTo(9)
        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(8, 9, 10)
    }

    @Test
    fun `a viewer that closes after another one opened takes nothing from it`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        viewModel.reduce(ViewerIntent.LoadComic(PATH, SECOND))

        viewModel.reduce(ViewerIntent.ReleaseComic(FIRST))
        runCurrent()

        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1)
        verify(decodeComicPageUseCase, never()).releaseComic()
    }

    @Test
    fun `a setting changed after the viewer was left decodes nothing`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        viewModel.reduce(ViewerIntent.ReleaseComic(FIRST))
        decoded.clear()

        preferences.value = ViewerPreferences(pagesToPreloadAhead = 3, readingMode = ReadingMode.DOUBLE)
        runCurrent()

        assertThat(decoded).isEmpty()
        assertThat(viewModel.uiState.value.loadedPages).isEmpty()
    }

    @Test
    fun `a comic left before it opened is not opened behind the reader's back`() = runTest(testDispatcher) {
        val opening = CompletableDeferred<Unit>()
        val viewModel = openedComic(opening)

        viewModel.reduce(ViewerIntent.ReleaseComic(FIRST))
        opening.complete(Unit)
        runCurrent()
        assertThat(viewModel.uiState.value.pageCount).isEqualTo(0)
        assertThat(decoded).isEmpty()

        viewModel.reduce(ViewerIntent.LoadComic(PATH, SECOND))
        runCurrent()
        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1)
    }

    @Test
    fun `in the background only the page on screen is kept, and its neighbours come back`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        viewModel.reduce(ViewerIntent.GoToPage(9))
        runCurrent()

        viewModel.reduce(ViewerIntent.InBackground(true))
        runCurrent()
        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(9)

        viewModel.reduce(ViewerIntent.InBackground(false))
        runCurrent()
        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(8, 9, 10)
        // The page the reader sees never left, so it is not decoded again and does not blink
        assertThat(decoded.count { it == 9 }).isEqualTo(1)
    }

    @Test
    fun `scrolling through every thumbnail keeps those near the last one only`() = runTest(testDispatcher) {
        val viewModel = openedComic()

        repeat(PAGES) { index ->
            viewModel.reduce(ViewerIntent.LoadThumbnail(index))
            runCurrent()
        }

        val kept = viewModel.uiState.value.loadedThumbnails.keys
        assertThat(kept).containsExactlyElementsIn(PAGES - 41 until PAGES)
    }

    @Test
    fun `a jump along the bar decodes what it lands on, not all it passed`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        decoded.clear()

        repeat(PAGES) { viewModel.reduce(ViewerIntent.LoadThumbnail(it)) }
        runCurrent()

        assertThat(decoded).containsExactlyElementsIn(PAGES - 41 until PAGES)
        assertThat(viewModel.uiState.value.isLoadingThumbnail).isEmpty()
    }

    private suspend fun TestScope.openedComic(opening: CompletableDeferred<Unit>? = null): ViewerViewModel {
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(preferences)
        whenever(getComicUseCase.invoke(PATH)).thenReturn(Comic(filePath = PATH, title = "Akira"))
        whenever(updateComicProgressUseCase.invoke(any(), any(), any())).thenReturn(true)
        whenever { getComicInfoUseCase.invoke(Uri.parse(PATH)) } doSuspendableAnswer {
            opening?.await()
            ComicInfo("Akira", PAGES, List(PAGES) { "%03d.png".format(it + 1) }, ComicFileType.CBZ)
        }
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull())).thenAnswer {
            decoded += it.getArgument<Int>(0)
            page
        }
        val viewModel = ViewerViewModel(
            getComicInfoUseCase,
            decodeComicPageUseCase,
            getComicUseCase,
            updateComicProgressUseCase,
            updateComicCoverUseCase,
            ReplaceComicCoverUseCase(application, testDispatcher),
            application,
            getViewerPreferencesUseCase,
            mock()
        )
        // The preferences are read before the comic opens, as they are when the screen shows it
        runCurrent()
        viewModel.reduce(ViewerIntent.LoadComic(PATH, FIRST))
        runCurrent()
        return viewModel
    }

    private companion object {
        const val PATH = "content://comics/akira.cbz"
        const val PAGES = 300
        const val FIRST = "first"
        const val SECOND = "second"
    }
}
