package dev.diegoflassa.comiqueta.categories.ui

import dev.diegoflassa.comiqueta.core.domain.model.Category

data class CategoriesUIState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showDialog: Boolean = false,
    val categoryToEdit: Category? = null,
    val newCategoryName: String = "",
    /** The category the user is being asked about before it is deleted. */
    val categoryToDelete: Category? = null,
    /** True while a save is in flight; Save is off meanwhile (UI_RULES §19). */
    val isSaving: Boolean = false,
    /** True while a delete is in flight; every delete button is off meanwhile. */
    val isDeleting: Boolean = false
)
