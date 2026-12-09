package dev.diegoflassa.comiqueta.core.data.archive

import java.util.Locale

/**
 * The one page filter and the one reading order every comic is read with - by the library scan, which takes
 * its cover from page 1, and by the viewer, which opens on it. They used to keep a copy each and disagreed,
 * so a cover could differ from the first page read (PLAN_45 C1).
 *
 * The owner chose the viewer's rules on 2026-12-09 (Q1), because they are what a reader sees: `.bmp` is a
 * page, and names compare case-insensitively, with every run of digits compared by its value.
 */
object ComicPageOrder {

    private val PAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp")

    /** True when an archive entry named [entryName] is a page. */
    fun isPage(entryName: String?): Boolean {
        val name = entryName ?: return false
        return name.substringAfterLast('.', "").lowercase(Locale.ROOT) in PAGE_EXTENSIONS
    }

    /**
     * The reading order. Each name is split into runs of ASCII digits and runs of anything else, compared run
     * by run: two digit runs by their value (`page2` before `page10`, `01` equal to `1`, no length limit), any
     * other pair as text ignoring case (`a01.jpg` before `Cover.jpg`). A name that runs out first sorts first.
     * Names equal under these rules compare as 0, so a stable sort keeps their order in the archive.
     */
    val naturalOrder: Comparator<String> = Comparator { first, second -> compareNatural(first, second) }

    /** [names] in reading order. */
    fun sorted(names: Iterable<String>): List<String> = names.sortedWith(naturalOrder)

    private fun compareNatural(first: String, second: String): Int {
        var i = 0
        var j = 0
        while (true) {
            if (i >= first.length) return if (j >= second.length) 0 else -1
            if (j >= second.length) return 1
            val endI = runEnd(first, i)
            val endJ = runEnd(second, j)
            val runA = first.substring(i, endI)
            val runB = second.substring(j, endJ)
            val result = if (runA[0].isAsciiDigit() && runB[0].isAsciiDigit()) {
                compareDigitRuns(runA, runB)
            } else {
                runA.compareTo(runB, ignoreCase = true)
            }
            if (result != 0) return result
            i = endI
            j = endJ
        }
    }

    /** The end of the run starting at [start]: digits up to the first non-digit, or the reverse. */
    private fun runEnd(text: String, start: Int): Int {
        val digits = text[start].isAsciiDigit()
        var end = start + 1
        while (end < text.length && text[end].isAsciiDigit() == digits) end++
        return end
    }

    /** Compares two digit runs by value without parsing them, so no run is too long to compare. */
    private fun compareDigitRuns(a: String, b: String): Int {
        val trimmedA = a.trimStart('0')
        val trimmedB = b.trimStart('0')
        if (trimmedA.length != trimmedB.length) return trimmedA.length.compareTo(trimmedB.length)
        return trimmedA.compareTo(trimmedB)
    }

    private fun Char.isAsciiDigit(): Boolean = this in '0'..'9'
}
