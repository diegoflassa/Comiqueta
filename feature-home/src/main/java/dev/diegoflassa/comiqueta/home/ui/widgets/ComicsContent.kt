package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import kotlin.math.roundToInt

/** Whether one comic section is unfolded. Saved, or opening a comic and coming back would unfold them all. */
internal class ComicSectionState(isExpanded: Boolean = true) {
    var isExpanded by mutableStateOf(isExpanded)

    companion object {
        val Saver = Saver<ComicSectionState, Boolean>(save = { it.isExpanded }, restore = { ComicSectionState(it) })
    }
}

/** What every part of the page shares: where a tile sends what it asks, whether it takes a tap, the window and its fold. */
internal class ComicPage(
    val onIntent: (HomeIntent) -> Unit,
    val isEnabled: Boolean,
    val windowLayout: WindowLayout,
    val fold: PageFold?,
)

/**
 * Home's page: one grid that holds the search box, the shelves, the category tabs and the comics, which a list shows
 * one to a row. Changing the view keeps the same items in the same order, and so the same place in them.
 */
@Composable
internal fun ComicsContent(
    state: HomeContentState,
    modifier: Modifier = Modifier,
    windowLayout: WindowLayout = LocalWindowLayout.current,
    onIntent: ((HomeIntent) -> Unit)? = null,
) {
    val uiState = state.uiState
    // One guard for opening a comic, whichever list or shelf it is in: two comics inside one window would push two
    // viewers (UI_RULES §19).
    val openComicGuard = rememberBounceGuard("[Comiqueta][Home] Open comic")
    var gridLeft by remember { mutableIntStateOf(0) }
    val page = ComicPage(
        onIntent = { intent ->
            if (intent is HomeIntent.ComicSelected) openComicGuard.run { onIntent?.invoke(intent) } else onIntent?.invoke(intent)
        },
        isEnabled = !openComicGuard.isLocked,
        windowLayout = windowLayout,
        fold = pageFold(windowLayout, gridLeft),
    )
    val latestSection = rememberSaveable(saver = ComicSectionState.Saver) { ComicSectionState() }
    val favoriteSection = rememberSaveable(saver = ComicSectionState.Saver) { ComicSectionState() }
    val allSection = rememberSaveable(saver = ComicSectionState.Saver) { ComicSectionState() }
    val columns = rememberComicColumns(uiState.viewMode == ViewMode.LIST, windowLayout, gridLeft)

    LazyVerticalGrid(
        columns = columns,
        modifier = modifier
            .fillMaxSize()
            .onPlaced { gridLeft = it.positionInWindow().x.roundToInt() },
        contentPadding = PaddingValues(
            start = windowLayout.sideMargin,
            end = windowLayout.sideMargin,
            bottom = ComicGridGap
        ),
        verticalArrangement = Arrangement.spacedBy(ComicGridGap),
        horizontalArrangement = columns,
    ) {
        searchItem(uiState.searchField, page)

        if (uiState.showsShelves) {
            shelves(
                latest = ComicShelf(R.string.latest_comics_section_title, state.latestComics, latestSection),
                favorites = ComicShelf(R.string.favorite_comics_section_title, state.favoriteComics, favoriteSection),
                fold = page.fold,
                page = page
            )
        }

        if (uiState.categories.isNotEmpty()) {
            acrossPage("categories", page) {
                CategoriesSection(
                    categories = uiState.categories,
                    selectedCategory = uiState.selectedCategory,
                    onCategoryClicked = { category -> page.onIntent(HomeIntent.CategorySelected(category)) },
                    contentPadding = PaddingValues(horizontal = page.windowLayout.sideMargin)
                )
            }
        }

        allComicsSection(state, allSection, page)
    }
}

/**
 * The search box's row. In a window wider than tall the box is in HomeTopBar. Its place here stays, empty, so that the
 * comics keep their numbers in the grid and turning the phone finds the page where it was.
 */
private fun LazyGridScope.searchItem(searchField: TextFieldState, page: ComicPage) {
    insideMargins("search") {
        if (!page.windowLayout.isLandscape) {
            ComicSearchField(
                state = searchField,
                modifier = Modifier
                    .padding(top = ComicGridGap)
                    .endingBefore(page.fold, page.windowLayout.sideMargin),
                onClear = { page.onIntent(HomeIntent.ClearSearch) }
            )
        }
    }
}

/** The grid's columns for this window; a hinge is handed over in the grid's own pixels. */
@Composable
private fun rememberComicColumns(isList: Boolean, windowLayout: WindowLayout, gridLeft: Int): ComicColumns {
    val margin = windowLayout.sideMargin
    val marginPx = with(LocalDensity.current) { margin.roundToPx() }
    val hinge = (windowLayout.fold as? Fold.Book)?.hinge?.translate(-gridLeft - marginPx, 0)
    return remember(isList, margin, hinge) { ComicColumns(isList = isList, hingeMargin = margin, hinge = hinge) }
}

/** An item across every column, between the page's margins. */
internal fun LazyGridScope.insideMargins(key: String, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = key) { content() }
}

/**
 * An item across every column that reaches past the page's margins, for what keeps a side padding of its own, or
 * scrolls from one edge to the other.
 */
internal fun LazyGridScope.acrossPage(key: String, page: ComicPage, content: @Composable () -> Unit) {
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = key) {
        Box(modifier = Modifier.acrossMargins(page.windowLayout.sideMargin)) { content() }
    }
}

private fun Modifier.acrossMargins(margin: Dp) = layout { measurable, constraints ->
    val past = margin.roundToPx()
    val width = constraints.maxWidth + past * 2
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-past, 0) }
}

/**
 * The shelves are Home's own: on another tab, or over a search, they would push down what was asked for. A chosen
 * category keeps them, because its tabs stand under the shelves and would jump away from the finger.
 */
internal val HomeUIState.showsShelves: Boolean
    get() = currentBottomNavItem == BottomNavItems.HOME && searchQuery.isBlank()
