package dev.diegoflassa.comiqueta.core.data.database

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.data.archive.ComicPageOrder
import org.junit.Test

/**
 * Pins the key the comics list and the category list are sorted by (NATURAL-SORT, KI-08): every run of ASCII digits
 * is written as its digit count and its digits without leading zeros, so a plain character comparison of two keys
 * compares the numbers by value. The user's language still orders everything else, because the rest of the name is
 * copied as it is.
 *
 * Known difference from `ComicPageOrder`, not exercised here: that comparator ends a text run where a digit run starts,
 * so `a` sorts before `a b1`; a key compares the first digit's character with the next text character, so the order
 * can differ between names where one text run is a prefix of the other and the next character sorts below `0`
 * (space, hyphen). The digit runs compare by value in both.
 */
class SortKeyTest {

    @Test
    fun `a number is written as its digit count and its digits`() {
        mapOf(
            "Issue 2" to "Issue 000012",
            "Issue 10" to "Issue 0000210",
            "Issue 02" to "Issue 000012",
            "Issue 0" to "Issue 00000",
            "Batman (2019)" to "Batman (000042019)",
            "Vol 1 Issue 12" to "Vol 000011 Issue 0000212",
            "Zumbi" to "Zumbi",
            "" to ""
        ).forEach { (name, key) -> assertWithMessage(name).that(SortKey.of(name)).isEqualTo(key) }
    }

    @Test
    fun `a number with leading zeros equals the same number without`() {
        assertThat(SortKey.of("Issue 02")).isEqualTo(SortKey.of("Issue 2"))
        assertThat(SortKey.of("Issue 002")).isEqualTo(SortKey.of("Issue 2"))
    }

    @Test
    fun `numbers sort by value, however long`() {
        val names = listOf("Issue 1", "Issue 2", "Issue 9", "Issue 10", "Issue 11", "Issue 100")
        assertThat(names.shuffled().sortedBy { SortKey.of(it) }).containsExactlyElementsIn(names).inOrder()

        val twentyEightDigits = "9".repeat(28)
        val twentyNineDigits = "1" + "0".repeat(28)
        assertThat(SortKey.of("n$twentyEightDigits")).isLessThan(SortKey.of("n$twentyNineDigits"))
    }

    @Test
    fun `a name without digits is copied as it is`() {
        listOf("Zumbi", "\u00C1gua Viva", "Spider-Man: Reborn!", "", "   ").forEach {
            assertWithMessage(it).that(SortKey.of(it)).isEqualTo(it)
        }
    }

    @Test
    fun `only ASCII digits count`() {
        val arabicIndic = "Issue \u0661\u0660"
        assertThat(SortKey.of(arabicIndic)).isEqualTo(arabicIndic)
    }

    @Test
    fun `every run in a name is written`() {
        assertThat(SortKey.of("Vol 1 Issue 12")).isEqualTo("Vol 000011 Issue 0000212")
        assertThat(SortKey.of("2000 AD")).isEqualTo("000042000 AD")
        assertThat(SortKey.of("Chapter 7")).isEqualTo("Chapter 000017")
    }

    @Test
    fun `the digit runs compare as ComicPageOrder compares them`() {
        val names = listOf("page10", "page2", "page1", "page01", "page100", "page9", "page002")
        val byKey = names.sortedBy { SortKey.of(it) }
        val byReader = names.sortedWith(ComicPageOrder.naturalOrder)
        assertThat(byKey).containsExactlyElementsIn(byReader).inOrder()
    }

    @Test
    fun `a run longer than the count can hold is counted as the largest count`() {
        val key = SortKey.of("n" + "1".repeat(100_000))
        assertThat(key.substring(0, "n99999".length)).isEqualTo("n99999")
        assertThat(key).hasLength("n99999".length + 100_000)
    }
}
