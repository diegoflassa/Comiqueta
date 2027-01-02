package dev.diegoflassa.comiqueta.settings.ui

import android.net.Uri
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus

/** The most pages the viewer may decode ahead of the one on screen. */
internal const val MAX_PRELOAD_PAGES = 5

/**
 * Represents the complete state of the Settings screen.
 * @param comicsFolders List of monitored comic folders.
 * @param permissionDisplayStatuses Map of permission strings to their current display status.
 * @param isLoading True if initial data is being loaded.
 * @param viewerPagesToPreloadAhead Number of pages to preload in the comic viewer.
 * @param readingMode How the comic viewer lays pages out.
 * @param isAddFolderInFlight True from Add folder until the picked folder is saved or the picker is cancelled; the
 * add button is off meanwhile (UI_RULES §19).
 * @param isClearingLibrary True while the library is being cleared; the clear entry is off meanwhile.
 * @param pendingConfirmation The question on screen, or null. It survives rotation and process death.
 */
data class SettingsUIState(
    val comicsFolders: List<Uri> = emptyList(),
    val permissionDisplayStatuses: Map<String, PermissionDisplayStatus> = emptyMap(),
    val isLoading: Boolean = true,
    val viewerPagesToPreloadAhead: Int = ViewerPreferences.DEFAULT_PAGES_TO_PRELOAD_AHEAD,
    val readingMode: ReadingMode = ReadingMode.SINGLE,
    val readingDirection: ReadingDirection = ReadingDirection.LEFT_TO_RIGHT,
    val isPageFlipSoundEnabled: Boolean = false,
    val pageFlipSoundVolume: Int = ViewerPreferences.DEFAULT_PAGE_FLIP_SOUND_VOLUME,
    val isEdgeMatchingEnabled: Boolean = false,
    val isAddFolderInFlight: Boolean = false,
    val isClearingLibrary: Boolean = false,
    val pendingConfirmation: PendingConfirmation? = null
)
