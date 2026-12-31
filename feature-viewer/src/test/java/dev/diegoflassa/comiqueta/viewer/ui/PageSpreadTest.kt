package dev.diegoflassa.comiqueta.viewer.ui

import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Which spread holds a page, and which page a spread counts as reached (KI-08 rule 4). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PageSpreadTest {

    @Test
    fun `every page is on one spread, and an odd comic ends on a spread of one page`() {
        mapOf(0 to 0, 1 to 1, 2 to 1, 3 to 2, 10 to 5, 11 to 6).forEach { (pages, spreads) ->
            assertWithMessage("$pages pages").that(spreadCount(pages)).isEqualTo(spreads)
            for (page in 0 until pages) {
                val first = firstPageOf(spreadOf(page))
                assertWithMessage("page $page of $pages").that(page).isIn(listOf(first, first + 1))
                assertWithMessage("page $page of $pages").that(spreadOf(page)).isLessThan(spreads)
            }
        }
    }

    @Test
    fun `the spread with the last page reaches it from either side, and no other spread does`() {
        assertReached(pageCount = 10, reached = mapOf(0 to 0, 7 to 7, 8 to 9, 9 to 9))
        assertReached(pageCount = 11, reached = mapOf(8 to 8, 9 to 9, 10 to 10))
        assertReached(pageCount = 2, reached = mapOf(0 to 1, 1 to 1))
        assertReached(pageCount = 1, reached = mapOf(0 to 0))
    }

    @Test
    fun `one page at a time, and in a webtoon, the page reached is the current one`() {
        val single = ViewerUIState(pageCount = 10, currentPage = 8)

        assertWithMessage("single").that(single.reachedPage()).isEqualTo(8)
        assertWithMessage("webtoon").that(single.copy(readingMode = ReadingMode.WEBTOON).reachedPage()).isEqualTo(8)
        assertWithMessage("no comic").that(ViewerUIState(readingMode = ReadingMode.DOUBLE).reachedPage()).isEqualTo(0)
    }

    private fun assertReached(pageCount: Int, reached: Map<Int, Int>) = reached.forEach { (page, expected) ->
        val state = ViewerUIState(pageCount = pageCount, currentPage = page, readingMode = ReadingMode.DOUBLE)
        assertWithMessage("page $page of $pageCount").that(state.reachedPage()).isEqualTo(expected)
    }
}
