package dev.diegoflassa.comiqueta.viewer.ui

import android.net.Uri
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.SetComicReadingDirectionUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.cancellation.CancellationException

/**
 * Saves the direction chosen for a comic in the reader's menu, and only then has its pages follow, as with the reading
 * mode. Saves run one after another, so the last choice is the one that stays.
 *
 * @param openComic the comic open now, if any.
 * @param onSaved the open comic is read this way from now on.
 * @param onNotSaved the reader is to be told that the choice was not kept.
 */
internal class ComicDirectionSaver(
    private val scope: CoroutineScope,
    private val setComicReadingDirection: SetComicReadingDirectionUseCase,
    private val openComic: () -> Uri?,
    private val onSaved: (ReadingDirection) -> Unit,
    private val onNotSaved: suspend () -> Unit,
) {
    private val oneAtATime = Mutex()

    fun choose(direction: ReadingDirection) {
        val comic = openComic() ?: return
        scope.launch {
            oneAtATime.withLock {
                when {
                    !save(comic, direction) -> onNotSaved()
                    comic == openComic() -> onSaved(direction)
                    else -> TimberLogger.logI(TAG, "[Comiqueta][Viewer] Direction saved for a comic no longer open")
                }
            }
        }
    }

    private suspend fun save(comic: Uri, direction: ReadingDirection): Boolean = try {
        setComicReadingDirection(comic.toString(), direction).also { isSaved ->
            if (!isSaved) {
                TimberLogger.logW(
                    TAG,
                    "[Comiqueta][Viewer] Direction not saved, comic not in the library: uri=${LogRedaction.uri(comic)}"
                )
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        TimberLogger.logE(TAG, "[Comiqueta][Viewer] Failed to save the direction: uri=${LogRedaction.uri(comic)}", e)
        false
    }

    private companion object {
        const val TAG = "ComicDirectionSaver"
    }
}
