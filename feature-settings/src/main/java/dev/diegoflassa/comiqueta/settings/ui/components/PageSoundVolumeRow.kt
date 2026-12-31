package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.sound.PageTurnSound
import dev.diegoflassa.comiqueta.core.ui.sound.rememberPageTurnSound
import dev.diegoflassa.comiqueta.settings.R
import kotlin.math.roundToInt

private const val VOLUME_STEP = 10

/** The stops between the two ends of the slider, one every [VOLUME_STEP] percent. */
private const val STOPS_BETWEEN_ENDS =
    (ViewerPreferences.MAX_PAGE_FLIP_SOUND_VOLUME - ViewerPreferences.MIN_PAGE_FLIP_SOUND_VOLUME) / VOLUME_STEP - 1

/**
 * How loud the page-turn sound is, off while the sound is. Letting go of the slider saves the level and plays the
 * sound at it, so that it is chosen by ear.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PageSoundVolumeRow(
    percent: Int,
    enabled: Boolean,
    onChosen: (Int) -> Unit,
    sound: PageTurnSound = rememberPageTurnSound(enabled)
) {
    val title = stringResource(R.string.settings_page_flip_sound_volume_title)
    var position by remember(percent) { mutableFloatStateOf(percent.toFloat()) }
    // Only the state-based slider is not deprecated; the level shown beside it is the one it is set to
    val slider = remember {
        SliderState(
            value = percent.toFloat(),
            steps = STOPS_BETWEEN_ENDS,
            trackRange = ViewerPreferences.MIN_PAGE_FLIP_SOUND_VOLUME.toFloat()..
                ViewerPreferences.MAX_PAGE_FLIP_SOUND_VOLUME.toFloat()
        )
    }
    slider.value = position
    ListItem(
        colors = settingsRowColors(),
        trailingContent = { Text(stringResource(R.string.settings_page_flip_sound_volume_value, position.roundToInt())) },
        supportingContent = {
            Slider(
                state = slider,
                onValueChange = { position = it },
                // §19 exempt: a level, not a command - choosing it again only saves and sounds the same level
                onValueChangeFinished = {
                    val chosen = position.roundToInt()
                    sound.play(chosen)
                    onChosen(chosen)
                },
                enabled = enabled,
                modifier = Modifier.semantics { contentDescription = title }
            )
        }
    ) { Text(title) }
}

// region Previews
@Preview(name = "PageSoundVolumeRow · On · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PageSoundVolumeRow · On · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun PageSoundVolumeRowOnPreview() {
    ComiquetaThemeContent {
        PageSoundVolumeRow(percent = ViewerPreferences.DEFAULT_PAGE_FLIP_SOUND_VOLUME, enabled = true, onChosen = {})
    }
}

@Preview(name = "PageSoundVolumeRow · Off · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "PageSoundVolumeRow · Off · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun PageSoundVolumeRowOffPreview() {
    ComiquetaThemeContent {
        PageSoundVolumeRow(percent = ViewerPreferences.DEFAULT_PAGE_FLIP_SOUND_VOLUME, enabled = false, onChosen = {})
    }
}
// endregion
