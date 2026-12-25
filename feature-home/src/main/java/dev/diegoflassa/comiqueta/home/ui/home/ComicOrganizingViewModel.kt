package dev.diegoflassa.comiqueta.home.ui.home

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.SetComicCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.SetComicFavoriteUseCase
import dev.diegoflassa.comiqueta.core.ui.guard.ActionGuard
import dev.diegoflassa.comiqueta.home.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * What a comic's menu does: the favourite mark and the category. Home's lists follow the library, so what is saved
 * shows by itself, and what could not be saved leaves them as they were and is told.
 */
@HiltViewModel
class ComicOrganizingViewModel @Inject constructor(
    private val setComicFavoriteUseCase: SetComicFavoriteUseCase,
    private val setComicCategoryUseCase: SetComicCategoryUseCase,
) : ViewModel() {

    private val _comicToCategorize = MutableStateFlow<Comic?>(null)

    /** The comic whose category is being chosen, while the dialog is open. */
    val comicToCategorize: StateFlow<Comic?> = _comicToCategorize.asStateFlow()

    private val _failures = Channel<Int>(Channel.BUFFERED)

    /** The message, a string resource, of each change that could not be saved. */
    val failures: Flow<Int> = _failures.receiveAsFlow()

    private val saveGuard = ActionGuard()

    fun reduce(intent: HomeIntent.Organize) {
        when (intent) {
            is HomeIntent.SetFavorite -> save("favourite=${intent.isFavorite}", R.string.home_favorite_not_saved) {
                setComicFavoriteUseCase(intent.comic.filePath, intent.isFavorite)
            }

            is HomeIntent.ChooseCategory -> _comicToCategorize.value = intent.comic

            is HomeIntent.CategoryChosen -> {
                val comic = _comicToCategorize.value ?: return
                _comicToCategorize.value = null
                if (comic.categoryId != intent.categoryId) {
                    save("categoryId=${intent.categoryId}", R.string.home_category_not_saved) {
                        setComicCategoryUseCase(comic.filePath, intent.categoryId)
                    }
                }
            }

            HomeIntent.CategoryChoiceDismissed -> _comicToCategorize.value = null
        }
    }

    private fun save(what: String, @StringRes failure: Int, change: suspend () -> Boolean) {
        if (!saveGuard.claim()) {
            TimberLogger.logI(TAG, "[Comiqueta][Organize] $what blocked, another change is being saved")
            return
        }
        TimberLogger.logI(TAG, "[Comiqueta][Organize] $what claimed")
        viewModelScope.launch {
            try {
                if (!change()) {
                    TimberLogger.logW(TAG, "[Comiqueta][Organize] $what not saved, the comic is not in the library")
                    _failures.send(failure)
                }
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][Organize] $what could not be saved", ex)
                _failures.send(failure)
            } finally {
                saveGuard.release()
                TimberLogger.logI(TAG, "[Comiqueta][Organize] $what released")
            }
        }
    }

    private companion object {
        const val TAG = "ComicOrganizingViewModel"
    }
}
