package dev.diegoflassa.comiqueta.settings.ui

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import dev.diegoflassa.comiqueta.settings.ui.components.dataManagementSection
import dev.diegoflassa.comiqueta.settings.ui.components.manageCategoriesSection
import dev.diegoflassa.comiqueta.settings.ui.components.monitoredFoldersSection
import dev.diegoflassa.comiqueta.settings.ui.components.permissionsSection
import dev.diegoflassa.comiqueta.settings.ui.components.privacySection
import dev.diegoflassa.comiqueta.settings.ui.components.viewerSettingsSection

private const val tag = "SettingsScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navigationViewModel: NavigationViewModel? = hiltActivityViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    TimberLogger.logI(tag, "[Comiqueta][Settings] SettingsScreen")
    val context = LocalContext.current
    val activity = context as? Activity
    val settingsUIState: SettingsUIState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsResultMapFromContract: Map<String, Boolean> ->
        activity?.let { currentActivity ->
            val permissionDisplayStatusMap = permissionsResultMapFromContract.mapValues { entry ->
                val permission = entry.key
                val isGranted = entry.value
                val shouldShowRationale =
                    !isGranted && ActivityCompat.shouldShowRequestPermissionRationale(
                        currentActivity,
                        permission
                    )
                PermissionDisplayStatus(
                    isGranted = isGranted,
                    shouldShowRationale = shouldShowRationale
                )
            }
            settingsViewModel.processIntent(
                SettingsIntent.PermissionResults(
                    results = permissionDisplayStatusMap,
                    activity = currentActivity
                )
            )
        }
    }

    // The picked folder goes to the ViewModel as is: AddMonitoredFolderUseCase is the one place that keeps the access
    // the picker granted, and it reports a refusal through the folder_add_failed toast.
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        if (uri != null) {
            TimberLogger.logD(tag, "[Comiqueta][Settings] folder picked uri=${LogRedaction.uri(uri)}")
            settingsViewModel.processIntent(SettingsIntent.FolderSelected(uri))
        } else {
            // Gives Add folder back: the ViewModel holds it until the picker answers either way.
            TimberLogger.logD(tag, "[Comiqueta][Settings] folder picker cancelled")
            settingsViewModel.processIntent(SettingsIntent.FolderPickerCancelled)
        }
    }
    val noAppToOpenFolder = stringResource(R.string.no_app_to_open_folder)

    // Confirmation Dialog State - must be declared before LaunchedEffect that uses it
    var confirmationDialogState by remember { mutableStateOf<SettingsEffect.ShowConfirmationDialog?>(null) }

    LaunchedEffect(key1 = settingsViewModel) {
        settingsViewModel.effect.collect { effect ->
            when (effect) {
                is SettingsEffect.LaunchPermissionRequest -> {
                    permissionLauncher.launch(effect.permissionsToRequest.toTypedArray())
                }

                is SettingsEffect.NavigateToAppSettingsScreen -> {
                    openAppSettings(context)
                }

                is SettingsEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }

                is SettingsEffect.LaunchFolderPicker -> {
                    folderPickerLauncher.launch(null) // Initial URI can be null for SAF
                }

                is SettingsEffect.LaunchViewFolderIntent -> {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(effect.folderUri, DocumentsContract.Document.MIME_TYPE_DIR)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (anfe: ActivityNotFoundException) {
                        FirebaseCrashlytics.getInstance().recordException(anfe)
                        Toast.makeText(
                            context,
                            noAppToOpenFolder,
                            Toast.LENGTH_SHORT
                        ).show()
                        TimberLogger.logE(
                            tag,
                            "[Comiqueta][Settings] No activity found to handle folder URI: ${effect.folderUri}",
                            anfe
                        )
                    }
                }

                is SettingsEffect.NavigateToCategoriesScreen -> {
                    navigationViewModel?.navigateToCategories()
                }

                is SettingsEffect.ShowConfirmationDialog -> {
                    confirmationDialogState = effect
                }
            }
        }
    }

    // Display Confirmation Dialog
    confirmationDialogState?.let { dialog ->
        AlertDialog(
            onDismissRequest = { confirmationDialogState = null },
            title = { Text(dialog.title) },
            text = { Text(dialog.message) },
            confirmButton = {
                // §19 exempt: the tap that commits closes the dialog first, so a second tap finds no button. That is
                // a rescan's only guard - its enqueue returns at once - and SettingsScreenGuardTest pins it.
                TextButton(
                    onClick = {
                        confirmationDialogState = null
                        settingsViewModel.processIntent(dialog.confirmIntent)
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                // §19 exempt: closing the dialog is idempotent, and the button leaves with it.
                TextButton(onClick = { confirmationDialogState = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    LaunchedEffect(key1 = activity) {
        if (activity != null) {
            settingsViewModel.processIntent(SettingsIntent.RefreshPermissionStatuses(activity))
        }
    }
    SettingsScreenContent(
        modifier = modifier,
        navigationViewModel = navigationViewModel,
        uiState = settingsUIState,
        onIntent = { settingsViewModel.processIntent(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    modifier: Modifier = Modifier,
    navigationViewModel: NavigationViewModel? = null,
    uiState: SettingsUIState = SettingsUIState(),
    onIntent: ((SettingsIntent) -> Unit)? = null
) {
    // The arrow and the system back are one action, so they share one guard (UI_RULES §19.6).
    val backGuard = rememberBounceGuard("[Comiqueta][Settings] Back")
    BackHandler {
        backGuard.run { navigationViewModel?.goBack() }
    }
    // Guards for controls repeated on every row, kept here because a LazyListScope section cannot remember one.
    val openFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Open folder")
    val removeFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Remove folder")
    val requestPermissionGuard = rememberBounceGuard("[Comiqueta][Settings] Request permission")
    val appSettingsGuard = rememberBounceGuard("[Comiqueta][Settings] App settings")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = { backGuard.run { navigationViewModel?.goBack() } },
                        enabled = !backGuard.isLocked
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            stringResource(R.string.action_back)
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        LazyColumn( // Changed to LazyColumn to accommodate more settings
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = ComiquetaTheme.dimen.paddingLarge.scaled()),
        ) {
            permissionsSection(
                uiState = uiState,
                requestGuard = requestPermissionGuard,
                appSettingsGuard = appSettingsGuard,
                onIntent = onIntent
            )

            monitoredFoldersSection(
                uiState = uiState,
                openFolderGuard = openFolderGuard,
                removeFolderGuard = removeFolderGuard,
                onIntent = onIntent
            )

            item { Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.spacerMedium.scaled())) }

            viewerSettingsSection(
                uiState = uiState,
                onIntent = onIntent
            )

            manageCategoriesSection(
                onIntent = onIntent
            )

            dataManagementSection(
                uiState = uiState,
                onIntent = onIntent
            )

            privacySection(
                onIntent = onIntent
            )

            // Handle initial loading state for the whole screen
            if (uiState.isLoading && uiState.permissionDisplayStatuses.isEmpty() && uiState.comicsFolders.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) { // fillParentMaxSize for LazyColumn item
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    intent.data = Uri.fromParts("package", context.packageName, null)
    context.startActivity(intent)
}

// --- Previews ---
@Preview(name = "SettingsScreenContent · With Data · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · With Data · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsScreenContentWithDataPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = mapOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE to PermissionDisplayStatus(
                        isGranted = true,
                        shouldShowRationale = false
                    )
                ),
                comicsFolders = listOf("content://com.android.externalstorage.documents/tree/primary%3ADCIM".toUri()),
                viewerPagesToPreloadAhead = 1
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · With Data · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenContentWithDataDarkPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = mapOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE to PermissionDisplayStatus(
                        isGranted = true,
                        shouldShowRationale = false
                    )
                ),
                comicsFolders = listOf("content://com.android.externalstorage.documents/tree/primary%3ADCIM".toUri()),
                viewerPagesToPreloadAhead = 1
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsScreenContentEmptyPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = emptyMap(),
                comicsFolders = emptyList(),
                viewerPagesToPreloadAhead = 0
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · Empty · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenContentEmptyDarkPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = emptyMap(),
                comicsFolders = emptyList(),
                viewerPagesToPreloadAhead = 0
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · Loading · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · Loading · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun SettingsScreenContentLoadingPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            uiState = SettingsUIState(
                isLoading = true,
                permissionDisplayStatuses = emptyMap(),
                comicsFolders = emptyList(),
                viewerPagesToPreloadAhead = 1
            )
        )
    }
}

@Preview(name = "SettingsScreenContent · Loading · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsScreenContentLoadingDarkPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            uiState = SettingsUIState(
                isLoading = true,
                permissionDisplayStatuses = emptyMap(),
                comicsFolders = emptyList(),
                viewerPagesToPreloadAhead = 1
            )
        )
    }
}
