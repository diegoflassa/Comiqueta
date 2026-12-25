package dev.diegoflassa.comiqueta.core.data.worker

import android.content.Context
import android.util.Log
import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import dev.diegoflassa.comiqueta.core.data.archive.ScannedComic
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.preferences.InMemoryPreferencesDataStore
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanError
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.spy
import org.mockito.kotlin.whenever
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import timber.log.Timber

/**
 * What a scan does to a comic whose file is gone (KI-08), driven through [SafFolderScanWorker.doWork] more than once on
 * the same database: this is the pin on the worker's wiring. A walk that forgot to record the comics it found would
 * hide the whole library on the next scan, and only a test that runs the worker sees it.
 *
 * The folder is a [FakeDocumentTree] behind a content provider, read by the real `DocumentFile`, so the library's
 * habit of reporting a failed query as an empty answer is in the loop - and the reconciliation's checks run on
 * `Dispatchers.IO`, where a static mock of `DocumentFile` would not reach. The reader of cover and ComicInfo.xml is a
 * mock, since no comic here holds a real archive. The SDK is pinned one below `compileSdk` because Robolectric ships no
 * runtime for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SafFolderScanWorkerHidesGoneComicsTest {

    private lateinit var context: Context
    private lateinit var database: ComicDatabase
    private lateinit var dao: ComicsDao
    private lateinit var tree: FakeDocumentTree
    private lateinit var firebase: MockedStatic<FirebaseCrashlytics>
    private val reader: ComicDocumentReader = mock()

    /** What a release would log: redaction is on by default, and its tree drops everything below info. */
    private val logged = mutableListOf<String>()
    private val treeOfLogs = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            if (priority >= Log.INFO) logged += message
        }
    }

    /** Runs once the reader has read a comic: a test changes the provider in the middle of a walk with it. */
    private var afterRead: () -> Unit = {}

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.comicsDao()
        tree = FakeDocumentTree(AUTHORITY, ROOT).apply {
            addDirectory(ROOT)
            addFile(AKIRA)
            addFile(BATMAN)
            addDirectory(SUB)
            addFile(SAGA)
        }
        Timber.plant(treeOfLogs)
        FakeDocumentTreeProvider.serve(tree)
        Robolectric.setupContentProvider(FakeDocumentTreeProvider::class.java, AUTHORITY)
        whenever(reader.readForLibrary(any(), any(), any())).doAnswer {
            afterRead()
            ScannedComic(null, null, PAGES)
        }
        // The failure paths report to Crashlytics, and a JVM test has no Firebase app.
        firebase = Mockito.mockStatic(FirebaseCrashlytics::class.java)
        firebase.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
    }

    @After
    fun tearDown() {
        Timber.uproot(treeOfLogs)
        firebase.close()
        FakeDocumentTreeProvider.serve(null)
        database.close()
    }

    @Test
    fun `a comic whose file was deleted leaves the library at the next scan, keeping its progress, and comes back`() =
        runTest {
            assertThat(scan()).isInstanceOf(ListenableWorker.Result.Success::class.java)
            assertThat(listedTitles()).containsExactly("Akira", "Batman", "Saga")
            val saga = tree.documentUri(SAGA)
            dao.updateReadingProgress(saga, lastPage = 9, pageCount = PAGES, read = false)
            database.openHelper.writableDatabase
                .execSQL("UPDATE comics SET is_favorite = 1 WHERE file_path = ?", arrayOf(saga.toString()))

            tree.remove(SAGA)
            scan()

            assertThat(listedTitles()).containsExactly("Akira", "Batman")
            val hidden = dao.getComicByFilePath(saga)!!
            assertThat(hidden.isHidden).isTrue()
            assertThat(hidden.lastPage).isEqualTo(9)
            assertThat(hidden.isFavorite).isTrue()

            tree.addFile(SAGA)
            scan()

            assertThat(listedTitles()).containsExactly("Akira", "Batman", "Saga")
            val back = dao.getComicByFilePath(saga)!!
            assertThat(back.isHidden).isFalse()
            assertThat(back.lastPage).isEqualTo(9)
            assertThat(back.isFavorite).isTrue()
        }

    @Test
    fun `a scan that sees every comic hides none, whatever a direct query says`() = runTest {
        scan()
        // Every comic still lists and answers, but a bare existence check on it fails: only the walk's own record of
        // what it found, subfolder included, keeps them. A walk that recorded nothing would hide all three.
        tree.failingExistence += listOf(AKIRA, BATMAN, SAGA)

        scan()

        assertThat(listedTitles()).containsExactly("Akira", "Batman", "Saga")
    }

    @Test
    fun `a folder that stops answering after the walk hides nothing`() = runTest {
        scan()
        tree.unlisted += listOf(BATMAN, SUB)
        afterRead = { tree.answering = false }

        val result = scan()

        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
        assertThat(listedTitles()).containsExactly("Akira", "Batman", "Saga")
    }

    @Test
    fun `a folder that does not answer when the scan starts changes nothing`() = runTest {
        scan()
        tree.answering = false

        val result = scan()

        assertThat(result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        assertThat((result as ListenableWorker.Result.Failure).outputData.getString(SafFolderScanWorker.KEY_ERROR))
            .isEqualTo(LibraryScanError.FOLDER_UNAVAILABLE.name)
        assertThat(listedTitles()).containsExactly("Akira", "Batman", "Saga")
    }

    @Test
    fun `a comic the walk missed but whose file answers is kept, and the one that does not is hidden`() = runTest {
        scan()
        tree.unlisted += BATMAN
        tree.remove(SAGA)

        scan()

        assertThat(listedTitles()).containsExactly("Akira", "Batman")
        assertThat(dao.getComicByFilePath(tree.documentUri(SAGA))!!.isHidden).isTrue()
    }

    @Test
    fun `a walk that fails changes nothing`() = runTest {
        scan()
        tree.remove(SAGA)
        val failing = spy(dao)
        doThrow(IllegalStateException("database gone")).whenever(failing).getComicByFilePath(any())

        val result = scan(failing)

        assertThat(result).isInstanceOf(ListenableWorker.Result.Failure::class.java)
        assertThat(listedTitles()).containsExactly("Akira", "Batman", "Saga")
    }

    @Test
    fun `a release logs no folder address, whether the scan succeeds or fails`() = runTest {
        scan()
        tree.answering = false
        scan()

        assertThat(logged.filter { "Scan completed" in it || "Scan failed" in it }).hasSize(2)
        assertThat(logged.filter { tree.treeUri.toString() in it }).isEmpty()
    }

    private suspend fun scan(comics: ComicsDao = dao): ListenableWorker.Result =
        TestListenableWorkerBuilder<SafFolderScanWorker>(context)
            .setInputData(workDataOf(SafFolderScanWorker.KEY_FOLDER_URI to tree.treeUri.toString()))
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters
                ): ListenableWorker = SafFolderScanWorker(
                    appContext,
                    workerParameters,
                    comics,
                    NoFolders,
                    InMemoryPreferencesDataStore(),
                    reader
                )
            })
            .build()
            .doWork()

    /** The titles the library page lists, after checking that its count is of as many. */
    private suspend fun listedTitles(): List<String?> {
        val page = dao.getComicsPagingSource(null, null, null, null, null)
            .load(PagingSource.LoadParams.Refresh(key = null, loadSize = 50, placeholdersEnabled = false))
        val titles = (page as PagingSource.LoadResult.Page).data.map { it.title }
        assertThat(dao.getComicsCountByCriteriaFlow(null, null, null, null, null).first()).isEqualTo(titles.size)
        return titles
    }

    private object NoFolders : IComicsFolderRepository {
        override fun getPersistedPermissionsFlow(): StateFlow<List<String>> = MutableStateFlow(emptyList())
        override fun getPersistedPermissions(): List<String> = emptyList()
        override fun isInsideMonitoredFolder(folderUri: String): Boolean = false
        override fun takePersistablePermission(folderUri: String): Boolean = false
        override fun releasePersistablePermission(folderUri: String): Boolean = false
    }

    private companion object {
        const val AUTHORITY = "com.android.externalstorage.documents.test"
        const val ROOT = "primary:Comics"
        const val AKIRA = "$ROOT/Akira.cbz"
        const val BATMAN = "$ROOT/Batman.cbz"
        const val SUB = "$ROOT/Sub"
        const val SAGA = "$SUB/Saga.cbz"
        const val PAGES = 12
    }
}
