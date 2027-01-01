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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "SettingsScreen"

/** Says that a choice kept outside the screen's ViewModel could not be saved. */
@Composable
internal fun SaveFailures(privacy: PrivacyViewModel, appChoices: AppChoicesViewModel, messages: SnackbarHostState) {
    val message = stringResource(R.string.error_updating_setting)
    LaunchedEffect(privacy, appChoices, messages) {
        merge(privacy.saveFailed, appChoices.saveFailed).collect { launch { messages.showSnackbar(message) } }
    }
}

/**
 * Says something that is only known later, such as that the consent form did not open: in a snackbar while the screen is
 * there, and in a toast once it is gone, where a snackbar would not be seen.
 */
@Composable
internal fun rememberLateMessage(messages: SnackbarHostState?): (String) -> Unit {
    val screen = rememberCoroutineScope()
    val context = LocalContext.current.applicationContext
    return remember(screen, context, messages) {
        { message ->
            if (messages != null && screen.isActive) {
                screen.launch { messages.showSnackbar(message) }
            } else {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        }
    }
}

/** Carries out the ViewModel's one-shot effects. */
@Composable
internal fun SettingsEffects(
    viewModel: SettingsViewModel,
    navigationViewModel: NavigationViewModel?,
    messages: SnackbarHostState
) {
    val context = LocalContext.current
    val permissionLauncher = rememberPermissionLauncher(viewModel)
    val folderPickerLauncher = rememberFolderPickerLauncher(viewModel)
    val noAppToOpenFolder = stringResource(R.string.no_app_to_open_folder)

    LaunchedEffect(viewModel, messages) {
        viewModel.effect.collect { effect ->
            // A snackbar stays for seconds, so it must not hold back the effects behind it
            fun tell(message: String) = launch { messages.showSnackbar(message) }
            when (effect) {
                is SettingsEffect.LaunchPermissionRequest -> {
                    permissionLauncher.launch(effect.permissionsToRequest.toTypedArray())
                }
                is SettingsEffect.NavigateToAppSettingsScreen -> openAppSettings(context)
                is SettingsEffect.ShowMessage -> tell(effect.message)
                is SettingsEffect.LaunchFolderPicker -> {
                    folderPickerLauncher.launch(null) // Initial URI can be null for SAF
                }
                is SettingsEffect.LaunchViewFolderIntent ->
                    if (!openFolder(context, effect.folderUri)) tell(noAppToOpenFolder)

                is SettingsEffect.NavigateToCategoriesScreen -> navigationViewModel?.navigateToCategories()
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

/** Opens the folder in another app. False when no app on the device can. */
private fun openFolder(context: Context, folderUri: Uri): Boolean {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(folderUri, DocumentsContract.Document.MIME_TYPE_DIR)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (anfe: ActivityNotFoundException) {
        FirebaseCrashlytics.getInstance().recordException(anfe)
        TimberLogger.logE(
            TAG,
            "[Comiqueta][Settings] No activity found to handle folder URI: ${LogRedaction.uri(folderUri)}",
            anfe
        )
        false
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    intent.data = Uri.fromParts("package", context.packageName, null)
    context.startActivity(intent)
}
