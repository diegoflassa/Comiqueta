package dev.diegoflassa.comiqueta.home.ui.home

import android.Manifest
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.paging.compose.LazyPagingItems
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen.Viewer
import dev.diegoflassa.comiqueta.home.R
import kotlinx.coroutines.flow.collectLatest

/** Carries out the ViewModel's one-shot effects, and owns the two system pickers they open. */
@Composable
internal fun HomeEffects(
    viewModel: HomeViewModel,
    navigationViewModel: NavigationViewModel,
    snackbarHostState: SnackbarHostState
) {
    val context = LocalContext.current
    val folderPickerLauncher = rememberFolderPickerLauncher(viewModel)
    val requestPermissionLauncher = rememberPermissionLauncher(viewModel)
    val notificationPermissionLauncher = rememberNotificationPermissionLauncher()
    val actionLabel = stringResource(R.string.retry)

    LaunchedEffect(key1 = viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HomeEffect.NavigateTo -> navigationViewModel.navigateTo(effect.screen)
                is HomeEffect.NavigateToComicDetail -> {
                    navigationViewModel.navigateTo(Viewer(effect.comicPath ?: Uri.EMPTY))
                }
                is HomeEffect.RequestStoragePermission -> {
                    // This specific effect with a parameter is still here as per HomeEffect.kt
                    // If it's not used, it can be removed from HomeEffect.kt
                    requestPermissionLauncher.launch(effect.permission)
                }
                is HomeEffect.ShowToast -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                is HomeEffect.ShowErrorWithRetry -> {
                    val result = snackbarHostState.showSnackbar(
                        message = effect.message,
                        actionLabel = actionLabel,
                        duration = SnackbarDuration.Indefinite
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        effect.onRetry()
                    }
                }
                HomeEffect.OpenFolderPicker -> folderPickerLauncher.launch(null)
                HomeEffect.RequestGeneralStoragePermission -> requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                // The ViewModel sends it from Android 13 only, where the permission exists.
                HomeEffect.RequestNotificationPermission -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }
}

@Composable
internal fun LogLoadStates(
    comics: LazyPagingItems<Comic>,
    latestComics: LazyPagingItems<Comic>,
    favoriteComics: LazyPagingItems<Comic>
) {
    LaunchedEffect(comics.loadState) {
        TimberLogger.logD("Comics LoadState", "[Comiqueta][Home] ${comics.loadState}")
    }
    LaunchedEffect(latestComics.loadState) {
        TimberLogger.logD("Latest Comics LoadState", "[Comiqueta][Home] ${latestComics.loadState}")
    }
    LaunchedEffect(favoriteComics.loadState) {
        TimberLogger.logD("Favorite Comics LoadState", "[Comiqueta][Home] ${favoriteComics.loadState}")
    }
}

@Composable
private fun rememberFolderPickerLauncher(viewModel: HomeViewModel): ActivityResultLauncher<Uri?> =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {
            viewModel.reduce(HomeIntent.FolderSelected(uri))
        } else {
            viewModel.reduce(HomeIntent.FolderPickerCancelled)
        }
    }

@Composable
private fun rememberPermissionLauncher(viewModel: HomeViewModel): ActivityResultLauncher<String> =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        viewModel.reduce(HomeIntent.FolderPermissionResult(isGranted))
    }

/** A refusal changes nothing in Home: the scan runs either way, and Home's own banner shows its progress. */
@Composable
private fun rememberNotificationPermissionLauncher(): ActivityResultLauncher<String> =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        TimberLogger.logI("HomeScreen", "[Comiqueta][Home] Scan notification permission granted: $isGranted")
    }
