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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
        allCreatures.filter { creature ->
            DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(creature, selectedMapId).isNotEmpty()
        }.ifEmpty {
            if (currentMap.category == ArkMapCategory.MODDED) allCreatures.filter { it.isModded }
            else allCreatures.take(15)
        }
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
    val filteredResourcePoints = remember(resourcePoints, resourceFilter) {
        if (resourceFilter == "All") resourcePoints
        else resourcePoints.filter { it.resourceType.equals(resourceFilter, ignoreCase = true) }
    }

    var explorerFilter by remember { mutableStateOf("All") }
    val filteredExplorerPoints = remember(explorerPoints, explorerFilter) {
        if (explorerFilter == "All") explorerPoints
        else explorerPoints.filter { it.category.contains(explorerFilter, ignoreCase = true) }
    }

    var selectedSpawnRegion by remember(selectedMapId, creatureSpawns) { mutableStateOf(creatureSpawns.firstOrNull()) }
    var selectedResourcePoint by remember(selectedMapId, filteredResourcePoints) { mutableStateOf(filteredResourcePoints.firstOrNull()) }
    var selectedExplorerPoint by remember(selectedMapId, filteredExplorerPoints) { mutableStateOf(filteredExplorerPoints.firstOrNull()) }
    var selectedRegionZone by remember(selectedMapId, regionZones) { mutableStateOf(regionZones.firstOrNull()) }
    var customWaypoint by remember { mutableStateOf<Pair<Float, Float>?>(null) }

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
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("All", "Metal", "Crystal", "Obsidian", "Oil", "Silica Pearls", "Beaver Dam", "Element").forEach { res ->
                                        FilterChip(
                                            selected = resourceFilter == res,
                                            onClick = { resourceFilter = res },
                                            label = { Text(text = res, fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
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

            // SECTION 5: INTERACTIVE MAP CANVAS VIEWPORT WITH GPS AXIS NUMBERS
            item {
                val primaryUrl = if (activeLayer == ArkDataMapLayer.WAYPOINTS) currentMap.getWaypointMapUrl() else currentMap.getMapImageUrl(preferAsa)
                val altUrl = if (preferAsa) currentMap.aseMapUrl else (currentMap.asaMapUrl ?: currentMap.aseMapUrl)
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
                    Column(modifier = Modifier.padding(8.dp)) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.0f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1E242B))
                        ) {
                            val boxWidth = maxWidth
                            val boxHeight = maxHeight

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
                                        if (currentMap.localFallbackResId != null) {
                                            Image(
                                                painter = painterResource(id = currentMap.localFallbackResId),
                                                contentDescription = "${currentMap.displayName} Map",
                                                contentScale = ContentScale.FillBounds,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier.fillMaxSize().background(Color(currentMap.primaryColorHex).copy(alpha = 0.35f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                                                    Icon(imageVector = Icons.Default.Explore, contentDescription = null, tint = ArkAmber, modifier = Modifier.size(36.dp))
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text("${currentMap.displayName} Data Grid", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ParchmentLight)
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    OutlinedButton(
                                                        onClick = {
                                                            if (!useAltUrl && altUrl != primaryUrl) useAltUrl = true
                                                            else {
                                                                useAltUrl = false
                                                                reloadKey++
                                                            }
                                                        },
                                                        shape = RoundedCornerShape(4.dp),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                        modifier = Modifier.height(30.dp)
                                                    ) {
                                                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reload Map", tint = ArkAmber, modifier = Modifier.size(12.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(if (!useAltUrl && altUrl != primaryUrl) "USE ALT EDITION MAP" else "RETRY LOAD", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = ParchmentLight)
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(selectedMapId) {
                                            detectTapGestures { offset ->
                                                val lon = (offset.x / size.width) * 100f
                                                val lat = (offset.y / size.height) * 100f
                                                customWaypoint = Pair(lat, lon)
                                            }
                                        }
                                )
                            }

                            // 10°-90° Coordinate Grid + Axis Labels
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
                            for (i in 1..9) {
                                val labelVal = "${i * 10}"
                                val xOff = boxWidth * (i / 10f) - 7.dp
                                val yOff = boxHeight * (i / 10f) - 6.dp
                                Text(
                                    text = labelVal,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.offset(x = xOff, y = 2.dp).background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(2.dp)).padding(horizontal = 2.dp)
                                )
                                Text(
                                    text = labelVal,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.offset(x = 2.dp, y = yOff).background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(2.dp)).padding(horizontal = 2.dp)
                                )
                            }

                            // Layer Pins
                            when (activeLayer) {
                                ArkDataMapLayer.SPAWN -> creatureSpawns.forEach { spawn ->
                                    val isSel = selectedSpawnRegion?.id == spawn.id
                                    Box(
                                        modifier = Modifier
                                            .offset(x = boxWidth * (spawn.longitude / 100f) - 12.dp, y = boxHeight * (spawn.latitude / 100f) - 12.dp)
                                            .size(24.dp)
                                            .clickable { selectedSpawnRegion = spawn },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(modifier = Modifier.size(24.dp).scale(if (isSel) pulseScale * 1.2f else 1f).clip(CircleShape).background(if (isSel) ArkAmber.copy(alpha = 0.5f) else TekCyan.copy(alpha = 0.35f)))
                                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(if (isSel) ArkAmber else TekCyan).border(1.dp, Color.White, CircleShape))
                                    }
                                }
                                ArkDataMapLayer.RESOURCE -> filteredResourcePoints.forEach { res ->
                                    val isSel = selectedResourcePoint?.id == res.id
                                    Box(
                                        modifier = Modifier
                                            .offset(x = boxWidth * (res.longitude / 100f) - 12.dp, y = boxHeight * (res.latitude / 100f) - 12.dp)
                                            .size(24.dp)
                                            .clickable { selectedResourcePoint = res },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(if (isSel) 20.dp else 14.dp)
                                                .scale(if (isSel) pulseScale else 1f)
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
                                ArkDataMapLayer.EXPLORER -> filteredExplorerPoints.forEach { exp ->
                                    val isSel = selectedExplorerPoint?.id == exp.id
                                    Box(
                                        modifier = Modifier
                                            .offset(x = boxWidth * (exp.longitude / 100f) - 12.dp, y = boxHeight * (exp.latitude / 100f) - 12.dp)
                                            .size(24.dp)
                                            .clickable { selectedExplorerPoint = exp },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(if (isSel) 22.dp else 16.dp)
                                                .scale(if (isSel) pulseScale else 1f)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    when (exp.category) {
                                                        "Artifact Cave" -> Color(0xFFE53935)
                                                        "Obelisk", "Tek Terminal" -> Color(0xFF00ACC1)
                                                        else -> ArkAmber
                                                    }
                                                )
                                                .border(1.dp, Color.White, RoundedCornerShape(4.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (exp.category) {
                                                    "Artifact Cave" -> "🏛"
                                                    "Obelisk", "Tek Terminal" -> "🗼"
                                                    else -> "📜"
                                                },
                                                fontSize = if (isSel) 10.sp else 8.sp
                                            )
                                        }
                                    }
                                }
                                ArkDataMapLayer.REGIONS -> regionZones.forEach { reg ->
                                    val isSel = selectedRegionZone?.id == reg.id
                                    Box(
                                        modifier = Modifier
                                            .offset(x = boxWidth * (reg.longitude / 100f) - 14.dp, y = boxHeight * (reg.latitude / 100f) - 14.dp)
                                            .size(28.dp)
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
                                            .offset(x = boxWidth * (lon / 100f) - 14.dp, y = boxHeight * (lat / 100f) - 14.dp)
                                            .size(28.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(modifier = Modifier.size(26.dp).scale(pulseScale).clip(CircleShape).background(TekCyan.copy(alpha = 0.4f)))
                                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = "User Waypoint", tint = Color.Red, modifier = Modifier.size(22.dp))
                                    }
                                }
                                else -> Unit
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

            // SECTION 6: DETAIL CARD + QUICK INDEX ROWS FOR CURRENT LAYER
            item {
                when (activeLayer) {
                    ArkDataMapLayer.SPAWN -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SpawnRegionDetailCard(
                                spawn = selectedSpawnRegion,
                                creature = selectedCreature,
                                onCopyCommand = { copyToClipboard(context, it, "Spawn command copied!") }
                            )
                            creatureSpawns.forEach { sp ->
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
                    }
                    ArkDataMapLayer.RESOURCE -> {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ResourcePointDetailCard(
                                resource = selectedResourcePoint,
                                onCopyCoords = { copyToClipboard(context, it, "GPS coordinates copied!") }
                            )
                            filteredResourcePoints.forEach { res ->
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
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ExplorerPointDetailCard(
                                explorer = selectedExplorerPoint,
                                onCopyCoords = { copyToClipboard(context, it, "Cave/Note coordinates copied!") }
                            )
                            filteredExplorerPoints.forEach { exp ->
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
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            RegionZoneDetailCard(region = selectedRegionZone)
                            regionZones.forEach { reg ->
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
                    }
                    ArkDataMapLayer.WAYPOINTS -> WaypointOverlayDetailCard(
                        customWaypoint = customWaypoint,
                        mapInfo = currentMap,
                        onCopyTeleport = { copyToClipboard(context, it, "Teleport command copied!") }
                    )
                    else -> Unit
                }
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
