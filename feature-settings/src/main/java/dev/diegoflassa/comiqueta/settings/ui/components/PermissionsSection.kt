package dev.diegoflassa.comiqueta.settings.ui.components

import android.Manifest
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.BounceGuard
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import dev.diegoflassa.comiqueta.settings.ui.SettingsIntent
import dev.diegoflassa.comiqueta.settings.ui.SettingsUIState

internal fun LazyListScope.permissionsSection(
    uiState: SettingsUIState,
    requestGuard: BounceGuard,
    appSettingsGuard: BounceGuard,
    onIntent: ((SettingsIntent) -> Unit)?
) {
    item { // Permissions Section Title
        Text(
            text = stringResource(R.string.settings_section_permissions_title),
            style = ComiquetaTheme.typography.typography.titleLarge,
            modifier = Modifier.padding(top = ComiquetaTheme.dimen.paddingLarge.scaled(), bottom = ComiquetaTheme.dimen.paddingSmall.scaled())
        )
    }
    if (uiState.permissionDisplayStatuses.isEmpty()) {
        item {
            Text(
                stringResource(R.string.settings_permissions_none_required),
                modifier = Modifier.padding(vertical = ComiquetaTheme.dimen.paddingSmall.scaled()),
                textAlign = TextAlign.Center
            )
        }
    } else {
        uiState.permissionDisplayStatuses.forEach { (permission, status) ->
            item {
                PermissionItem(
                    texts = permissionTexts(permission),
                    status = status,
                    request = PermissionAction(isEnabled = !requestGuard.isLocked) {
                        requestGuard.run { onIntent?.invoke(SettingsIntent.RequestPermission(permission)) }
                    },
                    openSettings = PermissionAction(isEnabled = !appSettingsGuard.isLocked) {
                        appSettingsGuard.run { onIntent?.invoke(SettingsIntent.OpenAppSettingsClicked) }
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = ComiquetaTheme.dimen.paddingSmall.scaled()))
            }
        }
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

@Preview(name = "PermissionsSection · NoneRequired · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · NoneRequired · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun PermissionsSectionNoneRequiredPreview() {
    ComiquetaThemeContent {
        val requestGuard = rememberBounceGuard("[Comiqueta][Settings] Preview request permission")
        val appSettingsGuard = rememberBounceGuard("[Comiqueta][Settings] Preview app settings")
        LazyColumn {
            permissionsSection(uiState = SettingsUIState(isLoading = false), requestGuard = requestGuard, appSettingsGuard = appSettingsGuard, onIntent = null)
        }
    }
}

@Preview(name = "PermissionsSection · Granted · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · Granted · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun PermissionsSectionGrantedPreview() {
    ComiquetaThemeContent {
        val requestGuard = rememberBounceGuard("[Comiqueta][Settings] Preview request permission")
        val appSettingsGuard = rememberBounceGuard("[Comiqueta][Settings] Preview app settings")
        LazyColumn {
            permissionsSection(uiState = previewStatePermission(isGranted = true, shouldShowRationale = false), requestGuard = requestGuard, appSettingsGuard = appSettingsGuard, onIntent = null)
        }
    }
}

@Preview(name = "PermissionsSection · Rationale · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · Rationale · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun PermissionsSectionRationalePreview() {
    ComiquetaThemeContent {
        val requestGuard = rememberBounceGuard("[Comiqueta][Settings] Preview request permission")
        val appSettingsGuard = rememberBounceGuard("[Comiqueta][Settings] Preview app settings")
        LazyColumn {
            permissionsSection(uiState = previewStatePermission(isGranted = false, shouldShowRationale = true), requestGuard = requestGuard, appSettingsGuard = appSettingsGuard, onIntent = null)
        }
    }
}

@Preview(name = "PermissionsSection · PermanentlyDenied · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · PermanentlyDenied · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun PermissionsSectionPermanentlyDeniedPreview() {
    ComiquetaThemeContent {
        val requestGuard = rememberBounceGuard("[Comiqueta][Settings] Preview request permission")
        val appSettingsGuard = rememberBounceGuard("[Comiqueta][Settings] Preview app settings")
        LazyColumn {
            permissionsSection(uiState = previewStatePermission(isGranted = false, shouldShowRationale = false, isRefusedForGood = true), requestGuard = requestGuard, appSettingsGuard = appSettingsGuard, onIntent = null)
        }
    }
}

@Preview(name = "PermissionsSection · NotAllowedYet · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PermissionsSection · NotAllowedYet · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun PermissionsSectionNotAllowedYetPreview() {
    ComiquetaThemeContent {
        val requestGuard = rememberBounceGuard("[Comiqueta][Settings] Preview request permission")
        val appSettingsGuard = rememberBounceGuard("[Comiqueta][Settings] Preview app settings")
        LazyColumn {
            permissionsSection(uiState = previewStatePermission(isGranted = false, shouldShowRationale = false), requestGuard = requestGuard, appSettingsGuard = appSettingsGuard, onIntent = null)
        }
    }
}

// endregion
