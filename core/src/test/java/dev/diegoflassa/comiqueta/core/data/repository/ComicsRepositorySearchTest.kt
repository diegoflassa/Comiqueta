package dev.diegoflassa.comiqueta.core.data.repository

import android.content.Context
import android.net.Uri
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.data.database.dao.CategoryDao
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.preferences.InMemoryPreferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What the search box holds is text, never FTS query syntax. Handed to SQLite as typed, a hyphen excluded the word
 * after it - "Spider-Man" listed Spider Gwen and not Spider-Man - and a lone quote was a malformed expression.
 *
 * Each case takes the query [ComicsRepository] builds and runs it on Room's FTS4 table, on Robolectric's SQLite. The
 * SDK is pinned one below `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicsRepositorySearchTest {

    private val titles = listOf(
        "Spider-Man 01",
        "Spider Gwen 02",
        "X-Men 03",
        "Mega Man X 04",
        "Saga - Completo",
        "Batman (2019)",
        "Near Dark 07",
        "Turma da Mônica",
    )

    private lateinit var database: ComicDatabase

    @Before
    fun setUp() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        database.comicsDao().saveScannedComics(titles.mapIndexed(::comic))
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `a hyphenated name finds the comic that has it`() = runTest {
        assertThat(titlesFoundFor("Spider-Man")).containsExactly("Spider-Man 01")
        assertThat(titlesFoundFor("X-Men")).containsExactly("X-Men 03")
    }

    @Test
    fun `quotes, brackets and operator words are read as text`() = runTest {
        assertThat(titlesFoundFor("\"Saga")).containsExactly("Saga - Completo")
        assertThat(titlesFoundFor("Batman (2019")).containsExactly("Batman (2019)")
        assertThat(titlesFoundFor("NEAR Dark")).containsExactly("Near Dark 07")
        assertThat(titlesFoundFor("Saga OR Batman")).isEmpty()
    }

    @Test
    fun `every word must be there and the last one may be unfinished`() = runTest {
        assertThat(titlesFoundFor("spider ma")).containsExactly("Spider-Man 01")
        assertThat(titlesFoundFor("Môn")).containsExactly("Turma da Mônica")
    }

    @Test
    fun `text with no word in it finds nothing, and blank text does not filter`() = runTest {
        assertThat(titlesFoundFor("-")).isEmpty()
        assertThat(titlesFoundFor("\"")).isEmpty()
        assertThat(titlesFoundFor("   ")).containsExactlyElementsIn(titles)
    }

    private suspend fun titlesFoundFor(typed: String): List<String?> {
        val page = database.comicsDao()
            .getComicsPagingSource(null, null, null, null, ftsQueryBuiltFor(typed))
            .load(PagingSource.LoadParams.Refresh(key = null, loadSize = 50, placeholdersEnabled = false))
        return (page as PagingSource.LoadResult.Page).data.map { it.title }
    }

    /** The query the repository hands the DAO for [typed]. */
    private suspend fun ftsQueryBuiltFor(typed: String): String? {
        var built: String? = null
        val dao = mock<ComicsDao> {
            on {
                getComicsCountByCriteriaFlow(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull())
            } doReturn flowOf(0)
            on {
                getComicsPagingSource(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull())
            } doAnswer { invocation ->
                built = invocation.getArgument(4)
                NothingToLoad()
            }
        }
        ComicsRepository(dao, mock<CategoryDao>(), InMemoryPreferencesDataStore())
            .getComicsPaginated(categoryId = null, flags = emptySet(), pageSize = 10, searchQuery = typed)
            .first()
        return built
    }

    private class NothingToLoad : PagingSource<Int, ComicEntity>() {
        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ComicEntity> =
            LoadResult.Page(emptyList(), prevKey = null, nextKey = null)

        override fun getRefreshKey(state: PagingState<Int, ComicEntity>): Int? = null
    }

    /** The search also covers the path and the file name, so neither carries a word of any title. */
    private fun comic(index: Int, title: String) = ComicEntity(
        filePath = Uri.parse("content://lib/$index"),
        folderPath = Uri.parse("content://lib"),
        fileName = "$index.cbz",
        comicCategoryId = null,
        coverPath = Uri.parse("content://covers/$index"),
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
