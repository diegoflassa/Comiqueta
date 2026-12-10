package dev.diegoflassa.comiqueta.core.domain.model

/**
 * The library scan as Home shows it: where it stands, how far it got and, once it failed, why. The counts are those
 * the scan last reported, and 0 before it reports any.
 */
data class LibraryScan(
    val status: LibraryScanStatus,
    val progress: Int = 0,
    val currentComicName: String? = null,
    val processedComicsCount: Int = 0,
    val totalFiles: Int = 0,
    val processedFiles: Int = 0,
    val errorMessage: String? = null,
)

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
