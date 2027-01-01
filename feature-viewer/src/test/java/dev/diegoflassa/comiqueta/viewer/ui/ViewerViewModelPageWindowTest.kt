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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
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
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Which pages the viewer keeps decoded: everything on screen - a webtoon's visible pages, both halves of a spread -
 * with the preload count either side, however small that count is.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelPageWindowTest {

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
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `the pages a webtoon has on screen are decoded, however far from the current one`() = runTest(testDispatcher) {
        val viewModel = openedComic(ViewerPreferences(readingMode = ReadingMode.WEBTOON))

        viewModel.reduce(ViewerIntent.PagesOnScreen(0..3))
        runCurrent()

        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1, 2, 3, 4)
        assertThat(viewModel.uiState.value.currentPage).isEqualTo(0)
    }

    @Test
    fun `a page still on screen keeps its image when the current page moves on`() = runTest(testDispatcher) {
        val viewModel = openedComic(ViewerPreferences(readingMode = ReadingMode.WEBTOON))
        viewModel.reduce(ViewerIntent.PagesOnScreen(0..5))
        runCurrent()

        viewModel.reduce(ViewerIntent.GoToPage(1))

        // Read before anything else runs: a page decoded again would be a placeholder here, and move the list
        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1, 2, 3, 4, 5, 6)
    }

    @Test
    fun `pages reported before the layout changed to paged are not kept`() = runTest(testDispatcher) {
        val viewModel = openedComic(ViewerPreferences())

        viewModel.reduce(ViewerIntent.PagesOnScreen(5..8))
        runCurrent()

        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1)
    }

    @Test
    fun `both pages of a spread are decoded when nothing is preloaded`() = runTest(testDispatcher) {
        val viewModel = openedComic(ViewerPreferences(readingMode = ReadingMode.DOUBLE, pagesToPreloadAhead = 0))

        viewModel.reduce(ViewerIntent.GoToPage(4))
        runCurrent()

        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(4, 5)
    }

    @Test
    fun `a spread chosen after the comic opened gets its second page`() = runTest(testDispatcher) {
        val preferences = MutableStateFlow(ViewerPreferences(pagesToPreloadAhead = 0))
        val viewModel = openedComic(preferences)

        preferences.value = preferences.value.copy(readingMode = ReadingMode.DOUBLE)
        runCurrent()

        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1)
    }

    private suspend fun TestScope.openedComic(preferences: ViewerPreferences) = openedComic(flowOf(preferences))

    private suspend fun TestScope.openedComic(preferences: Flow<ViewerPreferences>): ViewerViewModel {
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(preferences)
        whenever(getComicUseCase.invoke(PATH)).thenReturn(Comic(filePath = PATH, title = "Akira"))
        whenever(updateComicProgressUseCase.invoke(any(), any(), any())).thenReturn(true)
        whenever(getComicInfoUseCase.invoke(Uri.parse(PATH))).thenReturn(
            ComicInfo("Akira", PAGES, List(PAGES) { "%03d.png".format(it + 1) }, ComicFileType.CBZ)
        )
        val page: ImageBitmap = mock()
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull())).thenReturn(page)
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
        viewModel.reduce(ViewerIntent.LoadComic(PATH))
        runCurrent()
        return viewModel
    }

    private companion object {
        const val PATH = "content://comics/akira.cbz"
        const val PAGES = 22
    }
}
