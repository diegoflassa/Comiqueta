package dev.diegoflassa.comiqueta.core.data.archive

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Where [ComicSource] keeps its local copies. A copy is as large as its comic and is deleted by whoever made it, unless
 * the process dies first, so what an earlier process left goes before this one makes its first.
 */
@Singleton
class ComicCopies @Inject constructor(@param:ApplicationContext private val context: Context) {

    /** The directory, emptied the first time it is asked for. That deletes files, so ask off the main thread. */
    val directory: File by lazy {
        File(context.cacheDir, DIRECTORY_NAME).also { directory ->
            val left = directory.listFiles().orEmpty()
            if (left.isNotEmpty()) {
                val deleted = left.count { it.delete() }
                TimberLogger.logI(TAG, "[Comiqueta][ComicArchive] deleted $deleted of ${left.size} copies an earlier run left")
            }
        }
    }

    companion object {
        const val DIRECTORY_NAME = "comic_copies"
        private const val TAG = "ComicCopies"
    }
}
