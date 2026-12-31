package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.ui.home.COMIC_COVER_ASPECT_RATIO
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeListState
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import dev.diegoflassa.comiqueta.home.ui.home.rememberPreviewLazyPagingItems

private const val COMPACT_GRID_COLUMNS = 3
private const val MEDIUM_GRID_COLUMNS = 4
private const val EXPANDED_GRID_COLUMNS = 5
private const val LOADING_HEIGHT_FRACTION = 0.5f
private val MediumWindowMinWidth = 600.dp
private val ExpandedWindowMinWidth = 840.dp

/** Whether one comic section is unfolded. Saved, or opening a comic and coming back would unfold them all. */
private class ComicSectionState(isExpanded: Boolean = true) {
    var isExpanded by mutableStateOf(isExpanded)

    companion object {
        val Saver = Saver<ComicSectionState, Boolean>(save = { it.isExpanded }, restore = { ComicSectionState(it) })
    }
}

/** Where a tile sends what it asks, and whether it takes a tap. */
private class ComicActions(val onIntent: (HomeIntent) -> Unit, val isEnabled: Boolean)

@Composable
internal fun ComicsContent(
    state: HomeContentState,
    modifier: Modifier = Modifier,
    onIntent: ((HomeIntent) -> Unit)? = null,
) {
    val uiState = state.uiState
    // One guard for opening a comic, whichever list or shelf it is in: two comics inside one window would push two
    // viewers (UI_RULES §19).
    val openComicGuard = rememberBounceGuard("[Comiqueta][Home] Open comic")
    val actions = ComicActions(
        onIntent = { intent ->
            if (intent is HomeIntent.ComicSelected) openComicGuard.run { onIntent?.invoke(intent) } else onIntent?.invoke(intent)
        },
        isEnabled = !openComicGuard.isLocked,
    )
    val latestSection = rememberSaveable(saver = ComicSectionState.Saver) { ComicSectionState() }
    val favoriteSection = rememberSaveable(saver = ComicSectionState.Saver) { ComicSectionState() }
    val allSection = rememberSaveable(saver = ComicSectionState.Saver) { ComicSectionState() }
    val gridColumnCount = currentGridColumnCount()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item { ComicSearchField(state = uiState.searchField) }

        if (uiState.showsShelves) {
            comicShelf(R.string.latest_comics_section_title, state.latestComics, latestSection, actions)
            comicShelf(R.string.favorite_comics_section_title, state.favoriteComics, favoriteSection, actions)
        }

        if (uiState.categories.isNotEmpty()) {
            item { // Categories Section
                CategoriesSection(
                    categories = uiState.categories,
                    selectedCategory = uiState.selectedCategory,
                    onCategoryClicked = { category ->
                        onIntent?.invoke(HomeIntent.CategorySelected(category))
                    }
                )
            }
        }

        allComicsSection(state, allSection, actions, gridColumnCount)

        item {
            Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
        }
    }
}

/**
 * The shelves are Home's own: on another tab, or over a search, they would push down what was asked for. A chosen
 * category keeps them, because its tabs stand under the shelves and would jump away from the finger.
 */
internal val HomeUIState.showsShelves: Boolean
    get() = currentBottomNavItem == BottomNavItems.HOME && searchQuery.isBlank()

/** A shelf of covers under its header, left out while its list is empty. */
private fun LazyListScope.comicShelf(
    @StringRes title: Int,
    comics: LazyPagingItems<Comic>,
    section: ComicSectionState,
    actions: ComicActions,
) {
    if (comics.itemCount == 0) return
    item {
        SectionHeader(
            title = stringResource(title),
            isExpanded = section.isExpanded,
            onHeaderClick = { section.isExpanded = !section.isExpanded },
            currentViewMode = ViewMode.GRID
        )
    }
    if (section.isExpanded) {
        item {
            HorizontalComicsRow(comics = comics, itemsEnabled = actions.isEnabled, onIntent = actions.onIntent)
            Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled()))
        }
    }
}

/** Under the category tabs: what the list has to say, or its comics. */
private fun LazyListScope.allComicsSection(
    state: HomeContentState,
    section: ComicSectionState,
    actions: ComicActions,
    gridColumnCount: Int,
) {
    when (state.listState) {
        HomeListState.LOAD_ERROR -> item {
            LoadErrorContent(onRetry = { actions.onIntent(HomeIntent.RetryLoadComics) })
        }

        HomeListState.EMPTY_LIBRARY, HomeListState.EMPTY_TAB -> item {
            EmptyStateContent(
                modifier = Modifier.testTag(HomeScreenTestTags.EMPTY_STATE),
                tab = state.uiState.currentBottomNavItem,
                addFolderInFlight = state.uiState.isAddFolderInFlight,
                onIntent = actions.onIntent
            )
        }

        HomeListState.LOADING, HomeListState.NO_RESULTS, HomeListState.CONTENT -> {
            item { AllComicsHeader(state.uiState, section, actions) }
            if (section.isExpanded) comicsUnderHeader(state, actions, gridColumnCount)
        }
    }
}

