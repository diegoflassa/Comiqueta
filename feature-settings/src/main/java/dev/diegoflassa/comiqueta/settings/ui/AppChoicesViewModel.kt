package dev.diegoflassa.comiqueta.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveAppThemeUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveReturnToLastScreenUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetAppThemeUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetReturnToLastScreenUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The choices in Settings about the app itself: its theme, and where it opens after Android closed it in the background.
 * It shows what is saved, so a choice that could not be saved goes back by itself.
 */
@HiltViewModel
class AppChoicesViewModel @Inject constructor(
    observeReturnToLastScreenUseCase: ObserveReturnToLastScreenUseCase,
    private val setReturnToLastScreenUseCase: SetReturnToLastScreenUseCase,
    observeAppThemeUseCase: ObserveAppThemeUseCase,
    private val setAppThemeUseCase: SetAppThemeUseCase,
) : ViewModel() {

    /** A choice that cannot be read shows as on, which is what the app makes of it. */
    val returnsToLastScreen: StateFlow<Boolean> = observeReturnToLastScreenUseCase()
        .catch { ex ->
            report("The return choice could not be read", ex)
            emit(true)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = true)

    /** A theme that cannot be read shows as the phone's, which is what the app draws then. */
    val appTheme: StateFlow<AppThemeMode> = observeAppThemeUseCase()
        .catch { ex ->
            report("The theme choice could not be read", ex)
            emit(AppThemeMode.SYSTEM)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = AppThemeMode.SYSTEM)

    private val _saveFailed = Channel<Unit>(Channel.BUFFERED)

    /** One element for each choice that could not be saved. */
    val saveFailed: Flow<Unit> = _saveFailed.receiveAsFlow()

    fun setReturnToLastScreen(returns: Boolean) = save("The return choice", "returns=$returns") {
        setReturnToLastScreenUseCase(returns)
    }

    fun setAppTheme(mode: AppThemeMode) = save("The theme choice", "theme=$mode") {
        setAppThemeUseCase(mode)
    }

    private fun save(choice: String, value: String, write: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                write()
                TimberLogger.logI(TAG, "[Comiqueta][Settings] $choice was saved: $value")
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                report("$choice could not be saved", ex)
                _saveFailed.send(Unit)
            }
        }
    }

    private fun report(what: String, ex: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(ex)
        TimberLogger.logE(TAG, "[Comiqueta][Settings] $what", ex)
    }

    private companion object {
        const val TAG = "AppChoicesViewModel"
    }
}
