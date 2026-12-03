package com.ysn4irix.tpb.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ysn4irix.tpb.domain.model.Torrent
import com.ysn4irix.tpb.ui.ReleaseSort
import com.ysn4irix.tpb.ui.theme.LocalTpbSemanticColors

@Composable
fun ReleaseCard(
    torrent: Torrent,
    selected: Boolean,
    recommended: Boolean = false,
    episodeTag: String? = null,
    onToggleSelect: () -> Unit,
    onQuickOpenMagnet: () -> Unit,
    onInspectFiles: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantics = LocalTpbSemanticColors.current
    val seedColor = when {
        torrent.isHealthy -> semantics.seedHealthy
        torrent.isModerateHealth -> semantics.seedModerate
        else -> semantics.seedLow
    }

    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) semantics.accentSubtle else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleSelect),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!episodeTag.isNullOrBlank()) {
                        Text(
                            text = episodeTag,
                            style = MaterialTheme.typography.labelMedium.merge(
                                TextStyle(fontFeatureSettings = "tnum"),
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = "${torrent.seeders} seeds",
                        style = MaterialTheme.typography.labelMedium.merge(
                            TextStyle(fontFeatureSettings = "tnum"),
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = seedColor,
                    )
                    Text(
                        text = torrent.humanSize,
                        style = MaterialTheme.typography.bodySmall.merge(
                            TextStyle(fontFeatureSettings = "tnum"),
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (recommended) {
                        Text(
                            text = "Recommended",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Text(
                    text = torrent.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                val codecPart = if (torrent.codec != "Unknown") " · ${torrent.codec}" else ""
                val uploaderLabel = buildString {
                    val user = torrent.username.ifBlank { "Anonymous" }
                    if (torrent.isVip) append("[VIP] ")
                    else if (torrent.isTrusted) append("[TRUST] ")
                    append(user)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${torrent.quality}$codecPart · $uploaderLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (torrent.isVip) {
                            semantics.seedHealthy
                        } else if (torrent.isTrusted) {
                            semantics.trustedBadge
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onInspectFiles)
                            .heightIn(min = 40.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = "Inspect files in ${torrent.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Files",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Right-thumb action rail: 1-tap ⚡ grab + selection indicator (>= 48dp touch targets)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = semantics.surfaceAlt,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onQuickOpenMagnet),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = "Quick open magnet for ${torrent.name}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleSelect),
                    contentAlignment = Alignment.Center,
                ) {
                    val checkShape = RoundedCornerShape(8.dp)
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(checkShape)
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                shape = checkShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeedContextStrip(
    summaryText: String,
    primaryActionLabel: String?,
    onPrimaryAction: (() -> Unit)?,
    onOpenFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = summaryText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (primaryActionLabel != null && onPrimaryAction != null) {
                TextButton(
                    onClick = onPrimaryAction,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(primaryActionLabel, fontWeight = FontWeight.Bold)
                }
            }
            TextButton(
                onClick = onOpenFilters,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Filters")
            }
        }
    }
}

@Composable
fun ReleaseListSection(
    torrents: List<Torrent>,
    textFilter: String,
    qualityFilter: String,
    sortOption: ReleaseSort,
    selectedIds: Set<String>,
    onSelectVisible: () -> Unit,
    onOpenFilters: () -> Unit,
    onToggleRelease: (String) -> Unit,
    onQuickOpenMagnet: (Torrent) -> Unit,
    onInspectFiles: (Torrent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val filterTags = buildList {
            if (qualityFilter != "All") add(qualityFilter)
            if (textFilter.isNotBlank()) add("\"${textFilter.trim()}\"")
            add(sortOption.label)
        }.joinToString(" · ")

        FeedContextStrip(
            summaryText = "${torrents.size} release${if (torrents.size == 1) "" else "s"} · $filterTags",
            primaryActionLabel = if (torrents.isNotEmpty()) "Select Visible" else null,
            onPrimaryAction = if (torrents.isNotEmpty()) onSelectVisible else null,
            onOpenFilters = onOpenFilters,
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(torrents, key = { it.id }) { torrent ->
                ReleaseCard(
                    torrent = torrent,
                    selected = torrent.id in selectedIds,
                    onToggleSelect = { onToggleRelease(torrent.id) },
                    onQuickOpenMagnet = { onQuickOpenMagnet(torrent) },
                    onInspectFiles = { onInspectFiles(torrent) },
                )
            }
        }
    }
}
