package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.home.R

/**
 * Where the reader stands in a comic, as the Home items show it (KI-08).
 *
 * [pageNumber] is 1-based - the number the reader sees on the page, not the index the database keeps.
 * [pageCount] is null until the library scan or the viewer has counted the comic's pages.
 */
internal data class ReadingPosition(val pageNumber: Int, val pageCount: Int?) {

    /** How far through the comic the reader is, for a progress bar; null while the pages are uncounted. */
    val fraction: Float?
        get() = pageCount?.let { pageNumber.toFloat() / it }
}

/**
 * The page the reader last stayed on, numbered from 1.
 *
 * The number never passes a counted page total: a file replaced by a shorter one keeps its old saved
 * index until the viewer opens it again, and "page 30 of 22" is not a position anyone can be on.
 */
internal fun Comic.readingPosition(): ReadingPosition {
    val counted = pageCount.takeIf { it > 0 }
    val number = lastPageRead.coerceAtLeast(0) + 1
    return ReadingPosition(
        pageNumber = if (counted != null) number.coerceAtMost(counted) else number,
        pageCount = counted
    )
}

/**
 * Whether an item draws a reading-progress bar: the reader has moved past the first page of a comic
 * whose pages are counted, and has not finished it - a finished comic shows its read badge instead.
 */
internal fun Comic.isReadingInProgress(): Boolean =
    lastPageRead > 0 && pageCount > 0 && !hasBeenRead

/** The position as the user reads it: "Page 11 of 22", or "Page 11" while the pages are uncounted. */
@Composable
internal fun ReadingPosition.label(): String = if (pageCount != null) {
    stringResource(R.string.home_widgets_reading_page_of, pageNumber, pageCount)
} else {
    stringResource(R.string.home_widgets_reading_page, pageNumber)
}
