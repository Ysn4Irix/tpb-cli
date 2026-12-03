package com.ysn4irix.tpb.ui.search

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.composables.core.DragIndication
import com.composables.core.ModalBottomSheet
import com.composables.core.Scrim
import com.composables.core.Sheet
import com.composables.core.SheetDetent
import com.composables.core.rememberModalBottomSheetState
import com.ysn4irix.tpb.domain.model.SearchMode
import com.ysn4irix.tpb.ui.TpbUiState
import com.ysn4irix.tpb.ui.TvSubMode

private val TV_QUALITY_OPTIONS = listOf("Any", "1080p", "720p", "2160p", "480p")
private val LIST_QUALITY_OPTIONS = listOf("All", "2160p", "1080p", "720p", "480p")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterCockpitSheet(
    uiState: TpbUiState,
    onSelectVariantTag: (String) -> Unit,
    onSelectSeason: (Int?) -> Unit,
    onSelectTvSubMode: (TvSubMode) -> Unit,
    onSelectTvQuality: (String) -> Unit,
    onSelectRecommended: () -> Unit,
    onClearSelection: () -> Unit,
    onListTextFilterChanged: (String) -> Unit,
    onListQualityFilterChanged: (String) -> Unit,
    onCycleSort: () -> Unit,
    onSelectVisibleList: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(initialDetent = SheetDetent.FullyExpanded)

    LaunchedEffect(sheetState.isIdle, sheetState.currentDetent) {
        if (sheetState.isIdle && sheetState.currentDetent == SheetDetent.Hidden) {
            onDismiss()
        }
    }

    BackHandler(onBack = onDismiss)

    ModalBottomSheet(state = sheetState) {
        Scrim(
            scrimColor = Color.Black.copy(alpha = 0.72f),
            enter = fadeIn(),
            exit = fadeOut(),
        )
        Sheet(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                ),
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    DragIndication(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(vertical = 4.dp)
                            .background(
                                MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(100),
                            )
                            .width(40.dp)
                            .height(4.dp),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "Filters & Controls",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = if (uiState.mode == SearchMode.TV) {
                                    "Adjust edition, season, quality & batch picks"
                                } else {
                                    "Filter text, resolution & sort order"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close filters")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (uiState.mode == SearchMode.TV && uiState.hasSearched && uiState.rawResults.isNotEmpty()) {
                        if (uiState.seriesVariants.isNotEmpty()) {
                            FilterGroupSection("Edition / Region") {
                                val tags = uiState.seriesVariants.keys.sorted()
                                tags.forEach { tag ->
                                    val count = uiState.seriesVariants[tag]?.size ?: 0
                                    FilterChip(
                                        selected = uiState.selectedVariantTag == tag,
                                        onClick = { onSelectVariantTag(tag) },
                                        label = { Text("$tag ($count)") },
                                        modifier = Modifier.heightIn(min = 42.dp),
                                    )
                                }
                                FilterChip(
                                    selected = uiState.selectedVariantTag == "all",
                                    onClick = { onSelectVariantTag("all") },
                                    label = { Text("All (${uiState.rawResults.size})") },
                                    modifier = Modifier.heightIn(min = 42.dp),
                                )
                            }
                        }

                        FilterGroupSection("Season") {
                            uiState.seasonsSummary.entries.forEach { (seasonNum, info) ->
                                val detail = when {
                                    info.episodes.isNotEmpty() -> "${info.episodes.size} ep"
                                    info.packs.isNotEmpty() -> "${info.packs.size} pk"
                                    else -> "${info.totalTorrents}"
                                }
                                FilterChip(
                                    selected = uiState.selectedSeason == seasonNum,
                                    onClick = { onSelectSeason(seasonNum) },
                                    label = { Text("S${seasonNum.toString().padStart(2, '0')} · $detail") },
                                    modifier = Modifier.heightIn(min = 42.dp),
                                )
                            }
                            FilterChip(
                                selected = uiState.selectedSeason == null,
                                onClick = { onSelectSeason(null) },
                                label = { Text("All Releases") },
                                modifier = Modifier.heightIn(min = 42.dp),
                            )
                        }

                        if (uiState.selectedSeason != null) {
                            FilterGroupSection("TV View Mode") {
                                TvSubMode.entries.forEach { subMode ->
                                    val enabled = when (subMode) {
                                        TvSubMode.EPISODES -> uiState.episodeVariantsMap.isNotEmpty()
                                        TvSubMode.PACKS -> uiState.seasonPacks.isNotEmpty()
                                        TvSubMode.ALL -> true
                                    }
                                    val countText = when (subMode) {
                                        TvSubMode.EPISODES -> " (${uiState.episodeVariantsMap.size})"
                                        TvSubMode.PACKS -> " (${uiState.seasonPacks.size})"
                                        TvSubMode.ALL -> ""
                                    }
                                    FilterChip(
                                        selected = uiState.tvSubMode == subMode,
                                        onClick = { onSelectTvSubMode(subMode) },
                                        enabled = enabled,
                                        label = { Text("${subMode.label}$countText") },
                                        modifier = Modifier.heightIn(min = 42.dp),
                                    )
                                }
                            }
                        }

                        if (uiState.tvSubMode == TvSubMode.EPISODES && uiState.episodeVariantsMap.isNotEmpty()) {
                            FilterGroupSection("Preferred Episode Quality") {
                                TV_QUALITY_OPTIONS.forEach { quality ->
                                    FilterChip(
                                        selected = uiState.tvPreferredQuality == quality,
                                        onClick = { onSelectTvQuality(quality) },
                                        label = { Text(quality) },
                                        modifier = Modifier.heightIn(min = 42.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        onSelectRecommended()
                                        onDismiss()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                ) {
                                    Text("Select Recommended")
                                }
                                OutlinedButton(
                                    onClick = onClearSelection,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text("Clear")
                                }
                            }
                        }
                    }

                    val showListControls = uiState.mode != SearchMode.TV ||
                        uiState.tvSubMode != TvSubMode.EPISODES ||
                        uiState.episodeVariantsMap.isEmpty()
                    if (showListControls) {
                        OutlinedTextField(
                            value = uiState.listTextFilter,
                            onValueChange = onListTextFilterChanged,
                            label = { Text("Filter title, codec, or uploader") },
                            placeholder = { Text("e.g. x265, ETHEL, HDR...") },
                            singleLine = true,
                            trailingIcon = {
                                if (uiState.listTextFilter.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onListTextFilterChanged("") },
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(Icons.Outlined.Clear, contentDescription = "Clear filter")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        FilterGroupSection("Quality & Sort") {
                            LIST_QUALITY_OPTIONS.forEach { quality ->
                                FilterChip(
                                    selected = uiState.listQualityFilter == quality,
                                    onClick = { onListQualityFilterChanged(quality) },
                                    label = { Text(quality) },
                                    modifier = Modifier.heightIn(min = 42.dp),
                                )
                            }
                            FilterChip(
                                selected = false,
                                onClick = onCycleSort,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Sort,
                                        contentDescription = "Cycle sort order",
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                label = { Text(uiState.listSort.label) },
                                modifier = Modifier.heightIn(min = 42.dp),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    onSelectVisibleList()
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Text("Select Visible (${uiState.filteredReleaseList.size})")
                            }
                            TextButton(
                                onClick = onClearSelection,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Clear")
                            }
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        Text("Apply & View Results", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterGroupSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
        }
    }
}
