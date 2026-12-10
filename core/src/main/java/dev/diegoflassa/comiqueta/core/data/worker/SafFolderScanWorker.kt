package dev.diegoflassa.comiqueta.core.data.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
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
import dev.diegoflassa.comiqueta.core.R
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import dev.diegoflassa.comiqueta.core.data.archive.ComicInfoMetadata
import dev.diegoflassa.comiqueta.core.data.database.dao.ComicsDao
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.data.preferences.PreferencesKeys
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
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
        private const val NOTIFICATION_ID = 1001
        private const val NOTIFICATION_CHANNEL_ID = "comic_scan_channel"
        const val TAG = "SafFolderScanWorker"
        const val KEY_ERROR_MESSAGE = "key_error_message"
        const val KEY_FOLDER_URI = "key_folder_uri"
        const val KEY_PROGRESS = "progress"
        const val KEY_CURRENT_COMIC_NAME = "current_comic_name"
        const val KEY_PROCESSED_COMICS_COUNT = "processed_comics_count"
        const val KEY_TOTAL_FILES_COUNT = "total_files_count"
        const val KEY_PROCESSED_FILES_COUNT = "processed_files_count"

        // Configuration for saving strategy
        private const val UNBATCHED_SAVE_THRESHOLD = 20
        private const val BATCH_SIZE_AFTER_THRESHOLD = 10
    }

    override suspend fun doWork(): Result {
        setForeground(getForegroundInfo(0, null, 0, 0, 0))
        var firstErrorMessage: String? = null
        val specificFolderUriString = inputData.getString(KEY_FOLDER_URI)

        val folderUrisToScan: List<Uri> = if (specificFolderUriString != null) {
            TimberLogger.logD(
                TAG,
                "[Comiqueta][SafFolderScanWorker] Starting specific scan for folder URI: $specificFolderUriString"
            )
            try {
                listOf(specificFolderUriString.toUri())
            } catch (ex: Exception) {
                ex.printStackTrace()
                FirebaseCrashlytics.getInstance().recordException(ex)
                val errorMessage = "Invalid specific folder URI provided: $specificFolderUriString"
                TimberLogger.logE(
                    TAG,
                    "[Comiqueta][SafFolderScanWorker] Invalid specific folder URI provided: ${LogRedaction.text(specificFolderUriString)}",
                    ex
                )
                val outputData = workDataOf(KEY_ERROR_MESSAGE to errorMessage)
                return Result.failure(outputData)
            }
        } else {
            TimberLogger.logD(TAG, "[Comiqueta][SafFolderScanWorker] Starting general scan of all persisted folders.")
            try {
                comicsFolderRepository.getPersistedPermissions().map { it.toUri() }
            } catch (ex: Exception) {
                ex.printStackTrace()
                FirebaseCrashlytics.getInstance().recordException(ex)
                val errorMessage = "Error fetching persisted folders for general scan."
                TimberLogger.logE(TAG, "[Comiqueta][SafFolderScanWorker] $errorMessage Repository error.", ex)
                val outputData = workDataOf(KEY_ERROR_MESSAGE to errorMessage)
                return Result.failure(outputData)
            }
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
                for ((index, uri) in folderUrisToScan.withIndex()) {
                    if (!isActive) break

                    // Guarded: a throw here fails the scope and every folder's scan with it (SafFolderScanWorkerTest).
                    val folderName = folderDisplayName(uri) ?: "Folder ${index + 1}"

                    // Initial indeterminate progress
                    if (totalFiles.get() == 0) {
                        setProgress(workDataOf(KEY_CURRENT_COMIC_NAME to "Calculating total files in $folderName..."))
                    }

                    val folderCount = countFilesRecursively(uri)
                    val newTotal = totalFiles.addAndGet(folderCount)
                    TimberLogger.logD(
                        TAG,
                        "[Comiqueta][SafFolderScanWorker] Counted $folderCount files in $folderName. New total: $newTotal"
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
                    if (firstErrorMessage == null) firstErrorMessage =
                        "Error accessing folder. Please check permissions."
                    anyFolderScanFailed = true
                    continue
                }

                if (rootDoc == null || !rootDoc.isDirectory) {
                    val errorMessage = "Folder not valid or not a directory: $folderUri"
                    FirebaseCrashlytics.getInstance().recordException(Exception(errorMessage))
                    TimberLogger.logW(TAG, "[Comiqueta][SafFolderScanWorker] Folder not valid or not a directory uri=${LogRedaction.uri(folderUri)}")
                    if (firstErrorMessage == null) firstErrorMessage =
                        "Invalid directory: $folderUri"
                    anyFolderScanFailed = true
                    continue
                }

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
                                    KEY_PROCESSED_FILES_COUNT to processed,
                                    KEY_TOTAL_FILES_COUNT to totalCount,
                                    KEY_PROCESSED_COMICS_COUNT to comicsCount
                                )
                            )
                            setForeground(
                                getForegroundInfo(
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
                } catch (ex: Exception) {
                    FirebaseCrashlytics.getInstance().recordException(ex)
                    val scanErrorMessage = "Error scanning folder: ${rootDoc.name}"
                    TimberLogger.logE(TAG, "[Comiqueta][SafFolderScanWorker] $scanErrorMessage uri=${LogRedaction.uri(folderUri)}", ex)
                    if (firstErrorMessage == null) firstErrorMessage = scanErrorMessage
                    anyFolderScanFailed = true
                }
            }
        }

        TimberLogger.logI(
            TAG, "[Comiqueta][SafFolderScanWorker] Finished processing all folder(s). Any folder scan failed: $anyFolderScanFailed"
        )

        return if (anyFolderScanFailed) {
            val finalErrorMessage = firstErrorMessage ?: "One or more folders failed to scan."
            TimberLogger.logW(TAG, "[Comiqueta][SafFolderScanWorker] Scan failed. Reporting message: $finalErrorMessage")
            val outputData = workDataOf(KEY_ERROR_MESSAGE to finalErrorMessage)
            Result.failure(outputData)
        } else {
            TimberLogger.logI(
                TAG,
                "[Comiqueta][SafFolderScanWorker] Scan completed successfully for all processed folder(s).${if (specificFolderUriString != null) " URI: $specificFolderUriString" else ""}"
            )

            // Save scan statistics to DataStore
            dataStore.edit { preferences ->
                preferences[PreferencesKeys.LAST_SCAN_TOTAL_FILES] = totalFiles.get()
                preferences[PreferencesKeys.LAST_SCAN_PROCESSED_COMICS] =
                    totalComicsProcessedCount.get()
            }

            Result.success()
        }
    }

    override suspend fun getForegroundInfo(): ForegroundInfo {
        return getForegroundInfo(0, null, 0, 0, 0)
    }

    private fun getForegroundInfo(
        progress: Int,
        comicName: String?,
        processed: Int,
        total: Int,
        comicsCount: Int
    ): ForegroundInfo {
        val title = appContext.getString(R.string.scan_notification_title)
        val content = if (total > 0) {
            if (comicName != null) {
                appContext.getString(
                    R.string.scanning_progress_detail,
                    comicName,
                    processed,
                    total,
                    comicsCount
                )
            } else {
                appContext.getString(
                    R.string.scanning_progress_no_name,
                    processed,
                    total,
                    comicsCount
                )
            }
        } else {
            if (comicName != null) {
                appContext.getString(R.string.scanning_current_comic, comicName)
            } else {
                appContext.getString(R.string.scan_notification_content)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = appContext.getString(R.string.scan_notification_channel_name)
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                channelName,
                NotificationManager.IMPORTANCE_LOW
            )
            val notificationManager =
                appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(appContext, NOTIFICATION_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setOngoing(true)
            .setProgress(100, progress, false)
            .build()

        return ForegroundInfo(NOTIFICATION_ID, notification)
    }

    /** The folder's name for the counting progress, or null when [uri] is not a tree; the scan loop reports it. */
    private fun folderDisplayName(uri: Uri): String? = try {
        DocumentFile.fromTreeUri(appContext, uri)?.name
    } catch (ex: IllegalArgumentException) {
        TimberLogger.logW(TAG, "[Comiqueta][SafFolderScanWorker] not a folder tree uri=${LogRedaction.uri(uri)}", ex)
        null
    }

    private fun countFilesRecursively(parentUri: Uri): Int {
        var count = 0
        try {
            val parentDoc = DocumentFile.fromTreeUri(appContext, parentUri)
            if (parentDoc != null && parentDoc.isDirectory) {
                // Using a stack for iterative traversal to avoid potential StackOverflowError on deep trees
                // although DocumentFile operations are slow, this is safer than the previous crashing implementation
                val stack = java.util.Stack<DocumentFile>()
                stack.push(parentDoc)

                while (stack.isNotEmpty()) {
                    val current = stack.pop()
                    val files = current.listFiles()
                    for (file in files) {
                        if (file.isDirectory) {
                            stack.push(file)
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
            try {
                comicsDao.saveScannedComics(batch)
                TimberLogger.logD(TAG, "[Comiqueta][SafFolderScanWorker] Final batch insert of ${batch.size} comics.")
            } catch (ex: Exception) {
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][SafFolderScanWorker] Error in final batch insert: ${ex.message}", ex)
            }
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
                    if (progressValue % 10 == 0 && (processed * 100 / total) != ((processed - 1).coerceAtLeast(
                            0
                        ) * 100 / total)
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
                    comicsFoundInDir++
                    val comicTitle = fileName.substringBeforeLast('.', fileName)
                    val currentTotal = totalFiles.get()
                    val comicProgress =
                        if (currentTotal > 0) (processed * 100 / currentTotal).coerceAtMost(100) else 0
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
                        try {
                            comicsDao.saveScannedComics(listOf(comicToSave))
                            TimberLogger.logD(
                                TAG,
                                "[Comiqueta][SafFolderScanWorker] Immediate insert for comic #${totalComicsProcessedCount.get()}: $fileName"
                            )
                        } catch (ex: Exception) {
                            FirebaseCrashlytics.getInstance().recordException(ex)
                            TimberLogger.logE(TAG, "[Comiqueta][SafFolderScanWorker] Error in immediate insert: ${ex.message}", ex)
                        }
                    } else {
                        batch.add(comicToSave)

                        if (batch.size >= BATCH_SIZE_AFTER_THRESHOLD) {
                            try {
                                comicsDao.saveScannedComics(batch)
                                TimberLogger.logD(
                                    TAG,
                                    "[Comiqueta][SafFolderScanWorker] Batch insert of ${batch.size} comics (Total processed: ${totalComicsProcessedCount.get()})."
                                )
                                batch.clear()
                            } catch (ex: Exception) {
                                FirebaseCrashlytics.getInstance().recordException(ex)
                                TimberLogger.logE(TAG, "[Comiqueta][SafFolderScanWorker] Error in batch insert: ${ex.message}", ex)
                            }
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
