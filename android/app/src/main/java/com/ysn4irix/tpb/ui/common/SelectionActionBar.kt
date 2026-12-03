package com.ysn4irix.tpb.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.core.Dialog
import com.composables.core.DialogPanel
import com.composables.core.DialogProperties
import com.composables.core.Scrim
import com.composables.core.rememberDialogState
import com.ysn4irix.tpb.domain.model.Torrent

@Composable
fun SelectionActionBar(
    selectedCount: Int,
    onCopyAll: () -> Unit,
    onOpenInClient: () -> Unit,
    onExportTxt: () -> Unit,
    onClearSelection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        IconButton(
            onClick = onClearSelection,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Clear,
                contentDescription = "Clear selected releases",
            )
        }
        Text(
            text = "$selectedCount picked",
            style = MaterialTheme.typography.labelLarge.merge(
                TextStyle(fontFeatureSettings = "tnum"),
            ),
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        FilledTonalButton(
            onClick = onCopyAll,
            contentPadding = PaddingValues(horizontal = 10.dp),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Copy", maxLines = 1)
        }
        OutlinedButton(
            onClick = onExportTxt,
            contentPadding = PaddingValues(horizontal = 10.dp),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Download,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(".txt", maxLines = 1)
        }
        Button(
            onClick = onOpenInClient,
            contentPadding = PaddingValues(horizontal = 12.dp),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Bolt,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Open", fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
fun MultiMagnetHandoffDialog(
    torrents: List<Torrent>,
    currentStepIndex: Int?,
    onCopyAll: () -> Unit,
    onExportTxt: () -> Unit,
    onSendStep: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val dialogState = rememberDialogState(initiallyVisible = true)

    Dialog(
        state = dialogState,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
        onDismiss = onDismiss,
    ) {
        Scrim(scrimColor = Color.Black.copy(alpha = 0.72f))
        DialogPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = if (currentStepIndex == null) {
                            "Send ${torrents.size} Magnet Links"
                        } else {
                            "Opening Magnet ${currentStepIndex + 1} of ${torrents.size}"
                        },
                        style = MaterialTheme.typography.titleLarge,
                    )

                    if (currentStepIndex == null) {
                        Text(
                            text = "Android switches immediately to your torrent client on the first magnet link, which can drop additional batch links.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Recommended: copy all links to your clipboard or export a .txt file for batch import.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        val active = torrents.getOrNull(currentStepIndex)
                        if (active != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = active.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = "${active.quality} · ${active.humanSize} · ${active.seeders} seeds",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (currentStepIndex == null) {
                            OutlinedButton(
                                onClick = { onSendStep(0) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("1-by-1")
                            }
                            FilledTonalButton(
                                onClick = onExportTxt,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Export .txt")
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Button(
                                onClick = onCopyAll,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Copy All")
                            }
                        } else {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Done")
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Button(
                                onClick = { onSendStep(currentStepIndex) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Send ${currentStepIndex + 1}/${torrents.size}")
                            }
                        }
                    }
                }
            }
        }
    }
}
