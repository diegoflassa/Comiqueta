package dev.diegoflassa.comiqueta.core.data.database.dao

import android.net.Uri
import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.diegoflassa.comiqueta.core.data.database.entity.AuthorCount
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicFtsEntity
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicScanFields
import dev.diegoflassa.comiqueta.core.data.database.entity.scanFields
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection

/**
 * How many file paths one `IN (...)` binds: well under SQLite's 999-argument limit on the oldest
 * supported Android, whatever batch size a caller saves. The search-row delete and the hide share it.
 */
private const val IN_CLAUSE_CHUNK = 500

@Dao
interface ComicsDao {

    // FTS Helper Methods
    /**
     * A plain insert: an FTS4 row keys on an implicit rowid, so no insert ever conflicts with - or replaces - a
     * comic's earlier row. Whoever re-indexes a comic deletes its old row first.
     */
    @Insert
    suspend fun insertListIntoFts(comicsFts: List<ComicFtsEntity>)

    @Query("DELETE FROM comics_fts WHERE file_path = :filePath")
    suspend fun deleteFromFts(filePath: String) // filePath is the comic's file_path as a String

    @Query("DELETE FROM comics_fts WHERE file_path IN (:filePaths)")
    suspend fun deleteListFromFtsInternal(filePaths: List<String>)

    @Query("DELETE FROM comics_fts")
    suspend fun clearAllFts()

    // ComicEntity CUD operations (internal, called by transactional methods)
    @Query("DELETE FROM comics WHERE file_path = :filePath")
    suspend fun deleteComicByFilePathInternal(filePath: Uri)

    @Query("DELETE FROM comics")
    suspend fun clearAllComicsInternal()

    // Transactional CUD operations for ComicEntity and ComicFtsEntity
    @Transaction
    suspend fun deleteComicByFilePathAndFts(filePath: Uri) {
        deleteComicByFilePathInternal(filePath)
        deleteFromFts(filePath.toString())
    }

    @Transaction
    suspend fun clearAllComicsAndFts() {
        clearAllComicsInternal()
        clearAllFts()
    }

    // Query methods
    @Query("SELECT * FROM comics WHERE file_path = :filePath")
    suspend fun getComicByFilePath(filePath: Uri): ComicEntity?

    /**
     * PagingSource for comics with FTS, ordered by `title_sort` (the title with every number written by
     * its value, `SortKey`, KI-08) as the user's language reads it and, for the same key, by path, so that
     * pages never overlap. `LOCALIZED` is a collation of Android's own SQLite: a bundled driver has
     * none. A hidden comic (`is_hidden`, KI-08) is left out, here and in every count and statistic below.
     * @param ftsQuery The FTS-formatted search query (e.g., "searchTerm*").
     *                 If null or empty, FTS search is bypassed.
     */
    @Query(
        """
        SELECT * FROM comics
        WHERE
            is_hidden = 0
            AND (:categoryId IS NULL OR comic_category_id = :categoryId) 
            AND (:filterByFavorite IS NULL OR is_favorite = :filterByFavorite)
            AND (:createdAfterTimestamp IS NULL OR created >= :createdAfterTimestamp)
            AND (:filterByRead IS NULL OR was_read = :filterByRead)
            AND (
                (:ftsQuery IS NULL OR :ftsQuery = '') OR
                file_path IN (
                    SELECT file_path FROM comics_fts WHERE comics_fts MATCH :ftsQuery
                )
            )
        ORDER BY title_sort COLLATE LOCALIZED ASC, file_path ASC
    """
    )
    fun getComicsPagingSource(
        categoryId: Long?,
        filterByFavorite: Boolean?,
        createdAfterTimestamp: Long?,
        filterByRead: Boolean?,
        ftsQuery: String? // This should be the FTS-formatted query (e.g., "searchTerm*")
    ): PagingSource<Int, ComicEntity>

    /**
     * Returns the total count of comics matching the given criteria, with FTS.
     * @param ftsQuery The FTS-formatted search query.
     */
    @Query(
        """
        SELECT COUNT(*) FROM comics
        WHERE
            is_hidden = 0
            AND (:categoryId IS NULL OR comic_category_id = :categoryId) 
            AND (:filterByFavorite IS NULL OR is_favorite = :filterByFavorite)
            AND (:createdAfterTimestamp IS NULL OR created >= :createdAfterTimestamp)
            AND (:filterByRead IS NULL OR was_read = :filterByRead)
            AND (
                (:ftsQuery IS NULL OR :ftsQuery = '') OR
                file_path IN (
                    SELECT file_path FROM comics_fts WHERE comics_fts MATCH :ftsQuery
                )
            )
    """
    )
    fun getComicsCountByCriteriaFlow(
        categoryId: Long?,
        filterByFavorite: Boolean?,
        createdAfterTimestamp: Long?,
        filterByRead: Boolean?,
        ftsQuery: String?
    ): kotlinx.coroutines.flow.Flow<Int>

    /** The cover every comic points at, hidden ones too. */
    @Query("SELECT cover_path FROM comics WHERE cover_path IS NOT NULL")
    suspend fun coverPaths(): List<String>

