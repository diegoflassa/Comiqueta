package dev.diegoflassa.comiqueta.core.data.database

import android.content.Context
import android.net.Uri
import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What `comics_fts` holds, and so what the library search can match: the title and the author of a comic, and
 * nothing else (KI-10). Neither a word of the folder's address nor the extension of the file matches.
 *
 * The comics sit at addresses of the shape the system picker gives, because the plain `content://lib/1` of the
 * other suites carries no word anyone types. The search expressions are written out as FTS4 reads them: the
 * subject is the index, not the query [dev.diegoflassa.comiqueta.core.data.repository.ComicsRepository] builds.
 *
 * No title or author below starts with a word that [ADDRESS_WORDS] or [EXTENSIONS] searches, so a match on one of
 * them can only come from the address or the file name. Keep it so when a comic is added here.
 *
 * The DAO's page and count run on Room's FTS4 table, on Robolectric's SQLite. The SDK is pinned one below
 * `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicSearchIndexTest {

    private lateinit var database: ComicDatabase

    @Before
    fun setUp() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        database.comicsDao().saveScannedComics(
            listOf(
                comic(title = "Akira", author = "Katsuhiro Otomo", fileName = "Akira.cbz"),
                comic(title = "Saga 02", author = null, fileName = "Saga 02.cbr"),
                comic(title = "Batman", author = null, fileName = "Batman.pdf"),
            )
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `a word of the folder's address matches no comic`() = runTest {
        val found = ADDRESS_WORDS.associateWith { titlesFor("\"$it*\"") }

        assertThat(found).isEqualTo(ADDRESS_WORDS.associateWith { emptyList<String?>() })
    }

    @Test
    fun `the extension of the file matches no comic`() = runTest {
        val found = EXTENSIONS.associateWith { titlesFor("\"$it*\"") }

        assertThat(found).isEqualTo(EXTENSIONS.associateWith { emptyList<String?>() })
    }

    @Test
    fun `the title and the author are still searched, and a result is still its comic`() = runTest {
        // The titles come from `comics`, through the `file_path` the search row keeps: a cut link lists nothing.
        assertThat(titlesFor("\"Akira*\"")).containsExactly("Akira")
        assertThat(titlesFor("\"Otomo*\"")).containsExactly("Akira")
        assertThat(titlesFor("\"Saga*\" \"02*\"")).containsExactly("Saga 02")
        assertThat(titlesFor("\"Bat*\"")).containsExactly("Batman")
    }

    /** The titles on the DAO's page for [ftsQuery], after checking that its count is of as many. */
    private suspend fun titlesFor(ftsQuery: String): List<String?> {
        val dao = database.comicsDao()
        val page = dao.getComicsPagingSource(null, null, null, null, ftsQuery)
            .load(PagingSource.LoadParams.Refresh(key = null, loadSize = 50, placeholdersEnabled = false))
        val listed = (page as PagingSource.LoadResult.Page).data.map { it.title }
        assertThat(dao.getComicsCountByCriteriaFlow(null, null, null, null, ftsQuery).first()).isEqualTo(listed.size)
        return listed
    }

    private fun comic(title: String, author: String?, fileName: String) = ComicEntity(
        filePath = Uri.parse("$FOLDER/document/primary%3AComics%2F${Uri.encode(fileName)}"),
        folderPath = Uri.parse(FOLDER),
        fileName = fileName,
        comicCategoryId = null,
        coverPath = Uri.parse("content://covers/${Uri.encode(title)}"),
        title = title,
        author = author,
        volume = null,
        number = null,
        year = null,
        isFavorite = false,
        lastModified = 1_700_000_000_000,
        created = 1_700_000_000_000,
    )

    private companion object {
        /** The folder as the system picker addresses it. */
        const val FOLDER = "content://com.android.externalstorage.documents/tree/primary%3AComics"

        /** Words of [FOLDER] and of a document's address, each searched as the start of a word. */
        val ADDRESS_WORDS = listOf("an", "co", "content", "android", "tree", "primary", "documents")

        /** The ends of the file names above, each searched as the start of a word. */
        val EXTENSIONS = listOf("cb", "cbz", "cbr", "pdf")
    }
}
