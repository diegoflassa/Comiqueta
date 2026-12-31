package dev.diegoflassa.comiqueta.home.ui.home

import android.app.Application
import android.net.Uri
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.snapshots.Snapshot
import androidx.paging.PagingData
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.config.Config
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.IObserveLibraryScanUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddFolderResult
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.domain.usecase.GetPaginatedComicsUseCase
import dev.diegoflassa.comiqueta.home.domain.usecase.LoadCategoriesUseCase
import dev.diegoflassa.comiqueta.home.domain.usecase.PaginatedComicsParams
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.anyVararg
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.UUID
import dev.diegoflassa.comiqueta.core.R as CoreR

/**
 * Covers the reducer wiring that the Home screen depends on: what the initial state looks like,
 * and which filter set each intent forwards to the paging use case.
 *
 * This suite used to be written against MockK, which is not in the version catalogue, so it never
 * compiled. It now uses mockito-kotlin like every other suite in the repo.
 */
@ExperimentalCoroutinesApi
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val application: Application = mock()
    private val config: Config = mock()
    private val getPaginatedComicsUseCase: GetPaginatedComicsUseCase = mock()
    private val loadCategoriesUseCase: LoadCategoriesUseCase = mock()
    private val addMonitoredFolderUseCase: AddMonitoredFolderUseCase = mock()
    private val enqueueSafFolderScanWorkerUseCase: IEnqueueSafFolderScanWorkerUseCase = mock()
    private val observeLibraryScanUseCase: IObserveLibraryScanUseCase = mock()

    private val categories = MutableStateFlow<List<Category>>(emptyList())

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        whenever(loadCategoriesUseCase.invoke()).thenReturn(categories)
        // The scan observer runs from init; no scan is the "no scan in flight" case.
        whenever(observeLibraryScanUseCase.invoke()).thenReturn(flowOf(null))
        whenever(getPaginatedComicsUseCase.invoke(any()))
            .thenReturn(flowOf(PagingData.empty()))

        viewModel = HomeViewModel(
            application,
            config,
            getPaginatedComicsUseCase,
            loadCategoriesUseCase,
            addMonitoredFolderUseCase,
            enqueueSafFolderScanWorkerUseCase,
            observeLibraryScanUseCase
        )
    }

    @Test
    fun `init settles on an idle state without querying comics`() =
        runTest(mainDispatcherRule.testDispatcher) {
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertThat(state.searchQuery).isEmpty()
            assertThat(state.error).isNull()
            assertThat(state.isScanningFolders).isFalse()
            assertThat(state.scanProgress).isEqualTo(0)
            // Loading the list is the screen's call, not the ViewModel's: init only wires up the
            // category and scan observers. A stray query here would double-load on every rotation.
            verify(getPaginatedComicsUseCase, never()).invoke(any())
        }

    @Test
    fun `categories emitted by the use case reach the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val loaded = listOf(
                Category(id = 1L, name = "DC Comics", createdAt = 1_000L),
                Category(id = 2L, name = "Marvel", createdAt = 2_000L)
            )
            categories.value = loaded
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.categories).containsExactlyElementsIn(loaded).inOrder()
        }

    @Test
    fun `LoadComics queries the main grid plus the two shelves`() =
        runTest(mainDispatcherRule.testDispatcher) {
            viewModel.reduce(HomeIntent.LoadComics)
            advanceUntilIdle()

            val captor = argumentCaptor<PaginatedComicsParams>()
            verify(getPaginatedComicsUseCase, times(3)).invoke(captor.capture())
            // One intent fans out into three queries: the main grid, which carries the screen's own
            // filters, and the Latest and Favorites shelves, which are always unfiltered. Pinning
            // all three catches a shelf being dropped or accidentally inheriting the grid filters.
            assertThat(captor.allValues).containsExactly(
                PaginatedComicsParams(categoryId = null, flags = emptySet(), searchQuery = ""),
                PaginatedComicsParams(flags = setOf(ComicFlags.NEW)),
                PaginatedComicsParams(flags = setOf(ComicFlags.FAVORITE))
            )
        }

    @Test
    fun `SearchComics stores the term and re-queries with it`() =
        runTest(mainDispatcherRule.testDispatcher) {
            viewModel.reduce(HomeIntent.SearchComics("batman"))
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.searchQuery).isEqualTo("batman")

            val captor = argumentCaptor<PaginatedComicsParams>()
            verify(getPaginatedComicsUseCase, times(3)).invoke(captor.capture())
            // The main grid has to carry the new term. Updating only the state would leave the grid
            // showing the unfiltered library while the search box says otherwise. The shelves stay
            // unfiltered on purpose: they are carousels, not search results.
            assertThat(captor.allValues).containsExactly(
                PaginatedComicsParams(categoryId = null, flags = emptySet(), searchQuery = "batman"),
                PaginatedComicsParams(flags = setOf(ComicFlags.NEW)),
                PaginatedComicsParams(flags = setOf(ComicFlags.FAVORITE))
            )
        }

    @Test
    fun `what is typed in the search box searches the library`() =
        runTest(mainDispatcherRule.testDispatcher) {
            typeInSearchBox("batman")
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.searchQuery).isEqualTo("batman")
            verify(getPaginatedComicsUseCase).invoke(GRID_BATMAN)
        }

    @Test
    fun `showing another list empties the search box as well as the search`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val leavingTheSearch = listOf(
                HomeIntent.ShowAllComics,
                HomeIntent.ShowFavoriteComics,
                HomeIntent.ShowNewComics,
                HomeIntent.ShowReadComics,
                HomeIntent.CategorySelected(null),
                HomeIntent.ClearSearch
            )
            for (intent in leavingTheSearch) {
                typeInSearchBox("batman")
                advanceUntilIdle()

                viewModel.reduce(intent)
                advanceUntilIdle()

                // A box still showing the old term over an unfiltered list would say the list is a search result.
                assertThat(viewModel.uiState.value.searchField.text.toString()).isEmpty()
                assertThat(viewModel.uiState.value.searchQuery).isEmpty()
            }
        }

    @Test
    fun `a category narrows the open tab, and All gives the whole tab back`() =
        runTest(mainDispatcherRule.testDispatcher) {
            viewModel.reduce(HomeIntent.ShowFavoriteComics)
            viewModel.reduce(HomeIntent.CategorySelected(MANGA))
            advanceUntilIdle()

            // The tab stayed lit while its filter was dropped, so Favorites listed comics that were no favorites.
            assertThat(viewModel.uiState.value.currentBottomNavItem).isEqualTo(BottomNavItems.FAVORITES)
            assertThat(lastListQuery())
                .isEqualTo(PaginatedComicsParams(categoryId = MANGA.id, flags = setOf(ComicFlags.FAVORITE), searchQuery = ""))

            viewModel.reduce(HomeIntent.CategorySelected(ALL))
            advanceUntilIdle()

            assertThat(lastListQuery())
                .isEqualTo(PaginatedComicsParams(categoryId = null, flags = setOf(ComicFlags.FAVORITE), searchQuery = ""))
        }

    @Test
    fun `opening another tab keeps the category`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val tabs = listOf(
                HomeIntent.ShowReadComics to setOf(ComicFlags.READ),
                HomeIntent.ShowNewComics to setOf(ComicFlags.NEW),
                HomeIntent.ShowFavoriteComics to setOf(ComicFlags.FAVORITE),
                HomeIntent.ShowAllComics to emptySet()
            )
            viewModel.reduce(HomeIntent.CategorySelected(MANGA))

            for ((tab, flags) in tabs) {
                viewModel.reduce(tab)
                advanceUntilIdle()

                assertThat(viewModel.uiState.value.selectedCategory).isEqualTo(MANGA)
                assertThat(lastListQuery())
                    .isEqualTo(PaginatedComicsParams(categoryId = MANGA.id, flags = flags, searchQuery = ""))
            }
        }

    /** The category outlives a tap on a tab now, so Home has to follow what the Categories screen does to it. */
    @Test
    fun `a category renamed elsewhere stays chosen, and a deleted one stops narrowing the list`() =
        runTest(mainDispatcherRule.testDispatcher) {
            categories.value = listOf(ALL, MANGA)
            viewModel.reduce(HomeIntent.CategorySelected(MANGA))
            advanceUntilIdle()

            val renamed = MANGA.copy(name = "Mangas")
            categories.value = listOf(ALL, renamed)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.selectedCategory).isEqualTo(renamed)

            categories.value = listOf(ALL)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.selectedCategory).isNull()
            assertThat(lastListQuery()).isEqualTo(GRID_UNFILTERED)
        }

    /** What the list under the shelves was last asked for. The shelves carry no search text, not even an empty one. */
    private fun lastListQuery(): PaginatedComicsParams {
        val captor = argumentCaptor<PaginatedComicsParams>()
        verify(getPaginatedComicsUseCase, atLeastOnce()).invoke(captor.capture())
        return captor.allValues.last { it.searchQuery != null }
    }

    /** A snapshot write outside a composition announces itself only when asked to. */
    @Test
    fun `clearing the search reloads at once, and a search still on its way does not come back`() =
        runTest(mainDispatcherRule.testDispatcher) {
            typeInSearchBox("batman")
            advanceUntilIdle()

            // Typed, and not yet seen by the search when the box is cleared. In the app the text is read on the main
            // thread as soon as it is announced, so no clear can come between reading it and searching for it.
            viewModel.uiState.value.searchField.setTextAndPlaceCursorAtEnd("batman returns")
            viewModel.reduce(HomeIntent.ClearSearch)
            Snapshot.sendApplyNotifications()
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.searchField.text.toString()).isEmpty()
            assertThat(viewModel.uiState.value.searchQuery).isEmpty()
            val asked = argumentCaptor<PaginatedComicsParams>()
            verify(getPaginatedComicsUseCase, atLeastOnce()).invoke(asked.capture())
            assertThat(asked.allValues.last { it.flags.isEmpty() }.searchQuery.orEmpty()).isEmpty()
            assertThat(asked.allValues.map { it.searchQuery }).doesNotContain("batman returns")
        }

    private fun typeInSearchBox(text: String) {
        viewModel.uiState.value.searchField.setTextAndPlaceCursorAtEnd(text)
        Snapshot.sendApplyNotifications()
    }

    @Test
    fun `repeating the same search term does not re-query`() =
        runTest(mainDispatcherRule.testDispatcher) {
            viewModel.reduce(HomeIntent.SearchComics("batman"))
            advanceUntilIdle()
            viewModel.reduce(HomeIntent.SearchComics("batman"))
            advanceUntilIdle()

            // Every keystroke reaches the reducer; without this guard an unchanged term would
            // restart paging and visibly reset the user's scroll position. Three calls is one
            // round of loading (grid + two shelves), so the second search did nothing.
            verify(getPaginatedComicsUseCase, times(3)).invoke(any())
        }

    @Test
    fun `a new search lets go of the previous query, so its late pages cannot replace the grid`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val unfiltered = MutableSharedFlow<PagingData<Comic>>()
            val batman = MutableSharedFlow<PagingData<Comic>>()
            whenever(getPaginatedComicsUseCase.invoke(GRID_UNFILTERED)).thenReturn(unfiltered)
            whenever(getPaginatedComicsUseCase.invoke(GRID_BATMAN)).thenReturn(batman)

            viewModel.reduce(HomeIntent.LoadComics)
            advanceUntilIdle()
            assertThat(unfiltered.subscriptionCount.value).isEqualTo(1)

            viewModel.reduce(HomeIntent.SearchComics("batman"))
            advanceUntilIdle()

            // A query still collected after the reload emits again on every change to the library, and the grid
            // shows whichever query wrote last - so the old one has to be let go, not just outnumbered.
            assertThat(unfiltered.subscriptionCount.value).isEqualTo(0)
            assertThat(batman.subscriptionCount.value).isEqualTo(1)
        }

    @Test
    fun `a reload is not reported as a failure to load`() =
        runTest(mainDispatcherRule.testDispatcher) {
            viewModel.effect.test {
                viewModel.reduce(HomeIntent.LoadComics)
                advanceUntilIdle()
                viewModel.reduce(HomeIntent.SearchComics("batman"))
                advanceUntilIdle()

                // The reload cancels the first load's collectors. Caught as a failure, that cancellation was
                // sent to Crashlytics and toasted as "error loading comics" on every new filter.
                expectNoEvents()
            }
        }

    @Test
    fun `ToggleFlag adds the flag then removes it on the second toggle`() =
        runTest(mainDispatcherRule.testDispatcher) {
            viewModel.uiState.test {
                assertThat(awaitItem().flags).isEmpty()

                viewModel.reduce(HomeIntent.ToggleFlag(ComicFlags.FAVORITE))
                advanceUntilIdle()
                assertThat(viewModel.uiState.value.flags)
                    .containsExactly(ComicFlags.FAVORITE)

                viewModel.reduce(HomeIntent.ToggleFlag(ComicFlags.FAVORITE))
                advanceUntilIdle()
                assertThat(viewModel.uiState.value.flags).isEmpty()

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `AddFolderClicked claims the guard and a second click is ignored`() =
        runTest(mainDispatcherRule.testDispatcher) {
            viewModel.effect.test {
                viewModel.reduce(HomeIntent.AddFolderClicked)
                advanceUntilIdle()
                assertThat(awaitItem()).isEqualTo(HomeEffect.OpenFolderPicker)
                assertThat(viewModel.uiState.value.isAddFolderInFlight).isTrue()

                viewModel.reduce(HomeIntent.AddFolderClicked)
                advanceUntilIdle()
                expectNoEvents()
                assertThat(viewModel.uiState.value.isAddFolderInFlight).isTrue()

                viewModel.reduce(HomeIntent.FolderPickerCancelled)
                advanceUntilIdle()
                assertThat(viewModel.uiState.value.isAddFolderInFlight).isFalse()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `a picked folder is kept through the add use case and starts a scan`() =
        runTest(mainDispatcherRule.testDispatcher) {
            stubMessages()
            whenever(addMonitoredFolderUseCase.invoke(FOLDER)).thenReturn(AddFolderResult.ADDED)
            whenever(enqueueSafFolderScanWorkerUseCase.invoke(null)).thenReturn(UUID.randomUUID())

            viewModel.reduce(HomeIntent.FolderSelected(pickedFolder()))
            advanceUntilIdle()

            // The folder's URI reaches the domain as a string, once; the use case keeps the access.
            verify(addMonitoredFolderUseCase).invoke(FOLDER)
            verify(enqueueSafFolderScanWorkerUseCase).invoke(null)
            assertThat(viewModel.uiState.value.isAddFolderInFlight).isFalse()
        }

    @Test
    fun `a folder whose scan cannot start is not announced as being scanned`() =
        runTest(mainDispatcherRule.testDispatcher) {
            stubMessages()
            whenever(application.getString(R.string.error_starting_scan)).thenReturn("no scan")
            whenever(addMonitoredFolderUseCase.invoke(FOLDER)).thenReturn(AddFolderResult.ADDED)
            whenever(enqueueSafFolderScanWorkerUseCase.invoke(null)).thenThrow(IllegalStateException("disk"))

            Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
                sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
                viewModel.effect.test {
                    viewModel.reduce(HomeIntent.FolderSelected(pickedFolder()))
                    advanceUntilIdle()

                    assertThat(awaitItem()).isEqualTo(HomeEffect.ShowMessage("no scan"))
                    expectNoEvents()
                }
            }
        }

    @Test
    fun `a folder whose access is refused starts no scan`() =
        runTest(mainDispatcherRule.testDispatcher) {
            stubMessages()
            whenever(addMonitoredFolderUseCase.invoke(FOLDER)).thenReturn(AddFolderResult.REFUSED)

            viewModel.reduce(HomeIntent.FolderSelected(pickedFolder()))
            advanceUntilIdle()

            verify(addMonitoredFolderUseCase).invoke(FOLDER)
            verify(enqueueSafFolderScanWorkerUseCase, never()).invoke(anyOrNull())
            assertThat(viewModel.uiState.value.isAddFolderInFlight).isFalse()
        }

    @Test
    fun `a folder inside a monitored one says so and starts no scan`() =
        runTest(mainDispatcherRule.testDispatcher) {
            stubMessages()
            whenever(application.getString(CoreR.string.common_folder_already_included)).thenReturn("already there")
            whenever(addMonitoredFolderUseCase.invoke(FOLDER)).thenReturn(AddFolderResult.ALREADY_INCLUDED)

            viewModel.effect.test {
                viewModel.reduce(HomeIntent.FolderSelected(pickedFolder()))
                advanceUntilIdle()

                assertThat(awaitItem()).isEqualTo(HomeEffect.ShowMessage("already there"))
                expectNoEvents()
            }
            verify(enqueueSafFolderScanWorkerUseCase, never()).invoke(anyOrNull())
        }

    @Test
    fun `a load that fails is told without the exception's text`() = runTest(mainDispatcherRule.testDispatcher) {
        whenever(application.getString(any())).thenReturn("not loaded")
        whenever(application.getString(any(), anyVararg())).thenAnswer { "not loaded: ${it.getArgument<Any?>(1)}" }
        whenever(getPaginatedComicsUseCase.invoke(any())).thenThrow(IllegalStateException("disk"))

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            viewModel.effect.test {
                viewModel.reduce(HomeIntent.LoadComics)
                advanceUntilIdle()

                // The two shelves; the list tells its own failure where its comics would be
                repeat(2) { assertThat(awaitItem()).isEqualTo(HomeEffect.ShowMessage("not loaded")) }
                expectNoEvents()
            }
        }
    }

    /** The folder the picker returned; the stub android.jar has no `Uri`, so it is a mock that prints as one. */
    private fun pickedFolder(): Uri = mock<Uri>().also { whenever(it.toString()).thenReturn(FOLDER) }

    /** The toasts read their text through the mocked `Application`; any text will do here. */
    private fun stubMessages() {
        whenever(application.getString(any())).thenReturn("message")
        whenever(application.getString(any(), anyVararg())).thenReturn("message")
    }

    private companion object {
        const val FOLDER = "content://com.android.externalstorage.documents/tree/primary%3AComics"

        val ALL = Category(id = Category.ALL_ID, name = Category.ALL_NAME, createdAt = 0L)
        val MANGA = Category(id = 7L, name = "Manga", createdAt = 1_000L)

        /** The main grid's query with no filter, then searching for "batman". */
        val GRID_UNFILTERED = PaginatedComicsParams(categoryId = null, flags = emptySet(), searchQuery = "")
        val GRID_BATMAN = PaginatedComicsParams(categoryId = null, flags = emptySet(), searchQuery = "batman")
    }
}
