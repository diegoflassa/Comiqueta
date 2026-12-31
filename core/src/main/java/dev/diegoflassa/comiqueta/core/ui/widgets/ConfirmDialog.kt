package dev.diegoflassa.comiqueta.core.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.R
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard

/** Asked only before what cannot be undone. The text scrolls when the window is short. */
@Composable
fun ConfirmDialog(
    question: ConfirmQuestion,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val confirmGuard = rememberBounceGuard(question.guardName)
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(question.title) },
        text = { Text(text = question.text, modifier = Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = {
            TextButton(
                onClick = { confirmGuard.run(onConfirm) },
                enabled = !confirmGuard.isLocked,
                colors = if (question.isDangerous) {
                    ButtonDefaults.textButtonColors(contentColor = ComiquetaTheme.colorScheme.error)
                } else {
                    ButtonDefaults.textButtonColors()
                }
            ) {
                Text(question.confirmLabel)
            }
        },
        dismissButton = {
            // §19 exempt: closing the dialog is idempotent, and the button leaves with it.
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}

// region Previews
@Preview(name = "ConfirmDialog · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ConfirmDialog · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "ConfirmDialog · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ConfirmDialogPreview() {
    ComiquetaThemeContent {
        ConfirmDialog(
            question = ConfirmQuestion(
                title = "Clear the library?",
                text = "Every comic leaves the library, with its reading progress. The files stay on the device.",
                confirmLabel = "Clear",
                guardName = "[Comiqueta][Preview]",
                isDangerous = true
            ),
            onConfirm = {},
            onDismiss = {}
        )
    }
}
// endregion
