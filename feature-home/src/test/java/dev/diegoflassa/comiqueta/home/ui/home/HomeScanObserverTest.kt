package dev.diegoflassa.comiqueta.home.ui.home

import android.app.Application
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScan
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanError
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanStatus
import dev.diegoflassa.comiqueta.home.R
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * Covers how Home mirrors the library scan: the progress of a scan that runs, and once one finishes, the message it
 * leaves and the single reload a success triggers. The scan reaches Home as a [LibraryScan]; how WorkManager's work
 * becomes one is `ObserveLibraryScanUseCaseTest`'s concern. A scan that starts while an earlier result is still on screen
 * must clear it, so its own end is reported (KI-TBD #41).
 */
@ExperimentalCoroutinesApi
class HomeScanObserverTest {

    private val application: Application = mock()
    private val scans = MutableStateFlow<LibraryScan?>(null)
    private val uiState = MutableStateFlow(HomeUIState())
    private var reloads = 0

    @Before
    fun setUp() {
        whenever(application.getString(R.string.scan_completed)).thenReturn(COMPLETED)
        whenever(application.getString(R.string.scan_failed)).thenReturn(FAILED)
        whenever(application.getString(R.string.scan_failed_folder_unavailable)).thenReturn(UNAVAILABLE)
        whenever(application.getString(R.string.scan_failed_folder_not_read)).thenReturn(NOT_READ)
    }

    private fun TestScope.observe() {
        backgroundScope.observeHomeScan(scans, application, uiState) { reloads++ }
        runCurrent()
    }

    private fun TestScope.publish(scan: LibraryScan) {
        scans.value = scan
        runCurrent()
    }

    @Test
    fun `a running scan's progress is mirrored into Home`() = runTest {
        observe()

        publish(
            LibraryScan(
                status = LibraryScanStatus.RUNNING,
                progress = 40,
                currentComicName = "Watchmen",
                currentFolderName = "DC",
                processedComicsCount = 3,
                totalFiles = 10,
                processedFiles = 4
            )
        )

        val state = uiState.value
        assertThat(state.isScanningFolders).isTrue()
        assertThat(state.scanProgress).isEqualTo(40)
        assertThat(state.currentComicName).isEqualTo("Watchmen")
        assertThat(state.currentFolderName).isEqualTo("DC")
        assertThat(state.processedComicsCount).isEqualTo(3)
        assertThat(state.scanTotalFiles).isEqualTo(10)
        assertThat(state.scanProcessedFiles).isEqualTo(4)
    }

    @Test
    fun `a queued scan shows as scanning before it reports any progress`() = runTest {
        observe()

        publish(LibraryScan(status = LibraryScanStatus.ENQUEUED, progress = 40))

        // Only a running scan's figures are shown: a queued one has not started counting.
        assertThat(uiState.value.isScanningFolders).isTrue()
        assertThat(uiState.value.scanProgress).isEqualTo(0)
    }

    @Test
    fun `a scan that succeeds says so and reloads the lists once`() = runTest {
        observe()

        publish(LibraryScan(status = LibraryScanStatus.SUCCEEDED))
        assertThat(uiState.value.isScanningFolders).isFalse()
        assertThat(uiState.value.scanFinished).isTrue()
        assertThat(uiState.value.scanFailed).isFalse()
        assertThat(uiState.value.scanResultMessage).isEqualTo(COMPLETED)
        assertThat(reloads).isEqualTo(1)

        // WorkManager republishes finished work; the same finished scan must not reload again.
        publish(LibraryScan(status = LibraryScanStatus.SUCCEEDED, processedFiles = 1))
        assertThat(reloads).isEqualTo(1)
    }

    @Test
    fun `a failed scan says what the user can do about it and reloads nothing`() = runTest {
        observe()

        publish(LibraryScan(status = LibraryScanStatus.FAILED, error = LibraryScanError.FOLDER_NOT_READ))

        assertThat(uiState.value.scanFailed).isTrue()
        assertThat(uiState.value.scanResultMessage).isEqualTo(NOT_READ)
        assertThat(reloads).isEqualTo(0)
    }

    @Test
    fun `a failed scan that gave no reason shows the generic message`() = runTest {
        observe()

        publish(LibraryScan(status = LibraryScanStatus.FAILED))

        assertThat(uiState.value.scanResultMessage).isEqualTo(FAILED)
    }

    @Test
    fun `a cancelled scan ends with no message and no reload`() = runTest {
        observe()

        publish(LibraryScan(status = LibraryScanStatus.CANCELLED))

        assertThat(uiState.value.scanFinished).isTrue()
        assertThat(uiState.value.scanResultMessage).isNull()
        assertThat(reloads).isEqualTo(0)
    }

    @Test
    fun `a scan that starts clears the result of the one before it`() = runTest {
        observe()
        publish(LibraryScan(status = LibraryScanStatus.SUCCEEDED))
        assertThat(uiState.value.scanFinished).isTrue()

        publish(LibraryScan(status = LibraryScanStatus.ENQUEUED))

        assertThat(uiState.value.scanFinished).isFalse()
        assertThat(uiState.value.scanResultMessage).isNull()
        assertThat(uiState.value.isScanningFolders).isTrue()
    }

    @Test
    fun `a scan that fails after an earlier one finished shows its own message`() = runTest {
        observe()
        publish(LibraryScan(status = LibraryScanStatus.SUCCEEDED))
        publish(LibraryScan(status = LibraryScanStatus.ENQUEUED))

        publish(LibraryScan(status = LibraryScanStatus.FAILED, error = LibraryScanError.FOLDER_UNAVAILABLE))

        assertThat(uiState.value.scanFinished).isTrue()
        assertThat(uiState.value.scanResultMessage).isEqualTo(UNAVAILABLE)
    }

    @Test
    fun `a scan that succeeds after an earlier one finished reloads the lists again`() = runTest {
        observe()
        publish(LibraryScan(status = LibraryScanStatus.SUCCEEDED))
        publish(LibraryScan(status = LibraryScanStatus.RUNNING, progress = 10))

        publish(LibraryScan(status = LibraryScanStatus.SUCCEEDED))

        assertThat(reloads).isEqualTo(2)
        assertThat(uiState.value.scanResultMessage).isEqualTo(COMPLETED)
    }

    private companion object {
        const val COMPLETED = "Scan completed successfully."
        const val FAILED = "Scan failed."
        const val UNAVAILABLE = "A folder can't be opened."
        const val NOT_READ = "A folder couldn't be read."
    }
}
