package dev.diegoflassa.comiqueta.settings.ui

import android.net.Uri
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus

/**
 * Represents the complete state of the Settings screen.
 * @param comicsFolders List of monitored comic folders.
 * @param permissionDisplayStatuses Map of permission strings to their current display status.
 * @param isLoading True if initial data is being loaded.
 * @param viewerPagesToPreloadAhead Number of pages to preload in the comic viewer.
 */
data class SettingsUIState(
    val comicsFolders: List<Uri> = emptyList(),
    val permissionDisplayStatuses: Map<String, PermissionDisplayStatus> = emptyMap(),
    val isLoading: Boolean = true,
    val viewerPagesToPreloadAhead: Int = ViewerPreferences.DEFAULT_PAGES_TO_PRELOAD_AHEAD,
    val isWebtoonMode: Boolean = false,
    val isDoublePageView: Boolean = false,
    val isPageFlipSoundEnabled: Boolean = false
)
