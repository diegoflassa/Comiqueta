package dev.diegoflassa.comiqueta.categories.ui

import dev.diegoflassa.comiqueta.core.domain.model.Category

data class CategoriesUIState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showDialog: Boolean = false,
    val categoryToEdit: Category? = null,
    val newCategoryName: String = "",
    /** Why the typed name was not saved, shown under its field until the name changes. */
    val nameError: CategoryNameError? = null,
    /** The category the user is being asked about before it is deleted. */
    val categoryToDelete: Category? = null,
    /** True while a save is in flight; Save and Cancel are off meanwhile (UI_RULES §19). */
    val isSaving: Boolean = false,
    /** True while a delete is in flight; every delete button is off meanwhile. */
    val isDeleting: Boolean = false
) {
    /** The dialog open on [editing], or on a new category when it is null. */
    fun withDialog(editing: Category?) = copy(
        showDialog = true,
        categoryToEdit = editing,
        newCategoryName = editing?.name.orEmpty(),
        nameError = null
    )

    /** The dialog closed, and what was typed in it forgotten. */
    fun withoutDialog() = copy(showDialog = false, categoryToEdit = null, newCategoryName = "", nameError = null)
}
