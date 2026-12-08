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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.ArkDataMapLayer
import com.example.data.ArkMapCategory
import com.example.data.ArkMapInfo
import com.example.data.ArkMapRegistry
import com.example.data.CreatureEntity
import com.example.data.DinosaurSpawnData
import com.example.data.MapDataCatalog
import com.example.data.MapExplorerPoint
import com.example.data.MapRegionZone
import com.example.data.MapResourcePoint
import com.example.data.SpawnDensity
import com.example.data.SpawnRegion
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.JournalLeatherSurface
import com.example.ui.theme.ParchmentDark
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
 *
 * Supports all 14 official ASA maps and 17 custom / modded maps (including Dragontopia,
 * Astraeos, Thaloria, Forglar, Svartalfheim, etc.) with dynamic ASA / ASE version switching.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataMapsScreen(
    allCreatures: List<CreatureEntity>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialMapId: String = "the_island"
) {
    // Handle physical/virtual back navigation cleanly
    BackHandler(onBack = onBack)

    val context = LocalContext.current

    // Active selected map
    var selectedMapId by remember { mutableStateOf(initialMapId) }
    val currentMap = remember(selectedMapId) {
        ArkMapRegistry.getMapById(selectedMapId)
    }

    // ASA vs ASE version switch
    var preferAsa by remember { mutableStateOf(true) }

    // Map Category filter: All (31), Official ASA (14), Custom / Modded (17)
    var categoryFilter by remember { mutableStateOf(ArkMapCategory.ALL) }

    // Search query for maps
    var mapSearchQuery by remember { mutableStateOf("") }
    var isMapSearchVisible by remember { mutableStateOf(false) }

    // Active data layer: Creatures, Resources, Explorer, Regions, Waypoints (WP)
    var activeLayer by remember { mutableStateOf(ArkDataMapLayer.SPAWN) }

    // Filtered maps list
    val displayedMaps = remember(categoryFilter, mapSearchQuery) {
        val base = when (categoryFilter) {
            ArkMapCategory.ALL -> ArkMapRegistry.ALL_MAPS
            ArkMapCategory.OFFICIAL -> ArkMapRegistry.ALL_MAPS.filter {
                it.category == ArkMapCategory.OFFICIAL ||
                it.id == "lost_colony" ||
                it.id == "astraeos"
            }
            ArkMapCategory.MODDED -> ArkMapRegistry.ALL_MAPS.filter {
                it.category == ArkMapCategory.MODDED
            }
        }
        if (mapSearchQuery.isBlank()) {
            base
        } else {
            base.filter {
                it.displayName.contains(mapSearchQuery, ignoreCase = true) ||
                it.shortName.contains(mapSearchQuery, ignoreCase = true) ||
                it.id.contains(mapSearchQuery, ignoreCase = true)
            }
        }
    }

    // Creatures that spawn naturally on this map
    val mapCreatures = remember(selectedMapId, allCreatures) {
        allCreatures.filter { creature ->
            DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(creature, selectedMapId).isNotEmpty()
        }.ifEmpty {
            // If modded map has no explicit spawns yet, fallback to all modded or core creatures
            if (currentMap.category == ArkMapCategory.MODDED) {
                allCreatures.filter { it.isModded }
            } else {
                allCreatures.take(15)
            }
        }
    }

    // Active selected creature for Creature Map layer
    var selectedCreatureId by remember(selectedMapId, mapCreatures) {
        mutableStateOf(mapCreatures.firstOrNull()?.id ?: allCreatures.firstOrNull()?.id ?: "")
    }

    val selectedCreature = remember(selectedCreatureId, allCreatures) {
        allCreatures.find { it.id == selectedCreatureId } ?: mapCreatures.firstOrNull()
    }

    // Spawns for the selected creature on this map
    val creatureSpawns = remember(selectedCreature, selectedMapId) {
        if (selectedCreature != null) {
            DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(selectedCreature, selectedMapId)
        } else {
            emptyList()
        }
    }

    // Resources points for this map
    val resourcePoints = remember(selectedMapId) {
        MapDataCatalog.getResourcePointsForMap(selectedMapId)
    }

    // Explorer points for this map
    val explorerPoints = remember(selectedMapId) {
        MapDataCatalog.getExplorerPointsForMap(selectedMapId)
    }

    // Regions for this map
    val regionZones = remember(selectedMapId) {
        MapDataCatalog.getRegionZonesForMap(selectedMapId)
    }

    // Resource sub-filter: "All", "Metal", "Crystal", "Obsidian", "Oil", "Silica Pearls", "Beaver Dam", "Element"
    var resourceFilter by remember { mutableStateOf("All") }
    val filteredResourcePoints = remember(resourcePoints, resourceFilter) {
        if (resourceFilter == "All") resourcePoints
        else resourcePoints.filter { it.resourceType.equals(resourceFilter, ignoreCase = true) }
    }

    // Explorer sub-filter: "All", "Helena Note", "Artifact Cave", "Obelisk"
    var explorerFilter by remember { mutableStateOf("All") }
    val filteredExplorerPoints = remember(explorerPoints, explorerFilter) {
        if (explorerFilter == "All") explorerPoints
        else explorerPoints.filter { it.category.contains(explorerFilter, ignoreCase = true) }
    }

    // Selected items for bottom detail sheet
    var selectedSpawnRegion by remember(selectedMapId, creatureSpawns) {
        mutableStateOf(creatureSpawns.firstOrNull())
    }
    var selectedResourcePoint by remember(selectedMapId, resourcePoints) {
        mutableStateOf(resourcePoints.firstOrNull())
    }
    var selectedExplorerPoint by remember(selectedMapId, explorerPoints) {
        mutableStateOf(explorerPoints.firstOrNull())
    }
    var selectedRegionZone by remember(selectedMapId, regionZones) {
        mutableStateOf(regionZones.firstOrNull())
    }

    // Custom waypoint crosshair placed on the map (Lat, Lon)
    var customWaypoint by remember { mutableStateOf<Pair<Float, Float>?>(null) }

    // Pulsing animation for map radar markers
    val infiniteTransition = rememberInfiniteTransition(label = "data_map_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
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
        // TOP APP BAR
        DataMapsTopAppBar(
            currentMapName = currentMap.displayName,
            activeLayer = activeLayer,
            onBack = onBack,
            onSearchToggle = { isMapSearchVisible = !isMapSearchVisible }
        )

        // MAP SEARCH BAR (Optional collapse)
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
                            text = "Search all 31 maps (e.g. Dragontopia, Island, Forglar)...",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ParchmentTan.copy(alpha = 0.7f)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = ArkAmber,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (mapSearchQuery.isNotBlank()) {
                            IconButton(onClick = { mapSearchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = ParchmentTan,
                                    modifier = Modifier.size(16.dp)
                                )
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

        // SCROLLABLE BODY CONTENT
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // SECTION 1: MAP CATEGORY TABS & HORIZONTAL MAP SELECTOR
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = JournalLeatherSurface),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = SolidColor(InkBrown.copy(alpha = 0.6f))
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        // Category Tabs: All (31), Official ASA (14), Custom Maps (17)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = categoryFilter == ArkMapCategory.ALL,
                                onClick = { categoryFilter = ArkMapCategory.ALL },
                                label = { Text("All Maps (31)", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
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
                                label = { Text("Official ASA (14)", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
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
                                label = { Text("Custom (17)", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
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

                        // Horizontal list of maps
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
                                        if (map.id == "dragontopia") {
                                            Text("🐉", fontSize = 11.sp)
                                        } else if (map.category == ArkMapCategory.MODDED) {
                                            Text("🧩", fontSize = 11.sp)
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Explore,
                                                contentDescription = null,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(map.primaryColorHex),
                                        selectedLabelColor = Color.White,
                                        containerColor = JournalLeatherDark,
                                        labelColor = ParchmentLight
                                    ),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag("map_chip_${map.id}")
                                )
                            }
                        }
                    }
                }
            }

            // SECTION 2: MAP HEADER & ASA / ASE VERSION SWITCHER
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.90f)),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = SolidColor(InkBrown.copy(alpha = 0.5f))
                    )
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
                                    if (currentMap.id == "dragontopia") {
                                        Box(
                                            modifier = Modifier
                                                .background(StampModded, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "DRAGONTOPIA MOD",
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                color = Color.White
                                            )
                                        }
                                    } else if (currentMap.category == ArkMapCategory.MODDED) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF5C6BC0), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "CUSTOM MAP",
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 8.sp,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = currentMap.mapTheme,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ArkAmber
                                )
                            }

                            // ASA vs ASE VERSION TOGGLE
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

                        // Version note (e.g. Genesis 2, Crystal Isles, Fjordur, Lost Island)
                        if (currentMap.id in listOf("crystal_isles", "genesis_2", "fjordur", "lost_island")) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ℹ️ When officially added to ASA the ASA map will be added. (For now using ${currentMap.displayName} Map from ASE)",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = InkBrown
                            )
                        } else if (currentMap.id == "dragontopia") {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "🐉 Dragontopia Ascended: Features floating celestial peaks, volcanic wyrm trenches, and mythical dragon nesting grounds.",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = InkBrown
                            )
                        }
                    }
                }
            }

            // SECTION 3: DATA MAP LAYERS SELECTOR
            // 🦖 Creatures | ⛏️ Resources | 📜 Explorer | 🗺️ Regions | 📍 Waypoints (WP)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = JournalLeatherSurface),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = SolidColor(ArkAmber.copy(alpha = 0.5f))
                    )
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
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag(tag)
                                )
                            }
                        }

                        // SUB-LAYER CONTROLS
                        Spacer(modifier = Modifier.height(6.dp))

                        when (activeLayer) {
                            ArkDataMapLayer.SPAWN -> {
                                // Creature selector row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Creature:",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = ParchmentTan,
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                    mapCreatures.forEach { creature ->
                                        val isSel = creature.id == selectedCreatureId
                                        FilterChip(
                                            selected = isSel,
                                            onClick = { selectedCreatureId = creature.id },
                                            label = {
                                                Text(
                                                    text = creature.name,
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            },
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
                                // Resource type filter chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf("All", "Metal", "Crystal", "Obsidian", "Oil", "Silica Pearls", "Beaver Dam", "Element").forEach { res ->
                                        val isSel = resourceFilter == res
                                        FilterChip(
                                            selected = isSel,
                                            onClick = { resourceFilter = res },
                                            label = {
                                                Text(
                                                    text = res,
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            },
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
                            }

                            ArkDataMapLayer.EXPLORER -> {
                                // Explorer category filter chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf("All", "Helena Note", "Artifact Cave", "Obelisk").forEach { exp ->
                                        val isSel = explorerFilter == exp
                                        FilterChip(
                                            selected = isSel,
                                            onClick = { explorerFilter = exp },
                                            label = {
                                                Text(
                                                    text = exp,
                                                    fontSize = 10.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            },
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
                            }

                            ArkDataMapLayer.REGIONS -> {
                                Text(
                                    text = "🗺️ Showing canonical biomes, climate temperatures & hazard ratings.",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = ParchmentTan
                                )
                            }

                            ArkDataMapLayer.WAYPOINTS -> {
                                Text(
                                    text = "📍 Showing in-game (Name)_WP waypoint texture. Tap anywhere on map to read GPS coordinate.",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = TekCyan
                                )
                            }

                            else -> Unit
                        }
                    }
                }
            }

            // SECTION 4: THE INTERACTIVE MAP CANVAS VIEWPORT
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("data_map_viewport_card"),
                    colors = CardDefaults.cardColors(containerColor = JournalLeatherDark),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = SolidColor(ArkAmber.copy(alpha = 0.6f))
                    )
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        // Map Image with Interactive Overlay
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.0f) // Ark maps are standard square aspect ratio
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1E242B))
                        ) {
                            val boxWidth = maxWidth
                            val boxHeight = maxHeight

                            // Active map image URL:
                            // If Waypoint layer selected, use associated (Name)_WP texture!
                            // Otherwise use getMapImageUrl(preferAsa)
                            val activeImageUrl = if (activeLayer == ArkDataMapLayer.WAYPOINTS) {
                                currentMap.getWaypointMapUrl()
                            } else {
                                currentMap.getMapImageUrl(preferAsa)
                            }

                            // 1. BASE MAP IMAGE (Async Coil)
                            SubcomposeAsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(activeImageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "${currentMap.displayName} Data Map",
                                contentScale = ContentScale.FillBounds,
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            CircularProgressIndicator(
                                                color = ArkAmber,
                                                modifier = Modifier.size(28.dp)
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Loading ${currentMap.displayName} Cartography...",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 9.sp,
                                                color = ParchmentTan
                                            )
                                        }
                                    }
                                },
                                error = {
                                    // Fallback to local drawable if available, or textured placeholder
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(currentMap.primaryColorHex).copy(alpha = 0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(16.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Explore,
                                                contentDescription = null,
                                                tint = ArkAmber,
                                                modifier = Modifier.size(36.dp)
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "${currentMap.displayName} Data Grid",
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = ParchmentLight
                                            )
                                            Text(
                                                text = "ark.wiki.gg/wiki/${currentMap.displayName.replace(" ", "_")}",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 8.sp,
                                                color = ParchmentTan
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectTapGestures { offset ->
                                            // Convert tap pixel offset to in-game Lat / Lon (0.0 to 100.0)
                                            val lon = (offset.x / size.width) * 100f
                                            val lat = (offset.y / size.height) * 100f
                                            customWaypoint = Pair(lat, lon)
                                        }
                                    }
                            )

                            // 2. COORDINATE GRID OVERLAY (Standard 10 to 90 Ark GPS Lines)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                // Draw subtle GPS coordinate grid lines every 10%
                                for (i in 1..9) {
                                    val x = (w / 10f) * i
                                    val y = (h / 10f) * i

                                    // Vertical lines (Longitude)
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.12f),
                                        start = Offset(x, 0f),
                                        end = Offset(x, h),
                                        strokeWidth = 1f
                                    )
                                    // Horizontal lines (Latitude)
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.12f),
                                        start = Offset(0f, y),
                                        end = Offset(w, y),
                                        strokeWidth = 1f
                                    )
                                }
                            }

                            // 3. LAYER SPECIFIC MARKERS
                            when (activeLayer) {
                                ArkDataMapLayer.SPAWN -> {
                                    // Plot creature spawns
                                    creatureSpawns.forEach { spawn ->
                                        val isSel = selectedSpawnRegion?.id == spawn.id
                                        val xOffset = boxWidth * (spawn.longitude / 100f)
                                        val yOffset = boxHeight * (spawn.latitude / 100f)

                                        Box(
                                            modifier = Modifier
                                                .offset(x = xOffset - 12.dp, y = yOffset - 12.dp)
                                                .size(24.dp)
                                                .clickable { selectedSpawnRegion = spawn },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            // Glowing pulse ring
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .scale(if (isSel) pulseScale * 1.2f else 1.0f)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSel) ArkAmber.copy(alpha = 0.5f)
                                                        else TekCyan.copy(alpha = 0.35f)
                                                    )
                                            )
                                            // Center icon/pin
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSel) ArkAmber else TekCyan)
                                                    .border(1.dp, Color.White, CircleShape)
                                            )
                                        }
                                    }
                                }

                                ArkDataMapLayer.RESOURCE -> {
                                    // Plot resource points
                                    filteredResourcePoints.forEach { res ->
                                        val isSel = selectedResourcePoint?.id == res.id
                                        val xOffset = boxWidth * (res.longitude / 100f)
                                        val yOffset = boxHeight * (res.latitude / 100f)

                                        Box(
                                            modifier = Modifier
                                                .offset(x = xOffset - 12.dp, y = yOffset - 12.dp)
                                                .size(24.dp)
                                                .clickable { selectedResourcePoint = res },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isSel) 20.dp else 14.dp)
                                                    .scale(if (isSel) pulseScale else 1.0f)
                                                    .clip(CircleShape)
                                                    .background(Color(res.primaryColorHex))
                                                    .border(1.5.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = when (res.resourceType) {
                                                        "Metal" -> "⛏"
                                                        "Obsidian" -> "◆"
                                                        "Crystal" -> "✦"
                                                        "Oil" -> "💧"
                                                        "Silica Pearls" -> "⚪"
                                                        "Beaver Dam" -> "🪵"
                                                        "Element" -> "⚡"
                                                        else -> "•"
                                                    },
                                                    fontSize = if (isSel) 9.sp else 7.sp,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }

                                ArkDataMapLayer.EXPLORER -> {
                                    // Plot explorer notes and artifact caves
                                    filteredExplorerPoints.forEach { exp ->
                                        val isSel = selectedExplorerPoint?.id == exp.id
                                        val xOffset = boxWidth * (exp.longitude / 100f)
                                        val yOffset = boxHeight * (exp.latitude / 100f)

                                        Box(
                                            modifier = Modifier
                                                .offset(x = xOffset - 12.dp, y = yOffset - 12.dp)
                                                .size(24.dp)
                                                .clickable { selectedExplorerPoint = exp },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isSel) 22.dp else 16.dp)
                                                    .scale(if (isSel) pulseScale else 1.0f)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        when (exp.category) {
                                                            "Artifact Cave" -> Color(0xFFE53935)
                                                            "Obelisk" -> Color(0xFF00ACC1)
                                                            else -> ArkAmber
                                                        }
                                                    )
                                                    .border(1.dp, Color.White, RoundedCornerShape(4.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = when (exp.category) {
                                                        "Artifact Cave" -> "🏛"
                                                        "Obelisk" -> "🗼"
                                                        else -> "📜"
                                                    },
                                                    fontSize = if (isSel) 10.sp else 8.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                ArkDataMapLayer.REGIONS -> {
                                    // Plot region biome zones
                                    regionZones.forEach { reg ->
                                        val isSel = selectedRegionZone?.id == reg.id
                                        val xOffset = boxWidth * (reg.longitude / 100f)
                                        val yOffset = boxHeight * (reg.latitude / 100f)

                                        Box(
                                            modifier = Modifier
                                                .offset(x = xOffset - 14.dp, y = yOffset - 14.dp)
                                                .size(28.dp)
                                                .clickable { selectedRegionZone = reg },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isSel) 22.dp else 16.dp)
                                                    .scale(if (isSel) pulseScale else 1.0f)
                                                    .clip(CircleShape)
                                                    .background(Color(reg.primaryColorHex))
                                                    .border(1.5.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("🌲", fontSize = if (isSel) 10.sp else 8.sp)
                                            }
                                        }
                                    }
                                }

                                ArkDataMapLayer.WAYPOINTS -> {
                                    // Custom user waypoint pin placed by tapping
                                    customWaypoint?.let { (lat, lon) ->
                                        val xOffset = boxWidth * (lon / 100f)
                                        val yOffset = boxHeight * (lat / 100f)

                                        Box(
                                            modifier = Modifier
                                                .offset(x = xOffset - 14.dp, y = yOffset - 14.dp)
                                                .size(28.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .scale(pulseScale)
                                                    .clip(CircleShape)
                                                    .background(TekCyan.copy(alpha = 0.4f))
                                            )
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = "User Waypoint",
                                                tint = Color.Red,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }

                                else -> Unit
                            }
                        }

                        // GPS Coordinate readout footer on the map
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(JournalLeatherSurface, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "COORD: Lat 10°-90° | Lon 10°-90°",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = ParchmentTan
                            )
                            customWaypoint?.let { (lat, lon) ->
                                Text(
                                    text = "TARGET: Lat %.1f | Lon %.1f".format(lat, lon),
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TekCyan
                                )
                            } ?: Text(
                                text = "MAP: ${currentMap.shortName} (${if (preferAsa) "ASA" else "ASE"})",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = ArkAmber
                            )
                        }
                    }
                }
            }

            // SECTION 5: INSPECTION DETAIL CARD FOR SELECTED ITEM
            item {
                when (activeLayer) {
                    ArkDataMapLayer.SPAWN -> {
                        SpawnRegionDetailCard(
                            spawn = selectedSpawnRegion,
                            creature = selectedCreature,
                            onCopyCommand = { cmd ->
                                copyToClipboard(context, cmd, "Spawn command copied!")
                            }
                        )
                    }

                    ArkDataMapLayer.RESOURCE -> {
                        ResourcePointDetailCard(
                            resource = selectedResourcePoint,
                            onCopyCoords = { coords ->
                                copyToClipboard(context, coords, "GPS coordinates copied!")
                            }
                        )
                    }

                    ArkDataMapLayer.EXPLORER -> {
                        ExplorerPointDetailCard(
                            explorer = selectedExplorerPoint,
                            onCopyCoords = { coords ->
                                copyToClipboard(context, coords, "Cave/Note coordinates copied!")
                            }
                        )
                    }

                    ArkDataMapLayer.REGIONS -> {
                        RegionZoneDetailCard(region = selectedRegionZone)
                    }

                    ArkDataMapLayer.WAYPOINTS -> {
                        WaypointOverlayDetailCard(
                            customWaypoint = customWaypoint,
                            mapInfo = currentMap,
                            onCopyTeleport = { cmd ->
                                copyToClipboard(context, cmd, "Teleport command copied!")
                            }
                        )
                    }

                    else -> Unit
                }
            }
        }
    }
}

