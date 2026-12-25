package dev.diegoflassa.comiqueta.core.data.worker

import android.content.Context
import android.content.pm.ServiceInfo
import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.test.core.app.ApplicationProvider
import androidx.work.ForegroundInfo
import androidx.work.ForegroundUpdater
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.preferences.InMemoryPreferencesDataStore
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The scan runs in WorkManager's foreground service. From Android 14 the system refuses one with no type, by an
 * exception WorkManager does not catch, so a missing type closes the app as soon as a folder is scanned. The type has
 * to be in both places: declared on the service in the manifest, and handed over with the notification.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SafFolderScanWorkerForegroundTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the manifest declares the type of the service a scan runs in`() {
        val services = shadowOf(context.packageManager).getInternalMutablePackageInfo(context.packageName).services
        val service = checkNotNull(services).single { it.name == "androidx.work.impl.foreground.SystemForegroundService" }

        assertThat(service.foregroundServiceType and DATA_SYNC).isEqualTo(DATA_SYNC)
    }

    @Test
    fun `a scan enters the foreground with that type`() {
        val shown = mutableListOf<ForegroundInfo>()
        val worker = worker { shown += it }

        runTest { worker.doWork() }

        assertThat(shown).isNotEmpty()
        assertThat(shown.map { it.foregroundServiceType }.toSet()).containsExactly(DATA_SYNC)
    }

    @Test
    fun `a scan the system refuses the foreground to is done without it`() {
        var asked = 0
        val worker = worker {
            asked++
            // What Android 12 and later throw for a service started from the background
            error("startForegroundService() not allowed")
        }

        runTest { assertThat(worker.doWork()).isInstanceOf(ListenableWorker.Result.Success::class.java) }

        assertThat(asked).isEqualTo(1)
    }

    private fun worker(onForeground: (ForegroundInfo) -> Unit): SafFolderScanWorker {
        val folders = mock<IComicsFolderRepository> { on { getPersistedPermissions() } doReturn emptyList() }
        return TestListenableWorkerBuilder<SafFolderScanWorker>(context)
            .setForegroundUpdater(
                ForegroundUpdater { _, _, info ->
                    CallbackToFutureAdapter.getFuture {
                        onForeground(info)
                        it.set(null)
                    }
                }
            )
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters
                ): ListenableWorker = SafFolderScanWorker(
                    appContext,
                    workerParameters,
                    mock(),
                    folders,
                    InMemoryPreferencesDataStore(),
                    mock()
                )
            })
            .build()
    }

    private companion object {
        const val DATA_SYNC = ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
    }
}
