package com.ysn4irix.tpb

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ysn4irix.tpb.data.remote.NetworkValidator
import com.ysn4irix.tpb.domain.model.SearchMode
import com.ysn4irix.tpb.domain.model.Torrent
import com.ysn4irix.tpb.ui.ReleaseSort
import com.ysn4irix.tpb.ui.TpbUiState
import com.ysn4irix.tpb.ui.TpbViewModel
import com.ysn4irix.tpb.ui.common.MagnetDispatchResult
import com.ysn4irix.tpb.ui.common.MagnetIntentHelper
import com.ysn4irix.tpb.ui.common.MultiMagnetHandoffDialog
import com.ysn4irix.tpb.ui.common.SelectionActionBar
import com.ysn4irix.tpb.ui.library.LibraryScreen
import com.ysn4irix.tpb.ui.search.FileInspectorBottomSheet
import com.ysn4irix.tpb.ui.search.FilterCockpitSheet
import com.ysn4irix.tpb.ui.search.SearchScreen
import com.ysn4irix.tpb.ui.settings.SettingsScreen
import com.ysn4irix.tpb.ui.theme.LocalTpbSemanticColors
import com.ysn4irix.tpb.ui.theme.TpbTheme
import kotlinx.coroutines.launch

private enum class TopDestination(
    val route: String,
    val label: String,
) {
    SEARCH("search", "Search"),
    LIBRARY("library", "Library"),
    SETTINGS("settings", "Settings"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as TpbApplication
        val factory = TpbViewModel.Factory(
            apiClient = app.apiClient,
            preferencesRepository = app.preferencesRepository,
        )

        setContent {
            val viewModel: TpbViewModel = viewModel(factory = factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = uiState.settings.darkTheme

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.BLACK)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.BLACK)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
                onDispose {}
            }

            TpbTheme(darkTheme = darkTheme) {
                TpbAppShell(viewModel = viewModel, uiState = uiState)
            }
        }
    }
}

