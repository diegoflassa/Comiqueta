package dev.diegoflassa.comiqueta

import android.app.Application
import android.os.StrictMode
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.memory.MemoryCache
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
class MyApplication : Application(), Configuration.Provider, SingletonImageLoader.Factory {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var comicCopies: ComicCopies

    companion object {
        private val TAG = MyApplication::class.simpleName

        /** Of the memory the app may take: some fifty covers on a phone, four screens of the grid. */
        private const val COVERS_MEMORY_SHARE = 0.1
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

    /**
     * What loads the covers. Left alone, Coil keeps them in a fifth of the memory an app with a large heap may take, for
     * as long as the app runs, and the reader needs that memory for its pages.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .memoryCache { MemoryCache.Builder().maxSizePercent(context, COVERS_MEMORY_SHARE).build() }
        .build()

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
