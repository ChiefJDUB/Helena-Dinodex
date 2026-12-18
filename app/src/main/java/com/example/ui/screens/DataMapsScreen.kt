package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.ArkDataMapLayer
import com.example.data.ArkMapCategory
import com.example.data.ArkMapRegistry
import com.example.data.CreatureEntity
import com.example.data.DinosaurSpawnData
import com.example.data.MapDataCatalog
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.JournalLeatherSurface
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampModded
import com.example.ui.theme.TekCyan

/**
 * Dedicated Data Maps Screen providing authentic Ark Data Maps (https://ark.wiki.gg/wiki/Data_maps):
 * - Creatures Map: Wild dinosaur habitats, spawn distribution & GPS telemetry
 * - Resources Map: Metal, Obsidian, Crystal, Oil, Silica Pearls, Beaver Dams, Element
 * - Explorer Map: Helena Walker expedition notes, dossier caches, artifact caves, obelisks
 * - Region Map: Biomes, temperature ranges, elevation, and hazard ratings
 * - Waypoint (WP) Map: Associated (Name)_WP in-game waypoint and GPS coordinate textures
 */
@Composable
fun DataMapsScreen(
    allCreatures: List<CreatureEntity>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialMapId: String = "the_island"
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedMapId by remember { mutableStateOf(initialMapId) }
    val currentMap = remember(selectedMapId) { ArkMapRegistry.getMapById(selectedMapId) }

    var preferAsa by remember { mutableStateOf(true) }
    var categoryFilter by remember { mutableStateOf(ArkMapCategory.ALL) }
    var mapSearchQuery by remember { mutableStateOf("") }
    var isMapSearchVisible by remember { mutableStateOf(false) }
    var activeLayer by remember { mutableStateOf(ArkDataMapLayer.SPAWN) }

    val officialMapsCount = remember { ArkMapRegistry.ALL_MAPS.count { it.category == ArkMapCategory.OFFICIAL } }
    val customMapsCount = remember { ArkMapRegistry.ALL_MAPS.count { it.category == ArkMapCategory.MODDED } }

    val displayedMaps = remember(categoryFilter, mapSearchQuery) {
        val base = when (categoryFilter) {
            ArkMapCategory.ALL -> ArkMapRegistry.ALL_MAPS
            ArkMapCategory.OFFICIAL -> ArkMapRegistry.ALL_MAPS.filter { it.category == ArkMapCategory.OFFICIAL }
            ArkMapCategory.MODDED -> ArkMapRegistry.ALL_MAPS.filter { it.category == ArkMapCategory.MODDED }
        }
        if (mapSearchQuery.isBlank()) base
        else base.filter {
            it.displayName.contains(mapSearchQuery, ignoreCase = true) ||
                it.shortName.contains(mapSearchQuery, ignoreCase = true) ||
                it.id.contains(mapSearchQuery, ignoreCase = true)
        }
    }

    val mapTelemetry = remember(selectedMapId) { MapDataCatalog.getTelemetryForMap(selectedMapId) }

    val mapCreatures = remember(selectedMapId, allCreatures) {
        DinosaurSpawnData.prioritizeMapCreatures(
            allCreatures = allCreatures,
            mapId = selectedMapId,
            isCustomMap = currentMap.category == ArkMapCategory.MODDED
        )
    }

    var selectedCreatureId by remember(selectedMapId, mapCreatures) {
        mutableStateOf(mapCreatures.firstOrNull()?.id ?: allCreatures.firstOrNull()?.id ?: "")
    }
    val selectedCreature = remember(selectedCreatureId, allCreatures) {
        allCreatures.find { it.id == selectedCreatureId } ?: mapCreatures.firstOrNull()
    }
    val creatureSpawns = remember(selectedCreature, selectedMapId) {
        selectedCreature?.let { DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(it, selectedMapId) } ?: emptyList()
    }

    val resourcePoints = remember(selectedMapId, preferAsa) {
        val all = MapDataCatalog.getResourcePointsForMap(selectedMapId)
        all.filter { MapDataCatalog.matchesEdition(it.editionSupport, preferAsa) }.ifEmpty { all }
    }
    val explorerPoints = remember(selectedMapId, preferAsa) {
        val all = MapDataCatalog.getExplorerPointsForMap(selectedMapId)
        all.filter { MapDataCatalog.matchesEdition(it.editionSupport, preferAsa) }.ifEmpty { all }
    }
    val regionZones = remember(selectedMapId, preferAsa) {
        val all = MapDataCatalog.getRegionZonesForMap(selectedMapId)
        all.filter { MapDataCatalog.matchesEdition(it.editionSupport, preferAsa) }.ifEmpty { all }
    }

    var resourceFilter by remember { mutableStateOf("All") }
    var resourceSearchQuery by remember { mutableStateOf("") }
    val filteredResourcePoints = remember(resourcePoints, resourceFilter, resourceSearchQuery) {
        MapDataCatalog.filterResources(resourcePoints, resourceFilter, resourceSearchQuery)
    }

    var explorerFilter by remember { mutableStateOf("All") }
    var explorerSearchQuery by remember { mutableStateOf("") }
    val filteredExplorerPoints = remember(explorerPoints, explorerFilter, explorerSearchQuery) {
        val byCat = if (explorerFilter == "All") {
            explorerPoints
        } else {
            explorerPoints.filter { it.category.contains(explorerFilter, ignoreCase = true) }
        }
        val trimmed = explorerSearchQuery.trim()
        if (trimmed.isEmpty()) byCat
        else byCat.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.category.contains(trimmed, ignoreCase = true) ||
                it.artifactName.orEmpty().contains(trimmed, ignoreCase = true) ||
                it.journalExcerpt.contains(trimmed, ignoreCase = true)
        }
    }

    var selectedSpawnRegion by remember(selectedMapId, creatureSpawns) { mutableStateOf(creatureSpawns.firstOrNull()) }
    var selectedResourcePoint by remember(selectedMapId, filteredResourcePoints) { mutableStateOf(filteredResourcePoints.firstOrNull()) }
    var selectedExplorerPoint by remember(selectedMapId, filteredExplorerPoints) { mutableStateOf(filteredExplorerPoints.firstOrNull()) }
    var selectedRegionZone by remember(selectedMapId, regionZones) { mutableStateOf(regionZones.firstOrNull()) }
    var customWaypoint by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var mapZoom by remember(selectedMapId) { mutableStateOf(1f) }
    var mapPanOffset by remember(selectedMapId) { mutableStateOf(Offset.Zero) }

    val infiniteTransition = rememberInfiniteTransition(label = "data_map_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "data_map_scale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(JournalLeatherDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("data_maps_screen")
    ) {
        DataMapsTopAppBar(
            currentMapName = currentMap.displayName,
            activeLayer = activeLayer,
            onBack = onBack,
            onSearchToggle = { isMapSearchVisible = !isMapSearchVisible }
        )

        AnimatedVisibility(visible = isMapSearchVisible) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(JournalLeatherSurface)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                OutlinedTextField(
                    value = mapSearchQuery,
                    onValueChange = { mapSearchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search all ${ArkMapRegistry.ALL_MAPS.size} maps (e.g. Dragontopia, Astraeos, Lost Colony)...",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ParchmentTan.copy(alpha = 0.7f)
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = ArkAmber, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (mapSearchQuery.isNotBlank()) {
                            IconButton(onClick = { mapSearchQuery = "" }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = ParchmentTan, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ParchmentLight,
                        unfocusedTextColor = ParchmentTan,
                        focusedBorderColor = ArkAmber,
                        unfocusedBorderColor = InkBrown,
                        focusedContainerColor = JournalLeatherDark,
                        unfocusedContainerColor = JournalLeatherDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("data_maps_search_field")
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // SECTION 1: MAP CATEGORY CHIPS & HORIZONTAL MAP SELECTOR
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = JournalLeatherSurface),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(InkBrown.copy(alpha = 0.6f)))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = categoryFilter == ArkMapCategory.ALL,
                                onClick = { categoryFilter = ArkMapCategory.ALL },
                                label = { Text("All Maps (${ArkMapRegistry.ALL_MAPS.size})", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkAmber,
                                    selectedLabelColor = JournalLeatherDark,
                                    containerColor = JournalLeatherDark,
                                    labelColor = ParchmentTan
                                ),
                                modifier = Modifier.height(32.dp).testTag("filter_all_maps")
                            )
                            FilterChip(
                                selected = categoryFilter == ArkMapCategory.OFFICIAL,
                                onClick = { categoryFilter = ArkMapCategory.OFFICIAL },
                                label = { Text("Official DLC ($officialMapsCount)", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkAmber,
                                    selectedLabelColor = JournalLeatherDark,
                                    containerColor = JournalLeatherDark,
                                    labelColor = ParchmentTan
                                ),
                                modifier = Modifier.height(32.dp).testTag("filter_official_maps")
                            )
                            FilterChip(
                                selected = categoryFilter == ArkMapCategory.MODDED,
                                onClick = { categoryFilter = ArkMapCategory.MODDED },
                                label = { Text("Custom ($customMapsCount)", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StampModded,
                                    selectedLabelColor = Color.White,
                                    containerColor = JournalLeatherDark,
                                    labelColor = ParchmentTan
                                ),
                                modifier = Modifier.height(32.dp).testTag("filter_custom_maps")
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            displayedMaps.forEach { map ->
                                val isSelected = map.id == selectedMapId
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedMapId = map.id },
                                    label = {
                                        Text(
                                            text = map.displayName,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    },
                                    leadingIcon = {
                                        when {
                                            map.id == "dragontopia" -> Text("🐉", fontSize = 11.sp)
                                            map.category == ArkMapCategory.MODDED -> Text("🧩", fontSize = 11.sp)
                                            else -> Icon(imageVector = Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(12.dp))
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(map.primaryColorHex),
                                        selectedLabelColor = Color.White,
                                        containerColor = JournalLeatherDark,
                                        labelColor = ParchmentLight
                                    ),
                                    modifier = Modifier.height(36.dp).testTag("map_chip_${map.id}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Quick ASA Resource Locator strip for The Island, Scorched Earth, Aberration & Extinction
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(JournalLeatherDark.copy(alpha = 0.72f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "ASA RESOURCE LOCATOR (METAL • OBSIDIAN • POLYMER)",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = ArkAmber
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(
                                    "the_island" to "The Island",
                                    "scorched_earth" to "Scorched Earth",
                                    "aberration" to "Aberration",
                                    "extinction" to "Extinction"
                                ).forEach { (mapId, label) ->
                                    val isQuickActive = selectedMapId == mapId && activeLayer == ArkDataMapLayer.RESOURCE
                                    FilterChip(
                                        selected = isQuickActive,
                                        onClick = {
                                            selectedMapId = mapId
                                            preferAsa = true
                                            activeLayer = ArkDataMapLayer.RESOURCE
                                            if (resourceFilter == "All") {
                                                resourceFilter = "Crafting Trio"
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = "⛏ $label",
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = if (isQuickActive) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TekCyan,
                                            selectedLabelColor = JournalLeatherDark,
                                            containerColor = JournalLeatherSurface,
                                            labelColor = ParchmentLight
                                        ),
                                        modifier = Modifier.height(30.dp).testTag("quick_resource_map_$mapId")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 2: MAP HEADER & ASA / ASE VERSION SWITCHER
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.92f)),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(InkBrown.copy(alpha = 0.5f)))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = currentMap.displayName.uppercase(),
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = InkBlack
                                    )
                                    val (badgeText, badgeColor) = when {
                                        currentMap.category == ArkMapCategory.MODDED -> "CUSTOM MAP" to StampModded
                                        currentMap.id == "the_island" -> "OFFICIAL CORE" to Color(0xFF2E7D32)
                                        else -> "OFFICIAL DLC" to Color(0xFF1565C0)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(badgeColor, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = badgeText,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 8.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                                Text(
                                    text = "${currentMap.mapTheme} • ${currentMap.era}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkBrown
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .background(JournalLeatherDark, RoundedCornerShape(6.dp))
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (preferAsa) ArkAmber else Color.Transparent)
                                        .clickable { preferAsa = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("version_toggle_asa")
                                ) {
                                    Text(
                                        text = "ASA",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (preferAsa) JournalLeatherDark else ParchmentTan
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (!preferAsa) ArkAmber else Color.Transparent)
                                        .clickable { preferAsa = false }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("version_toggle_ase")
                                ) {
                                    Text(
                                        text = "ASE",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = if (!preferAsa) JournalLeatherDark else ParchmentTan
                                    )
                                }
                            }
                        }

                        if (currentMap.id in listOf("crystal_isles", "genesis_2", "fjordur", "lost_island")) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "When officially added to ASA the ASA map will be added. (For now using ${currentMap.displayName} Map from ASE)",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = InkBrown
                            )
                        } else if (!preferAsa && currentMap.id in listOf("lost_colony", "dragontopia", "astraeos")) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${currentMap.displayName} is an ASA Official DLC expansion; displaying ASA telemetry while ASE view is selected.",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = InkBrown
                            )
                        }
                    }
                }
            }

            // SECTION 3: DEEP DIVE MAP TELEMETRY (ASE & ASA)
            item {
                MapTelemetryDeepDiveCard(telemetry = mapTelemetry, mapInfo = currentMap, preferAsa = preferAsa)
            }

            // SECTION 4: DATA MAP LAYERS SELECTOR
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = JournalLeatherSurface),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(ArkAmber.copy(alpha = 0.5f)))
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "SELECT DATA MAP LAYER:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = ArkAmber,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Triple(ArkDataMapLayer.SPAWN, "🦖 Creatures", "layer_tab_creatures"),
                                Triple(ArkDataMapLayer.RESOURCE, "⛏️ Resources", "layer_tab_resources"),
                                Triple(ArkDataMapLayer.EXPLORER, "📜 Explorer", "layer_tab_explorer"),
                                Triple(ArkDataMapLayer.REGIONS, "🗺️ Regions", "layer_tab_regions"),
                                Triple(ArkDataMapLayer.WAYPOINTS, "📍 Waypoints (WP)", "layer_tab_waypoints")
                            ).forEach { (layer, label, tag) ->
                                val isSelected = activeLayer == layer
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { activeLayer = layer },
                                    label = {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ArkAmber,
                                        selectedLabelColor = JournalLeatherDark,
                                        containerColor = JournalLeatherDark,
                                        labelColor = ParchmentLight
                                    ),
                                    modifier = Modifier.height(36.dp).testTag(tag)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        when (activeLayer) {
                            ArkDataMapLayer.SPAWN -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Creature:", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = ParchmentTan, modifier = Modifier.padding(end = 4.dp))
                                    mapCreatures.forEach { creature ->
                                        val isSel = creature.id == selectedCreatureId
                                        FilterChip(
                                            selected = isSel,
                                            onClick = { selectedCreatureId = creature.id },
                                            label = { Text(text = creature.name, fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = TekCyan,
                                                selectedLabelColor = JournalLeatherDark,
                                                containerColor = JournalLeatherDark,
                                                labelColor = ParchmentTan
                                            ),
                                            modifier = Modifier.height(30.dp)
                                        )
                                    }
                                }
                            }
                            ArkDataMapLayer.RESOURCE -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            "All",
                                            "Crafting Trio",
                                            "Metal",
                                            "Obsidian",
                                            "Polymer",
                                            "Crystal",
                                            "Oil",
                                            "Silica Pearls",
                                            "Beaver Dam",
                                            "Element",
                                            "Rare Minerals"
                                        ).forEach { res ->
                                            val label = when (res) {
                                                "Crafting Trio" -> "⚡ Metal/Obsidian/Poly"
                                                "Metal" -> "⛏ Metal"
                                                "Obsidian" -> "◆ Obsidian"
                                                "Polymer" -> "🧪 Polymer"
                                                "Rare Minerals" -> "✦ Rare Minerals"
                                                else -> res
                                            }
                                            FilterChip(
                                                selected = resourceFilter == res,
                                                onClick = { resourceFilter = res },
                                                label = { Text(text = label, fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = when (res) {
                                                        "Polymer" -> Color(0xFF00897B)
                                                        "Obsidian" -> Color(0xFF5C6BC0)
                                                        "Rare Minerals" -> Color(0xFFAB47BC)
                                                        "Crafting Trio" -> TekCyan
                                                        else -> ArkAmber
                                                    },
                                                    selectedLabelColor = if (res in listOf("Polymer", "Obsidian", "Rare Minerals")) Color.White else JournalLeatherDark,
                                                    containerColor = JournalLeatherDark,
                                                    labelColor = ParchmentTan
                                                ),
                                                modifier = Modifier
                                                    .height(32.dp)
                                                    .testTag("resource_filter_${res.lowercase().replace(" ", "_")}")
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = resourceSearchQuery,
                                        onValueChange = { resourceSearchQuery = it },
                                        placeholder = {
                                            Text(
                                                text = "Filter nodes (e.g. Volcano, Kairuku, Mantis, Karkinos, Corrupted)...",
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = ParchmentTan.copy(alpha = 0.7f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Search, contentDescription = "Filter resource nodes", tint = ArkAmber, modifier = Modifier.size(16.dp))
                                        },
                                        trailingIcon = {
                                            if (resourceSearchQuery.isNotBlank()) {
                                                IconButton(onClick = { resourceSearchQuery = "" }) {
                                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Clear resource search", tint = ParchmentTan, modifier = Modifier.size(15.dp))
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = ParchmentLight,
                                            unfocusedTextColor = ParchmentTan,
                                            focusedBorderColor = ArkAmber,
                                            unfocusedBorderColor = InkBrown,
                                            focusedContainerColor = JournalLeatherDark,
                                            unfocusedContainerColor = JournalLeatherDark
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("resource_search_input")
                                    )
                                }
                            }
                            ArkDataMapLayer.EXPLORER -> {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf("All", "Helena Note", "Artifact Cave", "Obelisk", "Tek Terminal").forEach { exp ->
                                            FilterChip(
                                                selected = explorerFilter == exp,
                                                onClick = { explorerFilter = exp },
                                                label = { Text(text = exp, fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = ArkAmber,
                                                    selectedLabelColor = JournalLeatherDark,
                                                    containerColor = JournalLeatherDark,
                                                    labelColor = ParchmentTan
                                                ),
                                                modifier = Modifier.height(30.dp)
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = explorerSearchQuery,
                                        onValueChange = { explorerSearchQuery = it },
                                        placeholder = {
                                            Text(
                                                text = "Filter notes, caves, artifacts, watchtowers, runes...",
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = ParchmentTan.copy(alpha = 0.7f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Search, contentDescription = "Filter explorer points", tint = ArkAmber, modifier = Modifier.size(16.dp))
                                        },
                                        trailingIcon = {
                                            if (explorerSearchQuery.isNotBlank()) {
                                                IconButton(onClick = { explorerSearchQuery = "" }) {
                                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Clear explorer search", tint = ParchmentTan, modifier = Modifier.size(15.dp))
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = ParchmentLight,
                                            unfocusedTextColor = ParchmentTan,
                                            focusedBorderColor = ArkAmber,
                                            unfocusedBorderColor = InkBrown,
                                            focusedContainerColor = JournalLeatherDark,
                                            unfocusedContainerColor = JournalLeatherDark
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("explorer_search_input")
                                    )
                                }
                            }
                            ArkDataMapLayer.REGIONS -> Text(
                                text = "Showing canonical biomes, climate temperatures & hazard ratings.",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = ParchmentTan
                            )
                            ArkDataMapLayer.WAYPOINTS -> Text(
                                text = "Showing in-game ${currentMap.shortName}_WP waypoint texture. Tap anywhere on map to read GPS coordinate.",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TekCyan
                            )
                            else -> Unit
                        }
                    }
                }
            }

            // SECTION 5: INTERACTIVE MAP CANVAS VIEWPORT WITH GPS AXIS NUMBERS, ZOOM/PAN & PIN CALLOUTS
            item {
                val primaryUrl = if (activeLayer == ArkDataMapLayer.WAYPOINTS) currentMap.getWaypointMapUrl() else currentMap.getMapImageUrl(preferAsa)
                val editionAltUrl = if (preferAsa) currentMap.aseMapUrl else (currentMap.asaMapUrl ?: currentMap.aseMapUrl)
                val altUrl = if (editionAltUrl == primaryUrl) currentMap.topographicMapUrl else editionAltUrl
                var reloadKey by remember(primaryUrl) { mutableStateOf(0) }
                var useAltUrl by remember(primaryUrl) { mutableStateOf(false) }
                val activeImageUrl = if (useAltUrl) altUrl else primaryUrl

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("data_map_viewport_card"),
                    colors = CardDefaults.cardColors(containerColor = JournalLeatherDark),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(ArkAmber.copy(alpha = 0.6f)))
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Top Legend + Interactive Zoom Controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(JournalLeatherSurface, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (activeLayer == ArkDataMapLayer.RESOURCE) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("⛏ Metal", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFFE0E0E0))
                                    Text("◆ Obs", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF9FA8DA))
                                    Text("🧪 Poly", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF4DB6AC))
                                    Text("(${filteredResourcePoints.size})", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = ArkAmber, fontWeight = FontWeight.Bold)
                                }
                            } else if (activeLayer == ArkDataMapLayer.EXPLORER) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("🏛 Cave", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFFEF9A9A))
                                    Text("🗼 Obelisk", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF80DEEA))
                                    Text("📜 Note", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = ArkAmber)
                                    Text("(${filteredExplorerPoints.size})", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = ParchmentLight, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Text(
                                    text = "${activeLayer.iconEmoji} ${activeLayer.title} • Tap pins or double-tap to zoom",
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = ParchmentTan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(JournalLeatherDark)
                                        .border(1.dp, InkBrown, RoundedCornerShape(4.dp))
                                        .clickable {
                                            mapZoom = (mapZoom - 0.5f).coerceAtLeast(1f)
                                            if (mapZoom <= 1f) mapPanOffset = Offset.Zero
                                        }
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                        .testTag("map_zoom_out")
                                ) {
                                    Text("−", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = ParchmentLight)
                                }
                                Text(
                                    text = "%.1fx".format(mapZoom),
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = ArkAmber
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(JournalLeatherDark)
                                        .border(1.dp, InkBrown, RoundedCornerShape(4.dp))
                                        .clickable {
                                            mapZoom = (mapZoom + 0.5f).coerceAtMost(3f)
                                        }
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                        .testTag("map_zoom_in")
                                ) {
                                    Text("+", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = ParchmentLight)
                                }
                                if (mapZoom > 1f) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(ArkAmber)
                                            .clickable {
                                                mapZoom = 1f
                                                mapPanOffset = Offset.Zero
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .testTag("map_zoom_reset")
                                    ) {
                                        Text("RESET", fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = JournalLeatherDark)
                                    }
                                }
                            }
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.0f)
                                .clip(RoundedCornerShape(6.dp))
                                .clipToBounds()
                                .background(Color(0xFF1E242B))
                        ) {
                            val density = LocalDensity.current
                            val boxWidth = maxWidth
                            val boxHeight = maxHeight
                            val boxWidthPx = with(density) { boxWidth.toPx() }
                            val boxHeightPx = with(density) { boxHeight.toPx() }
                            val maxPanX = ((mapZoom - 1f) * boxWidthPx / 2f).coerceAtLeast(0f)
                            val maxPanY = ((mapZoom - 1f) * boxHeightPx / 2f).coerceAtLeast(0f)
                            val clampedPan = Offset(
                                x = mapPanOffset.x.coerceIn(-maxPanX, maxPanX),
                                y = mapPanOffset.y.coerceIn(-maxPanY, maxPanY)
                            )

                            fun mapLonToX(lon: Float): androidx.compose.ui.unit.Dp {
                                val nx = lon / 100f
                                return boxWidth * (0.5f + (nx - 0.5f) * mapZoom) + with(density) { clampedPan.x.toDp() }
                            }

                            fun mapLatToY(lat: Float): androidx.compose.ui.unit.Dp {
                                val ny = lat / 100f
                                return boxHeight * (0.5f + (ny - 0.5f) * mapZoom) + with(density) { clampedPan.y.toDp() }
                            }

                            fun mapLonToXPx(lon: Float): Float {
                                val nx = lon / 100f
                                return boxWidthPx * (0.5f + (nx - 0.5f) * mapZoom) + clampedPan.x
                            }

                            fun mapLatToYPx(lat: Float): Float {
                                val ny = lat / 100f
                                return boxHeightPx * (0.5f + (ny - 0.5f) * mapZoom) + clampedPan.y
                            }

                            val currentLayerState by rememberUpdatedState(activeLayer)
                            val currentResourceListState by rememberUpdatedState(filteredResourcePoints)
                            val currentExplorerListState by rememberUpdatedState(filteredExplorerPoints)
                            val currentZoomState by rememberUpdatedState(mapZoom)
                            val currentPanState by rememberUpdatedState(clampedPan)
                            val tapThresholdPx = with(density) { 24.dp.toPx() }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(selectedMapId, boxWidthPx, boxHeightPx) {
                                        detectTapGestures(
                                            onDoubleTap = { tapOffset ->
                                                if (currentZoomState > 1f) {
                                                    mapZoom = 1f
                                                    mapPanOffset = Offset.Zero
                                                } else {
                                                    val newZoom = 2f
                                                    val center = Offset(boxWidthPx / 2f, boxHeightPx / 2f)
                                                    val targetPan = (center - tapOffset) * (newZoom - 1f)
                                                    val nextMaxX = (newZoom - 1f) * boxWidthPx / 2f
                                                    val nextMaxY = (newZoom - 1f) * boxHeightPx / 2f
                                                    mapZoom = newZoom
                                                    mapPanOffset = Offset(
                                                        targetPan.x.coerceIn(-nextMaxX, nextMaxX),
                                                        targetPan.y.coerceIn(-nextMaxY, nextMaxY)
                                                    )
                                                }
                                            },
                                            onTap = { tapOffset ->
                                                val z = currentZoomState
                                                val pan = currentPanState
                                                val nx = (((tapOffset.x - pan.x) / boxWidthPx) - 0.5f) / z + 0.5f
                                                val ny = (((tapOffset.y - pan.y) / boxHeightPx) - 0.5f) / z + 0.5f
                                                val lon = (nx * 100f).coerceIn(0f, 100f)
                                                val lat = (ny * 100f).coerceIn(0f, 100f)
                                                customWaypoint = Pair(lat, lon)

                                                when (currentLayerState) {
                                                    ArkDataMapLayer.RESOURCE -> {
                                                        var bestDistSq = tapThresholdPx * tapThresholdPx
                                                        var nearest: com.example.data.MapResourcePoint? = null
                                                        currentResourceListState.forEach { pt ->
                                                            val px = boxWidthPx * (0.5f + (pt.longitude / 100f - 0.5f) * z) + pan.x
                                                            val py = boxHeightPx * (0.5f + (pt.latitude / 100f - 0.5f) * z) + pan.y
                                                            val dx = px - tapOffset.x
                                                            val dy = py - tapOffset.y
                                                            val dSq = dx * dx + dy * dy
                                                            if (dSq <= bestDistSq) {
                                                                bestDistSq = dSq
                                                                nearest = pt
                                                            }
                                                        }
                                                        if (nearest != null) {
                                                            selectedResourcePoint = nearest
                                                        }
                                                    }
                                                    ArkDataMapLayer.EXPLORER -> {
                                                        var bestDistSq = tapThresholdPx * tapThresholdPx
                                                        var nearest: com.example.data.MapExplorerPoint? = null
                                                        currentExplorerListState.forEach { pt ->
                                                            val px = boxWidthPx * (0.5f + (pt.longitude / 100f - 0.5f) * z) + pan.x
                                                            val py = boxHeightPx * (0.5f + (pt.latitude / 100f - 0.5f) * z) + pan.y
                                                            val dx = px - tapOffset.x
                                                            val dy = py - tapOffset.y
                                                            val dSq = dx * dx + dy * dy
                                                            if (dSq <= bestDistSq) {
                                                                bestDistSq = dSq
                                                                nearest = pt
                                                            }
                                                        }
                                                        if (nearest != null) {
                                                            selectedExplorerPoint = nearest
                                                        }
                                                    }
                                                    else -> Unit
                                                }
                                            }
                                        )
                                    }
                                    .then(
                                        if (mapZoom > 1f) {
                                            Modifier.pointerInput(selectedMapId, mapZoom) {
                                                detectDragGestures { change, dragAmount ->
                                                    change.consume()
                                                    mapPanOffset = Offset(
                                                        (mapPanOffset.x + dragAmount.x).coerceIn(-maxPanX, maxPanX),
                                                        (mapPanOffset.y + dragAmount.y).coerceIn(-maxPanY, maxPanY)
                                                    )
                                                }
                                            }
                                        } else Modifier
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer(
                                            scaleX = mapZoom,
                                            scaleY = mapZoom,
                                            translationX = clampedPan.x,
                                            translationY = clampedPan.y
                                        )
                                ) {
                                    key(activeImageUrl, reloadKey) {
                                        SubcomposeAsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(activeImageUrl)
                                                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36")
                                                .addHeader("Referer", "https://ark.wiki.gg/")
                                                .addHeader("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
                                                .allowHardware(false)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = "${currentMap.displayName} Data Map",
                                            contentScale = ContentScale.FillBounds,
                                            loading = {
                                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        CircularProgressIndicator(color = ArkAmber, modifier = Modifier.size(28.dp))
                                                        Spacer(modifier = Modifier.height(6.dp))
                                                        Text("Loading ${currentMap.displayName} Cartography...", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = ParchmentTan)
                                                    }
                                                }
                                            },
                                            error = {
                                                LaunchedEffect(activeImageUrl, useAltUrl) {
                                                    if (!useAltUrl && !altUrl.isNullOrBlank() && altUrl != primaryUrl) {
                                                        useAltUrl = true
                                                    }
                                                }
                                                if (currentMap.localFallbackResId != null) {
                                                    Image(
                                                        painter = painterResource(id = currentMap.localFallbackResId),
                                                        contentDescription = "${currentMap.displayName} Map",
                                                        contentScale = ContentScale.FillBounds,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(
                                                                Brush.radialGradient(
                                                                    colors = listOf(
                                                                        Color(currentMap.primaryColorHex).copy(alpha = 0.28f),
                                                                        Color(0xFF141A21)
                                                                    )
                                                                )
                                                            )
                                                    ) {
                                                        if (currentMap.id == "dragontopia") {
                                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                                val w = size.width
                                                                val h = size.height
                                                                val windEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                                                val windLinks = listOf(
                                                                    Offset(w * 0.22f, h * 0.76f) to Offset(w * 0.49f, h * 0.50f), // SW Elder Tree -> Center Sanctum
                                                                    Offset(w * 0.76f, h * 0.22f) to Offset(w * 0.49f, h * 0.50f), // NE Stormspire -> Center Sanctum
                                                                    Offset(w * 0.22f, h * 0.18f) to Offset(w * 0.76f, h * 0.22f), // NW Frostlands -> NE Stormspire
                                                                    Offset(w * 0.78f, h * 0.78f) to Offset(w * 0.49f, h * 0.50f), // SE Ashbloom -> Center Sanctum
                                                                    Offset(w * 0.58f, h * 0.64f) to Offset(w * 0.49f, h * 0.50f)  // Golden Isles -> Center Sanctum
                                                                )
                                                                windLinks.forEach { (start, end) ->
                                                                    drawLine(
                                                                        color = Color(0xFF00E5FF).copy(alpha = 0.45f),
                                                                        start = start,
                                                                        end = end,
                                                                        strokeWidth = 3f,
                                                                        pathEffect = windEffect
                                                                    )
                                                                }
                                                                val biomeIslands = listOf(
                                                                    Triple(Offset(w * 0.22f, h * 0.76f), w * 0.14f, Color(0xFF2E7D32)), // Elder Tree Wilds (SW)
                                                                    Triple(Offset(w * 0.76f, h * 0.22f), w * 0.13f, Color(0xFFFFB300)), // Stormspire Crags (NE)
                                                                    Triple(Offset(w * 0.22f, h * 0.18f), w * 0.13f, Color(0xFF00ACC1)), // Scarlet Frostlands (NW)
                                                                    Triple(Offset(w * 0.78f, h * 0.78f), w * 0.13f, Color(0xFFFF5722)), // Ashbloom Peaks (SE)
                                                                    Triple(Offset(w * 0.49f, h * 0.50f), w * 0.11f, Color(0xFF7E57C2)), // Elemental Sanctum (Center)
                                                                    Triple(Offset(w * 0.58f, h * 0.64f), w * 0.08f, Color(0xFFFFD54F))  // Golden Isles
                                                                )
                                                                biomeIslands.forEach { (center, radius, color) ->
                                                                    drawOval(
                                                                        color = color.copy(alpha = 0.28f),
                                                                        topLeft = Offset(center.x - radius, center.y - radius * 0.75f),
                                                                        size = Size(radius * 2f, radius * 1.5f)
                                                                    )
                                                                    drawOval(
                                                                        color = color.copy(alpha = 0.7f),
                                                                        topLeft = Offset(center.x - radius, center.y - radius * 0.75f),
                                                                        size = Size(radius * 2f, radius * 1.5f),
                                                                        style = Stroke(width = 2f)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        Row(
                                                            modifier = Modifier
                                                                .align(Alignment.BottomCenter)
                                                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                                                .background(JournalLeatherDark.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Icon(imageVector = Icons.Default.Explore, contentDescription = null, tint = ArkAmber, modifier = Modifier.size(16.dp))
                                                            Text(
                                                                text = if (currentMap.id == "dragontopia") "Dragontopia Skyworld Schematic" else "${currentMap.displayName} Data Grid",
                                                                fontFamily = FontFamily.Monospace,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 10.sp,
                                                                color = ParchmentLight
                                                            )
                                                            OutlinedButton(
                                                                onClick = {
                                                                    if (!useAltUrl && altUrl != primaryUrl) useAltUrl = true
                                                                    else {
                                                                        useAltUrl = false
                                                                        reloadKey++
                                                                    }
                                                                },
                                                                shape = RoundedCornerShape(4.dp),
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                                modifier = Modifier.height(28.dp)
                                                            ) {
                                                                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload Map", tint = ArkAmber, modifier = Modifier.size(11.dp))
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text(
                                                                    text = if (!useAltUrl && altUrl != primaryUrl) "ALT MAP" else "RETRY",
                                                                    fontFamily = FontFamily.Monospace,
                                                                    fontSize = 9.sp,
                                                                    color = ParchmentLight
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    // 10°-90° Coordinate Grid inside zoomed layer
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val w = size.width
                                        val h = size.height
                                        for (i in 1..9) {
                                            val x = (w / 10f) * i
                                            val y = (h / 10f) * i
                                            drawLine(color = Color.White.copy(alpha = 0.14f), start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 1f)
                                            drawLine(color = Color.White.copy(alpha = 0.14f), start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1f)
                                        }
                                    }
                                }

                                // Coordinate Axis Numbers aligned to live zoom/pan
                                for (i in 1..9) {
                                    val coord = i * 10f
                                    val labelVal = "${i * 10}"
                                    val xOff = mapLonToX(coord) - 7.dp
                                    val yOff = mapLatToY(coord) - 6.dp
                                    if (xOff in 0.dp..boxWidth) {
                                        Text(
                                            text = labelVal,
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.White.copy(alpha = 0.7f),
                                            modifier = Modifier.offset(x = xOff, y = 2.dp).background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(2.dp)).padding(horizontal = 2.dp)
                                        )
                                    }
                                    if (yOff in 0.dp..boxHeight) {
                                        Text(
                                            text = labelVal,
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color.White.copy(alpha = 0.7f),
                                            modifier = Modifier.offset(x = 2.dp, y = yOff).background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(2.dp)).padding(horizontal = 2.dp)
                                        )
                                    }
                                }

                                // Crisp Interactive Layer Pins
                                when (activeLayer) {
                                    ArkDataMapLayer.SPAWN -> creatureSpawns.forEach { spawn ->
                                        val isSel = selectedSpawnRegion?.id == spawn.id
                                        Box(
                                            modifier = Modifier
                                                .offset(x = mapLonToX(spawn.longitude) - 24.dp, y = mapLatToY(spawn.latitude) - 24.dp)
                                                .size(48.dp)
                                                .clickable { selectedSpawnRegion = spawn },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(modifier = Modifier.size(24.dp).scale(if (isSel) pulseScale * 1.2f else 1f).clip(CircleShape).background(if (isSel) ArkAmber.copy(alpha = 0.5f) else TekCyan.copy(alpha = 0.35f)))
                                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(if (isSel) ArkAmber else TekCyan).border(1.dp, Color.White, CircleShape))
                                        }
                                    }
                                    ArkDataMapLayer.RESOURCE -> {
                                        Canvas(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .testTag("resource_pins_canvas")
                                        ) {
                                            val w = size.width
                                            val h = size.height
                                            val baseRadius = when {
                                                mapZoom >= 2.2f -> 5.5.dp.toPx()
                                                mapZoom >= 1.4f -> 4.3.dp.toPx()
                                                else -> 3.4.dp.toPx()
                                            }
                                            val borderStroke = 1.0.dp.toPx()

                                            filteredResourcePoints.forEach { res ->
                                                if (res.id == selectedResourcePoint?.id) return@forEach
                                                val cx = w * (0.5f + (res.longitude / 100f - 0.5f) * mapZoom) + clampedPan.x
                                                val cy = h * (0.5f + (res.latitude / 100f - 0.5f) * mapZoom) + clampedPan.y
                                                if (cx < -16f || cx > w + 16f || cy < -16f || cy > h + 16f) return@forEach
                                                val fill = Color(res.primaryColorHex)
                                                when (res.resourceType) {
                                                    "Obsidian", "Crystal", "Rare Minerals" -> {
                                                        val r = baseRadius * 1.12f
                                                        val diamond = Path().apply {
                                                            moveTo(cx, cy - r)
                                                            lineTo(cx + r, cy)
                                                            lineTo(cx, cy + r)
                                                            lineTo(cx - r, cy)
                                                            close()
                                                        }
                                                        drawPath(diamond, color = fill)
                                                        drawPath(diamond, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = borderStroke))
                                                    }
                                                    "Metal", "Element" -> {
                                                        val s = baseRadius * 1.65f
                                                        drawRect(
                                                            color = fill,
                                                            topLeft = Offset(cx - s / 2f, cy - s / 2f),
                                                            size = Size(s, s)
                                                        )
                                                        drawRect(
                                                            color = Color.White.copy(alpha = 0.85f),
                                                            topLeft = Offset(cx - s / 2f, cy - s / 2f),
                                                            size = Size(s, s),
                                                            style = Stroke(width = borderStroke)
                                                        )
                                                    }
                                                    else -> {
                                                        drawCircle(color = fill, radius = baseRadius, center = Offset(cx, cy))
                                                        drawCircle(color = Color.White.copy(alpha = 0.88f), radius = baseRadius, center = Offset(cx, cy), style = Stroke(width = borderStroke))
                                                    }
                                                }
                                            }

                                            selectedResourcePoint?.let { sel ->
                                                val cx = w * (0.5f + (sel.longitude / 100f - 0.5f) * mapZoom) + clampedPan.x
                                                val cy = h * (0.5f + (sel.latitude / 100f - 0.5f) * mapZoom) + clampedPan.y
                                                drawCircle(
                                                    color = ArkAmber.copy(alpha = 0.45f),
                                                    radius = 12.5.dp.toPx() * pulseScale,
                                                    center = Offset(cx, cy)
                                                )
                                                drawCircle(
                                                    color = Color(sel.primaryColorHex),
                                                    radius = 7.2.dp.toPx(),
                                                    center = Offset(cx, cy)
                                                )
                                                drawCircle(
                                                    color = ArkAmber,
                                                    radius = 7.2.dp.toPx(),
                                                    center = Offset(cx, cy),
                                                    style = Stroke(width = 2.2.dp.toPx())
                                                )
                                            }
                                        }

                                        // Live Callout Badge for active selected resource pin
                                        selectedResourcePoint?.let { activeRes ->
                                            val pinX = with(density) { mapLonToXPx(activeRes.longitude).toDp() }
                                            val pinY = with(density) { mapLatToYPx(activeRes.latitude).toDp() }
                                            val calloutWidth = 176.dp
                                            val clampedX = (pinX - calloutWidth / 2).coerceIn(6.dp, (boxWidth - calloutWidth - 6.dp).coerceAtLeast(6.dp))
                                            val showBelow = pinY < 56.dp
                                            val calloutY = if (showBelow) pinY + 18.dp else (pinY - 48.dp).coerceAtLeast(6.dp)
                                            Row(
                                                modifier = Modifier
                                                    .offset(x = clampedX, y = calloutY)
                                                    .width(calloutWidth)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(JournalLeatherDark.copy(alpha = 0.92f))
                                                    .border(1.dp, ArkAmber, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                                                    .testTag("selected_resource_callout"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(activeRes.primaryColorHex))
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = activeRes.name,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = ParchmentLight,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${activeRes.resourceType} • %.1f° / %.1f°".format(activeRes.latitude, activeRes.longitude),
                                                        fontSize = 8.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = ArkAmber,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    ArkDataMapLayer.EXPLORER -> {
                                        Canvas(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .testTag("explorer_pins_canvas")
                                        ) {
                                            val w = size.width
                                            val h = size.height
                                            val baseRadius = when {
                                                mapZoom >= 2.2f -> 5.8.dp.toPx()
                                                mapZoom >= 1.4f -> 4.6.dp.toPx()
                                                else -> 3.8.dp.toPx()
                                            }
                                            val borderStroke = 1.0.dp.toPx()

                                            filteredExplorerPoints.forEach { exp ->
                                                if (exp.id == selectedExplorerPoint?.id) return@forEach
                                                val cx = w * (0.5f + (exp.longitude / 100f - 0.5f) * mapZoom) + clampedPan.x
                                                val cy = h * (0.5f + (exp.latitude / 100f - 0.5f) * mapZoom) + clampedPan.y
                                                if (cx < -16f || cx > w + 16f || cy < -16f || cy > h + 16f) return@forEach
                                                when (exp.category) {
                                                    "Artifact Cave" -> {
                                                        val r = baseRadius * 1.25f
                                                        val tri = Path().apply {
                                                            moveTo(cx, cy - r)
                                                            lineTo(cx + r, cy + r * 0.85f)
                                                            lineTo(cx - r, cy + r * 0.85f)
                                                            close()
                                                        }
                                                        drawPath(tri, color = Color(0xFFE53935))
                                                        drawPath(tri, color = Color.White, style = Stroke(width = borderStroke))
                                                    }
                                                    "Obelisk", "Tek Terminal" -> {
                                                        val r = baseRadius * 1.3f
                                                        val diamond = Path().apply {
                                                            moveTo(cx, cy - r)
                                                            lineTo(cx + r, cy)
                                                            lineTo(cx, cy + r)
                                                            lineTo(cx - r, cy)
                                                            close()
                                                        }
                                                        drawPath(diamond, color = Color(0xFF00ACC1))
                                                        drawPath(diamond, color = Color.White, style = Stroke(width = borderStroke))
                                                    }
                                                    else -> {
                                                        drawCircle(color = ArkAmber, radius = baseRadius, center = Offset(cx, cy))
                                                        drawCircle(color = Color.White, radius = baseRadius, center = Offset(cx, cy), style = Stroke(width = borderStroke))
                                                    }
                                                }
                                            }

                                            selectedExplorerPoint?.let { sel ->
                                                val cx = w * (0.5f + (sel.longitude / 100f - 0.5f) * mapZoom) + clampedPan.x
                                                val cy = h * (0.5f + (sel.latitude / 100f - 0.5f) * mapZoom) + clampedPan.y
                                                val selColor = when (sel.category) {
                                                    "Artifact Cave" -> Color(0xFFE53935)
                                                    "Obelisk", "Tek Terminal" -> Color(0xFF00ACC1)
                                                    else -> ArkAmber
                                                }
                                                drawCircle(
                                                    color = TekCyan.copy(alpha = 0.45f),
                                                    radius = 12.5.dp.toPx() * pulseScale,
                                                    center = Offset(cx, cy)
                                                )
                                                drawCircle(color = selColor, radius = 7.4.dp.toPx(), center = Offset(cx, cy))
                                                drawCircle(color = Color.White, radius = 7.4.dp.toPx(), center = Offset(cx, cy), style = Stroke(width = 2.0.dp.toPx()))
                                            }
                                        }

                                        selectedExplorerPoint?.let { activeExp ->
                                            val pinX = with(density) { mapLonToXPx(activeExp.longitude).toDp() }
                                            val pinY = with(density) { mapLatToYPx(activeExp.latitude).toDp() }
                                            val calloutWidth = 184.dp
                                            val clampedX = (pinX - calloutWidth / 2).coerceIn(6.dp, (boxWidth - calloutWidth - 6.dp).coerceAtLeast(6.dp))
                                            val showBelow = pinY < 56.dp
                                            val calloutY = if (showBelow) pinY + 18.dp else (pinY - 48.dp).coerceAtLeast(6.dp)
                                            Row(
                                                modifier = Modifier
                                                    .offset(x = clampedX, y = calloutY)
                                                    .width(calloutWidth)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(JournalLeatherDark.copy(alpha = 0.92f))
                                                    .border(1.dp, TekCyan, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                                                    .testTag("selected_explorer_callout"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            when (activeExp.category) {
                                                                "Artifact Cave" -> Color(0xFFE53935)
                                                                "Obelisk", "Tek Terminal" -> Color(0xFF00ACC1)
                                                                else -> ArkAmber
                                                            }
                                                        )
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = activeExp.title,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = ParchmentLight,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${activeExp.category} • %.1f° / %.1f°".format(activeExp.latitude, activeExp.longitude),
                                                        fontSize = 8.sp,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = TekCyan,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    ArkDataMapLayer.REGIONS -> regionZones.forEach { reg ->
                                        val isSel = selectedRegionZone?.id == reg.id
                                        Box(
                                            modifier = Modifier
                                                .offset(x = mapLonToX(reg.longitude) - 24.dp, y = mapLatToY(reg.latitude) - 24.dp)
                                                .size(48.dp)
                                                .clickable { selectedRegionZone = reg },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isSel) 22.dp else 16.dp)
                                                    .scale(if (isSel) pulseScale else 1f)
                                                    .clip(CircleShape)
                                                    .background(Color(reg.primaryColorHex))
                                                    .border(1.5.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("🗺", fontSize = if (isSel) 10.sp else 8.sp)
                                            }
                                        }
                                    }
                                    ArkDataMapLayer.WAYPOINTS -> customWaypoint?.let { (lat, lon) ->
                                        Box(
                                            modifier = Modifier
                                                .offset(x = mapLonToX(lon) - 24.dp, y = mapLatToY(lat) - 24.dp)
                                                .size(48.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(modifier = Modifier.size(26.dp).scale(pulseScale).clip(CircleShape).background(TekCyan.copy(alpha = 0.4f)))
                                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = "User Waypoint", tint = Color.Red, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                    else -> Unit
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(JournalLeatherSurface, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "GRID: Lat 10°-90° | Lon 10°-90°", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = ParchmentTan)
                            customWaypoint?.let { (lat, lon) ->
                                Text(text = "PIN: Lat %.1f | Lon %.1f".format(lat, lon), fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TekCyan)
                            } ?: Text(text = "${currentMap.shortName} (${if (preferAsa) "ASA" else "ASE"})", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = ArkAmber)
                        }
                    }
                }
            }

            // SECTION 6: DETAIL CARD + VIRTUALIZED INDEX ROWS FOR CURRENT LAYER
            when (activeLayer) {
                ArkDataMapLayer.SPAWN -> {
                    item(key = "spawn_detail_card") {
                        SpawnRegionDetailCard(
                            spawn = selectedSpawnRegion,
                            creature = selectedCreature,
                            onCopyCommand = { copyToClipboard(context, it, "Spawn command copied!") }
                        )
                    }
                    items(items = creatureSpawns, key = { it.id }) { sp ->
                        DataMapIndexRow(
                            title = sp.regionName,
                            subtitle = "${sp.biome} • ${sp.density.label}",
                            lat = sp.latitude,
                            lon = sp.longitude,
                            accentColor = TekCyan,
                            isSelected = selectedSpawnRegion?.id == sp.id,
                            onClick = { selectedSpawnRegion = sp }
                        )
                    }
                }
                ArkDataMapLayer.RESOURCE -> {
                    item(key = "resource_detail_card") {
                        ResourcePointDetailCard(
                            resource = selectedResourcePoint,
                            onCopyCoords = { copyToClipboard(context, it, "GPS coordinates copied!") },
                            onCopyTeleport = { copyToClipboard(context, it, "Teleport command copied!") }
                        )
                    }
                    if (filteredResourcePoints.isEmpty()) {
                        item(key = "resource_empty_state") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = JournalLeatherSurface),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "No matching '$resourceFilter' resource nodes on ${currentMap.displayName}.",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = ParchmentTan
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            resourceFilter = "All"
                                            resourceSearchQuery = ""
                                        },
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text("SHOW ALL RESOURCES", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = ArkAmber)
                                    }
                                }
                            }
                        }
                    } else {
                        items(items = filteredResourcePoints, key = { it.id }) { res ->
                            DataMapIndexRow(
                                title = res.name,
                                subtitle = "${res.resourceType} • ${res.density}",
                                lat = res.latitude,
                                lon = res.longitude,
                                accentColor = Color(res.primaryColorHex),
                                isSelected = selectedResourcePoint?.id == res.id,
                                onClick = { selectedResourcePoint = res }
                            )
                        }
                    }
                }
                ArkDataMapLayer.EXPLORER -> {
                    item(key = "explorer_detail_card") {
                        ExplorerPointDetailCard(
                            explorer = selectedExplorerPoint,
                            onCopyCoords = { copyToClipboard(context, it, "Cave/Note coordinates copied!") }
                        )
                    }
                    if (filteredExplorerPoints.isEmpty()) {
                        item(key = "explorer_empty_state") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = JournalLeatherSurface),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "No matching explorer locations on ${currentMap.displayName}.",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = ParchmentTan
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            explorerFilter = "All"
                                            explorerSearchQuery = ""
                                        },
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text("SHOW ALL EXPLORER POINTS", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = ArkAmber)
                                    }
                                }
                            }
                        }
                    } else {
                        items(items = filteredExplorerPoints, key = { it.id }) { exp ->
                            DataMapIndexRow(
                                title = exp.title,
                                subtitle = "${exp.category}${exp.artifactName?.let { " • $it" } ?: ""}",
                                lat = exp.latitude,
                                lon = exp.longitude,
                                accentColor = if (exp.category == "Artifact Cave") Color(0xFFE53935) else ArkAmber,
                                isSelected = selectedExplorerPoint?.id == exp.id,
                                onClick = { selectedExplorerPoint = exp }
                            )
                        }
                    }
                }
                ArkDataMapLayer.REGIONS -> {
                    item(key = "region_detail_card") {
                        RegionZoneDetailCard(region = selectedRegionZone)
                    }
                    items(items = regionZones, key = { it.id }) { reg ->
                        DataMapIndexRow(
                            title = reg.name,
                            subtitle = "${reg.tempRange} • ${reg.hazardRating}",
                            lat = reg.latitude,
                            lon = reg.longitude,
                            accentColor = Color(reg.primaryColorHex),
                            isSelected = selectedRegionZone?.id == reg.id,
                            onClick = { selectedRegionZone = reg }
                        )
                    }
                }
                ArkDataMapLayer.WAYPOINTS -> {
                    item(key = "waypoint_detail_card") {
                        WaypointOverlayDetailCard(
                            customWaypoint = customWaypoint,
                            mapInfo = currentMap,
                            onCopyTeleport = { copyToClipboard(context, it, "Teleport command copied!") }
                        )
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun DataMapsTopAppBar(
    currentMapName: String,
    activeLayer: ArkDataMapLayer,
    onBack: () -> Unit,
    onSearchToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(JournalLeatherDark)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp).testTag("data_maps_back_button")
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Dinodex", tint = ArkAmber)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "ARK DATA MAPS", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black, fontSize = 14.sp, color = ParchmentLight)
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.background(ArkAmber, RoundedCornerShape(3.dp)).padding(horizontal = 4.dp, vertical = 1.dp)) {
                        Text(text = activeLayer.name, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = JournalLeatherDark)
                    }
                }
                Text(text = "$currentMapName • ark.wiki.gg/wiki/Data_maps", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = ParchmentTan)
            }
        }

        IconButton(
            onClick = onSearchToggle,
            modifier = Modifier.size(48.dp).testTag("data_maps_toggle_search_button")
        ) {
            Icon(imageVector = Icons.Default.Search, contentDescription = "Search Maps", tint = ArkAmber)
        }
    }
}

private fun copyToClipboard(context: Context, text: String, message: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Ark Cartography", text))
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
