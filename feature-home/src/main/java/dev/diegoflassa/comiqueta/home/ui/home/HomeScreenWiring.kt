package dev.diegoflassa.comiqueta.home.ui.home

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.navigation.Screen.Viewer
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.widgets.showsShelves
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import dev.diegoflassa.comiqueta.core.R as CoreR

/** Carries out the ViewModel's one-shot effects, and owns the two system pickers they open. */
@Composable
internal fun HomeEffects(
    viewModel: HomeViewModel,
    navigationViewModel: NavigationViewModel,
    snackbarHostState: SnackbarHostState
) {
    val folderPickerLauncher = rememberFolderPickerLauncher(viewModel)
    val notificationPermissionLauncher = rememberNotificationPermissionLauncher()

    LaunchedEffect(key1 = viewModel.effect) {
        // A message waits its turn in the host from a coroutine of its own, so the next effect does not cut it short
        val messages = this
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HomeEffect.NavigateTo -> navigationViewModel.navigateTo(effect.screen)
                is HomeEffect.NavigateToComicDetail -> {
                    navigationViewModel.navigateTo(Viewer(effect.comicPath ?: Uri.EMPTY))
                }
                is HomeEffect.ShowMessage -> messages.launch { snackbarHostState.showSnackbar(effect.message) }
                HomeEffect.OpenFolderPicker -> folderPickerLauncher.launch(null)
                // The ViewModel sends it from Android 13 only, where the permission exists.
                HomeEffect.RequestNotificationPermission -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }
}

/** Why a list could not be read, or read further. */
private val LazyPagingItems<Comic>.failure: Throwable?
    get() = with(loadState) { listOf(refresh, append, prepend) }.firstNotNullOfOrNull { (it as? LoadState.Error)?.error }

@Composable
internal fun LogLoadStates(state: HomeContentState) {
    LogLoadState("Comics LoadState", state.comics)
    LogLoadState("Latest Comics LoadState", state.latestComics)
    LogLoadState("Favorite Comics LoadState", state.favoriteComics)
}

@Composable
private fun LogLoadState(tag: String, comics: LazyPagingItems<Comic>) {
    val failure = comics.failure
    LaunchedEffect(comics.loadState) {
        TimberLogger.logD(tag, "[Comiqueta][Home] ${comics.loadState}")
    }
    LaunchedEffect(failure) {
        if (failure != null) TimberLogger.logE(tag, "[Comiqueta][Home] The library could not be read", failure)
    }
}

/**
 * Tells that a list on screen could not be read again, or read further, and offers Retry. What it already lists stays,
 * so the failure is a message; with no comics to keep, the list says it in its own place, and once is enough.
 */
@Composable
internal fun LoadFailureMessage(state: HomeContentState, snackbarHostState: SnackbarHostState) {
    val shown = when {
        state.listState == HomeListState.LOAD_ERROR -> emptyList()
        state.uiState.showsShelves -> listOf(state.comics, state.latestComics, state.favoriteComics)
        else -> listOf(state.comics)
    }
    val failed by rememberUpdatedState(shown.filter { it.failure != null })
    val failure = failed.firstNotNullOfOrNull { it.failure }
    val message = stringResource(R.string.error_loading_comics_message)
    val retry = stringResource(CoreR.string.common_retry)

    // A retry clears the failure, which takes the message away; a new failure is another exception, and is told again
    LaunchedEffect(failure) {
        if (failure == null) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(message, retry, withDismissAction = true, SnackbarDuration.Indefinite)
        if (result == SnackbarResult.ActionPerformed) failed.forEach { it.retry() }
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

/** A refusal changes nothing in Home: the scan runs either way, and Home's own banner shows its progress. */
@Composable
private fun rememberNotificationPermissionLauncher(): ActivityResultLauncher<String> =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        TimberLogger.logI("HomeScreen", "[Comiqueta][Home] Scan notification permission granted: $isGranted")
    }
