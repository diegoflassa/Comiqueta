package dev.diegoflassa.comiqueta.categories.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.categories.ui.CategoriesIntent
import dev.diegoflassa.comiqueta.categories.ui.CategoriesScreenTestTags
import dev.diegoflassa.comiqueta.categories.ui.CategoriesUIState
import dev.diegoflassa.comiqueta.categories.ui.CategoryNameError
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent

@Composable
internal fun CategoryEditDialog(
    uiState: CategoriesUIState,
    onIntent: ((CategoriesIntent) -> Unit)?
) {
    val dismiss: () -> Unit = { onIntent?.invoke(CategoriesIntent.DismissDialog) }
    // The keyboard's Done and the Save button are one action: the same condition, and the view model's one save guard
    val canSave = uiState.newCategoryName.isNotBlank() && !uiState.isSaving
    val save: () -> Unit = { if (canSave) onIntent?.invoke(CategoriesIntent.SaveCategory) }
    AlertDialog(
        modifier = Modifier.testTag(CategoriesScreenTestTags.EDIT_DIALOG),
        onDismissRequest = dismiss,
        title = { Text(if (uiState.categoryToEdit == null) stringResource(R.string.dialog_add_category_title) else stringResource(R.string.dialog_edit_category_title)) },
        text = {
            // Scrolls in a window too short for the field and its message
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                // §19 exempt: the field accumulates; a guard would drop typed characters.
                OutlinedTextField(
                    value = uiState.newCategoryName,
                    onValueChange = { onIntent?.invoke(CategoriesIntent.SetNewCategoryName(it)) },
                    label = { Text(stringResource(R.string.category_name_label)) },
                    singleLine = true,
                    isError = uiState.nameError != null,
                    supportingText = uiState.nameError?.let { error ->
                        { Text(error.message(uiState.newCategoryName)) }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { save() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = save,
                enabled = canSave,
                modifier = Modifier.testTag(CategoriesScreenTestTags.SAVE_BUTTON)
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            // §19 exempt: closing the dialog is idempotent, and the button leaves with it.
            TextButton(onClick = dismiss, enabled = !uiState.isSaving, modifier = Modifier.testTag(CategoriesScreenTestTags.CANCEL_BUTTON)) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

/** The words for this error, under the field holding [name]. */
@Composable
private fun CategoryNameError.message(name: String): String = when (this) {
    CategoryNameError.EMPTY -> stringResource(R.string.category_name_empty)
    CategoryNameError.RESERVED -> stringResource(R.string.category_name_reserved)
    CategoryNameError.TAKEN -> stringResource(R.string.category_name_taken, name.trim())
    CategoryNameError.NOT_SAVED -> stringResource(R.string.error_saving_category)
}

// region Previews
@Preview(name = "CategoryEditDialog · Add · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoryEditDialog · Add · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoryEditDialogAddPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            uiState = CategoriesUIState(showDialog = true),
            onIntent = {}
        )
    }
}

@Preview(name = "CategoryEditDialog · Add · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryEditDialogAddDarkPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            uiState = CategoriesUIState(showDialog = true),
            onIntent = {}
        )
    }
}

@Preview(name = "CategoryEditDialog · Edit · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoryEditDialog · Edit · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoryEditDialogEditPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            uiState = CategoriesUIState(
                showDialog = true,
                categoryToEdit = sampleCategoriesList.first(),
                newCategoryName = sampleCategoriesList.first().name
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "CategoryEditDialog · Edit · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryEditDialogEditDarkPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            uiState = CategoriesUIState(
                showDialog = true,
                categoryToEdit = sampleCategoriesList.first(),
                newCategoryName = sampleCategoriesList.first().name
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "CategoryEditDialog · Saving · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoryEditDialog · Saving · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoryEditDialogSavingPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            uiState = CategoriesUIState(
                showDialog = true,
                categoryToEdit = sampleCategoriesList.first(),
                newCategoryName = sampleCategoriesList.first().name,
                isSaving = true
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "CategoryEditDialog · Refused · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoryEditDialog · Refused · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoryEditDialogRefusedPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            uiState = CategoriesUIState(
                showDialog = true,
                newCategoryName = sampleCategoriesList.first().name,
                nameError = CategoryNameError.TAKEN
            ),
            onIntent = {}
        )
    }
}
// endregion
