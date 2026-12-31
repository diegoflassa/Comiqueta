package dev.diegoflassa.comiqueta.core.ui.sound

import android.content.Context
import android.media.SoundPool
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val WAV_HEADER_BYTES = 44
private const val WAV_BYTES_PER_SECOND_AT = 28

/** The page-turn sound: how loud it plays, and that the recording shipped stays short and small. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PageTurnSoundTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `it plays at the chosen share of the system volume`() {
        val sound = SoundPoolPageTurnSound(context)

        sound.play(40)

        val played = shadowOf(sound.pool).getResourcePlaybacks(R.raw.page_flip).single()
        assertThat(listOf(played.leftVolume, played.rightVolume)).containsExactly(0.4f, 0.4f)
        sound.release()
    }

    @Test
    fun `the audio is held while the sound is on and released when it is turned off`() {
        val pool: SoundPool = mock()
        var enabled by mutableStateOf(true)
        composeRule.setContent { rememberPageTurnSound(enabled) { pool } }
        composeRule.waitForIdle()
        verify(pool, never()).release()

        enabled = false
        composeRule.waitForIdle()

        verify(pool).release()
    }

    @Test
    fun `the recording is under one second and 50 KB`() {
        val bytes = context.resources.openRawResource(R.raw.page_flip).use { it.readBytes() }
        val bytesPerSecond = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getInt(WAV_BYTES_PER_SECOND_AT)

        assertThat(bytes.size).isLessThan(50 * 1024)
        assertThat((bytes.size - WAV_HEADER_BYTES).toFloat() / bytesPerSecond).isLessThan(1f)
    }
}
