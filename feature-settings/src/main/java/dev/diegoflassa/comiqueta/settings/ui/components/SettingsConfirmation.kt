package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.widgets.ConfirmDialog
import dev.diegoflassa.comiqueta.core.ui.widgets.ConfirmQuestion
import dev.diegoflassa.comiqueta.core.ui.extensions.folderLabel
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.PendingConfirmation
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreenTestTags

/** A pending confirmation and the two answers to it. */
internal data class SettingsConfirmation(
    val pending: PendingConfirmation,
    val onDismiss: () -> Unit,
    val onConfirm: () -> Unit
)

/** What the dialog asks about [pending]. Only clearing the library is marked as dangerous. */
@Composable
internal fun questionFor(pending: PendingConfirmation): ConfirmQuestion = when (pending) {
    is PendingConfirmation.RemoveFolder -> ConfirmQuestion(
        title = stringResource(R.string.confirm_remove_folder_title),
        text = stringResource(R.string.confirm_remove_folder_message, LocalContext.current.folderLabel(pending.folder)),
        confirmLabel = stringResource(R.string.confirm_remove_folder_action),
        guardName = "[Comiqueta][Settings] Confirm remove folder"
    )

    PendingConfirmation.ClearLibrary -> ConfirmQuestion(
        title = stringResource(R.string.confirm_clear_database_title),
        text = stringResource(R.string.confirm_clear_database_message),
        confirmLabel = stringResource(R.string.confirm_clear_database_action),
        guardName = "[Comiqueta][Settings] Confirm clear library",
        isDangerous = true
    )

    PendingConfirmation.RescanFolders -> ConfirmQuestion(
        title = stringResource(R.string.confirm_rescan_folders_title),
        text = stringResource(R.string.confirm_rescan_folders_message),
        confirmLabel = stringResource(R.string.confirm_rescan_folders_action),
        guardName = "[Comiqueta][Settings] Confirm rescan"
    )
}

@Composable
internal fun SettingsConfirmationDialog(confirmation: SettingsConfirmation) {
    ConfirmDialog(
        question = questionFor(confirmation.pending),
        // The answer also takes the pending question, so a second one finds nothing to confirm. That is a rescan's
        // only lasting guard - its enqueue returns at once - and SettingsScreenGuardTest pins it.
        onConfirm = confirmation.onConfirm,
        onDismiss = confirmation.onDismiss,
        modifier = Modifier.testTag(SettingsScreenTestTags.CONFIRM_DIALOG)
    )
}

// region Previews
@Preview(name = "SettingsConfirmationDialog · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsConfirmationDialog · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsConfirmationDialogDefaultPreview() {
    ComiquetaThemeContent {
        SettingsConfirmationDialog(
            SettingsConfirmation(pending = PendingConfirmation.ClearLibrary, onDismiss = {}, onConfirm = {})
        )
    }
}

@Preview(name = "SettingsConfirmationDialog · Remove folder · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsConfirmationDialog · Remove folder · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsConfirmationDialogRemoveFolderPreview() {
    val folder = "content://com.android.externalstorage.documents/tree/primary%3AComics".toUri()
    ComiquetaThemeContent {
        SettingsConfirmationDialog(
            SettingsConfirmation(pending = PendingConfirmation.RemoveFolder(folder), onDismiss = {}, onConfirm = {})
        )
    }
}
// endregion
