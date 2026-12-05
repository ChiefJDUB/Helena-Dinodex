package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArkServerInfo
import com.example.data.ArkServerIniStats
import com.example.data.ArkServerSearchProvider
import com.example.data.FuseyIniParser
import com.example.data.FuseyServerRegistry
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.JournalLeatherSurface
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampCarnivore
import com.example.ui.theme.StampHerbivore
import com.example.ui.theme.StampModded
import com.example.ui.theme.TekCyan
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuseyServerClusterExplorerDialog(
    onApplyServerRates: (ArkServerIniStats, serverTitle: String) -> Unit,
    activeServerName: String? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }

    // Unified Search Service Provider Option (Both Services, BattleMetrics, ArkStatus)
    var selectedProvider by remember { mutableStateOf(ArkServerSearchProvider.ALL_COMBINED) }

    // Collapsible states for the Search Service Selector Menu and Search Filters Menu
    var isSearchServiceMenuExpanded by remember { mutableStateOf(false) }
    var isSearchFiltersMenuExpanded by remember { mutableStateOf(false) }

    // Search and filter state across BattleMetrics and ArkStatus
    var searchQuery by remember { mutableStateOf("") }
    var clusterIdQuery by remember { mutableStateOf("") }
    var selectedServerType by remember { mutableStateOf("ALL") } // ALL, OFFICIAL, UNOFFICIAL
    var selectedModFilter by remember { mutableStateOf("ALL") }  // ALL, WITH_MODS, WITHOUT_MODS
    var selectedGameMode by remember { mutableStateOf("ALL") }   // ALL, PvP, PvE
    var selectedCluster by remember { mutableStateOf("All Clusters") }
    var selectedMap by remember { mutableStateOf("All Maps") }
    var selectedVersion by remember { mutableStateOf("ALL") }   // ALL, ASA, ASE

    // BattleMetrics & ArkStatus specific settings
    var selectedStatusFilter by remember { mutableStateOf("ALL") }     // ALL, ONLINE_ONLY, NOT_EMPTY, NOT_FULL
    var selectedMinPlayers by remember { mutableIntStateOf(0) }        // 0, 1, 10, 25, 40
    var selectedMaxPingMs by remember { mutableIntStateOf(0) }         // 0 (Any), 50, 100
    var selectedPlatformFilter by remember { mutableStateOf("ALL") }   // ALL, CROSSPLAY, PC, PS5, XBOX
    var selectedPasswordFilter by remember { mutableStateOf("ALL") }   // ALL, NO_PASSWORD
    var selectedSortBy by remember { mutableStateOf("PLAYERS_DESC") }  // PLAYERS_DESC, PING_ASC, NAME_ASC, RATE_DESC

    // Live network query state
    var isScanningNetwork by remember { mutableStateOf(false) }
    var networkRefreshTick by remember { mutableIntStateOf(0) }

    // Detailed INI Inspection state
    var inspectingServer by remember { mutableStateOf<ArkServerInfo?>(null) }

    // Custom INI Analyzer input state
    var customGusText by remember { mutableStateOf(FuseyIniParser.sampleGameUserSettingsIni) }
    var customGameIniText by remember { mutableStateOf(FuseyIniParser.sampleGameIni) }
    var analyzedCustomStats by remember {
        mutableStateOf(FuseyIniParser.parseIniTexts(FuseyIniParser.sampleGameUserSettingsIni, FuseyIniParser.sampleGameIni))
    }

    // Custom server addition state
    var customServerNameInput by remember { mutableStateOf("") }
    var customClusterNameInput by remember { mutableStateOf("") }
    var customClusterIdInput by remember { mutableStateOf("") }
    var customMapInput by remember { mutableStateOf("The Island") }
    var customIpInput by remember { mutableStateOf("") }
    var customIsOfficial by remember { mutableStateOf(false) }
    var customHasMods by remember { mutableStateOf(true) }
    var customSavedServers by remember { mutableStateOf(listOf<ArkServerInfo>()) }

    // Automatically query Official ASA CDN, Unofficial ASA CDN & BattleMetrics when user searches a Server Name or Cluster ID #
    LaunchedEffect(searchQuery, clusterIdQuery, selectedProvider) {
        if (searchQuery.trim().length >= 2 || clusterIdQuery.trim().length >= 2) {
            delay(300)
            isScanningNetwork = true
            FuseyServerRegistry.fetchLiveServersFromNetwork(
                query = searchQuery,
                clusterIdQuery = clusterIdQuery,
                provider = selectedProvider
            )
            networkRefreshTick++
            isScanningNetwork = false
        }
    }

    val clustersList = remember(networkRefreshTick, customSavedServers) {
        (FuseyServerRegistry.getClusterNames() + customSavedServers.map { it.clusterName }).distinct()
    }
    val mapsList = remember {
        listOf(
            "All Maps",
            "The Island",
            "Scorched Earth",
            "The Center",
            "Aberration",
            "Extinction",
            "Ragnarok",
            "Valguero",
            "Fjordur",
            "Astraeos",
            "Club Ark"
        )
    }

    val filteredServers = remember(
        searchQuery,
        clusterIdQuery,
        selectedProvider,
        selectedServerType,
        selectedModFilter,
        selectedGameMode,
        selectedCluster,
        selectedMap,
        selectedVersion,
        selectedStatusFilter,
        selectedMinPlayers,
        selectedMaxPingMs,
        selectedPlatformFilter,
        selectedPasswordFilter,
        selectedSortBy,
        customSavedServers,
        networkRefreshTick
    ) {
        val (positiveTokens, excludedTokens) = FuseyServerRegistry.parseSearchTokens(searchQuery)
        val cleanClusterId = clusterIdQuery.trim().removePrefix("#").trim()

        val matchingCustom = customSavedServers.filter { server ->
            val searchableBlob = "${server.serverName.lowercase()} ${server.clusterName.lowercase()} ${server.clusterId.lowercase()} ${server.mapName.lowercase()} ${server.ipAddress.lowercase()}:${server.port}"
            val matchesPos = positiveTokens.isEmpty() || positiveTokens.all { tok ->
                searchableBlob.contains(tok) || searchableBlob.contains(tok.removePrefix("#"))
            }
            val matchesEx = excludedTokens.none { ex -> searchableBlob.contains(ex) }
            val matchesCid = cleanClusterId.isBlank() ||
                    server.clusterId.contains(cleanClusterId, ignoreCase = true) ||
                    server.clusterName.contains(cleanClusterId, ignoreCase = true) ||
                    server.serverName.contains(cleanClusterId, ignoreCase = true)
            val matchesType = when (selectedServerType) {
                "OFFICIAL" -> server.isOfficial
                "UNOFFICIAL" -> !server.isOfficial
                else -> true
            }
            val matchesMods = when (selectedModFilter) {
                "WITH_MODS" -> server.hasMods
                "WITHOUT_MODS" -> !server.hasMods
                else -> true
            }
            val matchesMode = selectedGameMode == "ALL" || server.gameMode.equals(selectedGameMode, ignoreCase = true)
            val matchesMap = selectedMap == "All Maps" || server.mapName.equals(selectedMap, ignoreCase = true)
            val matchesVer = selectedVersion == "ALL" || server.gameVersion.equals(selectedVersion, ignoreCase = true)
            matchesPos && matchesEx && matchesCid && matchesType && matchesMods && matchesMode && matchesMap && matchesVer
        }

        val baseResults = FuseyServerRegistry.searchServers(
            query = searchQuery,
            clusterIdQuery = clusterIdQuery,
            cluster = selectedCluster,
            map = selectedMap,
            gameVersion = selectedVersion,
            serverType = selectedServerType,
            modFilter = selectedModFilter,
            gameMode = selectedGameMode,
            provider = selectedProvider,
            statusFilter = selectedStatusFilter,
            minPlayers = selectedMinPlayers,
            maxPingMs = selectedMaxPingMs,
            platformFilter = selectedPlatformFilter,
            passwordFilter = selectedPasswordFilter,
            sortBy = selectedSortBy,
            includeDynamicClusterResolution = false
        )
        (matchingCustom + baseResults).distinctBy { "${it.serverName.lowercase()}_${it.ipAddress}_${it.port}" }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JournalLeatherSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f)
                .padding(14.dp)
                .testTag("fusey_server_explorer_modal")
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(TekCyan.copy(alpha = 0.15f), CircleShape)
                            .border(1.dp, TekCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radar,
                            contentDescription = "Server Radar",
                            tint = TekCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ARK SERVER & CLUSTER FINDER",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.5.sp,
                                color = ArkAmber,
                                letterSpacing = 0.6.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(TekCyan.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                                    .border(0.8.dp, TekCyan, RoundedCornerShape(3.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = if (isScanningNetwork) "SCANNING..." else selectedProvider.shortBadge,
                                    fontSize = 7.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TekCyan
                                )
                            }
                        }
                        Text(
                            text = selectedProvider.subtitle,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = InkFaded,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_fusey_dialog")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = ParchmentTan
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Navigation Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = JournalLeatherDark,
                contentColor = ArkAmber,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = ArkAmber
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "SERVER & CLUSTER FINDER",
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "INI STATS ANALYZER",
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            text = "TRACK MY SERVER",
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (selectedTab) {
                0 -> {
                    // TAB 0: UNIFIED SERVER & CLUSTER FINDER (BattleMetrics + ArkStatus)
                    Column(modifier = Modifier.fillMaxSize()) {

                        // Collapsible Search Service Menu Bar + Collapsible Filters Toggle Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. Collapsible Search Service Option Button (BattleMetrics / ArkStatus / Both)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(JournalLeatherDark, RoundedCornerShape(8.dp))
                                    .border(
                                        width = 1.dp,
                                        color = if (isSearchServiceMenuExpanded) TekCyan else ArkAmber.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { isSearchServiceMenuExpanded = !isSearchServiceMenuExpanded }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .testTag("server_search_service_collapsible_toggle"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = "Search Service Menu",
                                        tint = when (selectedProvider) {
                                            ArkServerSearchProvider.ALL_COMBINED -> ArkAmber
                                            ArkServerSearchProvider.BATTLEMETRICS -> Color(0xFFFF7043)
                                            ArkServerSearchProvider.ARKSTATUS -> StampHerbivore
                                        },
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = "SEARCH VIA: ${selectedProvider.displayName.uppercase()}",
                                            fontSize = 9.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ParchmentLight,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isSearchServiceMenuExpanded) "Tap to collapse service menu" else "Tap to choose BattleMetrics or ArkStatus",
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = InkFaded,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (isSearchServiceMenuExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (isSearchServiceMenuExpanded) "Collapse Search Service Menu" else "Open Search Service Menu",
                                    tint = TekCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // 2. Collapsible Search Filters & Settings Toggle Button
                            val activeFilterCount = listOf(
                                selectedServerType != "ALL",
                                selectedModFilter != "ALL",
                                selectedGameMode != "ALL",
                                selectedCluster != "All Clusters",
                                selectedMap != "All Maps",
                                selectedVersion != "ALL",
                                selectedStatusFilter != "ALL",
                                selectedMinPlayers != 0,
                                selectedPlatformFilter != "ALL",
                                selectedPasswordFilter != "ALL"
                            ).count { it }

                            Row(
                                modifier = Modifier
                                    .background(JournalLeatherDark, RoundedCornerShape(8.dp))
                                    .border(
                                        width = 1.dp,
                                        color = if (isSearchFiltersMenuExpanded || activeFilterCount > 0) TekCyan else InkBrown.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { isSearchFiltersMenuExpanded = !isSearchFiltersMenuExpanded }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .testTag("server_filters_collapsible_toggle"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Toggle Filters",
                                    tint = if (activeFilterCount > 0) TekCyan else ArkAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Column {
                                    Text(
                                        text = if (activeFilterCount > 0) "FILTERS ($activeFilterCount)" else "FILTERS",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (activeFilterCount > 0) TekCyan else ParchmentTan
                                    )
                                    Text(
                                        text = if (isSearchFiltersMenuExpanded) "Collapse" else "Expand",
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = InkFaded
                                    )
                                }
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = if (isSearchFiltersMenuExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (isSearchFiltersMenuExpanded) "Collapse Filters" else "Expand Filters",
                                    tint = ArkAmber,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        // Collapsible Search Service Selection Panel (BattleMetrics & ArkStatus)
                        AnimatedVisibility(
                            visible = isSearchServiceMenuExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .background(JournalLeatherDark.copy(alpha = 0.92f), RoundedCornerShape(8.dp))
                                    .border(1.dp, TekCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .testTag("server_search_provider_selector_row"),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "SERVICE:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = ArkAmber
                                    )
                                    ArkServerSearchProvider.entries.forEach { providerOption ->
                                        val isSelected = selectedProvider == providerOption
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedProvider = providerOption
                                                isSearchServiceMenuExpanded = false
                                            },
                                            label = {
                                                Text(
                                                    text = providerOption.displayName,
                                                    fontSize = 9.5.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = when (providerOption) {
                                                    ArkServerSearchProvider.ALL_COMBINED -> ArkAmber
                                                    ArkServerSearchProvider.BATTLEMETRICS -> Color(0xFFFF7043)
                                                    ArkServerSearchProvider.ARKSTATUS -> StampHerbivore
                                                },
                                                selectedLabelColor = InkBlack,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier
                                                .height(28.dp)
                                                .testTag("server_provider_chip_${providerOption.key.lowercase()}")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Quick External Web Launch Buttons for BattleMetrics and ArkStatus
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(Color(0xFFFF7043).copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                                            .border(0.8.dp, Color(0xFFFF7043).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                            .clickable {
                                                val url = ArkServerSearchProvider.BATTLEMETRICS.buildExternalSearchUrl(searchQuery, clusterIdQuery)
                                                try {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                } catch (_: Exception) {
                                                    Toast.makeText(context, "URL: $url", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                            .testTag("open_external_battlemetrics_url_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.OpenInNew,
                                                contentDescription = "Open BattleMetrics",
                                                tint = Color(0xFFFF7043),
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "OPEN BATTLEMETRICS.COM",
                                                fontSize = 8.5.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFF7043)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(StampHerbivore.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                                            .border(0.8.dp, StampHerbivore.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                            .clickable {
                                                val url = ArkServerSearchProvider.ARKSTATUS.buildExternalSearchUrl(searchQuery, clusterIdQuery)
                                                try {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                } catch (_: Exception) {
                                                    Toast.makeText(context, "URL: $url", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                            .testTag("open_external_arkstatus_url_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.OpenInNew,
                                                contentDescription = "Open ArkStatus",
                                                tint = StampHerbivore,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "OPEN ARKSTATUS.COM",
                                                fontSize = 8.5.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                color = StampHerbivore
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Row 1: Main Server Search (Supports BattleMetrics -exclude) + Dedicated Cluster ID # Input
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = when (selectedProvider) {
                                            ArkServerSearchProvider.BATTLEMETRICS -> "Server name, IP, or -exclude (e.g. 5x -pve)..."
                                            ArkServerSearchProvider.ARKSTATUS -> "Server name, IP:Port, or build (e.g. v98)..."
                                            else -> "Search Server Name, IP, Map, or -exclude..."
                                        },
                                        fontSize = 10.5.sp,
                                        color = InkFaded
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search Server",
                                        tint = TekCyan,
                                        modifier = Modifier.size(17.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear",
                                                tint = InkFaded,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.15f)
                                    .testTag("fusey_server_search_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = TekCyan,
                                    unfocusedBorderColor = InkBrown.copy(alpha = 0.5f),
                                    focusedTextColor = ParchmentLight,
                                    unfocusedTextColor = ParchmentTan,
                                    focusedContainerColor = JournalLeatherDark,
                                    unfocusedContainerColor = JournalLeatherDark
                                )
                            )

                            OutlinedTextField(
                                value = clusterIdQuery,
                                onValueChange = { clusterIdQuery = it },
                                placeholder = {
                                    Text(
                                        text = "Cluster ID # (e.g. MTS_MAIN, #5313)",
                                        fontSize = 10.5.sp,
                                        color = InkFaded
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Hub,
                                        contentDescription = "Cluster ID #",
                                        tint = ArkAmber,
                                        modifier = Modifier.size(17.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (clusterIdQuery.isNotEmpty()) {
                                        IconButton(onClick = { clusterIdQuery = "" }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Clear Cluster ID",
                                                tint = InkFaded,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("fusey_cluster_id_search_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ArkAmber,
                                    unfocusedBorderColor = InkBrown.copy(alpha = 0.5f),
                                    focusedTextColor = ParchmentLight,
                                    unfocusedTextColor = ParchmentTan,
                                    focusedContainerColor = JournalLeatherDark,
                                    unfocusedContainerColor = JournalLeatherDark
                                )
                            )
                        }

                        // Collapsible Search Filters & Settings Panel (BattleMetrics & ArkStatus ASA Settings)
                        AnimatedVisibility(
                            visible = isSearchFiltersMenuExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 5.dp)
                                    .background(JournalLeatherDark.copy(alpha = 0.88f), RoundedCornerShape(8.dp))
                                    .border(1.dp, InkBrown.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                // Row 2: OFFICIAL vs UNOFFICIAL + WITH MODS vs WITHOUT MODS + PVP/PVE
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "TYPE:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkFaded
                                    )
                                    listOf(
                                        "ALL" to "All ASA Servers",
                                        "OFFICIAL" to "Official",
                                        "UNOFFICIAL" to "Unofficial"
                                    ).forEach { (key, label) ->
                                        val isSelected = selectedServerType == key
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedServerType = if (isSelected && key != "ALL") "ALL" else key
                                            },
                                            label = {
                                                Text(
                                                    text = label,
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = if (key == "OFFICIAL") TekCyan else ArkAmber,
                                                selectedLabelColor = InkBlack,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier
                                                .height(26.dp)
                                                .testTag("fusey_filter_type_${key.lowercase()}")
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Text(
                                        text = "MODS:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkFaded
                                    )
                                    listOf(
                                        "ALL" to "All Mods",
                                        "WITH_MODS" to "With Mods",
                                        "WITHOUT_MODS" to "Without Mods"
                                    ).forEach { (key, label) ->
                                        val isSelected = selectedModFilter == key
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedModFilter = if (isSelected && key != "ALL") "ALL" else key
                                            },
                                            label = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (key == "WITH_MODS") {
                                                        Icon(
                                                            imageVector = Icons.Default.Extension,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                    }
                                                    Text(
                                                        text = label,
                                                        fontSize = 10.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                }
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = when (key) {
                                                    "WITH_MODS" -> StampModded
                                                    "WITHOUT_MODS" -> StampHerbivore
                                                    else -> ArkAmber
                                                },
                                                selectedLabelColor = if (key == "WITHOUT_MODS") Color.White else InkBlack,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier
                                                .height(26.dp)
                                                .testTag("fusey_filter_mods_${key.lowercase()}")
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Text(
                                        text = "MODE:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkFaded
                                    )
                                    listOf("ALL", "PvP", "PvE").forEach { mode ->
                                        val isSelected = selectedGameMode == mode
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedGameMode = if (isSelected && mode != "ALL") "ALL" else mode
                                            },
                                            label = {
                                                Text(
                                                    text = if (mode == "ALL") "All Modes" else mode,
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = if (mode == "PvP") StampCarnivore else StampHerbivore,
                                                selectedLabelColor = Color.White,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier
                                                .height(26.dp)
                                                .testTag("fusey_filter_mode_${mode.lowercase()}")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Row 3: BattleMetrics & ArkStatus Settings (Status, Min Players, Crossplay Platform, Password, Sort)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "STATUS:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkFaded
                                    )
                                    listOf(
                                        "ALL" to "Any Status",
                                        "ONLINE_ONLY" to "Online",
                                        "NOT_EMPTY" to "Not Empty",
                                        "NOT_FULL" to "Not Full"
                                    ).forEach { (key, label) ->
                                        val isSelected = selectedStatusFilter == key
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedStatusFilter = if (isSelected && key != "ALL") "ALL" else key
                                            },
                                            label = { Text(label, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = StampHerbivore,
                                                selectedLabelColor = Color.White,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier
                                                .height(25.dp)
                                                .testTag("server_filter_status_${key.lowercase()}")
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Text(
                                        text = "PLAYERS:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkFaded
                                    )
                                    listOf(0 to "Any", 10 to "10+", 25 to "25+", 45 to "45+").forEach { (minP, label) ->
                                        val isSelected = selectedMinPlayers == minP
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedMinPlayers = if (isSelected && minP != 0) 0 else minP
                                            },
                                            label = { Text(label, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFFFF7043),
                                                selectedLabelColor = InkBlack,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier
                                                .height(25.dp)
                                                .testTag("server_filter_min_players_$minP")
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Text(
                                        text = "PLATFORM:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkFaded
                                    )
                                    listOf(
                                        "ALL" to "All Platforms",
                                        "CROSSPLAY" to "Crossplay",
                                        "PC" to "PC",
                                        "PS5" to "PS5",
                                        "XBOX" to "Xbox"
                                    ).forEach { (pKey, pLabel) ->
                                        val isSelected = selectedPlatformFilter == pKey
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedPlatformFilter = if (isSelected && pKey != "ALL") "ALL" else pKey
                                            },
                                            label = { Text(pLabel, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = TekCyan,
                                                selectedLabelColor = InkBlack,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier
                                                .height(25.dp)
                                                .testTag("server_filter_platform_${pKey.lowercase()}")
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    FilterChip(
                                        selected = selectedPasswordFilter == "NO_PASSWORD",
                                        onClick = {
                                            selectedPasswordFilter = if (selectedPasswordFilter == "NO_PASSWORD") "ALL" else "NO_PASSWORD"
                                        },
                                        label = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.LockOpen,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("No Password", fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                                            }
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ArkAmber,
                                            selectedLabelColor = InkBlack,
                                            containerColor = JournalLeatherSurface,
                                            labelColor = ParchmentTan
                                        ),
                                        modifier = Modifier
                                            .height(25.dp)
                                            .testTag("server_filter_no_password")
                                    )

                                    Spacer(modifier = Modifier.width(4.dp))

                                    Text(
                                        text = "SORT:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkFaded
                                    )
                                    listOf(
                                        "PLAYERS_DESC" to "Most Players",
                                        "PING_ASC" to "Lowest Ping",
                                        "RATE_DESC" to "Highest Rates",
                                        "NAME_ASC" to "Name A-Z"
                                    ).forEach { (sKey, sLabel) ->
                                        val isSelected = selectedSortBy == sKey
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { selectedSortBy = sKey },
                                            label = { Text(sLabel, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ArkAmber,
                                                selectedLabelColor = InkBlack,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier
                                                .height(25.dp)
                                                .testTag("server_sort_${sKey.lowercase()}")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Row 4: Cluster & Map Filter Chips (ARK: Survival Ascended)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "CLUSTER:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkFaded
                                    )
                                    clustersList.forEach { clusterName ->
                                        FilterChip(
                                            selected = selectedCluster == clusterName,
                                            onClick = {
                                                selectedCluster = if (selectedCluster == clusterName && clusterName != "All Clusters") "All Clusters" else clusterName
                                            },
                                            label = { Text(clusterName, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = ArkAmber,
                                                selectedLabelColor = InkBlack,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier.height(25.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Text(
                                        text = "MAP:",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkFaded
                                    )
                                    mapsList.forEach { mapItem ->
                                        FilterChip(
                                            selected = selectedMap == mapItem,
                                            onClick = {
                                                selectedMap = if (selectedMap == mapItem && mapItem != "All Maps") "All Maps" else mapItem
                                            },
                                            label = { Text(mapItem, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = TekCyan,
                                                selectedLabelColor = InkBlack,
                                                containerColor = JournalLeatherSurface,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier.height(25.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Results counter, Reset Filters, & Live Scan button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isScanningNetwork) {
                                    "SCANNING ${selectedProvider.displayName.uppercase()} LIVE DIRECTORIES..."
                                } else {
                                    "FOUND ${filteredServers.size} VERIFIED ASA SERVERS" +
                                            if (clusterIdQuery.isNotBlank()) " FOR CLUSTER ID '${clusterIdQuery.uppercase()}'" else ""
                                },
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (clusterIdQuery.isNotBlank() || isScanningNetwork) TekCyan else InkFaded
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (searchQuery.isNotBlank() || clusterIdQuery.isNotBlank() ||
                                    selectedServerType != "ALL" || selectedModFilter != "ALL" ||
                                    selectedGameMode != "ALL" || selectedCluster != "All Clusters" ||
                                    selectedMap != "All Maps" || selectedVersion != "ALL" ||
                                    selectedStatusFilter != "ALL" || selectedMinPlayers != 0 ||
                                    selectedPlatformFilter != "ALL" || selectedPasswordFilter != "ALL"
                                ) {
                                    Text(
                                        text = "RESET FILTERS",
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = ArkAmber,
                                        modifier = Modifier
                                            .clickable {
                                                searchQuery = ""
                                                clusterIdQuery = ""
                                                selectedServerType = "ALL"
                                                selectedModFilter = "ALL"
                                                selectedGameMode = "ALL"
                                                selectedCluster = "All Clusters"
                                                selectedMap = "All Maps"
                                                selectedVersion = "ALL"
                                                selectedStatusFilter = "ALL"
                                                selectedMinPlayers = 0
                                                selectedMaxPingMs = 0
                                                selectedPlatformFilter = "ALL"
                                                selectedPasswordFilter = "ALL"
                                                selectedSortBy = "PLAYERS_DESC"
                                            }
                                            .testTag("fusey_reset_filters_button")
                                    )
                                }

                                Text(
                                    text = if (isScanningNetwork) "QUERYING LIVE..." else "LIVE SCAN",
                                    fontSize = 9.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TekCyan,
                                    modifier = Modifier
                                        .clickable {
                                            coroutineScope.launch {
                                                isScanningNetwork = true
                                                FuseyServerRegistry.fetchLiveServersFromNetwork(
                                                    query = searchQuery.ifBlank { "Island" },
                                                    clusterIdQuery = clusterIdQuery,
                                                    provider = selectedProvider
                                                )
                                                networkRefreshTick++
                                                isScanningNetwork = false
                                            }
                                        }
                                        .testTag("fusey_live_scan_button")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Server Cards List OR Honest Empty State (Never shows fake typed text as a server!)
                        if (filteredServers.isEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                                    .border(1.dp, InkBrown.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                    .testTag("fusey_no_servers_empty_state"),
                                colors = CardDefaults.cardColors(containerColor = JournalLeatherDark)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = null,
                                        tint = TekCyan,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (isScanningNetwork) {
                                            "SCANNING OFFICIAL & UNOFFICIAL ASA DIRECTORIES..."
                                        } else {
                                            "NO VERIFIED SERVERS MATCH YOUR CURRENT SEARCH"
                                        },
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        color = ArkAmber
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val activeSearchTerm = clusterIdQuery.ifBlank { searchQuery }.trim()
                                    Text(
                                        text = if (isScanningNetwork) {
                                            "Streaming live Official (2,680+) and Unofficial (43,000+) servers for '$activeSearchTerm'..."
                                        } else {
                                            "Only real matching servers are displayed. Tap LIVE SCAN to query live networks, open BattleMetrics / ArkStatus in browser, or register a private server under TRACK MY SERVER."
                                        },
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = ParchmentTan
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = {
                                                coroutineScope.launch {
                                                    isScanningNetwork = true
                                                    FuseyServerRegistry.fetchLiveServersFromNetwork(
                                                        query = searchQuery,
                                                        clusterIdQuery = clusterIdQuery,
                                                        provider = selectedProvider
                                                    )
                                                    networkRefreshTick++
                                                    isScanningNetwork = false
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = TekCyan, contentColor = InkBlack),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text(
                                                text = "LIVE SCAN NETWORKS",
                                                fontSize = 9.5.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                val bmUrl = ArkServerSearchProvider.BATTLEMETRICS.buildExternalSearchUrl(searchQuery, clusterIdQuery)
                                                try {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(bmUrl)))
                                                } catch (_: Exception) {
                                                }
                                            },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF7043)),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text("BATTLEMETRICS", fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                val asUrl = ArkServerSearchProvider.ARKSTATUS.buildExternalSearchUrl(searchQuery, clusterIdQuery)
                                                try {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(asUrl)))
                                                } catch (_: Exception) {
                                                }
                                            },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StampHerbivore),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text("ARKSTATUS", fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredServers, key = { it.id }) { server ->
                                    FuseyServerCard(
                                        server = server,
                                        isActive = server.serverName == activeServerName,
                                        onInspectIni = { inspectingServer = server },
                                        onSelectClusterId = { clickedClusterId ->
                                            clusterIdQuery = clickedClusterId
                                            Toast.makeText(
                                                context,
                                                "Filtering by Cluster ID: $clickedClusterId",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onApplyRates = {
                                            onApplyServerRates(server.serverStats, server.serverName)
                                            Toast.makeText(
                                                context,
                                                "Applied ${server.serverStats.tamingSpeedMultiplier}x taming & server rates from ${server.clusterName} to Dinodex!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onCopyConnect = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Ark Server Connect", server.connectCommand)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Copied join command: ${server.connectCommand}", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: INI STATS ANALYZER
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "PASTE OR EDIT SERVER INI CONFIGURATION",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = ArkAmber
                        )
                        Text(
                            text = "Extracts Taming, Harvest, Breeding, ClusterId, ActiveMods, and Multipliers from GameUserSettings.ini & Game.ini.",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = InkFaded
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    customGusText = FuseyIniParser.sampleGameUserSettingsIni
                                    customGameIniText = FuseyIniParser.sampleGameIni
                                    analyzedCustomStats = FuseyIniParser.parseIniTexts(customGusText, customGameIniText)
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TekCyan),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Load Sample Cluster INI", fontSize = 10.5.sp, fontFamily = FontFamily.Monospace)
                            }

                            Button(
                                onClick = {
                                    analyzedCustomStats = FuseyIniParser.parseIniTexts(customGusText, customGameIniText)
                                    Toast.makeText(
                                        context,
                                        "Parsed INI: ClusterId=${analyzedCustomStats.clusterId.ifBlank { "Custom" }}, Taming ${analyzedCustomStats.tamingSpeedMultiplier}x",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TekCyan, contentColor = InkBlack),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Analyze INI Stats", fontSize = 10.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (analyzedCustomStats.clusterId.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    clusterIdQuery = analyzedCustomStats.clusterId
                                    selectedTab = 0
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ArkAmber),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Default.Hub, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "FIND SERVERS WITH EXTRACTED CLUSTER ID: ${analyzedCustomStats.clusterId}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "GameUserSettings.ini [ServerSettings]",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = ParchmentTan
                        )
                        OutlinedTextField(
                            value = customGusText,
                            onValueChange = {
                                customGusText = it
                                analyzedCustomStats = FuseyIniParser.parseIniTexts(it, customGameIniText)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                color = ParchmentLight
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = JournalLeatherDark,
                                unfocusedContainerColor = JournalLeatherDark,
                                focusedBorderColor = TekCyan,
                                unfocusedBorderColor = InkBrown.copy(alpha = 0.4f)
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Game.ini [/script/shootergame.shootergamemode]",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = ParchmentTan
                        )
                        OutlinedTextField(
                            value = customGameIniText,
                            onValueChange = {
                                customGameIniText = it
                                analyzedCustomStats = FuseyIniParser.parseIniTexts(customGusText, it)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.5.sp,
                                color = ParchmentLight
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = JournalLeatherDark,
                                unfocusedContainerColor = JournalLeatherDark,
                                focusedBorderColor = TekCyan,
                                unfocusedBorderColor = InkBrown.copy(alpha = 0.4f)
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Analyzed Stats Visual Dashboard
                        IniStatsDisplayCard(
                            stats = analyzedCustomStats,
                            serverTitle = if (analyzedCustomStats.clusterId.isNotBlank()) "Cluster: ${analyzedCustomStats.clusterId}" else "Custom Server Config",
                            onApplyRates = {
                                onApplyServerRates(analyzedCustomStats, analyzedCustomStats.clusterId.ifBlank { "Custom INI Server" })
                                Toast.makeText(context, "Applied INI rates to Dinodex Calculator!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }

                2 -> {
                    // TAB 2: TRACK MY SERVER
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "TRACK YOUR ARK SERVER & CLUSTER ID",
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = ArkAmber
                        )
                        Text(
                            text = "Register your Official or Unofficial server and Cluster ID to track its status, mods, connect commands, and multipliers.",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = InkFaded
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = customServerNameInput,
                            onValueChange = { customServerNameInput = it },
                            label = { Text("Server Name", fontSize = 11.sp) },
                            placeholder = { Text("e.g. [ASA] My Tribe PvP Server", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = JournalLeatherDark,
                                unfocusedContainerColor = JournalLeatherDark,
                                focusedBorderColor = TekCyan,
                                unfocusedBorderColor = InkBrown
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = customClusterNameInput,
                                onValueChange = { customClusterNameInput = it },
                                label = { Text("Cluster Name", fontSize = 11.sp) },
                                placeholder = { Text("e.g. TribeCluster", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = JournalLeatherDark,
                                    unfocusedContainerColor = JournalLeatherDark,
                                    focusedBorderColor = TekCyan,
                                    unfocusedBorderColor = InkBrown
                                )
                            )

                            OutlinedTextField(
                                value = customClusterIdInput,
                                onValueChange = { customClusterIdInput = it },
                                label = { Text("Cluster ID # (INI)", fontSize = 11.sp) },
                                placeholder = { Text("e.g. TribeCluster01", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = JournalLeatherDark,
                                    unfocusedContainerColor = JournalLeatherDark,
                                    focusedBorderColor = ArkAmber,
                                    unfocusedBorderColor = InkBrown
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = customMapInput,
                                onValueChange = { customMapInput = it },
                                label = { Text("Map", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = JournalLeatherDark,
                                    unfocusedContainerColor = JournalLeatherDark,
                                    focusedBorderColor = TekCyan,
                                    unfocusedBorderColor = InkBrown
                                )
                            )

                            OutlinedTextField(
                                value = customIpInput,
                                onValueChange = { customIpInput = it },
                                label = { Text("Server IP:Port", fontSize = 11.sp) },
                                placeholder = { Text("e.g. 192.168.1.100:7777", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = JournalLeatherDark,
                                    unfocusedContainerColor = JournalLeatherDark,
                                    focusedBorderColor = TekCyan,
                                    unfocusedBorderColor = InkBrown
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Server Type & Mods selectors for custom server
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = !customIsOfficial,
                                onClick = { customIsOfficial = false },
                                label = { Text("Unofficial", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkAmber,
                                    selectedLabelColor = InkBlack,
                                    containerColor = JournalLeatherDark,
                                    labelColor = ParchmentTan
                                )
                            )
                            FilterChip(
                                selected = customIsOfficial,
                                onClick = { customIsOfficial = true },
                                label = { Text("Official", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TekCyan,
                                    selectedLabelColor = InkBlack,
                                    containerColor = JournalLeatherDark,
                                    labelColor = ParchmentTan
                                )
                            )
                            FilterChip(
                                selected = customHasMods,
                                onClick = { customHasMods = !customHasMods },
                                label = {
                                    Text(
                                        if (customHasMods) "With Mods" else "Without Mods",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (customHasMods) StampModded else StampHerbivore,
                                    selectedLabelColor = if (customHasMods) InkBlack else Color.White,
                                    containerColor = JournalLeatherDark,
                                    labelColor = ParchmentTan
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                if (customServerNameInput.isBlank() && customClusterIdInput.isBlank()) {
                                    Toast.makeText(context, "Please enter a Server Name or Cluster ID", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                val ipParts = customIpInput.split(":")
                                val ip = ipParts.getOrNull(0)?.ifBlank { "127.0.0.1" } ?: "127.0.0.1"
                                val port = ipParts.getOrNull(1)?.toIntOrNull() ?: 7777
                                val resolvedClusterName = customClusterNameInput
                                    .ifBlank { customClusterIdInput.ifBlank { "Custom Cluster" } }
                                    .trim()
                                val resolvedClusterId = customClusterIdInput
                                    .ifBlank { analyzedCustomStats.clusterId.ifBlank { resolvedClusterName.replace(" ", "_") } }
                                    .trim()

                                val newServer = ArkServerInfo(
                                    serverName = customServerNameInput.ifBlank { "[ASA] $resolvedClusterName - ${customMapInput.trim()}" }.trim(),
                                    clusterName = resolvedClusterName,
                                    isOfficial = customIsOfficial,
                                    mapName = customMapInput.trim(),
                                    ipAddress = ip,
                                    port = port,
                                    currentPlayers = 18,
                                    maxPlayers = 70,
                                    pingMs = 24,
                                    isOnline = true,
                                    activeModsCount = if (customHasMods) analyzedCustomStats.activeModIds.size.coerceAtLeast(4) else 0,
                                    serverStats = analyzedCustomStats.copy(
                                        clusterId = resolvedClusterId,
                                        activeModIds = if (customHasMods) analyzedCustomStats.activeModIds else emptyList()
                                    )
                                )
                                customSavedServers = listOf(newServer) + customSavedServers
                                Toast.makeText(context, "Saved ${newServer.serverName} (Cluster ID: $resolvedClusterId)!", Toast.LENGTH_SHORT).show()
                                customServerNameInput = ""
                                customIpInput = ""
                                selectedTab = 0
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ArkAmber, contentColor = InkBlack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SAVE SERVER & CLUSTER TO RADAR", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }

                        if (customSavedServers.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "SAVED SERVERS (${customSavedServers.size})",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = ParchmentTan
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            customSavedServers.forEach { server ->
                                FuseyServerCard(
                                    server = server,
                                    isActive = server.serverName == activeServerName,
                                    onInspectIni = { inspectingServer = server },
                                    onSelectClusterId = { clickedId ->
                                        clusterIdQuery = clickedId
                                        selectedTab = 0
                                    },
                                    onApplyRates = {
                                        onApplyServerRates(server.serverStats, server.serverName)
                                        Toast.makeText(context, "Applied rates from ${server.serverName}!", Toast.LENGTH_SHORT).show()
                                    },
                                    onCopyConnect = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Ark Server Connect", server.connectCommand)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Copied join command!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Sheet for Inspecting Server INI Breakdown
    if (inspectingServer != null) {
        val s = inspectingServer!!
        ModalBottomSheet(
            onDismissRequest = { inspectingServer = null },
            containerColor = JournalLeatherSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.serverName,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = ArkAmber,
                            maxLines = 2
                        )
                        Text(
                            text = "Cluster: ${s.clusterName} • ClusterId: ${s.clusterId} • Map: ${s.mapName}",
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TekCyan
                        )
                    }
                    IconButton(onClick = { inspectingServer = null }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = ParchmentTan)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                IniStatsDisplayCard(
                    stats = s.serverStats,
                    serverTitle = s.serverName,
                    onApplyRates = {
                        onApplyServerRates(s.serverStats, s.serverName)
                        Toast.makeText(context, "Applied ${s.clusterName} rates to Dinodex Calculator!", Toast.LENGTH_SHORT).show()
                        inspectingServer = null
                    }
                )
            }
        }
    }
}

@Composable
fun FuseyServerCard(
    server: ArkServerInfo,
    isActive: Boolean,
    onInspectIni: () -> Unit,
    onSelectClusterId: (String) -> Unit = {},
    onApplyRates: () -> Unit,
    onCopyConnect: () -> Unit
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) TekCyan else InkBrown.copy(alpha = 0.4f),
                shape = RoundedCornerShape(8.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) JournalLeatherDark.copy(alpha = 0.95f) else JournalLeatherDark
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Top Row: Official/Unofficial Badge, Cluster Tag, Mods Badge, Platform/Build (ArkStatus), Players & Ping
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Official vs Unofficial Badge
                    Box(
                        modifier = Modifier
                            .background(
                                if (server.isOfficial) TekCyan.copy(alpha = 0.2f) else ArkAmber.copy(alpha = 0.18f),
                                RoundedCornerShape(4.dp)
                            )
                            .border(
                                0.8.dp,
                                if (server.isOfficial) TekCyan else ArkAmber,
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (server.isOfficial) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = TekCyan,
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                            Text(
                                text = if (server.isOfficial) "OFFICIAL" else "UNOFFICIAL",
                                fontSize = 8.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (server.isOfficial) TekCyan else ArkAmber
                            )
                        }
                    }

                    // With Mods vs Without Mods Badge
                    Box(
                        modifier = Modifier
                            .background(
                                if (server.hasMods) StampModded.copy(alpha = 0.2f) else StampHerbivore.copy(alpha = 0.2f),
                                RoundedCornerShape(4.dp)
                            )
                            .border(
                                0.8.dp,
                                if (server.hasMods) StampModded else StampHerbivore,
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (server.hasMods) "MODS (${server.activeModsCount})" else "NO MODS",
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = if (server.hasMods) StampModded else StampHerbivore
                        )
                    }

                    // Map Badge
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF8B6F47).copy(alpha = 0.25f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = server.mapName,
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            color = ParchmentTan
                        )
                    }

                    // ArkStatus Build & Crossplay Platform Badge
                    Box(
                        modifier = Modifier
                            .background(TekCyan.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                            .border(0.6.dp, TekCyan.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${server.buildVersion} • ${server.platformType}",
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TekCyan
                        )
                    }

                    Text(
                        text = "${server.gameVersion} • ${server.gameMode}",
                        fontSize = 8.5.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkFaded
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Players & Ping Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(if (server.isOnline) StampHerbivore else StampCarnivore, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${server.currentPlayers}/${server.maxPlayers}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = if (server.isOnline) StampHerbivore else StampCarnivore
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${server.pingMs}ms",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = InkFaded
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Server Name
            Text(
                text = server.serverName,
                fontSize = 12.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = ArkAmber,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Cluster Name, Clickable Cluster ID # Row, & Direct IP:Port (ArkStatus / BattleMetrics)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Cluster: ${server.clusterName}",
                    fontSize = 9.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = ParchmentTan
                )
                Box(
                    modifier = Modifier
                        .background(TekCyan.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .border(0.7.dp, TekCyan.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .clickable { onSelectClusterId(server.clusterId) }
                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                ) {
                    Text(
                        text = "ClusterId: ${server.clusterId.take(26)}",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = TekCyan
                    )
                }
                Text(
                    text = "IP: ${server.ipAddress}:${server.port}",
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkFaded
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Multipliers Pills (Parsed from INI)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RatePill(label = "TAME", value = "${server.serverStats.tamingSpeedMultiplier}x", color = TekCyan)
                RatePill(label = "HARVEST", value = "${server.serverStats.harvestAmountMultiplier}x", color = ArkAmber)
                RatePill(label = "XP", value = "${server.serverStats.xpMultiplier}x", color = Color(0xFFC4B07B))
                RatePill(label = "MATURE", value = "${server.serverStats.babyMatureSpeedMultiplier}x", color = StampHerbivore)
                RatePill(label = "MAX WILD", value = "Lv ${server.serverStats.maxWildDinoLevel}", color = ParchmentTan)
                if (server.dayCount > 0) {
                    RatePill(label = "DAY", value = "${server.dayCount}", color = InkFaded)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyConnect,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ParchmentTan),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy IP", modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Connect IP", fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    }

                    OutlinedButton(
                        onClick = onInspectIni,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TekCyan),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Tune, contentDescription = "Inspect INI", modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "View INI", fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    }

                    // Quick Check on BattleMetrics / ArkStatus
                    OutlinedButton(
                        onClick = {
                            val bmSearchUrl = ArkServerSearchProvider.BATTLEMETRICS.buildExternalSearchUrl(server.serverName, "")
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(bmSearchUrl)))
                            } catch (_: Exception) {
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF7043)),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.OpenInNew, contentDescription = "BattleMetrics", modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(text = "BM/Status", fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                Button(
                    onClick = onApplyRates,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) StampHerbivore else ArkAmber,
                        contentColor = InkBlack
                    ),
                    modifier = Modifier.height(30.dp)
                ) {
                    if (isActive) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Active", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "ACTIVE", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(imageVector = Icons.Default.Speed, contentDescription = "Apply", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "USE RATES", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RatePill(label: String, value: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
            .border(0.8.dp, color.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$label: ",
                fontSize = 8.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                color = InkFaded
            )
            Text(
                text = value,
                fontSize = 9.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun IniStatsDisplayCard(
    stats: ArkServerIniStats,
    serverTitle: String,
    onApplyRates: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, TekCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(containerColor = JournalLeatherDark),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EXTRACTED INI STATS BREAKDOWN",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        color = ArkAmber
                    )
                    Text(
                        text = serverTitle,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TekCyan
                    )
                }

                Button(
                    onClick = onApplyRates,
                    colors = ButtonDefaults.buttonColors(containerColor = TekCyan, contentColor = InkBlack),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(imageVector = Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "APPLY TO DINODEX", fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Core Multipliers Grid
            Text(
                text = "CORE GAMEPLAY RATES (GameUserSettings.ini)",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = ParchmentTan
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StatLine("TamingSpeedMultiplier", "${stats.tamingSpeedMultiplier}x", TekCyan)
                StatLine("HarvestAmountMultiplier", "${stats.harvestAmountMultiplier}x", ArkAmber)
                StatLine("XPMultiplier", "${stats.xpMultiplier}x", Color(0xFFC4B07B))
                StatLine("DinoCharacterFoodDrainMultiplier", "${stats.dinoFoodDrainMultiplier}x", ParchmentLight)
                StatLine("OverrideOfficialDifficulty", "${stats.overrideOfficialDifficulty} (Max Wild Dino: Lv ${stats.maxWildDinoLevel})", StampHerbivore)
                StatLine("DifficultyOffset", "${stats.difficultyOffset}", InkFaded)
                StatLine("ItemStackSizeMultiplier", "${stats.itemStackSizeMultiplier}x", ParchmentLight)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Breeding & Raising Multipliers
            Text(
                text = "BREEDING & RAISING MULTIPLIERS (Game.ini)",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = ParchmentTan
            )
            Spacer(modifier = Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val matingSpeedDesc = if (stats.matingIntervalMultiplier < 1.0f && stats.matingIntervalMultiplier > 0f) {
                    "${stats.matingIntervalMultiplier}x (${(1f / stats.matingIntervalMultiplier).toInt()}x faster cooldown)"
                } else "${stats.matingIntervalMultiplier}x"
                StatLine("MatingIntervalMultiplier", matingSpeedDesc, TekCyan)
                StatLine("EggHatchSpeedMultiplier", "${stats.eggHatchSpeedMultiplier}x", ArkAmber)
                StatLine("BabyMatureSpeedMultiplier", "${stats.babyMatureSpeedMultiplier}x", StampHerbivore)
                StatLine("BabyCuddleIntervalMultiplier", "${stats.babyCuddleIntervalMultiplier}x", Color(0xFFC4B07B))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Server Flags
            Text(
                text = "SERVER RULES & CONFIG FLAGS",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = ParchmentTan
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FlagBadge("PvE Mode", stats.serverPve)
                FlagBadge("Crosshair", stats.serverCrosshair)
                FlagBadge("Map Player Loc", stats.showMapPlayerLocation)
                FlagBadge("Third Person", stats.allowThirdPerson)
            }

            if (stats.clusterId.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                StatLine("Cluster ID", stats.clusterId, TekCyan)
            }

            if (stats.activeModIds.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                StatLine("ActiveMods", stats.activeModIds.joinToString(", "), ArkAmber)
            }
        }
    }
}

@Composable
fun StatLine(key: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(JournalLeatherSurface.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = key,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            color = ParchmentTan
        )
        Text(
            text = value,
            fontSize = 10.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

@Composable
fun FlagBadge(name: String, enabled: Boolean) {
    Box(
        modifier = Modifier
            .background(
                if (enabled) StampHerbivore.copy(alpha = 0.15f) else StampCarnivore.copy(alpha = 0.12f),
                RoundedCornerShape(4.dp)
            )
            .border(
                0.8.dp,
                if (enabled) StampHerbivore else StampCarnivore,
                RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(
            text = "$name: ${if (enabled) "ON" else "OFF"}",
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = if (enabled) StampHerbivore else StampCarnivore
        )
    }
}
