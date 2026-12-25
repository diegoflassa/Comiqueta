package dev.diegoflassa.comiqueta.core.data.permission

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What Settings offers to grant, by Android version. A permission the manifest does not declare is refused by the
 * system without a dialog, so a button that asks for one does nothing.
 */
@RunWith(RobolectricTestRunner::class)
class GetRelevantOsPermissionsUseCaseTest {

    @Test
    @Config(sdk = [Build.VERSION_CODES.S_V2])
    fun `up to Android 12 it is the storage permission`() =
        assertDeclaredAndRelevant(Manifest.permission.READ_EXTERNAL_STORAGE)

    @Test
    @Config(sdk = [Build.VERSION_CODES.TIRAMISU, 36])
    fun `from Android 13 it is the notification of a scan`() =
        assertDeclaredAndRelevant(Manifest.permission.POST_NOTIFICATIONS)

    private fun assertDeclaredAndRelevant(permission: String) {
        val context: Context = ApplicationProvider.getApplicationContext()
        val declared = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()

        assertThat(GetRelevantOsPermissionsUseCase()()).containsExactly(permission)
        assertThat(declared.asList()).contains(permission)
    }
}
