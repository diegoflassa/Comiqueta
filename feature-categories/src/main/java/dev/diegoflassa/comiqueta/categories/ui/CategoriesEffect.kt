package dev.diegoflassa.comiqueta.categories.ui

sealed interface CategoriesEffect {
    data class ShowMessage(val message: String) : CategoriesEffect
    data object NavigateBack : CategoriesEffect
}
