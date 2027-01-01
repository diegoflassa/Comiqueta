package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.paging.compose.LazyPagingItems
import dev.diegoflassa.comiqueta.core.domain.model.Comic

/** One of Home's shelves: its title, its comics and whether it is unfolded. */
internal class ComicShelf(
    @param:StringRes val title: Int,
    val comics: LazyPagingItems<Comic>,
    val section: ComicSectionState,
)

/** Home's two shelves: one under the other, or side by side where a window folded like a book leaves room. */
internal fun LazyGridScope.shelves(latest: ComicShelf, favorites: ComicShelf, fold: PageFold?, page: ComicPage) {
    if (fold == null) {
        comicShelf(latest, page)
        comicShelf(favorites, page)
    } else {
        shelvesBesideHinge(latest, favorites, fold, page)
    }
}

/** A shelf of covers under its header, left out while its list is empty. */
private fun LazyGridScope.comicShelf(shelf: ComicShelf, page: ComicPage) {
    if (shelf.comics.itemCount == 0) return
    insideMargins("header_${shelf.title}") { ShelfHeader(shelf) }
    if (shelf.section.isExpanded) {
        acrossPage("shelf_${shelf.title}", page) { ShelfCovers(shelf, page) }
    }
}

/**
 * The shelves of a window folded like a book, one on each side of the hinge, so that no cover lies across it. Each keeps
 * its side when the other has nothing to show.
 */
private fun LazyGridScope.shelvesBesideHinge(start: ComicShelf, end: ComicShelf, fold: PageFold, page: ComicPage) {
    if (start.comics.itemCount == 0 && end.comics.itemCount == 0) return
    acrossPage("shelves", page) {
        Row {
            ShelfSide(start, page, Modifier.width(fold.before))
            Spacer(Modifier.width(fold.hinge))
            ShelfSide(end, page, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ShelfSide(shelf: ComicShelf, page: ComicPage, modifier: Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(ComicGridGap)) {
        if (shelf.comics.itemCount == 0) return@Column
        ShelfHeader(shelf, Modifier.padding(horizontal = page.windowLayout.sideMargin))
        if (shelf.section.isExpanded) ShelfCovers(shelf, page)
    }
}

@Composable
private fun ShelfHeader(shelf: ComicShelf, modifier: Modifier = Modifier) {
    SectionHeader(
        modifier = modifier,
        title = stringResource(shelf.title),
        isExpanded = shelf.section.isExpanded,
        onHeaderClick = { shelf.section.isExpanded = !shelf.section.isExpanded }
    )
}

@Composable
private fun ShelfCovers(shelf: ComicShelf, page: ComicPage) {
    HorizontalComicsRow(
        comics = shelf.comics,
        windowLayout = page.windowLayout,
        itemsEnabled = page.isEnabled,
        onIntent = page.onIntent
    )
}
