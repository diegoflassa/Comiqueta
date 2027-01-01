package dev.diegoflassa.comiqueta.core.data.database.dao

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.data.database.SortKey
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Who writes which column of a comic (KI-08), and what removes one. The reader owns the reading progress, the favourite,
 * the category and the reading direction; the library scan owns what it reads from the file. Neither may write the other's columns back from
 * a copy it read earlier - that is how a page turn used to blank a comic's file name, and a rescan its reading progress.
 * A cover change writes the cover alone. Removing a comic, or clearing the library, takes the search rows with it and
 * leaves the categories.
 *
 * Runs Room on Robolectric's SQLite, FTS4 included. The SDK is pinned one below `compileSdk` because Robolectric
 * ships no runtime for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicsDaoReadingProgressTest {

    private lateinit var database: ComicDatabase
    private lateinit var dao: ComicsDao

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
    fun `a page turn writes the reading progress and nothing else of the row`() = runTest {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        val scanned = comic(title = "Akira", categoryId = categoryId, favorite = true)
        dao.saveScannedComics(listOf(scanned))

        val changed = dao.updateReadingProgress(scanned.filePath, lastPage = 7, pageCount = 22, read = false)

        assertThat(changed).isEqualTo(1)
        assertThat(dao.getComicByFilePath(scanned.filePath))
            .isEqualTo(scanned.copy(lastPage = 7, pageCount = 22, read = false))
    }

    @Test
    fun `reading the last page marks the comic read`() = runTest {
        val scanned = comic(title = "Akira")
        dao.saveScannedComics(listOf(scanned))

        dao.updateReadingProgress(scanned.filePath, lastPage = 21, pageCount = 22, read = true)

        val stored = dao.getComicByFilePath(scanned.filePath)!!
        assertThat(stored.read).isTrue()
        assertThat(stored.lastPage).isEqualTo(21)
    }

    @Test
    fun `progress for a comic the library does not hold changes no row`() = runTest {
        dao.saveScannedComics(listOf(comic(title = "Akira")))

        val changed = dao.updateReadingProgress(Uri.parse("content://comics/missing.cbz"), 3, 10, false)

        assertThat(changed).isEqualTo(0)
    }

    @Test
    fun `a comic seen for the first time is saved whole`() = runTest {
        val scanned = comic(title = "Akira", favorite = true).copy(lastPage = 4, pageCount = 30, read = false)

        dao.saveScannedComics(listOf(scanned))

        assertThat(dao.getComicByFilePath(scanned.filePath)).isEqualTo(scanned)
    }

    @Test
    fun `a rescan refreshes what the file says and keeps what the reader did`() = runTest {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        val first = comic(title = "Old title", categoryId = categoryId, favorite = true)
        dao.saveScannedComics(listOf(first))
        dao.updateReadingProgress(first.filePath, lastPage = 9, pageCount = 22, read = false)

        // What a scan builds for a comic it read before the reader's page turn: stale progress, no favourite,
        // no category, a newer creation time - none of which the scan owns.
        val rescanned = first.copy(
            title = "New title",
            author = "New author",
            coverPath = Uri.parse("content://covers/new.png"),
            pageCount = 24,
            lastModified = first.lastModified + 1_000,
            lastPage = 0,
            read = false,
            isFavorite = false,
            comicCategoryId = null,
            created = first.created + 5_000
        )
        dao.saveScannedComics(listOf(rescanned))

        assertThat(dao.getComicByFilePath(first.filePath)).isEqualTo(
            rescanned.copy(
                // the key follows the title the scan read: `rescanned` is a copy and still carries the old title's key
                titleSort = SortKey.of("New title"),
                lastPage = 9,
                read = false,
                isFavorite = true,
                comicCategoryId = categoryId,
                created = first.created
            )
        )
    }

    @Test
    fun `a rescan leaves one search row per comic and finds it by its new title`() = runTest {
        // The search also indexes the path and the file name, so neither may carry either title.
        val first = comic(title = "Oldname").copy(
            filePath = Uri.parse("content://comics/c1.cbz"),
            fileName = "c1.cbz"
        )
        dao.saveScannedComics(listOf(first))
        dao.saveScannedComics(listOf(first.copy(title = "Newname")))

        assertThat(searchRowsFor(first.filePath)).isEqualTo(1)
        assertThat(dao.getComicsCountByCriteriaFlow(null, null, null, null, "Newname*").first()).isEqualTo(1)
        assertThat(dao.getComicsCountByCriteriaFlow(null, null, null, null, "Oldname*").first()).isEqualTo(0)
    }

    @Test
    fun `the reading direction writes its column alone, and a rescan, a page turn and a favourite keep it`() = runTest {
        val scanned = comic(title = "Akira")
        dao.saveScannedComics(listOf(scanned))

        val changed = dao.updateReadingDirection(scanned.filePath, ReadingDirection.RIGHT_TO_LEFT)

        assertThat(changed).isEqualTo(1)
        assertThat(dao.getComicByFilePath(scanned.filePath))
            .isEqualTo(scanned.copy(readingDirection = ReadingDirection.RIGHT_TO_LEFT))

        // the scan's copy carries no direction: it read the comic before the choice, or never knew of one
        dao.saveScannedComics(listOf(scanned.copy(title = "Akira 2")))
        dao.updateReadingProgress(scanned.filePath, lastPage = 3, pageCount = 22, read = false)
        dao.updateFavorite(scanned.filePath, true)

        assertThat(dao.getComicByFilePath(scanned.filePath)!!.readingDirection)
            .isEqualTo(ReadingDirection.RIGHT_TO_LEFT)
    }

    @Test
    fun `a reading direction for a comic the library does not hold changes no row`() = runTest {
        val akira = comic(title = "Akira")
        dao.saveScannedComics(listOf(akira))

        val changed = dao.updateReadingDirection(Uri.parse("content://comics/missing.cbz"), ReadingDirection.RIGHT_TO_LEFT)

        assertThat(changed).isEqualTo(0)
        assertThat(dao.getComicByFilePath(akira.filePath)).isEqualTo(akira)
    }

    @Test
    fun `saving nothing writes nothing`() = runTest {
        dao.saveScannedComics(emptyList())

        assertThat(dao.getComicsCountByCriteriaFlow(null, null, null, null, null).first()).isEqualTo(0)
    }

    @Test
    fun `deleting a comic removes its row and its search row, and no other`() = runTest {
        val akira = comic(title = "Akira")
        val blame = comic(title = "Blame")
        dao.saveScannedComics(listOf(akira, blame))

        dao.deleteComicByFilePathAndFts(akira.filePath)

        assertThat(dao.getComicByFilePath(akira.filePath)).isNull()
        assertThat(searchRowsFor(akira.filePath)).isEqualTo(0)
        assertThat(dao.getComicByFilePath(blame.filePath)).isEqualTo(blame)
        assertThat(searchRowsFor(blame.filePath)).isEqualTo(1)
    }

    @Test
    fun `deleting a path the library does not hold changes nothing`() = runTest {
        val akira = comic(title = "Akira")
        dao.saveScannedComics(listOf(akira))

        dao.deleteComicByFilePathAndFts(Uri.parse("content://comics/missing.cbz"))

        assertThat(dao.getComicByFilePath(akira.filePath)).isEqualTo(akira)
        assertThat(comicCount()).isEqualTo(1)
        assertThat(searchRowsFor(akira.filePath)).isEqualTo(1)
    }

    @Test
    fun `clearing the library leaves no comic and no search row, and keeps the categories`() = runTest {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        val akira = comic(title = "Akira", categoryId = categoryId)
        val blame = comic(title = "Blame")
        dao.saveScannedComics(listOf(akira, blame))

        dao.clearAllComicsAndFts()

        assertThat(comicCount()).isEqualTo(0)
        assertThat(searchRowsFor(akira.filePath)).isEqualTo(0)
        assertThat(searchRowsFor(blame.filePath)).isEqualTo(0)
        assertThat(database.categoryDao().getById(categoryId).first()?.name).isEqualTo("Manga")
    }

    @Test
    fun `a cover change writes the cover and nothing else of the row`() = runTest {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        val akira = comic(title = "Akira", categoryId = categoryId, favorite = true)
            .copy(lastPage = 4, pageCount = 30)
        dao.saveScannedComics(listOf(akira))
        val newCover = Uri.parse("content://covers/page_7.png")

        dao.updateCoverPath(akira.filePath, newCover)

        assertThat(dao.getComicByFilePath(akira.filePath)).isEqualTo(akira.copy(coverPath = newCover))
    }

    @Test
    fun `a cover change for a comic the library does not hold changes no row`() = runTest {
        val akira = comic(title = "Akira")
        dao.saveScannedComics(listOf(akira))

        dao.updateCoverPath(Uri.parse("content://comics/missing.cbz"), Uri.parse("content://covers/page_7.png"))

        assertThat(dao.getComicByFilePath(akira.filePath)).isEqualTo(akira)
        assertThat(comicCount()).isEqualTo(1)
    }

    private suspend fun comicCount(): Int = dao.getComicsCountByCriteriaFlow(null, null, null, null, null).first()

    private fun searchRowsFor(filePath: Uri): Int =
        database.openHelper.readableDatabase
            .query("SELECT COUNT(*) FROM comics_fts WHERE file_path = ?", arrayOf(filePath.toString()))
            .use { cursor ->
                cursor.moveToFirst()
                cursor.getInt(0)
            }

    private fun comic(title: String, categoryId: Long? = null, favorite: Boolean = false) = ComicEntity(
        filePath = Uri.parse("content://comics/${title.replace(' ', '_')}.cbz"),
        folderPath = Uri.parse("content://comics"),
        fileName = "${title.replace(' ', '_')}.cbz",
        comicCategoryId = categoryId,
        coverPath = Uri.parse("content://covers/${title.replace(' ', '_')}.png"),
        title = title,
        author = "Katsuhiro Otomo",
        volume = "1",
        number = "3",
        year = 1984,
        isFavorite = favorite,
        lastModified = 1_700_000_000_000,
        created = 1_700_000_000_000
    )
}
