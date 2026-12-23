package dev.diegoflassa.comiqueta.core.data.worker

import android.net.Uri
import androidx.core.net.toUri
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.data.util.FolderDocumentPrefix
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * The scan's reconciliation (KI-08): after [SafFolderScanWorker] has walked a monitored folder, hides the comics of that
 * folder whose files are gone. The rule is built on one fact about `DocumentFile`: it reports a failed query - a card
 * pulled, a provider dead, a document the provider cannot find - as an empty list or `false`, never as an error. So a
 * comic the walk did not see is not, by that alone, a comic that is gone.
 */
internal class MissingComicsHider(private val comicsDao: ComicsDao) {

    /**
     * Hides the comics of [folder] that a scan has just walked and did not find, when their files are really gone.
     * Nothing is hidden unless every witness agrees:
     * - the walk did not see the comic ([seen]);
     * - the comic's own document does not answer ([fileExists]) - a partial listing leaves comics unseen whose files
     *   are fine;
     * - the folder still answers as a directory ([folderAnswers]), asked once, after the files and just before the
     *   write - a card pulled or a provider dead makes every document look gone, and `DocumentFile` reports a failed
     *   query as an empty answer, never as an error.
     *
     * A failure here is reported and hides nothing: it must never fail a scan that saved its comics. A cancellation is
     * rethrown.
     *
     * @param seen the path, as text, of every comic file the walk of [folder] found.
     * @return how many comics were hidden.
     */
    suspend fun hideMissing(
        folder: Uri,
        seen: Set<String>,
        folderAnswers: () -> Boolean,
        fileExists: (Uri) -> Boolean
    ): Int = try {
        val gone = goneFiles(folder, seen, fileExists)
        if (gone.isNotEmpty() && folderStillAnswers(folder, gone.size, folderAnswers)) {
            comicsDao.hideComics(gone)
            TimberLogger.logI(TAG, "[Comiqueta][MissingComics] hidden=${gone.size} folder=${LogRedaction.uri(folder)}")
            gone.size
        } else {
            0
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        TimberLogger.logE(
            TAG,
            "[Comiqueta][MissingComics] could not reconcile folder=${LogRedaction.uri(folder)}: ${e.message}",
            e
        )
        0
    }

    /**
     * The comics the library shows under [folder] that the walk did not see and whose own document does not answer.
     * Each [fileExists] is a binder call, so they run off the caller's thread and stop when the scan is cancelled.
     */
    private suspend fun goneFiles(folder: Uri, seen: Set<String>, fileExists: (Uri) -> Boolean): List<String> {
        val shown = comicsDao.visibleFilePathsUnder(FolderDocumentPrefix.of(folder))
        val unseen = shown.filter { it !in seen }
        val gone = withContext(Dispatchers.IO) {
            unseen.filterNot {
                ensureActive()
                fileExists(it.toUri())
            }
        }
        TimberLogger.logD(
            TAG,
            "[Comiqueta][MissingComics] shown=${shown.size} unseen=${unseen.size} gone=${gone.size} " +
                "folder=${LogRedaction.uri(folder)}"
        )
        return gone
    }

    /** Whether [folder] still answers as a directory, asked now and logged when it does not. */
    private suspend fun folderStillAnswers(folder: Uri, goneCount: Int, folderAnswers: () -> Boolean): Boolean {
        val answers = withContext(Dispatchers.IO) { folderAnswers() }
        if (!answers) {
            TimberLogger.logW(
                TAG,
                "[Comiqueta][MissingComics] folder stopped answering, nothing hidden: unseen files gone=$goneCount " +
                    "folder=${LogRedaction.uri(folder)}"
            )
        }
        return answers
    }

    private companion object {
        const val TAG = "MissingComicsHider"
    }
}
