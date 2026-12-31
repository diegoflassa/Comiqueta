package dev.diegoflassa.comiqueta.home.ui.home

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.R as CoreR
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags
import dev.diegoflassa.comiqueta.core.domain.usecase.IObserveLibraryScanUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveComicsShownAsGridUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetComicsShownAsGridUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.domain.usecase.GetPaginatedComicsUseCase
import dev.diegoflassa.comiqueta.home.domain.usecase.LoadCategoriesUseCase
import dev.diegoflassa.comiqueta.home.domain.usecase.PaginatedComicsParams
import dev.diegoflassa.comiqueta.home.ui.widgets.HomeBottomAppBarTestTags
import dev.diegoflassa.comiqueta.home.util.FakeAppPreferencesRepository
import java.io.IOException
import java.time.Duration
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Home's list over a library that answers when the test says so: slowly, with nothing, with a failure. Home used to
 * clear its loading mark before the first page came, so a cold start could say "Nothing here yet!" over a full
 * library, and a library that could not be read looked like an empty one.
 *
 * The whole screen with its real ViewModels; only the use case that reads the library is replaced.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class HomeScreenListStateTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val application: Application = ApplicationProvider.getApplicationContext()
    private val library = FakeLibrary()
    private val getPaginatedComics = mock<GetPaginatedComicsUseCase>()
    private val viewModel by lazy { newViewModel() }

    @Test
    fun `the first page on its way is loading, never an empty library`() {
        show()
        assertLoading()

        library.answer(EVERYTHING, listOf(AKIRA))

        assertComic(AKIRA)
        composeRule.onNodeWithTag(HomeScreenTestTags.LOADING).assertDoesNotExist()
    }

    @Test
    fun `a library with nothing in it says so once it has answered`() {
        show()

        library.answer(EVERYTHING, emptyList())

        composeRule.waitForIdle()
        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeScreenTestTags.LOADING).assertDoesNotExist()
    }

    @Test
    fun `a library that cannot be read says so, and Retry reads it again`() {
        show()

        library.fail(EVERYTHING)
        assertLoadError()

        composeRule.onNodeWithText(application.getString(CoreR.string.common_retry)).performClick()
        assertLoading()

        library.answer(EVERYTHING, listOf(AKIRA))
        assertComic(AKIRA)
        composeRule.onNodeWithTag(HomeScreenTestTags.LOAD_ERROR).assertDoesNotExist()
    }

    /** The failure was caught after the paging cache, whose own scope it had already brought down: the app closed. */
    @Test
    fun `a query that cannot even start is told in the list, and Retry starts it again`() {
        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            library.startFailure = IllegalStateException("disk")
            show()
            assertLoadError()

            library.startFailure = null
            composeRule.onNodeWithText(application.getString(CoreR.string.common_retry)).performClick()
            assertLoading()

            library.answer(EVERYTHING, listOf(AKIRA))
            assertComic(AKIRA)
        }
    }

    @Test
    fun `a slow tab ends up loading, without the comics of the tab before it`() {
        show()
        library.answer(EVERYTHING, listOf(AKIRA))
        assertComic(AKIRA)

        viewModel.reduce(HomeIntent.ShowFavoriteComics)
        composeRule.mainClock.advanceTimeBy(1_000)

        assertLoading()
        composeRule.onNodeWithText(AKIRA.title.orEmpty()).assertDoesNotExist()

        library.answer(FAVORITES, emptyList())
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertIsDisplayed()
    }

    /** An answer of the old filter that comes late must neither show under the new one nor end its loading. */
    @Test
    fun `the tab before is no answer for the one just opened`() {
        show()
        viewModel.reduce(HomeIntent.ShowFavoriteComics)
        composeRule.waitForIdle()
        library.answer(FAVORITES, emptyList())
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertIsDisplayed()

        viewModel.reduce(HomeIntent.ShowReadComics)
        assertLoading()

        library.answer(EVERYTHING, listOf(AKIRA))
        assertLoading()

        library.answer(READ, listOf(MONSTER))
        assertComic(MONSTER)
    }

    /** A scan saves comic after comic, and each one has every list read again. */
    @Test
    fun `an empty tab keeps its message while the library is read again`() {
        show()
        viewModel.reduce(HomeIntent.ShowFavoriteComics)
        composeRule.waitForIdle()
        library.answer(FAVORITES, emptyList())
        composeRule.waitForIdle()

        library.change(FAVORITES)

        composeRule.waitForIdle()
        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeScreenTestTags.LOADING).assertDoesNotExist()
    }

    @Test
    fun `a refresh that fails leaves the comics there and offers Retry in a message`() {
        show()
        library.answer(EVERYTHING, listOf(AKIRA))
        assertComic(AKIRA)

        library.change(EVERYTHING)
        composeRule.waitForIdle()
        library.fail(EVERYTHING)

        assertComic(AKIRA)
        composeRule.onNodeWithTag(HomeScreenTestTags.LOAD_ERROR).assertDoesNotExist()
        composeRule.onNodeWithText(application.getString(R.string.error_loading_comics_message)).assertIsDisplayed()

        composeRule.onNodeWithText(application.getString(CoreR.string.common_retry)).performClick()
        composeRule.waitForIdle()
        library.answer(EVERYTHING, listOf(AKIRA, MONSTER))

        assertComic(MONSTER)
        composeRule.onNodeWithText(application.getString(R.string.error_loading_comics_message)).assertDoesNotExist()
    }

    @Test
    fun `coming back to Home finds the list where it was left`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Home() }
        library.answer(EVERYTHING, List(40) { comic("Volume $it") })
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToIndexAction()).onFirst().performScrollToNode(hasText("Volume 30"))
        composeRule.onNodeWithText("Volume 30").assertIsDisplayed()

        restoration.emulateSavedInstanceStateRestore()

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Volume 30").assertIsDisplayed()
    }

    /** A turn composes the page anew, with the rail beside it or without, and the search box in another place. */
    @Test
    fun `turning the phone there and back keeps the tab, the search and the place in the list`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Home() }
        viewModel.reduce(HomeIntent.ShowReadComics)
        composeRule.onNode(hasSetTextAction()).performTextInput("Vol")
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(2))
        composeRule.waitForIdle()
        library.answer(READ.copy(searchQuery = "Vol"), List(40) { comic("Volume $it") })
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToIndexAction()).onFirst().performScrollToIndex(20)
        val onTop = firstVolumeShown()

        listOf(SIDEWAYS, UPRIGHT).forEach { turned ->
            window = turned
            restoration.emulateSavedInstanceStateRestore()
            composeRule.waitForIdle()

            assertThat(firstVolumeShown()).isEqualTo(onTop)
            composeRule.onNodeWithTag(HomeBottomAppBarTestTags.READ).assertIsSelected()
            // Upright the box scrolls away with the page; sideways it is on top of it
            if (turned == UPRIGHT) composeRule.onAllNodes(hasScrollToIndexAction()).onFirst().performScrollToIndex(0)
            composeRule.onNode(hasSetTextAction() and hasText("Vol")).assertIsDisplayed()
        }
    }

    private fun firstVolumeShown(): Int = (0 until 40).first { volume ->
        composeRule.onAllNodesWithText("Volume $volume").fetchSemanticsNodes().any { !it.boundsInRoot.isEmpty }
    }

    private fun show() = composeRule.setContent { Home() }

    /** Read when Home is composed, so a turn takes it with the state it restores. */
    private var window = UPRIGHT

    @Composable
    private fun Home() {
        CompositionLocalProvider(LocalWindowLayout provides window) {
            ComiquetaThemeContent {
                HomeScreen(
                    navigationViewModel = navigation,
                    homeViewModel = viewModel,
                    organizingViewModel = organizing,
                    layoutViewModel = layout
                )
            }
        }
    }

    private fun assertLoading() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(HomeScreenTestTags.LOADING).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertDoesNotExist()
    }

    private fun assertLoadError() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(HomeScreenTestTags.LOAD_ERROR).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeScreenTestTags.EMPTY_STATE).assertDoesNotExist()
    }

    private fun assertComic(comic: Comic) {
        composeRule.waitForIdle()
        composeRule.onNodeWithText(comic.title.orEmpty()).assertIsDisplayed()
    }

    private fun newViewModel(): HomeViewModel {
        whenever(getPaginatedComics.invoke(any())).thenAnswer { library.pages(it.getArgument(0)) }
        val categories = mock<LoadCategoriesUseCase> { on { invoke() } doReturn flowOf(emptyList()) }
        val scan = mock<IObserveLibraryScanUseCase> { on { invoke() } doReturn flowOf(null) }
        return HomeViewModel(application, mock(), getPaginatedComics, categories, mock(), mock(), scan)
    }

    private val navigation = NavigationViewModel()
    private val organizing = ComicOrganizingViewModel(mock(), mock())
    private val layout = FakeAppPreferencesRepository().let {
        HomeLayoutViewModel(ObserveComicsShownAsGridUseCase(it), SetComicsShownAsGridUseCase(it))
    }

    private companion object {
        val UPRIGHT = WindowLayout(WidthClass.COMPACT, HeightClass.EXPANDED, isLandscape = false)
        val SIDEWAYS = WindowLayout(WidthClass.EXPANDED, HeightClass.COMPACT, isLandscape = true)

        val EVERYTHING = PaginatedComicsParams(searchQuery = "")
        val FAVORITES = PaginatedComicsParams(flags = setOf(ComicFlags.FAVORITE), searchQuery = "")
        val READ = PaginatedComicsParams(flags = setOf(ComicFlags.READ), searchQuery = "")

        val AKIRA = comic("Akira")
        val MONSTER = comic("Monster")

        fun comic(title: String) = Comic(filePath = "content://comics/$title.cbz", title = title)
    }
}

