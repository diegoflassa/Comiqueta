package dev.diegoflassa.comiqueta.core.data.worker

import androidx.work.WorkInfo
import androidx.work.WorkManager
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScan
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanError
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanStatus
import dev.diegoflassa.comiqueta.core.domain.usecase.IObserveLibraryScanUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Reads the library scan out of WorkManager: the [SafFolderScanWorker] work tagged [SafFolderScanWorker.TAG], with
 * the progress and the error it reports under its keys. Those keys and WorkManager's states stay here, so
 * Home reads a [LibraryScan] and nothing of WorkManager.
 */
class ObserveLibraryScanUseCase @Inject constructor(
    private val workManager: WorkManager
) : IObserveLibraryScanUseCase {

    override operator fun invoke(): Flow<LibraryScan?> =
        workManager.getWorkInfosByTagFlow(SafFolderScanWorker.TAG).map { workInfos ->
            val scans = workInfos.mapNotNull { it.toLibraryScan() }
            scans.firstOrNull { it.status.isInProgress } ?: scans.firstOrNull { it.status.isFinished }
        }

    /** `null` for work blocked on other work: Home shows a scan waiting, running or finished, never a blocked one. */
    private fun WorkInfo.toLibraryScan(): LibraryScan? = LibraryScan(
        status = when (state) {
            WorkInfo.State.ENQUEUED -> LibraryScanStatus.ENQUEUED
            WorkInfo.State.RUNNING -> LibraryScanStatus.RUNNING
            WorkInfo.State.SUCCEEDED -> LibraryScanStatus.SUCCEEDED
            WorkInfo.State.FAILED -> LibraryScanStatus.FAILED
            WorkInfo.State.CANCELLED -> LibraryScanStatus.CANCELLED
            WorkInfo.State.BLOCKED -> return null
        },
        progress = progress.getInt(SafFolderScanWorker.KEY_PROGRESS, 0),
        currentComicName = progress.getString(SafFolderScanWorker.KEY_CURRENT_COMIC_NAME),
        processedComicsCount = progress.getInt(SafFolderScanWorker.KEY_PROCESSED_COMICS_COUNT, 0),
        totalFiles = progress.getInt(SafFolderScanWorker.KEY_TOTAL_FILES_COUNT, 0),
        processedFiles = progress.getInt(SafFolderScanWorker.KEY_PROCESSED_FILES_COUNT, 0),
        error = outputData.getString(SafFolderScanWorker.KEY_ERROR)
            ?.let { name -> LibraryScanError.entries.firstOrNull { it.name == name } },
    )
}
