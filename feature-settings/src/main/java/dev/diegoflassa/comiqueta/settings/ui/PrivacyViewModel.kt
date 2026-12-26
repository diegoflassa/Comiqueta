package dev.diegoflassa.comiqueta.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveCrashReportsAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveUsageDataAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetCrashReportsAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetUsageDataAllowedUseCase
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
 * The switches in Settings by which the user lets the app send data: reports of its failures, how it is used, and
 * recordings of its screens. Each shows the saved answer, so one that could not be saved goes back by itself.
 */
@HiltViewModel
class PrivacyViewModel @Inject constructor(
    observeUsageDataAllowedUseCase: ObserveUsageDataAllowedUseCase,
    private val setUsageDataAllowedUseCase: SetUsageDataAllowedUseCase,
    observeSessionRecordingAllowedUseCase: ObserveSessionRecordingAllowedUseCase,
    private val setSessionRecordingAllowedUseCase: SetSessionRecordingAllowedUseCase,
    observeCrashReportsAllowedUseCase: ObserveCrashReportsAllowedUseCase,
    private val setCrashReportsAllowedUseCase: SetCrashReportsAllowedUseCase,
) : ViewModel() {

    val isUsageDataAllowed: StateFlow<Boolean> = observeUsageDataAllowedUseCase().asAnswer(USAGE_DATA)

    val isRecordingAllowed: StateFlow<Boolean> = observeSessionRecordingAllowedUseCase().asAnswer(RECORDING)

    val areCrashReportsAllowed: StateFlow<Boolean> =
        observeCrashReportsAllowedUseCase().asAnswer(CRASH_REPORTS, unanswered = true)

    private val _saveFailed = Channel<Unit>(Channel.BUFFERED)

    /** One element for each answer that could not be saved. */
    val saveFailed: Flow<Unit> = _saveFailed.receiveAsFlow()

    fun setUsageDataAllowed(allowed: Boolean) = save(USAGE_DATA, allowed) { setUsageDataAllowedUseCase(allowed) }

    fun setRecordingAllowed(allowed: Boolean) = save(RECORDING, allowed) { setSessionRecordingAllowedUseCase(allowed) }

    fun setCrashReportsAllowed(allowed: Boolean) = save(CRASH_REPORTS, allowed) { setCrashReportsAllowedUseCase(allowed) }

    /** An answer that cannot be read shows as one never given, [unanswered]. */
    private fun Flow<Boolean>.asAnswer(name: String, unanswered: Boolean = false): StateFlow<Boolean> = this
        .catch { ex ->
            report("The $name answer could not be read", ex)
            emit(unanswered)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = unanswered)

    private fun save(name: String, allowed: Boolean, write: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                write()
                TimberLogger.logI(TAG, "[Comiqueta][Settings] The $name answer was saved: allowed=$allowed")
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                report("The $name answer could not be saved", ex)
                _saveFailed.send(Unit)
            }
        }
    }

    private fun report(what: String, ex: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(ex)
        TimberLogger.logE(TAG, "[Comiqueta][Settings] $what", ex)
    }

    private companion object {
        const val TAG = "PrivacyViewModel"
        const val USAGE_DATA = "usage data"
        const val RECORDING = "recording"
        const val CRASH_REPORTS = "crash reports"
    }
}
