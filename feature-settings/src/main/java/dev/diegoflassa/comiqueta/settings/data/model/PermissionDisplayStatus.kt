package dev.diegoflassa.comiqueta.settings.data.model

/**
 * Represents the display status of an OS permission.
 *
 * @param isGranted True if the permission is currently granted.
 * @param shouldShowRationale True if a rationale should be shown to the user before requesting again.
 * @param isRefusedForGood True once a request came back refused with no rationale: Android will not ask again, so only
 * the app's system settings can grant it. Before any request a permission is just not allowed yet.
 */
data class PermissionDisplayStatus(
    val isGranted: Boolean,
    val shouldShowRationale: Boolean,
    val isRefusedForGood: Boolean = false
)
