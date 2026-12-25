package dev.diegoflassa.comiqueta.viewer.ui

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.viewer.R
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
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/**
 * A comic that does not open - its card is out, or its file is gone or empty. The view model outlives the viewer, so
 * what it remembers of a failed comic decides whether the reader can try again without restarting the app.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerViewModelLoadFailureTest {

    private val testDispatcher = StandardTestDispatcher()
    private val application: Application = ApplicationProvider.getApplicationContext()
    private val getComicInfoUseCase: GetComicInfoUseCase = mock()
    private lateinit var crashlytics: MockedStatic<FirebaseCrashlytics>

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
    fun `a comic that failed to open is read again when it is opened again`() = runTest(testDispatcher) {
        var isCardIn = false
        whenever(getComicInfoUseCase.invoke(COMIC)).doAnswer { if (isCardIn) info(pages = 3) else throw IOException("gone") }
        val viewModel = newViewModel()
        open(viewModel)

        isCardIn = true
        open(viewModel)

        verify(getComicInfoUseCase, times(2)).invoke(COMIC)
        assertThat(viewModel.uiState.value.pageCount).isEqualTo(3)
        assertThat(viewModel.uiState.value.error).isNull()
    }

    @Test
    fun `the reader is told in their language, without the file's address`() = runTest(testDispatcher) {
        whenever(getComicInfoUseCase.invoke(COMIC)).doAnswer { throw IOException("ENOENT: $COMIC") }
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        open(viewModel)

        val message = application.getString(R.string.viewer_error_open_comic)
        assertThat(viewModel.uiState.value.error).isEqualTo(message)
        assertThat(effects).containsExactly(ViewerEffect.ShowError(message))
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
        assertThat(viewModel.uiState.value.error).isEqualTo(message)
        assertThat(effects).containsExactly(ViewerEffect.ShowError(message))
    }

    private fun TestScope.open(viewModel: ViewerViewModel) {
        viewModel.reduce(ViewerIntent.LoadComic(COMIC.toString()))
        runCurrent()
    }

    private fun TestScope.collectEffects(viewModel: ViewerViewModel) = mutableListOf<ViewerEffect>().also { effects ->
        backgroundScope.launch { viewModel.effect.collect { effects += it } }
    }

    private fun info(pages: Int) = ComicInfo("Akira", pages, List(pages) { "%03d.png".format(it + 1) }, ComicFileType.CBZ)

    private fun newViewModel(): ViewerViewModel {
        val preferences = mock<GetViewerPreferencesUseCase> { on { invoke() } doReturn flowOf(ViewerPreferences()) }
        return ViewerViewModel(
            getComicInfoUseCase,
            mock(),
            mock(),
            mock(),
            mock(),
            ReplaceComicCoverUseCase(application, testDispatcher),
            application,
            preferences
        )
    }

    private companion object {
        val COMIC: Uri = Uri.parse("content://comics/akira.cbz")
    }
}
