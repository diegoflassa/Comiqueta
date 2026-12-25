package dev.diegoflassa.comiqueta.core.navigation

import android.os.Bundle
import android.os.Parcel
import androidx.core.net.toUri
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The back stack survives the trip through an Activity's saved state, which Android writes out of the app's process. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackStackStateTest {

    @Test
    fun `every screen comes back, the comic with its address`() {
        val backStack = listOf(
            Screen.Home,
            Screen.Catalog,
            Screen.Bookmark,
            Screen.Favorites,
            Screen.Settings,
            Screen.Categories,
            Screen.Statistics,
            Screen.Viewer("content://comics/tree/A%20B/document/A%20B%2FIssue%20%231.cbz".toUri()),
        )

        assertThat(backStack.toSavedState().throughAParcel().toBackStack()).isEqualTo(backStack)
    }

    @Test
    fun `a state that holds no back stack is refused`() {
        assertThrows(Exception::class.java) { Bundle().toBackStack() }
    }

    private fun Bundle.throughAParcel(): Bundle {
        val written = Parcel.obtain()
        val read = Parcel.obtain()
        try {
            written.writeBundle(this)
            val bytes = written.marshall()
            read.unmarshall(bytes, 0, bytes.size)
            read.setDataPosition(0)
            return checkNotNull(read.readBundle(Screen::class.java.classLoader))
        } finally {
            written.recycle()
            read.recycle()
        }
    }
}
