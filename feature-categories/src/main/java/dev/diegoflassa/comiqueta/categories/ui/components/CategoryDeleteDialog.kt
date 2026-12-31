package dev.diegoflassa.comiqueta.categories.ui.components

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.categories.ui.CategoriesIntent
import dev.diegoflassa.comiqueta.categories.ui.CategoriesScreenTestTags
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.widgets.ConfirmDialog
import dev.diegoflassa.comiqueta.core.ui.widgets.ConfirmQuestion

/** Asks before [category] is deleted, and says what becomes of its comics. */
@Composable
internal fun CategoryDeleteDialog(category: Category, onIntent: ((CategoriesIntent) -> Unit)?) {
    ConfirmDialog(
        question = ConfirmQuestion(
            title = stringResource(R.string.dialog_delete_category_title, category.name),
            text = stringResource(R.string.dialog_delete_category_message),
            confirmLabel = stringResource(R.string.action_delete),
            guardName = "[Comiqueta][Categories] Confirm delete",
            isDangerous = true
        ),
        // The view model's delete guard drops a second tap too, and the dialog closes with the first
        onConfirm = { onIntent?.invoke(CategoriesIntent.CategoryDelete(category)) },
        onDismiss = { onIntent?.invoke(CategoriesIntent.DeleteDismissed) },
        modifier = Modifier.testTag(CategoriesScreenTestTags.DELETE_DIALOG)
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
