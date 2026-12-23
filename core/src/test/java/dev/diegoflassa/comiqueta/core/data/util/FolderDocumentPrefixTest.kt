package dev.diegoflassa.comiqueta.core.data.util

import android.net.Uri
import android.provider.DocumentsContract
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * [FolderDocumentPrefix]: the one text every comic scanned through a monitored folder starts with (KI-08). It is
 * rebuilt from the folder's authority and tree id with the framework's own builders, so a stored folder written in
 * another encoding, or a document URI under the tree, still gives the prefix the comics' paths carry.
 *
 * Runs on Robolectric because `Uri` and `DocumentsContract` are framework classes. The SDK is pinned one below
 * `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FolderDocumentPrefixTest {

    @Test
    fun `a tree URI gives the prefix of its documents`() {
        val prefix = FolderDocumentPrefix.of(Uri.parse("$PICKER/tree/primary%3AComics"))

        assertThat(prefix).isEqualTo("$PICKER/tree/primary%3AComics/document/")
    }

    @Test
    fun `a document URI under the tree gives the same prefix`() {
        val tree = FolderDocumentPrefix.of(Uri.parse("$PICKER/tree/primary%3AComics"))

        val document = FolderDocumentPrefix.of(
            Uri.parse("$PICKER/tree/primary%3AComics/document/primary%3AComics%2FAkira.cbz")
        )

        assertThat(document).isEqualTo(tree)
    }

    @Test
    fun `the prefix is in the encoding the paths are built in`() {
        val upper = FolderDocumentPrefix.of(Uri.parse("$PICKER/tree/primary%3AComics"))

        val lower = FolderDocumentPrefix.of(Uri.parse("$PICKER/tree/primary%3aComics"))

        assertThat(lower).isEqualTo(upper)
    }

    @Test
    fun `a folder with a space or a slash in its name is encoded as the paths are`() {
        val treeId = "primary:My Comics/Marvel"
        val tree = DocumentsContract.buildTreeDocumentUri(AUTHORITY, treeId)
        val comic = DocumentsContract.buildDocumentUriUsingTree(tree, "$treeId/Akira 01.cbz")

        val prefix = FolderDocumentPrefix.of(tree)

        assertThat(prefix).isEqualTo(tree.toString() + "/document/")
        assertThat(comic.toString()).startsWith(prefix)
        assertThat(FolderDocumentPrefix.of(comic)).isEqualTo(prefix)
    }

    @Test
    fun `a URI that is not a tree is refused`() {
        listOf("$PICKER/document/primary%3AComics", "http://example.com/comics/akira.cbz").forEach { text ->
            assertThrows(text, IllegalArgumentException::class.java) { FolderDocumentPrefix.of(Uri.parse(text)) }
        }
    }

    @Test
    fun `two authorities do not share a prefix`() {
        val storage = FolderDocumentPrefix.of(Uri.parse("$PICKER/tree/primary%3AComics"))
        val cloud = FolderDocumentPrefix.of(Uri.parse("content://com.example.cloud.documents/tree/primary%3AComics"))

        assertThat(cloud).isNotEqualTo(storage)
        assertThat(cloud).doesNotContain(AUTHORITY)
        assertThat(storage).doesNotContain("com.example.cloud.documents")
    }

    private companion object {
        const val AUTHORITY = "com.android.externalstorage.documents"
        const val PICKER = "content://$AUTHORITY"
    }
}
