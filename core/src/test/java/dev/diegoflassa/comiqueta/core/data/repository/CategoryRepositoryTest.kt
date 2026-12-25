package dev.diegoflassa.comiqueta.core.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.data.database.DatabaseCallback
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.preferences.InMemoryPreferencesDataStore
import dev.diegoflassa.comiqueta.core.domain.model.Category
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import javax.inject.Provider

/**
 * The categories as they are stored: the built-in "All" row the database is created with, what the repository lists,
 * adds, renames and deletes, and what becomes of the comics of a category that goes. The built-in name is reserved.
 *
 * The statistics and the category screen answer for the same categories: the ones the user made. The built-in "All"
 * is a row of the same table, so neither may count it.
 *
 * Runs Room on Robolectric's SQLite. The SDK is pinned one below `compileSdk` because Robolectric ships no runtime for
 * API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CategoryRepositoryTest {

    private lateinit var database: ComicDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `with only the built-in category the statistics count none, as the category screen lists none`() = runTest {
        add(Category.ALL_NAME)

        assertThat(listedForManagement()).isEmpty()
        assertThat(countedByStatistics()).isEqualTo(0)
    }

    @Test
    fun `the statistics count each category the user made and not the built-in one`() = runTest {
        add(Category.ALL_NAME, "Manga", "Europe")

        assertThat(listedForManagement()).containsExactly("Europe", "Manga").inOrder()
        assertThat(countedByStatistics()).isEqualTo(2)
    }

    @Test
    fun `a new database is seeded with the built-in category, at its reserved id`() = runTest {
        seed()

        assertThat(rows().map { it.id to it.name }).containsExactly(Category.ALL_ID to Category.ALL_NAME)
    }

    @Test
    fun `every category is listed by name, the built-in one included, with what was stored`() = runTest {
        seed()
        val western = insert("Western", createdAt = 30)
        val manga = insert("Manga", createdAt = 10)
        val europe = insert("Europe", createdAt = 20)

        val listed = repository().getAllCategories().first()

        assertThat(listed.map { it.name }).containsExactly(Category.ALL_NAME, "Europe", "Manga", "Western").inOrder()
        assertThat(listed.drop(1)).containsExactly(
            Category(europe, "Europe", 20),
            Category(manga, "Manga", 10),
            Category(western, "Western", 30),
        ).inOrder()
    }

    @Test
    fun `the built-in category comes first, then the names as the language reads them, in both lists`() = runTest {
        seed()
        // "Adventure" and "Ação" would both come before "All" by name alone, and take the tab Home highlights.
        listOf("Zumbi", "aventura", "Ação", "Adventure").forEach { insert(it) }

        assertThat(repository().getAllCategories().first().map { it.name })
            .containsExactly(Category.ALL_NAME, "Ação", "Adventure", "aventura", "Zumbi")
            .inOrder()
        assertThat(repository().getEditableCategories().first().map { it.name })
            .containsExactly("Ação", "Adventure", "aventura", "Zumbi")
            .inOrder()
    }

    @Test
    fun `numbers in a category name are compared by value, and the built-in one stays first`() = runTest {
        seed()
        listOf("Vol 10", "Vol 2", "vol 1", "Action").forEach { insert(it) }

        assertThat(repository().getAllCategories().first().map { it.name })
            .containsExactly(Category.ALL_NAME, "Action", "vol 1", "Vol 2", "Vol 10")
            .inOrder()
    }

    @Test
    fun `a renamed category is sorted by its new name`() = runTest {
        seed()
        val first = insert("Vol 20")
        insert("Vol 5")

        repository().updateCategory(Category(first, "Vol 1", 0))

        assertThat(repository().getAllCategories().first().map { it.name })
            .containsExactly(Category.ALL_NAME, "Vol 1", "Vol 5")
            .inOrder()
    }

    @Test
    fun `names with the same key keep one order, the order they were added in`() = runTest {
        seed()
        insert("Vol 02")
        insert("Vol 2")

        repeat(2) {
            assertThat(listedForManagement()).containsExactly("Vol 02", "Vol 2").inOrder()
        }
    }

    @Test
    fun `a new category is stored under the id it hands back`() = runTest {
        seed()

        val id = insert("Manga", createdAt = 10)

        assertThat(database.categoryDao().getById(id).first()).isEqualTo(CategoryEntity(id, "Manga", 10))
    }

    /**
     * Replaces the case that asserted a -1 for this refusal. The owner's fix of KI-TBD #38 turned the refusal into an
     * error: a -1 was ignored by the screen, which then said the category was added.
     */
    @Test
    fun `the built-in name cannot be added again, in any case, and the refusal is reported`() = runTest {
        seed()

        listOf("All", "all", "ALL", " All ").forEach { name -> assertRefused { insert(name) } }

        assertThat(rows()).hasSize(1)
    }

    @Test
    fun `a category cannot take the built-in row's id`() = runTest {
        seed()

        assertRefused { repository().insertCategory(Category(Category.ALL_ID, "Manga", 0)) }

        assertThat(rows().map { it.id to it.name }).containsExactly(Category.ALL_ID to Category.ALL_NAME)
    }

    @Test
    fun `the built-in row cannot be renamed, whatever name it is given`() = runTest {
        seed()

        assertRefused { repository().updateCategory(Category(Category.ALL_ID, "Todas", 0)) }

        assertThat(rows().map { it.id to it.name }).containsExactly(Category.ALL_ID to Category.ALL_NAME)
    }

    @Test
    fun `the built-in row cannot be deleted under another name`() = runTest {
        seed()

        assertRefused { repository().deleteCategory(Category(Category.ALL_ID, "Other", 0)) }

        assertThat(rows().map { it.id }).containsExactly(Category.ALL_ID)
    }

    @Test
    fun `the built-in row cannot be deleted by its id after its name was changed`() = runTest {
        seed()
        database.categoryDao().update(CategoryEntity(Category.ALL_ID, "Renamed"))

        assertRefused { repository().deleteCategoryById(Category.ALL_ID) }

        assertThat(rows().map { it.id }).containsExactly(Category.ALL_ID)
    }

    @Test
    fun `the editable list leaves the built-in row out by its id`() = runTest {
        seed()
        database.categoryDao().update(CategoryEntity(Category.ALL_ID, "Renamed"))

        assertThat(listedForManagement()).isEmpty()
    }

    @Test
    fun `renaming a category keeps its id and its comics`() = runTest {
        seed()
        val manga = insert("Manga", createdAt = 10)
        val akira = addComicIn(manga)

        repository().updateCategory(Category(manga, "Seinen", 10))

        assertThat(database.categoryDao().getById(manga).first()).isEqualTo(CategoryEntity(manga, "Seinen", 10))
        assertThat(stored(akira)?.comicCategoryId).isEqualTo(manga)
    }

    @Test
    fun `a category cannot be renamed to the built-in name, in any case`() = runTest {
        seed()
        val manga = insert("Manga", createdAt = 10)

        listOf("All", "all", "ALL").forEach { name ->
            assertRefused { repository().updateCategory(Category(manga, name, 10)) }
        }

        assertThat(database.categoryDao().getById(manga).first()).isEqualTo(CategoryEntity(manga, "Manga", 10))
    }

    @Test
    fun `deleting a category leaves its comics in the library with none`() = runTest {
        seed()
        val manga = insert("Manga", createdAt = 10)
        val akira = addComicIn(manga)

        repository().deleteCategory(Category(manga, "Manga", 10))

        assertThat(rows().map { it.id }).containsExactly(Category.ALL_ID)
        assertThat(stored(akira)).isNotNull()
        assertThat(stored(akira)?.comicCategoryId).isNull()
    }

    @Test
    fun `deleting a category by its id leaves its comics in the library with none`() = runTest {
        seed()
        val manga = insert("Manga")
        val akira = addComicIn(manga)

        repository().deleteCategoryById(manga)

        assertThat(rows().map { it.id }).containsExactly(Category.ALL_ID)
        assertThat(stored(akira)).isNotNull()
        assertThat(stored(akira)?.comicCategoryId).isNull()
    }

    @Test
    fun `the built-in category cannot be deleted, by itself or by its id`() = runTest {
        seed()
        val builtIn = repository().getAllCategories().first().single()

        assertRefused { repository().deleteCategory(builtIn) }
        assertRefused { repository().deleteCategoryById(Category.ALL_ID) }

        assertThat(rows().map { it.id }).containsExactly(Category.ALL_ID)
    }

    @Test
    fun `deleting an id no category has changes nothing`() = runTest {
        seed()
        val manga = insert("Manga")
        val akira = addComicIn(manga)

        repository().deleteCategoryById(manga + 100)

        assertThat(rows().map { it.name }).containsExactly(Category.ALL_NAME, "Manga").inOrder()
        assertThat(stored(akira)?.comicCategoryId).isEqualTo(manga)
    }

    /** The row production puts in a database it creates; the in-memory builder runs no callback. */
    private suspend fun seed() = DatabaseCallback(Provider { database.categoryDao() }).populateInitialData()

    private fun repository() = CategoryRepository(database.categoryDao())

    private suspend fun rows() = database.categoryDao().getAll().first()

    private suspend fun insert(name: String, createdAt: Long = 0) =
        repository().insertCategory(Category(id = 0, name = name, createdAt = createdAt))

    /** Saves a comic of the category [categoryId] and answers with its path. */
    private suspend fun addComicIn(categoryId: Long): Uri {
        val path = Uri.parse("content://comics/akira.cbz")
        database.comicsDao().saveScannedComics(
            listOf(
                ComicEntity(
                    filePath = path,
                    folderPath = Uri.parse("content://comics"),
                    fileName = "akira.cbz",
                    comicCategoryId = categoryId,
                    coverPath = Uri.parse("content://covers/akira.png"),
                    title = "Akira",
                    author = null,
                    volume = null,
                    number = null,
                    year = null,
                    lastModified = 1_700_000_000_000,
                )
            )
        )
        return path
    }

    private suspend fun stored(path: Uri) = database.comicsDao().getComicByFilePath(path)

    private suspend fun assertRefused(write: suspend () -> Unit) {
        assertThat(runCatching { write() }.exceptionOrNull()).isInstanceOf(IllegalArgumentException::class.java)
    }

    private suspend fun add(vararg names: String) {
        names.forEach { database.categoryDao().insert(CategoryEntity(name = it)) }
    }

    private suspend fun listedForManagement() = repository().getEditableCategories().first().map { it.name }

    private suspend fun countedByStatistics() =
        ComicsRepository(
            ApplicationProvider.getApplicationContext(),
            database.comicsDao(),
            database.categoryDao(),
            InMemoryPreferencesDataStore()
        )
            .getCollectionStats().first().totalCategories
}
