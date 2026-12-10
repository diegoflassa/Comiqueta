package dev.diegoflassa.comiqueta.core.domain.usecase.comic

interface IUpdateComicProgressUseCase {
    /**
     * Records that the reader stayed on page [pageIndex] (0-based) of the comic at [filePath], which has
     * [pageCount] pages (KI-08). Staying on the last page marks the comic read; any other page marks it unread.
     *
     * @return false when nothing was saved, because no comic has [filePath].
     */
    suspend operator fun invoke(filePath: String, pageIndex: Int, pageCount: Int): Boolean
}
