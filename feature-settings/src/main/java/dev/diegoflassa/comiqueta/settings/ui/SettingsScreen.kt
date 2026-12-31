package dev.diegoflassa.comiqueta.settings.ui

import android.Manifest
import android.content.res.Configuration
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.ads.LocalShowPrivacyOptions
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import dev.diegoflassa.comiqueta.settings.ui.components.LocalPrivacySwitches
import dev.diegoflassa.comiqueta.settings.ui.components.LocalReturnToLastScreen
import dev.diegoflassa.comiqueta.settings.ui.components.LocalThemeChoice
import dev.diegoflassa.comiqueta.settings.ui.components.PrivacySwitches
import dev.diegoflassa.comiqueta.settings.ui.components.SettingsConfirmation
import dev.diegoflassa.comiqueta.settings.ui.components.SettingsConfirmationDialog
import dev.diegoflassa.comiqueta.settings.ui.components.SwitchAnswer
import dev.diegoflassa.comiqueta.settings.ui.components.ThemeChoice
import dev.diegoflassa.comiqueta.settings.ui.components.appStartSection
import dev.diegoflassa.comiqueta.settings.ui.components.appearanceSection
import dev.diegoflassa.comiqueta.settings.ui.components.dataManagementSection
import dev.diegoflassa.comiqueta.settings.ui.components.manageCategoriesSection
import dev.diegoflassa.comiqueta.settings.ui.components.monitoredFoldersSection
import dev.diegoflassa.comiqueta.settings.ui.components.permissionsSection
import dev.diegoflassa.comiqueta.settings.ui.components.privacySection
import dev.diegoflassa.comiqueta.settings.ui.components.privacySwitchesSection
import dev.diegoflassa.comiqueta.settings.ui.components.viewerSettingsSection
import kotlinx.coroutines.flow.merge

private const val TAG = "SettingsScreen"

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navigationViewModel: NavigationViewModel? = hiltActivityViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    privacyViewModel: PrivacyViewModel = hiltViewModel(),
    appChoicesViewModel: AppChoicesViewModel = hiltViewModel()
) {
    TimberLogger.logI(TAG, "[Comiqueta][Settings] SettingsScreen")
    val activity = LocalActivity.current
    val settingsUIState: SettingsUIState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val isUsageDataAllowed by privacyViewModel.isUsageDataAllowed.collectAsStateWithLifecycle()
    val isRecordingAllowed by privacyViewModel.isRecordingAllowed.collectAsStateWithLifecycle()
    val areCrashReportsAllowed by privacyViewModel.areCrashReportsAllowed.collectAsStateWithLifecycle()
    val returnsToLastScreen by appChoicesViewModel.returnsToLastScreen.collectAsStateWithLifecycle()
    val appTheme by appChoicesViewModel.appTheme.collectAsStateWithLifecycle()
    val context = LocalContext.current

    SettingsEffects(viewModel = settingsViewModel, navigationViewModel = navigationViewModel)

    LaunchedEffect(privacyViewModel, appChoicesViewModel) {
        merge(privacyViewModel.saveFailed, appChoicesViewModel.saveFailed).collect {
            Toast.makeText(context, R.string.error_updating_setting, Toast.LENGTH_SHORT).show()
        }
    }

    // Read again on every return: a permission can be changed in system settings while the app is away.
    LifecycleResumeEffect(activity, settingsViewModel) {
        if (activity != null) {
            settingsViewModel.processIntent(SettingsIntent.RefreshPermissionStatuses(activity))
        }
        onPauseOrDispose {}
    }

    val privacySwitches = PrivacySwitches(
        usageData = SwitchAnswer(isUsageDataAllowed, privacyViewModel::setUsageDataAllowed),
        recording = SwitchAnswer(isRecordingAllowed, privacyViewModel::setRecordingAllowed),
        crashReports = SwitchAnswer(areCrashReportsAllowed, privacyViewModel::setCrashReportsAllowed)
    )
    CompositionLocalProvider(
        LocalPrivacySwitches provides privacySwitches,
        LocalReturnToLastScreen provides SwitchAnswer(returnsToLastScreen, appChoicesViewModel::setReturnToLastScreen),
        LocalThemeChoice provides ThemeChoice(appTheme, appChoicesViewModel::setAppTheme)
    ) {
        SettingsScreenContent(
            uiState = settingsUIState,
            onBack = { navigationViewModel?.goBack() },
            modifier = modifier,
            confirmation = settingsUIState.pendingConfirmation?.let { pending ->
                SettingsConfirmation(
                    pending = pending,
                    onDismiss = { settingsViewModel.processIntent(SettingsIntent.DismissConfirmation) },
                    onConfirm = { settingsViewModel.processIntent(SettingsIntent.ConfirmPending) }
                )
            },
            onIntent = { settingsViewModel.processIntent(it) }
        )
    }
}

