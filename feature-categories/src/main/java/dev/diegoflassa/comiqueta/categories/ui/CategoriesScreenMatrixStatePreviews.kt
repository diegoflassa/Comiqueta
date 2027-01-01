package dev.diegoflassa.comiqueta.categories.ui

import androidx.compose.runtime.Composable
import dev.diegoflassa.comiqueta.categories.ui.components.sampleCategoriesList
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaStatePreviews

// Categories' states on a phone and a tablet (PREVIEW_STANDARD.md §1.2)

@ComiquetaStatePreviews
@Composable
private fun CategoriesStateEmptyPreview() {
    CategoriesState(CategoriesUIState())
}

@ComiquetaStatePreviews
@Composable
private fun CategoriesStateLoadErrorPreview() {
    CategoriesState(CategoriesUIState(error = "Failed to load categories. Please try again."))
}

@ComiquetaStatePreviews
@Composable
private fun CategoriesStateAddPreview() {
    CategoriesState(CategoriesUIState(categories = sampleCategoriesList).withDialog(editing = null))
}

@ComiquetaStatePreviews
@Composable
private fun CategoriesStateEditPreview() {
    CategoriesState(CategoriesUIState(categories = sampleCategoriesList).withDialog(sampleCategoriesList[1]))
}

@ComiquetaStatePreviews
@Composable
private fun CategoriesStateRefusedNamePreview() {
    CategoriesState(
        CategoriesUIState(categories = sampleCategoriesList)
            .withDialog(editing = null)
            .copy(newCategoryName = sampleCategoriesList[1].name, nameError = CategoryNameError.TAKEN)
    )
}

@ComiquetaStatePreviews
@Composable
private fun CategoriesStateDeletePreview() {
    CategoriesState(CategoriesUIState(categories = sampleCategoriesList, categoryToDelete = sampleCategoriesList[1]))
}

@ComiquetaStatePreviews
@Composable
private fun CategoriesStateLongNamePreview() {
    val longName = sampleCategoriesList[1].copy(
        name = "Graphic novels from the library to be returned before the end of the summer"
    )
    CategoriesState(CategoriesUIState(categories = listOf(sampleCategoriesList[0], longName) + sampleCategoriesList.drop(2)))
}
