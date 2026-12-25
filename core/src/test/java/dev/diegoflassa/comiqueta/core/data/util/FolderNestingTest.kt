package dev.diegoflassa.comiqueta.core.data.util

import android.net.Uri
import android.provider.DocumentsContract
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Which picked folders are inside which, told from the ids the system's storage provider gives them. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FolderNestingTest {

    private val comics = tree("primary:Comics")
    private val marvel = tree("primary:Comics/Marvel")

    @Test
    fun `a folder is inside its parent and inside the root of its storage`() {
        assertThat(FolderNesting.isInside(marvel, comics)).isTrue()
        assertThat(FolderNesting.isInside(marvel, tree("primary:"))).isTrue()
    }

    @Test
    fun `a folder is not inside itself, its child, or one whose name only starts the same`() {
        assertThat(FolderNesting.isInside(comics, comics)).isFalse()
        assertThat(FolderNesting.isInside(comics, marvel)).isFalse()
        assertThat(FolderNesting.isInside(tree("primary:Comics old"), comics)).isFalse()
    }

    @Test
    fun `a folder is not inside one of another storage or another app`() {
        assertThat(FolderNesting.isInside(tree("1234-ABCD:Comics/Marvel"), comics)).isFalse()
        assertThat(FolderNesting.isInside(tree("primary:Comics/Marvel", "com.example.cloud"), comics)).isFalse()
    }

    @Test
    fun `an address that is no folder is inside nothing`() {
        val noFolder = Uri.parse("content://fake/uri")

        assertThat(FolderNesting.isInside(noFolder, comics)).isFalse()
        assertThat(FolderNesting.idsInside(noFolder, listOf(marvel.toString()))).isEmpty()
    }

    @Test
    fun `the documents under a folder are known by any address of them`() {
        val inside = FolderNesting.idsInside(comics, listOf(comics, marvel, tree("primary:Other")).map { it.toString() })

        assertThat(inside).containsExactly("primary:Comics/Marvel")
        assertThat(FolderNesting.isOneOf(document("primary:Comics/Marvel"), inside)).isTrue()
        assertThat(FolderNesting.isOneOf(document("primary:Comics/DC"), inside)).isFalse()
        assertThat(FolderNesting.isUnder(document("primary:Comics/Marvel/X-Men.cbz"), inside)).isTrue()
        assertThat(FolderNesting.isUnder(document("primary:Comics/Marvel.cbz"), inside)).isFalse()
    }

    private fun tree(id: String, authority: String = STORAGE): Uri = DocumentsContract.buildTreeDocumentUri(authority, id)

    private fun document(id: String): Uri = DocumentsContract.buildDocumentUriUsingTree(comics, id)

    private companion object {
        const val STORAGE = "com.android.externalstorage.documents"
    }
}
