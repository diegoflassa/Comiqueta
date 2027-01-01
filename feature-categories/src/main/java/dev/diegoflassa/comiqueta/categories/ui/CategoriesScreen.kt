package dev.diegoflassa.comiqueta.categories.ui

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.categories.ui.components.CategoriesContent
import dev.diegoflassa.comiqueta.categories.ui.components.CategoryDeleteDialog
import dev.diegoflassa.comiqueta.categories.ui.components.CategoryEditDialog
import dev.diegoflassa.comiqueta.categories.ui.components.sampleCategoriesList
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel
import dev.diegoflassa.comiqueta.core.ui.widgets.ReadableWidth
import dev.diegoflassa.comiqueta.core.ui.widgets.ReadableWidths
import kotlinx.coroutines.launch

private const val TAG = "CategoriesScreen"

/**
 * [isBesideSettings] when it shares a wide window with Settings, whose back arrow and system back then answer for both:
 * two of each, with a guard each, would leave two screens in one gesture.
 */
@Composable
fun CategoriesScreen(
    modifier: Modifier = Modifier,
    isBesideSettings: Boolean = false,
    navigationViewModel: NavigationViewModel? = hiltActivityViewModel(),
    viewModel: CategoriesViewModel = hiltViewModel()
) {
    TimberLogger.logI(TAG, "[Comiqueta][Categories] CategoriesScreen")
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = viewModel.effect) {
        viewModel.effect.collect { effect ->
            when (effect) {
                // Launched: it shows until it times out, and what comes after does not wait for it
                is CategoriesEffect.ShowMessage -> launch { snackbarHostState.showSnackbar(effect.message) }

                CategoriesEffect.NavigateBack -> {
                    navigationViewModel?.goBack()
                }
            }
        }
    }

    CategoriesScreenContent(
        uiState = uiState,
        modifier = modifier,
        isBesideSettings = isBesideSettings,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::processIntent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoriesScreenContent(
    uiState: CategoriesUIState,
    modifier: Modifier = Modifier,
    isBesideSettings: Boolean = false,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onIntent: ((CategoriesIntent) -> Unit)? = null,
) {
    // The arrow and the system back are one action, so they share one guard (UI_RULES §19.6).
    val backGuard = rememberBounceGuard("[Comiqueta][Categories] Back")
    BackHandler(enabled = !isBesideSettings) {
        backGuard.run { onIntent?.invoke(CategoriesIntent.NavigateBack) }
    }
    Scaffold(
        modifier = modifier.testTag(CategoriesScreenTestTags.ROOT),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.manage_categories_title)) },
                navigationIcon = {
                    if (!isBesideSettings) {
                        IconButton(
                            onClick = { backGuard.run { onIntent?.invoke(CategoriesIntent.NavigateBack) } },
                            enabled = !backGuard.isLocked,
                            modifier = Modifier.testTag(CategoriesScreenTestTags.BACK_BUTTON)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            // §19 exempt: opening the add dialog is idempotent - a second tap opens the same empty dialog.
            FloatingActionButton(
                onClick = { onIntent?.invoke(CategoriesIntent.CategoryAdd) },
                modifier = Modifier.testTag(CategoriesScreenTestTags.ADD_FAB),
                // Home's add button: "add" looks the same everywhere
                containerColor = ComiquetaTheme.colorScheme.primary,
                contentColor = ComiquetaTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_category_desc))
            }
        }
    ) { paddingValues ->
        ReadableWidth(ReadableWidths.list, Modifier.padding(paddingValues)) {
            CategoriesContent(uiState = uiState, onIntent = onIntent)
        }

        if (uiState.showDialog) {
            CategoryEditDialog(uiState = uiState, onIntent = onIntent)
        }
        uiState.categoryToDelete?.let { category ->
            CategoryDeleteDialog(category = category, onIntent = onIntent)
        }
    }
}

// region Previews
@Preview(name = "CategoriesScreenContent · Main State · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "CategoriesScreenContent · Main State · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun CategoriesScreenContentMainStatePreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(
            uiState = CategoriesUIState(categories = sampleCategoriesList.take(n = 3)),
            onIntent = {},
        )
    }
}

@Preview(name = "CategoriesScreenContent · Main State · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesScreenContentMainStateDarkPreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(
            uiState = CategoriesUIState(categories = sampleCategoriesList.take(n = 3)),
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
@Preview(name = "CategoriesScreenContent · Main State · Phone · 200%", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", fontScale = 2f)
@Composable
private fun CategoriesScreenContentLargeTextPreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(uiState = CategoriesUIState(categories = sampleCategoriesList), onIntent = {})
    }
}

@Preview(name = "CategoriesScreenContent · Beside Settings", showBackground = true, locale = "en", device = "spec:width=480dp,height=673dp,dpi=420")
@Preview(name = "CategoriesScreenContent · Beside Settings · Dark", showBackground = true, locale = "en", device = "spec:width=480dp,height=673dp,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CategoriesScreenContentBesideSettingsPreview() {
    ComiquetaThemeContent {
        CategoriesScreenContent(
            uiState = CategoriesUIState(categories = sampleCategoriesList),
            isBesideSettings = true,
            onIntent = {},
        )
    }
}
// endregion
