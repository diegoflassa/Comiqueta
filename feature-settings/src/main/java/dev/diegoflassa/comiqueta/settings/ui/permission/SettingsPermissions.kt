package dev.diegoflassa.comiqueta.settings.ui.permission

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import javax.inject.Inject

/**
 * The Settings screen's permission rows, with the refusals Android will not ask about again. It keeps nothing: the
 * ViewModel holds the refused permissions in saved state and hands them in.
 */
class SettingsPermissions @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getRelevantOsPermissionsUseCase: IGetRelevantOsPermissionsUseCase,
    private val refreshPermissionDisplayStatusUseCase: RefreshPermissionDisplayStatusUseCase
) {
    /** The rows before there is an activity to ask: granted or not, and [refused] for good. */
    fun initialStatuses(refused: Set<String>): Map<String, PermissionDisplayStatus> =
        getRelevantOsPermissionsUseCase().associateWith { permission ->
            val isGranted =
                ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
            PermissionDisplayStatus(
                isGranted = isGranted,
                shouldShowRationale = false,
                isRefusedForGood = !isGranted && permission in refused
            )
        }

    /** The rows as [activity] sees them now. A refusal Android no longer holds to is not marked as one. */
    fun statuses(activity: Activity, refused: Set<String>): Map<String, PermissionDisplayStatus> =
        refreshPermissionDisplayStatusUseCase(activity).mapValues { (permission, status) ->
            status.copy(
                isRefusedForGood = permission in refused && !status.isGranted && !status.shouldShowRationale
            )
        }

    /** [refused] after a request answered with [results]: a refusal with no rationale is for good. */
    fun refusedAfter(refused: Set<String>, results: Map<String, PermissionDisplayStatus>): Set<String> =
        refused - results.keys + results.filterValues { !it.isGranted && !it.shouldShowRationale }.keys
}
