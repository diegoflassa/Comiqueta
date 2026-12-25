package dev.diegoflassa.comiqueta.categories.ui.components

import android.content.res.Configuration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.categories.ui.CategoriesIntent
import dev.diegoflassa.comiqueta.categories.ui.CategoriesScreenTestTags
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent

/** Asks before [category] is deleted, and says what becomes of its comics. */
@Composable
internal fun CategoryDeleteDialog(category: Category, onIntent: ((CategoriesIntent) -> Unit)?) {
    val dismiss: () -> Unit = { onIntent?.invoke(CategoriesIntent.DeleteDismissed) }
    AlertDialog(
        // `onSurface` alone reads on a dialog's ground in both schemes: the default is dark in the dark one
        textContentColor = ComiquetaTheme.colorScheme.onSurface,
        modifier = Modifier.testTag(CategoriesScreenTestTags.DELETE_DIALOG),
        onDismissRequest = dismiss,
        title = { Text(stringResource(R.string.dialog_delete_category_title, category.name)) },
        text = { Text(stringResource(R.string.dialog_delete_category_message)) },
        confirmButton = {
            // §19: the ViewModel's delete guard drops a second tap, and the dialog closes with the first.
            Button(
                onClick = { onIntent?.invoke(CategoriesIntent.CategoryDelete(category)) },
                modifier = Modifier.testTag(CategoriesScreenTestTags.CONFIRM_DELETE_BUTTON)
            ) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            // §19 exempt: closing the dialog is idempotent, and the button leaves with it.
            Button(onClick = dismiss, modifier = Modifier.testTag(CategoriesScreenTestTags.KEEP_BUTTON)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

// region Previews
@Preview(name = "CategoryDeleteDialog · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoryDeleteDialog · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Preview(name = "CategoryDeleteDialog · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryDeleteDialogPreview() {
    ComiquetaThemeContent {
        CategoryDeleteDialog(category = sampleCategoriesList.first(), onIntent = {})
    }
}
// endregion
