package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImportContacts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.AuthorStat
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardBorder
import dev.diegoflassa.comiqueta.core.theme.comiquetaCardColors
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.stats.StatisticsScreenTestTags

@Composable
internal fun SummarySection(stats: CollectionStats) {
    StatSection(title = stringResource(R.string.stats_summary_title)) {
        StatRow(
            label = stringResource(R.string.stats_total_comics),
            value = stats.totalComics,
            icon = Icons.AutoMirrored.Filled.LibraryBooks,
            valueTag = StatisticsScreenTestTags.TOTAL_COMICS_VALUE
        )
        StatRow(stringResource(R.string.stats_read_comics), stats.readComics, Icons.Default.ImportContacts)
        StatRow(stringResource(R.string.stats_in_progress_comics), stats.inProgressComics, Icons.AutoMirrored.Filled.MenuBook)
        StatRow(stringResource(R.string.stats_unread_comics), stats.unreadComics, Icons.AutoMirrored.Filled.LibraryBooks)
        StatRow(stringResource(R.string.stats_favorite_comics), stats.favoriteComics, Icons.Default.Favorite)
        StatRow(stringResource(R.string.stats_total_categories), stats.totalCategories, Icons.Default.Category)
    }
}

/** Each format with its count and, under it, a bar for its share of the library. */
@Composable
internal fun FormatsSection(stats: CollectionStats) {
    val formats = listOf(
        "CBZ" to stats.cbzCount,
        "CBR" to stats.cbrCount,
        "CB7" to stats.cb7Count,
        "CBT" to stats.cbtCount,
        "PDF" to stats.pdfCount
    )
    val total = formats.sumOf { it.second }
    StatSection(title = stringResource(R.string.stats_formats_title)) {
        formats.forEach { (format, count) -> FormatRow(format, count, total) }
    }
}

@Composable
internal fun LastScanSection(stats: CollectionStats) {
    StatSection(title = stringResource(R.string.stats_last_scan_title)) {
        StatRow(stringResource(R.string.stats_last_scan_files_seen), stats.lastScanTotalFiles, Icons.Default.History)
        StatRow(stringResource(R.string.stats_last_scan_processed), stats.lastScanProcessedComics, Icons.Default.History)
    }
}

@Composable
internal fun TopAuthorsSection(authors: List<AuthorStat>) {
    StatSection(title = stringResource(R.string.stats_top_authors_title)) {
        authors.forEach { author -> StatRow(author.name, author.count, Icons.Default.Person) }
    }
}

@Composable
private fun StatSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = comiquetaCardColors(),
        border = comiquetaCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = ComiquetaTheme.typography.typography.titleMedium,
                color = ComiquetaTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = ComiquetaTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

/** A label and its figure, read out as one. */
@Composable
private fun StatRow(label: String, value: Int, icon: ImageVector, valueTag: String? = null) {
    StatLine(
        label = label,
        value = value,
        modifier = Modifier
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 4.dp),
        icon = icon,
        valueModifier = if (valueTag == null) Modifier else Modifier.testTag(valueTag)
    )
}

/** One spoken item: the format, its count and its share. */
@Composable
private fun FormatRow(format: String, count: Int, total: Int) {
    Column(
        modifier = Modifier
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 4.dp)
    ) {
        StatLine(label = format, value = count)
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else count.toFloat() / total },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(4.dp),
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}

@Composable
private fun StatLine(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    valueModifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = ComiquetaTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = ComiquetaTheme.typography.typography.bodyLarge,
            color = ComiquetaTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value.toString(),
            modifier = valueModifier,
            style = ComiquetaTheme.typography.typography.bodyLarge,
            color = ComiquetaTheme.colorScheme.onSurface
        )
    }
}

// region Previews
@Preview(name = "FormatsSection · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "FormatsSection · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun FormatsSectionPreview() {
    ComiquetaThemeContent {
        Surface { FormatsSection(CollectionStats(cbzCount = 260, cbrCount = 120, pdfCount = 32)) }
    }
}
// endregion
