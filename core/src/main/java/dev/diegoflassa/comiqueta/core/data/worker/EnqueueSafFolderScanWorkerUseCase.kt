package dev.diegoflassa.comiqueta.core.data.worker

import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import java.util.UUID
import javax.inject.Inject

/**
 * Schedules [SafFolderScanWorker] through WorkManager. The domain asks for a scan through
 * [IEnqueueSafFolderScanWorkerUseCase]; how a scan is scheduled is this data class's business, so no WorkManager type
 * reaches `core/domain`.
 */
class EnqueueSafFolderScanWorkerUseCase @Inject constructor(
    private val workManager: WorkManager
) : IEnqueueSafFolderScanWorkerUseCase {
    override operator fun invoke(uriString: String?): UUID {
        val inputDataBuilder = Data.Builder()
        uriString?.let {
            inputDataBuilder.putString(SafFolderScanWorker.KEY_FOLDER_URI, it)
        }
        val inputData = inputDataBuilder.build()

        val scanWorkRequest = OneTimeWorkRequestBuilder<SafFolderScanWorker>()
            .setInputData(inputData)
            .addTag(SafFolderScanWorker.TAG)
            .build()

        // Using a unique work name strategy:
        // - For a specific URI, the name includes a hash of the URI to allow specific scans to be replaced.
        // - For a general scan (uriString is null), a constant name is used.
        val uniqueWorkName = if (uriString != null) {
            "${SafFolderScanWorker.TAG}_${uriString.hashCode()}"
        } else {
            SafFolderScanWorker.TAG
        }

        TimberLogger.logI(
            SafFolderScanWorker.TAG,
            "[Comiqueta][EnqueueSafFolderScanWorker] Enqueuing unique work: $uniqueWorkName for request: ${scanWorkRequest.id}"
        )

        workManager.enqueueUniqueWork(
            uniqueWorkName,
            ExistingWorkPolicy.REPLACE,
            scanWorkRequest
        )
        return scanWorkRequest.id
    }
}
