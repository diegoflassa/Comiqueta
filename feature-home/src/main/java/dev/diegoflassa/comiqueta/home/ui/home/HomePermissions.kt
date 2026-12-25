package dev.diegoflassa.comiqueta.home.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/** Always true from Android 13: the storage permission ends there, and the folder picker needs none. */
internal fun Context.hasGeneralStoragePermission(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU || isGranted(Manifest.permission.READ_EXTERNAL_STORAGE)

/** Whether the scan's notification still has to be asked for. Before Android 13 it needs no permission. */
internal fun Context.needsScanNotificationPermission(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !isGranted(Manifest.permission.POST_NOTIFICATIONS)

private fun Context.isGranted(permission: String): Boolean =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
