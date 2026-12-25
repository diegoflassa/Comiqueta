package dev.diegoflassa.comiqueta.core.domain.usecase.folder

import android.content.Context
import android.net.Uri
import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.preferences.InMemoryPreferencesDataStore
import dev.diegoflassa.comiqueta.core.data.repository.ComicsRepository
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Removing a monitored folder takes its comics out of the library without taking what the user read with them (KI-08):
 * the access is released first, the folder's comics are hidden only when the release succeeded, and a scan that sees
 * the files again shows them with their progress.
 *
 * Runs the real [RemoveMonitoredFolderUseCase] and [ComicsRepository] on Room on Robolectric's SQLite, FTS4 included,
 * with comics at the addresses the system picker gives; only the folder repository, which holds the permissions, is a
 * fake. The SDK is pinned one below `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RemoveMonitoredFolderHidesComicsTest {

    private lateinit var database: ComicDatabase
    private lateinit var dao: ComicsDao
    private val folders = FakeFolders()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.comicsDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `removing a folder takes its comics out of the library and keeps what the user read`() = runTest {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        val akira = comic("Akira", COMICS).copy(
            lastPage = 9, pageCount = 10, read = true, isFavorite = true, comicCategoryId = categoryId
        )
        val batman = comic("Batman", COMICS)
        val saga = comic("Saga", OTHER)
        dao.saveScannedComics(listOf(akira, batman, saga))

        val removed = removeUseCase()("$PICKER/tree/$COMICS")

        assertThat(removed).isTrue()
        assertThat(listedTitles()).containsExactly("Saga")
        assertThat(dao.getComicByFilePath(saga.filePath)).isEqualTo(saga)
        assertThat(dao.getComicByFilePath(akira.filePath)).isEqualTo(akira.copy(isHidden = true))
        assertThat(dao.getComicByFilePath(batman.filePath)!!.isHidden).isTrue()
    }

    @Test
    fun `a release that failed hides nothing`() = runTest {
        folders.releases = false
        dao.saveScannedComics(listOf(comic("Akira", COMICS), comic("Saga", OTHER)))

        val removed = removeUseCase()("$PICKER/tree/$COMICS")

        assertThat(removed).isFalse()
        assertThat(listedTitles()).containsExactly("Akira", "Saga")
    }

    @Test
    fun `adding the folder back and scanning shows its comics again, with their progress`() = runTest {
        val akira = comic("Akira", COMICS).copy(lastPage = 9, pageCount = 10, read = true)
        dao.saveScannedComics(listOf(akira))
        removeUseCase()("$PICKER/tree/$COMICS")
        assertThat(listedTitles()).isEmpty()

        // The scan builds a known comic as `existing.copy(...)`, which still carries isHidden = true.
        val existing = dao.getComicByFilePath(akira.filePath)!!
        dao.saveScannedComics(listOf(existing.copy(lastModified = 1_800_000_000_000)))

        assertThat(listedTitles()).containsExactly("Akira")
        val stored = dao.getComicByFilePath(akira.filePath)!!
        assertThat(stored.isHidden).isFalse()
        assertThat(stored.lastPage).isEqualTo(9)
        assertThat(stored.read).isTrue()
    }

    @Test
    fun `a folder written in another encoding still hides its comics`() = runTest {
        dao.saveScannedComics(listOf(comic("Akira", COMICS), comic("Saga", OTHER)))

        removeUseCase()("$PICKER/tree/primary%3aComics")

        assertThat(listedTitles()).containsExactly("Saga")
    }

    private fun removeUseCase() = RemoveMonitoredFolderUseCase(
        folders,
        ComicsRepository(ApplicationProvider.getApplicationContext(), dao, database.categoryDao(), InMemoryPreferencesDataStore())
    )

    /** The titles the library page lists, after checking that its count is of as many. */
    private suspend fun listedTitles(): List<String?> {
        val page = dao.getComicsPagingSource(null, null, null, null, null)
            .load(PagingSource.LoadParams.Refresh(key = null, loadSize = 50, placeholdersEnabled = false))
        val titles = (page as PagingSource.LoadResult.Page).data.map { it.title }
        assertThat(dao.getComicsCountByCriteriaFlow(null, null, null, null, null).first()).isEqualTo(titles.size)
        return titles
    }

    private fun comic(title: String, tree: String): ComicEntity {
        val fileName = "$title.cbz"
        return ComicEntity(
            filePath = Uri.parse("$PICKER/tree/$tree/document/$tree%2F${Uri.encode(fileName)}"),
            folderPath = Uri.parse("$PICKER/tree/$tree"),
            fileName = fileName,
            comicCategoryId = null,
            coverPath = Uri.parse("content://covers/${Uri.encode(title)}"),
            title = title,
            author = null,
            volume = null,
            number = null,
            year = null,
            isFavorite = false,
            lastModified = 1_700_000_000_000,
            created = 1_700_000_000_000,
        )
    }

    /** The permissions holder: the release answers what the test sets. */
    private class FakeFolders : IComicsFolderRepository {
        var releases = true

        override fun getPersistedPermissionsFlow(): StateFlow<List<String>> = MutableStateFlow(emptyList())

        override fun getPersistedPermissions(): List<String> = emptyList()

        override fun isInsideMonitoredFolder(folderUri: String) = false

        override fun takePersistablePermission(folderUri: String) = true

        override fun releasePersistablePermission(folderUri: String) = releases
    }

    private companion object {
        const val PICKER = "content://com.android.externalstorage.documents"
        const val COMICS = "primary%3AComics"
        const val OTHER = "primary%3AOther"
    }
}
