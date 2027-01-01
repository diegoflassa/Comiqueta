package dev.diegoflassa.comiqueta.settings.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.hiltActivityViewModel
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.components.LocalPrivacySwitches
import dev.diegoflassa.comiqueta.settings.ui.components.LocalReturnToLastScreen
import dev.diegoflassa.comiqueta.settings.ui.components.LocalThemeChoice
import dev.diegoflassa.comiqueta.settings.ui.components.PrivacySwitches
import dev.diegoflassa.comiqueta.settings.ui.components.SettingsConfirmation
import dev.diegoflassa.comiqueta.settings.ui.components.SettingsConfirmationDialog
import dev.diegoflassa.comiqueta.settings.ui.components.SwitchAnswer
import dev.diegoflassa.comiqueta.settings.ui.components.ThemeChoice

private const val TAG = "SettingsScreen"

/** Where the screen's messages show. A composition local, so that the content takes no parameter for them. */
internal val LocalSettingsMessages = compositionLocalOf<SnackbarHostState?> { null }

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
    val messages = remember { SnackbarHostState() }

    SettingsEffects(settingsViewModel, navigationViewModel, messages)
    SaveFailures(privacyViewModel, appChoicesViewModel, messages)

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
        LocalThemeChoice provides ThemeChoice(appTheme, appChoicesViewModel::setAppTheme),
        LocalSettingsMessages provides messages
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
    val messages = LocalSettingsMessages.current ?: remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            SettingsTopBar(isBackEnabled = !backGuard.isLocked, onBackClick = { backGuard.run { onBack() } })
        },
        modifier = modifier.testTag(SettingsScreenTestTags.ROOT),
        snackbarHost = { SnackbarHost(messages) }
    ) { paddingValues ->
        CompositionLocalProvider(LocalSettingsMessages provides messages) {
            SettingsList(uiState = uiState, onIntent = onIntent, modifier = Modifier.padding(paddingValues))
        }
    }

    confirmation?.let { SettingsConfirmationDialog(it) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsTopBar(isBackEnabled: Boolean, onBackClick: () -> Unit) {
    TopAppBar(
        // Side by side, the panes put the keyboard focus on this one as they appear. A button takes none in touch mode,
        // so without a target up here it went to the volume slider, and the list scrolled to it
        title = { Text(stringResource(R.string.settings_title), modifier = Modifier.focusable()) },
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
