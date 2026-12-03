package com.ysn4irix.tpb.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ysn4irix.tpb.domain.model.SearchMode
import com.ysn4irix.tpb.domain.model.Torrent
import com.ysn4irix.tpb.ui.TpbUiState
import com.ysn4irix.tpb.ui.TvSubMode
import java.util.Locale

@Composable
fun SearchScreen(
    uiState: TpbUiState,
    onRunSearch: () -> Unit,
    onQuickLaunchSearch: (String, SearchMode) -> Unit,
    onCancelSearch: () -> Unit,
    onSelectRecommended: () -> Unit,
    onOpenFilters: () -> Unit,
    onToggleEpisodeRelease: (Int, String) -> Unit,
    onToggleListRelease: (String) -> Unit,
    onQuickOpenMagnet: (Torrent) -> Unit,
    onSelectVisibleList: () -> Unit,
    onInspectFiles: (Torrent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
    ) {
        when {
            uiState.isSearching -> {
                ThumbAnchoredContainer {
                    SearchLoadingPanel(
                        query = uiState.query,
                        elapsedSec = uiState.searchElapsedSec,
                        onCancel = onCancelSearch,
                    )
                }
            }

            uiState.searchError != null -> {
                ThumbAnchoredContainer {
                    SearchMessageCard(
                        title = "Search Failed",
                        subtitle = uiState.searchError,
                        isError = true,
                        actionLabel = "Retry Search",
                        onAction = onRunSearch,
                    )
                }
            }

            !uiState.hasSearched -> {
                ThumbAnchoredContainer {
                    QuickLaunchSection(
                        uiState = uiState,
                        onQuickLaunchSearch = onQuickLaunchSearch,
                    )
                    SearchMessageCard(
                        title = "TPB / Apibay Mobile",
                        subtitle = "Search from the thumb dock below. Tap the bolt icon on any release to grab its magnet in 1 tap, or open Filters for seasons & quality.",
                    )
                }
            }

            uiState.rawResults.isEmpty() -> {
                ThumbAnchoredContainer {
                    SearchMessageCard(
                        title = "No Results Found",
                        subtitle = "No releases found on Apibay for '${uiState.activeSearchQuery}'.",
                        actionLabel = "Adjust Filters",
                        onAction = onOpenFilters,
                    )
                }
            }

            uiState.mode == SearchMode.TV &&
                uiState.tvSubMode == TvSubMode.EPISODES &&
                uiState.episodeVariantsMap.isNotEmpty() -> {
                TvEpisodeFeed(
                    uiState = uiState,
                    onSelectRecommended = onSelectRecommended,
                    onOpenFilters = onOpenFilters,
                    onToggleEpisodeRelease = onToggleEpisodeRelease,
                    onQuickOpenMagnet = onQuickOpenMagnet,
                    onInspectFiles = onInspectFiles,
                    modifier = Modifier.weight(1f),
                )
            }

            else -> {
                ReleaseListSection(
                    torrents = uiState.filteredReleaseList,
                    textFilter = uiState.listTextFilter,
                    qualityFilter = uiState.listQualityFilter,
                    sortOption = uiState.listSort,
                    selectedIds = uiState.selectedIds,
                    onSelectVisible = onSelectVisibleList,
                    onOpenFilters = onOpenFilters,
                    onToggleRelease = onToggleListRelease,
                    onQuickOpenMagnet = onQuickOpenMagnet,
                    onInspectFiles = onInspectFiles,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ThumbAnchoredContainer(
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom),
    ) {
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickLaunchSection(
    uiState: TpbUiState,
    onQuickLaunchSearch: (String, SearchMode) -> Unit,
) {
    val bookmarks = uiState.bookmarks.take(4)
    val recent = uiState.history.take(4)
    if (bookmarks.isEmpty() && recent.isEmpty()) return

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (bookmarks.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Bookmarks,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Pinned Queries",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    bookmarks.forEach { item ->
                        QuickQueryChip(
                            label = item.title,
                            modeLabel = item.mode.label,
                            accent = true,
                            onClick = { onQuickLaunchSearch(item.title, item.mode) },
                        )
                    }
                }
            }

            if (recent.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Recent Searches",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    recent.forEach { entry ->
                        QuickQueryChip(
                            label = entry.query,
                            modeLabel = entry.mode.label,
                            accent = false,
                            onClick = { onQuickLaunchSearch(entry.query, entry.mode) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickQueryChip(
    label: String,
    modeLabel: String,
    accent: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (accent) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (accent) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (accent) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = modeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TvEpisodeFeed(
    uiState: TpbUiState,
    onSelectRecommended: () -> Unit,
    onOpenFilters: () -> Unit,
    onToggleEpisodeRelease: (Int, String) -> Unit,
    onQuickOpenMagnet: (Torrent) -> Unit,
    onInspectFiles: (Torrent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val seasonPart = uiState.selectedSeason?.let { "S${it.toString().padStart(2, '0')}" } ?: "All"
        val variantPart = uiState.selectedVariantTag?.takeIf { it != "all" } ?: "All editions"
        FeedContextStrip(
            summaryText = "$seasonPart · $variantPart · ${uiState.tvPreferredQuality} · ${uiState.episodeVariantsMap.size} ep",
            primaryActionLabel = "Select Recommended",
            onPrimaryAction = onSelectRecommended,
            onOpenFilters = onOpenFilters,
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            uiState.episodeVariantsMap.entries.sortedBy { it.key }.forEach { (epNum, variants) ->
                val epBadge = "E${epNum.toString().padStart(2, '0')}"
                items(
                    items = variants,
                    key = { variant -> "ep-$epNum-${variant.id}" },
                ) { variant ->
                    val isTopRecommended = variant == variants.firstOrNull()
                    ReleaseCard(
                        torrent = variant,
                        selected = variant.id in uiState.selectedIds,
                        recommended = isTopRecommended,
                        episodeTag = epBadge,
                        onToggleSelect = { onToggleEpisodeRelease(epNum, variant.id) },
                        onQuickOpenMagnet = { onQuickOpenMagnet(variant) },
                        onInspectFiles = { onInspectFiles(variant) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchLoadingPanel(
    query: String,
    elapsedSec: Double,
    onCancel: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Searching \"$query\"...",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = String.format(Locale.US, "%.1fs", elapsedSec),
                    style = MaterialTheme.typography.labelMedium.merge(
                        TextStyle(fontFeatureSettings = "tnum"),
                    ),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            LinearProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("Cancel Search")
            }
        }
    }
}

@Composable
private fun SearchMessageCard(
    title: String,
    subtitle: String,
    isError: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}
