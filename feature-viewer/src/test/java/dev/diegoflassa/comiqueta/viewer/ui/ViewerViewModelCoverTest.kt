package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.GetComicUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicCoverUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.UpdateComicProgressUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.data.DecodeComicPageUseCase
import dev.diegoflassa.comiqueta.viewer.data.GetComicInfoUseCase
import dev.diegoflassa.comiqueta.viewer.data.ReplaceComicCoverUseCase
import dev.diegoflassa.comiqueta.viewer.model.ComicInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import timber.log.Timber
import java.io.File

/**
 * "Set as cover": the page on screen becomes the comic's cover, saved through [UpdateComicCoverUseCase] for that
 * comic only - the ViewModel holds no repository (ARCHITECTURE.md, the ViewModel layer). One write at a time: a request
 * made while a write is in flight is dropped (UI_RULES §19), and the write's phase is in the state for the menu item.
 *
 * Runs under Robolectric because the page is a real `Bitmap` written to the app's covers directory.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelCoverTest {

    private val testDispatcher = StandardTestDispatcher()

    private val getComicInfoUseCase: GetComicInfoUseCase = mock()
    private val decodeComicPageUseCase: DecodeComicPageUseCase = mock()
    private val getComicUseCase: GetComicUseCase = mock()
    private val updateComicProgressUseCase: UpdateComicProgressUseCase = mock()
    private val updateComicCoverUseCase: UpdateComicCoverUseCase = mock()
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val getViewerPreferencesUseCase: GetViewerPreferencesUseCase = mock()

    /** What a release would log: redaction is on by default, and its tree drops everything below info. */
    private val logged = mutableListOf<String>()
    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            if (priority >= Log.INFO) logged += message
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        Timber.plant(tree)
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(ViewerPreferences()))
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
        Dispatchers.resetMain()
    }

    @Test
    fun `the page on screen is saved as the cover of the comic it belongs to`() = runTest(testDispatcher) {
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull()))
            .thenReturn(Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888).asImageBitmap())
        val viewModel = openedComic()

        viewModel.reduce(ViewerIntent.SetAsCover)
        runCurrent()

        val cover = argumentCaptor<String>()
        verify(updateComicCoverUseCase).invoke(eq(PATH), cover.capture())
        // The cover the comic now points at is the file just written, in the app's covers directory.
        val written = File(requireNotNull(cover.firstValue.toUri().path))
        assertThat(written.exists()).isTrue()
        assertThat(written.parentFile?.parentFile).isEqualTo(application.filesDir)
    }

    @Test
    fun `a release logs neither the comic's address nor its title`() = runTest(testDispatcher) {
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull()))
            .thenReturn(Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888).asImageBitmap())
        val viewModel = openedComic()
        viewModel.reduce(ViewerIntent.SetAsCover)
        runCurrent()

        assertThat(logged.filter { "Reducing intent" in it || "Successfully set page" in it }).hasSize(3)
        assertThat(logged.filter { PATH in it || "Akira" in it }).isEmpty()
    }

    @Test
    fun `a page that cannot be decoded changes no cover`() = runTest(testDispatcher) {
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull())).thenReturn(null)
        val viewModel = openedComic()

        val effects = effectsOf(viewModel)

        viewModel.reduce(ViewerIntent.SetAsCover)
        runCurrent()

        verify(updateComicCoverUseCase, never()).invoke(any(), any())
        assertThat(effects).containsExactly(coverFailed())
    }

    @Test
    fun `a page that cannot be saved is reported and changes no cover`() = runTest(testDispatcher) {
        val unsavable: Bitmap = mock { on { compress(any(), any(), any()) } doReturn false }
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull())).thenReturn(unsavable.asImageBitmap())
        val viewModel = openedComic()
        val effects = effectsOf(viewModel)

        viewModel.reduce(ViewerIntent.SetAsCover)
        runCurrent()

        verify(updateComicCoverUseCase, never()).invoke(any(), any())
        assertThat(effects).containsExactly(coverFailed())
        assertThat(viewModel.uiState.value.isSettingCover).isFalse()
    }

    @Test
    fun `a comic that left the library is reported and writes no cover`() = runTest(testDispatcher) {
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull()))
            .thenReturn(Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888).asImageBitmap())
        val viewModel = openedComic()
        val effects = effectsOf(viewModel)
        whenever(getComicUseCase.invoke(PATH)).thenReturn(null)

        viewModel.reduce(ViewerIntent.SetAsCover)
        runCurrent()

        verify(updateComicCoverUseCase, never()).invoke(any(), any())
        assertThat(effects).containsExactly(coverFailed())
    }

    @Test
    fun `a second set-as-cover while the first is still writing writes one cover`() = runTest(testDispatcher) {
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull()))
            .thenReturn(Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888).asImageBitmap())
        val viewModel = openedComic()

        // A double tap on the menu item: both requests arrive before the first write has run.
        viewModel.reduce(ViewerIntent.SetAsCover)
        viewModel.reduce(ViewerIntent.SetAsCover)
        runCurrent()

        verify(updateComicCoverUseCase, times(1)).invoke(eq(PATH), any())
    }

    @Test
    fun `the cover write is in the state while it runs, and the next request writes again`() =
        runTest(testDispatcher) {
            whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull()))
                .thenReturn(Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888).asImageBitmap())
            val viewModel = openedComic()

            viewModel.reduce(ViewerIntent.SetAsCover)
            // The menu item reads its enabled state from this, so it is off before the write starts.
            assertThat(viewModel.uiState.value.isSettingCover).isTrue()
            runCurrent()
            assertThat(viewModel.uiState.value.isSettingCover).isFalse()

            viewModel.reduce(ViewerIntent.SetAsCover)
            runCurrent()

            verify(updateComicCoverUseCase, times(2)).invoke(eq(PATH), any())
        }

    private fun TestScope.effectsOf(viewModel: ViewerViewModel): List<ViewerEffect> {
        val effects = mutableListOf<ViewerEffect>()
        backgroundScope.launch { viewModel.effect.collect { effects += it } }
        runCurrent()
        return effects
    }

    private fun coverFailed() = ViewerEffect.ShowError(application.getString(R.string.cover_updated_error))

    /** The viewer opened on a comic with no cover of its own yet, the comic loaded and shown. */
    private suspend fun TestScope.openedComic(): ViewerViewModel {
        whenever(getComicUseCase.invoke(PATH)).thenReturn(Comic(filePath = PATH, title = "Akira"))
        // The page shown is saved once the test drains its timers; a mock answering "not saved" would report to
        // Crashlytics, which has no Firebase app here.
        whenever(updateComicProgressUseCase.invoke(any(), any(), any())).thenReturn(true)
        whenever(getComicInfoUseCase.invoke(Uri.parse(PATH))).thenReturn(
            ComicInfo("Akira", PAGES, List(PAGES) { "%03d.png".format(it + 1) }, ComicFileType.CBZ)
        )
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
        viewModel.reduce(ViewerIntent.LoadComic(PATH))
        runCurrent()
        return viewModel
    }

    private companion object {
        const val PATH = "content://comics/akira.cbz"
        const val PAGES = 22
    }
}
