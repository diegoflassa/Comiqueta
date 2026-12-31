package dev.diegoflassa.comiqueta.viewer.ui

import androidx.compose.ui.unit.IntRect
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import org.junit.Test

/** What each reading mode comes to in each kind of window. */
class PageLayoutTest {

    @Test
    fun `the automatic mode shows two pages where the window has room for them`() {
        AUTOMATIC_IN.forEach { (name, window, expected) ->
            assertWithMessage(name).that(ReadingMode.AUTOMATIC.layoutIn(window.hasRoomForTwoPages)).isEqualTo(expected)
        }
    }

    @Test
    fun `the other modes are the same in every window`() {
        AUTOMATIC_IN.forEach { (name, window, _) ->
            mapOf(
                ReadingMode.SINGLE to PageLayout.SINGLE,
                ReadingMode.DOUBLE to PageLayout.DOUBLE,
                ReadingMode.WEBTOON to PageLayout.WEBTOON
            ).forEach { (mode, expected) ->
                assertWithMessage("$mode, $name").that(mode.layoutIn(window.hasRoomForTwoPages)).isEqualTo(expected)
            }
        }
    }

    private companion object {
        val HINGE = IntRect(300, 0, 320, 800)

        val AUTOMATIC_IN = listOf(
            Triple("phone, upright", upright(WidthClass.COMPACT), PageLayout.SINGLE),
            Triple("small phone, lying down", lying(WidthClass.MEDIUM), PageLayout.SINGLE),
            Triple("phone, lying down", lying(WidthClass.EXPANDED), PageLayout.DOUBLE),
            Triple("tablet, upright", upright(WidthClass.EXPANDED), PageLayout.SINGLE),
            Triple("tablet, lying down", lying(WidthClass.LARGE), PageLayout.DOUBLE),
            Triple("large screen, upright", upright(WidthClass.EXTRA_LARGE), PageLayout.SINGLE),
            Triple("large screen, lying down", lying(WidthClass.EXTRA_LARGE), PageLayout.DOUBLE),
            Triple("foldable, open flat", upright(WidthClass.MEDIUM), PageLayout.SINGLE),
            Triple("foldable, like a book", upright(WidthClass.MEDIUM).copy(fold = Fold.Book(HINGE)), PageLayout.DOUBLE),
            Triple("small foldable, like a book", upright(WidthClass.COMPACT).copy(fold = Fold.Book(HINGE)), PageLayout.DOUBLE),
            Triple("foldable, on a table", upright(WidthClass.MEDIUM).copy(fold = Fold.Tabletop(HINGE)), PageLayout.SINGLE),
        )

        fun upright(width: WidthClass) = WindowLayout(width, HeightClass.EXPANDED, isLandscape = false)

        fun lying(width: WidthClass) = WindowLayout(width, HeightClass.COMPACT, isLandscape = true)
    }
}
