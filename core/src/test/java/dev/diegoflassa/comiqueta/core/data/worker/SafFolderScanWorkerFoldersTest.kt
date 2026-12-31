package dev.diegoflassa.comiqueta.core.data.worker

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.core.net.toUri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.Data
import androidx.work.ListenableWorker
import androidx.work.ProgressUpdater
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import dev.diegoflassa.comiqueta.core.data.archive.ScannedComic
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.preferences.InMemoryPreferencesDataStore
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * What a scan of several monitored folders leaves in the library and on disk, driven through
 * [SafFolderScanWorker.doWork]: a file in a folder inside another one is one comic, and a cover nothing points at goes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SafFolderScanWorkerFoldersTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var database: ComicDatabase
    private lateinit var dao: ComicsDao
    private lateinit var tree: FakeDocumentTree
    private val reader = mock<ComicDocumentReader> {
        on { readForLibrary(any(), any(), any()) } doReturn ScannedComic(null, null, 12)
    }

    private val outer = folder(COMICS)
    private val inner = folder(MARVEL)

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java).allowMainThreadQueries().build()
        dao = database.comicsDao()
        tree = FakeDocumentTree(AUTHORITY, COMICS).apply {
            addDirectory(COMICS)
            addFile(AKIRA)
            addDirectory(MARVEL)
            addFile(XMEN)
        }
        FakeDocumentTreeProvider.serve(tree)
        Robolectric.setupContentProvider(FakeDocumentTreeProvider::class.java, AUTHORITY)
    }

    @After
    fun tearDown() {
        FakeDocumentTreeProvider.serve(null)
        database.close()
    }

    @Test
    fun `a comic of a folder inside another monitored one is listed once`() = runTest {
        scan(outer, inner)

        assertThat(visible()).containsExactly(document(outer, AKIRA), document(inner, XMEN))
    }

    @Test
    fun `adding the outer folder later keeps the inner one's comics and their progress`() = runTest {
        scan(inner)
        dao.updateReadingProgress(document(inner, XMEN), lastPage = 5, pageCount = 12, read = false)

        scan(inner, outer)

        assertThat(visible()).containsExactly(document(outer, AKIRA), document(inner, XMEN))
        assertThat(dao.getComicByFilePath(document(inner, XMEN))!!.lastPage).isEqualTo(5)
    }

    @Test
    fun `a library that already lists a comic twice loses the second one at the next scan`() = runTest {
        scan(outer)
        assertThat(visible()).containsExactly(document(outer, AKIRA), document(outer, XMEN))

        scan(outer, inner)

        assertThat(visible()).containsExactly(document(outer, AKIRA), document(inner, XMEN))
    }

    @Test
    fun `the outer folder reads the inner one's comics again once that is no longer monitored`() = runTest {
        scan(outer, inner)

        scan(outer)

        assertThat(visible()).containsAtLeast(document(outer, AKIRA), document(outer, XMEN))
    }

    @Test
    fun `a scan deletes the covers no comic points at, and only those`() = runTest {
        scan(outer)
        val used = cover("used", TWO_HOURS)
        val left = cover("left", TWO_HOURS)
        val young = cover("young", 0)
        dao.updateCoverPath(document(outer, AKIRA), used.toUri())
        dao.hideComicsUnder(document(outer, AKIRA).toString())

        scan(outer)

        assertThat(used.exists()).isTrue()
        assertThat(left.exists()).isFalse()
        assertThat(young.exists()).isTrue()
    }

    @Test
    fun `the progress of a comic names the folder that holds it`() = runTest {
        val reported = mutableListOf<Data>()

        scan(outer) { reported += it }

        val folderOfComic = reported.mapNotNull { data ->
            data.getString(SafFolderScanWorker.KEY_CURRENT_COMIC_NAME)
                ?.let { it to data.getString(SafFolderScanWorker.KEY_CURRENT_FOLDER_NAME) }
        }.toMap()
        assertThat(folderOfComic).containsExactly("Akira", "Comics", "X-Men", "Marvel")
    }

    private suspend fun scan(vararg monitored: Uri, onProgress: (Data) -> Unit = {}) {
        val folders = mock<IComicsFolderRepository> {
            on { getPersistedPermissions() } doReturn monitored.map { it.toString() }
        }
        val result = TestListenableWorkerBuilder<SafFolderScanWorker>(context)
            .setWorkerFactory(object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters
                ): ListenableWorker =
                    SafFolderScanWorker(appContext, workerParameters, dao, folders, InMemoryPreferencesDataStore(), reader)
            })
            .setProgressUpdater(
                ProgressUpdater { _, _, data ->
                    CallbackToFutureAdapter.getFuture {
                        onProgress(data)
                        it.set(null)
                    }
                }
            )
            .build()
            .doWork()
        assertThat(result).isInstanceOf(ListenableWorker.Result.Success::class.java)
    }

    private suspend fun visible(): List<Uri> =
        listOf(outer, inner).flatMap { dao.visibleFilePathsUnder("$it/document/") }.map { it.toUri() }

    private fun cover(name: String, age: Long) =
        File(File(context.filesDir, CoverUtils.COVERS_DIR_NAME).apply { mkdirs() }, "cover_$name.jpg").apply {
            writeText(name)
            setLastModified(System.currentTimeMillis() - age)
        }

    private fun folder(id: String): Uri = DocumentsContract.buildTreeDocumentUri(AUTHORITY, id)

    private fun document(folder: Uri, id: String): Uri = DocumentsContract.buildDocumentUriUsingTree(folder, id)

    private companion object {
        const val AUTHORITY = "com.android.externalstorage.documents.test"
        const val COMICS = "primary:Comics"
        const val AKIRA = "$COMICS/Akira.cbz"
        const val MARVEL = "$COMICS/Marvel"
        const val XMEN = "$MARVEL/X-Men.cbz"
        val TWO_HOURS = TimeUnit.HOURS.toMillis(2)
    }
}
