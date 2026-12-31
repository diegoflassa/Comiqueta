package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.AuthorStat
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.core.ui.adaptive.rememberWindowLayout
import dev.diegoflassa.comiqueta.core.ui.widgets.ReadableWidth
import dev.diegoflassa.comiqueta.core.ui.widgets.ReadableWidths
import dev.diegoflassa.comiqueta.home.ui.stats.StatisticsScreenTestTags

private val cardGap = 12.dp
private const val MOST_COLUMNS = 3

@Composable
internal fun StatisticsContent(
    stats: CollectionStats,
    modifier: Modifier = Modifier,
    windowLayout: WindowLayout = LocalWindowLayout.current
) {
    ReadableWidth(
        maxWidth = ReadableWidths.grid,
        modifier = modifier
            .fillMaxSize()
            .testTag(StatisticsScreenTestTags.CONTENT)
            .verticalScroll(rememberScrollState())
    ) {
        StatisticsCards(stats, windowLayout, Modifier.padding(windowLayout.sideMargin))
    }
}

/** The cards in their reading order, in rows of as many as the window takes. */
@Composable
private fun StatisticsCards(stats: CollectionStats, windowLayout: WindowLayout, modifier: Modifier) {
    val cards = buildList<@Composable () -> Unit> {
        add { SummarySection(stats) }
        add { FormatsSection(stats) }
        add { LastScanSection(stats) }
        if (stats.topAuthors.isNotEmpty()) add { TopAuthorsSection(stats.topAuthors) }
    }
    val columns = columnsFor(windowLayout)
    val hinge = (windowLayout.fold as? Fold.Book)?.hinge
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(cardGap)) {
        cards.chunked(columns).forEach { row ->
            if (hinge == null) {
                EvenRow(row, columns)
            } else {
                RowAtHinge(row, hinge, windowLayout.sideMargin)
            }
        }
    }
}

/** One column up to 599 dp, two from 600, three from 1200; a hinge running down the window makes two. */
private fun columnsFor(windowLayout: WindowLayout): Int = when {
    windowLayout.fold is Fold.Book -> 2
    windowLayout.widthClass == WidthClass.COMPACT -> 1
    windowLayout.widthClass < WidthClass.LARGE -> 2
    else -> MOST_COLUMNS
}

@Composable
private fun EvenRow(row: List<@Composable () -> Unit>, columns: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(cardGap)) {
        row.forEach { card -> Box(Modifier.weight(1f)) { card() } }
        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
    }
}

/** A card on each side of [hinge], [margin] clear of it. */
@Composable
private fun RowAtHinge(row: List<@Composable () -> Unit>, hinge: IntRect, margin: Dp) {
    var rowLeft by remember { mutableFloatStateOf(0f) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { rowLeft = it.positionInWindow().x }
    ) {
        val (beforeHinge, hingeWidth) = with(LocalDensity.current) {
            (hinge.left - rowLeft).toDp() to hinge.width.toDp()
        }
        Box(Modifier.width((beforeHinge - margin).coerceAtLeast(0.dp))) { row.first()() }
        Spacer(Modifier.width(hingeWidth + margin * 2))
        Box(Modifier.weight(1f)) { row.getOrNull(1)?.invoke() }
    }
}

// region Previews
private val previewStats = CollectionStats(
    totalComics = 412,
    readComics = 180,
    cbzCount = 260,
    cbrCount = 120,
    pdfCount = 32,
    topAuthors = listOf(AuthorStat(name = "Alan Moore", count = 14))
)

@Preview(name = "StatisticsContent · Data · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "StatisticsContent · Data · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun StatisticsContentDataPreview() {
    ComiquetaThemeContent {
        Surface { StatisticsContent(stats = previewStats, windowLayout = rememberWindowLayout()) }
    }
}
// endregion
