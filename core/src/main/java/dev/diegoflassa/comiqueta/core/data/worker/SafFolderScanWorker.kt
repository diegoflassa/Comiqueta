package dev.diegoflassa.comiqueta.core.data.worker

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.documentfile.provider.DocumentFile
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import dev.diegoflassa.comiqueta.core.data.archive.ComicInfoMetadata
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.preferences.PreferencesKeys
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
import dev.diegoflassa.comiqueta.core.data.util.FolderNesting
import dev.diegoflassa.comiqueta.core.domain.model.LibraryScanError
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

@HiltWorker
class SafFolderScanWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val comicsDao: ComicsDao,
    private val comicsFolderRepository: IComicsFolderRepository,
    private val dataStore: DataStore<Preferences>,
    private val comicReader: ComicDocumentReader
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val TAG = "SafFolderScanWorker"

        /** The name of a [LibraryScanError], in the output of a scan that failed for a known reason. */
        const val KEY_ERROR = "key_error"
        const val KEY_FOLDER_URI = "key_folder_uri"
        const val KEY_PROGRESS = "progress"
        const val KEY_CURRENT_COMIC_NAME = "current_comic_name"
        const val KEY_CURRENT_FOLDER_NAME = "current_folder_name"
        const val KEY_PROCESSED_COMICS_COUNT = "processed_comics_count"
        const val KEY_TOTAL_FILES_COUNT = "total_files_count"
        const val KEY_PROCESSED_FILES_COUNT = "processed_files_count"

        // Configuration for saving strategy
        private const val UNBATCHED_SAVE_THRESHOLD = 20
        private const val BATCH_SIZE_AFTER_THRESHOLD = 10
    }

    private val notification = ScanNotification(appContext)
    private val missingComicsHider = MissingComicsHider(comicsDao)
    private var isForegroundRefused = false

    /** Every folder the app holds. One inside another is read on its own, so the outer one's walk goes around it. */
    private var monitoredFolders: List<String> = emptyList()

    /** The document ids of the folders the walk in hand goes around; see [monitoredFolders]. */
    private var foldersReadOnTheirOwn: Set<String> = emptySet()

    /** The comic files the walk of the monitored folder in hand has found; [doWork] walks one folder at a time. */
    private val seenComicPaths = HashSet<String>()

    /** The name of the folder that holds the comic in hand, for the progress; one folder is read at a time. */
    private var folderOfComicInHand: String? = null

    override suspend fun doWork(): Result {
        showInForeground(getForegroundInfo())
        var firstError: LibraryScanError? = null
        val specificFolderUriString = inputData.getString(KEY_FOLDER_URI)

        monitoredFolders = try {
            comicsFolderRepository.getPersistedPermissions()
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(TAG, "[Comiqueta][SafFolderScanWorker] Error fetching persisted folders. Repository error.", ex)
            return Result.failure()
        }

        val folderUrisToScan: List<Uri> = if (specificFolderUriString != null) {
            TimberLogger.logD(
                TAG,
                "[Comiqueta][SafFolderScanWorker] Starting specific scan for folder URI: $specificFolderUriString"
            )
            listOf(specificFolderUriString.toUri())
        } else {
            TimberLogger.logD(TAG, "[Comiqueta][SafFolderScanWorker] Starting general scan of all persisted folders.")
            monitoredFolders.map { it.toUri() }
        }

        if (folderUrisToScan.isEmpty()) {
            TimberLogger.logI(TAG, "[Comiqueta][SafFolderScanWorker] Scan finished successfully.")

            // Save scan statistics to DataStore
            dataStore.edit { preferences ->
                preferences[PreferencesKeys.LAST_SCAN_TOTAL_FILES] = 0
                preferences[PreferencesKeys.LAST_SCAN_PROCESSED_COMICS] = 0
            }

            return Result.success()
        }

        TimberLogger.logI(TAG, "[Comiqueta][SafFolderScanWorker] Found ${folderUrisToScan.size} folder(s) to scan.")

        // Initialize state variables
        val totalFiles = AtomicInteger(0)
        val totalComicsProcessedCount = AtomicInteger(0)
        var processedFilesCount = 0
        var lastUpdateMillis = 0L
        var anyFolderScanFailed = false
        var lastKnownComicName: String? = null

        coroutineScope {
            // 1. Launch background counting task (Parallel)
            launch(Dispatchers.IO) {
                TimberLogger.logI(TAG, "[Comiqueta][SafFolderScanWorker] Starting parallel background file counting...")
                for (uri in folderUrisToScan) {
                    if (!isActive) break

                    val folderCount = countFilesRecursively(uri)
                    val newTotal = totalFiles.addAndGet(folderCount)
                    TimberLogger.logD(
                        TAG,
                        "[Comiqueta][SafFolderScanWorker] Counted $folderCount files uri=${LogRedaction.uri(uri)}. New total: $newTotal"
                    )
                }
                TimberLogger.logI(
                    TAG,
                    "[Comiqueta][SafFolderScanWorker] Background counting finished. Final total files: ${totalFiles.get()}"
                )
            }

            // 2. Start Scanning Immediately (Parallel)
            for (folderUri in folderUrisToScan) {
                if (!isActive) break

                TimberLogger.logD(TAG, "[Comiqueta][SafFolderScanWorker] processing folder uri=${LogRedaction.uri(folderUri)}")
                val rootDoc = try {
                    DocumentFile.fromTreeUri(appContext, folderUri)
                } catch (ex: Exception) {
                    FirebaseCrashlytics.getInstance().recordException(ex)
                    TimberLogger.logE(TAG, "[Comiqueta][SafFolderScanWorker] Error accessing folder uri=${LogRedaction.uri(folderUri)}", ex)
                    firstError = firstError ?: LibraryScanError.FOLDER_UNAVAILABLE
                    anyFolderScanFailed = true
                    continue
                }

                if (rootDoc == null || !rootDoc.isDirectory) {
                    val errorMessage = "Folder not valid or not a directory: ${LogRedaction.uri(folderUri)}"
                    FirebaseCrashlytics.getInstance().recordException(Exception(errorMessage))
                    TimberLogger.logW(TAG, "[Comiqueta][SafFolderScanWorker] Folder not valid or not a directory uri=${LogRedaction.uri(folderUri)}")
                    firstError = firstError ?: LibraryScanError.FOLDER_UNAVAILABLE
                    anyFolderScanFailed = true
                    continue
                }

                seenComicPaths.clear()
                foldersReadOnTheirOwn = FolderNesting.idsInside(folderUri, monitoredFolders)
                try {
                    TimberLogger.logD(
                        TAG,
                        "[Comiqueta][SafFolderScanWorker] Scanning document tree for: ${rootDoc.name} (URI: $folderUri)"
                    )
                    processedFilesCount = scanDocumentFileForComics(
                        rootDoc,
                        processedFilesCount,
                        totalFiles,
                        totalComicsProcessedCount
                    ) { progress, comicName, processed, totalCount, comicsCount ->
                        if (comicName != null) {
                            lastKnownComicName = comicName
                        }
                        val currentTime = System.currentTimeMillis()
                        // Update progress every 500ms OR if we have a new comic name to show
                        if (currentTime - lastUpdateMillis > 500 || comicName != null) {
                            lastUpdateMillis = currentTime
                            // If totalCount is 0 (still counting), we can pass 0 or a placeholder.
                            // The UI should handle totalCount=0 gracefully (e.g. infinite progress).
                            setProgress(
                                workDataOf(
                                    KEY_PROGRESS to progress,
                                    KEY_CURRENT_COMIC_NAME to lastKnownComicName,
                                    KEY_CURRENT_FOLDER_NAME to folderOfComicInHand,
                                    KEY_PROCESSED_FILES_COUNT to processed,
                                    KEY_TOTAL_FILES_COUNT to totalCount,
                                    KEY_PROCESSED_COMICS_COUNT to comicsCount
                                )
                            )
                            showInForeground(
                                notification.info(
                                    progress,
                                    lastKnownComicName,
                                    processed,
                                    totalCount,
                                    comicsCount
                                )
                            )
                        }
                    }
                    TimberLogger.logD(TAG, "[Comiqueta][SafFolderScanWorker] scan finished uri=${LogRedaction.uri(folderUri)}")
                    missingComicsHider.hideMissing(
                        folder = folderUri,
                        seen = seenComicPaths,
                        folderAnswers = { rootDoc.exists() && rootDoc.isDirectory },
                        // A comic of a folder read on its own is in the library through that one
                        fileExists = {
                            !FolderNesting.isUnder(it, foldersReadOnTheirOwn) &&
                                DocumentFile.fromSingleUri(appContext, it)?.exists() == true
                        }
                    )
                } catch (cex: CancellationException) {
                    throw cex // WorkManager stopped the scan: not a folder that failed
                } catch (ex: Exception) {
                    FirebaseCrashlytics.getInstance().recordException(ex)
                    TimberLogger.logE(TAG, "[Comiqueta][SafFolderScanWorker] Error scanning folder uri=${LogRedaction.uri(folderUri)}", ex)
                    firstError = firstError ?: LibraryScanError.FOLDER_NOT_READ
                    anyFolderScanFailed = true
                }
            }
        }

        TimberLogger.logI(
            TAG, "[Comiqueta][SafFolderScanWorker] Finished processing all folder(s). Any folder scan failed: $anyFolderScanFailed"
        )

        return if (anyFolderScanFailed) {
            TimberLogger.logW(TAG, "[Comiqueta][SafFolderScanWorker] Scan failed. error=$firstError")
            Result.failure(workDataOf(KEY_ERROR to firstError?.name))
        } else {
            TimberLogger.logI(
                TAG,
                "[Comiqueta][SafFolderScanWorker] Scan completed successfully for all processed folder(s).${if (specificFolderUriString != null) " URI: ${LogRedaction.uri(specificFolderUriString.toUri())}" else ""}"
            )

            // Save scan statistics to DataStore
            dataStore.edit { preferences ->
                preferences[PreferencesKeys.LAST_SCAN_TOTAL_FILES] = totalFiles.get()
                preferences[PreferencesKeys.LAST_SCAN_PROCESSED_COMICS] =
                    totalComicsProcessedCount.get()
            }
            UnusedCovers(appContext, comicsDao).delete()

            Result.success()
        }
    }

    override suspend fun getForegroundInfo(): ForegroundInfo = notification.info(0, null, 0, 0, 0)

    /**
     * Shows [info] while the scan runs. From Android 12 the system refuses it to a scan it starts again in the
     * background, which then goes on without a notification: a library that is not read would be worse.
     */
    private suspend fun showInForeground(info: ForegroundInfo) {
        if (isForegroundRefused) return
        try {
            setForeground(info)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalStateException) {
            isForegroundRefused = true
            TimberLogger.logW(TAG, "[Comiqueta][SafFolderScanWorker] the system refused the notification, scanning without it", e)
        }
    }

    private fun countFilesRecursively(parentUri: Uri): Int {
        var count = 0
        try {
            val parentDoc = DocumentFile.fromTreeUri(appContext, parentUri)
            if (parentDoc != null && parentDoc.isDirectory) {
                // Using a stack for iterative traversal to avoid potential StackOverflowError on deep trees
                // although DocumentFile operations are slow, this is safer than the previous crashing implementation
                val readOnTheirOwn = FolderNesting.idsInside(parentUri, monitoredFolders)
                val stack = java.util.Stack<DocumentFile>()
                stack.push(parentDoc)

                while (stack.isNotEmpty()) {
                    val current = stack.pop()
                    val files = current.listFiles()
                    for (file in files) {
                        if (file.isDirectory) {
                            if (!FolderNesting.isOneOf(file.uri, readOnTheirOwn)) stack.push(file)
                        } else {
                            count++
                        }
                    }
                }
            } else {
                TimberLogger.logW(TAG, "[Comiqueta][SafFolderScanWorker] parent uri is not a directory or invalid uri=${LogRedaction.uri(parentUri)}")
            }
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
            TimberLogger.logE(TAG, "[Comiqueta][SafFolderScanWorker] error counting files uri=${LogRedaction.uri(parentUri)}", e)
        }
        return count
    }

    private suspend fun scanDocumentFileForComics(
        dir: DocumentFile,
        currentProcessed: Int,
        totalFiles: AtomicInteger,
        totalComicsProcessedCount: AtomicInteger,
        onProgressUpdate: suspend (Int, String?, Int, Int, Int) -> Unit
    ): Int {
        var processed = currentProcessed
        val batch = mutableListOf<ComicEntity>()

        processed = scanDocumentFileRecursively(
            dir,
            processed,
            totalFiles,
            totalComicsProcessedCount,
            batch,
            onProgressUpdate
        )

        // Final flush for remaining comics in batch
        if (batch.isNotEmpty()) {
            comicsDao.saveScannedComicsOrReport(batch, "final batch insert")
        }

        return processed
    }

    private suspend fun scanDocumentFileRecursively(
        dir: DocumentFile,
        currentProcessed: Int,
        totalFiles: AtomicInteger,
        totalComicsProcessedCount: AtomicInteger,
        batch: MutableList<ComicEntity>,
        onProgressUpdate: suspend (Int, String?, Int, Int, Int) -> Unit
    ): Int {
        var processed = currentProcessed

        val files = dir.listFiles()
        TimberLogger.logD(
            TAG,
            "[Comiqueta][SafFolderScanWorker] Starting recursive scan for directory: ${dir.name} (Contains ${files.size} files/dirs)"
        )

        var comicsFoundInDir = 0
        for (file in files) {
            if (file.isDirectory) {
                if (FolderNesting.isOneOf(file.uri, foldersReadOnTheirOwn)) {
                    TimberLogger.logI(
                        TAG,
                        "[Comiqueta][SafFolderScanWorker] going around a folder monitored on its own uri=${LogRedaction.uri(file.uri)}"
                    )
                    continue
                }
                TimberLogger.logD(
                    TAG, "[Comiqueta][SafFolderScanWorker] Found subdirectory: ${file.name}, recursing..."
                )
                processed = scanDocumentFileRecursively(
                    file,
                    processed,
                    totalFiles,
                    totalComicsProcessedCount,
                    batch,
                    onProgressUpdate
                )
            } else {
                processed++
                val total = totalFiles.get()
                if (total > 0) {
                    val progressValue = (processed * 100 / total).coerceAtMost(100)
                    if (progressValue % 10 == 0 && (processed * 100 / total) != (
                            (processed - 1).coerceAtLeast(
                                0
                            ) * 100 / total
                            )
                    ) {
                        TimberLogger.logI(
                            TAG,
                            "[Comiqueta][SafFolderScanWorker] Scanning progress: $progressValue% ($processed/$total files)"
                        )
                    }
                    onProgressUpdate(
                        progressValue,
                        null,
                        processed,
                        total,
                        totalComicsProcessedCount.get()
                    )
                } else {
                    onProgressUpdate(0, null, processed, 0, totalComicsProcessedCount.get())
                }

                val fileName = file.name ?: ""
                val fileUri = file.uri
                val fileExtension = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)

                TimberLogger.logD(
                    TAG, "[Comiqueta][SafFolderScanWorker] Checking file: $fileName, Ext: $fileExtension, URI: $fileUri"
                )

                val comicType = ComicFileType.forLibrary(fileName)
                if (comicType != null) {
                    // The file is there, whatever becomes of its cover or its save: MissingComicsHider keeps it.
                    seenComicPaths.add(fileUri.toString())
                    comicsFoundInDir++
                    val comicTitle = fileName.substringBeforeLast('.', fileName)
                    val currentTotal = totalFiles.get()
                    val comicProgress =
                        if (currentTotal > 0) (processed * 100 / currentTotal).coerceAtMost(100) else 0
                    folderOfComicInHand = dir.name
                    onProgressUpdate(
                        comicProgress,
                        comicTitle,
                        processed,
                        currentTotal,
                        totalComicsProcessedCount.get() + 1
                    ) // +1 because we are about to increment it
                    var coverImageUri: Uri? = null
                    var comicInfo: ComicInfoMetadata? = null
                    var pageCount: Int? = null

                    val existingComic = comicsDao.getComicByFilePath(fileUri)
                    val fileLastModified = file.lastModified()

                    var needsExtraction = true
                    if (existingComic != null && existingComic.lastModified == fileLastModified) {
                        val currentCoverPath = existingComic.coverPath
                        if (currentCoverPath != null) {
                            val coverFile = File(currentCoverPath.path ?: "")
                            if (coverFile.exists()) {
                                coverImageUri = currentCoverPath
                                needsExtraction = false
                                TimberLogger.logD(
                                    TAG,
                                    "[Comiqueta][SafFolderScanWorker] Skipping thumbnail extraction for $fileName (already exists and valid)"
                                )
                            }
                        }
                    }

                    if (needsExtraction) {
                        TimberLogger.logD(TAG, "[Comiqueta][SafFolderScanWorker] extracting cover/metadata file=${LogRedaction.fileName(fileName)}")
                        val (cover, info, pages) = readCoverAndComicInfo(file, comicType)
                        coverImageUri = cover
                        comicInfo = info
                        pageCount = pages
                    }

                    val comicToSave: ComicEntity = existingComic?.copy(
                        title = comicTitle,
                        fileName = fileName,
                        folderPath = dir.uri,
                        coverPath = coverImageUri ?: existingComic.coverPath,
                        author = comicInfo?.writer ?: existingComic.author,
                        volume = comicInfo?.volume ?: existingComic.volume,
                        number = comicInfo?.number ?: existingComic.number,
                        year = comicInfo?.year ?: existingComic.year,
                        pageCount = pageCount ?: existingComic.pageCount,
                        lastModified = fileLastModified
                    )
                        ?: ComicEntity(
                            filePath = fileUri,
                            title = comicTitle,
                            fileName = fileName,
                            folderPath = dir.uri,
                            coverPath = coverImageUri,
                            author = comicInfo?.writer,
                            volume = comicInfo?.volume,
                            number = comicInfo?.number,
                            year = comicInfo?.year,
                            pageCount = pageCount ?: 0,
                            lastModified = fileLastModified
                        )

                    if (totalComicsProcessedCount.incrementAndGet() <= UNBATCHED_SAVE_THRESHOLD) {
                        val what = "immediate insert of comic #${totalComicsProcessedCount.get()}"
                        comicsDao.saveScannedComicsOrReport(listOf(comicToSave), what)
                    } else {
                        batch.add(comicToSave)

                        if (batch.size >= BATCH_SIZE_AFTER_THRESHOLD) {
                            val what = "batch insert (total processed: ${totalComicsProcessedCount.get()})"
                            if (comicsDao.saveScannedComicsOrReport(batch, what)) batch.clear()
                        }
                    }
                } else {
                    TimberLogger.logD(
                        TAG, "[Comiqueta][SafFolderScanWorker] Skipping non-comic file: $fileName (ext: $fileExtension)"
                    )
                }
            }
        }
        if (comicsFoundInDir > 0) {
            TimberLogger.logI(TAG, "[Comiqueta][SafFolderScanWorker] found $comicsFoundInDir comic(s) in dir=${LogRedaction.fileName(dir.name)}")
        }
        return processed
    }

    /**
     * The cover, ComicInfo.xml and page count of [comicFile], read by the same [ComicDocumentReader] the viewer
     * opens it with, so the cover is the viewer's page 1 (PLAN_45 C1) and the count is the viewer's (KI-08). Each
     * is null when it cannot be read, and the failure is logged.
     */
    private suspend fun readCoverAndComicInfo(
        comicFile: DocumentFile,
        type: ComicFileType
    ): Triple<Uri?, ComicInfoMetadata?, Int?> = withContext(Dispatchers.IO) {
        val name = comicFile.name ?: "unknown_comic_${System.currentTimeMillis()}"
        try {
            val scanned = comicReader.readForLibrary(comicFile.uri, type, name)
            val coverUri = scanned.cover?.let { cover ->
                try {
                    CoverUtils.saveBitmapToCache(appContext, cover, name)
                } finally {
                    cover.recycle()
                }
            }
            Triple(coverUri, scanned.comicInfo, scanned.pageCount)
        } catch (e: CancellationException) {
            throw e
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(
                TAG,
                "[Comiqueta][SafFolderScanWorker] Error reading the cover and ComicInfo.xml of file=${LogRedaction.fileName(comicFile.name)}: ${ex.message}",
                ex
            )
            Triple(null, null, null)
        }
    }
}
