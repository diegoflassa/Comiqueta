package dev.diegoflassa.comiqueta.home.ui.home

import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveComicsShownAsGridUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetComicsShownAsGridUseCase
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.util.FakeAppPreferencesRepository
import dev.diegoflassa.comiqueta.home.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.mock

/** The list or the grid the user chose outlives the screen and the app (KI-TBD #68). */
@ExperimentalCoroutinesApi
class HomeLayoutViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val preferences = FakeAppPreferencesRepository()

    private fun newViewModel() =
        HomeLayoutViewModel(ObserveComicsShownAsGridUseCase(preferences), SetComicsShownAsGridUseCase(preferences))

    @Test
    fun `the grid the user chose is still there the next time Home starts`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = newViewModel()
            advanceUntilIdle()
            assertThat(viewModel.viewMode.value).isEqualTo(ViewMode.LIST)

            viewModel.reduce(HomeIntent.ViewModeChanged(ViewMode.GRID))
            advanceUntilIdle()
            assertThat(viewModel.viewMode.value).isEqualTo(ViewMode.GRID)

            val nextStart = newViewModel()
            advanceUntilIdle()
            assertThat(nextStart.viewMode.value).isEqualTo(ViewMode.GRID)
        }

    @Test
    fun `a choice that cannot be saved still changes the layout`() = runTest(mainDispatcherRule.testDispatcher) {
        preferences.saveFailure = IllegalStateException("disk")
        val viewModel = newViewModel()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            viewModel.reduce(HomeIntent.ViewModeChanged(ViewMode.GRID))
            advanceUntilIdle()
        }

        assertThat(viewModel.viewMode.value).isEqualTo(ViewMode.GRID)
    }
}
