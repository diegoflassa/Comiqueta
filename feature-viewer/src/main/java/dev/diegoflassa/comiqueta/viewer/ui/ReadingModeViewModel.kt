package dev.diegoflassa.comiqueta.viewer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Saves the reading mode chosen in the reader's menu, the one Settings shows. The pages follow what is saved
 * ([ViewerViewModel] observes it), so a mode that could not be saved leaves them as they were, and is told.
 */
@HiltViewModel
class ReadingModeViewModel @Inject constructor(
    private val updateViewerPreferenceUseCase: UpdateViewerPreferenceUseCase,
) : ViewModel() {

    private val _saveFailed = Channel<Unit>(Channel.BUFFERED)

    /** One element for each mode that could not be saved. */
    val saveFailed: Flow<Unit> = _saveFailed.receiveAsFlow()

    fun choose(mode: ReadingMode) {
        viewModelScope.launch {
            try {
                updateViewerPreferenceUseCase(ViewerPreferenceUpdate.Reading(mode))
                TimberLogger.logI(TAG, "[Comiqueta][Viewer] Reading mode saved from the reader: $mode")
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][Viewer] Reading mode $mode could not be saved", ex)
                _saveFailed.send(Unit)
            }
        }
    }

    private companion object {
        const val TAG = "ReadingModeViewModel"
    }
}
