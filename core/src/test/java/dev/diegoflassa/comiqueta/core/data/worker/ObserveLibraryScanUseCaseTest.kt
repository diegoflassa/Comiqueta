package dev.diegoflassa.comiqueta.core.data.worker

import androidx.work.Data
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScan
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanError
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.UUID

/**
 * Covers how the scan work WorkManager lists becomes the [LibraryScan] Home shows: which work is picked when several
 * are listed, and which of the worker's progress and output keys land in which field.
 */
class ObserveLibraryScanUseCaseTest {

    private val workManager: WorkManager = mock()
    private val useCase = ObserveLibraryScanUseCase(workManager)

    private suspend fun shownFrom(vararg workInfos: WorkInfo): LibraryScan? {
        whenever(workManager.getWorkInfosByTagFlow(SafFolderScanWorker.TAG)).thenReturn(flowOf(workInfos.toList()))
        return useCase().first()
    }

    @Test
    fun `no scan listed reads as no scan`() = runTest {
        assertThat(shownFrom()).isNull()
    }

    @Test
    fun `a running scan carries the progress the worker reported under its keys`() = runTest {
        val progress = Data.Builder()
            .putInt(SafFolderScanWorker.KEY_PROGRESS, 40)
            .putString(SafFolderScanWorker.KEY_CURRENT_COMIC_NAME, "Watchmen")
            .putInt(SafFolderScanWorker.KEY_PROCESSED_COMICS_COUNT, 3)
            .putInt(SafFolderScanWorker.KEY_TOTAL_FILES_COUNT, 10)
            .putInt(SafFolderScanWorker.KEY_PROCESSED_FILES_COUNT, 4)
            .build()

        assertThat(shownFrom(work(WorkInfo.State.RUNNING, progress = progress))).isEqualTo(
            LibraryScan(
                status = LibraryScanStatus.RUNNING,
                progress = 40,
                currentComicName = "Watchmen",
                processedComicsCount = 3,
                totalFiles = 10,
                processedFiles = 4
            )
        )
    }

    @Test
    fun `a failed scan carries the reason the worker gave`() = runTest {
        fun failedWith(error: String) =
            work(WorkInfo.State.FAILED, output = Data.Builder().putString(SafFolderScanWorker.KEY_ERROR, error).build())

        LibraryScanError.entries.forEach { error ->
            assertThat(shownFrom(failedWith(error.name)))
                .isEqualTo(LibraryScan(status = LibraryScanStatus.FAILED, error = error))
        }
        // WorkManager keeps finished work across an update of the app, which may no longer know the reason
        assertThat(shownFrom(failedWith("GONE"))).isEqualTo(LibraryScan(status = LibraryScanStatus.FAILED))
    }

    @Test
    fun `a scan in progress is shown ahead of a finished one listed before it`() = runTest {
        assertThat(shownFrom(work(WorkInfo.State.SUCCEEDED), work(WorkInfo.State.RUNNING))?.status)
            .isEqualTo(LibraryScanStatus.RUNNING)
        assertThat(shownFrom(work(WorkInfo.State.FAILED), work(WorkInfo.State.ENQUEUED))?.status)
            .isEqualTo(LibraryScanStatus.ENQUEUED)
    }

    @Test
    fun `with nothing in progress the first finished scan listed is shown`() = runTest {
        assertThat(shownFrom(work(WorkInfo.State.CANCELLED), work(WorkInfo.State.SUCCEEDED))?.status)
            .isEqualTo(LibraryScanStatus.CANCELLED)
    }

    @Test
    fun `a scan blocked on other work is never the one shown`() = runTest {
        assertThat(shownFrom(work(WorkInfo.State.BLOCKED))).isNull()
        assertThat(shownFrom(work(WorkInfo.State.BLOCKED), work(WorkInfo.State.SUCCEEDED))?.status)
            .isEqualTo(LibraryScanStatus.SUCCEEDED)
    }

    @Test
    fun `each state WorkManager reports becomes the scan status of the same name`() = runTest {
        val expected = mapOf(
            WorkInfo.State.ENQUEUED to LibraryScanStatus.ENQUEUED,
            WorkInfo.State.RUNNING to LibraryScanStatus.RUNNING,
            WorkInfo.State.SUCCEEDED to LibraryScanStatus.SUCCEEDED,
            WorkInfo.State.FAILED to LibraryScanStatus.FAILED,
            WorkInfo.State.CANCELLED to LibraryScanStatus.CANCELLED,
        )
        for ((state, status) in expected) {
            assertThat(shownFrom(work(state))?.status).isEqualTo(status)
        }
    }

    private fun work(state: WorkInfo.State, output: Data = Data.EMPTY, progress: Data = Data.EMPTY) =
        WorkInfo(UUID.randomUUID(), state, setOf(SafFolderScanWorker.TAG), output, progress)
}
