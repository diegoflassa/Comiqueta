package dev.diegoflassa.comiqueta.core.data.extensions

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.google.firebase.crashlytics.FirebaseCrashlytics

fun Context.modoDebugHabilitado(): Boolean = try {
    val packageManager = packageManager
    val applicationInfo = packageManager.getApplicationInfo(this.packageName, 0)
    (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
} catch (nnfe: PackageManager.NameNotFoundException) {
    FirebaseCrashlytics.getInstance().recordException(nnfe)
    false
}
