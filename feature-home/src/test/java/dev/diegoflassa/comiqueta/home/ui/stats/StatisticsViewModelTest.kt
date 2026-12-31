package dev.diegoflassa.comiqueta.home.ui.stats

import android.util.Log
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.AuthorStat
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.GetCollectionStatsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import timber.log.Timber

/**
 * Until the stats arrive the screen says it is loading (KI-TBD #75): it used to start on zeros, as if the library were
 * empty. In a release log the line that says they arrived tells an empty library apart from a load that never answered.
 * Stats that could not be read can be read again, with one collection alive at a time.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModelTest {

    private val logged = mutableListOf<Pair<Int, String>>()

    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            logged += priority to message
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        Timber.plant(tree)
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
        Dispatchers.resetMain()
    }

    @Test
    fun `loaded stats are logged as counts at a level release keeps, without the author names`() = runTest {
        val stats = CollectionStats(
            totalComics = 7,
            readComics = 2,
            inProgressComics = 1,
            unreadComics = 4,
            favoriteComics = 3,
            totalCategories = 5,
            cbzCount = 6,
            cbrCount = 1,
            lastScanTotalFiles = 9,
            lastScanProcessedComics = 8,
            topAuthors = listOf(AuthorStat(name = "Some Author", count = 7))
        )
        val repository = mock<IComicsRepository> { on { getCollectionStats() } doReturn flowOf(stats) }

        val viewModel = StatisticsViewModel(GetCollectionStatsUseCase(repository))
        assertThat(viewModel.uiState.value).isEqualTo(StatisticsUIState.Loading)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(StatisticsUIState.Success(stats))
        assertThat(logged).contains(
            Log.INFO to "[Comiqueta][Statistics] stats loaded: total=7 read=2 inProgress=1 unread=4 favorites=3 " +
                "categories=5 cbz=6 cbr=1 cb7=0 cbt=0 pdf=0 lastScanFiles=9 lastScanComics=8 authors=1"
        )
        assertThat(logged.filter { "Some Author" in it.second }).isEmpty()
    }

    @Test
    fun `a load that fails shows an error that carries no exception text`() = runTest {
        val repository = mock<IComicsRepository> {
            on { getCollectionStats() } doReturn flow { throw IllegalStateException("disk I/O error") }
        }
        val crashlytics = mock<FirebaseCrashlytics>()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
            val viewModel = StatisticsViewModel(GetCollectionStatsUseCase(repository))
            advanceUntilIdle()

            assertThat(viewModel.uiState.value).isInstanceOf(StatisticsUIState.Error::class.java)
            assertThat(viewModel.uiState.value.toString()).doesNotContain("disk I/O error")
        }
        verify(crashlytics).recordException(any())
    }

    @Test
    fun `Retry after a failure loads again, and only one collection stays`() = runTest {
        var started = 0
        var alive = 0
        val answers = flow {
            started++
            alive++
            try {
                check(started > 1) { "unreadable" }
                emit(CollectionStats(totalComics = 3))
                awaitCancellation()
            } finally {
                alive--
            }
        }
        val repository = mock<IComicsRepository> { on { getCollectionStats() } doReturn answers }

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            val viewModel = StatisticsViewModel(GetCollectionStatsUseCase(repository))
            advanceUntilIdle()
            assertThat(viewModel.uiState.value).isEqualTo(StatisticsUIState.Error)

            viewModel.onIntent(StatisticsIntent.Retry)
            assertThat(viewModel.uiState.value).isEqualTo(StatisticsUIState.Loading)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value).isEqualTo(StatisticsUIState.Success(CollectionStats(totalComics = 3)))

            viewModel.onIntent(StatisticsIntent.Retry)
            viewModel.onIntent(StatisticsIntent.Retry)
            advanceUntilIdle()
            assertThat(alive).isEqualTo(1)
        }
    }
}
