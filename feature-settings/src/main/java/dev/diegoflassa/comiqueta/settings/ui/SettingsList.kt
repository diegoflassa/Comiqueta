package dev.diegoflassa.comiqueta.settings.ui

import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.ads.LocalShowPrivacyOptions
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.guard.BounceGuard
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.core.ui.widgets.ReadableWidth
import dev.diegoflassa.comiqueta.core.ui.widgets.ReadableWidths
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.components.LocalPrivacySwitches
import dev.diegoflassa.comiqueta.settings.ui.components.LocalReturnToLastScreen
import dev.diegoflassa.comiqueta.settings.ui.components.LocalThemeChoice
import dev.diegoflassa.comiqueta.settings.ui.components.PERMISSIONS_SECTION_KEY
import dev.diegoflassa.comiqueta.settings.ui.components.PermissionGuards
import dev.diegoflassa.comiqueta.settings.ui.components.PermissionsFold
import dev.diegoflassa.comiqueta.settings.ui.components.PrivacyOptions
import dev.diegoflassa.comiqueta.settings.ui.components.PrivacySwitches
import dev.diegoflassa.comiqueta.settings.ui.components.SettingsCard
import dev.diegoflassa.comiqueta.settings.ui.components.SwitchAnswer
import dev.diegoflassa.comiqueta.settings.ui.components.ThemeChoice
import dev.diegoflassa.comiqueta.settings.ui.components.appStartSection
import dev.diegoflassa.comiqueta.settings.ui.components.appearanceSection
import dev.diegoflassa.comiqueta.settings.ui.components.dataManagementSection
import dev.diegoflassa.comiqueta.settings.ui.components.manageCategoriesSection
import dev.diegoflassa.comiqueta.settings.ui.components.monitoredFoldersSection
import dev.diegoflassa.comiqueta.settings.ui.components.needsPermission
import dev.diegoflassa.comiqueta.settings.ui.components.permissionsSection
import dev.diegoflassa.comiqueta.settings.ui.components.privacySection
import dev.diegoflassa.comiqueta.settings.ui.components.privacySwitchesSection
import dev.diegoflassa.comiqueta.settings.ui.components.settingsRowColors
import dev.diegoflassa.comiqueta.settings.ui.components.viewerSettingsSection
import kotlinx.coroutines.launch

/** Guards for controls repeated on every row, kept by the list because a section cannot remember one. */
private data class SettingsGuards(
    val openFolder: BounceGuard,
    val removeFolder: BounceGuard,
    val permissions: PermissionGuards
)

/** What the sections read besides the screen's state. */
private data class SettingsChoices(
    val privacySwitches: PrivacySwitches,
    val returnToLastScreen: SwitchAnswer,
    val theme: ThemeChoice,
    val privacyOptions: PrivacyOptions?
)

/**
 * The sections of Settings, in the order a reader looks for them: folders first, privacy last. A permission that is not
 * allowed is announced at the top, because its section is near the bottom.
 */
@Composable
internal fun SettingsList(
    uiState: SettingsUIState,
    onIntent: ((SettingsIntent) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val guards = rememberSettingsGuards()
    val choices = settingsChoices(tell = rememberLateMessage(LocalSettingsMessages.current))
    var arePermissionsOpened by rememberSaveable { mutableStateOf(false) }
    val fold = PermissionsFold(arePermissionsOpened) { arePermissionsOpened = !arePermissionsOpened }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    ReadableWidth(ReadableWidths.text, modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = LocalWindowLayout.current.sideMargin)
                .testTag(SettingsScreenTestTags.LIST)
        ) {
            if (uiState.needsPermission) {
                item { PermissionAttention { scope.launch { listState.scrollToSection(PERMISSIONS_SECTION_KEY) } } }
            }
            settingsSections(uiState, guards, choices, fold, onIntent)
        }
    }
}

@Composable
private fun rememberSettingsGuards() = SettingsGuards(
    openFolder = rememberBounceGuard("[Comiqueta][Settings] Open folder"),
    removeFolder = rememberBounceGuard("[Comiqueta][Settings] Remove folder"),
    permissions = PermissionGuards(
        request = rememberBounceGuard("[Comiqueta][Settings] Request permission"),
        appSettings = rememberBounceGuard("[Comiqueta][Settings] App settings")
    )
)

@Composable
private fun settingsChoices(tell: (String) -> Unit): SettingsChoices {
    // Listed only where UMP requires a way back to the consent form, and there is something that can open it
    val privacyOptionsRequired = LocalAdConsentState.current.privacyOptionsRequired
    return SettingsChoices(
        privacySwitches = LocalPrivacySwitches.current,
        returnToLastScreen = LocalReturnToLastScreen.current,
        theme = LocalThemeChoice.current,
        privacyOptions = LocalShowPrivacyOptions.current.takeIf { privacyOptionsRequired }
            ?.let { PrivacyOptions(show = it, tell = tell) }
    )
}

private fun LazyListScope.settingsSections(
    uiState: SettingsUIState,
    guards: SettingsGuards,
    choices: SettingsChoices,
    fold: PermissionsFold,
    onIntent: ((SettingsIntent) -> Unit)?
) {
    monitoredFoldersSection(
        uiState = uiState,
        openFolderGuard = guards.openFolder,
        removeFolderGuard = guards.removeFolder,
        onIntent = onIntent
    )
    viewerSettingsSection(uiState = uiState, onIntent = onIntent)
    appearanceSection(choices.theme)
    appStartSection(choices.returnToLastScreen)
    manageCategoriesSection(onIntent = onIntent)
    dataManagementSection(uiState = uiState, onIntent = onIntent)
    permissionsSection(uiState = uiState, guards = guards.permissions, fold = fold, onIntent = onIntent)
    privacySwitchesSection(choices.privacySwitches)
    choices.privacyOptions?.let { privacySection(it) }

    // Handle initial loading state for the whole screen
    if (uiState.isLoading && uiState.permissionDisplayStatuses.isEmpty() && uiState.comicsFolders.isEmpty()) {
        item {
            Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.testTag(SettingsScreenTestTags.LOADING))
            }
        }
    }
}

/** The line at the top that says a permission is not allowed. Tapping it shows the permissions. */
@Composable
private fun PermissionAttention(onClick: () -> Unit) {
    SettingsCard {
        ListItem(
            // §19 exempt: it only scrolls, and a second tap scrolls to the same place
            onClick = onClick,
            colors = settingsRowColors(),
            leadingContent = {
                Icon(Icons.Default.Warning, contentDescription = null, tint = ComiquetaTheme.colorScheme.error)
            }
        ) { Text(stringResource(R.string.settings_permissions_attention)) }
    }
}

/** Scrolls until the item with [key] is laid out, then to it: an item not yet composed has no index to ask for. */
private suspend fun LazyListState.scrollToSection(key: Any) {
    fun sectionIndex() = layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }?.index
    var index = sectionIndex()
    while (index == null && animateScrollBy(layoutInfo.viewportSize.height.toFloat()) != 0f) index = sectionIndex()
    index?.let { animateScrollToItem(it) }
}
