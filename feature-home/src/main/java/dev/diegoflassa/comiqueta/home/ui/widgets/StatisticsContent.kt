package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImportContacts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.domain.model.AuthorStat
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.stats.StatisticsScreenTestTags

@Composable
internal fun StatisticsContent(stats: CollectionStats) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(ComiquetaTheme.dimen.paddingMedium.scaled())
            .testTag(StatisticsScreenTestTags.CONTENT),
        verticalArrangement = Arrangement.spacedBy(ComiquetaTheme.dimen.paddingMedium.scaled())
    ) {
        item { SummarySection(stats) }
        item { FormatsSection(stats) }
        item { LastScanSection(stats) }
        if (stats.topAuthors.isNotEmpty()) {
            item { TopAuthorsSection(stats.topAuthors) }
        }
    }
}

@Composable
private fun SummarySection(stats: CollectionStats) {
    StatSection(title = stringResource(R.string.stats_summary_title)) {
        StatRow(
            label = stringResource(R.string.stats_total_comics),
            value = stats.totalComics.toString(),
            valueModifier = Modifier.testTag(StatisticsScreenTestTags.TOTAL_COMICS_VALUE),
            icon = Icons.AutoMirrored.Filled.LibraryBooks
        )
        StatRow(
            label = stringResource(R.string.stats_read_comics),
            value = stats.readComics.toString(),
            icon = Icons.Default.ImportContacts
        )
        StatRow(
            label = stringResource(R.string.stats_in_progress_comics),
            value = stats.inProgressComics.toString(),
            icon = Icons.AutoMirrored.Filled.MenuBook
        )
        StatRow(
            label = stringResource(R.string.stats_unread_comics),
            value = stats.unreadComics.toString(),
            icon = Icons.AutoMirrored.Filled.LibraryBooks
        )
        StatRow(
            label = stringResource(R.string.stats_favorite_comics),
            value = stats.favoriteComics.toString(),
            icon = Icons.Default.Favorite
        )
        StatRow(
            label = stringResource(R.string.stats_total_categories),
            value = stats.totalCategories.toString(),
            icon = Icons.Default.Category
        )
    }
}

@Composable
private fun FormatsSection(stats: CollectionStats) {
    StatSection(title = stringResource(R.string.stats_formats_title)) {
        StatRow(label = "CBZ", value = stats.cbzCount.toString())
        StatRow(label = "CBR", value = stats.cbrCount.toString())
        StatRow(label = "CB7", value = stats.cb7Count.toString())
        StatRow(label = "CBT", value = stats.cbtCount.toString())
        StatRow(label = "PDF", value = stats.pdfCount.toString())
    }
}

@Composable
private fun LastScanSection(stats: CollectionStats) {
    StatSection(title = stringResource(R.string.stats_last_scan_title)) {
        StatRow(
            label = stringResource(R.string.stats_last_scan_files_seen),
            value = stats.lastScanTotalFiles.toString(),
            icon = Icons.Default.History
        )
        StatRow(
            label = stringResource(R.string.stats_last_scan_processed),
            value = stats.lastScanProcessedComics.toString(),
            icon = Icons.Default.History
        )
    }
}

@Composable
private fun TopAuthorsSection(authors: List<AuthorStat>) {
    StatSection(title = stringResource(R.string.stats_top_authors_title)) {
        authors.forEach { author ->
            StatRow(
                label = author.name,
                value = author.count.toString(),
                icon = Icons.Default.Person
            )
        }
    }
}

@Composable
private fun StatSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = ComiquetaTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(ComiquetaTheme.dimen.paddingMedium.scaled())) {
            Text(
                text = title,
                style = ComiquetaTheme.typography.typography.titleMedium.scaled(),
                fontWeight = FontWeight.Bold,
                color = ComiquetaTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.paddingSmall.scaled()))
            HorizontalDivider(color = ComiquetaTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(ComiquetaTheme.dimen.paddingSmall.scaled()))
            content()
        }
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueModifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = ComiquetaTheme.dimen.paddingExtraSmall.scaled()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp.scaled()),
                tint = ComiquetaTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(ComiquetaTheme.dimen.paddingMedium.scaled()))
        }
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = ComiquetaTheme.typography.typography.bodyMedium.scaled(),
            color = ComiquetaTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            modifier = valueModifier,
            style = ComiquetaTheme.typography.typography.bodyLarge.scaled(),
            fontWeight = FontWeight.Medium,
            color = ComiquetaTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(name = "StatisticsContent · Data · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "StatisticsContent · Data · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun StatisticsContentDataPreview() {
    ComiquetaThemeContent {
        StatisticsContent(
            stats = CollectionStats(
                totalComics = 412,
                readComics = 180,
                cbzCount = 260,
                topAuthors = listOf(AuthorStat(name = "Alan Moore", count = 14))
            )
        )
    }
}
