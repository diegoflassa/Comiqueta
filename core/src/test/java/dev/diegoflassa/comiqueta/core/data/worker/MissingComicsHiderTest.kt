package dev.diegoflassa.comiqueta.core.data.worker

import android.content.Context
import android.net.Uri
import androidx.paging.PagingSource
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.database.ComicDatabase
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What the scan hides once it has walked a monitored folder (KI-08): a comic whose file is gone, and nothing else.
 * `DocumentFile` reports a failed query as an empty answer, so a comic the walk did not see is hidden only when its
 * own document does not answer and the folder itself still does. The checks are lambdas the test controls, standing
 * for the provider; the DAO is a real Room one on Robolectric's SQLite, FTS4 included, except in the two cases that
 * need it to fail. The SDK is pinned one below `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MissingComicsHiderTest {

    private lateinit var database: ComicDatabase
    private lateinit var dao: ComicsDao

    /** Everything the hider asked the provider, in order: `file:<path>` for a document, `folder` for the root. */
    private val asked = mutableListOf<String>()
    private var folderAnswers = true
    private val goneFiles = mutableSetOf<String>()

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
    fun `a comic whose file is gone is hidden and keeps its progress`() = runTest {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "Manga"))
        val akira = comic("Akira")
        val batman = comic("Batman")
        val saga = comic("Saga").copy(
            lastPage = 9, pageCount = 10, read = true, isFavorite = true, comicCategoryId = categoryId
        )
        dao.saveScannedComics(listOf(akira, batman, saga))
        goneFiles += saga.path()

        val hidden = hide(seen = setOf(akira.path(), batman.path()))

        assertThat(hidden).isEqualTo(1)
        assertThat(listedTitles()).containsExactly("Akira", "Batman")
        assertThat(dao.getComicByFilePath(saga.filePath)).isEqualTo(saga.copy(isHidden = true))
    }

    @Test
    fun `a folder that stopped answering hides nothing`() = runTest {
        val comics = listOf(comic("Akira"), comic("Batman"), comic("Saga"))
        dao.saveScannedComics(comics)
        goneFiles += comics.map { it.path() }
        folderAnswers = false

        val hidden = hide(seen = emptySet())

        assertThat(hidden).isEqualTo(0)
        assertThat(listedTitles()).containsExactly("Akira", "Batman", "Saga")
    }

    @Test
    fun `a comic the walk missed but whose file answers is kept`() = runTest {
        val akira = comic("Akira")
        val batman = comic("Batman")
        dao.saveScannedComics(listOf(akira, batman))

        val hidden = hide(seen = setOf(akira.path()))

        assertThat(hidden).isEqualTo(0)
        assertThat(listedTitles()).containsExactly("Akira", "Batman")
    }

    @Test
    fun `a comic the walk saw is never asked about`() = runTest {
        val akira = comic("Akira")
        val batman = comic("Batman")
        val saga = comic("Saga")
        dao.saveScannedComics(listOf(akira, batman, saga))

        hide(seen = setOf(akira.path(), batman.path()))

        // Only the files; the folder is asked only when something is gone, which none is here.
        assertThat(asked.filter { it.startsWith("file:") }).containsExactly("file:${saga.path()}")
    }

    @Test
    fun `only the folder that was scanned is touched`() = runTest {
        val inFolder = comic("Akira")
        val sibling = comic("Batman", tree = EXTRA)
        val elsewhere = comic("Saga", tree = OTHER)
        dao.saveScannedComics(listOf(inFolder, sibling, elsewhere))
        goneFiles += listOf(inFolder.path(), sibling.path(), elsewhere.path())

        val hidden = hide(seen = emptySet())

        assertThat(hidden).isEqualTo(1)
        assertThat(listedTitles()).containsExactly("Batman", "Saga")
    }

    @Test
    fun `a folder that lists nothing hides what is gone`() = runTest {
        val comics = listOf(comic("Akira"), comic("Batman"), comic("Saga"))
        dao.saveScannedComics(comics)
        goneFiles += comics.map { it.path() }

        val hidden = hide(seen = emptySet())

        assertThat(hidden).isEqualTo(3)
        assertThat(listedTitles()).isEmpty()
    }

    @Test
    fun `the folder is asked once, after every file`() = runTest {
        val comics = listOf(comic("Akira"), comic("Batman"), comic("Saga"))
        dao.saveScannedComics(comics)
        goneFiles += comics.map { it.path() }

        hide(seen = emptySet())

        assertThat(asked).hasSize(4)
        assertThat(asked.dropLast(1)).containsExactlyElementsIn(comics.map { "file:${it.path()}" })
        assertThat(asked.last()).isEqualTo("folder")
    }

    @Test
    fun `more than 500 comics are hidden in one scan`() = runTest {
        val comics = (1..1_200).map { comic("Issue $it") }
        dao.saveScannedComics(comics)
        goneFiles += comics.map { it.path() }

        val hidden = hide(seen = emptySet())

        assertThat(hidden).isEqualTo(1_200)
        assertThat(count()).isEqualTo(0)
    }

    @Test
    fun `a comic that is already hidden is not asked about again`() = runTest {
        val akira = comic("Akira")
        dao.saveScannedComics(listOf(akira))
        goneFiles += akira.path()
        assertThat(hide(seen = emptySet())).isEqualTo(1)
        asked.clear()

        val hiddenAgain = hide(seen = emptySet())

        assertThat(hiddenAgain).isEqualTo(0)
        assertThat(asked).isEmpty()
    }

    @Test
    fun `a failure is reported and hides nothing`() = runTest {
        val failing: ComicsDao = mock()
        whenever(failing.visibleFilePathsUnder(any())).doSuspendableAnswer { throw IllegalStateException("disk gone") }
        val crashlytics: FirebaseCrashlytics = mock()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { firebase ->
            firebase.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)

            val hidden = MissingComicsHider(failing).hideMissing(FOLDER.toUri(), emptySet(), { true }, { false })

            assertThat(hidden).isEqualTo(0)
        }

        verify(crashlytics).recordException(any())
        verify(failing, never()).hideComics(any())
    }

    @Test
    fun `a cancellation is rethrown`() = runTest {
        val cancelled: ComicsDao = mock()
        whenever(cancelled.visibleFilePathsUnder(any())).doSuspendableAnswer { throw CancellationException("stopped") }

        val thrown = runCatching {
            MissingComicsHider(cancelled).hideMissing(FOLDER.toUri(), emptySet(), { true }, { false })
        }.exceptionOrNull()

        assertThat(thrown).isInstanceOf(CancellationException::class.java)
        verify(cancelled, never()).hideComics(any())
    }

    /** Runs the hider on the folder `COMICS` with the provider's answers this test set, recording what it asked. */
    private suspend fun hide(seen: Set<String>): Int = MissingComicsHider(dao).hideMissing(
        folder = FOLDER.toUri(),
        seen = seen,
        folderAnswers = {
            asked += "folder"
            folderAnswers
        },
        fileExists = {
            asked += "file:$it"
            it.toString() !in goneFiles
        }
    )

    private suspend fun count(): Int = dao.getComicsCountByCriteriaFlow(null, null, null, null, null).first()

    /** The titles the library page lists, after checking that its count is of as many. */
    private suspend fun listedTitles(): List<String?> {
        val page = dao.getComicsPagingSource(null, null, null, null, null)
            .load(PagingSource.LoadParams.Refresh(key = null, loadSize = 2_000, placeholdersEnabled = false))
        val titles = (page as PagingSource.LoadResult.Page).data.map { it.title }
        assertThat(count()).isEqualTo(titles.size)
        return titles
    }

    private fun ComicEntity.path(): String = filePath.toString()

    private fun String.toUri(): Uri = Uri.parse(this)

    private fun comic(title: String, tree: String = COMICS): ComicEntity {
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

    private companion object {
        const val PICKER = "content://com.android.externalstorage.documents"
        const val COMICS = "primary%3AComics"
        const val EXTRA = "primary%3AComicsExtra"
        const val OTHER = "primary%3AOther"
        const val FOLDER = "$PICKER/tree/$COMICS"
    }
}
