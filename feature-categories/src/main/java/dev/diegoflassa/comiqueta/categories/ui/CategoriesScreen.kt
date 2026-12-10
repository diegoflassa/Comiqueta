package dev.diegoflassa.comiqueta.categories.ui

import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel

private const val tag = "CategoriesScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    navigationViewModel: NavigationViewModel? = hiltActivityViewModel(),
    viewModel: CategoriesViewModel = hiltViewModel()
) {
    TimberLogger.logI(tag, "[Comiqueta][Categories] CategoriesScreen")
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(key1 = viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is CategoriesEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }

                CategoriesEffect.NavigateBack -> {
                    navigationViewModel?.goBack()
                }
            }
        }
    }

    CategoriesScreenContent(
        modifier = Modifier,
        uiState = uiState,
        onIntent = viewModel::processIntent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoriesScreenContent(
    modifier: Modifier = Modifier,
    uiState: CategoriesUIState,
    onIntent: ((CategoriesIntent) -> Unit)? = null,
) {
    // The arrow and the system back are one action, so they share one guard (UI_RULES §19.6).
    val backGuard = rememberBounceGuard("[Comiqueta][Categories] Back")
    BackHandler {
        backGuard.run { onIntent?.invoke(CategoriesIntent.NavigateBack) }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.manage_categories_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = { backGuard.run { onIntent?.invoke(CategoriesIntent.NavigateBack) } },
                        enabled = !backGuard.isLocked
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                    }
                }
            )
        },
        floatingActionButton = {
            // §19 exempt: opening the add dialog is idempotent - a second tap opens the same empty dialog.
            FloatingActionButton(onClick = { onIntent?.invoke(CategoriesIntent.CategoryAdd) }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_category_desc))
            }
        }
    ) { paddingValues ->
        CategoriesContent(
            modifier = modifier.padding(paddingValues),
            categories = uiState.categories,
            isLoading = uiState.isLoading,
            error = uiState.error,
            isDeleting = uiState.isDeleting,
            onIntent = { intent ->
                onIntent?.invoke(intent)
            }
        )

        if (uiState.showDialog) {
            CategoryEditDialog(
                category = uiState.categoryToEdit,
                currentName = uiState.newCategoryName,
                isSaving = uiState.isSaving,
                onNameChange = { name ->
                    onIntent?.invoke(CategoriesIntent.SetNewCategoryName(name))
                },
                onDismiss = { onIntent?.invoke(CategoriesIntent.DismissDialog) },
                onSave = { onIntent?.invoke(CategoriesIntent.SaveCategory) }
            )
        }
    }
}

@Composable
fun CategoriesContent(
    modifier: Modifier = Modifier,
    categories: List<Category>,
    isLoading: Boolean,
    error: String?,
    isDeleting: Boolean = false,
    onIntent: ((CategoriesIntent) -> Unit)? = null,
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (isLoading && categories.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        } else if (error != null) {
            Text(
                stringResource(R.string.error_prefix, error),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(ComiquetaTheme.dimen.paddingMedium.scaled()),
                color = ComiquetaTheme.colorScheme.error
            )
        } else if (categories.isEmpty()) {
            Text(
                stringResource(R.string.no_categories_found),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(ComiquetaTheme.dimen.paddingMedium.scaled())
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(categories, key = { it.id }) { category ->
                    CategoryItem(
                        category = category,
                        deleteEnabled = !isDeleting,
                        onIntent = { intent -> onIntent?.invoke(intent) },
                    )
                    HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
                }
            }
        }
    }
}

@Composable
fun CategoryItem(
    category: Category,
    deleteEnabled: Boolean = true,
    onIntent: ((CategoriesIntent) -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = ComiquetaTheme.dimen.paddingMedium.scaled(),
                vertical = ComiquetaTheme.dimen.paddingSmall.scaled()
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(category.name, modifier = Modifier.weight(1f))
        // §19 exempt: opening the edit dialog is idempotent - a second tap opens the same dialog for the same category.
        IconButton(onClick = { onIntent?.invoke(CategoriesIntent.CategoryEdit(category)) }) {
            Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit_category_desc))
        }
        IconButton(
            onClick = { onIntent?.invoke(CategoriesIntent.CategoryDelete(category)) },
            enabled = deleteEnabled
        ) {
            Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_category_desc))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryEditDialog(
    category: Category? = null,
    currentName: String = "",
    isSaving: Boolean = false,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) stringResource(R.string.dialog_add_category_title) else stringResource(R.string.dialog_edit_category_title)) },
        text = {
            // §19 exempt: the field accumulates; a guard would drop typed characters.
            OutlinedTextField(
                value = currentName,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.category_name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = currentName.isNotBlank() && !isSaving
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            // §19 exempt: closing the dialog is idempotent, and the button leaves with it.
            Button(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

val sampleCategoriesList = listOf(
    Category(id = 1, name = "Action", createdAt = 0),
    Category(id = 2, name = "Comedy", createdAt = 0),
    Category(id = 3, name = "Sci-Fi Adventure X", createdAt = 0),
    Category(id = 4, name = "Drama", createdAt = 0),
    Category(id = 5, name = "Horror Thriller Z", createdAt = 0)
)

// --- Previews - Main States ---
@Preview(name = "CategoriesScreenContent · Main State · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesScreenContent · Main State · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesScreenContentMainStatePreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(
            uiState = CategoriesUIState(categories = sampleCategoriesList.take(3)),
            onIntent = {},
        )
    }
}

@Preview(name = "CategoriesScreenContent · Main State · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesScreenContentMainStateDarkPreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(
            uiState = CategoriesUIState(categories = sampleCategoriesList.take(3)),
            onIntent = {},
        )
    }
}

