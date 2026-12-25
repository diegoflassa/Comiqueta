package dev.diegoflassa.comiqueta

import android.app.Application
import android.os.StrictMode
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.microsoft.clarity.Clarity
import com.microsoft.clarity.Clarity.getCurrentSessionUrl
import com.microsoft.clarity.ClarityConfig
import dagger.hilt.android.HiltAndroidApp
import dev.diegoflassa.comiqueta.core.data.archive.ComicCopies
import dev.diegoflassa.comiqueta.core.data.config.Config
import dev.diegoflassa.comiqueta.core.data.extensions.modoDebugHabilitado
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.data.timber.TimberManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var config: Config

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var comicCopies: ComicCopies

    companion object {
        private val TAG = MyApplication::class.simpleName
    }

    override fun onCreate() {
        super.onCreate()
        habilitarStrictMode()
        FirebaseApp.initializeApp(this)
        TimberManager.inicializar(this)
        TimberLogger.logI(TAG, "[Comiqueta][MyApplication] onCreate")
        // After the Timber tree is planted: what it logs before that is dropped.
        inicializarClarity()

        // Initialize WorkManager
        val hiltWorkManagerConfiguration = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
        WorkManager.initialize(this, hiltWorkManagerConfiguration)

        // Asking for the directory deletes the copies a killed run left there, which is disk work.
        CoroutineScope(Dispatchers.IO).launch { comicCopies.directory }
    }

    private fun habilitarStrictMode() {
        if (modoDebugHabilitado()) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build()
            )
            StrictMode.setVmPolicy(
                StrictMode.VmPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build()
            )
        }
    }

    private fun inicializarClarity() {
        if (config.clarityId.isNotEmpty()) {
            val clarityConfig = ClarityConfig(config.clarityId)
            Clarity.initialize(applicationContext, clarityConfig)
            Clarity.setOnSessionStartedCallback { session ->
                associateClarityWithCrashlytics()
            }
            TimberLogger.logI(TAG, "[Comiqueta][MyApplication] Microsoft Clarity initialized")
        }
    }

    private fun associateClarityWithCrashlytics() {
        try {
            val claritySessionUrl: String? = getCurrentSessionUrl()

            if (!claritySessionUrl.isNullOrEmpty()) {
                FirebaseCrashlytics.getInstance().setCustomKey("clarity_session_url", claritySessionUrl)
                // The crash reports keep the address whole; the log does not, since it names the user's session.
                TimberLogger.logI(
                    TAG,
                    "[Comiqueta][MyApplication] Clarity Session URL logged to Crashlytics: " +
                        LogRedaction.uri(claritySessionUrl.toUri())
                )
            } else {
                TimberLogger.logW(TAG, "[Comiqueta][MyApplication] Clarity Session URL was null or empty after initialization. Not logging to Crashlytics.")
            }
        } catch (ex: Exception) {
            TimberLogger.logE(TAG, "[Comiqueta][MyApplication] Error during Clarity initialization or logging Session URL to Crashlytics", ex)
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
