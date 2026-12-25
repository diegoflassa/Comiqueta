package dev.diegoflassa.comiqueta.core.ui.extensions

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import dev.diegoflassa.comiqueta.core.R

private const val EXTERNAL_STORAGE_AUTHORITY = "com.android.externalstorage.documents"
private const val PRIMARY_VOLUME = "primary"

/** The Documents folder of the phone, which older pickers list as a place of its own. */
private const val DOCUMENTS_VOLUME = "home"

/**
 * The name of a folder the user picked, as in "Marvel" for `.../tree/primary%3AComics%2FMarvel`, or `null` when its
 * address holds none: the top of a card, or another app's folder, whose id says nothing to the user.
 */
fun Uri.folderName(): String? = storageFolderId()?.folders()?.lastOrNull()

/**
 * Where the folder at [uri] is, as in "Internal storage / Download / Comics", so that two folders with one name can be
 * told apart; or `null` when its address does not say, as with another app's folder.
 */
fun Context.folderLocation(uri: Uri): String? {
    val id = uri.storageFolderId() ?: return null
    val storage = when (id.substringBefore(':')) {
        PRIMARY_VOLUME -> listOf(getString(R.string.common_storage_internal))
        DOCUMENTS_VOLUME -> listOf(getString(R.string.common_storage_internal), Environment.DIRECTORY_DOCUMENTS)
        else -> listOf(getString(R.string.common_storage_external))
    }
    return (storage + id.folders()).joinToString(" / ")
}

/** "primary:Download/Comics" for a folder of the phone or of a card, `null` for any other. */
private fun Uri.storageFolderId(): String? =
    if (authority == EXTERNAL_STORAGE_AUTHORITY && DocumentsContract.isTreeUri(this)) DocumentsContract.getTreeDocumentId(this) else null

private fun String.folders(): List<String> =
    substringAfter(':', missingDelimiterValue = "").split('/').filter { it.isNotBlank() }

/** What to call the folder at [uri] in a message: its name, never its address. */
fun Context.folderLabel(uri: Uri): String = uri.folderName() ?: getString(R.string.common_chosen_folder)
