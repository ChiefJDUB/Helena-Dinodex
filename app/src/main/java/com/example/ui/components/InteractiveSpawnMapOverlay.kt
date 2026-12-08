package com.example.ui.components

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.R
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
import com.example.ui.theme.StampViolent
import com.example.ui.theme.TekCyan

@Composable
fun InteractiveSpawnMapSection(
    creature: CreatureEntity,
    modifier: Modifier = Modifier
) {
    val supportedMaps = remember(creature) {
        DinosaurSpawnData.getSupportedMapsForCreature(creature)
    }

    // Default to creature's primary native map
    var selectedMapId by remember(creature) {
        mutableStateOf(DinosaurSpawnData.getPrimaryNativeMapForCreature(creature).id)
    }

    // Data Map Layer: Spawn Map, Resource Map, Explorer Map, Topographic Map
    var activeDataLayer by remember { mutableStateOf(ArkDataMapLayer.SPAWN) }

    // Map Category Filter: All, Official, Modded Maps (Wiki), or Native
    var selectedCategoryFilter by remember { mutableStateOf("All") }

    val currentMapInfo = remember(selectedMapId) {
        ArkMapRegistry.getMapById(selectedMapId)
    }

    // Toggle for ASA Ascended map vs ASE Evolved map
    var preferAsaMap by remember {
        mutableStateOf(true)
    }

    val mapSpawnLocations = remember(creature, selectedMapId) {
        DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(creature, selectedMapId)
    }

    val resourcePoints = remember(selectedMapId) {
        MapDataCatalog.getResourcePointsForMap(selectedMapId)
    }

    val explorerPoints = remember(selectedMapId) {
        MapDataCatalog.getExplorerPointsForMap(selectedMapId)
    }

    val regionZones = remember(selectedMapId) {
        MapDataCatalog.getRegionZonesForMap(selectedMapId)
    }

    var selectedRegion by remember(creature, selectedMapId) {
        mutableStateOf<SpawnRegion?>(mapSpawnLocations.firstOrNull())
    }

    var selectedResource by remember(selectedMapId) {
        mutableStateOf<MapResourcePoint?>(resourcePoints.firstOrNull())
    }

    var selectedExplorer by remember(selectedMapId) {
        mutableStateOf<MapExplorerPoint?>(explorerPoints.firstOrNull())
    }

    var selectedBiomeZone by remember(selectedMapId) {
        mutableStateOf<MapRegionZone?>(regionZones.firstOrNull())
    }

    var showListView by remember { mutableStateOf(false) }
    var selectedDensityFilter by remember { mutableStateOf("All") }

    val filteredLocations = remember(mapSpawnLocations, selectedDensityFilter) {
        when (selectedDensityFilter) {
            "High Only" -> mapSpawnLocations.filter { it.density == SpawnDensity.HIGH || it.density == SpawnDensity.VERY_HIGH }
            "Rare Only" -> mapSpawnLocations.filter { it.density == SpawnDensity.RARE }
            else -> mapSpawnLocations
        }
    }

    val displayableMaps = remember(selectedCategoryFilter, supportedMaps) {
        when (selectedCategoryFilter) {
            "Official" -> ArkMapRegistry.ALL_MAPS.filter { it.category == ArkMapCategory.OFFICIAL }
            "Modded" -> ArkMapRegistry.ALL_MAPS.filter { it.category == ArkMapCategory.MODDED }
            "Native" -> supportedMaps.ifEmpty { ArkMapRegistry.ALL_MAPS }
            else -> ArkMapRegistry.ALL_MAPS
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("spawn_map_card"),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.70f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(InkBrown.copy(alpha = 0.40f))
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header: Title and Map View / List View Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ARK DATA MAPS & CARTOGRAPHY",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = InkBlack
                    )
                }

                if (mapSpawnLocations.isNotEmpty() && activeDataLayer == ArkDataMapLayer.SPAWN) {
                    OutlinedButton(
                        onClick = { showListView = !showListView },
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .testTag("toggle_map_view_type_button")
                    ) {
                        Icon(
                            imageVector = if (showListView) Icons.Default.Map else Icons.Default.List,
                            contentDescription = null,
                            tint = InkBrown,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showListView) "MAP VIEW" else "GPS LIST",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = InkBrown
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // DATA MAP LAYER SELECTOR (https://ark.wiki.gg/wiki/Data_maps):
            // Spawn Map | Resource Map | Explorer Map | Topographic Map
            Text(
                text = "DATA MAP LAYER (WIKI SPEC):",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = InkFaded
            )
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ArkDataMapLayer.values().forEach { layer ->
                    val isSelected = activeDataLayer == layer
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            activeDataLayer = layer
                            showListView = false
                        },
                        label = {
                            Text(
                                text = "${layer.iconEmoji} ${layer.title}",
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (layer == ArkDataMapLayer.RESOURCE) Color(0xFFC09000) else if (layer == ArkDataMapLayer.EXPLORER) TekCyan else ArkAmber,
                            selectedLabelColor = Color.White,
                            containerColor = ParchmentDark.copy(alpha = 0.4f),
                            labelColor = InkBrown
                        ),
                        modifier = Modifier.height(24.dp).testTag("data_layer_${layer.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Map Filter Row: Quick category filter (All / Official / Modded / Native)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SELECT MAP (ASA & ASE):",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = InkBrown
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("All", "Official", "Modded", "Native").forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryFilter == cat,
                            onClick = { selectedCategoryFilter = cat },
                            label = {
                                Text(cat, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArkAmber,
                                selectedLabelColor = Color.White,
                                containerColor = ParchmentDark.copy(alpha = 0.35f),
                                labelColor = InkBrown
                            ),
                            modifier = Modifier.height(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Horizontal Scrollable Map Selection Carousel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                displayableMaps.forEach { map ->
                    val isSelected = map.id == selectedMapId
                    val hasSpawns = DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(creature, map.id).isNotEmpty()
                    val mapAccent = Color(map.primaryColorHex)

                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) mapAccent.copy(alpha = 0.18f) else ParchmentLight.copy(alpha = 0.6f),
                                RoundedCornerShape(6.dp)
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) mapAccent else InkBrown.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable {
                                selectedMapId = map.id
                                selectedRegion = DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(creature, map.id).firstOrNull()
                                selectedResource = MapDataCatalog.getResourcePointsForMap(map.id).firstOrNull()
                                selectedExplorer = MapDataCatalog.getExplorerPointsForMap(map.id).firstOrNull()
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("map_chip_${map.id}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (hasSpawns) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(TekCyan, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Column {
                                Text(
                                    text = map.displayName,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                    color = if (isSelected) InkBlack else InkBrown
                                )
                                Text(
                                    text = if (map.category == ArkMapCategory.MODDED) "MODDED MAP" else "ASA & ASE",
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (map.category == ArkMapCategory.MODDED) StampViolent else TekCyan
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Currently Selected Map Overview Banner with ASA / ASE Toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ParchmentLight.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                    .border(1.dp, Color(currentMapInfo.primaryColorHex).copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(8.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${currentMapInfo.displayName.uppercase()} // ${currentMapInfo.era.uppercase()}",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = Color(currentMapInfo.primaryColorHex)
                        )

                        // Data Layer Badge
                        Box(
                            modifier = Modifier
                                .background(TekCyan.copy(alpha = 0.15f), RoundedCornerShape(3.dp))
                                .border(1.dp, TekCyan, RoundedCornerShape(3.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = when (activeDataLayer) {
                                    ArkDataMapLayer.SPAWN -> if (mapSpawnLocations.isNotEmpty()) "${mapSpawnLocations.size} ZONES CONFIRMED" else "NON-INDIGENOUS"
                                    ArkDataMapLayer.RESOURCE -> "${resourcePoints.size} RESOURCE VEINS"
                                    ArkDataMapLayer.EXPLORER -> "${explorerPoints.size} EXPEDITION WAYPOINTS"
                                    ArkDataMapLayer.REGIONS -> "${regionZones.size} BIOME REGIONS"
                                    ArkDataMapLayer.WAYPOINTS -> "${currentMapInfo.shortName.uppercase()}_WP GRID"
                                    ArkDataMapLayer.TOPOGRAPHIC -> "CONTOUR GRID ACTIVE"
                                },
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = TekCyan
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = currentMapInfo.environmentDescription,
                        fontSize = 10.sp,
                        color = InkBrown,
                        lineHeight = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Map Edition Switcher: ASA Ascended vs ASE Evolved
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Layers,
                                contentDescription = null,
                                tint = InkBrown,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "MAP EDITION:",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBrown
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilterChip(
                                selected = preferAsaMap,
                                onClick = { preferAsaMap = true },
                                label = {
                                    Text(
                                        text = "ASA Ascended",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TekCyan,
                                    selectedLabelColor = Color.White,
                                    containerColor = ParchmentDark.copy(alpha = 0.4f),
                                    labelColor = InkBrown
                                ),
                                modifier = Modifier.height(24.dp).testTag("select_asa_edition_button")
                            )
                            FilterChip(
                                selected = !preferAsaMap,
                                onClick = { preferAsaMap = false },
                                label = {
                                    Text(
                                        text = "ASE Evolved",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ArkAmber,
                                    selectedLabelColor = Color.White,
                                    containerColor = ParchmentDark.copy(alpha = 0.4f),
                                    labelColor = InkBrown
                                ),
                                modifier = Modifier.height(24.dp).testTag("select_ase_edition_button")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Map Content based on Selected Data Layer
            when (activeDataLayer) {
                ArkDataMapLayer.SPAWN -> {
                    if (mapSpawnLocations.isEmpty()) {
                        // Informational banner that spawns are unconfirmed/non-indigenous on this map, but still render the map!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ParchmentLight.copy(alpha = 0.92f), RoundedCornerShape(6.dp))
                                .border(1.dp, InkBrown.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = ArkAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "No natural wild spawn containers recorded on ${currentMapInfo.displayName} for ${creature.name}. Topographical map is available to view below:",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = InkBrown
                                    )
                                }
                                if (supportedMaps.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Native to: ${supportedMaps.joinToString { it.displayName }}",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = TekCyan
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Full interactive cartography canvas so user can view the map!
                        ThemedCartographicMapCanvas(
                            mapInfo = currentMapInfo,
                            preferAsa = preferAsaMap,
                            dataLayer = activeDataLayer,
                            locations = emptyList(),
                            selectedRegion = null,
                            onSelectRegion = {}
                        )
                    } else {
                        // Density Filter Chips (when spawns exist)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SPAWN DENSITY FILTER:",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = InkFaded
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("All", "High Only", "Rare Only").forEach { filter ->
                                    FilterChip(
                                        selected = selectedDensityFilter == filter,
                                        onClick = { selectedDensityFilter = filter },
                                        label = {
                                            Text(text = filter, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ArkAmber,
                                            selectedLabelColor = Color.White,
                                            containerColor = ParchmentDark.copy(alpha = 0.4f),
                                            labelColor = InkBrown
                                        ),
                                        modifier = Modifier.height(22.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (showListView) {
                            // GPS Waypoint List Mode
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                filteredLocations.forEach { region ->
                                    GpsWaypointItem(
                                        region = region,
                                        isSelected = selectedRegion?.id == region.id,
                                        onSelect = { selectedRegion = region }
                                    )
                                }
                            }
                        } else {
                            // Themed Cartographic Map Visual Canvas displaying the EXACT selected map
                            ThemedCartographicMapCanvas(
                                mapInfo = currentMapInfo,
                                preferAsa = preferAsaMap,
                                dataLayer = activeDataLayer,
                                locations = filteredLocations,
                                selectedRegion = selectedRegion,
                                onSelectRegion = { selectedRegion = it }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Quick-jump chips for all confirmed spawn zones on this map
                        if (filteredLocations.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                filteredLocations.forEach { loc ->
                                    val isSelected = selectedRegion?.id == loc.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedRegion = loc },
                                        label = {
                                            Text(
                                                text = "${loc.regionName} (${loc.latitude.toInt()}°, ${loc.longitude.toInt()}°)",
                                                fontSize = 8.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ArkAmber,
                                            selectedLabelColor = Color.White,
                                            containerColor = ParchmentDark.copy(alpha = 0.3f),
                                            labelColor = InkBrown
                                        ),
                                        modifier = Modifier.height(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        // Selected Zone GPS Telemetry HUD
                        selectedRegion?.let { region ->
                            ArkGpsTelemetryCard(region = region)
                        }
                    }
                }
                ArkDataMapLayer.RESOURCE -> {
                    // Resource Map Layer
                    ThemedCartographicMapCanvas(
                        mapInfo = currentMapInfo,
                        preferAsa = preferAsaMap,
                        dataLayer = activeDataLayer,
                        locations = emptyList(),
                        selectedRegion = null,
                        onSelectRegion = {},
                        resourcePoints = resourcePoints,
                        selectedResource = selectedResource,
                        onSelectResource = { selectedResource = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (resourcePoints.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            resourcePoints.forEach { res ->
                                val isSelected = selectedResource?.id == res.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedResource = res },
                                    label = {
                                        Text(
                                            text = "${res.name} (${res.latitude.toInt()}°, ${res.longitude.toInt()}°)",
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFC09000),
                                        selectedLabelColor = Color.White,
                                        containerColor = ParchmentDark.copy(alpha = 0.3f),
                                        labelColor = InkBrown
                                    ),
                                    modifier = Modifier.height(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    selectedResource?.let { res ->
                        ArkResourceTelemetryCard(resource = res)
                    }
                }
                ArkDataMapLayer.EXPLORER -> {
                    // Explorer & Notes Map Layer
                    ThemedCartographicMapCanvas(
                        mapInfo = currentMapInfo,
                        preferAsa = preferAsaMap,
                        dataLayer = activeDataLayer,
                        locations = emptyList(),
                        selectedRegion = null,
                        onSelectRegion = {},
                        explorerPoints = explorerPoints,
                        selectedExplorer = selectedExplorer,
                        onSelectExplorer = { selectedExplorer = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (explorerPoints.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            explorerPoints.forEach { exp ->
                                val isSelected = selectedExplorer?.id == exp.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedExplorer = exp },
                                    label = {
                                        Text(
                                            text = "${exp.title} (${exp.latitude.toInt()}°, ${exp.longitude.toInt()}°)",
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TekCyan,
                                        selectedLabelColor = Color.White,
                                        containerColor = ParchmentDark.copy(alpha = 0.3f),
                                        labelColor = InkBrown
                                    ),
                                    modifier = Modifier.height(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    selectedExplorer?.let { exp ->
                        ArkExplorerTelemetryCard(explorer = exp)
                    }
                }
                ArkDataMapLayer.REGIONS -> {
                    ThemedCartographicMapCanvas(
                        mapInfo = currentMapInfo,
                        preferAsa = preferAsaMap,
                        dataLayer = activeDataLayer,
                        regionZones = regionZones,
                        selectedRegionZone = selectedBiomeZone,
                        onSelectRegionZone = { selectedBiomeZone = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (regionZones.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            regionZones.forEach { zone ->
                                val isSelected = selectedBiomeZone?.id == zone.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedBiomeZone = zone },
                                    label = {
                                        Text(
                                            text = "${zone.name} (${zone.tempRange})",
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(zone.primaryColorHex),
                                        selectedLabelColor = Color.White,
                                        containerColor = ParchmentDark.copy(alpha = 0.3f),
                                        labelColor = InkBrown
                                    ),
                                    modifier = Modifier.height(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    selectedBiomeZone?.let { zone ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ParchmentLight.copy(alpha = 0.95f), RoundedCornerShape(6.dp))
                                .border(1.dp, Color(zone.primaryColorHex), RoundedCornerShape(6.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "${zone.name.uppercase()} • ${zone.hazardRating.uppercase()}",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = InkBlack
                                )
                                Text(
                                    text = "CLIMATE: ${zone.tempRange} • BIOME: ${zone.biomes} • LAT ${zone.latitude}° / LON ${zone.longitude}°",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(zone.primaryColorHex)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = zone.description,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    color = InkBrown,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
                ArkDataMapLayer.WAYPOINTS, ArkDataMapLayer.TOPOGRAPHIC -> {
                    ThemedCartographicMapCanvas(
                        mapInfo = currentMapInfo,
                        preferAsa = preferAsaMap,
                        dataLayer = activeDataLayer,
                        locations = filteredLocations,
                        selectedRegion = selectedRegion,
                        onSelectRegion = { selectedRegion = it }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (activeDataLayer == ArkDataMapLayer.WAYPOINTS) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ParchmentLight.copy(alpha = 0.95f), RoundedCornerShape(6.dp))
                                .border(1.dp, TekCyan, RoundedCornerShape(6.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Text(
                                    text = "${currentMapInfo.displayName.uppercase()} (NAME)_WP WAYPOINT GRID",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = InkBlack
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Overlay Texture: ${currentMapInfo.getWaypointMapUrl().substringAfterLast('/')}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TekCyan
                                )
                            }
                        }
                    } else {
                        ArkTopographicTelemetryCard(mapInfo = currentMapInfo)
                    }
                }
            }
        }
    }
}

/**
 * Notice card displayed when a dinosaur does not naturally spawn on the selected map,
 * with quick-jump buttons to maps where the dinosaur can be found.
 */
@Composable
fun NonIndigenousMapNotice(
    creature: CreatureEntity,
    currentMap: ArkMapInfo,
    supportedMaps: List<ArkMapInfo>,
    onSelectMap: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentLight.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
            .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = ArkAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "EXPEDITION LOG: NON-INDIGENOUS HABITAT",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = InkBlack
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "\"I have found no indigenous wild specimens of ${creature.name} inhabiting the ecosystems of ${currentMap.displayName}. Survivors desiring this creature on this Ark must import specimens via Ark Obelisk or Tek Transmitter.\"",
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                fontSize = 11.sp,
                color = InkBrown,
                lineHeight = 16.sp
            )

            if (supportedMaps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "NATIVE HABITATS FOUND ON OTHER MAPS:",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = TekCyan
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    supportedMaps.forEach { targetMap ->
                        OutlinedButton(
                            onClick = { onSelectMap(targetMap.id) },
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(26.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = ArkAmber,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = targetMap.displayName,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = InkBrown
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive cartographic map canvas customized with the REAL official map image
 * for the selected map (e.g. Scorched Earth, The Center, Aberration, Extinction, etc.),
 * supporting both ASA and ASE map views, with latitude/longitude reference grid lines,
 * compass watermark, and pulsing radar spawn pins.
 */
@Composable
fun ThemedCartographicMapCanvas(
    mapInfo: ArkMapInfo,
    preferAsa: Boolean,
    dataLayer: ArkDataMapLayer = ArkDataMapLayer.SPAWN,
    locations: List<SpawnRegion> = emptyList(),
    selectedRegion: SpawnRegion? = null,
    onSelectRegion: (SpawnRegion) -> Unit = {},
    resourcePoints: List<MapResourcePoint> = emptyList(),
    selectedResource: MapResourcePoint? = null,
    onSelectResource: (MapResourcePoint) -> Unit = {},
    explorerPoints: List<MapExplorerPoint> = emptyList(),
    selectedExplorer: MapExplorerPoint? = null,
    onSelectExplorer: (MapExplorerPoint) -> Unit = {},
    regionZones: List<MapRegionZone> = emptyList(),
    selectedRegionZone: MapRegionZone? = null,
    onSelectRegionZone: (MapRegionZone) -> Unit = {}
) {
    val mapAccent = Color(mapInfo.primaryColorHex)
    val mapSecondary = Color(mapInfo.secondaryColorHex)
    val primaryMapUrl = when (dataLayer) {
        ArkDataMapLayer.WAYPOINTS -> mapInfo.getWaypointMapUrl()
        ArkDataMapLayer.TOPOGRAPHIC -> mapInfo.topographicMapUrl ?: mapInfo.getMapImageUrl(preferAsa)
        else -> mapInfo.getMapImageUrl(preferAsa)
    }
    val alternativeMapUrl = if (preferAsa) mapInfo.aseMapUrl else (mapInfo.asaMapUrl ?: mapInfo.aseMapUrl)
    var reloadKey by remember(primaryMapUrl) { mutableStateOf(0) }
    var useAlternativeUrl by remember(primaryMapUrl) { mutableStateOf(false) }

    val activeUrl = if (useAlternativeUrl) alternativeMapUrl else primaryMapUrl

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.33f) // 4:3 antique cartography ratio
            .clip(RoundedCornerShape(6.dp))
            .border(1.5.dp, InkBrown.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .testTag("interactive_map_canvas_${mapInfo.id}")
    ) {
        // High-Resolution Official Map from Ark Wiki CDN (with Mobile User-Agent and Referer)
        key(activeUrl, reloadKey) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(activeUrl)
                    .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                    .addHeader("Referer", "https://ark.wiki.gg/")
                    .addHeader("Accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8")
                    .allowHardware(false)
                    .crossfade(true)
                    .build(),
                contentDescription = "${mapInfo.displayName} Official Map",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    // Cartographic parchment loading placeholder
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ParchmentLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = ArkAmber,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "LOADING ${mapInfo.displayName.uppercase()} MAP...",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = InkBrown
                            )
                        }
                    }
                },
                error = {
                    // Fallback to local drawable or thematic parchment chart
                    if (mapInfo.localFallbackResId != null) {
                        Image(
                            painter = painterResource(id = mapInfo.localFallbackResId),
                            contentDescription = "${mapInfo.displayName} Fallback Map",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            mapSecondary.copy(alpha = 0.25f),
                                            mapAccent.copy(alpha = 0.55f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "${mapInfo.displayName.uppercase()} CARTOGRAPHY",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = InkBlack
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (preferAsa) "ASA ASCENDED CARTOGRAPHY" else "ASE EVOLVED CARTOGRAPHY",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = InkBrown
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        if (!useAlternativeUrl && alternativeMapUrl != primaryMapUrl) {
                                            useAlternativeUrl = true
                                        } else {
                                            useAlternativeUrl = false
                                            reloadKey++
                                        }
                                    },
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reload Map",
                                        tint = ArkAmber,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (!useAlternativeUrl && alternativeMapUrl != primaryMapUrl) "TRY ALTERNATIVE EDITION" else "RELOAD MAP",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        color = InkBrown
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }

        // Latitude & Longitude Navigation Grid Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridColor = Color(0xFF5D4037).copy(alpha = 0.25f)
            // Longitude vertical grid lines (every 20%)
            for (i in 1..4) {
                val x = size.width * (i * 0.2f)
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
            }
            // Latitude horizontal grid lines (every 20%)
            for (i in 1..4) {
                val y = size.height * (i * 0.2f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
            }
        }

        // Overlay Markers on Normalized Map Coordinates based on active data layer
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val mapWidth = maxWidth
            val mapHeight = maxHeight

            when (dataLayer) {
                ArkDataMapLayer.SPAWN, ArkDataMapLayer.TOPOGRAPHIC, ArkDataMapLayer.WAYPOINTS -> {
                    locations.forEach { region ->
                        val isSelected = selectedRegion?.id == region.id
                        val markerColor = when (region.density) {
                            SpawnDensity.VERY_HIGH -> StampViolent
                            SpawnDensity.HIGH -> ArkAmber
                            SpawnDensity.MEDIUM -> ArkAmber
                            SpawnDensity.LOW -> TekCyan
                            SpawnDensity.RARE -> TekCyan
                        }

                        // Coordinate positioning
                        val offsetX = mapWidth * region.normalizedX - 14.dp
                        val offsetY = mapHeight * region.normalizedY - 14.dp

                        PulsingSpawnMarker(
                            color = markerColor,
                            isSelected = isSelected,
                            onClick = { onSelectRegion(region) },
                            modifier = Modifier.offset(x = offsetX, y = offsetY)
                        )
                    }
                }
                ArkDataMapLayer.REGIONS -> {
                    regionZones.forEach { zone ->
                        val isSelected = selectedRegionZone?.id == zone.id
                        val normalizedX = (zone.longitude / 100f).coerceIn(0.05f, 0.95f)
                        val normalizedY = (zone.latitude / 100f).coerceIn(0.05f, 0.95f)
                        val offsetX = mapWidth * normalizedX - 14.dp
                        val offsetY = mapHeight * normalizedY - 14.dp

                        PulsingSpawnMarker(
                            color = Color(zone.primaryColorHex),
                            isSelected = isSelected,
                            onClick = { onSelectRegionZone(zone) },
                            modifier = Modifier.offset(x = offsetX, y = offsetY)
                        )
                    }
                }
                ArkDataMapLayer.RESOURCE -> {
                    resourcePoints.forEach { res ->
                        val isSelected = selectedResource?.id == res.id
                        val normalizedX = (res.longitude / 100f).coerceIn(0.05f, 0.95f)
                        val normalizedY = (res.latitude / 100f).coerceIn(0.05f, 0.95f)

                        val offsetX = mapWidth * normalizedX - 12.dp
                        val offsetY = mapHeight * normalizedY - 12.dp

                        ResourceMarker(
                            resource = res,
                            isSelected = isSelected,
                            onClick = { onSelectResource(res) },
                            modifier = Modifier.offset(x = offsetX, y = offsetY)
                        )
                    }
                }
                ArkDataMapLayer.EXPLORER -> {
                    explorerPoints.forEach { exp ->
                        val isSelected = selectedExplorer?.id == exp.id
                        val normalizedX = (exp.longitude / 100f).coerceIn(0.05f, 0.95f)
                        val normalizedY = (exp.latitude / 100f).coerceIn(0.05f, 0.95f)

                        val offsetX = mapWidth * normalizedX - 12.dp
                        val offsetY = mapHeight * normalizedY - 12.dp

                        ExplorerMarker(
                            explorer = exp,
                            isSelected = isSelected,
                            onClick = { onSelectExplorer(exp) },
                            modifier = Modifier.offset(x = offsetX, y = offsetY)
                        )
                    }
                }
            }
        }

        // Map Compass & Coordinates watermark overlay
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .background(JournalLeatherDark.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                .border(1.dp, ArkAmber.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CompassCalibration,
                    contentDescription = null,
                    tint = ArkAmber,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${mapInfo.shortName.uppercase()} // ${if (preferAsa) "ASA" else "ASE"} // ${dataLayer.title.uppercase()}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    color = ParchmentTan
                )
            }
        }
    }
}

@Composable
fun ResourceMarker(
    resource: MapResourcePoint,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emoji = when (resource.resourceType) {
        "Metal" -> "⛏️"
        "Obsidian" -> "🪨"
        "Crystal" -> "💎"
        "Oil" -> "🛢️"
        "Silica Pearls" -> "🐚"
        "Beaver Dam" -> "🦫"
        "Element" -> "⚡"
        else -> "📦"
    }

    Box(
        modifier = modifier
            .size(24.dp)
            .background(
                if (isSelected) ArkAmber else Color(resource.primaryColorHex).copy(alpha = 0.85f),
                CircleShape
            )
            .border(1.dp, if (isSelected) Color.White else InkBlack, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 11.sp)
    }
}

@Composable
fun ExplorerMarker(
    explorer: MapExplorerPoint,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emoji = when (explorer.category) {
        "Helena Note" -> "📜"
        "Artifact Cave" -> "🏺"
        "Obelisk" -> "🏛️"
        else -> "⭐"
    }

    Box(
        modifier = modifier
            .size(24.dp)
            .background(
                if (isSelected) TekCyan else JournalLeatherDark,
                RoundedCornerShape(4.dp)
            )
            .border(1.dp, if (isSelected) Color.White else ArkAmber, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 11.sp)
    }
}

@Composable
fun PulsingSpawnMarker(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .size(28.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Pulsing radar ring
        Box(
            modifier = Modifier
                .size(if (isSelected) 24.dp else 18.dp)
                .scale(pulseScale)
                .background(color.copy(alpha = pulseAlpha), CircleShape)
        )

        // Core Pin
        Box(
            modifier = Modifier
                .size(if (isSelected) 14.dp else 10.dp)
                .background(color, CircleShape)
                .border(1.5.dp, if (isSelected) Color.White else InkBlack, CircleShape)
        )
    }
}

@Composable
fun ArkResourceTelemetryCard(resource: MapResourcePoint) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentLight.copy(alpha = 0.95f), RoundedCornerShape(6.dp))
            .border(1.dp, Color(resource.primaryColorHex), RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(resource.primaryColorHex), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = resource.name.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = InkBlack
                    )
                }

                Box(
                    modifier = Modifier
                        .background(InkBrown.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .border(1.dp, InkBrown.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "LAT ${resource.latitude}° // LON ${resource.longitude}°",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = InkBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "TYPE: ${resource.resourceType.uppercase()}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = InkFaded
                )
                Text(
                    text = resource.density.uppercase(),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = ArkAmber
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "SURVIVOR HARVEST TIP: ${resource.harvestTip}",
                fontSize = 10.sp,
                fontFamily = FontFamily.SansSerif,
                color = InkBlack,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun ArkExplorerTelemetryCard(explorer: MapExplorerPoint) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentLight.copy(alpha = 0.95f), RoundedCornerShape(6.dp))
            .border(1.dp, TekCyan, RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (explorer.category == "Artifact Cave") "🏺" else if (explorer.category == "Obelisk") "🏛️" else "📜",
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = explorer.title.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = InkBlack
                    )
                }

                Box(
                    modifier = Modifier
                        .background(TekCyan.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .border(1.dp, TekCyan.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "LAT ${explorer.latitude}° // LON ${explorer.longitude}°",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = TekCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (!explorer.artifactName.isNullOrBlank()) {
                Text(
                    text = "REWARD: ${explorer.artifactName.uppercase()} • RECOMMENDED: ${explorer.recommendedTame}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = StampViolent
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Text(
                text = "\"${explorer.journalExcerpt}\"",
                fontSize = 10.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                fontFamily = FontFamily.SansSerif,
                color = InkBrown,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun ArkTopographicTelemetryCard(mapInfo: ArkMapInfo) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentLight.copy(alpha = 0.95f), RoundedCornerShape(6.dp))
            .border(1.dp, ArkAmber, RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(
                text = "${mapInfo.displayName.uppercase()} TOPOGRAPHIC & ENVIRONMENTAL TELEMETRY",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                color = InkBlack
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "BIOME PROFILE: ${mapInfo.mapTheme}",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = ArkAmber
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = mapInfo.environmentDescription,
                fontSize = 10.sp,
                fontFamily = FontFamily.SansSerif,
                color = InkBrown,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun ArkGpsTelemetryCard(region: SpawnRegion) {
    val densityColor = when (region.density) {
        SpawnDensity.VERY_HIGH -> StampViolent
        SpawnDensity.HIGH -> ArkAmber
        SpawnDensity.MEDIUM -> ArkAmber
        SpawnDensity.LOW -> TekCyan
        SpawnDensity.RARE -> TekCyan
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParchmentLight.copy(alpha = 0.95f), RoundedCornerShape(6.dp))
            .border(1.dp, InkBrown.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(densityColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = region.regionName.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = InkBlack
                    )
                }

                // Coordinates Pill
                Box(
                    modifier = Modifier
                        .background(InkBrown.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .border(1.dp, InkBrown.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "LAT ${region.latitude}° // LON ${region.longitude}°",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = InkBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "BIOME: ${region.biome}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = InkFaded
                )
                Text(
                    text = region.density.label.uppercase(),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = densityColor
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "SURVIVOR TIP: ${region.survivorTip}",
                fontSize = 10.sp,
                fontFamily = FontFamily.SansSerif,
                color = InkBlack,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun GpsWaypointItem(
    region: SpawnRegion,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val accentColor = when (region.density) {
        SpawnDensity.VERY_HIGH -> StampViolent
        SpawnDensity.HIGH -> ArkAmber
        SpawnDensity.MEDIUM -> ArkAmber
        else -> TekCyan
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isSelected) ArkAmber.copy(alpha = 0.15f) else ParchmentLight.copy(alpha = 0.8f),
                RoundedCornerShape(6.dp)
            )
            .border(
                1.dp,
                if (isSelected) ArkAmber else InkBrown.copy(alpha = 0.25f),
                RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onSelect)
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = region.regionName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )

                Text(
                    text = "LAT ${region.latitude}° // LON ${region.longitude}°",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = TekCyan
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${region.biome} • ${region.dangerLevel}",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkBrown
                )
                Text(
                    text = region.density.label,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpawnMapModalOverlay(
    creature: CreatureEntity,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = JournalLeatherSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${creature.name.uppercase()} SPAWN CARTOGRAPHY",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = ArkAmber
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_spawn_modal_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = ParchmentTan
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            InteractiveSpawnMapSection(creature = creature)
        }
    }
}
