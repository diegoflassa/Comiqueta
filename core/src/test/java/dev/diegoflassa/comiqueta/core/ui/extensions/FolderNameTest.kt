package dev.diegoflassa.comiqueta.core.ui.extensions

import android.content.Context
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A message names a folder the way the user knows it. It used to show the folder's address (KI-TBD #69). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FolderNameTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `a folder of the phone or of a card is called by its own name`() {
        assertThat("$STORAGE/tree/primary%3AComics".toUri().folderName()).isEqualTo("Comics")
        assertThat("$STORAGE/tree/B298-AD8E%3AComics%2FMarvel%20%26%20DC".toUri().folderName()).isEqualTo("Marvel & DC")
    }

    @Test
    fun `an address without a name gives none`() {
        listOf(
            "$STORAGE/tree/B298-AD8E%3A",
            "$STORAGE/document/primary%3AComics",
            "content://com.google.android.apps.docs.storage/tree/acc%3D1%3Bdoc%3Dencoded%3Dabc",
            "file:///sdcard/Comics"
        ).forEach { address -> assertThat(address.toUri().folderName()).isNull() }
    }

    @Test
    fun `a message never shows the address of a folder without a name`() {
        assertThat(context.folderLabel("content://cloud.example/tree/x%3Ay".toUri())).isEqualTo("chosen folder")
        assertThat(context.folderLabel("$STORAGE/tree/primary%3AComics".toUri())).isEqualTo("Comics")
    }

    @Test
    fun `a folder's place names the storage and every folder on the way`() {
        mapOf(
            "primary%3AComics" to "Internal storage / Comics",
            "primary%3ADownload%2FComics%2F" to "Internal storage / Download / Comics",
            "primary%3A" to "Internal storage",
            "home%3AComics" to "Internal storage / Documents / Comics",
            "B298-AD8E%3AComics" to "External storage / Comics",
            "B298-AD8E%3A" to "External storage"
        ).forEach { (id, place) -> assertThat(context.folderLocation("$STORAGE/tree/$id".toUri())).isEqualTo(place) }
        assertThat(context.folderLocation("content://cloud.example/tree/x%3Ay".toUri())).isNull()
    }

    private companion object {
        const val STORAGE = "content://com.android.externalstorage.documents"
    }
}
