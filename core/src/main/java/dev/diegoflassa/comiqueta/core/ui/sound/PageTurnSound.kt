package dev.diegoflassa.comiqueta.core.ui.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import dev.diegoflassa.comiqueta.core.R
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger

/** The sound of a page being turned. */
fun interface PageTurnSound {
    /** Plays it once at [volumePercent] of the phone's system volume, and returns at once. */
    fun play(volumePercent: Int)

    companion object {
        val Silent = PageTurnSound { }
    }
}

/**
 * The page-turn sound while [enabled], released when the caller leaves or the sound is turned off.
 * [PageTurnSound.Silent] otherwise, and in previews, so that no audio is held for a sound that is off.
 */
@Composable
fun rememberPageTurnSound(enabled: Boolean): PageTurnSound = rememberPageTurnSound(enabled, ::interfaceSoundPool)

/** As the public one, on the pool [newPool] makes, so that a test can see it being released. */
@Composable
internal fun rememberPageTurnSound(enabled: Boolean, newPool: () -> SoundPool): PageTurnSound {
    if (!enabled || LocalInspectionMode.current) return PageTurnSound.Silent
    val context = LocalContext.current.applicationContext
    val sound = remember(context) { SoundPoolPageTurnSound(context, newPool()) }
    DisposableEffect(sound) { onDispose { sound.release() } }
    return sound
}

private fun interfaceSoundPool(): SoundPool = SoundPool.Builder()
    .setMaxStreams(1)
    .setAudioAttributes(
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
    )
    .build()

/**
 * [PageTurnSound] on a [SoundPool] of one stream. Its usage is the one of interface sounds, which the phone's silent
 * mode mutes. A turn before the recording has loaded is silent; nothing waits for it.
 */
internal class SoundPoolPageTurnSound(
    context: Context,
    internal val pool: SoundPool = interfaceSoundPool()
) : PageTurnSound {
    private val soundId: Int

    init {
        pool.setOnLoadCompleteListener { _, _, status ->
            if (status != 0) TimberLogger.logW(TAG, "[Comiqueta][PageSound] The sound did not load, status=$status")
        }
        soundId = pool.load(context, R.raw.page_flip, 1)
    }

    override fun play(volumePercent: Int) {
        val volume = volumePercent.coerceIn(0, FULL_VOLUME) / FULL_VOLUME.toFloat()
        pool.play(soundId, volume, volume, 1, 0, 1f)
    }

    fun release() = pool.release()

    private companion object {
        const val TAG = "PageTurnSound"
        const val FULL_VOLUME = 100
    }
}
