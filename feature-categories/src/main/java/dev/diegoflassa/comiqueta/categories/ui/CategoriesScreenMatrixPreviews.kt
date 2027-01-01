package dev.diegoflassa.comiqueta.categories.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.diegoflassa.comiqueta.categories.ui.components.sampleCategoriesList
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaLargeTextPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaScreenPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ScreenPreview

// Categories on every window size, with its states beside it (PREVIEW_STANDARD.md §1.2)

/** The screen with sample categories, for the previews of the two panes in `:app`. */
@Composable
fun CategoriesPaneSample(modifier: Modifier = Modifier, isBesideSettings: Boolean = true) {
    CategoriesScreenContent(
        uiState = CategoriesUIState(categories = sampleCategoriesList),
        modifier = modifier,
        isBesideSettings = isBesideSettings,
    )
}

@Composable
internal fun CategoriesState(uiState: CategoriesUIState) {
    ScreenPreview { CategoriesScreenContent(uiState = uiState) }
}

@ComiquetaScreenPreviews
@Composable
private fun CategoriesMatrixContentPreview() {
    CategoriesState(CategoriesUIState(categories = sampleCategoriesList))
}

@ComiquetaLargeTextPreviews
@Composable
private fun CategoriesMatrixLargeTextPreview() {
    CategoriesState(CategoriesUIState(categories = sampleCategoriesList))
}
