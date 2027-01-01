package dev.diegoflassa.comiqueta.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaLargeTextPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaScreenPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ScreenPreview
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import dev.diegoflassa.comiqueta.settings.ui.components.SettingsConfirmation

// Settings on every window size, with its states beside it (PREVIEW_STANDARD.md §1.2)

internal const val MATRIX_TREE = "content://com.android.externalstorage.documents/tree/"
private const val NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS"

internal fun matrixSettings(isAllowed: Boolean = true) = SettingsUIState(
    isLoading = false,
    comicsFolders = listOf("${MATRIX_TREE}primary%3AComics".toUri(), "${MATRIX_TREE}primary%3ADownload%2FManga".toUri()),
    permissionDisplayStatuses = mapOf(
        NOTIFICATIONS to PermissionDisplayStatus(
            isGranted = isAllowed,
            shouldShowRationale = false
        )
    ),
    viewerPagesToPreloadAhead = 1
)

/** The screen with sample settings, for the previews of the two panes in `:app`. */
@Composable
fun SettingsPaneSample(modifier: Modifier = Modifier) {
    SettingsScreenContent(uiState = matrixSettings(), onBack = {}, modifier = modifier)
}

@Composable
internal fun SettingsState(uiState: SettingsUIState, pending: PendingConfirmation? = null) {
    ScreenPreview {
        SettingsScreenContent(
            uiState = uiState,
            onBack = {},
            confirmation = pending?.let { SettingsConfirmation(pending = it, onDismiss = {}, onConfirm = {}) }
        )
    }
}

@ComiquetaScreenPreviews
@Composable
private fun SettingsMatrixContentPreview() {
    SettingsState(matrixSettings())
}

@ComiquetaLargeTextPreviews
@Composable
private fun SettingsMatrixLargeTextPreview() {
    SettingsState(matrixSettings(isAllowed = false))
}
