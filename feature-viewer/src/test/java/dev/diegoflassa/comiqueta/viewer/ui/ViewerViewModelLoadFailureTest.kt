package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.asImageBitmap
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.data.DecodeComicPageUseCase
import dev.diegoflassa.comiqueta.viewer.data.GetComicInfoUseCase
import dev.diegoflassa.comiqueta.viewer.data.ReplaceComicCoverUseCase
import dev.diegoflassa.comiqueta.viewer.model.ComicInfo
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/**
 * A comic that does not open - its card is out, or its file is gone or empty - or that opens too late, once the reader
 * has gone back and picked another. The view model outlives the viewer, so what it remembers of the first comic decides
 * whether the reader can try again without restarting the app, and which comic they see.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelLoadFailureTest {

    private val testDispatcher = StandardTestDispatcher()
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val getComicInfoUseCase: GetComicInfoUseCase = mock()
    private val decodeComicPageUseCase: DecodeComicPageUseCase = mock()
    private lateinit var crashlytics: MockedStatic<FirebaseCrashlytics>
    private val reports: FirebaseCrashlytics = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        crashlytics = Mockito.mockStatic(FirebaseCrashlytics::class.java)
        crashlytics.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(reports)
    }

    @After
    fun tearDown() {
        crashlytics.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `a comic that failed to open is read again when it is opened again`() = runTest(testDispatcher) {
        var isCardIn = false
        whenever(getComicInfoUseCase.invoke(COMIC)).doAnswer { if (isCardIn) info(pages = 3) else throw IOException("gone") }
        val viewModel = newViewModel()
        open(viewModel)

        isCardIn = true
        open(viewModel)

        verify(getComicInfoUseCase, times(2)).invoke(COMIC)
        assertThat(viewModel.uiState.value.pageCount).isEqualTo(3)
        assertThat(viewModel.uiState.value.openError).isNull()
    }

    @Test
    fun `retry opens the same comic, once for two taps`() = runTest(testDispatcher) {
        var isCardIn = false
        whenever(getComicInfoUseCase.invoke(COMIC)).doAnswer { if (isCardIn) info(pages = 3) else throw IOException("gone") }
        val viewModel = newViewModel()
        open(viewModel)

        isCardIn = true
        viewModel.reduce(ViewerIntent.RetryOpen)
        viewModel.reduce(ViewerIntent.RetryOpen)
        assertThat(viewModel.uiState.value.openError).isNull()
        runCurrent()

        verify(getComicInfoUseCase, times(2)).invoke(COMIC)
        assertThat(viewModel.uiState.value.comicPath).isEqualTo(COMIC)
        assertThat(viewModel.uiState.value.pageCount).isEqualTo(3)
    }

    @Test
    fun `a retry that fails too says so again and can be repeated`() = runTest(testDispatcher) {
        whenever(getComicInfoUseCase.invoke(COMIC)).doAnswer { throw IOException("gone") }
        val viewModel = newViewModel()
        open(viewModel)

        repeat(2) {
            viewModel.reduce(ViewerIntent.RetryOpen)
            runCurrent()
        }

        verify(getComicInfoUseCase, times(3)).invoke(COMIC)
        assertThat(viewModel.uiState.value.openError).isEqualTo(application.getString(R.string.viewer_error_open_comic))
    }

    @Test
    fun `a retry after the viewer was left opens nothing`() = runTest(testDispatcher) {
        whenever(getComicInfoUseCase.invoke(COMIC)).doAnswer { throw IOException("gone") }
        val viewModel = newViewModel()
        open(viewModel)

        viewModel.reduce(ViewerIntent.ReleaseComic())
        viewModel.reduce(ViewerIntent.RetryOpen)
        runCurrent()

        verify(getComicInfoUseCase, times(1)).invoke(COMIC)
    }

    @Test
    fun `the reader is told in their language, without the file's address`() = runTest(testDispatcher) {
        whenever(getComicInfoUseCase.invoke(COMIC)).doAnswer { throw IOException("ENOENT: $COMIC") }
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        open(viewModel)

        assertThat(viewModel.uiState.value.openError).isEqualTo(application.getString(R.string.viewer_error_open_comic))
        // The screen keeps the reason in sight: a message over it would say it twice
        assertThat(effects).isEmpty()
    }

    @Test
    fun `a comic with no pages says so and stops loading`() = runTest(testDispatcher) {
        whenever(getComicInfoUseCase.invoke(COMIC)).thenReturn(info(pages = 0))
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        open(viewModel)

        // With the comic's path still set and no page, the screen draws its progress circle for ever.
        val message = application.getString(R.string.viewer_error_empty_comic)
        assertThat(viewModel.uiState.value.comicPath).isEqualTo(Uri.EMPTY)
        assertThat(viewModel.uiState.value.openError).isEqualTo(message)
        assertThat(effects).isEmpty()
    }

    @Test
    fun `a slow comic that opens late leaves the one opened after it alone`() = runTest(testDispatcher) {
        val slowRead = CompletableDeferred<Unit>()
        // Reading a file cannot be interrupted, so the first comic's read ends whether or not it is still wanted.
        whenever(getComicInfoUseCase.invoke(COMIC)).doSuspendableAnswer {
            withContext(NonCancellable) { slowRead.await() }
            info(pages = 3)
        }
        whenever(getComicInfoUseCase.invoke(OTHER_COMIC)).thenReturn(info(pages = 7, title = "Bone"))
        val viewModel = newViewModel()
        open(viewModel)
        open(viewModel, OTHER_COMIC)

        slowRead.complete(Unit)
        runCurrent()

        assertThat(viewModel.uiState.value.comicTitle).isEqualTo("Bone")
        assertThat(viewModel.uiState.value.pageCount).isEqualTo(7)
        assertThat(viewModel.uiState.value.comicPath).isEqualTo(OTHER_COMIC)
    }

    @Test
    fun `a slow comic that fails late does not close the one opened after it`() = runTest(testDispatcher) {
        val slowRead = CompletableDeferred<Unit>()
        whenever(getComicInfoUseCase.invoke(COMIC)).doSuspendableAnswer {
            withContext(NonCancellable) { slowRead.await() }
            throw IOException("gone")
        }
        whenever(getComicInfoUseCase.invoke(OTHER_COMIC)).thenReturn(info(pages = 7, title = "Bone"))
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)
        open(viewModel)
        open(viewModel, OTHER_COMIC)

        slowRead.complete(Unit)
        runCurrent()

        assertThat(viewModel.uiState.value.comicPath).isEqualTo(OTHER_COMIC)
        assertThat(viewModel.uiState.value.openError).isNull()
        assertThat(effects).isEmpty()
    }

    @Test
    fun `another comic starts without the thumbnails and the zoom of the one before it`() = runTest(testDispatcher) {
        whenever(getComicInfoUseCase.invoke(COMIC)).thenReturn(info(pages = 3))
        whenever(getComicInfoUseCase.invoke(OTHER_COMIC)).thenReturn(info(pages = 7, title = "Bone"))
        val bitmap = Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888).asImageBitmap()
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull())).thenReturn(bitmap)
        val viewModel = newViewModel()
        open(viewModel)
        viewModel.reduce(ViewerIntent.LoadThumbnail(2))
        viewModel.reduce(ViewerIntent.UpdateZoom(scale = 3f, offsetX = 10f, offsetY = 20f))
        runCurrent()
        assertThat(viewModel.uiState.value.loadedThumbnails).containsKey(2)

        open(viewModel, OTHER_COMIC)

        val state = viewModel.uiState.value
        assertThat(state.loadedThumbnails).isEmpty()
        assertThat(listOf(state.zoomScale, state.zoomOffsetX, state.zoomOffsetY)).containsExactly(1f, 0f, 0f).inOrder()
    }

    @Test
    fun `no thumbnail is read for a comic that is still opening`() = runTest(testDispatcher) {
        // The bar of the comic left before is still drawn when the next one is asked for
        val slowRead = CompletableDeferred<Unit>()
        whenever(getComicInfoUseCase.invoke(COMIC)).doSuspendableAnswer {
            slowRead.await()
            info(pages = 3)
        }
        val bitmap = Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888).asImageBitmap()
        whenever(decodeComicPageUseCase.invoke(any(), any(), any(), any(), anyOrNull())).thenReturn(bitmap)
        val viewModel = newViewModel()
        open(viewModel)

        viewModel.reduce(ViewerIntent.LoadThumbnail(0))
        runCurrent()

        verify(reports, never()).recordException(any())
        assertThat(viewModel.uiState.value.isLoadingThumbnail).isEmpty()

        slowRead.complete(Unit)
        runCurrent()
        viewModel.reduce(ViewerIntent.LoadThumbnail(0))
        runCurrent()
        assertThat(viewModel.uiState.value.loadedThumbnails).containsKey(0)
    }

    private fun TestScope.open(viewModel: ViewerViewModel, comic: Uri = COMIC) {
        viewModel.reduce(ViewerIntent.LoadComic(comic.toString()))
        runCurrent()
    }

    private fun TestScope.collectEffects(viewModel: ViewerViewModel) = mutableListOf<ViewerEffect>().also { effects ->
        backgroundScope.launch { viewModel.effect.collect { effects += it } }
    }

    private fun info(pages: Int, title: String = "Akira") =
        ComicInfo(title, pages, List(pages) { "%03d.png".format(it + 1) }, ComicFileType.CBZ)

    private fun newViewModel(): ViewerViewModel {
        val preferences = mock<GetViewerPreferencesUseCase> { on { invoke() } doReturn flowOf(ViewerPreferences()) }
        return ViewerViewModel(
            getComicInfoUseCase,
            decodeComicPageUseCase,
            mock(),
            mock(),
            mock(),
            ReplaceComicCoverUseCase(application, testDispatcher),
            application,
            preferences,
            mock()
        )
    }

    private companion object {
        val COMIC: Uri = Uri.parse("content://comics/akira.cbz")
        val OTHER_COMIC: Uri = Uri.parse("content://comics/bone.cbz")
    }
}