/**
 * Top App Bar for the Data Maps screen.
 */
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
                modifier = Modifier
                    .size(48.dp)
                    .testTag("data_maps_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Dinodex",
                    tint = ArkAmber
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ARK DATA MAPS",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = ParchmentLight
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(ArkAmber, RoundedCornerShape(3.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = activeLayer.name,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = JournalLeatherDark
                        )
                    }
                }
                Text(
                    text = "Official & Modded Cartography • ark.wiki.gg/wiki/Data_maps",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = ParchmentTan
                )
            }
        }

        IconButton(
            onClick = onSearchToggle,
            modifier = Modifier
                .size(48.dp)
                .testTag("data_maps_toggle_search_button")
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search Maps",
                tint = ArkAmber
            )
        }
    }
}

/**
 * Details card for a creature spawn region.
 */
@Composable
private fun SpawnRegionDetailCard(
    spawn: SpawnRegion?,
    creature: CreatureEntity?,
    onCopyCommand: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.90f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(InkBrown.copy(alpha = 0.4f))
        )
    ) {
        if (spawn != null && creature != null) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = spawn.regionName.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = InkBlack
                        )
                        Text(
                            text = "Dino: ${creature.name} (${creature.speciesName})",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = ArkAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                when (spawn.density) {
                                    SpawnDensity.VERY_HIGH -> Color(0xFF2E7D32)
                                    SpawnDensity.HIGH -> Color(0xFF388E3C)
                                    SpawnDensity.MEDIUM -> Color(0xFFF57C00)
                                    SpawnDensity.LOW -> Color(0xFF7B1FA2)
                                    SpawnDensity.RARE -> Color(0xFFD32F2F)
                                },
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = spawn.density.label.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "GPS: Lat %.1f | Lon %.1f".format(spawn.latitude, spawn.longitude),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                    Text(
                        text = "Biome: ${spawn.biome}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = InkBrown
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = spawn.survivorTip,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkBlack
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = { onCopyCommand(creature.spawnCommand) },
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = InkBrown
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "COPY SPAWN CMD",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = InkBrown
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Select a creature or spawn zone marker on the map to inspect habitat details.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkBrown,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Details card for an authentic Ark resource node.
 */
@Composable
private fun ResourcePointDetailCard(
    resource: MapResourcePoint?,
    onCopyCoords: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.90f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(InkBrown.copy(alpha = 0.4f))
        )
    ) {
        if (resource != null) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = resource.name.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = InkBlack
                        )
                        Text(
                            text = "Deposit Type: ${resource.resourceType} • ${resource.density}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(resource.primaryColorHex),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(resource.primaryColorHex), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = resource.resourceType.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "GPS Coordinates: Lat %.1f | Lon %.1f".format(resource.latitude, resource.longitude),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Harvesting Tip: ${resource.harvestTip}",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkBlack
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = { onCopyCoords("Lat %.1f Lon %.1f".format(resource.latitude, resource.longitude)) },
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = InkBrown
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "COPY GPS COORDS",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = InkBrown
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Select a resource marker to view mining yields and harvesting strategies.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkBrown
                )
            }
        }
    }
}

