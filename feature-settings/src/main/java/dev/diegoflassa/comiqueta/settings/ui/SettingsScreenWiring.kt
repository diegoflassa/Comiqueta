package dev.diegoflassa.comiqueta.settings.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus

private const val TAG = "SettingsScreen"

/** Carries out the ViewModel's one-shot effects; a confirmation is handed back to the screen, which draws it. */
@Composable
internal fun SettingsEffects(
    viewModel: SettingsViewModel,
    navigationViewModel: NavigationViewModel?,
    onConfirmationRequested: (SettingsEffect.ShowConfirmationDialog) -> Unit
) {
    val context = LocalContext.current
    val permissionLauncher = rememberPermissionLauncher(viewModel)
    val folderPickerLauncher = rememberFolderPickerLauncher(viewModel)
    val noAppToOpenFolder = stringResource(R.string.no_app_to_open_folder)

    LaunchedEffect(key1 = viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SettingsEffect.LaunchPermissionRequest -> {
                    permissionLauncher.launch(effect.permissionsToRequest.toTypedArray())
                }
                is SettingsEffect.NavigateToAppSettingsScreen -> openAppSettings(context)
                is SettingsEffect.ShowToast -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                is SettingsEffect.LaunchFolderPicker -> {
                    folderPickerLauncher.launch(null) // Initial URI can be null for SAF
                }
                is SettingsEffect.LaunchViewFolderIntent -> openFolder(context, effect.folderUri, noAppToOpenFolder)
                is SettingsEffect.NavigateToCategoriesScreen -> navigationViewModel?.navigateToCategories()
                is SettingsEffect.ShowConfirmationDialog -> onConfirmationRequested(effect)
            }
        }
    }
}

@Composable
private fun rememberPermissionLauncher(viewModel: SettingsViewModel): ActivityResultLauncher<Array<String>> {
    val activity = LocalActivity.current
    return rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsResultMapFromContract: Map<String, Boolean> ->
        activity?.let { currentActivity ->
            val permissionDisplayStatusMap = permissionsResultMapFromContract.mapValues { entry ->
                val isGranted = entry.value
                PermissionDisplayStatus(
                    isGranted = isGranted,
                    shouldShowRationale = !isGranted &&
                        ActivityCompat.shouldShowRequestPermissionRationale(currentActivity, entry.key)
                )
            }
            viewModel.processIntent(
                SettingsIntent.PermissionResults(
                    results = permissionDisplayStatusMap,
                    activity = currentActivity
                )
            )
        }
    }
}

// The picked folder goes to the ViewModel as is: AddMonitoredFolderUseCase is the one place that keeps the access
// the picker granted, and it reports a refusal through the folder_add_failed toast.
@Composable
private fun rememberFolderPickerLauncher(viewModel: SettingsViewModel): ActivityResultLauncher<Uri?> =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {
            TimberLogger.logD(TAG, "[Comiqueta][Settings] folder picked uri=${LogRedaction.uri(uri)}")
            viewModel.processIntent(SettingsIntent.FolderSelected(uri))
        } else {
            // Gives Add folder back: the ViewModel holds it until the picker answers either way.
            TimberLogger.logD(TAG, "[Comiqueta][Settings] folder picker cancelled")
            viewModel.processIntent(SettingsIntent.FolderPickerCancelled)
        }
    }

private fun openFolder(context: Context, folderUri: Uri, noAppMessage: String) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(folderUri, DocumentsContract.Document.MIME_TYPE_DIR)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(intent)
    } catch (anfe: ActivityNotFoundException) {
        FirebaseCrashlytics.getInstance().recordException(anfe)
        Toast.makeText(context, noAppMessage, Toast.LENGTH_SHORT).show()
        TimberLogger.logE(
            TAG,
            "[Comiqueta][Settings] No activity found to handle folder URI: ${LogRedaction.uri(folderUri)}",
            anfe
        )
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    intent.data = Uri.fromParts("package", context.packageName, null)
    context.startActivity(intent)
}
