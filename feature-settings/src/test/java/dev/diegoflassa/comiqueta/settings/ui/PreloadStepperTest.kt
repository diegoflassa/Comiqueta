package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/** The stepper for the pages to preload: every tap counts from the value the one before it saved. */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PreloadStepperTest {

    private val testDispatcher = StandardTestDispatcher()
    private val context: Context = mock()
    private val fixture = SettingsViewModelFixture(context)

    @Before
    fun setUp() = Dispatchers.setMain(testDispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `quick taps on plus are all counted, up to the limit`() = runTest(testDispatcher) {
        startingWith(0)
        // Saving takes a moment, so each tap arrives while the one before it is still being saved
        whenever(fixture.updateViewerPreference.invoke(any())).doSuspendableAnswer { delay(SAVE_MS) }
        val viewModel = fixture.create()
        advanceUntilIdle()

        repeat(MAX_PRELOAD_PAGES + 1) { viewModel.processIntent(SettingsIntent.StepViewerPagesToPreload(1)) }
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.viewerPagesToPreloadAhead).isEqualTo(MAX_PRELOAD_PAGES)
        val saved = inOrder(fixture.updateViewerPreference)
        (1..MAX_PRELOAD_PAGES).forEach {
            saved.verify(fixture.updateViewerPreference).invoke(ViewerPreferenceUpdate.PagesToPreloadAhead(it))
        }
        verifyNoMoreInteractions(fixture.updateViewerPreference)
    }

    @Test
    fun `minus at none saves nothing`() = runTest(testDispatcher) {
        startingWith(0)
        val viewModel = fixture.create()
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.StepViewerPagesToPreload(-1))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.viewerPagesToPreloadAhead).isEqualTo(0)
        verifyNoInteractions(fixture.updateViewerPreference)
    }

    @Test
    fun `a count that cannot be saved stays as it was`() = runTest(testDispatcher) {
        startingWith(2)
        whenever(context.getString(any())).thenReturn("not saved")
        whenever(fixture.updateViewerPreference.invoke(any())).doSuspendableAnswer { throw IOException("disk full") }

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            val viewModel = fixture.create()
            advanceUntilIdle()
            viewModel.processIntent(SettingsIntent.StepViewerPagesToPreload(1))
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.viewerPagesToPreloadAhead).isEqualTo(2)
        }
    }

    private fun startingWith(pages: Int) {
        whenever(fixture.getViewerPreferences.invoke()).thenReturn(flowOf(ViewerPreferences(pagesToPreloadAhead = pages)))
    }

    private companion object {
        const val SAVE_MS = 50L
    }
}
