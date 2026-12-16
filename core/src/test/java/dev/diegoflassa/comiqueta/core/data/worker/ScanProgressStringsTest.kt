package dev.diegoflassa.comiqueta.core.data.worker

import android.content.res.Resources
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.R
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The scan's progress text as each locale folder renders it: each count takes its own grammatical number, and the two
 * notification sentences take both fragments, so a folder with a wrong placeholder fails here and not on a phone.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScanProgressStringsTest {

    private val resources: Resources
        get() = ApplicationProvider.getApplicationContext<android.content.Context>().resources

    @Test
    @Config(qualifiers = "en-rUS")
    fun `English counts files and comics separately`() = assertScanText(
        file = "file",
        files = "files",
        comic = "comic",
        comics = "comics",
        detail = "Processing",
        noName = "Scanning"
    )

    @Test
    @Config(qualifiers = "de-rDE")
    fun `German counts files and comics separately`() = assertScanText(
        file = "Datei",
        files = "Dateien",
        comic = "Comic",
        comics = "Comics",
        detail = "Verarbeitung",
        noName = "Scan"
    )

    @Test
    @Config(qualifiers = "es-rES")
    fun `Spanish counts files and comics separately`() {
        assertScanText(
            file = "archivo",
            files = "archivos",
            comic = "cómic",
            comics = "cómics",
            detail = "Procesando",
            noName = "Escaneo"
        )
        assertMillions(files = "archivos", comics = "cómics")
    }

    @Test
    @Config(qualifiers = "pt-rBR")
    fun `Brazilian Portuguese counts files and comics separately`() {
        assertScanText(
            file = "arquivo",
            files = "arquivos",
            comic = "quadrinho",
            comics = "quadrinhos",
            detail = "Processando",
            noName = "Varredura"
        )
        // Android follows CLDR, which counts zero as singular here
        assertThat(comicsText(0)).isEqualTo("0 quadrinho")
        assertMillions(files = "arquivos", comics = "quadrinhos")
    }

    @Test
    @Config(qualifiers = "pt-rPT")
    fun `Portuguese outside Brazil counts files and comics separately`() {
        assertScanText(
            file = "arquivo",
            files = "arquivos",
            comic = "quadrinho",
            comics = "quadrinhos",
            detail = "Processando",
            noName = "Varredura"
        )
        assertMillions(files = "arquivos", comics = "quadrinhos")
    }

    // CLDR gives Spanish and Portuguese a form of their own for round millions
    private fun assertMillions(files: String, comics: String) {
        assertThat(filesText(1, 1_000_000)).isEqualTo("1/1000000 de $files")
        assertThat(comicsText(1_000_000)).isEqualTo("1000000 de $comics")
    }

    private fun filesText(processed: Int, total: Int) =
        resources.getQuantityString(R.plurals.common_scan_files_progress, total, processed, total)

    private fun comicsText(count: Int) =
        resources.getQuantityString(R.plurals.common_scan_comics_count, count, count)

    private fun assertScanText(
        file: String,
        files: String,
        comic: String,
        comics: String,
        detail: String,
        noName: String
    ) {
        assertThat(filesText(1, 1)).isEqualTo("1/1 $file")
        assertThat(filesText(2, 3)).isEqualTo("2/3 $files")
        assertThat(comicsText(1)).isEqualTo("1 $comic")
        assertThat(comicsText(2)).isEqualTo("2 $comics")
        assertThat(resources.getString(R.string.scanning_progress_detail, "a.cbz", filesText(2, 3), comicsText(1)))
            .isEqualTo("$detail: a.cbz (2/3 $files, 1 $comic)")
        assertThat(resources.getString(R.string.scanning_progress_no_name, filesText(2, 3), comicsText(1)))
            .isEqualTo("$noName: 2/3 $files, 1 $comic")
    }
}
