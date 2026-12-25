package dev.diegoflassa.comiqueta.core.data.worker

import android.content.Context
import androidx.core.net.toUri
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * The cover files no comic points at. A comic whose file changed gets a new cover, and the old one stays on disk, so
 * a scan ends by deleting what is left over. A hidden comic keeps its cover: it still points at it.
 */
internal class UnusedCovers(private val context: Context, private val comicsDao: ComicsDao) {

    /**
     * Deletes them, except those younger than an hour: a cover is written before its comic is saved, by this scan, by
     * another or by the viewer. A failure is reported and never fails the scan.
     *
     * @return how many files were deleted.
     */
    suspend fun delete(now: Long = System.currentTimeMillis()): Int = try {
        withContext(Dispatchers.IO) {
            val settled = CoverUtils.coverFiles(context).filter { now - it.lastModified() > YOUNG_MILLIS }
            val used = comicsDao.coverPaths().mapTo(HashSet()) { File(it.toUri().path.orEmpty()).name }
            val deleted = settled.filterNot { it.name in used }.count { it.delete() }
            TimberLogger.logI(TAG, "[Comiqueta][UnusedCovers] deleted=$deleted of settled=${settled.size}")
            deleted
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        TimberLogger.logE(TAG, "[Comiqueta][UnusedCovers] could not delete the covers left over: ${e.message}", e)
        0
    }

    private companion object {
        const val TAG = "UnusedCovers"
        val YOUNG_MILLIS = TimeUnit.HOURS.toMillis(1)
    }
}
