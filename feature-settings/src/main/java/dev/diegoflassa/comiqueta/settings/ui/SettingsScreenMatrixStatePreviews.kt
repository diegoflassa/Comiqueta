package dev.diegoflassa.comiqueta.settings.ui

import androidx.compose.runtime.Composable
import androidx.core.net.toUri
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaStatePreviews

// Settings' states on a phone and a tablet (PREVIEW_STANDARD.md §1.2)

@ComiquetaStatePreviews
@Composable
private fun SettingsStateRefusedPreview() {
    SettingsState(matrixSettings(isAllowed = false))
}

@ComiquetaStatePreviews
@Composable
private fun SettingsStateNoFoldersPreview() {
    SettingsState(matrixSettings().copy(comicsFolders = emptyList()))
}

@ComiquetaStatePreviews
@Composable
private fun SettingsStateRemoveFolderPreview() {
    val state = matrixSettings()
    SettingsState(state, PendingConfirmation.RemoveFolder(state.comicsFolders.first()))
}

@ComiquetaStatePreviews
@Composable
private fun SettingsStateClearLibraryPreview() {
    SettingsState(matrixSettings(), PendingConfirmation.ClearLibrary)
}

@ComiquetaStatePreviews
@Composable
private fun SettingsStateScanAgainPreview() {
    SettingsState(matrixSettings(), PendingConfirmation.RescanFolders)
}

@ComiquetaStatePreviews
@Composable
private fun SettingsStateLongFolderPreview() {
    val long = "${MATRIX_TREE}primary%3ADownload%2FComics%20and%20graphic%20novels%20waiting%20to%20be%20read%20next%20summer"
    SettingsState(matrixSettings().copy(comicsFolders = listOf(long.toUri())))
}
