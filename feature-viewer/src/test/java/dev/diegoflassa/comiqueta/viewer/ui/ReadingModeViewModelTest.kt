package dev.diegoflassa.comiqueta.viewer.ui

import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.verifyNoMoreInteractions
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/** The reading mode chosen in the reader is the setting Settings shows, and one that could not be saved is told. */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReadingModeViewModelTest {

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `each mode is saved as the reading mode, and nothing else is`() = runTest {
        ReadingMode.entries.forEach { mode ->
            val update: UpdateViewerPreferenceUseCase = mock()

            ReadingModeViewModel(update).choose(mode)

            verifyBlocking(update) { invoke(ViewerPreferenceUpdate.Reading(mode)) }
            verifyNoMoreInteractions(update)
        }
    }

    @Test
    fun `a mode that could not be saved is told and reported`() = runTest {
        val failure = IOException("disk full")
        val update: UpdateViewerPreferenceUseCase = mock { onBlocking { invoke(any()) } doSuspendableAnswer { throw failure } }
        val crashlytics: FirebaseCrashlytics = mock()
        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
            val viewModel = ReadingModeViewModel(update)

            viewModel.choose(ReadingMode.WEBTOON)

            assertThat(viewModel.saveFailed.first()).isEqualTo(Unit)
        }
        verify(crashlytics).recordException(failure)
    }
}
