package dev.diegoflassa.comiqueta.home.domain.usecase

import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.repository.ICategoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to load all categories from the repository.
 */
class LoadCategoriesUseCase @Inject constructor(
    private val categoryRepository: ICategoryRepository
) : ILoadCategoriesUseCase {
    override operator fun invoke(): Flow<List<Category>> {
        return categoryRepository.getAllCategories()
    }
}