    /** @return how many rows changed: 0 when no comic has [filePath]. */
    @Query("UPDATE comics SET is_favorite = :isFavorite WHERE file_path = :filePath")
    suspend fun updateFavorite(filePath: Uri, isFavorite: Boolean): Int

    /** @return how many rows changed: 0 when no comic has [filePath]. */
    @Query("UPDATE comics SET reading_direction = :direction WHERE file_path = :filePath")
    suspend fun updateReadingDirection(filePath: Uri, direction: ReadingDirection): Int

    /**
     * Puts the comic in the category [categoryId], or in none for null.
     *
     * @return how many rows changed: 0 when no comic has [filePath].
     */
    @Query("UPDATE comics SET comic_category_id = :categoryId WHERE file_path = :filePath")
    suspend fun updateCategory(filePath: Uri, categoryId: Long?): Int

    @Query("UPDATE comics SET cover_path = :coverPath WHERE file_path = :filePath")
    suspend fun updateCoverPath(filePath: Uri, coverPath: Uri)

    /**
     * The reader's position, written alone (KI-08): only the reader-owned columns change, so nothing the scan
     * stored - the file name, the folder, the ComicInfo.xml fields - can be lost by a page turn.
     *
     * @return how many rows changed: 0 when no comic has [filePath].
     */
    @Query("UPDATE comics SET last_page = :lastPage, page_count = :pageCount, was_read = :read WHERE file_path = :filePath")
    suspend fun updateReadingProgress(filePath: Uri, lastPage: Int, pageCount: Int, read: Boolean): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNewComicsInternal(comics: List<ComicEntity>)

    @Update(entity = ComicEntity::class)
    suspend fun updateScanFieldsInternal(fields: List<ComicScanFields>)

    /**
     * Saves what a library scan found (KI-08). A comic seen for the first time is inserted whole; a known one has
     * only its scan-owned columns ([ComicScanFields]) updated, so its last page, read flag, favourite and category
     * are never written back from the copy the scan read earlier. Each comic's search row is replaced, never
     * duplicated, so a rescan leaves exactly one row per comic in `comics_fts`.
     */
    @Transaction
    suspend fun saveScannedComics(comics: List<ComicEntity>) {
        if (comics.isEmpty()) return
        insertNewComicsInternal(comics)
        updateScanFieldsInternal(comics.map { it.scanFields() })
        comics.map { it.filePath.toString() }.chunked(IN_CLAUSE_CHUNK).forEach { deleteListFromFtsInternal(it) }
        insertListIntoFts(
            comics.map { comic ->
                ComicFtsEntity(
                    filePath = comic.filePath.toString(),
                    title = comic.title,
                    author = comic.author
                )
            }
        )
    }

    /** The paths of the comics under [prefix] that the library still shows. [prefix] is `FolderDocumentPrefix.of`'s text. */
    @Query("SELECT file_path FROM comics WHERE is_hidden = 0 AND substr(file_path, 1, length(:prefix)) = :prefix")
    suspend fun visibleFilePathsUnder(prefix: String): List<String>

    @Query("UPDATE comics SET is_hidden = 1 WHERE file_path IN (:filePaths)")
    suspend fun hideComicsInternal(filePaths: List<String>)

    /**
     * Hides the comics at [filePaths]: the rows stay, with everything the user did to them. A path that is not a
     * comic is ignored. Bound in chunks, under SQLite's 999-argument limit, in one transaction.
     */
    @Transaction
    suspend fun hideComics(filePaths: List<String>) {
        filePaths.chunked(IN_CLAUSE_CHUNK).forEach { hideComicsInternal(it) }
    }

    /**
     * Hides every visible comic under [prefix] in one statement - the removal of a monitored folder.
     * `substr` and not `LIKE`: a tree id holds `%` and often `_`, which `LIKE` reads as wildcards.
     *
     * @return how many comics were hidden.
     */
    @Query("UPDATE comics SET is_hidden = 1 WHERE is_hidden = 0 AND substr(file_path, 1, length(:prefix)) = :prefix")
    suspend fun hideComicsUnder(prefix: String): Int

    @Query("SELECT COUNT(*) FROM comics WHERE is_hidden = 0 AND was_read = 1")
    fun getReadCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE is_hidden = 0 AND was_read = 0 AND last_page > 0")
    fun getInProgressCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE is_hidden = 0 AND file_name LIKE '%.cbz'")
    fun getCbzCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE is_hidden = 0 AND file_name LIKE '%.cbr'")
    fun getCbrCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE is_hidden = 0 AND file_name LIKE '%.cb7'")
    fun getCb7Count(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE is_hidden = 0 AND file_name LIKE '%.cbt'")
    fun getCbtCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE is_hidden = 0 AND file_name LIKE '%.pdf'")
    fun getPdfCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT author, COUNT(*) as count FROM comics WHERE is_hidden = 0 AND author IS NOT NULL AND author != '' GROUP BY author ORDER BY count DESC LIMIT :limit")
    fun getTopAuthors(limit: Int): kotlinx.coroutines.flow.Flow<List<AuthorCount>>
}
