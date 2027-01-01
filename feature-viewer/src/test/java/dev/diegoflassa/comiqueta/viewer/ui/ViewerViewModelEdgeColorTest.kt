package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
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
import dev.diegoflassa.comiqueta.viewer.model.DecodedPage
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
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The border colours behind "Match the edges to the page": worked out only when the switch asks for them, kept with
 * their page and let go with it.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelEdgeColorTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var crashlytics: MockedStatic<FirebaseCrashlytics>

    private val page: ImageBitmap = mock()
    private val readPlain = mutableListOf<Int>()
    private val readWithColor = mutableListOf<Int>()
    private var colorReadFails = false
    private val preferences = MutableStateFlow(ViewerPreferences())

    private val decodeComicPageUseCase: DecodeComicPageUseCase = mock {
        on { invoke(any(), any(), any(), any(), anyOrNull()) } doSuspendableAnswer { call ->
            readPlain += call.getArgument<Int>(0)
            page
        }
        on { withEdgeColor(any(), any(), any(), any()) } doSuspendableAnswer { call ->
            readWithColor += call.getArgument<Int>(0)
            if (colorReadFails) null else DecodedPage(page, Color.Red)
        }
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
    fun `with the switch off no colour is worked out`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        viewModel.goTo(FAR_PAGE)

        assertThat(readWithColor).isEmpty()
        assertThat(viewModel.uiState.value.pageEdgeColors).isEmpty()
    }

    @Test
    fun `with the switch on each page is read with its colour, and the colour goes when the page does`() =
        runTest(testDispatcher) {
            preferences.value = ViewerPreferences(isEdgeMatchingEnabled = true)
            val viewModel = openedComic()

            assertThat(readPlain).isEmpty()
            assertThat(viewModel.uiState.value.pageEdgeColors.keys).containsExactly(0, 1)

            viewModel.goTo(FAR_PAGE)

            assertThat(viewModel.uiState.value.pageEdgeColors.keys)
                .containsExactly(FAR_PAGE - 1, FAR_PAGE, FAR_PAGE + 1)
        }

    @Test
    fun `switched on over pages in hand, they are read again for their colour and stay on screen`() =
        runTest(testDispatcher) {
            val viewModel = openedComic()

            preferences.value = ViewerPreferences(isEdgeMatchingEnabled = true)
            testDispatcher.scheduler.runCurrent()

            assertThat(readWithColor).containsExactly(0, 1)
            assertThat(viewModel.uiState.value.pageEdgeColors.keys).containsExactly(0, 1)
            assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1)
        }

    @Test
    fun `a colour that cannot be had leaves its page shown, not failed`() = runTest(testDispatcher) {
        val viewModel = openedComic()
        colorReadFails = true

        preferences.value = ViewerPreferences(isEdgeMatchingEnabled = true)
        testDispatcher.scheduler.runCurrent()

        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1)
        assertThat(viewModel.uiState.value.failedPages).isEmpty()
        assertThat(viewModel.uiState.value.isLoadingPage).isEmpty()
    }

    @Test
    fun `a webtoon works out no colour`() = runTest(testDispatcher) {
        preferences.value = ViewerPreferences(readingMode = ReadingMode.WEBTOON, isEdgeMatchingEnabled = true)
        openedComic()

        assertThat(readWithColor).isEmpty()
    }

    @Test
    fun `leaving the viewer lets the colours go with the pages`() = runTest(testDispatcher) {
        preferences.value = ViewerPreferences(isEdgeMatchingEnabled = true)
        val viewModel = openedComic()

        viewModel.reduce(ViewerIntent.ReleaseComic(SCREEN))

        assertThat(viewModel.uiState.value.pageEdgeColors).isEmpty()
    }

    private fun ViewerViewModel.goTo(page: Int) {
        reduce(ViewerIntent.GoToPage(page))
        testDispatcher.scheduler.runCurrent()
    }

    private suspend fun TestScope.openedComic(): ViewerViewModel {
        val viewerPreferences: GetViewerPreferencesUseCase = mock()
        val info: GetComicInfoUseCase = mock()
        val progress: UpdateComicProgressUseCase = mock()
        whenever { viewerPreferences() }.thenReturn(preferences)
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
            viewerPreferences,
            mock(),
        )
        viewModel.reduce(ViewerIntent.LoadComic(COMIC.toString(), SCREEN))
        runCurrent()
        return viewModel
    }

    private companion object {
        const val PAGE_COUNT = 10
        const val FAR_PAGE = 6
        const val SCREEN = "screen"
        val COMIC: Uri = "content://comics/a.cbz".toUri()
    }
}
