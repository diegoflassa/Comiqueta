package dev.diegoflassa.comiqueta.core.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.database.dao.CategoryDao
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.AuthorCount
import dev.diegoflassa.comiqueta.core.data.preferences.InMemoryPreferencesDataStore
import dev.diegoflassa.comiqueta.core.data.preferences.PreferencesKeys
import dev.diegoflassa.comiqueta.core.domain.model.AuthorStat
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import java.io.IOException

/**
 * The statistics are twelve sources combined by position. Each source here holds its own figure, and each test changes
 * one and expects only what that source feeds to change, so a source left out or wired into another field fails.
 */
class ComicsRepositoryStatsTest {

    private val total = MutableStateFlow(100)
    private val read = MutableStateFlow(2)
    private val inProgress = MutableStateFlow(3)
    private val favorites = MutableStateFlow(4)
    private val categories = MutableStateFlow(5)
    private val cbz = MutableStateFlow(6)
    private val cbr = MutableStateFlow(7)
    private val cb7 = MutableStateFlow(8)
    private val cbt = MutableStateFlow(9)
    private val pdf = MutableStateFlow(10)
    private val topAuthors = MutableStateFlow(listOf(AuthorCount("First Author", 14), AuthorCount(null, 13)))
    private val preferences = InMemoryPreferencesDataStore()

    private val comicsDao = mock<ComicsDao> {
        on { getComicsCountByCriteriaFlow(null, null, null, null, null) } doReturn total
        on { getComicsCountByCriteriaFlow(null, true, null, null, null) } doReturn favorites
        on { getReadCount() } doReturn read
        on { getInProgressCount() } doReturn inProgress
        on { getCbzCount() } doReturn cbz
        on { getCbrCount() } doReturn cbr
        on { getCb7Count() } doReturn cb7
        on { getCbtCount() } doReturn cbt
        on { getPdfCount() } doReturn pdf
        on { getTopAuthors(5) } doReturn topAuthors
    }
    private val categoryDao = mock<CategoryDao> {
        on { getUserCategoryCount() } doReturn categories
    }

    private val initial = CollectionStats(
        totalComics = 100,
        readComics = 2,
        inProgressComics = 3,
        unreadComics = 95,
        favoriteComics = 4,
        totalCategories = 5,
        cbzCount = 6,
        cbrCount = 7,
        cb7Count = 8,
        cbtCount = 9,
        pdfCount = 10,
        lastScanTotalFiles = 11,
        lastScanProcessedComics = 12,
        topAuthors = listOf(AuthorStat("First Author", 14), AuthorStat("Unknown", 13))
    )

    @Before
    fun setUp() = runTest {
        preferences.edit {
            it[PreferencesKeys.LAST_SCAN_TOTAL_FILES] = 11
            it[PreferencesKeys.LAST_SCAN_PROCESSED_COMICS] = 12
        }
    }

    @Test
    fun `every figure comes from its own source, and unread is what is neither read nor in progress`() = runTest {
        assertThat(repository().getCollectionStats().first()).isEqualTo(initial)
    }

    @Test
    fun `a change in the total reaches the total and the unread`() =
        assertReaches(initial.copy(totalComics = 200, unreadComics = 195)) { total.value = 200 }

    @Test
    fun `a change in the read count reaches the read and the unread`() =
        assertReaches(initial.copy(readComics = 20, unreadComics = 77)) { read.value = 20 }

    @Test
    fun `a change in the in-progress count reaches the in progress and the unread`() =
        assertReaches(initial.copy(inProgressComics = 30, unreadComics = 68)) { inProgress.value = 30 }

    @Test
    fun `a change in the favorites reaches the favorites`() =
        assertReaches(initial.copy(favoriteComics = 40)) { favorites.value = 40 }

    @Test
    fun `a change in the categories reaches the categories`() =
        assertReaches(initial.copy(totalCategories = 50)) { categories.value = 50 }

    @Test
    fun `a change in the CBZ count reaches the CBZ count`() =
        assertReaches(initial.copy(cbzCount = 60)) { cbz.value = 60 }

    @Test
    fun `a change in the CBR count reaches the CBR count`() =
        assertReaches(initial.copy(cbrCount = 70)) { cbr.value = 70 }

    @Test
    fun `a change in the CB7 count reaches the CB7 count`() =
        assertReaches(initial.copy(cb7Count = 80)) { cb7.value = 80 }

    @Test
    fun `a change in the CBT count reaches the CBT count`() =
        assertReaches(initial.copy(cbtCount = 90)) { cbt.value = 90 }

    @Test
    fun `a change in the PDF count reaches the PDF count`() =
        assertReaches(initial.copy(pdfCount = 101)) { pdf.value = 101 }

    @Test
    fun `a change in the saved scan figures reaches both of them`() =
        assertReaches(initial.copy(lastScanTotalFiles = 110, lastScanProcessedComics = 120)) {
            preferences.edit {
                it[PreferencesKeys.LAST_SCAN_TOTAL_FILES] = 110
                it[PreferencesKeys.LAST_SCAN_PROCESSED_COMICS] = 120
            }
        }

    @Test
    fun `a change in the top authors reaches the list`() =
        assertReaches(initial.copy(topAuthors = listOf(AuthorStat("Second Author", 15)))) {
            topAuthors.value = listOf(AuthorCount("Second Author", 15))
        }

    @Test
    fun `preferences that cannot be read count as no scan, and the rest is still reported`() = runTest {
        val unreadable = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow { throw IOException("unreadable") }

            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
                throw IOException("unreadable")
        }

        assertThat(repository(unreadable).getCollectionStats().first())
            .isEqualTo(initial.copy(lastScanTotalFiles = 0, lastScanProcessedComics = 0))
    }

    private fun repository(dataStore: DataStore<Preferences> = preferences) =
        ComicsRepository(mock(), comicsDao, categoryDao, dataStore)

    /** Collects once, makes [change], and expects the next emission to be [expected]. */
    private fun assertReaches(expected: CollectionStats, change: suspend () -> Unit) = runTest {
        repository().getCollectionStats().test {
            assertThat(awaitItem()).isEqualTo(initial)

            change()

            assertThat(awaitItem()).isEqualTo(expected)
        }
    }
}
