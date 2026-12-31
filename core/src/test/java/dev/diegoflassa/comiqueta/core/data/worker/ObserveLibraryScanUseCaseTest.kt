package dev.diegoflassa.comiqueta.core.data.worker

import androidx.work.Data
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScan
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanError
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanStatus
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.UUID

/**
 * Covers how the scan work WorkManager lists becomes the [LibraryScan] Home shows: which work is picked when several
 * are listed, and which of the worker's progress and output keys land in which field. A finished scan counts only when
 * it ended while Home was looking: WorkManager lists it again at every start of the app (KI-TBD #67).
 */
class ObserveLibraryScanUseCaseTest {

    private val workManager: WorkManager = mock()
    private val useCase = ObserveLibraryScanUseCase(workManager)

    /** What is shown of scans that began after the app started: the list was empty before them. */
    private suspend fun shownFrom(vararg workInfos: WorkInfo): LibraryScan? {
        listed(emptyList(), workInfos.toList())
        return useCase().last()
    }

    private fun listed(vararg lists: List<WorkInfo>) {
        whenever(workManager.getWorkInfosByTagFlow(SafFolderScanWorker.TAG)).thenReturn(flowOf(*lists))
    }

    private suspend fun statusesShown() = useCase().toList().map { it?.status }

    @Test
    fun `a scan that ended before the app started is not reported again`() = runTest {
        listed(listOf(work(WorkInfo.State.SUCCEEDED), work(WorkInfo.State.FAILED)))

        assertThat(statusesShown()).containsExactly(null)
    }

    @Test
    fun `a scan that ends is reported once, although the old one is listed before it`() = runTest {
        val old = work(WorkInfo.State.SUCCEEDED)
        val running = work(WorkInfo.State.RUNNING)
        val ended = work(WorkInfo.State.FAILED, id = running.id)
        listed(listOf(old), listOf(old, running), listOf(old, ended), listOf(old, ended))

        assertThat(statusesShown())
            .containsExactly(null, LibraryScanStatus.RUNNING, LibraryScanStatus.FAILED).inOrder()
    }

    @Test
    fun `a second scan reports its own end, not the first one's`() = runTest {
        val first = work(WorkInfo.State.RUNNING)
        val firstEnded = work(WorkInfo.State.SUCCEEDED, id = first.id)
        val second = work(WorkInfo.State.RUNNING)
        val secondEnded = work(WorkInfo.State.FAILED, id = second.id)
        listed(listOf(first), listOf(firstEnded), listOf(firstEnded, second), listOf(firstEnded, secondEnded))

        assertThat(statusesShown()).containsExactly(
            LibraryScanStatus.RUNNING,
            LibraryScanStatus.SUCCEEDED,
            LibraryScanStatus.RUNNING,
            LibraryScanStatus.FAILED
        ).inOrder()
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
            .putString(SafFolderScanWorker.KEY_CURRENT_FOLDER_NAME, "DC")
            .putInt(SafFolderScanWorker.KEY_PROCESSED_COMICS_COUNT, 3)
            .putInt(SafFolderScanWorker.KEY_TOTAL_FILES_COUNT, 10)
            .putInt(SafFolderScanWorker.KEY_PROCESSED_FILES_COUNT, 4)
            .build()

        assertThat(shownFrom(work(WorkInfo.State.RUNNING, progress = progress))).isEqualTo(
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

    private fun work(
        state: WorkInfo.State,
        output: Data = Data.EMPTY,
        progress: Data = Data.EMPTY,
        id: UUID = UUID.randomUUID()
    ) = WorkInfo(id, state, setOf(SafFolderScanWorker.TAG), output, progress)
}
