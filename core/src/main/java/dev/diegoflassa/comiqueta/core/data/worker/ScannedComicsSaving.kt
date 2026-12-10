package dev.diegoflassa.comiqueta.core.data.worker

import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import kotlinx.coroutines.CancellationException

/**
 * Saves comics the scan found, for [SafFolderScanWorker]. A failed save is reported and the scan goes on with the
 * next file. A cancelled one is rethrown: WorkManager stops a scan by cancelling it, and a swallowed cancellation
 * let the scan run on and report, as a failure, a save that was only stopped.
 *
 * @param what names the save in the log, such as "final batch insert".
 * @return whether the comics were saved.
 */
internal suspend fun ComicsDao.saveScannedComicsOrReport(comics: List<ComicEntity>, what: String): Boolean =
    runCatching { saveScannedComics(comics) }
        .onSuccess {
            TimberLogger.logD(SafFolderScanWorker.TAG, "[Comiqueta][SafFolderScanWorker] $what: ${comics.size} comics saved")
        }
        .onFailure { e ->
            if (e is CancellationException) throw e
            FirebaseCrashlytics.getInstance().recordException(e)
            TimberLogger.logE(SafFolderScanWorker.TAG, "[Comiqueta][SafFolderScanWorker] Error in $what: ${e.message}", e)
        }
        .isSuccess
