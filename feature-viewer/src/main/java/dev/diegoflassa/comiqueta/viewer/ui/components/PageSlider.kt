package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerScreenTestTags
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import dev.diegoflassa.comiqueta.viewer.ui.firstPageOf
import dev.diegoflassa.comiqueta.viewer.ui.spreadCount
import dev.diegoflassa.comiqueta.viewer.ui.spreadOf
import kotlin.math.roundToInt

/**
 * Anywhere in the comic in one gesture, with where that is beside it. Dragging changes the number only; the page is
 * asked for once, on release. Two pages to a spread, a step is a spread. A comic of one step has no slider. The slider
 * runs the way the comic is read; the number beside it is written the same way for both.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PageSlider(uiState: ViewerUIState, onPageSelected: (Int) -> Unit, modifier: Modifier = Modifier) {
    val isByTwos = uiState.isDoublePageMode
    val stops = if (isByTwos) spreadCount(uiState.pageCount) else uiState.pageCount
    val position = if (isByTwos) spreadOf(uiState.currentPage) else uiState.currentPage
    // Where the finger has taken it, while it is there
    var dragged by remember(uiState.comicPath, isByTwos) { mutableStateOf<Int?>(null) }
    val shown = dragged ?: position
    val label = pageLabel(if (isByTwos) firstPageOf(shown) else shown, uiState.pageCount, isByTwos)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
    ) {
        if (stops > 1) {
            val description = stringResource(R.string.viewer_components_page_slider_desc)
            val place = Modifier
                .weight(1f)
                .testTag(ViewerScreenTestTags.PAGE_SLIDER)
                .semantics {
                    contentDescription = description
                    stateDescription = label
                }
            // The slider alone: in a right-to-left text direction "12 / 180" would be drawn "180 / 12"
            InReadingDirection(uiState.readingDirection) {
                SteppedSlider(
                    stop = shown,
                    stops = stops,
                    onDrag = { dragged = it },
                    // §19 exempt: a release goes to its page, and a second release there asks for nothing
                    onRelease = {
                        val target = dragged
                        dragged = null
                        if (target != null && target != position) {
                            onPageSelected(if (isByTwos) firstPageOf(target) else target)
                        }
                    },
                    modifier = place
                )
            }
        }
        Text(
            text = label,
            style = ComiquetaTheme.typography.typography.bodyMedium,
            color = ReaderColors.viewerBarTextSecondary,
            modifier = Modifier.testTag(ViewerScreenTestTags.PAGE_NUMBER)
        )
    }
}

/**
 * A slider with one stop to each of [stops], for a screen reader and the keys, and no dot drawn for them. The state is
 * held here because only the state-based slider takes a track, and the track is what leaves the dots out.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SteppedSlider(stop: Int, stops: Int, onDrag: (Int) -> Unit, onRelease: () -> Unit, modifier: Modifier) {
    val state = remember(stops) {
        SliderState(value = stop.toFloat(), steps = stops - 2, trackRange = 0f..(stops - 1).toFloat())
    }
    state.value = stop.toFloat()
    val colors = SliderDefaults.colors(
        thumbColor = ReaderColors.viewerBarText,
        activeTrackColor = ReaderColors.viewerBarText,
        inactiveTrackColor = ReaderColors.viewerSliderRest
    )
    Slider(
        state = state,
        onValueChange = { onDrag(it.roundToInt()) },
        onValueChangeFinished = onRelease,
        colors = colors,
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                colors = colors,
                drawStopIndicator = null,
                drawTick = { _, _ -> }
            )
        },
        modifier = modifier
    )
}

/** "12 / 180", or "12-13 / 180" for the two pages of a spread; [page] is the first one shown, counted from 0. */
@Composable
private fun pageLabel(page: Int, pageCount: Int, isByTwos: Boolean): String =
    if (isByTwos && page + 1 < pageCount) {
        stringResource(R.string.viewer_components_page_range_format, page + 1, page + 2, pageCount)
    } else {
        stringResource(R.string.page_count_format, page + 1, pageCount)
    }

// region Previews
@Preview(name = "PageSlider · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", backgroundColor = 0xFF141313)
@Preview(name = "PageSlider · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240", backgroundColor = 0xFF141313)
@Composable
private fun PageSliderPreview() {
    ComiquetaThemeContent {
        PageSlider(uiState = ViewerUIState(pageCount = 180, currentPage = 11), onPageSelected = {})
    }
}

@Preview(name = "PageSlider · Two pages · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", backgroundColor = 0xFF141313)
@Composable
private fun PageSliderTwoPagesPreview() {
    ComiquetaThemeContent {
        PageSlider(
            uiState = ViewerUIState(pageCount = 180, currentPage = 11, readingMode = ReadingMode.DOUBLE),
            onPageSelected = {}
        )
    }
}
// endregion