/**
 * Details card for an Explorer Note, Artifact Cave, or Obelisk.
 */
@Composable
private fun ExplorerPointDetailCard(
    explorer: MapExplorerPoint?,
    onCopyCoords: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.90f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(InkBrown.copy(alpha = 0.4f))
        )
    ) {
        if (explorer != null) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = explorer.title.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = InkBlack
                        )
                        Text(
                            text = "Category: ${explorer.category} • Rec: ${explorer.recommendedTame}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = ArkAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (explorer.artifactName != null) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE53935), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = explorer.artifactName.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "GPS Coordinates: Lat %.1f | Lon %.1f".format(explorer.latitude, explorer.longitude),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = explorer.journalExcerpt,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkBlack
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = { onCopyCoords("Lat %.1f Lon %.1f".format(explorer.latitude, explorer.longitude)) },
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = InkBrown
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "COPY CAVE / NOTE GPS",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = InkBrown
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Select an explorer note or artifact cave marker on the map to inspect lore and tribute details.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkBrown
                )
            }
        }
    }
}

/**
 * Details card for a Region / Biome zone.
 */
@Composable
private fun RegionZoneDetailCard(region: MapRegionZone?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.90f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(InkBrown.copy(alpha = 0.4f))
        )
    ) {
        if (region != null) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = region.name.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = InkBlack
                        )
                        Text(
                            text = "Climate: ${region.tempRange} • Hazard: ${region.hazardRating}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = ArkAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(region.primaryColorHex), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = region.hazardRating.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Biome Classification: ${region.biomes}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = region.description,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkBlack
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Select a region marker on the map to inspect biome weather and survival advice.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkBrown
                )
            }
        }
    }
}

