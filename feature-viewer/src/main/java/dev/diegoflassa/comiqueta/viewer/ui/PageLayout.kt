package dev.diegoflassa.comiqueta.viewer.ui

import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout

/** How the pages are laid out now: what the reading mode comes to in the window the reader is in. */
enum class PageLayout { SINGLE, DOUBLE, WEBTOON }

internal fun ReadingMode.layoutIn(hasRoomForTwoPages: Boolean): PageLayout = when (this) {
    ReadingMode.SINGLE -> PageLayout.SINGLE
    ReadingMode.DOUBLE -> PageLayout.DOUBLE
    ReadingMode.AUTOMATIC -> if (hasRoomForTwoPages) PageLayout.DOUBLE else PageLayout.SINGLE
    ReadingMode.WEBTOON -> PageLayout.WEBTOON
}

/** Whether Automatic shows two pages here: in a wide window lying down, or one folded like a book. */
internal val WindowLayout.hasRoomForTwoPages: Boolean
    get() = fold is Fold.Book || (isLandscape && widthClass >= WidthClass.EXPANDED)