@Composable
fun TpbAppShell(
    viewModel: TpbViewModel,
    uiState: TpbUiState,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showFilterSheet by remember { mutableStateOf(false) }
    var showBatchOpenDialog by remember { mutableStateOf(false) }
    var batchStepIndex by remember { mutableStateOf<Int?>(null) }

    val openSingleMagnet: (Torrent) -> Unit = { torrent ->
        when (MagnetIntentHelper.openSingleMagnetInClient(context, torrent)) {
            MagnetDispatchResult.OpenedClient -> {
                scope.launch { snackbarHostState.showSnackbar("Opened in torrent client.") }
            }
            MagnetDispatchResult.CopiedFallbackNoClient -> {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        "No torrent client installed; magnet copied to clipboard.",
                    )
                }
            }
            MagnetDispatchResult.NothingSelected -> Unit
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val content = MagnetIntentHelper.buildExportContent(uiState.selectedTorrents)
        if (content.isEmpty()) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                writer.write(content)
            }
        }.onSuccess {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Exported ${uiState.selectedTorrents.size} magnet link(s).",
                )
            }
        }.onFailure { err ->
            scope.launch {
                snackbarHostState.showSnackbar(err.message ?: "Failed to write export file.")
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isSearchRoute = currentDestination?.hierarchy?.any {
        it.route == TopDestination.SEARCH.route
    } ?: true

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopContextStrip(
                uiState = uiState,
                isSearchRoute = isSearchRoute,
                onToggleBookmark = viewModel::toggleCurrentBookmark,
            )
        },
        bottomBar = {
            BottomCommandDeck(
                uiState = uiState,
                isSearchRoute = isSearchRoute,
                currentDestinationHierarchy = currentDestination,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onQueryChanged = viewModel::onQueryChanged,
                onModeSelected = viewModel::onModeSelected,
                onRunSearch = { viewModel.runSearch() },
                onOpenFilters = { showFilterSheet = true },
                onCopyAll = {
                    val count = MagnetIntentHelper.copyMagnetsToClipboard(
                        context,
                        uiState.selectedTorrents,
                    )
                    scope.launch {
                        snackbarHostState.showSnackbar("Copied $count magnet link(s).")
                    }
                },
                onOpenInClient = {
                    val selected = uiState.selectedTorrents
                    if (selected.size == 1) {
                        openSingleMagnet(selected.first())
                    } else if (selected.size > 1) {
                        batchStepIndex = null
                        showBatchOpenDialog = true
                    }
                },
                onExportTxt = {
                    exportLauncher.launch(uiState.suggestedExportFilename)
                },
                onClearSelection = viewModel::clearSelection,
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopDestination.SEARCH.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            composable(TopDestination.SEARCH.route) {
                SearchScreen(
                    uiState = uiState,
                    onRunSearch = { viewModel.runSearch() },
                    onQuickLaunchSearch = { q, mode ->
                        viewModel.runSearch(explicitQuery = q, explicitMode = mode)
                    },
                    onCancelSearch = viewModel::cancelSearch,
                    onSelectRecommended = viewModel::selectRecommendedEpisodes,
                    onOpenFilters = { showFilterSheet = true },
                    onToggleEpisodeRelease = viewModel::toggleEpisodeReleaseSelection,
                    onToggleListRelease = viewModel::toggleReleaseSelection,
                    onQuickOpenMagnet = openSingleMagnet,
                    onSelectVisibleList = viewModel::selectAllVisibleListReleases,
                    onInspectFiles = viewModel::inspectTorrentFiles,
                )
            }

            composable(TopDestination.LIBRARY.route) {
                LibraryScreen(
                    history = uiState.history,
                    bookmarks = uiState.bookmarks,
                    onSelectSearch = { query, mode ->
                        navController.navigate(TopDestination.SEARCH.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                        viewModel.runSearch(explicitQuery = query, explicitMode = mode)
                    },
                    onClearHistory = viewModel::clearHistory,
                    onRemoveBookmark = viewModel::removeBookmark,
                )
            }

            composable(TopDestination.SETTINGS.route) {
                SettingsScreen(
                    settings = uiState.settings,
                    onSaveSettings = viewModel::saveSettings,
                    onClearCache = viewModel::clearApiCache,
                    onShowMessage = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                )
            }
        }
    }

    if (showFilterSheet) {
        FilterCockpitSheet(
            uiState = uiState,
            onSelectVariantTag = viewModel::selectVariantTag,
            onSelectSeason = viewModel::selectSeason,
            onSelectTvSubMode = viewModel::selectTvSubMode,
            onSelectTvQuality = viewModel::selectTvPreferredQuality,
            onSelectRecommended = viewModel::selectRecommendedEpisodes,
            onClearSelection = viewModel::clearSelection,
            onListTextFilterChanged = viewModel::onListTextFilterChanged,
            onListQualityFilterChanged = viewModel::onListQualityFilterChanged,
            onCycleSort = {
                val values = ReleaseSort.entries
                val next = values[(values.indexOf(uiState.listSort) + 1) % values.size]
                viewModel.onListSortChanged(next)
            },
            onSelectVisibleList = viewModel::selectAllVisibleListReleases,
            onDismiss = { showFilterSheet = false },
        )
    }

    val inspected = uiState.inspectedTorrent
    if (inspected != null) {
        FileInspectorBottomSheet(
            torrent = inspected,
            isLoading = uiState.isLoadingFiles,
            files = uiState.inspectedFiles,
            errorMessage = uiState.filesError,
            onRetry = viewModel::retryInspectedFiles,
            onCopyMagnet = {
                val count = MagnetIntentHelper.copyMagnetsToClipboard(context, listOf(inspected))
                scope.launch { snackbarHostState.showSnackbar("Copied $count magnet link.") }
            },
            onOpenMagnet = { openSingleMagnet(inspected) },
            onDismiss = viewModel::dismissFileInspector,
        )
    }

    if (showBatchOpenDialog && uiState.selectedTorrents.isNotEmpty()) {
        MultiMagnetHandoffDialog(
            torrents = uiState.selectedTorrents,
            currentStepIndex = batchStepIndex,
            onCopyAll = {
                val count = MagnetIntentHelper.copyMagnetsToClipboard(context, uiState.selectedTorrents)
                showBatchOpenDialog = false
                scope.launch { snackbarHostState.showSnackbar("Copied $count magnet link(s).") }
            },
            onExportTxt = {
                showBatchOpenDialog = false
                exportLauncher.launch(uiState.suggestedExportFilename)
            },
            onSendStep = { stepIdx ->
                val target = uiState.selectedTorrents.getOrNull(stepIdx)
                if (target != null) {
                    val result = MagnetIntentHelper.openSingleMagnetInClient(context, target)
                    if (result == MagnetDispatchResult.CopiedFallbackNoClient) {
                        showBatchOpenDialog = false
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "No torrent client installed; magnets copied instead.",
                            )
                        }
                    } else if (stepIdx + 1 >= uiState.selectedTorrents.size) {
                        showBatchOpenDialog = false
                    } else {
                        batchStepIndex = stepIdx + 1
                    }
                } else {
                    showBatchOpenDialog = false
                }
            },
            onDismiss = {
                showBatchOpenDialog = false
                batchStepIndex = null
            },
        )
    }
}