/**
 * Details card for the Waypoint (WP) Map overlay with coordinate telemetry.
 */
@Composable
private fun WaypointOverlayDetailCard(
    customWaypoint: Pair<Float, Float>?,
    mapInfo: ArkMapInfo,
    onCopyTeleport: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.90f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(InkBrown.copy(alpha = 0.4f))
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "IN-GAME (NAME)_WP WAYPOINT OVERLAY",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = InkBlack
            )
            Text(
                text = "Texture: ${mapInfo.displayName}_WP.png (wiki.gg/Data_maps)",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = ArkAmber,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (customWaypoint != null) {
                val (lat, lon) = customWaypoint
                Text(
                    text = "TARGET GPS COORDINATES: Lat %.1f | Lon %.1f".format(lat, lon),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = InkBlack
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap any other position on the map to calibrate crosshairs to that terrain spot.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = InkBrown
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = {
                            val cmd = "cheat SetPlayerPos %.0f %.0f 1000".format(
                                (lon - 50f) * 8000f,
                                (lat - 50f) * 8000f
                            )
                            onCopyTeleport(cmd)
                        },
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = InkBrown
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "COPY TELEPORT CMD",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = InkBrown
                        )
                    }
                }
            } else {
                Text(
                    text = "👉 Tap anywhere directly on the map above to drop a GPS waypoint marker and read out exact in-game Lat / Lon coordinates.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkBrown
                )
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String, message: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Ark Cartography", text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
