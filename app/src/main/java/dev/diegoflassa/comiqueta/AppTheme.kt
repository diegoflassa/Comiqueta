package dev.diegoflassa.comiqueta

import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveAppThemeUseCase
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The theme the user chose (Settings > Appearance), for the Activity that draws it. One per process, so an Activity made
 * again has it at once.
 */
@Singleton
class AppTheme @Inject constructor(
    private val observeAppTheme: ObserveAppThemeUseCase,
) {
    private val chosen = MutableStateFlow<AppThemeMode?>(null)

    /** Null until the choice is read for the first time, or given up on. */
    val mode: StateFlow<AppThemeMode?> = chosen.asStateFlow()

    /** Obeys the user's choice, now and on every change, until the caller's scope ends. */
    suspend fun follow() {
        coroutineScope {
            // The start screen stands until there is a theme, so a store that does not answer is not waited for
            val giveUp = launch {
                delay(READ_TIMEOUT_MS)
                if (chosen.value == null) {
                    TimberLogger.logW(TAG, "[Comiqueta][AppTheme] The choice was not read in $READ_TIMEOUT_MS ms: following the phone")
                    chosen.value = AppThemeMode.SYSTEM
                }
            }
            observeAppTheme()
                .catch { ex ->
                    FirebaseCrashlytics.getInstance().recordException(ex)
                    TimberLogger.logE(TAG, "[Comiqueta][AppTheme] The choice could not be read: following the phone", ex)
                    emit(AppThemeMode.SYSTEM)
                }
                .collect { mode ->
                    giveUp.cancel()
                    chosen.value = mode
                    TimberLogger.logI(TAG, "[Comiqueta][AppTheme] theme=$mode")
                }
        }
    }

    private companion object {
        const val TAG = "AppTheme"
        const val READ_TIMEOUT_MS = 1_000L
    }
}
