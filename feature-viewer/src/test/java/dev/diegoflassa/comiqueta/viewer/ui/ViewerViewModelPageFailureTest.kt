package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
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
import kotlinx.coroutines.awaitCancellation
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
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/** A page that cannot be had is told apart from one on its way, and is tried again on request or on its return. */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelPageFailureTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var crashlytics: MockedStatic<FirebaseCrashlytics>

    // What the decoder does with a page: gives it, gives nothing, throws, or never ends
    private val unreadable = mutableSetOf<Int>()
    private val throwing = mutableSetOf<Int>()
    private val endless = mutableSetOf<Int>()
    private val decoded = mutableListOf<Int>()
    private val page: ImageBitmap = mock()

    private val decodeComicPageUseCase: DecodeComicPageUseCase = mock {
        on { invoke(any(), any(), any(), any(), anyOrNull()) } doSuspendableAnswer { call -> decode(call.getArgument(0)) }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        crashlytics = Mockito.mockStatic(FirebaseCrashlytics::class.java)
        crashlytics.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
    }

    @After
    fun tearDown() {
        crashlytics.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `a page the decoder gives nothing for has failed, and is not loading`() = runTest(testDispatcher) {
        unreadable += 1

        val state = openedComic().uiState.value

        assertThat(state.failedPages).containsExactly(1)
        assertThat(state.isLoadingPage).isEmpty()
        assertThat(state.loadedPages.keys).containsExactly(0)
    }

    @Test
    fun `a page whose decoding throws has failed too`() = runTest(testDispatcher) {
        throwing += 0

        val state = openedComic().uiState.value

        assertThat(state.failedPages).containsExactly(0)
        assertThat(state.isLoadingPage).isEmpty()
    }

    @Test
    fun `retry reads that page and no other, and turns none`() = runTest(testDispatcher) {
        unreadable += 1
        val viewModel = openedComic()
        unreadable.clear()
        decoded.clear()

        viewModel.reduce(ViewerIntent.RetryPage(1))
        viewModel.reduce(ViewerIntent.RetryPage(1))
        runCurrent()

        assertThat(decoded).containsExactly(1)
        assertThat(viewModel.uiState.value.failedPages).isEmpty()
        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1)
        assertThat(viewModel.uiState.value.currentPage).isEqualTo(0)
    }

    @Test
    fun `a failed page is left alone while in hand, and read again once it has gone and come back`() =
        runTest(testDispatcher) {
            unreadable += 1
            val viewModel = openedComic()
            decoded.clear()

            viewModel.goTo(1)
            assertThat(decoded).doesNotContain(1)
            assertThat(viewModel.uiState.value.failedPages).containsExactly(1)

            viewModel.goTo(6)
            assertThat(viewModel.uiState.value.failedPages).isEmpty()

            unreadable.clear()
            viewModel.goTo(1)
            assertThat(viewModel.uiState.value.loadedPages.keys).contains(1)
        }

    @Test
    fun `a page given up while it was read has not failed`() = runTest(testDispatcher) {
        endless += 0
        val viewModel = openedComic()

        viewModel.goTo(6)

        assertThat(viewModel.uiState.value.failedPages).isEmpty()
    }

    @Test
    fun `a comic left while a page was read has no failed page when it comes back`() = runTest(testDispatcher) {
        endless += 0
        unreadable += 1
        val viewModel = openedComic()

        viewModel.reduce(ViewerIntent.ReleaseComic(SCREEN))
        runCurrent()

        assertThat(viewModel.uiState.value.failedPages).isEmpty()
        assertThat(viewModel.uiState.value.isLoadingPage).isEmpty()
    }

    private suspend fun decode(index: Int): ImageBitmap? {
        decoded += index
        if (index in endless) awaitCancellation()
        if (index in throwing) throw IOException("page $index")
        return page.takeUnless { index in unreadable }
    }

    private fun ViewerViewModel.goTo(page: Int) {
        reduce(ViewerIntent.GoToPage(page))
        testDispatcher.scheduler.runCurrent()
    }

    private suspend fun TestScope.openedComic(): ViewerViewModel {
        val preferences: GetViewerPreferencesUseCase = mock()
        val info: GetComicInfoUseCase = mock()
        val progress: UpdateComicProgressUseCase = mock()
        whenever { preferences() }.thenReturn(flowOf(ViewerPreferences()))
        whenever { info(any()) }.thenReturn(
            ComicInfo("comic", PAGE_COUNT, List(PAGE_COUNT) { "page_$it.jpg" }, ComicFileType.CBZ)
        )
        whenever { progress(any(), any(), any()) }.thenReturn(true)
        val application: Application = ApplicationProvider.getApplicationContext()
        val viewModel = ViewerViewModel(
            info,
            decodeComicPageUseCase,
            mock<GetComicUseCase>(),
            progress,
            mock<UpdateComicCoverUseCase>(),
            mock(),
            application,
            preferences,
            mock(),
        )
        viewModel.reduce(ViewerIntent.LoadComic(COMIC.toString(), SCREEN))
        runCurrent()
        return viewModel
    }

    private companion object {
        const val PAGE_COUNT = 10
        const val SCREEN = "screen"
        val COMIC: Uri = "content://comics/a.cbz".toUri()
    }
}
