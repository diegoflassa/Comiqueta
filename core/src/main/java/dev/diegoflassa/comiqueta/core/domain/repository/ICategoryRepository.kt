package dev.diegoflassa.comiqueta.core.domain.repository

import dev.diegoflassa.comiqueta.core.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface ICategoryRepository {
    fun getAllCategories(): Flow<List<Category>>

    /**
     * Stores [category] and returns the id of its new row.
     *
     * @throws IllegalArgumentException if its name is the built-in category's ([Category.isReservedName]) or it
     * carries the built-in id ([Category.ALL_ID]).
     */
    suspend fun insertCategory(category: Category): Long

    /**
     * Saves the changes to [category].
     *
     * @throws IllegalArgumentException if it is the built-in row ([Category.isBuiltIn]) or its new name is reserved.
     */
    suspend fun updateCategory(category: Category)

    /** @throws IllegalArgumentException if [category] is the built-in row ([Category.isBuiltIn]). */
    suspend fun deleteCategory(category: Category)

    /** @throws IllegalArgumentException if [categoryId] is the built-in row's id ([Category.ALL_ID]). */
    suspend fun deleteCategoryById(categoryId: Long)

    /** The categories the user made: every one but the built-in row, which is told by its id. */
    fun getEditableCategories(): Flow<List<Category>>
}
