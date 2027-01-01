package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.GetComicUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicProgressUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.viewer.data.DecodeComicPageUseCase
import dev.diegoflassa.comiqueta.viewer.data.GetComicInfoUseCase
import dev.diegoflassa.comiqueta.viewer.model.ComicInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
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
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.clearInvocations
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * What a change of layout - another reading mode, or another window in the automatic one - or of reading direction leaves
 * alone: the page, the time already spent on it and whether the comic counts as read (KI-08). The zoom belongs to the old
 * layout, and goes.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelLayoutTest {

    private val testDispatcher = StandardTestDispatcher()

    private val getComicInfoUseCase: GetComicInfoUseCase = mock()
    private val decodeComicPageUseCase: DecodeComicPageUseCase = mock()
    private val getComicUseCase: GetComicUseCase = mock()
    private val updateComicProgressUseCase: UpdateComicProgressUseCase = mock()
    private val getViewerPreferencesUseCase: GetViewerPreferencesUseCase = mock()
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val preferences = MutableStateFlow(ViewerPreferences())

    @Before
    fun setUp() = Dispatchers.setMain(testDispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `another mode keeps the page, and the time spent on it still counts`() = runTest(testDispatcher) {
        for (page in listOf(0, 7, LAST_PAGE)) {
            for (mode in listOf(ReadingMode.DOUBLE, ReadingMode.WEBTOON)) {
                val viewModel = openedComic(page, ReadingMode.SINGLE)
                elapse(DWELL - 1.seconds)

                choose(mode)
                elapse(1.seconds)

                assertWithMessage("$mode on page $page").that(viewModel.uiState.value.currentPage).isEqualTo(page)
                verify(updateComicProgressUseCase, times(1)).invoke(any(), any(), any())
                verify(updateComicProgressUseCase).invoke(PATH, page, PAGES)
                clearInvocations(updateComicProgressUseCase)
            }
        }
    }

    @Test
    fun `a comic finished two pages at a time stays finished one page at a time`() = runTest(testDispatcher) {
        // The first page of the last spread: the last page is beside it, and is what was saved
        val viewModel = openedComic(LAST_PAGE - 1, ReadingMode.DOUBLE)
        elapse(DWELL)
        verify(updateComicProgressUseCase).invoke(PATH, LAST_PAGE, PAGES)

        choose(ReadingMode.SINGLE)
        elapse(DWELL)
        // As after a rotation: the screen goes, and asks for the comic again
        viewModel.reduce(ViewerIntent.ViewerClosed)
        viewModel.reduce(ViewerIntent.LoadComic(PATH))
        elapse(DWELL)

        assertThat(viewModel.uiState.value.currentPage).isEqualTo(LAST_PAGE - 1)
        verify(updateComicProgressUseCase, never()).invoke(PATH, LAST_PAGE - 1, PAGES)
    }

    @Test
    fun `it is unread again once the reader goes to another page`() = runTest(testDispatcher) {
        val viewModel = openedComic(LAST_PAGE - 1, ReadingMode.DOUBLE)
        elapse(DWELL)
        choose(ReadingMode.SINGLE)

        viewModel.reduce(ViewerIntent.GoToPage(LAST_PAGE - 2))
        elapse(DWELL)
        verify(updateComicProgressUseCase).invoke(PATH, LAST_PAGE - 2, PAGES)

        viewModel.reduce(ViewerIntent.GoToPage(LAST_PAGE - 1))
        elapse(DWELL)
        verify(updateComicProgressUseCase).invoke(PATH, LAST_PAGE - 1, PAGES)
    }

    @Test
    fun `the automatic mode follows the window, on the same page and at fit`() = runTest(testDispatcher) {
        val viewModel = openedComic(7, ReadingMode.AUTOMATIC)
        assertThat(viewModel.uiState.value.pageLayout).isEqualTo(PageLayout.SINGLE)

        for ((hasRoom, layout) in listOf(true to PageLayout.DOUBLE, false to PageLayout.SINGLE)) {
            viewModel.reduce(ViewerIntent.UpdateZoom(scale = 3f, offsetX = 40f, offsetY = 20f))
            viewModel.reduce(ViewerIntent.WindowChanged(hasRoom))
            runCurrent()

            val state = viewModel.uiState.value
            assertThat(state.pageLayout).isEqualTo(layout)
            assertThat(state.currentPage).isEqualTo(7)
            assertThat(listOf(state.zoomScale, state.zoomOffsetX, state.zoomOffsetY)).containsExactly(1f, 0f, 0f).inOrder()
            // Both pages of the spread, 6 and 7, with one either side
            assertThat(state.loadedPages.keys).containsAtLeast(6, 7, 8)
        }
    }

    @Test
    fun `another window with the same layout leaves the zoom alone`() = runTest(testDispatcher) {
        val viewModel = openedComic(7, ReadingMode.SINGLE)
        viewModel.reduce(ViewerIntent.UpdateZoom(scale = 3f, offsetX = 40f, offsetY = 20f))

        viewModel.reduce(ViewerIntent.WindowChanged(hasRoomForTwoPages = true))
        runCurrent()

        assertThat(viewModel.uiState.value.zoomScale).isEqualTo(3f)
    }

    @Test
    fun `another direction keeps the page and the time spent on it, at fit, and decodes nothing`() = runTest(testDispatcher) {
        val viewModel = openedComic(7, ReadingMode.DOUBLE)
        elapse(DWELL - 1.seconds)
        viewModel.reduce(ViewerIntent.UpdateZoom(scale = 3f, offsetX = 40f, offsetY = 20f))
        clearInvocations(decodeComicPageUseCase)

        chooseDefault(ReadingDirection.RIGHT_TO_LEFT)
        elapse(1.seconds)

        val state = viewModel.uiState.value
        assertThat(state.readingDirection).isEqualTo(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(state.currentPage).isEqualTo(7)
        assertThat(listOf(state.zoomScale, state.zoomOffsetX, state.zoomOffsetY)).containsExactly(1f, 0f, 0f).inOrder()
        verify(updateComicProgressUseCase, times(1)).invoke(PATH, 7, PAGES)
        verify(decodeComicPageUseCase, never()).invoke(any(), any(), any(), any(), anyOrNull())
    }

    @Test
    fun `another direction leaves a finished comic finished`() = runTest(testDispatcher) {
        val viewModel = openedComic(LAST_PAGE - 1, ReadingMode.DOUBLE)
        elapse(DWELL)
        choose(ReadingMode.SINGLE)
        elapse(DWELL)
        clearInvocations(updateComicProgressUseCase)

        chooseDefault(ReadingDirection.RIGHT_TO_LEFT)
        elapse(DWELL)

        assertThat(viewModel.uiState.value.hasSeenLastPage).isTrue()
        verify(updateComicProgressUseCase, never()).invoke(any(), any(), any())
    }

    @Test
    fun `a direction chosen for the comic is its own, and the default no longer moves its zoom`() {
        val state = MutableStateFlow(ViewerUIState(pageCount = PAGES, currentPage = 7, zoomScale = 3f, zoomOffsetX = 40f))
        var newLayouts = 0
        val arranger = PageArranger(state, onPagesOnScreen = {}, onNewLayout = { newLayouts++ }, onEdgesWanted = {}, onDirectionChosen = {})

        arranger.direct(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(state.value.readingDirection).isEqualTo(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(state.value.currentPage).isEqualTo(7)
        assertThat(state.value.zoomScale).isEqualTo(1f)

        state.value = state.value.copy(zoomScale = 2f)
        arranger.follow(ViewerPreferences(readingDirection = ReadingDirection.RIGHT_TO_LEFT))
        arranger.follow(ViewerPreferences(readingDirection = ReadingDirection.LEFT_TO_RIGHT))
        assertThat(state.value.readingDirection).isEqualTo(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(state.value.zoomScale).isEqualTo(2f)
        assertThat(newLayouts).isEqualTo(0)
    }

    @Test
    fun `what a webtoon says after it is gone is ignored, then and when a webtoon is back`() = runTest(testDispatcher) {
        val viewModel = openedComic(0, ReadingMode.WEBTOON)
        viewModel.reduce(ViewerIntent.PagesOnScreen(0..3))
        choose(ReadingMode.SINGLE)

        viewModel.reduce(ViewerIntent.PagesOnScreen(5..8))
        runCurrent()
        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1)

        choose(ReadingMode.WEBTOON)
        assertThat(viewModel.uiState.value.loadedPages.keys).containsExactly(0, 1)
    }

    @Test
    fun `preferences that can no longer be read leave the open comic as it is`() = runTest(testDispatcher) {
        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())

            val viewModel = openedComic(
                page = 4,
                preferences = flow {
                    emit(ViewerPreferences(readingMode = ReadingMode.DOUBLE))
                    throw IOException("disk gone")
                }
            )

            assertThat(viewModel.uiState.value.pageLayout).isEqualTo(PageLayout.DOUBLE)
            assertThat(viewModel.uiState.value.currentPage).isEqualTo(4)
        }
    }

    private fun TestScope.chooseDefault(direction: ReadingDirection) {
        preferences.value = preferences.value.copy(readingDirection = direction)
        runCurrent()
    }

    private fun TestScope.choose(mode: ReadingMode) {
        preferences.value = preferences.value.copy(readingMode = mode)
        runCurrent()
    }

    private suspend fun TestScope.openedComic(page: Int, mode: ReadingMode): ViewerViewModel {
        preferences.value = ViewerPreferences(readingMode = mode)
        return openedComic(page, preferences)
    }

    private suspend fun TestScope.openedComic(page: Int, preferences: Flow<ViewerPreferences>): ViewerViewModel {
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(preferences)
        whenever(getComicUseCase.invoke(PATH)).thenReturn(Comic(filePath = PATH, lastPageRead = page))
        whenever(getComicInfoUseCase.invoke(Uri.parse(PATH))).thenReturn(
            ComicInfo("Akira", PAGES, List(PAGES) { "%03d.png".format(it + 1) }, ComicFileType.CBZ)
        )
        whenever(updateComicProgressUseCase.invoke(any(), any(), any())).thenReturn(true)
        val artwork: ImageBitmap = mock()
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull())).thenReturn(artwork)
        val viewModel = ViewerViewModel(
            getComicInfoUseCase,
            decodeComicPageUseCase,
            getComicUseCase,
            updateComicProgressUseCase,
            mock(),
            mock(),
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

    private fun TestScope.elapse(duration: Duration) {
        advanceTimeBy(duration)
        runCurrent()
    }

    private companion object {
        const val PATH = "content://comics/akira.cbz"
        const val PAGES = 22
        const val LAST_PAGE = PAGES - 1
        val DWELL = ReadingProgressRecorder.PAGE_DWELL_BEFORE_SAVE
    }
}
