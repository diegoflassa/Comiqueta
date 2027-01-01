package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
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

/** The bars show when a comic opens and the first turn of a page puts them away; after that only a tap moves them. */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelBarsTest {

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
    fun `a comic opens with the bars up, and the first turn puts them away`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        assertThat(viewModel.uiState.value.isUiVisible).isTrue()

        viewModel.turn(to = 1)

        assertThat(viewModel.uiState.value.isUiVisible).isFalse()
        assertThat(viewModel.uiState.value.currentPage).isEqualTo(1)
    }

    @Test
    fun `bars brought back by a tap stay through the next turn`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        viewModel.turn(to = 1)
        viewModel.reduce(ViewerIntent.ToggleUiVisibility)

        viewModel.turn(to = 2)

        assertThat(viewModel.uiState.value.isUiVisible).isTrue()
    }

    @Test
    fun `a page chosen on the bars keeps them up`() = runTest(testDispatcher) {
        val viewModel = openedComic()

        viewModel.reduce(ViewerIntent.GoToPage(3))
        runCurrent()

        assertThat(viewModel.uiState.value.isUiVisible).isTrue()
        assertThat(viewModel.uiState.value.currentPage).isEqualTo(3)
    }

    @Test
    fun `the next page asked for by itself is a turn too`() = runTest(testDispatcher) {
        val viewModel = openedComic()

        viewModel.reduce(ViewerIntent.NavigateNextPage)
        runCurrent()

        assertThat(viewModel.uiState.value.isUiVisible).isFalse()
    }

    @Test
    fun `a comic opened again after it was left shows the bars again`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        viewModel.turn(to = 1)
        viewModel.reduce(ViewerIntent.ReleaseComic(FIRST_SCREEN))

        viewModel.reduce(ViewerIntent.LoadComic(COMIC.toString(), SECOND_SCREEN))
        runCurrent()

        assertThat(viewModel.uiState.value.isUiVisible).isTrue()
        viewModel.turn(to = 2)
        assertThat(viewModel.uiState.value.isUiVisible).isFalse()
    }

    /** A rotation draws the viewer again over the same comic: the old one is not released. */
    @Test
    fun `a comic drawn again after a rotation keeps the bars as they were`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        viewModel.turn(to = 1)

        viewModel.reduce(ViewerIntent.LoadComic(COMIC.toString(), SECOND_SCREEN))
        runCurrent()

        assertThat(viewModel.uiState.value.isUiVisible).isFalse()
    }

    private suspend fun TestScope.openedComic(): ViewerViewModel {
        stubComic()
        val viewModel = ViewerViewModel(
            getComicInfoUseCase,
            decodeComicPageUseCase,
            getComicUseCase,
            updateComicProgressUseCase,
            updateComicCoverUseCase,
            mock(),
            application,
            getViewerPreferencesUseCase,
            mock(),
        )
        viewModel.reduce(ViewerIntent.LoadComic(COMIC.toString(), FIRST_SCREEN))
        runCurrent()
        return viewModel
    }

    private suspend fun stubComic() {
        whenever { getViewerPreferencesUseCase() }.thenReturn(flowOf(ViewerPreferences()))
        whenever { getComicUseCase(any()) }.thenReturn(null)
        // A save that says it failed is reported to Crashlytics, which no unit test starts
        whenever { updateComicProgressUseCase(any(), any(), any()) }.thenReturn(true)
        whenever { getComicInfoUseCase(any()) }.thenReturn(
            ComicInfo(
                title = "comic",
                pageCount = PAGE_COUNT,
                pageIdentifiers = List(PAGE_COUNT) { "page_$it.jpg" },
                fileType = ComicFileType.CBZ,
            )
        )
        val page = mock<ImageBitmap>()
        whenever { decodeComicPageUseCase(any(), any(), any(), any(), anyOrNull()) }.thenReturn(page)
    }

    private fun ViewerViewModel.turn(to: Int) {
        reduce(ViewerIntent.GoToPage(to, byTurningThePage = true))
        testDispatcher.scheduler.runCurrent()
    }

    private companion object {
        const val PAGE_COUNT = 10
        const val FIRST_SCREEN = "first"
        const val SECOND_SCREEN = "second"
        val COMIC: Uri = "content://comics/a.cbz".toUri()
    }
}