/** A library whose every page waits for the test. The shelves, which carry no search text, answer empty at once. */
private class FakeLibrary {

    var startFailure: Exception? = null

    private val waiting = mutableMapOf<PaginatedComicsParams, CompletableDeferred<List<Comic>>>()
    private val sources = mutableMapOf<PaginatedComicsParams, PagingSource<Int, Comic>>()

    fun pages(query: PaginatedComicsParams) = flow {
        startFailure?.takeIf { query.searchQuery != null }?.let { throw it }
        Pager(PagingConfig(pageSize = 60)) { Source(query).also { sources[query] = it } }.flow.collect { emit(it) }
    }

    /** Answers the page being waited for; what is asked after it waits for the next answer. */
    fun answer(query: PaginatedComicsParams, comics: List<Comic>) {
        waiting.getOrPut(query) { CompletableDeferred() }.complete(comics)
    }

    fun fail(query: PaginatedComicsParams) {
        waiting.getOrPut(query) { CompletableDeferred() }.completeExceptionally(IOException("disk"))
    }

    /** The library changed: whatever [query] listed is read again. */
    fun change(query: PaginatedComicsParams) {
        waiting.remove(query)
        sources.getValue(query).invalidate()
    }

    private inner class Source(private val query: PaginatedComicsParams) : PagingSource<Int, Comic>() {

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Comic> {
            if (query.searchQuery == null) return LoadResult.Page(emptyList(), prevKey = null, nextKey = null)
            val answer = waiting.getOrPut(query) { CompletableDeferred() }
            return try {
                LoadResult.Page(answer.await(), prevKey = null, nextKey = null)
            } catch (failure: IOException) {
                waiting.remove(query, answer)
                LoadResult.Error(failure)
            }
        }

        override fun getRefreshKey(state: PagingState<Int, Comic>): Int? = null
    }
}
