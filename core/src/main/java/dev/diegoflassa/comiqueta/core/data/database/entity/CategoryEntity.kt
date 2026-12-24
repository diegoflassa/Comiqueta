package dev.diegoflassa.comiqueta.core.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.diegoflassa.comiqueta.core.data.database.SortKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "created_at", defaultValue = "CURRENT_TIMESTAMP")
    val createdAt: Long = System.currentTimeMillis(),

    /**
     * The key the category lists are ordered by: [name] with every number written by its value (`SortKey`, KI-08), so
     * "Vol 10" follows "Vol 2". Derived from [name]: every write builds its entity from the name it saves, so the key is
     * never set by hand. `copy(name = ...)` would keep the old key.
     */
    @ColumnInfo(name = "name_sort")
    val nameSort: String = SortKey.of(name)
)
