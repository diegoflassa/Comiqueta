package dev.diegoflassa.comiqueta.settings.ui.components

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.errorOnBackground
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.BounceGuard
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import dev.diegoflassa.comiqueta.settings.ui.SettingsIntent
import dev.diegoflassa.comiqueta.settings.ui.SettingsUIState

@Composable
private fun getPermissionFriendlyNameSettings(permission: String): String {
    return when (permission) {
        Manifest.permission.READ_EXTERNAL_STORAGE -> stringResource(R.string.permission_storage_access_title)
        Manifest.permission.POST_NOTIFICATIONS -> stringResource(R.string.permission_notifications_title)
        else -> permission.substringAfterLast('.').replace('_', ' ').let {
            it.lowercase()
                .replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() }
        }
    }
}

@Composable
private fun getPermissionDescriptionSettings(permission: String): String {
    return when (permission) {
        Manifest.permission.READ_EXTERNAL_STORAGE -> stringResource(R.string.permission_storage_access_desc)
        Manifest.permission.POST_NOTIFICATIONS -> stringResource(R.string.permission_notifications_desc)
        else -> stringResource(R.string.permission_required_desc)
    }
}

@Composable
private fun getPermissionRationaleSettings(permission: String): String {
    return when (permission) {
        Manifest.permission.READ_EXTERNAL_STORAGE -> stringResource(R.string.permission_storage_access_rationale)
        Manifest.permission.POST_NOTIFICATIONS -> stringResource(R.string.permission_notifications_rationale)
        else -> stringResource(R.string.permission_important_rationale)
    }
}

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
                    permission = permission,
                    status = status,
                    onRequestPermissionClick = {
                        requestGuard.run { onIntent?.invoke(SettingsIntent.RequestPermission(permission)) }
                    },
                    onOpenSettingsClick = {
                        appSettingsGuard.run { onIntent?.invoke(SettingsIntent.OpenAppSettingsClicked) }
                    },
                    requestEnabled = !requestGuard.isLocked,
                    appSettingsEnabled = !appSettingsGuard.isLocked,
                    friendlyName = getPermissionFriendlyNameSettings(permission),
                    description = getPermissionDescriptionSettings(permission),
                    rationale = getPermissionRationaleSettings(permission)
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = ComiquetaTheme.dimen.paddingSmall.scaled()))
            }
        }
        if (uiState.permissionDisplayStatuses.keys.any { it == Manifest.permission.READ_EXTERNAL_STORAGE }) {
            item {
                Text(
                    stringResource(R.string.settings_permission_read_external_storage_rationale_extended),
                    style = ComiquetaTheme.typography.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = pageSecondaryText,
                    modifier = Modifier.padding(
                        top = ComiquetaTheme.dimen.paddingSmall.scaled(),
                        bottom = ComiquetaTheme.dimen.paddingLarge.scaled()
                    )
                )
            }
        }
    }
}

@Composable
fun PermissionItem(
    permission: String,
    status: PermissionDisplayStatus,
    onRequestPermissionClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    friendlyName: String,
    description: String,
    rationale: String,
    requestEnabled: Boolean = true,
    appSettingsEnabled: Boolean = true
) {
    val isEffectivelyPermanentlyDenied = !status.isGranted && !status.shouldShowRationale

    Column(modifier = Modifier.padding(vertical = ComiquetaTheme.dimen.paddingSmall.scaled())) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = ComiquetaTheme.dimen.paddingSmall.scaled())
            ) {
                Text(
                    text = friendlyName,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp.scaled()
                )
                Text(
                    text = description,
                    fontSize = 12.sp.scaled(),
                    color = pageSecondaryText
                )
            }

            if (status.isGranted) {
                Text(
                    stringResource(R.string.settings_permission_status_granted),
                    color = ComiquetaTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = ComiquetaTheme.dimen.paddingSmall.scaled())
                )
                Button(onClick = onOpenSettingsClick, enabled = appSettingsEnabled) { Text(stringResource(R.string.settings_button_app_settings)) }
            } else {
                Button(onClick = onRequestPermissionClick, enabled = requestEnabled) {
                    Text(stringResource(R.string.settings_button_grant_permission))
                }
            }
        }

        if (status.shouldShowRationale) {
            Text(
                text = rationale,
                fontSize = 12.sp.scaled(),
                color = ComiquetaTheme.colorScheme.onBackground,
                modifier = Modifier.padding(
                    top = ComiquetaTheme.dimen.paddingExtraSmall.scaled(),
                    start = ComiquetaTheme.dimen.paddingSmall.scaled(),
                    end = ComiquetaTheme.dimen.paddingSmall.scaled()
                )
            )
        } else if (isEffectivelyPermanentlyDenied) {
            Text(
                text = stringResource(R.string.settings_permission_denied_permanently_message),
                fontSize = 12.sp.scaled(),
                color = ComiquetaTheme.colorScheme.errorOnBackground,
                modifier = Modifier.padding(
                    top = ComiquetaTheme.dimen.paddingExtraSmall.scaled(),
                    start = ComiquetaTheme.dimen.paddingSmall.scaled(),
                    end = ComiquetaTheme.dimen.paddingSmall.scaled()
                )
            )
        }
    }
}

// region Previews
private fun previewStatePermission(isGranted: Boolean, shouldShowRationale: Boolean) = SettingsUIState(
    isLoading = false,
    permissionDisplayStatuses = mapOf(Manifest.permission.READ_EXTERNAL_STORAGE to PermissionDisplayStatus(isGranted, shouldShowRationale))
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
private fun PermissionsSectionPermanentlyDeniedPreview() {
    ComiquetaThemeContent {
        val requestGuard = rememberBounceGuard("[Comiqueta][Settings] Preview request permission")
        val appSettingsGuard = rememberBounceGuard("[Comiqueta][Settings] Preview app settings")
        LazyColumn {
            permissionsSection(uiState = previewStatePermission(isGranted = false, shouldShowRationale = false), requestGuard = requestGuard, appSettingsGuard = appSettingsGuard, onIntent = null)
        }
    }
}

// endregion