@Preview(name = "CategoriesScreenContent · With Dialog · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesScreenContent · With Dialog · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesScreenContentWithDialogPreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(
            uiState = CategoriesUIState(
                categories = sampleCategoriesList,
                showDialog = true,
                categoryToEdit = sampleCategoriesList[1],
                newCategoryName = sampleCategoriesList[1].name
            ),
            onIntent = {},
        )
    }
}

@Preview(name = "CategoriesScreenContent · With Dialog · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesScreenContentWithDialogDarkPreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(
            uiState = CategoriesUIState(
                categories = sampleCategoriesList,
                showDialog = true,
                categoryToEdit = sampleCategoriesList[1],
                newCategoryName = sampleCategoriesList[1].name
            ),
            onIntent = {},
        )
    }
}

// --- Previews - Other States ---
@Preview(name = "CategoriesScreenContent · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesScreenContent · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesScreenContentEmptyPreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(
            uiState = CategoriesUIState(categories = emptyList()),
            onIntent = {},
        )
    }
}

@Preview(name = "CategoriesScreenContent · Empty · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesScreenContentEmptyDarkPreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(
            uiState = CategoriesUIState(categories = emptyList()),
            onIntent = {},
        )
    }
}

@Preview(name = "CategoriesContent · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesContent · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesContentLoadingPreview() {
    ComiquetaThemeContent {
        CategoriesContent(
            categories = emptyList(),
            isLoading = true,
            error = null,
            onIntent = {}
        )
    }
}

@Preview(name = "CategoriesContent · Loading · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesContentLoadingDarkPreview() {
    ComiquetaThemeContent {
        CategoriesContent(
            categories = emptyList(),
            isLoading = true,
            error = null,
            onIntent = {}
        )
    }
}

@Preview(name = "CategoriesContent · Error · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesContent · Error · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesContentErrorPreview() {
    ComiquetaThemeContent {
        CategoriesContent(
            categories = emptyList(),
            isLoading = false,
            error = "Failed to load categories. Please try again.",
            onIntent = {}
        )
    }
}

@Preview(name = "CategoriesContent · Error · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesContentErrorDarkPreview() {
    ComiquetaThemeContent {
        CategoriesContent(
            categories = emptyList(),
            isLoading = false,
            error = "Failed to load categories. Please try again.",
            onIntent = {}
        )
    }
}

// --- Previews - Dialogs ---
@Preview(name = "CategoryEditDialog · Add · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoryEditDialog · Add · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoryEditDialogAddPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            category = null,
            currentName = "",
            onNameChange = {},
            onDismiss = {},
            onSave = {}
        )
    }
}

@Preview(name = "CategoryEditDialog · Add · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryEditDialogAddDarkPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            category = null,
            currentName = "",
            onNameChange = {},
            onDismiss = {},
            onSave = {}
        )
    }
}

@Preview(name = "CategoryEditDialog · Edit · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoryEditDialog · Edit · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoryEditDialogEditPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            category = sampleCategoriesList.first(),
            currentName = sampleCategoriesList.first().name,
            onNameChange = {},
            onDismiss = {},
            onSave = {}
        )
    }
}

@Preview(name = "CategoryEditDialog · Edit · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoryEditDialogEditDarkPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            category = sampleCategoriesList.first(),
            currentName = sampleCategoriesList.first().name,
            onNameChange = {},
            onDismiss = {},
            onSave = {}
        )
    }
}

@Preview(name = "CategoryEditDialog · Saving · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoryEditDialog · Saving · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoryEditDialogSavingPreview() {
    ComiquetaThemeContent {
        CategoryEditDialog(
            category = sampleCategoriesList.first(),
            currentName = sampleCategoriesList.first().name,
            isSaving = true,
            onNameChange = {},
            onDismiss = {},
            onSave = {}
        )
    }
}

@Preview(name = "CategoriesContent · Deleting · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesContent · Deleting · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesContentDeletingPreview() {
    ComiquetaThemeContent {
        CategoriesContent(
            categories = sampleCategoriesList.take(3),
            isLoading = true,
            error = null,
            isDeleting = true,
            onIntent = {}
        )
    }
}
// --- Previews End ---
