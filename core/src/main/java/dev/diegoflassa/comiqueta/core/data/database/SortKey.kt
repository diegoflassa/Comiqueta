package dev.diegoflassa.comiqueta.core.data.database

/**
 * The key a name is sorted by, so that the user's language orders the letters and the numbers count by value
 * (KI-08). Every run of ASCII digits is written as its digit count, in [COUNT_WIDTH] digits, then the digits
 * without their leading zeros; everything else is copied as it is. `Issue 2` becomes `Issue 000012` and
 * `Issue 10` becomes `Issue 0000210`, so the second sorts after the first under any collation that orders digits.
 * `ComicPageOrder` reads numbers the same way: by value, `01` equal to `1`, with no limit on the length.
 */
object SortKey {

    private const val COUNT_WIDTH = 5
    private const val MAX_COUNT = 99_999

    /**
     * The key of [text]. A run of only zeros has no digits left, so its count is 0 (`Issue 0` becomes `Issue 00000`).
     * A count above [MAX_COUNT] is written as [MAX_COUNT]: no file name holds that many digits in one run.
     */
    fun of(text: String): String {
        val key = StringBuilder(text.length)
        var index = 0
        while (index < text.length) {
            if (text[index].isAsciiDigit()) {
                val start = index
                while (index < text.length && text[index].isAsciiDigit()) index++
                appendCounted(key, text.substring(start, index))
            } else {
                key.append(text[index])
                index++
            }
        }
        return key.toString()
    }

    private fun appendCounted(key: StringBuilder, run: String) {
        val digits = run.trimStart('0')
        key.append(minOf(digits.length, MAX_COUNT).toString().padStart(COUNT_WIDTH, '0'))
        key.append(digits)
    }

    /** Only `0`-`9` count, as in `ComicPageOrder`: Arabic-Indic and other Unicode digits are text. */
    private fun Char.isAsciiDigit(): Boolean = this in '0'..'9'
}
