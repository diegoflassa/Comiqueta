package dev.diegoflassa.comiqueta

import android.os.Bundle
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveReturnToLastScreenUseCase
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.navigation.toBackStack
import dev.diegoflassa.comiqueta.core.navigation.toSavedState
import kotlinx.coroutines.flow.catch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Where the app was when Android closed it in the background, kept in the Activity's saved state while the user wants
 * to return there (Settings > App Start). With the setting off nothing is saved, so the app starts on Home.
 *
 * Android drops the saved state when the user closes the app themselves, by swiping it away or restarting the phone:
 * such a start is on Home either way.
 */
@Singleton
class LastScreen @Inject constructor(
    private val observeReturnToLastScreen: ObserveReturnToLastScreenUseCase,
) {
    /** On until the user's choice is read, which is also what they get before choosing. */
    @Volatile
    private var isOn = true

    /** Obeys the user's choice, now and on every change, until the caller's scope ends. */
    suspend fun follow() {
        observeReturnToLastScreen()
            .catch { ex ->
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][LastScreen] The user's choice could not be read: returning", ex)
                emit(true)
            }
            .collect { returns ->
                isOn = returns
                TimberLogger.logI(TAG, "[Comiqueta][LastScreen] returns=$returns")
            }
    }

    fun save(outState: Bundle, backStack: List<Screen>) {
        if (isOn) outState.putBundle(BACK_STACK, backStack.toSavedState())
    }

    /** The screens to go back to, or null to start on Home. */
    fun restore(savedState: Bundle?): List<Screen>? {
        val saved = savedState?.getBundle(BACK_STACK) ?: return null
        return try {
            saved.toBackStack().also { screens ->
                TimberLogger.logI(TAG, "[Comiqueta][LastScreen] going back to ${screens.lastOrNull()?.javaClass?.simpleName}")
            }
        } catch (ex: Exception) {
            // An update may have dropped a screen: Home is always there
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(TAG, "[Comiqueta][LastScreen] The saved screens could not be read: starting on Home", ex)
            null
        }
    }

    private companion object {
        const val TAG = "LastScreen"
        const val BACK_STACK = "dev.diegoflassa.comiqueta.BACK_STACK"
    }
}
