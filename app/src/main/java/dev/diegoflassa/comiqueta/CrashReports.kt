package dev.diegoflassa.comiqueta

import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveCrashReportsAllowedUseCase
import kotlinx.coroutines.flow.catch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * What Firebase Crashlytics sends about the app's failures, which happens until the user turns it off in Settings.
 *
 * Crashlytics starts before any of the app's code runs and keeps the last value it was given, so the user's answer
 * already holds for a failure at the next start, before it is read again here.
 */
@Singleton
class CrashReports @Inject constructor(
    private val observeCrashReportsAllowed: ObserveCrashReportsAllowedUseCase,
) {
    /** Obeys the user's choice, now and on every change, until the caller's scope ends. */
    suspend fun follow() {
        observeCrashReportsAllowed()
            .catch { ex ->
                // Nothing is handed over: Crashlytics goes on obeying the last answer that could be read.
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][CrashReports] The user's choice could not be read: left as it was", ex)
            }
            .collect { isAllowed -> obey(isAllowed) }
    }

    private fun obey(isAllowed: Boolean) {
        val crashlytics = FirebaseCrashlytics.getInstance()
        crashlytics.setCrashlyticsCollectionEnabled(isAllowed)
        // Crashlytics keeps writing reports on the device after a no, and a later yes would send them all.
        if (!isAllowed) crashlytics.deleteUnsentReports()
        TimberLogger.logI(TAG, "[Comiqueta][CrashReports] allowed=$isAllowed")
    }

    private companion object {
        const val TAG = "CrashReports"
    }
}
