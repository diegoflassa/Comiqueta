package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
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
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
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
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Leaving the viewer cancels the work it started, and a cancellation is not a failure (ARCHITECTURE.md,
 * "Cancellation must never be swallowed"): nothing is sent to Crashlytics and no error reaches the screen.
 *
 * Runs under Robolectric because the cover is a real `Bitmap`. Crashlytics has no Firebase app here, so a
 * cancellation caught as a failure fails the test at the point where it would have been reported.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelCancellationTest {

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
    fun `leaving the viewer while the cover is written reports no error`() = runTest(testDispatcher) {
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull()))
            .thenReturn(Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888).asImageBitmap())
        whenever(updateComicCoverUseCase.invoke(any(), any())).doSuspendableAnswer { awaitCancellation() }
        val viewModel = openedComic()
        val effects = mutableListOf<ViewerEffect>()
        backgroundScope.launch { viewModel.effect.collect { effects += it } }

        viewModel.reduce(ViewerIntent.SetAsCover)
        runCurrent()
        verify(updateComicCoverUseCase).invoke(eq(PATH), any())

        viewModel.viewModelScope.cancel()
        runCurrent()

        assertThat(effects.filterIsInstance<ViewerEffect.ShowError>()).isEmpty()
    }

    @Test
    fun `leaving the viewer while a thumbnail decodes reports nothing`() = runTest(testDispatcher) {
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull()))
            .doSuspendableAnswer { awaitCancellation() }
        val viewModel = openedComic()

        viewModel.reduce(ViewerIntent.LoadThumbnail(THUMBNAIL_PAGE))
        runCurrent()
        verify(decodeComicPageUseCase).invoke(eq(THUMBNAIL_PAGE), any(), any(), any(), anyOrNull())

        viewModel.viewModelScope.cancel()
        runCurrent()

        assertThat(viewModel.uiState.value.loadedThumbnails).doesNotContainKey(THUMBNAIL_PAGE)
    }

    @Test
    fun `leaving the viewer while its preload setting is read reports nothing`() = runTest(testDispatcher) {
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flow { awaitCancellation() })
        val viewModel = newViewModel()
        runCurrent()

        viewModel.viewModelScope.cancel()
        runCurrent()

        assertThat(viewModel.uiState.value.pagesToPreloadLogic).isEqualTo(ViewerUIState.DEFAULT_VIEWER_PAGES_TO_PRELOAD_AHEAD)
    }

    /** The viewer opened on a comic, the comic loaded and shown. */
    private suspend fun TestScope.openedComic(): ViewerViewModel {
        whenever(getComicUseCase.invoke(PATH)).thenReturn(Comic(filePath = PATH, title = "Akira"))
        whenever(updateComicProgressUseCase.invoke(any(), any(), any())).thenReturn(true)
        whenever(getComicInfoUseCase.invoke(Uri.parse(PATH))).thenReturn(
            ComicInfo("Akira", PAGES, List(PAGES) { "%03d.png".format(it + 1) }, ComicFileType.CBZ)
        )
        val viewModel = newViewModel()
        viewModel.reduce(ViewerIntent.LoadComic(PATH))
        runCurrent()
        return viewModel
    }

    private fun newViewModel() = ViewerViewModel(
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

    private companion object {
        const val PATH = "content://comics/akira.cbz"
        const val PAGES = 22
        const val THUMBNAIL_PAGE = 7
    }
}
