package dev.diegoflassa.comiqueta.home.ui.stats

import androidx.compose.runtime.Composable
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaLargeTextPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaScreenPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaStatePreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ScreenPreview

// Statistics on every window size, and its states on a phone and a tablet (PREVIEW_STANDARD.md §1.2)

@Composable
private fun Statistics(uiState: StatisticsUIState) {
    ScreenPreview { StatisticsScreenContent(uiState = uiState, onBack = {}, onRetry = {}) }
}

@ComiquetaScreenPreviews
@Composable
private fun StatisticsMatrixContentPreview() {
    Statistics(previewStateData)
}

@ComiquetaLargeTextPreviews
@Composable
private fun StatisticsMatrixLargeTextPreview() {
    Statistics(previewStateData)
}

@ComiquetaStatePreviews
@Composable
private fun StatisticsStateLoadingPreview() {
    Statistics(StatisticsUIState.Loading)
}

@ComiquetaStatePreviews
@Composable
private fun StatisticsStateErrorPreview() {
    Statistics(StatisticsUIState.Error)
}
