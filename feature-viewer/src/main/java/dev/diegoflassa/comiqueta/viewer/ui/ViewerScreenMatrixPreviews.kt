package dev.diegoflassa.comiqueta.viewer.ui

import androidx.compose.runtime.Composable
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaBookPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaLargeTextPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaScreenPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaTabletopPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.PreviewFold
import dev.diegoflassa.comiqueta.core.ui.preview.ScreenPreview
import dev.diegoflassa.comiqueta.core.ui.preview.previewArt

// The reader on every window size (PREVIEW_STANDARD.md §1.2)

internal const val MATRIX_PAGE_COUNT = 11

/** A comic open at its third page, with the pages around it decoded. */
internal fun matrixReaderState(currentPage: Int = 2, title: String = "Saga, Vol. 1") = ViewerUIState(
    comicTitle = title,
    pageCount = MATRIX_PAGE_COUNT,
    currentPage = currentPage,
    loadedPages = (0 until MATRIX_PAGE_COUNT).associateWith { previewArt(it) },
    loadedThumbnails = (0 until MATRIX_PAGE_COUNT).associateWith { previewArt(it) },
)

@ComiquetaScreenPreviews
@Composable
private fun ViewerMatrixOnePagePreview() {
    ScreenPreview { ViewerScreenContent(uiState = matrixReaderState(), onBack = {}) }
}

@ComiquetaScreenPreviews
@Composable
private fun ViewerMatrixTwoPagesPreview() {
    ScreenPreview {
        ViewerScreenContent(uiState = matrixReaderState().copy(readingMode = ReadingMode.DOUBLE), onBack = {})
    }
}

@ComiquetaScreenPreviews
@Composable
private fun ViewerMatrixWebtoonPreview() {
    ScreenPreview {
        ViewerScreenContent(uiState = matrixReaderState().copy(readingMode = ReadingMode.WEBTOON), onBack = {})
    }
}

@ComiquetaLargeTextPreviews
@Composable
private fun ViewerMatrixLargeTextPreview() {
    ScreenPreview { ViewerScreenContent(uiState = matrixReaderState(), onBack = {}) }
}

@ComiquetaBookPreviews
@Composable
private fun ViewerMatrixBookPreview() {
    ScreenPreview(PreviewFold.BOOK) {
        ViewerScreenContent(uiState = matrixReaderState().copy(readingMode = ReadingMode.AUTOMATIC, hasRoomForTwoPages = true), onBack = {})
    }
}

@ComiquetaTabletopPreviews
@Composable
private fun ViewerMatrixTabletopPreview() {
    ScreenPreview(PreviewFold.TABLETOP) { ViewerScreenContent(uiState = matrixReaderState(), onBack = {}) }
}
