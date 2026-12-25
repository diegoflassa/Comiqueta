package dev.diegoflassa.comiqueta.viewer.data

import android.app.Application
import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.DocumentsContract
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/**
 * What a comic that cannot be read leaves in a release log and in a crash report: the exception's own text, which no
 * redaction reaches. It says what went wrong, and never which comic.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GetComicInfoUseCaseFailureTest {

    private val application: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun `an unsupported file is named by its type only`() {
        val failure = failureOf("Akira.docx", mock())

        assertThat(messagesOf(failure).filter { "docx" in it }).isNotEmpty()
        assertNamesNoComic(failure)
    }

    @Test
    fun `a file that cannot be read is not named`() {
        val unreadable = mock<OpenComic> { on { open<Any>(any(), any()) } doThrow IllegalStateException("not an archive") }

        assertNamesNoComic(failureOf("Akira.cbz", unreadable))
    }

    private fun assertNamesNoComic(failure: IOException) {
        assertThat(messagesOf(failure).filter { "Akira" in it || AUTHORITY in it }).isEmpty()
    }

    /** Every message in the chain: a stack trace prints them all, and coroutines add a link of their own. */
    private fun messagesOf(failure: Throwable) = generateSequence(failure) { it.cause }.map { it.message.orEmpty() }.toList()

    private fun failureOf(fileName: String, openComic: OpenComic): IOException {
        FileNameProvider.fileName = fileName
        Robolectric.setupContentProvider(FileNameProvider::class.java, AUTHORITY)
        val useCase = GetComicInfoUseCase(application, mock(), openComic)
        return assertThrows(IOException::class.java) {
            runTest { useCase(Uri.parse("content://$AUTHORITY/document/Akira")) }
        }
    }

    /** Answers any query with one document's name, as a storage provider does. */
    class FileNameProvider : ContentProvider() {
        override fun onCreate() = true
        override fun getType(uri: Uri): String? = null
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?) = 0
        override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?) = 0
        override fun query(
            uri: Uri,
            projection: Array<String>?,
            selection: String?,
            selectionArgs: Array<String>?,
            sortOrder: String?
        ): Cursor = MatrixCursor(arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME)).apply { addRow(arrayOf(fileName)) }

        companion object {
            var fileName = ""
        }
    }

    private companion object {
        const val AUTHORITY = "comics.test"
    }
}
