package dev.diegoflassa.comiqueta.core.data.repository

import android.content.Context
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.database.dao.CategoryDao
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.AuthorCount
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.mappers.asExternalModel
import dev.diegoflassa.comiqueta.core.data.preferences.PreferencesKeys
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
import dev.diegoflassa.comiqueta.core.data.util.FolderDocumentPrefix
import dev.diegoflassa.comiqueta.core.domain.model.AuthorStat
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ComicsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val comicsDao: ComicsDao,
    private val categoryDao: CategoryDao,
    private val dataStore: DataStore<Preferences>
) : IComicsRepository {

    companion object {
        private val tag = "" + ComicsRepository::class.simpleName
        private const val DAYS_CONSIDERED_NEW = 7

        /** What the `unicode61` tokenizer splits on: whatever is not a letter, an accent or a digit of any script. */
        private val FTS_SEPARATORS = Regex("[^\\p{L}\\p{M}\\p{N}\\p{Co}]+")

        /**
         * The FTS4 query for what the user typed: its words, each quoted so that none is read as an operator, all
         * required and the last matched by its start. Handed over as typed, "Spider-Man" meant "Spider without
         * Man" and a lone quote was a malformed query. Null - no filtering - for blank text; text with no word in
         * it matches nothing.
         */
        private fun ftsQueryFor(typed: String?): String? {
            if (typed.isNullOrBlank()) return null
            val words = typed.split(FTS_SEPARATORS).filter { it.isNotEmpty() }
            return if (words.isEmpty()) {
                "\"\""
            } else {
                words.joinToString(separator = "\" \"", prefix = "\"", postfix = "*\"")
            }
        }
    }

    override fun getComicsPaginated(
        categoryId: Long?,
        flags: Set<ComicFlags>,
        pageSize: Int,
        searchQuery: String?
    ): Flow<PagingData<Comic>> {
        val pagerFlow: Flow<PagingData<ComicEntity>> = Pager(
            config = PagingConfig(
                pageSize = pageSize,
                enablePlaceholders = false,
                prefetchDistance = pageSize / 2,
                initialLoadSize = pageSize * 3
            ),
            pagingSourceFactory = {
                val filterByFavorite: Boolean? =
                    if (flags.contains(ComicFlags.FAVORITE)) true else null
                val filterByRead: Boolean? = if (flags.contains(ComicFlags.READ)) true else null

                val createdAfterTimestamp: Long? = if (flags.contains(ComicFlags.NEW)) {
                    System.currentTimeMillis() - TimeUnit.DAYS.toMillis(DAYS_CONSIDERED_NEW.toLong())
                } else {
                    null
                }

                val effectiveFtsQuery = ftsQueryFor(searchQuery)

                // Launch a coroutine to perform the count and log in the background
                CoroutineScope(Dispatchers.IO).launch {
                    val count = comicsDao.getComicsCountByCriteriaFlow(
                        categoryId = categoryId,
                        filterByFavorite = filterByFavorite,
                        createdAfterTimestamp = createdAfterTimestamp,
                        filterByRead = filterByRead,
                        ftsQuery = effectiveFtsQuery
                    )
                        // The page reports a database that fails; a count that is only logged must not close the app
                        .catch { TimberLogger.logW(tag, "[Comiqueta][Comics] the comics could not be counted for the log", it) }
                        .firstOrNull()
                    TimberLogger.logI(tag, "[Comiqueta][Comics] Count: $count, CategoryId: $categoryId, Favorite: $filterByFavorite, CreatedAfter: $createdAfterTimestamp, Read: $filterByRead, FTS Search: '${LogRedaction.text(effectiveFtsQuery)}', Flags: $flags")
                }

                comicsDao.getComicsPagingSource(
                    categoryId = categoryId,
                    filterByFavorite = filterByFavorite,
                    createdAfterTimestamp = createdAfterTimestamp,
                    filterByRead = filterByRead,
                    ftsQuery = effectiveFtsQuery
                )
            }
        ).flow

        return pagerFlow.map { pagingData: PagingData<ComicEntity> ->
            pagingData.map { comicEntity: ComicEntity ->
                comicEntity.asExternalModel()
            }
        }
    }

    override suspend fun getComicByFilePath(filePath: String): Comic? {
        return comicsDao.getComicByFilePath(filePath.toUri())?.asExternalModel()
    }

    override suspend fun updateReadingProgress(
        filePath: String,
        lastPageRead: Int,
        pageCount: Int,
        hasBeenRead: Boolean
    ): Boolean {
        val uri = filePath.toUri()
        val changed = comicsDao.updateReadingProgress(uri, lastPageRead, pageCount, hasBeenRead)
        if (changed == 0) {
            TimberLogger.logW(tag, "[Comiqueta][Comics] reading progress not saved: no comic at uri=${LogRedaction.uri(uri)}")
        } else {
            TimberLogger.logD(tag, "[Comiqueta][Comics] reading progress saved: page index=$lastPageRead of $pageCount, read=$hasBeenRead")
        }
        return changed > 0
    }

    override suspend fun setFavorite(filePath: String, isFavorite: Boolean): Boolean {
        val changed = comicsDao.updateFavorite(filePath.toUri(), isFavorite)
        TimberLogger.logI(tag, "[Comiqueta][Comics] favourite=$isFavorite saved for $changed comic(s)")
        return changed > 0
    }

    override suspend fun setReadingDirection(filePath: String, direction: ReadingDirection): Boolean {
        val changed = comicsDao.updateReadingDirection(filePath.toUri(), direction)
        TimberLogger.logI(tag, "[Comiqueta][Comics] readingDirection=$direction saved for $changed comic(s)")
        return changed > 0
    }

    override suspend fun setCategory(filePath: String, categoryId: Long?): Boolean {
        val changed = comicsDao.updateCategory(filePath.toUri(), categoryId)
        TimberLogger.logI(tag, "[Comiqueta][Comics] categoryId=$categoryId saved for $changed comic(s)")
        return changed > 0
    }

    override suspend fun hideComicsOfFolder(folderUri: String): Int {
        val hidden = comicsDao.hideComicsUnder(FolderDocumentPrefix.of(folderUri.toUri()))
        TimberLogger.logI(tag, "[Comiqueta][Comics] folder removed: $hidden comic(s) hidden")
        return hidden
    }

    override suspend fun clearAllComics() {
        comicsDao.clearAllComicsAndFts()
        val deleted = withContext(Dispatchers.IO) { CoverUtils.coverFiles(context).count { it.delete() } }
        TimberLogger.logI(tag, "[Comiqueta][Comics] library cleared, $deleted cover file(s) deleted")
    }

    override suspend fun updateComicCover(filePath: String, coverPath: String) {
        comicsDao.updateCoverPath(filePath.toUri(), coverPath.toUri())
    }

    override fun getCollectionStats(): Flow<CollectionStats> {
        return combine(
            comicsDao.getComicsCountByCriteriaFlow(null, null, null, null, null)
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: Total Comics = $it") },
            comicsDao.getReadCount()
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: Read Comics = $it") },
            comicsDao.getInProgressCount()
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: In Progress = $it") },
            comicsDao.getComicsCountByCriteriaFlow(null, true, null, null, null)
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: Favorites = $it") },
            categoryDao.getUserCategoryCount()
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: Categories = $it") },
            comicsDao.getCbzCount()
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: CBZ = $it") },
            comicsDao.getCbrCount()
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: CBR = $it") },
            comicsDao.getCb7Count()
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: CB7 = $it") },
            comicsDao.getCbtCount()
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: CBT = $it") },
            comicsDao.getPdfCount()
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: PDF = $it") },
            dataStore.data
                .catch {
                    TimberLogger.logE(tag, "[Comiqueta][Comics] Error reading DataStore", it)
                    emit(androidx.datastore.preferences.core.emptyPreferences())
                }
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: DataStore Preferences = $it") },
            comicsDao.getTopAuthors(5)
                .onEach { TimberLogger.logD(tag, "[Comiqueta][Comics] Flow emit: Top Authors = ${it.size}") }
        ) { args ->
            val totalComics = args[0] as Int
            val readComics = args[1] as Int
            val inProgressComics = args[2] as Int
            val favoriteComics = args[3] as Int
            val totalCategories = args[4] as Int
            val cbzCount = args[5] as Int
            val cbrCount = args[6] as Int
            val cb7Count = args[7] as Int
            val cbtCount = args[8] as Int
            val pdfCount = args[9] as Int
            val preferences = args[10] as Preferences
            // combine() hands back Array<Any?>, so element 11 can only be narrowed by
            // inspecting it. filterIsInstance checks each element instead of asserting the
            // whole list, which is what made the plain cast unchecked.
            val topAuthorsList = (args[11] as List<*>).filterIsInstance<AuthorCount>()

            val lastScanTotalFiles = preferences[PreferencesKeys.LAST_SCAN_TOTAL_FILES] ?: 0
            val lastScanProcessedComics = preferences[PreferencesKeys.LAST_SCAN_PROCESSED_COMICS] ?: 0

            val topAuthors = topAuthorsList.map {
                AuthorStat(it.author ?: "Unknown", it.count)
            }

            CollectionStats(
                totalComics = totalComics,
                readComics = readComics,
                inProgressComics = inProgressComics,
                unreadComics = totalComics - readComics - inProgressComics,
                favoriteComics = favoriteComics,
                totalCategories = totalCategories,
                cbzCount = cbzCount,
                cbrCount = cbrCount,
                cb7Count = cb7Count,
                cbtCount = cbtCount,
                pdfCount = pdfCount,
                lastScanTotalFiles = lastScanTotalFiles,
                lastScanProcessedComics = lastScanProcessedComics,
                topAuthors = topAuthors
            )
        }
    }
}