@Composable
private fun TopContextStrip(
    uiState: TpbUiState,
    isSearchRoute: Boolean,
    onToggleBookmark: () -> Unit,
) {
    val semantics = LocalTpbSemanticColors.current
    val isCleartext = NetworkValidator.isCleartextHttp(uiState.settings.apiUrl)
    val dotColor = if (isCleartext) semantics.seedModerate else MaterialTheme.colorScheme.primary
    val protoLabel = if (isCleartext) "HTTP" else "HTTPS"
    val proxyLabel = if (uiState.settings.proxyUrl.isNotBlank()) " · PROXY" else ""

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            val contextTitle = if (isSearchRoute && uiState.hasSearched && uiState.activeSearchQuery.isNotBlank()) {
                "${uiState.activeSearchQuery} · ${uiState.rawResults.size} rel"
            } else {
                "APIBAY · $protoLabel$proxyLabel"
            }
            Text(
                text = contextTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (isSearchRoute && uiState.query.isNotBlank()) {
            IconButton(
                onClick = onToggleBookmark,
                enabled = !uiState.isSearching,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = if (uiState.isCurrentQueryBookmarked) {
                        Icons.Filled.Bookmark
                    } else {
                        Icons.Outlined.BookmarkBorder
                    },
                    contentDescription = if (uiState.isCurrentQueryBookmarked) {
                        "Remove bookmark"
                    } else {
                        "Bookmark query"
                    },
                    tint = if (uiState.isCurrentQueryBookmarked) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun BottomCommandDeck(
    uiState: TpbUiState,
    isSearchRoute: Boolean,
    currentDestinationHierarchy: androidx.navigation.NavDestination?,
    onNavigate: (String) -> Unit,
    onQueryChanged: (String) -> Unit,
    onModeSelected: (SearchMode) -> Unit,
    onRunSearch: () -> Unit,
    onOpenFilters: () -> Unit,
    onCopyAll: () -> Unit,
    onOpenInClient: () -> Unit,
    onExportTxt: () -> Unit,
    onClearSelection: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            val selectedCount = uiState.selectedTorrents.size
            AnimatedContent(
                targetState = selectedCount > 0,
                label = "bottomDeckMode",
            ) { hasSelection ->
                if (hasSelection) {
                    SelectionActionBar(
                        selectedCount = selectedCount,
                        onCopyAll = onCopyAll,
                        onOpenInClient = onOpenInClient,
                        onExportTxt = onExportTxt,
                        onClearSelection = onClearSelection,
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isSearchRoute) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    items(SearchMode.entries, key = { it.name }) { entry ->
                                        FilterChip(
                                            selected = uiState.mode == entry,
                                            onClick = { if (!uiState.isSearching) onModeSelected(entry) },
                                            enabled = !uiState.isSearching,
                                            label = { Text(entry.label) },
                                            modifier = Modifier.heightIn(min = 40.dp),
                                        )
                                    }
                                    item(key = "open-filters") {
                                        FilterChip(
                                            selected = false,
                                            onClick = onOpenFilters,
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.Tune,
                                                    contentDescription = "Open filter sheet",
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            },
                                            label = { Text("Filters") },
                                            modifier = Modifier.heightIn(min = 40.dp),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = uiState.query,
                                        onValueChange = onQueryChanged,
                                        enabled = !uiState.isSearching,
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        placeholder = {
                                            val hint = when (uiState.mode) {
                                                SearchMode.TV -> "Search TV show (e.g. Severance)..."
                                                SearchMode.MOVIE -> "Search movie title..."
                                                SearchMode.GENERAL -> "Search any torrent..."
                                            }
                                            Text(hint, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Search,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        },
                                        trailingIcon = {
                                            if (uiState.query.isNotEmpty() && !uiState.isSearching) {
                                                IconButton(
                                                    onClick = { onQueryChanged("") },
                                                    modifier = Modifier.size(48.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Clear,
                                                        contentDescription = "Clear search query",
                                                    )
                                                }
                                            }
                                        },
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(onSearch = { onRunSearch() }),
                                        modifier = Modifier.weight(1f),
                                    )

                                    Button(
                                        onClick = onRunSearch,
                                        enabled = uiState.query.isNotBlank() && !uiState.isSearching,
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.heightIn(min = 52.dp),
                                    ) {
                                        Text(
                                            text = if (uiState.isSearching) "..." else "Go",
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TopDestination.entries.forEach { dest ->
                                val selected = currentDestinationHierarchy?.hierarchy?.any {
                                    it.route == dest.route
                                } == true
                                val icon = when (dest) {
                                    TopDestination.SEARCH -> Icons.Outlined.Search
                                    TopDestination.LIBRARY -> Icons.Outlined.Bookmarks
                                    TopDestination.SETTINGS -> Icons.Outlined.Settings
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = if (selected) {
                                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                    } else {
                                        null
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onNavigate(dest.route) },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
