package dev.diegoflassa.comiqueta.core.domain.model

/**
 * The library scan as Home shows it: where it stands, how far it got and, once it failed, why. The counts are those
 * the scan last reported, and 0 before it reports any.
 */
data class LibraryScan(
    val status: LibraryScanStatus,
    val progress: Int = 0,
    val currentComicName: String? = null,
    val currentFolderName: String? = null,
    val processedComicsCount: Int = 0,
    val totalFiles: Int = 0,
    val processedFiles: Int = 0,
    val error: LibraryScanError? = null,
)

/** Why a scan failed, as far as the user can do something about it. The screen that shows it has the words. */
enum class LibraryScanError {
    /** A monitored folder does not answer: its card is out, or the access to it is gone. */
    FOLDER_UNAVAILABLE,

    /** A folder answered, and reading it stopped half way. */
    FOLDER_NOT_READ
}

/** Where a scan stands. A scan blocked on other work is not one Home shows, so it has no status here. */
enum class LibraryScanStatus {
    ENQUEUED,
    RUNNING,
    SUCCEEDED,
    FAILED,
    CANCELLED;

    /** Waiting to run or running. */
    val isInProgress: Boolean get() = this == ENQUEUED || this == RUNNING

    /** Over for good: it succeeded, failed or was cancelled. */
    val isFinished: Boolean get() = this == SUCCEEDED || this == FAILED || this == CANCELLED
}
