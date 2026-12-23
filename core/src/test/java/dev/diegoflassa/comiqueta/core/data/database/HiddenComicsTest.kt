package dev.diegoflassa.comiqueta.core.data.database

import android.content.Context
import android.net.Uri
import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.AuthorCount
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.util.FolderDocumentPrefix
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A hidden comic (KI-08): a comic whose file cannot be found stays in `comics` with everything the user did to it,
 * and leaves every list, count, search result and statistic the library shows. The scan shows it again by writing
 * the flag false whenever it sees the file, and the removal of a monitored folder hides the comics scanned through
 * it by the prefix of their paths.
 *
 * The comics sit at addresses of the shape the system picker gives. Runs Room on Robolectric's SQLite, FTS4
 * included. The SDK is pinned one below `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HiddenComicsTest {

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
    fun `a hidden comic is in no list and no count`() = runTest {
        val akira = comic("Akira")
        val batman = comic("Batman")
        val saga = comic("Saga")
        dao.saveScannedComics(listOf(akira, batman, saga))
        assertThat(listedTitles()).containsExactly("Akira", "Batman", "Saga")

        dao.hideComics(listOf(batman.filePath.toString()))

        assertThat(listedTitles()).containsExactly("Akira", "Saga")
        assertThat(count()).isEqualTo(2)
    }

    @Test
    fun `a hidden comic is not a search result`() = runTest {
        dao.saveScannedComics(listOf(comic("Akira"), comic("Batman")))
        assertThat(listedTitles("\"Akira*\"")).containsExactly("Akira")

        dao.hideComics(listOf(comic("Akira").filePath.toString()))

        assertThat(listedTitles("\"Akira*\"")).isEmpty()
        assertThat(count("\"Akira*\"")).isEqualTo(0)
        assertThat(listedTitles("\"Batman*\"")).containsExactly("Batman")
    }

    @Test
    fun `a hidden comic is in no statistic`() = runTest {
        val alpha = comic("Alpha").copy(author = "Ann", lastPage = 9, read = true, isFavorite = true)
        val beta = comic("Beta").copy(lastPage = 3)
        val gamma = comic("Gamma", extension = "pdf").copy(author = "Ann")
        val delta = comic("Delta", extension = "cbr")
        val epsilon = comic("Epsilon", extension = "cb7")
        val zeta = comic("Zeta", extension = "cbt")
        dao.saveScannedComics(listOf(alpha, beta, gamma, delta, epsilon, zeta))
        var expected = Stats(
            total = 6, favorites = 1, read = 1, inProgress = 1,
            cbz = 2, cbr = 1, cb7 = 1, cbt = 1, pdf = 1,
            topAuthors = listOf(AuthorCount("Ann", 2))
        )
        assertThat(stats()).isEqualTo(expected)

        hide(alpha)
        expected = expected.copy(
            total = 5, favorites = 0, read = 0, cbz = 1, topAuthors = listOf(AuthorCount("Ann", 1))
        )
        assertThat(stats()).isEqualTo(expected)

        hide(beta)
        expected = expected.copy(total = 4, inProgress = 0, cbz = 0)
        assertThat(stats()).isEqualTo(expected)

        hide(gamma)
        expected = expected.copy(total = 3, pdf = 0, topAuthors = emptyList())
        assertThat(stats()).isEqualTo(expected)

        hide(delta)
        expected = expected.copy(total = 2, cbr = 0)
        assertThat(stats()).isEqualTo(expected)

        hide(epsilon)
        expected = expected.copy(total = 1, cb7 = 0)
        assertThat(stats()).isEqualTo(expected)

        hide(zeta)
        expected = expected.copy(total = 0, cbt = 0)
        assertThat(stats()).isEqualTo(expected)
    }

    @Test
    fun `the unread count never goes negative when a read comic is hidden`() = runTest {
        val done = comic("Done").copy(lastPage = 9, read = true)
        dao.saveScannedComics(listOf(done, comic("Fresh")))

        hide(done)

        // ComicsRepository.getCollectionStats: unread = total - read - in progress.
        val stats = stats()
        assertThat(stats.total - stats.read - stats.inProgress).isEqualTo(1)
    }

    @Test
    fun `a hidden comic keeps its reading progress, favourite and category`() = runTest {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        val akira = comic("Akira").copy(
            lastPage = 9, pageCount = 10, read = true, isFavorite = true, comicCategoryId = categoryId
        )
        dao.saveScannedComics(listOf(akira))

        hide(akira)

        val stored = dao.getComicByFilePath(akira.filePath)
        assertThat(stored).isEqualTo(akira.copy(isHidden = true))
        assertThat(stored!!.lastPage).isEqualTo(9)
        assertThat(stored.read).isTrue()
        assertThat(stored.isFavorite).isTrue()
        assertThat(stored.comicCategoryId).isEqualTo(categoryId)
    }

    @Test
    fun `a scan that sees a hidden comic shows it again and leaves what the user did alone`() = runTest {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        val akira = comic("Akira").copy(
            lastPage = 9, pageCount = 10, read = true, isFavorite = true, comicCategoryId = categoryId
        )
        dao.saveScannedComics(listOf(akira))
        hide(akira)
        assertThat(listedTitles()).isEmpty()

        // The scan builds a known comic as `existing.copy(...)`, so the copy still carries isHidden = true.
        val existing = dao.getComicByFilePath(akira.filePath)!!
        assertThat(existing.isHidden).isTrue()
        dao.saveScannedComics(listOf(existing.copy(title = "Akira 2nd edition", lastModified = 1_800_000_000_000)))

        assertThat(listedTitles()).containsExactly("Akira 2nd edition")
        val stored = dao.getComicByFilePath(akira.filePath)!!
        assertThat(stored.isHidden).isFalse()
        assertThat(stored.lastModified).isEqualTo(1_800_000_000_000)
        assertThat(stored.lastPage).isEqualTo(9)
        assertThat(stored.read).isTrue()
        assertThat(stored.isFavorite).isTrue()
        assertThat(stored.comicCategoryId).isEqualTo(categoryId)
    }

    @Test
    fun `hiding under a folder takes exactly that folder's comics`() = runTest {
        dao.saveScannedComics(
            listOf(
                comic("InComics", tree = COMICS),
                comic("InExtra", tree = EXTRA),
                comic("InOther", tree = OTHER),
                comic("InUnderscore", tree = UNDERSCORE),
                comic("InWildcard", tree = WILDCARD),
            )
        )

        assertThat(dao.hideComicsUnder(prefixOf(COMICS))).isEqualTo(1)
        assertThat(listedTitles()).containsExactly("InExtra", "InOther", "InUnderscore", "InWildcard")
        assertThat(dao.hideComicsUnder(prefixOf(COMICS))).isEqualTo(0)

        // `_` is a LIKE wildcard: the folder `A_B` must not take the comics of `AxB`.
        assertThat(dao.hideComicsUnder(prefixOf(UNDERSCORE))).isEqualTo(1)
        assertThat(listedTitles()).containsExactly("InExtra", "InOther", "InWildcard")
    }

    @Test
    fun `visibleFilePathsUnder lists the shown comics of one folder and not the hidden ones`() = runTest {
        val shown = comic("Shown", tree = COMICS)
        val gone = comic("Gone", tree = COMICS)
        dao.saveScannedComics(listOf(shown, gone, comic("Elsewhere", tree = OTHER), comic("Sibling", tree = EXTRA)))
        hide(gone)

        assertThat(dao.visibleFilePathsUnder(prefixOf(COMICS))).containsExactly(shown.filePath.toString())
    }

    @Test
    fun `more than 500 comics are hidden in one call`() = runTest {
        val comics = (1..1_200).map { comic("Issue $it") }
        dao.saveScannedComics(comics)
        assertThat(count()).isEqualTo(1_200)

        dao.hideComics(comics.map { it.filePath.toString() } + "content://nowhere/not-a-comic.cbz")

        assertThat(count()).isEqualTo(0)
        assertThat(listedTitles()).isEmpty()
    }

    /** What `ComicsRepository.getCollectionStats` reads, one value per statistic. */
    private data class Stats(
        val total: Int,
        val favorites: Int,
        val read: Int,
        val inProgress: Int,
        val cbz: Int,
        val cbr: Int,
        val cb7: Int,
        val cbt: Int,
        val pdf: Int,
        val topAuthors: List<AuthorCount>,
    )

    private suspend fun stats() = Stats(
        total = count(),
        favorites = dao.getComicsCountByCriteriaFlow(null, true, null, null, null).first(),
        read = dao.getReadCount().first(),
        inProgress = dao.getInProgressCount().first(),
        cbz = dao.getCbzCount().first(),
        cbr = dao.getCbrCount().first(),
        cb7 = dao.getCb7Count().first(),
        cbt = dao.getCbtCount().first(),
        pdf = dao.getPdfCount().first(),
        topAuthors = dao.getTopAuthors(5).first(),
    )

    private suspend fun hide(vararg comics: ComicEntity) = dao.hideComics(comics.map { it.filePath.toString() })

    private suspend fun count(ftsQuery: String? = null): Int =
        dao.getComicsCountByCriteriaFlow(null, null, null, null, ftsQuery).first()

    /** The titles the library page lists for [ftsQuery], after checking that its count is of as many. */
    private suspend fun listedTitles(ftsQuery: String? = null): List<String?> {
        val page = dao.getComicsPagingSource(null, null, null, null, ftsQuery)
            .load(PagingSource.LoadParams.Refresh(key = null, loadSize = 2_000, placeholdersEnabled = false))
        val titles = (page as PagingSource.LoadResult.Page).data.map { it.title }
        assertThat(count(ftsQuery)).isEqualTo(titles.size)
        return titles
    }

    private fun prefixOf(tree: String) = FolderDocumentPrefix.of(Uri.parse("$PICKER/tree/$tree"))

    /** A comic at a picker-shaped path; what the user did to it, or its author, is set with `copy`. */
    private fun comic(title: String, tree: String = COMICS, extension: String = "cbz"): ComicEntity {
        val fileName = "$title.$extension"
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

    private companion object {
        const val PICKER = "content://com.android.externalstorage.documents"

        // Tree ids as the picker writes them: the colon is %3A. UNDERSCORE and WILDCARD differ only where LIKE
        // reads `_` as "any character".
        const val COMICS = "primary%3AComics"
        const val EXTRA = "primary%3AComicsExtra"
        const val OTHER = "primary%3AOther"
        const val UNDERSCORE = "primary%3AA_B"
        const val WILDCARD = "primary%3AAxB"
    }
}
