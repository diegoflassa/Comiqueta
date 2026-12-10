package dev.diegoflassa.comiqueta.settings.ui.permission

import android.app.Activity
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import javax.inject.Inject

/**
 * Each relevant OS permission's row on the Settings screen: granted, and whether to show a rationale. It lives in the
 * UI layer, not a domain package, because the rationale is only knowable from an [Activity].
 */
class RefreshPermissionDisplayStatusUseCase @Inject constructor(
    private val getRelevantOsPermissionsUseCase: IGetRelevantOsPermissionsUseCase
) {
    /** Each relevant permission's name, mapped to its [PermissionDisplayStatus] as [activity] sees it. */
    operator fun invoke(activity: Activity): Map<String, PermissionDisplayStatus> {
        val relevantPermissions = getRelevantOsPermissionsUseCase()
        if (relevantPermissions.isEmpty()) {
            return emptyMap()
        }
        return relevantPermissions.associateWith { permission ->
            val isGranted = ContextCompat.checkSelfPermission(
                activity,
                permission
            ) == PackageManager.PERMISSION_GRANTED
            val shouldShowRationale =
                !isGranted && ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    permission
                )
            PermissionDisplayStatus(isGranted, shouldShowRationale)
        }
    }
}
