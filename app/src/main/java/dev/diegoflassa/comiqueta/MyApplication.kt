package dev.diegoflassa.comiqueta

import android.app.Application
import android.os.StrictMode
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import dev.diegoflassa.comiqueta.core.data.archive.ComicCopies
import dev.diegoflassa.comiqueta.core.data.extensions.modoDebugHabilitado
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.data.timber.TimberManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MyApplication : Application(), Configuration.Provider {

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

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
