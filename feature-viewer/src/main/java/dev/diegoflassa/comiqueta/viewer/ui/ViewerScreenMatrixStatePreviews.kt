package dev.diegoflassa.comiqueta.viewer.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaStatePreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ScreenPreview

// The reader's states on a phone and a tablet (PREVIEW_STANDARD.md §1.2)

private const val LONG_TITLE = "The Extraordinary and Entirely True Adventures of the Midnight Cartographer, Vol. 12"
private const val MATRIX_EDGE = 0xFFF4EFE4

@Composable
private fun ReaderState(uiState: ViewerUIState) {
    ScreenPreview { ViewerScreenContent(uiState = uiState, onBack = {}) }
}

@ComiquetaStatePreviews
@Composable
private fun ViewerStateBarsHiddenPreview() {
    ReaderState(matrixReaderState().copy(isUiVisible = false))
}

@ComiquetaStatePreviews
@Composable
private fun ViewerStateLoadingPreview() {
    ReaderState(ViewerUIState(isLoadingPage = setOf(0)))
}

@ComiquetaStatePreviews
@Composable
private fun ViewerStateNotOpenedPreview() {
    ReaderState(
        ViewerUIState(openError = "This comic could not be opened. Check that its file is still on the device or card.")
    )
}

@ComiquetaStatePreviews
@Composable
private fun ViewerStatePageFailedPreview() {
    ReaderState(matrixReaderState().run { copy(loadedPages = loadedPages - currentPage, failedPages = setOf(currentPage)) })
}

@ComiquetaStatePreviews
@Composable
private fun ViewerStateOneHalfPreview() {
    ReaderState(matrixReaderState(currentPage = MATRIX_PAGE_COUNT - 1).copy(readingMode = ReadingMode.DOUBLE))
}

@ComiquetaStatePreviews
@Composable
private fun ViewerStateLongTitlePreview() {
    ReaderState(matrixReaderState(title = LONG_TITLE))
}

@ComiquetaStatePreviews
@Composable
private fun ViewerStateMatchingEdgesPreview() {
    ReaderState(
        matrixReaderState().copy(
            isEdgeMatchingEnabled = true,
            pageEdgeColors = (0 until MATRIX_PAGE_COUNT).associateWith { Color(MATRIX_EDGE) }
        )
    )
}
