package dev.diegoflassa.comiqueta.core.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.preferences.InMemoryPreferencesDataStore
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** What the user decides about a comic - favourite, category - is saved on that comic and changes nothing else of it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicsRepositoryOrganizingTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var database: ComicDatabase
    private lateinit var repository: ComicsRepository

    @Before
    fun setUp() = runTest {
        database = Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java).allowMainThreadQueries().build()
        repository = ComicsRepository(
            context,
            database.comicsDao(),
            database.categoryDao(),
            InMemoryPreferencesDataStore()
        )
        database.comicsDao().saveScannedComics(listOf(comic(AKIRA), comic(SAGA)))
        database.comicsDao().updateReadingProgress(Uri.parse(AKIRA), lastPage = 7, pageCount = 20, read = false)
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun `a favourite is saved on that comic alone, and taken off again`() = runTest {
        assertThat(repository.setFavorite(AKIRA, true)).isTrue()

        assertThat(repository.getComicByFilePath(AKIRA)!!.isFavorite).isTrue()
        assertThat(database.comicsDao().getComicByFilePath(Uri.parse(AKIRA))!!.lastPage).isEqualTo(7)
        assertThat(repository.getComicByFilePath(SAGA)!!.isFavorite).isFalse()

        repository.setFavorite(AKIRA, false)
        assertThat(repository.getComicByFilePath(AKIRA)!!.isFavorite).isFalse()
    }

    @Test
    fun `a comic is put in a category, moved to another and taken out`() = runTest {
        val manga = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        val classics = database.categoryDao().insert(CategoryEntity(name = "Classics"))

        assertThat(repository.setCategory(AKIRA, manga)).isTrue()
        assertThat(database.comicsDao().getComicByFilePath(Uri.parse(AKIRA))!!.comicCategoryId).isEqualTo(manga)
        assertThat(database.comicsDao().getComicByFilePath(Uri.parse(SAGA))!!.comicCategoryId).isNull()

        repository.setCategory(AKIRA, classics)
        assertThat(database.comicsDao().getComicByFilePath(Uri.parse(AKIRA))!!.comicCategoryId).isEqualTo(classics)

        repository.setCategory(AKIRA, null)
        assertThat(database.comicsDao().getComicByFilePath(Uri.parse(AKIRA))!!.comicCategoryId).isNull()
    }

    @Test
    fun `a reading direction is saved on that comic alone, and read back with it`() = runTest {
        assertThat(repository.getComicByFilePath(AKIRA)!!.readingDirection).isNull()

        assertThat(repository.setReadingDirection(AKIRA, ReadingDirection.RIGHT_TO_LEFT)).isTrue()

        assertThat(repository.getComicByFilePath(AKIRA)!!.readingDirection).isEqualTo(ReadingDirection.RIGHT_TO_LEFT)
        assertThat(repository.getComicByFilePath(AKIRA)!!.lastPageRead).isEqualTo(7)
        assertThat(repository.getComicByFilePath(SAGA)!!.readingDirection).isNull()
    }

    @Test
    fun `a comic that is not there is reported as not saved`() = runTest {
        assertThat(repository.setFavorite("content://lib/gone", true)).isFalse()
        assertThat(repository.setCategory("content://lib/gone", null)).isFalse()
        assertThat(repository.setReadingDirection("content://lib/gone", ReadingDirection.RIGHT_TO_LEFT)).isFalse()
    }

    @Test
    fun `clearing the library deletes its covers`() = runTest {
        val cover = File(File(context.filesDir, CoverUtils.COVERS_DIR_NAME).apply { mkdirs() }, "cover_akira.jpg")
        cover.writeText("cover")

        repository.clearAllComics()

        assertThat(repository.getComicByFilePath(AKIRA)).isNull()
        assertThat(cover.exists()).isFalse()
    }

    private fun comic(path: String) = ComicEntity(
        filePath = Uri.parse(path),
        title = path.substringAfterLast('/'),
        fileName = path.substringAfterLast('/'),
        folderPath = Uri.parse("content://lib"),
        coverPath = null,
        lastModified = 1L
    )

    private companion object {
        const val AKIRA = "content://lib/akira"
        const val SAGA = "content://lib/saga"
    }
}
