package dev.diegoflassa.comiqueta.home.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveComicsShownAsGridUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetComicsShownAsGridUseCase
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Whether the comics under Home's shelves are a list or a grid: the user's last choice, kept for the next start. */
@HiltViewModel
class HomeLayoutViewModel @Inject constructor(
    observeComicsShownAsGridUseCase: ObserveComicsShownAsGridUseCase,
    private val setComicsShownAsGridUseCase: SetComicsShownAsGridUseCase,
) : ViewModel() {

    private val _viewMode = MutableStateFlow(ViewMode.LIST)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    init {
        viewModelScope.launch {
            observeComicsShownAsGridUseCase()
                .catch { error ->
                    FirebaseCrashlytics.getInstance().recordException(error)
                    TimberLogger.logE(TAG, "[Comiqueta][Home] view mode not read", error)
                }
                .collect { asGrid -> _viewMode.value = if (asGrid) ViewMode.GRID else ViewMode.LIST }
        }
    }

    /** Changes the layout at once. A choice that cannot be kept is logged and lasts until the app closes. */
    fun reduce(intent: HomeIntent.ViewModeChanged) {
        _viewMode.value = intent.viewMode
        viewModelScope.launch {
            try {
                setComicsShownAsGridUseCase(intent.viewMode == ViewMode.GRID)
                TimberLogger.logI(TAG, "[Comiqueta][Home] view mode saved mode=${intent.viewMode}")
            } catch (cex: CancellationException) {
                throw cex
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][Home] view mode not saved mode=${intent.viewMode}", ex)
            }
        }
    }

    private companion object {
        const val TAG = "HomeLayoutViewModel"
    }
}
