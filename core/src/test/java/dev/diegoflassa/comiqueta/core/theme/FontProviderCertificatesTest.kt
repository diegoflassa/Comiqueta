package dev.diegoflassa.comiqueta.core.theme

import android.content.Context
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.R
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

/**
 * The certificates Google Play services is checked against before the app takes a downloadable font from it. A
 * `<string-array>` written without `<item>` compiles to an empty array: no provider ever matches it, and the font is
 * never loaded.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FontProviderCertificatesTest {

    private val resources = ApplicationProvider.getApplicationContext<Context>().resources

    @Test
    fun `the provider is checked against the development and the production certificate`() {
        val sets = resources.obtainTypedArray(R.array.comiqueta_fonts_certs)
        val setIds = List(sets.length()) { sets.getResourceId(it, 0) }
        sets.recycle()

        assertThat(setIds).containsExactly(R.array.comiqueta_fonts_certs_dev, R.array.comiqueta_fonts_certs_prod)
        setIds.forEach { id ->
            val encoded = resources.getStringArray(id)
            assertThat(encoded).isNotEmpty()
            encoded.forEach { assertThat(decode(it).subjectX500Principal.name).isNotEmpty() }
        }
    }

    private fun decode(encoded: String): X509Certificate = CertificateFactory.getInstance("X.509")
        .generateCertificate(ByteArrayInputStream(Base64.decode(encoded, Base64.DEFAULT))) as X509Certificate
}
