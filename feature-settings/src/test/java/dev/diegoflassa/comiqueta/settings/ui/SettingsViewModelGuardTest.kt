package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.ClearLibraryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddFolderResult
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.GetMonitoredFoldersUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.RemoveMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import dev.diegoflassa.comiqueta.settings.ui.permission.RefreshPermissionDisplayStatusUseCase
import dev.diegoflassa.comiqueta.settings.ui.permission.SettingsPermissions
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
import org.mockito.kotlin.anyVararg
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The Settings actions that take time to reach their outcome fire once per deliberate activation (UI_RULES §19): a
 * second Add folder while the picker is open, or a second confirmed clear while the first still runs, reaches nothing.
 * Each guard is given back on its own outcome - a picked folder saved, the picker cancelled, the library cleared - and
 * its state flag, which the control reads `enabled` from, follows it. Removing a folder returns without suspending, so
 * it is guarded at its buttons instead (`SettingsRowGuardTest`).
 *
 * The clear is held open on a gate, so the second activation lands while the first is in flight. Runs under
 * Robolectric for the same reason as `SettingsViewModelTest`: the folders become `Uri`s here.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsViewModelGuardTest {

    private val testDispatcher = StandardTestDispatcher()

    private val context: Context = mock()
    private val getMonitoredFoldersUseCase: GetMonitoredFoldersUseCase = mock()
    private val addMonitoredFolderUseCase: AddMonitoredFolderUseCase = mock()
    private val removeMonitoredFolderUseCase: RemoveMonitoredFolderUseCase = mock()
    private val getRelevantOsPermissionsUseCase: IGetRelevantOsPermissionsUseCase = mock()
    private val refreshPermissionDisplayStatusUseCase: RefreshPermissionDisplayStatusUseCase = mock()
    private val clearLibraryUseCase: ClearLibraryUseCase = mock()
    private val enqueueSafFolderScanWorkerUseCase: IEnqueueSafFolderScanWorkerUseCase = mock()
    private val getViewerPreferencesUseCase: GetViewerPreferencesUseCase = mock()
    private val updateViewerPreferenceUseCase: UpdateViewerPreferenceUseCase = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(ViewerPreferences()))
        whenever(getMonitoredFoldersUseCase.invoke()).thenReturn(flowOf(emptyList()))
        whenever(getRelevantOsPermissionsUseCase.invoke()).thenReturn(emptyList())
        whenever(context.getString(any())).thenReturn("message")
        whenever(context.getString(any(), anyVararg())).thenReturn("message")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `a second Add folder while the picker is open opens no second picker`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        val effects = collectEffects(viewModel)
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.AddFolderClicked)
        viewModel.processIntent(SettingsIntent.AddFolderClicked)
        advanceUntilIdle()

        assertThat(effects.filterIsInstance<SettingsEffect.LaunchFolderPicker>()).hasSize(1)
        assertThat(viewModel.uiState.value.isAddFolderInFlight).isTrue()
    }

    @Test
    fun `cancelling the picker gives Add folder back`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        val effects = collectEffects(viewModel)
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.AddFolderClicked)
        advanceUntilIdle()
        viewModel.processIntent(SettingsIntent.FolderPickerCancelled)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.isAddFolderInFlight).isFalse()

        viewModel.processIntent(SettingsIntent.AddFolderClicked)
        advanceUntilIdle()
        assertThat(effects.filterIsInstance<SettingsEffect.LaunchFolderPicker>()).hasSize(2)
    }

    @Test
    fun `a picked folder gives Add folder back once it is saved`() = runTest(testDispatcher) {
        whenever(addMonitoredFolderUseCase.invoke(COMICS_FOLDER)).thenReturn(AddFolderResult.ADDED)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.AddFolderClicked)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.isAddFolderInFlight).isTrue()

        viewModel.processIntent(SettingsIntent.FolderSelected(COMICS_FOLDER.toUri()))
        advanceUntilIdle()
        verify(addMonitoredFolderUseCase, times(1)).invoke(COMICS_FOLDER)
        assertThat(viewModel.uiState.value.isAddFolderInFlight).isFalse()
    }

    @Test
    fun `a second confirmed clear while the library clears reaches the use case once`() = runTest(testDispatcher) {
        val cleared = CompletableDeferred<Unit>()
        whenever(clearLibraryUseCase.invoke()).doSuspendableAnswer { cleared.await() }
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Asked and confirmed twice while the first clear is still running.
        repeat(2) {
            viewModel.processIntent(SettingsIntent.ClearLocalDatabaseClicked)
            viewModel.processIntent(SettingsIntent.ConfirmPending)
        }
        runCurrent()
        assertThat(viewModel.uiState.value.isClearingLibrary).isTrue()

        cleared.complete(Unit)
        advanceUntilIdle()
        verify(clearLibraryUseCase, times(1)).invoke()
        assertThat(viewModel.uiState.value.isClearingLibrary).isFalse()
    }

    private fun TestScope.collectEffects(viewModel: SettingsViewModel): List<SettingsEffect> {
        val effects = mutableListOf<SettingsEffect>()
        // Unconfined, so it collects at once: advanceUntilIdle stops when only background work is left.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.collect { effects += it } }
        return effects
    }

    private fun createViewModel() = SettingsViewModel(
        context,
        SettingsLibraryActions(
            context,
            getMonitoredFoldersUseCase,
            addMonitoredFolderUseCase,
            removeMonitoredFolderUseCase,
            clearLibraryUseCase,
            enqueueSafFolderScanWorkerUseCase
        ),
        SettingsPermissions(context, getRelevantOsPermissionsUseCase, refreshPermissionDisplayStatusUseCase),
        getViewerPreferencesUseCase,
        updateViewerPreferenceUseCase,
        SavedStateHandle()
    )

    private companion object {
        const val COMICS_FOLDER = "content://com.android.externalstorage.documents/tree/primary%3AComics"
    }
}
