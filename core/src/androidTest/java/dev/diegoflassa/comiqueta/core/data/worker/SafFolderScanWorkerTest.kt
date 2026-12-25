package dev.diegoflassa.comiqueta.core.data.worker

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.archive.ComicCopies
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanError
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * The scan worker started on a folder URI that is not a SAF tree. A real tree needs the user to grant it through
 * the system picker, so this pins the guard instead: the scan fails and says why, and nothing crashes.
 *
 * The URI reaches two places at once: the scan loop, which has always caught it, and the parallel counting task,
 * which read the folder's display name with no guard. The counting task's exception failed the whole scope, so the
 * worker threw instead of returning its message, and a bad URI cancelled the scan of every other folder with it.
 *
 * WorkManager's default factory can only call a `(Context, WorkerParameters)` constructor, and the worker is
 * built by Hilt, so the test hands the builder a factory that passes the real collaborators.
 */
@RunWith(AndroidJUnit4::class)
class SafFolderScanWorkerTest {

    private lateinit var context: Context
    private lateinit var database: ComicDatabase
    private lateinit var dataStoreFile: File

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        startFirebaseLikeTheApp(context)
        database = Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java).build()
        dataStoreFile = File(context.cacheDir, "scan_worker_test_${System.nanoTime()}.preferences_pb")
    }

    @After
    fun tearDown() {
        database.close()
        dataStoreFile.delete()
    }

    @Test
    fun aFolderUriThatIsNotATreeFailsTheScanWithItsReason() = runTest {
        val worker = TestListenableWorkerBuilder<SafFolderScanWorker>(context)
            .setInputData(workDataOf(SafFolderScanWorker.KEY_FOLDER_URI to "content://fake/uri"))
            .setWorkerFactory(factory())
            .build()

        val result = worker.doWork()

        assertTrue("expected a failure, got $result", result is ListenableWorker.Result.Failure)
        assertEquals(
            LibraryScanError.FOLDER_UNAVAILABLE.name,
            (result as ListenableWorker.Result.Failure).outputData.getString(SafFolderScanWorker.KEY_ERROR)
        )
    }

    private fun factory() = object : WorkerFactory() {
        override fun createWorker(
            appContext: Context,
            workerClassName: String,
            workerParameters: WorkerParameters
        ): ListenableWorker = SafFolderScanWorker(
            appContext,
            workerParameters,
            database.comicsDao(),
            NoFolders,
            PreferenceDataStoreFactory.create { dataStoreFile },
            ComicDocumentReader(appContext, ComicCopies(appContext))
        )
    }

    /**
     * The app's process has Firebase, started from its google-services resources, and the worker reports every
     * handled error to Crashlytics before it returns its message. This test process has neither, so without a
     * Firebase app the report itself throws and hides what the worker would have done. The options name no real
     * project, and collection is switched off, so nothing leaves the device.
     */
    private fun startFirebaseLikeTheApp(context: Context) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("1:000000000000:android:0000000000000000")
                    .setApiKey("instrumented-test-no-key")
                    .setProjectId("comiqueta-instrumented-test")
                    .build()
            )
        }
        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = false
    }

    private object NoFolders : IComicsFolderRepository {
        override fun getPersistedPermissionsFlow(): StateFlow<List<String>> = MutableStateFlow(emptyList())
        override fun getPersistedPermissions(): List<String> = emptyList()
        override fun isInsideMonitoredFolder(folderUri: String): Boolean = false
        override fun takePersistablePermission(folderUri: String): Boolean = false
        override fun releasePersistablePermission(folderUri: String): Boolean = false
    }
}
