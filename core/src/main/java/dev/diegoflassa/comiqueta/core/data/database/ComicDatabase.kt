package dev.diegoflassa.comiqueta.core.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.diegoflassa.comiqueta.core.data.database.converter.UriConverters
import dev.diegoflassa.comiqueta.core.data.database.dao.CategoryDao
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.CategoryEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicFtsEntity

@TypeConverters(UriConverters::class)
@Database(
    entities = [ComicEntity::class, CategoryEntity::class, ComicFtsEntity::class],
    version = 3,
    exportSchema = true
)
abstract class ComicDatabase : RoomDatabase() {

    abstract fun comicsDao(): ComicsDao

    abstract fun categoryDao(): CategoryDao

    companion object {

        const val DATABASE_NAME = "comiqueta_database"

        @Volatile
        private var INSTANCE: ComicDatabase? = null

        fun getDatabase(context: Context, databaseCallback: DatabaseCallback): ComicDatabase {
            return INSTANCE ?: synchronized(this) {
                // No destructive fallback, in any build type (CORE_RULES §13): a missing migration must fail on
                // open, where it is seen, instead of wiping the library and the reading progress.
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ComicDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(databaseCallback)
                    .addMigrations(*ComicDatabaseMigrations.ALL)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
