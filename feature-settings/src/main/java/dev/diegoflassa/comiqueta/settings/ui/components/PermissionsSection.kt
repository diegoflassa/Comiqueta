package dev.diegoflassa.comiqueta.settings.ui.components

import android.Manifest
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.guard.BounceGuard
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import dev.diegoflassa.comiqueta.settings.ui.SettingsIntent
import dev.diegoflassa.comiqueta.settings.ui.SettingsUIState

/** The key of the section's heading, so that the line at the top of the screen can bring it into view. */
internal const val PERMISSIONS_SECTION_KEY = "settings_permissions_section"

/** The guards shared by every permission's buttons, held by the list because a section cannot remember one. */
internal data class PermissionGuards(val request: BounceGuard, val appSettings: BounceGuard)

/** Whether the user opened the rows of permissions that are all allowed, and how they open and close them. */
internal data class PermissionsFold(val isOpened: Boolean, val onToggle: () -> Unit)

/** True while a permission the app asks for is not allowed. */
internal val SettingsUIState.needsPermission: Boolean get() = permissionDisplayStatuses.values.any { !it.isGranted }

/**
 * The app's permissions. All allowed, they fold into one line that opens to their rows. Any not allowed, the rows show
 * whatever the fold says, so a refusal that arrives while the screen is open is never hidden.
 */
internal fun LazyListScope.permissionsSection(
    uiState: SettingsUIState,
    guards: PermissionGuards,
    fold: PermissionsFold,
    onIntent: ((SettingsIntent) -> Unit)?
) {
    item(key = PERMISSIONS_SECTION_KEY) { SectionTitle(R.string.settings_section_permissions_title) }
    when {
        uiState.permissionDisplayStatuses.isEmpty() -> item {
            Text(
                stringResource(R.string.settings_permissions_none_required),
                modifier = Modifier.padding(vertical = ComiquetaTheme.dimen.paddingSmall),
                textAlign = TextAlign.Center
            )
        }

        uiState.needsPermission -> permissionRows(uiState, guards, onIntent)

        else -> {
            item { AllAllowedRow(fold) }
            if (fold.isOpened) permissionRows(uiState, guards, onIntent)
        }
    }
}

private fun LazyListScope.permissionRows(
    uiState: SettingsUIState,
    guards: PermissionGuards,
    onIntent: ((SettingsIntent) -> Unit)?
) {
    uiState.permissionDisplayStatuses.forEach { (permission, status) ->
        item {
            PermissionItem(
                texts = permissionTexts(permission),
                status = status,
                request = PermissionAction(isEnabled = !guards.request.isLocked) {
                    guards.request.run { onIntent?.invoke(SettingsIntent.RequestPermission(permission)) }
                },
                openSettings = PermissionAction(isEnabled = !guards.appSettings.isLocked) {
                    guards.appSettings.run { onIntent?.invoke(SettingsIntent.OpenAppSettingsClicked) }
                }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = ComiquetaTheme.dimen.paddingSmall))
        }
    }
}

/** "All permissions allowed", which opens to the rows and closes them again. */
@Composable
private fun AllAllowedRow(fold: PermissionsFold) {
    val state = stringResource(
        if (fold.isOpened) R.string.settings_section_expanded else R.string.settings_section_collapsed
    )
    SettingsCard {
        ListItem(
            // §19 exempt: showing and hiding rows commits nothing, and a second tap is the reader changing their mind
            onClick = fold.onToggle,
            modifier = Modifier.semantics { stateDescription = state },
            colors = settingsRowColors(),
            trailingContent = {
                Icon(if (fold.isOpened) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
            }
        ) { Text(stringResource(R.string.settings_permissions_all_allowed)) }
    }
}

// region Previews
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun previewStatePermission(
    isGranted: Boolean,
    shouldShowRationale: Boolean,
    isRefusedForGood: Boolean = false
) = SettingsUIState(
    isLoading = false,
    permissionDisplayStatuses = mapOf(
        Manifest.permission.POST_NOTIFICATIONS to
            PermissionDisplayStatus(isGranted, shouldShowRationale, isRefusedForGood)
    )
)

@Composable
private fun previewGuards() = PermissionGuards(
    request = rememberBounceGuard("[Comiqueta][Settings] Preview request permission"),
    appSettings = rememberBounceGuard("[Comiqueta][Settings] Preview app settings")
)

@Preview(name = "PermissionsSection · NoneRequired · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · NoneRequired · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun PermissionsSectionNoneRequiredPreview() {
    ComiquetaThemeContent {
        val guards = previewGuards()
        LazyColumn {
            permissionsSection(uiState = SettingsUIState(isLoading = false), guards = guards, fold = PermissionsFold(isOpened = false) {}, onIntent = null)
        }
    }
}

@Preview(name = "PermissionsSection · Granted · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · Granted · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun PermissionsSectionGrantedPreview() {
    ComiquetaThemeContent {
        val guards = previewGuards()
        LazyColumn {
            permissionsSection(uiState = previewStatePermission(isGranted = true, shouldShowRationale = false), guards = guards, fold = PermissionsFold(isOpened = false) {}, onIntent = null)
        }
    }
}

@Preview(name = "PermissionsSection · Rationale · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · Rationale · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun PermissionsSectionRationalePreview() {
    ComiquetaThemeContent {
        val guards = previewGuards()
        LazyColumn {
            permissionsSection(uiState = previewStatePermission(isGranted = false, shouldShowRationale = true), guards = guards, fold = PermissionsFold(isOpened = false) {}, onIntent = null)
        }
    }
}

@Preview(name = "PermissionsSection · PermanentlyDenied · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · PermanentlyDenied · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun PermissionsSectionPermanentlyDeniedPreview() {
    ComiquetaThemeContent {
        val guards = previewGuards()
        LazyColumn {
            permissionsSection(uiState = previewStatePermission(isGranted = false, shouldShowRationale = false, isRefusedForGood = true), guards = guards, fold = PermissionsFold(isOpened = false) {}, onIntent = null)
        }
    }
}

@Preview(name = "PermissionsSection · NotAllowedYet · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · NotAllowedYet · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun PermissionsSectionNotAllowedYetPreview() {
    ComiquetaThemeContent {
        val guards = previewGuards()
        LazyColumn {
            permissionsSection(uiState = previewStatePermission(isGranted = false, shouldShowRationale = false), guards = guards, fold = PermissionsFold(isOpened = false) {}, onIntent = null)
        }
    }
}

// endregion
