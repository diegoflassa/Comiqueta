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
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.preferences.InMemoryPreferencesDataStore
import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.invocation.InvocationOnMock
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

/**
 * What Home's list holds for a category, its flags and the search text, and what takes a comic out of it.
 *
 * What the search box holds is text, never FTS query syntax. Handed to SQLite as typed, a hyphen excluded the word
 * after it - "Spider-Man" listed Spider Gwen and not Spider-Man - and a lone quote was a malformed expression.
 *
 * The search cases take the query [ComicsRepository] builds and run it on Room's FTS4 table, on Robolectric's SQLite.
 * The filter cases run the DAO's page and count on the same database: its WHERE clause is written twice, once in each.
 * What the repository asks of the DAO is read from a mock one. The SDK is pinned one below `compileSdk` because
 * Robolectric ships no runtime for API 37 yet.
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
    fun `case and accents make no difference, in any script`() = runTest {
        saveTitles("Ação Pura", "Östlicher Wind", "Война миров")

        listOf("AÇÃO", "ação", "acao", "Aça").forEach { assertThat(titlesFoundFor(it)).containsExactly("Ação Pura") }
        assertThat(titlesFoundFor("östlicher")).containsExactly("Östlicher Wind")
        assertThat(titlesFoundFor("ВОЙНА")).containsExactly("Война миров")
    }

    @Test
    fun `punctuation of any script parts the words`() = runTest {
        saveTitles("Saga – Fim", "Kraven’s Hunt")

        assertThat(titlesFoundFor("Saga – F")).containsExactly("Saga – Fim")
        assertThat(titlesFoundFor("Kraven’s")).containsExactly("Kraven’s Hunt")
    }

    @Test
    fun `text with no word in it finds nothing, and blank text does not filter`() = runTest {
        assertThat(titlesFoundFor("-")).isEmpty()
        assertThat(titlesFoundFor("\"")).isEmpty()
        assertThat(titlesFoundFor("   ")).containsExactlyElementsIn(titles)
    }

    @Test
    fun `each filter keeps its own comics, and the count agrees with the page`() = runTest {
        val manga = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        database.comicsDao().saveScannedComics(
            listOf(
                comic(8, "Akira").copy(comicCategoryId = manga),
                comic(9, "Blame").copy(isFavorite = true),
                comic(10, "Cyber Blue").copy(created = LATER),
                comic(11, "Domu").copy(created = LATER - 1),
                comic(12, "Eden").copy(read = true),
            )
        )

        assertThat(titlesWhere(Criteria())).hasSize(titles.size + 5)
        assertThat(titlesWhere(Criteria(categoryId = manga))).containsExactly("Akira")
        assertThat(titlesWhere(Criteria(favorite = true))).containsExactly("Blame")
        assertThat(titlesWhere(Criteria(createdAfter = LATER))).containsExactly("Cyber Blue")
        assertThat(titlesWhere(Criteria(read = true))).containsExactly("Eden")
    }

    @Test
    fun `the filters and the search text apply together`() = runTest {
        val manga = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        fun wanted(index: Int, title: String = "Akira $index") = comic(index, title)
            .copy(comicCategoryId = manga, isFavorite = true, read = true, created = LATER)
        database.comicsDao().saveScannedComics(
            // Only the first meets all five conditions; each of the others misses one.
            listOf(
                wanted(8),
                wanted(9).copy(comicCategoryId = null),
                wanted(10).copy(isFavorite = false),
                wanted(11).copy(read = false),
                wanted(12).copy(created = LATER - 1),
                wanted(13, "Blame"),
            )
        )

        val all = Criteria(manga, favorite = true, createdAfter = LATER, read = true, ftsQueryBuiltFor("akira"))

        assertThat(titlesWhere(all)).containsExactly("Akira 8")
    }

    @Test
    fun `the page is ordered by title`() = runTest {
        assertThat(titlesWhere(Criteria())).containsExactly(
            "Batman (2019)",
            "Mega Man X 04",
            "Near Dark 07",
            "Saga - Completo",
            "Spider Gwen 02",
            "Spider-Man 01",
            "Turma da Mônica",
            "X-Men 03",
        ).inOrder()
    }

    @Test
    fun `titles are ordered as the language reads them, whatever their case or accents`() = runTest {
        database.comicsDao().saveScannedComics(
            listOf(comic(8, "Zumbi"), comic(9, "akira"), comic(10, "Ébano"))
        )

        assertThat(titlesWhere(Criteria()))
            .containsAtLeast("akira", "Batman (2019)", "Ébano", "Mega Man X 04", "Zumbi")
            .inOrder()
    }

    @Test
    fun `comics of the same title keep one order, by their path`() = runTest {
        // Saved last path first, so that the order of saving cannot pass for the order asked.
        database.comicsDao().saveScannedComics(listOf(comic(9, "Akira"), comic(8, "Akira")))

        val page = database.comicsDao().getComicsPagingSource(null, null, null, null, null)
            .load(PagingSource.LoadParams.Refresh(key = null, loadSize = 50, placeholdersEnabled = false))

        assertThat((page as PagingSource.LoadResult.Page).data.filter { it.title == "Akira" }.map { it.filePath })
            .containsExactly(Uri.parse("content://lib/8"), Uri.parse("content://lib/9"))
            .inOrder()
    }

    @Test
    fun `numbers in a title are compared by value`() = runTest {
        saveTitles("Issue 10", "Issue 2", "Issue 1", "Issue 100", "Issue 11")

        assertThat(issueTitles()).containsExactly("Issue 1", "Issue 2", "Issue 10", "Issue 11", "Issue 100").inOrder()
    }

    @Test
    fun `the language still orders the letters around the numbers`() = runTest {
        saveTitles("Zumbi 2", "akira 10", "Ébano 1", "akira 9")

        assertThat(titlesWhere(Criteria()))
            .containsAtLeast("akira 9", "akira 10", "Ébano 1", "Zumbi 2")
            .inOrder()
    }

    @Test
    fun `a number with leading zeros ties with the same number, and ties go by path`() = runTest {
        // Saved in the order that would pass for the order asked: the largest number first, then the padded one.
        database.comicsDao().saveScannedComics(listOf(comic(10, "Issue 10"), comic(9, "Issue 02"), comic(8, "Issue 2")))

        assertThat(issueTitles()).containsExactly("Issue 2", "Issue 02", "Issue 10").inOrder()
    }

    @Test
    fun `a renamed comic is sorted by its new title`() = runTest {
        database.comicsDao().saveScannedComics(listOf(comic(8, "Issue 20"), comic(9, "Issue 5")))
        // `copy` keeps the sort key of the old title: the scan has to write the key of the new one.
        database.comicsDao().saveScannedComics(listOf(comic(8, "Issue 20").copy(title = "Issue 1")))

        assertThat(issueTitles()).containsExactly("Issue 1", "Issue 5").inOrder()
    }

    @Test
    fun `a comic with no title is listed first, as before`() = runTest {
        database.comicsDao().saveScannedComics(listOf(comic(8, "Akira").copy(title = null), comic(9, "Akira")))

        assertThat(titlesWhere(Criteria()).first()).isNull()
    }

    @Test
    fun `with no flag and no search the repository filters by nothing`() = runTest {
        assertThat(askedFor().page).isEqualTo(Criteria())
    }

    @Test
    fun `the favourite and read flags set their own filter, and the category goes through as it is`() = runTest {
        assertThat(askedFor(flags = setOf(ComicFlags.FAVORITE)).page).isEqualTo(Criteria(favorite = true))
        assertThat(askedFor(flags = setOf(ComicFlags.READ)).page).isEqualTo(Criteria(read = true))
        assertThat(askedFor(categoryId = 7).page).isEqualTo(Criteria(categoryId = 7))
    }

    @Test
    fun `new means added in the last seven days`() = runTest {
        val before = System.currentTimeMillis()
        val asked = askedFor(flags = setOf(ComicFlags.NEW)).page
        val after = System.currentTimeMillis()

        assertThat(asked.createdAfter).isAtLeast(before - SEVEN_DAYS)
        assertThat(asked.createdAfter).isAtMost(after - SEVEN_DAYS)
        assertThat(asked.copy(createdAfter = null)).isEqualTo(Criteria())
    }

    @Test
    fun `the count is asked for with the same filters as the page`() = runTest {
        val asked = askedFor(categoryId = 7, flags = ComicFlags.entries.toSet(), typed = "Saga")

        assertThat(asked.page.copy(createdAfter = null))
            .isEqualTo(Criteria(categoryId = 7, favorite = true, read = true, ftsQuery = "\"Saga*\""))
        assertThat(asked.page.createdAfter).isNotNull()
        assertThat(asked.count).isEqualTo(asked.page)
    }

    @Test
    fun `deleting a comic by its path takes it out of the list and the search`() = runTest {
        val path = "content://com.android.externalstorage.documents/tree/primary%3AComics" +
            "/document/primary%3AComics%2FA.cbz"
        database.comicsDao().saveScannedComics(listOf(comic(8, "Akira").copy(filePath = Uri.parse(path))))

        repository().deleteComicByFilePath(path)

        assertThat(titlesWhere(Criteria())).containsExactlyElementsIn(titles)
        assertThat(titlesFoundFor("Akira")).isEmpty()
        assertThat(repository().getComicByFilePath(path)).isNull()
    }

    @Test
    fun `clearing the library leaves the list and the search empty`() = runTest {
        repository().clearAllComics()

        assertThat(titlesWhere(Criteria())).isEmpty()
        assertThat(titlesFoundFor("Saga")).isEmpty()
    }

    @Test
    fun `a new cover given as a path is the one the comic is read with`() = runTest {
        repository().updateComicCover("content://lib/0", "content://covers/page_7.png")

        assertThat(repository().getComicByFilePath("content://lib/0")?.coverPath)
            .isEqualTo("content://covers/page_7.png")
    }

    private suspend fun titlesFoundFor(typed: String): List<String?> =
        titlesWhere(Criteria(ftsQuery = ftsQueryBuiltFor(typed)))

    /** The titles on the DAO's page for [criteria], after checking that its count is of as many. */
    private suspend fun titlesWhere(criteria: Criteria): List<String?> = with(criteria) {
        val dao = database.comicsDao()
        val page = dao.getComicsPagingSource(categoryId, favorite, createdAfter, read, ftsQuery)
            .load(PagingSource.LoadParams.Refresh(key = null, loadSize = 50, placeholdersEnabled = false))
        val listed = (page as PagingSource.LoadResult.Page).data.map { it.title }
        val count = dao.getComicsCountByCriteriaFlow(categoryId, favorite, createdAfter, read, ftsQuery).first()
        assertThat(count).isEqualTo(listed.size)
        listed
    }

    private suspend fun saveTitles(vararg titles: String) =
        database.comicsDao().saveScannedComics(titles.mapIndexed { index, title -> comic(8 + index, title) })

    /** The titles that start with "Issue", in the order of the page: the suite's own comics are left out. */
    private suspend fun issueTitles(): List<String?> =
        titlesWhere(Criteria()).filter { it?.startsWith("Issue") == true }

    /** The query the repository hands the DAO for [typed]. */
    private suspend fun ftsQueryBuiltFor(typed: String): String? = askedFor(typed = typed).page.ftsQuery

    /** What the repository asks of the DAO, for the page and for the count it logs on a thread of its own. */
    private suspend fun askedFor(
        categoryId: Long? = null,
        flags: Set<ComicFlags> = emptySet(),
        typed: String? = null,
    ): Asked {
        var page: Criteria? = null
        val count = CompletableDeferred<Criteria>()
        val dao = mock<ComicsDao> {
            on {
                getComicsCountByCriteriaFlow(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull())
            } doAnswer { invocation ->
                count.complete(invocation.criteria())
                flowOf(0)
            }
            on {
                getComicsPagingSource(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull())
            } doAnswer { invocation ->
                page = invocation.criteria()
                NothingToLoad()
            }
        }
        ComicsRepository(mock(), dao, mock<CategoryDao>(), InMemoryPreferencesDataStore())
            .getComicsPaginated(categoryId = categoryId, flags = flags, pageSize = 10, searchQuery = typed)
            .first()
        return Asked(checkNotNull(page), count.await())
    }

    private fun InvocationOnMock.criteria() =
        Criteria(getArgument(0), getArgument(1), getArgument(2), getArgument(3), getArgument(4))

    private fun repository() = ComicsRepository(
        ApplicationProvider.getApplicationContext(),
        database.comicsDao(),
        database.categoryDao(),
        InMemoryPreferencesDataStore()
    )

    /** The five arguments of the DAO's list and count queries, in their order. */
    private data class Criteria(
        val categoryId: Long? = null,
        val favorite: Boolean? = null,
        val createdAfter: Long? = null,
        val read: Boolean? = null,
        val ftsQuery: String? = null,
    )

    private data class Asked(val page: Criteria, val count: Criteria)

    private class NothingToLoad : PagingSource<Int, ComicEntity>() {
        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ComicEntity> =
            LoadResult.Page(emptyList(), prevKey = null, nextKey = null)

        override fun getRefreshKey(state: PagingState<Int, ComicEntity>): Int? = null
    }

    /**
     * The paths and the file names are short on purpose: this suite is about the query and the filters, and the
     * search holds the title and the author only. `ComicSearchIndexTest` pins what the index holds, on addresses of
     * the shape the system picker gives.
     */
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

    private companion object {
        /** After every comic saved by [setUp]. */
        const val LATER = 1_800_000_000_000
        val SEVEN_DAYS = TimeUnit.DAYS.toMillis(7)
    }
}
