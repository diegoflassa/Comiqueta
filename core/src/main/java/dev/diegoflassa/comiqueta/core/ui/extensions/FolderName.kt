package dev.diegoflassa.comiqueta.core.ui.extensions

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import dev.diegoflassa.comiqueta.core.R

private const val EXTERNAL_STORAGE_AUTHORITY = "com.android.externalstorage.documents"

/**
 * The name of a folder the user picked, as in "Marvel" for `.../tree/primary%3AComics%2FMarvel`, or `null` when its
 * address holds none: the top of a card, or another app's folder, whose id says nothing to the user.
 */
fun Uri.folderName(): String? {
    if (authority != EXTERNAL_STORAGE_AUTHORITY || !DocumentsContract.isTreeUri(this)) return null
    return DocumentsContract.getTreeDocumentId(this)
        .substringAfter(':', missingDelimiterValue = "")
        .trimEnd('/')
        .substringAfterLast('/')
        .ifBlank { null }
}

/** What to call the folder at [uri] in a message: its name, never its address. */
fun Context.folderLabel(uri: Uri): String = uri.folderName() ?: getString(R.string.common_chosen_folder)
