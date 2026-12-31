package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
import org.mockito.kotlin.anyVararg
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.diegoflassa.comiqueta.settings.R

/**
 * A question Settings asks is state, not a one-shot message: it outlives the process, it is answered once, and one
 * about a folder that is gone closes without acting. A rescan says one thing.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsConfirmationViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val context: Context = mock()
    private val fixture = SettingsViewModelFixture(context)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(context.getString(any())).thenReturn("message")
        whenever(context.getString(any(), anyVararg())).thenReturn("message")
        whenever(context.getString(R.string.rescan_started)).thenReturn("scanning")
        whenever(context.getString(R.string.error_starting_scan)).thenReturn("scan failed")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `a question survives process death and its answer acts once`() = runTest(testDispatcher) {
        whenever(fixture.getMonitoredFolders.invoke()).thenReturn(flowOf(listOf(FOLDER)))
        whenever(fixture.removeMonitoredFolder.invoke(FOLDER)).thenReturn(true)
        val savedState = SavedStateHandle()
        fixture.create(savedState).processIntent(SettingsIntent.RemoveFolderClicked(FOLDER.toUri()))
        advanceUntilIdle()

        val restored = fixture.create(savedState)
        advanceUntilIdle()
        assertThat(restored.uiState.value.pendingConfirmation)
            .isEqualTo(PendingConfirmation.RemoveFolder(FOLDER.toUri()))

        restored.processIntent(SettingsIntent.ConfirmPending)
        restored.processIntent(SettingsIntent.ConfirmPending)
        advanceUntilIdle()

        verify(fixture.removeMonitoredFolder, times(1)).invoke(FOLDER)
        assertThat(restored.uiState.value.pendingConfirmation).isNull()
        assertThat(fixture.create(savedState).uiState.value.pendingConfirmation).isNull()
    }

    @Test
    fun `a dismissed question stays closed and does nothing`() = runTest(testDispatcher) {
        val savedState = SavedStateHandle()
        val viewModel = fixture.create(savedState)
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.ClearLocalDatabaseClicked)
        viewModel.processIntent(SettingsIntent.DismissConfirmation)
        viewModel.processIntent(SettingsIntent.ConfirmPending)
        advanceUntilIdle()

        verify(fixture.clearLibrary, never()).invoke()
        assertThat(fixture.create(savedState).uiState.value.pendingConfirmation).isNull()
    }

    @Test
    fun `a restored question about a folder that is gone closes without acting`() = runTest(testDispatcher) {
        val savedState = SavedStateHandle()
        SettingsSavedState(savedState).pendingConfirmation = PendingConfirmation.RemoveFolder(FOLDER.toUri())

        val viewModel = fixture.create(savedState)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.pendingConfirmation).isNull()

        viewModel.processIntent(SettingsIntent.ConfirmPending)
        advanceUntilIdle()
        verify(fixture.removeMonitoredFolder, never()).invoke(any())
    }

    @Test
    fun `a confirmed rescan says one thing`() = runTest(testDispatcher) {
        val viewModel = fixture.create()
        val effects = collectEffects(viewModel)
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.RescanComicFoldersClicked)
        viewModel.processIntent(SettingsIntent.ConfirmPending)
        advanceUntilIdle()

        verify(fixture.enqueueScan).invoke(null)
        assertThat(effects).containsExactly(SettingsEffect.ShowMessage("scanning"))
    }

    @Test
    fun `a rescan that cannot start says only that it failed`() = runTest(testDispatcher) {
        whenever(fixture.enqueueScan.invoke(null)).thenThrow(IllegalStateException("no WorkManager"))

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            val viewModel = fixture.create()
            val effects = collectEffects(viewModel)
            advanceUntilIdle()

            viewModel.processIntent(SettingsIntent.RescanComicFoldersClicked)
            viewModel.processIntent(SettingsIntent.ConfirmPending)
            advanceUntilIdle()

            assertThat(effects).containsExactly(SettingsEffect.ShowMessage("scan failed"))
        }
    }

    private fun TestScope.collectEffects(viewModel: SettingsViewModel): List<SettingsEffect> {
        val effects = mutableListOf<SettingsEffect>()
        // Unconfined, so it collects at once: advanceUntilIdle stops when only background work is left.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.collect { effects += it } }
        return effects
    }

    private companion object {
        const val FOLDER = "content://com.android.externalstorage.documents/tree/primary%3AComics"
    }
}
