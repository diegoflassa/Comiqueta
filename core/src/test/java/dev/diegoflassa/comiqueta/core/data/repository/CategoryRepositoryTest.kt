package dev.diegoflassa.comiqueta.core.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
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

/**
 * The statistics and the category screen answer for the same categories: the ones the user made. The built-in "All"
 * is a row of the same table, seeded when the database is created, so neither may count it.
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

    private suspend fun add(vararg names: String) {
        names.forEach { database.categoryDao().insert(CategoryEntity(name = it)) }
    }

    private suspend fun listedForManagement() =
        CategoryRepository(database.categoryDao()).getEditableCategories().first().map { it.name }

    private suspend fun countedByStatistics() =
        ComicsRepository(database.comicsDao(), database.categoryDao(), InMemoryPreferencesDataStore())
            .getCollectionStats().first().totalCategories
}
