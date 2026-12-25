package dev.diegoflassa.comiqueta.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetSessionRecordingAllowedUseCase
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
 * The switch in Settings by which the user lets the app's screens be recorded. It shows the saved answer, so one that
 * could not be saved goes back by itself.
 */
@HiltViewModel
class SessionRecordingViewModel @Inject constructor(
    observeSessionRecordingAllowedUseCase: ObserveSessionRecordingAllowedUseCase,
    private val setSessionRecordingAllowedUseCase: SetSessionRecordingAllowedUseCase,
) : ViewModel() {

    val isAllowed: StateFlow<Boolean> = observeSessionRecordingAllowedUseCase()
        .catch { ex ->
            report("The recording answer could not be read", ex)
            emit(false)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = false)

    private val _saveFailed = Channel<Unit>(Channel.BUFFERED)

    /** One element for each answer that could not be saved. */
    val saveFailed: Flow<Unit> = _saveFailed.receiveAsFlow()

    fun setAllowed(allowed: Boolean) {
        viewModelScope.launch {
            try {
                setSessionRecordingAllowedUseCase(allowed)
                TimberLogger.logI(TAG, "[Comiqueta][Settings] Session recording allowed=$allowed")
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                report("The recording answer could not be saved", ex)
                _saveFailed.send(Unit)
            }
        }
    }

    private fun report(what: String, ex: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(ex)
        TimberLogger.logE(TAG, "[Comiqueta][Settings] $what", ex)
    }

    private companion object {
        const val TAG = "SessionRecordingViewModel"
    }
}
