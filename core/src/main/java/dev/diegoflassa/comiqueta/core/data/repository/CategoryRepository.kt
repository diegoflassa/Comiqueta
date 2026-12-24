package dev.diegoflassa.comiqueta.core.data.repository

import dev.diegoflassa.comiqueta.core.data.database.dao.CategoryDao
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.mappers.asEntity
import dev.diegoflassa.comiqueta.core.data.mappers.asExternalModel
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.repository.ICategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao
) : ICategoryRepository {
    override fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAll().map { it.map(CategoryEntity::asExternalModel) }
    }

    override suspend fun insertCategory(category: Category): Long {
        require(!Category.isReservedName(category.name)) { RESERVED_NAME_MESSAGE }
        require(!category.isBuiltIn) { "Id ${Category.ALL_ID} belongs to the built-in category" }
        return categoryDao.insert(category.asEntity())
    }

    override suspend fun updateCategory(category: Category) {
        require(!category.isBuiltIn) { "The built-in category cannot be changed" }
        require(!Category.isReservedName(category.name)) { RESERVED_NAME_MESSAGE }
        categoryDao.update(category.asEntity())
    }

    override suspend fun deleteCategory(category: Category) {
        require(!category.isBuiltIn) { "The built-in category cannot be deleted" }
        categoryDao.delete(category.asEntity())
    }

    override suspend fun deleteCategoryById(categoryId: Long) {
        require(categoryId != Category.ALL_ID) { "The built-in category cannot be deleted" }
        categoryDao.deleteById(categoryId)
    }

    override fun getEditableCategories(): Flow<List<Category>> {
        return categoryDao.getAll().map { entities ->
            entities.map(CategoryEntity::asExternalModel).filterNot { it.isBuiltIn }
        }
    }

    private companion object {
        const val RESERVED_NAME_MESSAGE = "The name '${Category.ALL_NAME}' is reserved for the built-in category"
    }
}
