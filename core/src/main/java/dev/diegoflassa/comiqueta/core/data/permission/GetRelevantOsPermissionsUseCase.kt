package dev.diegoflassa.comiqueta.core.data.permission

import android.Manifest
import android.os.Build
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import javax.inject.Inject

/**
 * The OS permissions the library needs on this device's Android version. Reading the SDK version and naming a
 * `Manifest` permission are Android, so this lives in `core/data` behind [IGetRelevantOsPermissionsUseCase].
 */
open class GetRelevantOsPermissionsUseCase @Inject constructor() :
    IGetRelevantOsPermissionsUseCase {
    override operator fun invoke(): List<String> {
        return if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        } else {
            emptyList()
        }
    }
}