/** "All comics", a tab's own comics, or the results of a search or a category. */
@Composable
private fun AllComicsHeader(uiState: HomeUIState, section: ComicSectionState, actions: ComicActions) {
    SectionHeader(
        title = if (uiState.isFiltered) {
            uiState.chosenCategory?.name ?: stringResource(R.string.results_section_title)
        } else {
            stringResource(uiState.currentBottomNavItem.listTitle)
        },
        isExpanded = section.isExpanded,
        showGridListOption = true,
        onHeaderClick = { section.isExpanded = !section.isExpanded },
        currentViewMode = uiState.viewMode
    ) { newViewMode -> actions.onIntent(HomeIntent.ViewModeChanged(newViewMode)) }
}

private fun LazyListScope.comicsUnderHeader(state: HomeContentState, actions: ComicActions, gridColumnCount: Int) {
    when {
        state.listState == HomeListState.LOADING -> item {
            Box(modifier = Modifier.fillParentMaxHeight(LOADING_HEIGHT_FRACTION), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.testTag(HomeScreenTestTags.LOADING))
            }
        }

        state.listState == HomeListState.NO_RESULTS -> item {
            NoResultsContent(
                isSearch = state.uiState.searchQuery.isNotBlank(),
                onShowAllCategories = { actions.onIntent(HomeIntent.CategorySelected(null)) }
            )
        }

        state.uiState.viewMode == ViewMode.LIST -> comicList(state.comics, actions)
        else -> comicGrid(state.comics, actions, gridColumnCount)
    }
}

@get:StringRes
private val BottomNavItems.listTitle: Int
    get() = when (this) {
        BottomNavItems.HOME -> R.string.all_comics_section_title
        BottomNavItems.READ -> R.string.bottom_nav_read
        BottomNavItems.NEW -> R.string.bottom_nav_new
        BottomNavItems.FAVORITES -> R.string.bottom_nav_favorites
    }

private fun LazyListScope.comicList(comics: LazyPagingItems<Comic>, actions: ComicActions) {
    items(
        count = comics.itemCount,
        key = comics.itemKey { it.filePath }
    ) { index ->
        ComicListItem(
            comic = comics[index],
            aspectRatio = COMIC_COVER_ASPECT_RATIO,
            enabled = actions.isEnabled,
            onIntent = actions.onIntent
        )
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerSmall.scaled()))
    }
}

/** A grid inside the LazyColumn: the paged comics are chunked into rows by hand. */
private fun LazyListScope.comicGrid(comics: LazyPagingItems<Comic>, actions: ComicActions, columnCount: Int) {
    val rowCount = (comics.itemCount + columnCount - 1) / columnCount
    items(rowCount) { rowIndex ->
        ComicGridRow(comics, rowIndex * columnCount, columnCount, actions)
        Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerSmall.scaled()))
    }
}

@Composable
private fun ComicGridRow(comics: LazyPagingItems<Comic>, firstIndex: Int, columnCount: Int, actions: ComicActions) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ComiquetaTheme.dimen.paddingLarge.scaled()),
        horizontalArrangement = Arrangement.spacedBy(ComiquetaTheme.dimen.spacerSmall.scaled())
    ) {
        for (itemIndex in firstIndex until firstIndex + columnCount) {
            if (itemIndex < comics.itemCount) {
                Box(modifier = Modifier.weight(1f)) {
                    ComicCoverItem(
                        comic = comics[itemIndex],
                        aspectRatio = COMIC_COVER_ASPECT_RATIO,
                        enabled = actions.isEnabled,
                        onIntent = actions.onIntent
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

/** The covers in one grid row. The window's size comes in pixels: read as dp it gave a phone a large tablet's columns. */
@Composable
private fun currentGridColumnCount(): Int {
    val windowWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    return when {
        windowWidth < MediumWindowMinWidth -> COMPACT_GRID_COLUMNS
        windowWidth < ExpandedWindowMinWidth -> MEDIUM_GRID_COLUMNS
        else -> EXPANDED_GRID_COLUMNS
    }
}

private val sampleComicsForPagingPreview = listOf(
    Comic(
        filePath = "file:///comic1",
        title = "Comic Adventure 1",
        isFavorite = true,
        coverPath = "https://placehold.co/100x150/cccccc/333333?text=Comic+1"
    ),
    Comic(
        filePath = "file:///comic2",
        title = "Mystery of the Void",
        coverPath = "https://placehold.co/100x150/cccccc/333333?text=Comic+2"
    )
)

// region Previews
@Preview(name = "ComicsContent · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicsContent · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicsContentDefaultPreview() {
    val pagingItems = rememberPreviewLazyPagingItems(sampleComicsForPagingPreview)
    ComiquetaThemeContent {
        ComicsContent(
            state = HomeContentState(
                uiState = HomeUIState(),
                comics = pagingItems,
                latestComics = pagingItems,
                favoriteComics = pagingItems,
            ),
            onIntent = {}
        )
    }
}
// endregion
