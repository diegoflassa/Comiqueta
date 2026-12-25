package dev.diegoflassa.comiqueta

import android.app.Activity
import androidx.core.net.toUri
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.microsoft.clarity.Clarity
import com.microsoft.clarity.ClarityConfig
import dev.diegoflassa.comiqueta.core.data.config.Config
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import kotlinx.coroutines.flow.catch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Microsoft Clarity's recording of the app's screens, which happens only while the user allows it in Settings. Until
 * they do, Clarity is never called: not started and then paused, but not started.
 *
 * Clarity starts once per process and has no stop, so a user who changes their mind pauses it, and the next process
 * does not start it.
 */
@Singleton
class SessionRecording @Inject constructor(
    private val config: Config,
    private val observeSessionRecordingAllowed: ObserveSessionRecordingAllowedUseCase,
) {
    private var hasStarted = false

    /** Obeys the user's choice, now and on every change, until the caller's scope ends. Call it on the main thread. */
    suspend fun follow(activity: Activity) {
        if (config.clarityId.isEmpty()) return
        observeSessionRecordingAllowed()
            .catch { ex ->
                // A choice that cannot be read is not a yes.
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][SessionRecording] The user's choice could not be read: not recording", ex)
                emit(false)
            }
            .collect { isAllowed -> obey(isAllowed, activity) }
    }

    private fun obey(isAllowed: Boolean, activity: Activity) {
        when {
            isAllowed && !hasStarted -> start(activity)
            isAllowed -> Clarity.resume()
            hasStarted -> Clarity.pause()
        }
        TimberLogger.logI(TAG, "[Comiqueta][SessionRecording] allowed=$isAllowed started=$hasStarted")
    }

    /** Clarity is given the Activity, not the application: a screen is already open when the user says yes. */
    private fun start(activity: Activity) {
        hasStarted = true
        Clarity.initialize(activity, ClarityConfig(config.clarityId))
        Clarity.setOnSessionStartedCallback { tieToCrashReports() }
    }

    private fun tieToCrashReports() {
        try {
            val sessionUrl: String? = Clarity.getCurrentSessionUrl()
            if (sessionUrl.isNullOrEmpty()) {
                TimberLogger.logW(TAG, "[Comiqueta][SessionRecording] The session has no address: crash reports go without it")
                return
            }
            FirebaseCrashlytics.getInstance().setCustomKey("clarity_session_url", sessionUrl)
            // The crash reports keep the address whole; the log does not, since it names the user's session.
            TimberLogger.logI(
                TAG,
                "[Comiqueta][SessionRecording] Session address kept with the crash reports: " +
                    LogRedaction.uri(sessionUrl.toUri())
            )
        } catch (ex: Exception) {
            TimberLogger.logE(TAG, "[Comiqueta][SessionRecording] The session's address could not be kept", ex)
        }
    }

    private companion object {
        const val TAG = "SessionRecording"
    }
}
