package dev.diegoflassa.comiqueta.core.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Every schema step of [ComicDatabase], each one a real migration (CORE_RULES §13): the library and the reading
 * progress survive an update, in every build type. The exported schemas they move between are in `schemas/`.
 */
object ComicDatabaseMigrations {

    /** Version 2 added ComicInfo.xml's volume, number and year, and indexed the columns the library sorts by. */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `comics` ADD COLUMN `volume` TEXT")
            db.execSQL("ALTER TABLE `comics` ADD COLUMN `number` TEXT")
            db.execSQL("ALTER TABLE `comics` ADD COLUMN `year` INTEGER")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_comics_file_name` ON `comics` (`file_name`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_comics_last_modified` ON `comics` (`last_modified`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_comics_title` ON `comics` (`title`)")
        }
    }

    /**
     * Version 3 stores how many pages a comic has, so the library can show "page X of Y" (KI-08). Existing rows
     * read 0 - not counted yet - until the scan or the viewer counts them.
     *
     * It also rebuilds the search index once: until version 3 every rescan added another `comics_fts` row per
     * known comic, because an FTS4 row keys on an implicit rowid and the scan's REPLACE never matched one.
     */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `comics` ADD COLUMN `page_count` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("DELETE FROM `comics_fts`")
            db.execSQL(
                "INSERT INTO `comics_fts` (`file_path`, `title`, `author`, `file_name`) " +
                    "SELECT `file_path`, `title`, `author`, `file_name` FROM `comics`"
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
