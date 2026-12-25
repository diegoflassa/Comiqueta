package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.SettingsEffect
import dev.diegoflassa.comiqueta.settings.ui.SettingsIntent
import dev.diegoflassa.comiqueta.settings.ui.SettingsScreenTestTags

/** A pending confirmation and the two answers to it. */
internal data class SettingsConfirmation(
    val dialog: SettingsEffect.ShowConfirmationDialog,
    val onDismiss: () -> Unit,
    val onConfirm: (SettingsIntent) -> Unit
)

@Composable
internal fun SettingsConfirmationDialog(confirmation: SettingsConfirmation) {
    val dialog = confirmation.dialog
    // `onSurface` alone reads on a dialog's ground in both schemes: the text's own default is dark in the dark scheme,
    // and the buttons' is a light grey in the light one.
    val content = ComiquetaTheme.colorScheme.onSurface
    val buttonColors = ButtonDefaults.textButtonColors(contentColor = content)
    AlertDialog(
        modifier = Modifier.testTag(SettingsScreenTestTags.CONFIRM_DIALOG),
        onDismissRequest = confirmation.onDismiss,
        title = { Text(dialog.title) },
        text = { Text(dialog.message) },
        textContentColor = content,
        confirmButton = {
            // §19 exempt: whoever answers closes the dialog before acting, so a second tap finds no button. That is
            // a rescan's only guard - its enqueue returns at once - and SettingsScreenGuardTest pins it.
            TextButton(
                onClick = { confirmation.onConfirm(dialog.confirmIntent) },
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
            SettingsConfirmation(
                dialog = SettingsEffect.ShowConfirmationDialog(
                    title = "Clear library?",
                    message = "Every comic is removed from the library. The files stay where they are.",
                    confirmIntent = SettingsIntent.ConfirmClearLocalDatabase
                ),
                onDismiss = {},
                onConfirm = {}
            )
        )
    }
}
// endregion
