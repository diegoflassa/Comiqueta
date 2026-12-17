package dev.diegoflassa.comiqueta.core.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryWithComics
import dev.diegoflassa.comiqueta.core.domain.model.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    /**
     * The built-in [Category.ALL_NAME] row first, because Home highlights the first tab while no category is picked,
     * then the rest by name as the user's language reads it. `LOCALIZED` is a collation of Android's own SQLite.
     */
    @Query(
        "SELECT * FROM categories " +
            "ORDER BY name = '${Category.ALL_NAME}' COLLATE NOCASE DESC, name COLLATE LOCALIZED ASC"
    )
    fun getAll(): Flow<List<CategoryEntity>>

    @Transaction
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllWithComics(): Flow<List<CategoryWithComics>>

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    fun getById(categoryId: Long): Flow<CategoryEntity?>

    @Transaction
    @Query("SELECT * FROM categories WHERE id = :categoryId")
    fun getByIdWithComics(categoryId: Long): Flow<CategoryWithComics?>

    @Transaction
    @Query("SELECT * FROM categories WHERE name = :name")
    fun getByNameWithComics(name: String): Flow<CategoryWithComics?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteById(categoryId: Long)

    /** The categories the user made. The built-in [Category.ALL_NAME] row is not one, and management never lists it. */
    @Query("SELECT COUNT(*) FROM categories WHERE name != '${Category.ALL_NAME}' COLLATE NOCASE")
    fun getUserCategoryCount(): Flow<Int>
}
