package dev.diegoflassa.comiqueta.settings.ui.components

import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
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

/** What the dialog asks about [pending]. */
@Composable
private fun questionFor(pending: PendingConfirmation): Pair<String, String> = when (pending) {
    is PendingConfirmation.RemoveFolder -> stringResource(R.string.confirm_remove_folder_title) to
        stringResource(R.string.confirm_remove_folder_message, LocalContext.current.folderLabel(pending.folder))

    PendingConfirmation.ClearLibrary -> stringResource(R.string.confirm_clear_database_title) to
        stringResource(R.string.confirm_clear_database_message)

    PendingConfirmation.RescanFolders -> stringResource(R.string.confirm_rescan_folders_title) to
        stringResource(R.string.confirm_rescan_folders_message)
}

@Composable
internal fun SettingsConfirmationDialog(confirmation: SettingsConfirmation) {
    val (title, message) = questionFor(confirmation.pending)
    // `onSurface` alone reads on a dialog's ground in both schemes: the text's own default is dark in the dark scheme,
    // and the buttons' is a light grey in the light one.
    val content = ComiquetaTheme.colorScheme.onSurface
    val buttonColors = ButtonDefaults.textButtonColors(contentColor = content)
    AlertDialog(
        modifier = Modifier.testTag(SettingsScreenTestTags.CONFIRM_DIALOG),
        onDismissRequest = confirmation.onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        textContentColor = content,
        confirmButton = {
            // §19 exempt: the answer takes the pending question, so a second tap finds nothing to confirm. That is
            // a rescan's only guard - its enqueue returns at once - and SettingsScreenGuardTest pins it.
            TextButton(
                onClick = confirmation.onConfirm,
                modifier = Modifier.testTag(SettingsScreenTestTags.CONFIRM_BUTTON),
                colors = buttonColors
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            // §19 exempt: closing the dialog is idempotent, and the button leaves with it.
            TextButton(
                onClick = confirmation.onDismiss,
                modifier = Modifier.testTag(SettingsScreenTestTags.CANCEL_BUTTON),
                colors = buttonColors
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        }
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
    val folder = Uri.parse("content://com.android.externalstorage.documents/tree/primary%3AComics")
    ComiquetaThemeContent {
        SettingsConfirmationDialog(
            SettingsConfirmation(pending = PendingConfirmation.RemoveFolder(folder), onDismiss = {}, onConfirm = {})
        )
    }
}
// endregion
