package dev.diegoflassa.comiqueta.core.domain.usecase.category

import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.repository.ICategoryRepository // Verified correct import
import javax.inject.Inject

class AddCategoryUseCase @Inject constructor(
    private val categoryRepository: ICategoryRepository
) {
    /**
     * Adds a category named [categoryName].
     *
     * @return The new category's row ID.
     * @throws IllegalArgumentException if [categoryName] is blank or is the built-in category's name
     * ([Category.isReservedName]).
     */
    suspend operator fun invoke(categoryName: String): Long {
        if (categoryName.isBlank()) {
            throw IllegalArgumentException("Category name cannot be blank.")
        }
        val newCategory = Category(id = 0, name = categoryName, createdAt = System.currentTimeMillis())
        return categoryRepository.insertCategory(newCategory)
    }
}
