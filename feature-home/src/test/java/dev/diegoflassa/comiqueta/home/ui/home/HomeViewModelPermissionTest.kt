package dev.diegoflassa.comiqueta.home.ui.home

import android.Manifest
import android.app.Application
import android.net.Uri
import android.os.Build
import androidx.paging.PagingData
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.usecase.IObserveLibraryScanUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddFolderResult
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.domain.usecase.GetPaginatedComicsUseCase
import dev.diegoflassa.comiqueta.home.domain.usecase.LoadCategoriesUseCase
import dev.diegoflassa.comiqueta.home.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The permissions behind Add folder, by Android version. The system's folder picker grants the folder by itself, so
 * no version needs a storage permission. Home asked for one, up to Android 12 for one it did not need, and from
 * Android 13 for one the app does not declare: refused without a dialog, that one kept the picker from ever opening.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
class HomeViewModelPermissionTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = ApplicationProvider.getApplicationContext()
    private val addMonitoredFolderUseCase: AddMonitoredFolderUseCase = mock()

    @Test
    @Config(sdk = [Build.VERSION_CODES.Q, Build.VERSION_CODES.S_V2, Build.VERSION_CODES.TIRAMISU, 36])
    fun `Add folder opens the picker and asks for nothing first`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = newViewModel()

        viewModel.effect.test {
            viewModel.reduce(HomeIntent.AddFolderClicked)
            advanceUntilIdle()

            assertThat(awaitItem()).isEqualTo(HomeEffect.OpenFolderPicker)
            expectNoEvents()
        }
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.TIRAMISU, 36])
    fun `from Android 13, a kept folder asks once to show the scan's notification`() =
        runTest(mainDispatcherRule.testDispatcher) {
            assertThat(effectsOfAFolder()).contains(HomeEffect.RequestNotificationPermission)

            shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
            assertThat(effectsOfAFolder()).doesNotContain(HomeEffect.RequestNotificationPermission)
        }

    @Test
    @Config(sdk = [Build.VERSION_CODES.S_V2])
    fun `up to Android 12, the scan's notification needs no question`() = runTest(mainDispatcherRule.testDispatcher) {
        assertThat(effectsOfAFolder()).doesNotContain(HomeEffect.RequestNotificationPermission)
    }

    @Test
    @Config(sdk = [36])
    fun `adding a folder sends one message`() = runTest(mainDispatcherRule.testDispatcher) {
        // One said that the folder was being scanned and a second one, on top of it, that a scan was queued.
        assertThat(effectsOfAFolder().filterIsInstance<HomeEffect.ShowMessage>())
            .containsExactly(HomeEffect.ShowMessage(application.getString(R.string.home_folder_added_scanning)))
    }

    private suspend fun TestScope.effectsOfAFolder(): List<HomeEffect> {
        val folder = Uri.parse("content://com.android.externalstorage.documents/tree/primary%3AComics")
        whenever(addMonitoredFolderUseCase.invoke(folder.toString())).thenReturn(AddFolderResult.ADDED)
        val viewModel = newViewModel()
        val effects = mutableListOf<HomeEffect>()
        val collecting = backgroundScope.launch { viewModel.effect.collect { effects += it } }

        viewModel.reduce(HomeIntent.FolderSelected(folder))
        advanceUntilIdle()

        collecting.cancel()
        assertThat(effects).isNotEmpty()
        return effects
    }

    private fun newViewModel(): HomeViewModel {
        val categories = mock<LoadCategoriesUseCase> { on { invoke() } doReturn flowOf(emptyList()) }
        val comics = mock<GetPaginatedComicsUseCase> { on { invoke(any()) } doReturn flowOf(PagingData.empty()) }
        val scan = mock<IObserveLibraryScanUseCase> { on { invoke() } doReturn flowOf(null) }
        return HomeViewModel(application, mock(), comics, categories, addMonitoredFolderUseCase, mock(), scan)
    }
}
