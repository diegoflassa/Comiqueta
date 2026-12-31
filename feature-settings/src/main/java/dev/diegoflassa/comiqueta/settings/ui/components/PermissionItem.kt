package dev.diegoflassa.comiqueta.settings.ui.components

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.errorOnBackground
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus

/** What a permission's row says: its name, what it is for, and why it is asked for again. */
internal data class PermissionTexts(val name: String, val description: String, val rationale: String)

/** One of a row's buttons: whether it takes a tap, and what the tap does. */
internal data class PermissionAction(val isEnabled: Boolean, val onClick: () -> Unit)

@Composable
internal fun permissionTexts(permission: String): PermissionTexts = when (permission) {
    Manifest.permission.POST_NOTIFICATIONS -> PermissionTexts(
        name = stringResource(R.string.permission_notifications_title),
        description = stringResource(R.string.permission_notifications_desc),
        rationale = stringResource(R.string.permission_notifications_rationale)
    )

    else -> PermissionTexts(
        name = permission.substringAfterLast('.').replace('_', ' ').lowercase()
            .replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() },
        description = stringResource(R.string.permission_required_desc),
        rationale = stringResource(R.string.permission_important_rationale)
    )
}

/** One permission: granted, not allowed yet, or refused for good, with the button that suits it. */
@Composable
internal fun PermissionItem(
    texts: PermissionTexts,
    status: PermissionDisplayStatus,
    request: PermissionAction,
    openSettings: PermissionAction
) {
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
                    text = texts.name,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp.scaled()
                )
                Text(
                    text = texts.description,
                    fontSize = 12.sp.scaled(),
                    color = pageSecondaryText
                )
            }
            PermissionState(status, request, openSettings)
        }
        PermissionNote(status, texts.rationale)
    }
}

@Composable
private fun PermissionState(status: PermissionDisplayStatus, request: PermissionAction, openSettings: PermissionAction) {
    if (status.isGranted) {
        Text(
            stringResource(R.string.settings_permission_status_granted),
            color = ComiquetaTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = ComiquetaTheme.dimen.paddingSmall.scaled())
        )
        Button(onClick = openSettings.onClick, enabled = openSettings.isEnabled) {
            Text(stringResource(R.string.settings_button_app_settings))
        }
    } else if (status.isRefusedForGood) {
        Button(onClick = openSettings.onClick, enabled = openSettings.isEnabled) {
            Text(stringResource(R.string.settings_button_open_app_settings))
        }
    } else {
        Text(
            stringResource(R.string.settings_permission_status_not_allowed),
            color = pageSecondaryText,
            fontSize = 12.sp.scaled(),
            modifier = Modifier.padding(end = ComiquetaTheme.dimen.paddingSmall.scaled())
        )
        Button(onClick = request.onClick, enabled = request.isEnabled) {
            Text(stringResource(R.string.settings_button_grant_permission))
        }
    }
}

/** Under the row: why the permission is asked for again, or that only system settings can grant it now. */
@Composable
private fun PermissionNote(status: PermissionDisplayStatus, rationale: String) {
    val (note, color) = when {
        status.shouldShowRationale -> rationale to ComiquetaTheme.colorScheme.onBackground
        status.isRefusedForGood -> stringResource(R.string.settings_permission_denied_permanently_message) to
            ComiquetaTheme.colorScheme.errorOnBackground

        else -> return
    }
    Text(
        text = note,
        fontSize = 12.sp.scaled(),
        color = color,
        modifier = Modifier.padding(
            top = ComiquetaTheme.dimen.paddingExtraSmall.scaled(),
            start = ComiquetaTheme.dimen.paddingSmall.scaled(),
            end = ComiquetaTheme.dimen.paddingSmall.scaled()
        )
    )
}
