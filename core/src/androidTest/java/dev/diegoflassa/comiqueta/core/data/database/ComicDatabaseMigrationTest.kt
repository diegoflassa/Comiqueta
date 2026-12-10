package dev.diegoflassa.comiqueta.core.data.database

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Every schema step of [ComicDatabase], run against the exported schemas in `schemas/` (CORE_RULES §13): the
 * library and the reading progress survive an update, and the migrated schema is exactly the one the entities
 * declare - `runMigrationsAndValidate` fails on any column, index or table that differs.
 */
@RunWith(AndroidJUnit4::class)
class ComicDatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), ComicDatabase::class.java)

    private val context: Context = ApplicationProvider.getApplicationContext()

    @After
    fun deleteDatabase() {
        context.deleteDatabase(TEST_DB)
    }

    @Test
    fun aVersionOneLibraryKeepsEveryComicAndItsReadingProgress() {
        helper.createDatabase(TEST_DB, 1).use { db ->
            insertCategory(db)
            db.execSQL(
                "INSERT INTO comics (file_path, folder_path, file_name, comic_category_id, cover_path, title, author, " +
                    "is_favorite, was_read, last_page, last_modified, created) " +
                    "VALUES (?, ?, ?, 1, ?, ?, ?, 1, 0, 9, 1700000000000, 1690000000000)",
                arrayOf(PATH, FOLDER, "akira.cbz", COVER, "Akira", "Katsuhiro Otomo")
            )
            insertSearchRow(db, "Akira")
        }

        helper.runMigrationsAndValidate(TEST_DB, 3, true, *ComicDatabaseMigrations.ALL).use { db ->
            db.query(
                "SELECT file_name, title, author, comic_category_id, is_favorite, was_read, last_page, page_count, " +
                    "volume, number, year, created FROM comics WHERE file_path = ?",
                arrayOf(PATH)
            ).use { row ->
                assertTrue(row.moveToFirst())
                assertEquals("akira.cbz", row.getString(0))
                assertEquals("Akira", row.getString(1))
                assertEquals("Katsuhiro Otomo", row.getString(2))
                assertEquals(1L, row.getLong(3))
                assertEquals(1, row.getInt(4))
                assertEquals(0, row.getInt(5))
                assertEquals(9, row.getInt(6))
                // Not counted yet: the scan or the viewer fills it in.
                assertEquals(0, row.getInt(7))
                assertTrue(row.isNull(8))
                assertTrue(row.isNull(9))
                assertTrue(row.isNull(10))
                assertEquals(1690000000000L, row.getLong(11))
            }
        }
    }

    @Test
    fun versionThreeRebuildsTheSearchIndexWithOneRowPerComic() {
        helper.createDatabase(TEST_DB, 2).use { db ->
            db.execSQL(
                "INSERT INTO comics (file_path, folder_path, file_name, title, author, is_favorite, was_read, " +
                    "last_page, last_modified, created) VALUES (?, ?, ?, ?, ?, 0, 0, 3, 1700000000000, 0)",
                arrayOf(PATH, FOLDER, "akira.cbz", "Akira", "Katsuhiro Otomo")
            )
            // What every rescan before version 3 left behind: another row per known comic, stale titles included.
            insertSearchRow(db, "Akira")
            insertSearchRow(db, "Akira")
            insertSearchRow(db, "A title the file no longer has")
        }

        helper.runMigrationsAndValidate(TEST_DB, 3, true, ComicDatabaseMigrations.MIGRATION_2_3).use { db ->
            assertEquals(1, intOf(db, "SELECT COUNT(*) FROM comics_fts WHERE file_path = ?", PATH))
            assertEquals(1, intOf(db, "SELECT COUNT(*) FROM comics_fts WHERE comics_fts MATCH ?", "Akira"))
            assertEquals(0, intOf(db, "SELECT COUNT(*) FROM comics_fts WHERE comics_fts MATCH ?", "longer"))
            assertEquals(3, intOf(db, "SELECT last_page FROM comics WHERE file_path = ?", PATH))
        }
    }

    @Test
    fun theAppOpensAVersionOneDatabaseThroughItsOwnBuilder() = runTest {
        helper.createDatabase(TEST_DB, 1).use { db ->
            db.execSQL(
                "INSERT INTO comics (file_path, folder_path, file_name, title, is_favorite, was_read, last_page, " +
                    "last_modified, created) VALUES (?, ?, ?, ?, 0, 1, 21, 1700000000000, 0)",
                arrayOf(PATH, FOLDER, "akira.cbz", "Akira")
            )
        }

        // The same migrations the app registers; a missing one fails here instead of wiping a reader's library.
        val database = Room.databaseBuilder(context, ComicDatabase::class.java, TEST_DB)
            .addMigrations(*ComicDatabaseMigrations.ALL)
            .build()
        try {
            val comic = database.comicsDao().getComicByFilePath(Uri.parse(PATH))!!
            assertEquals(21, comic.lastPage)
            assertTrue(comic.read)
            assertEquals(0, comic.pageCount)
            assertNull(comic.volume)
        } finally {
            database.close()
        }
    }

    private fun insertCategory(db: SupportSQLiteDatabase) {
        db.execSQL("INSERT INTO categories (id, name, created_at) VALUES (1, 'Manga', 0)")
    }

    private fun insertSearchRow(db: SupportSQLiteDatabase, title: String) {
        db.execSQL(
            "INSERT INTO comics_fts (file_path, title, author, file_name) VALUES (?, ?, ?, ?)",
            arrayOf(PATH, title, "Katsuhiro Otomo", "akira.cbz")
        )
    }

    private fun intOf(db: SupportSQLiteDatabase, sql: String, arg: String): Int =
        db.query(sql, arrayOf(arg)).use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }

    private companion object {
        const val TEST_DB = "comic-migration-test"
        const val PATH = "content://comics/akira.cbz"
        const val FOLDER = "content://comics"
        const val COVER = "content://covers/akira.png"
    }
}
