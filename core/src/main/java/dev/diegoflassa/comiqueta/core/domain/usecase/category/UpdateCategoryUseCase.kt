package dev.diegoflassa.comiqueta.core.domain.usecase.category

import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.repository.ICategoryRepository
import javax.inject.Inject

class UpdateCategoryUseCase @Inject constructor(
    private val categoryRepository: ICategoryRepository
) {
    /**
     * Saves the changes to [category].
     *
     * @throws IllegalArgumentException if its name is blank.
     */
    suspend operator fun invoke(category: Category) {
        // Basic validation, more complex validation can be added
        if (category.name.isBlank()) {
            throw IllegalArgumentException("Category name cannot be blank.")
        }
        categoryRepository.updateCategory(category)
    }
}
