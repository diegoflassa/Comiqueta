package dev.diegoflassa.comiqueta.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveReturnToLastScreenUseCase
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
 * The switch in Settings that says where the app opens after Android closed it in the background. It shows the saved
 * choice, so one that could not be saved goes back by itself.
 */
@HiltViewModel
class AppStartViewModel @Inject constructor(
    observeReturnToLastScreenUseCase: ObserveReturnToLastScreenUseCase,
    private val setReturnToLastScreenUseCase: SetReturnToLastScreenUseCase,
) : ViewModel() {

    /** A choice that cannot be read shows as on, which is what the app makes of it. */
    val returnsToLastScreen: StateFlow<Boolean> = observeReturnToLastScreenUseCase()
        .catch { ex ->
            report("The return choice could not be read", ex)
            emit(true)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = true)

    private val _saveFailed = Channel<Unit>(Channel.BUFFERED)

    /** One element for each choice that could not be saved. */
    val saveFailed: Flow<Unit> = _saveFailed.receiveAsFlow()

    fun setReturnToLastScreen(returns: Boolean) {
        viewModelScope.launch {
            try {
                setReturnToLastScreenUseCase(returns)
                TimberLogger.logI(TAG, "[Comiqueta][Settings] The return choice was saved: returns=$returns")
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                report("The return choice could not be saved", ex)
                _saveFailed.send(Unit)
            }
        }
    }

    private fun report(what: String, ex: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(ex)
        TimberLogger.logE(TAG, "[Comiqueta][Settings] $what", ex)
    }

    private companion object {
        const val TAG = "AppStartViewModel"
    }
}
