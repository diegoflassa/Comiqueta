package dev.diegoflassa.comiqueta.categories.ui

import dev.diegoflassa.comiqueta.core.domain.model.Category

sealed interface CategoriesIntent {
    data object LoadCategories : CategoriesIntent
    data object NavigateBack : CategoriesIntent
    data object CategoryAdd : CategoriesIntent
    data class CategoryEdit(val category: Category) : CategoriesIntent

    /** The bin on a row: asks first, because the comics of a deleted category lose it for good. */
    data class CategoryDeleteAsked(val category: Category) : CategoriesIntent
    data object DeleteDismissed : CategoriesIntent

    /** The confirmed delete. */
    data class CategoryDelete(val category: Category) : CategoriesIntent
    data object DismissDialog : CategoriesIntent
    data class SetNewCategoryName(val name: String) : CategoriesIntent
    data object SaveCategory : CategoriesIntent
    data class DeleteCategoryById(val categoryId: Long) : CategoriesIntent
}
