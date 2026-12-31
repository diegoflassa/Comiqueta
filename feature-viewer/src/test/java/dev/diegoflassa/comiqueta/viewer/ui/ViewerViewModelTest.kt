package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.GetComicUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicCoverUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicProgressUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.viewer.data.DecodeComicPageUseCase
import dev.diegoflassa.comiqueta.viewer.data.GetComicInfoUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Covers the settings half of `ViewerViewModel.init`: the reading-mode flags it mirrors out of the
 * saved viewer preferences, and the clamping applied to the page-preload count. What a preference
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
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(preferences))
        val viewModel: ViewerViewModel = ViewerViewModel(
            getComicInfoUseCase,
            decodeComicPageUseCase,
            getComicUseCase,
            updateComicProgressUseCase,
            updateComicCoverUseCase,
            mock(),
            application,
            getViewerPreferencesUseCase
        )
        advanceUntilIdle()
        return viewModel.uiState.value
    }

    @Test
    fun `stored reading modes are mirrored into the state`() = runTest(testDispatcher) {
        val state = openWith(
            ViewerPreferences(
                isMangaMode = true,
                readingMode = ReadingMode.DOUBLE,
                isPageFlipSoundEnabled = true,
                pageFlipSoundVolume = 80
            )
        )

        assertThat(state.pageFlipSoundVolume).isEqualTo(80)
        assertThat(state.isMangaMode).isTrue()
        assertThat(state.readingMode).isEqualTo(ReadingMode.DOUBLE)
        assertThat(state.isPageFlipSoundEnabled).isTrue()
    }

    @Test
    fun `each reading mode is read from its own preference`() = runTest(testDispatcher) {
        // One mode on at a time: a mode wired to the wrong preference, or to a constant, turns on
        // the wrong switch or none, which all-on or all-off preferences would never show.
        val manga = openWith(ViewerPreferences(isMangaMode = true))
        assertThat(listOf(manga.isMangaMode, manga.isWebtoonMode, manga.isDoublePageMode, manga.isPageFlipSoundEnabled))
            .containsExactly(true, false, false, false).inOrder()

        val webtoon = openWith(ViewerPreferences(readingMode = ReadingMode.WEBTOON))
        assertThat(listOf(webtoon.isMangaMode, webtoon.isWebtoonMode, webtoon.isDoublePageMode, webtoon.isPageFlipSoundEnabled))
            .containsExactly(false, true, false, false).inOrder()

        val doublePage = openWith(ViewerPreferences(readingMode = ReadingMode.DOUBLE))
        assertThat(
            listOf(doublePage.isMangaMode, doublePage.isWebtoonMode, doublePage.isDoublePageMode, doublePage.isPageFlipSoundEnabled)
        ).containsExactly(false, false, true, false).inOrder()

        val sound = openWith(ViewerPreferences(isPageFlipSoundEnabled = true))
        assertThat(listOf(sound.isMangaMode, sound.isWebtoonMode, sound.isDoublePageMode, sound.isPageFlipSoundEnabled))
            .containsExactly(false, false, false, true).inOrder()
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
}