@Composable
internal fun SettingsScreenContent(
    uiState: SettingsUIState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    confirmation: SettingsConfirmation? = null,
    onIntent: ((SettingsIntent) -> Unit)? = null
) {
    // The arrow and the system back are one action, so they share one guard (UI_RULES §19.6).
    val backGuard = rememberBounceGuard("[Comiqueta][Settings] Back")
    BackHandler { backGuard.run { onBack() } }

    Scaffold(
        topBar = {
            SettingsTopBar(isBackEnabled = !backGuard.isLocked, onBackClick = { backGuard.run { onBack() } })
        },
        modifier = modifier.testTag(SettingsScreenTestTags.ROOT)
    ) { paddingValues ->
        SettingsList(uiState = uiState, onIntent = onIntent, modifier = Modifier.padding(paddingValues))
    }

    confirmation?.let { SettingsConfirmationDialog(it) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTopBar(isBackEnabled: Boolean, onBackClick: () -> Unit) {
    TopAppBar(
        title = { Text(stringResource(R.string.settings_title)) },
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
                enabled = isBackEnabled,
                modifier = Modifier.testTag(SettingsScreenTestTags.BACK_BUTTON)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    stringResource(R.string.action_back)
                )
            }
        }
    )
}

@Composable
private fun SettingsList(
    uiState: SettingsUIState,
    onIntent: ((SettingsIntent) -> Unit)?,
    modifier: Modifier = Modifier
) {
    // Guards for controls repeated on every row, kept here because a LazyListScope section cannot remember one.
    val openFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Open folder")
    val removeFolderGuard = rememberBounceGuard("[Comiqueta][Settings] Remove folder")
    val requestPermissionGuard = rememberBounceGuard("[Comiqueta][Settings] Request permission")
    val appSettingsGuard = rememberBounceGuard("[Comiqueta][Settings] App settings")
    // Listed only where UMP requires a way back to the consent form, and there is something that can open it
    val privacyOptionsRequired = LocalAdConsentState.current.privacyOptionsRequired
    val showPrivacyOptions = LocalShowPrivacyOptions.current.takeIf { privacyOptionsRequired }

    val privacySwitches = LocalPrivacySwitches.current
    val returnToLastScreen = LocalReturnToLastScreen.current
    val themeChoice = LocalThemeChoice.current

    LazyColumn( // Changed to LazyColumn to accommodate more settings
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = ComiquetaTheme.dimen.paddingLarge.scaled())
            .testTag(SettingsScreenTestTags.LIST),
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

        viewerSettingsSection(uiState = uiState, onIntent = onIntent)

        appearanceSection(themeChoice)

        appStartSection(returnToLastScreen)

        manageCategoriesSection(onIntent = onIntent)

        dataManagementSection(uiState = uiState, onIntent = onIntent)

        privacySwitchesSection(privacySwitches)

        showPrivacyOptions?.let { privacySection(it) }

        // Handle initial loading state for the whole screen
        if (uiState.isLoading && uiState.permissionDisplayStatuses.isEmpty() && uiState.comicsFolders.isEmpty()) {
            item {
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) { // fillParentMaxSize for LazyColumn item
                    CircularProgressIndicator(modifier = Modifier.testTag(SettingsScreenTestTags.LOADING))
                }
            }
        }
    }
}

// --- Previews ---
@Preview(name = "SettingsScreenContent · With Data · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "SettingsScreenContent · With Data · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun SettingsScreenContentWithDataPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = mapOf(
                    Manifest.permission.POST_NOTIFICATIONS to PermissionDisplayStatus(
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
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun SettingsScreenContentWithDataDarkPreview() {
    ComiquetaThemeContent {
        SettingsScreenContent(
            onBack = {},
            uiState = SettingsUIState(
                isLoading = false,
                permissionDisplayStatuses = mapOf(
                    Manifest.permission.POST_NOTIFICATIONS to PermissionDisplayStatus(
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
            onBack = {},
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
            onBack = {},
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
            onBack = {},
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
            onBack = {},
            uiState = SettingsUIState(
                isLoading = true,
                permissionDisplayStatuses = emptyMap(),
                comicsFolders = emptyList(),
                viewerPagesToPreloadAhead = 1
            )
        )
    }
}
