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

/**
 * How many file paths one `IN (...)` delete binds: well under SQLite's 999-argument limit on the oldest
 * supported Android, whatever batch size a caller saves.
 */
private const val FTS_DELETE_CHUNK = 500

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
     * PagingSource for comics with FTS, ordered by title as the user's language reads it and, for the same title,
     * by path, so that pages never overlap. `LOCALIZED` is a collation of Android's own SQLite: a bundled driver has
     * none.
     * @param ftsQuery The FTS-formatted search query (e.g., "searchTerm*").
     *                 If null or empty, FTS search is bypassed.
     */
    @Query(
        """
        SELECT * FROM comics
        WHERE
            (:categoryId IS NULL OR comic_category_id = :categoryId) 
            AND (:filterByFavorite IS NULL OR is_favorite = :filterByFavorite)
            AND (:createdAfterTimestamp IS NULL OR created >= :createdAfterTimestamp)
            AND (:filterByRead IS NULL OR was_read = :filterByRead)
            AND (
                (:ftsQuery IS NULL OR :ftsQuery = '') OR
                file_path IN (
                    SELECT file_path FROM comics_fts WHERE comics_fts MATCH :ftsQuery
                )
            )
        ORDER BY title COLLATE LOCALIZED ASC, file_path ASC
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
            (:categoryId IS NULL OR comic_category_id = :categoryId) 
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
        comics.map { it.filePath.toString() }.chunked(FTS_DELETE_CHUNK).forEach { deleteListFromFtsInternal(it) }
        insertListIntoFts(
            comics.map { comic ->
                ComicFtsEntity(
                    filePath = comic.filePath.toString(),
                    title = comic.title,
                    author = comic.author,
                    fileName = comic.fileName
                )
            }
        )
    }

    @Query("SELECT COUNT(*) FROM comics WHERE was_read = 1")
    fun getReadCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE was_read = 0 AND last_page > 0")
    fun getInProgressCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE file_name LIKE '%.cbz'")
    fun getCbzCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE file_name LIKE '%.cbr'")
    fun getCbrCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE file_name LIKE '%.cb7'")
    fun getCb7Count(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE file_name LIKE '%.cbt'")
    fun getCbtCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT COUNT(*) FROM comics WHERE file_name LIKE '%.pdf'")
    fun getPdfCount(): kotlinx.coroutines.flow.Flow<Int>

    @Query("SELECT author, COUNT(*) as count FROM comics WHERE author IS NOT NULL AND author != '' GROUP BY author ORDER BY count DESC LIMIT :limit")
    fun getTopAuthors(limit: Int): kotlinx.coroutines.flow.Flow<List<AuthorCount>>
}
