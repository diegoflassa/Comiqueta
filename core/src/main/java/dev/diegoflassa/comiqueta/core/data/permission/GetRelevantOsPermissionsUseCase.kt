package dev.diegoflassa.comiqueta.core.data.permission

import android.Manifest
import android.os.Build
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import javax.inject.Inject

/**
 * The OS permissions the library uses on this device's Android version: from Android 13 the notification that shows a
 * scan's progress, and none before. The comics need none: the system's folder picker grants their folder. Reading the SDK version and naming a
 * `Manifest` permission are Android, so this lives in `core/data` behind [IGetRelevantOsPermissionsUseCase].
 */
open class GetRelevantOsPermissionsUseCase @Inject constructor() :
    IGetRelevantOsPermissionsUseCase {
    override operator fun invoke(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            emptyList()
        }
    }
}
