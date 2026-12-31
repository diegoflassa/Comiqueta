package dev.diegoflassa.comiqueta.categories.ui

import dev.diegoflassa.comiqueta.core.domain.model.Category

sealed interface CategoriesIntent {
    /** Opening, typing in and closing the add or edit dialog. */
    sealed interface Dialog : CategoriesIntent

    /** Asking about a delete, and running it. */
    sealed interface Delete : CategoriesIntent

    /** Reads the categories; sent again by Retry, and the reading it replaces ends. */
    data object LoadCategories : CategoriesIntent
    data object NavigateBack : CategoriesIntent
    data object SaveCategory : CategoriesIntent

    data object CategoryAdd : Dialog
    data class CategoryEdit(val category: Category) : Dialog
    data object DismissDialog : Dialog
    data class SetNewCategoryName(val name: String) : Dialog

    /** The bin on a row: asks first, because the comics of a deleted category lose it for good. */
    data class CategoryDeleteAsked(val category: Category) : Delete
    data object DeleteDismissed : Delete

    /** The confirmed delete. */
    data class CategoryDelete(val category: Category) : Delete
    data class DeleteCategoryById(val categoryId: Long) : Delete
}
