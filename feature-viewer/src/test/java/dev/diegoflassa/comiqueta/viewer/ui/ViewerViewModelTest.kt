package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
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
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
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
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Covers the settings half of `ViewerViewModel.init`: the reading-mode flags it mirrors out of the
 * saved viewer preferences, the clamping applied to the page-preload count, and which way an opened comic is read. What a preference
 * reads as before it was ever saved is the repository's answer, pinned in `ViewerPreferencesRepositoryTest`.
 *
 * Runs under Robolectric because `ViewerUIState` defaults `comicPath` to `Uri.EMPTY`, which is null
 * in the stub `android.jar` — the state cannot even be constructed on a bare JVM. The SDK is pinned
 * one below `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelTest {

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

    /** Built per test: `init` reads the preferences immediately, so they have to be in place first. */
    private fun TestScope.openWith(preferences: ViewerPreferences): ViewerUIState {
        val viewModel = viewModelWith(preferences)
        advanceUntilIdle()
        return viewModel.uiState.value
    }

    private fun viewModelWith(preferences: ViewerPreferences): ViewerViewModel {
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(preferences))
        return ViewerViewModel(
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
    }

    /** A comic of the library that opens: [chosen] is what the user chose for it, [fileSays] what its file says. */
    private suspend fun comicOnDisk(path: String, chosen: ReadingDirection?, fileSays: Boolean) {
        whenever(getComicUseCase.invoke(path)).thenReturn(Comic(filePath = path, readingDirection = chosen))
        whenever(getComicInfoUseCase.invoke(Uri.parse(path))).thenReturn(
            ComicInfo("Akira", PAGES, List(PAGES) { "$it.png" }, ComicFileType.CBZ, isRightToLeft = fileSays)
        )
        val artwork: ImageBitmap = mock()
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull())).thenReturn(artwork)
        whenever(updateComicProgressUseCase.invoke(any(), any(), any())).thenReturn(true)
    }

    private fun TestScope.open(viewModel: ViewerViewModel, path: String): ViewerUIState {
        viewModel.reduce(ViewerIntent.LoadComic(path))
        runCurrent()
        return viewModel.uiState.value
    }

    private fun ViewerUIState.switches() = listOf(
        readingDirection == ReadingDirection.RIGHT_TO_LEFT,
        isWebtoonMode,
        isDoublePageMode,
        isPageFlipSoundEnabled
    )

    @Test
    fun `stored reading modes are mirrored into the state`() = runTest(testDispatcher) {
        val state = openWith(
            ViewerPreferences(
                readingDirection = ReadingDirection.RIGHT_TO_LEFT,
                readingMode = ReadingMode.DOUBLE,
                isPageFlipSoundEnabled = true,
                pageFlipSoundVolume = 80
            )
        )

        assertThat(state.pageFlipSoundVolume).isEqualTo(80)
        assertThat(state.defaultDirection).isEqualTo(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(state.readingDirection).isEqualTo(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(state.readingMode).isEqualTo(ReadingMode.DOUBLE)
        assertThat(state.isPageFlipSoundEnabled).isTrue()
    }

    @Test
    fun `each reading mode is read from its own preference`() = runTest(testDispatcher) {
        // One mode on at a time: a mode wired to the wrong preference, or to a constant, turns on
        // the wrong switch or none, which all-on or all-off preferences would never show.
        val rightToLeft = openWith(ViewerPreferences(readingDirection = ReadingDirection.RIGHT_TO_LEFT))
        assertThat(rightToLeft.switches()).containsExactly(true, false, false, false).inOrder()

        val webtoon = openWith(ViewerPreferences(readingMode = ReadingMode.WEBTOON))
        assertThat(webtoon.switches()).containsExactly(false, true, false, false).inOrder()

        val doublePage = openWith(ViewerPreferences(readingMode = ReadingMode.DOUBLE))
        assertThat(doublePage.switches()).containsExactly(false, false, true, false).inOrder()

        val sound = openWith(ViewerPreferences(isPageFlipSoundEnabled = true))
        assertThat(sound.switches()).containsExactly(false, false, false, true).inOrder()
    }

    @Test
    fun `the choice for a comic wins over its file, and the file over the default`() = runTest(testDispatcher) {
        val ltr = ReadingDirection.LEFT_TO_RIGHT
        val rtl = ReadingDirection.RIGHT_TO_LEFT
        // chosen for the comic, said by its file, Settings' default, and the way it is read
        listOf(
            Case(null, fileSays = false, default = ltr, read = ltr),
            Case(null, fileSays = false, default = rtl, read = rtl),
            Case(null, fileSays = true, default = ltr, read = rtl),
            Case(ltr, fileSays = true, default = rtl, read = ltr),
            Case(rtl, fileSays = false, default = ltr, read = rtl),
        ).forEach { case ->
            comicOnDisk(AKIRA, case.chosen, case.fileSays)
            val viewModel = viewModelWith(ViewerPreferences(readingDirection = case.default))
            runCurrent()

            val state = open(viewModel, AKIRA)

            assertWithMessage("$case").that(state.pageCount).isEqualTo(PAGES)
            assertWithMessage("$case").that(state.readingDirection).isEqualTo(case.read)
        }
    }

    @Test
    fun `the next comic takes nothing of the last one's direction`() = runTest(testDispatcher) {
        comicOnDisk(AKIRA, ReadingDirection.RIGHT_TO_LEFT, fileSays = true)
        comicOnDisk(SAGA, chosen = null, fileSays = false)
        whenever(getComicInfoUseCase.invoke(Uri.parse(SLOW))).doSuspendableAnswer { awaitCancellation() }
        val viewModel = viewModelWith(ViewerPreferences())
        runCurrent()
        assertThat(open(viewModel, AKIRA).readingDirection).isEqualTo(ReadingDirection.RIGHT_TO_LEFT)

        // One still being read shows that opening alone lets the last comic's direction go
        val opening = open(viewModel, SLOW)
        assertThat(opening.chosenDirection).isNull()
        assertThat(opening.isFileRightToLeft).isFalse()

        assertThat(open(viewModel, SAGA).readingDirection).isEqualTo(ReadingDirection.LEFT_TO_RIGHT)
    }

    @Test
    fun `the saved preload count reaches the state`() = runTest(testDispatcher) {
        val state = openWith(ViewerPreferences(pagesToPreloadAhead = 3))

        assertThat(state.pagesToPreloadLogic).isEqualTo(3)
    }

    @Test
    fun `an oversized preload setting is clamped before it reaches the cache`() =
        runTest(testDispatcher) {
            // The preload count sizes an LruCache of decoded bitmaps. An unclamped 99 would size it
            // at 199 full-page bitmaps, which is an OOM on a real device.
            val state = openWith(ViewerPreferences(pagesToPreloadAhead = 99))

            assertThat(state.pagesToPreloadLogic).isEqualTo(5)
        }

    @Test
    fun `a negative preload setting is floored at zero`() = runTest(testDispatcher) {
        val state = openWith(ViewerPreferences(pagesToPreloadAhead = -3))

        // A negative window would make the cache-size arithmetic collapse to a non-positive value.
        assertThat(state.pagesToPreloadLogic).isEqualTo(0)
    }

    private data class Case(
        val chosen: ReadingDirection?,
        val fileSays: Boolean,
        val default: ReadingDirection,
        val read: ReadingDirection
    )

    private companion object {
        const val PAGES = 6
        const val AKIRA = "content://lib/akira"
        const val SAGA = "content://lib/saga"
        const val SLOW = "content://lib/slow"
    }
}
