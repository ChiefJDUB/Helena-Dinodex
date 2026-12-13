package com.example.ui.screens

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArkMapInfo
import com.example.data.ArkMapTelemetry
import com.example.data.CreatureEntity
import com.example.data.MapExplorerPoint
import com.example.data.MapRegionZone
import com.example.data.MapResourcePoint
import com.example.data.SpawnDensity
import com.example.data.SpawnRegion
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.JournalLeatherSurface
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.TekCyan

/**
 * Deep-dive ASE vs ASA map telemetry summary card (size, caves, explorer notes, bosses).
 */
@Composable
fun MapTelemetryDeepDiveCard(
    telemetry: ArkMapTelemetry,
    mapInfo: ArkMapInfo,
    preferAsa: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("map_telemetry_deep_dive_card"),
        colors = CardDefaults.cardColors(containerColor = JournalLeatherSurface),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, ArkAmber.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DATA MAP DEEP DIVE (${if (preferAsa) "ASA" else "ASE"})",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = ArkAmber
                )
                Text(
                    text = "SIZE: ${telemetry.mapSizeSqKm}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = TekCyan
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TelemetryMetricPill("NOTES", "${telemetry.explorerNoteCount}", modifier = Modifier.weight(1f))
                TelemetryMetricPill("CAVES", "${telemetry.artifactCaveCount}", modifier = Modifier.weight(1f))
                TelemetryMetricPill("OBELISKS", "${telemetry.obeliskTerminalCount}", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (preferAsa) "ASA STATUS: ${telemetry.asaStatus}" else "ASE STATUS: ${telemetry.aseStatus}",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                color = ParchmentLight
            )
            Text(
                text = "BOSS ARENAS: ${telemetry.bossArenas}",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = ParchmentTan
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = telemetry.asaVsAseHighlights,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = ParchmentTan.copy(alpha = 0.9f),
                lineHeight = 12.sp
            )
        }
    }
}

@Composable
private fun TelemetryMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(JournalLeatherDark, RoundedCornerShape(6.dp))
            .border(0.8.dp, InkBrown.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(vertical = 4.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            color = ParchmentLight
        )
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            color = ParchmentTan
        )
    }
}

/**
 * Details card for a creature spawn region.
 */
@Composable
fun SpawnRegionDetailCard(
    spawn: SpawnRegion?,
    creature: CreatureEntity?,
    onCopyCommand: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.92f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(InkBrown.copy(alpha = 0.4f)))
    ) {
        if (spawn != null && creature != null) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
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
                            color = InkBrown,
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
                        modifier = Modifier.height(34.dp)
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
fun ResourcePointDetailCard(
    resource: MapResourcePoint?,
    onCopyCoords: (String) -> Unit,
    onCopyTeleport: ((String) -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("resource_detail_card"),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.92f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(InkBrown.copy(alpha = 0.4f)))
    ) {
        if (resource != null) {
            val badgeEmoji = when (resource.resourceType) {
                "Metal" -> "⛏"
                "Obsidian" -> "◆"
                "Polymer" -> "🧪"
                "Crystal" -> "✦"
                "Oil" -> "💧"
                "Silica Pearls" -> "⚪"
                "Beaver Dam" -> "🪵"
                "Element" -> "⚡"
                else -> "•"
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = resource.name.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = InkBlack
                        )
                        Text(
                            text = "${resource.resourceType} • ${resource.density} (${resource.editionSupport})",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = InkBrown,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(resource.primaryColorHex), RoundedCornerShape(4.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "$badgeEmoji ${resource.resourceType.uppercase()}",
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    if (onCopyTeleport != null) {
                        OutlinedButton(
                            onClick = {
                                val cmd = "cheat SetPlayerPos %.0f %.0f 15000".format(
                                    (resource.longitude - 50f) * 8000f,
                                    (resource.latitude - 50f) * 8000f
                                )
                                onCopyTeleport(cmd)
                            },
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("copy_resource_teleport_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = "Copy Teleport Command",
                                modifier = Modifier.size(12.dp),
                                tint = InkBrown
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "COPY TP",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = InkBrown
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { onCopyCoords("Lat %.1f Lon %.1f".format(resource.latitude, resource.longitude)) },
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("copy_resource_gps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy GPS Coordinates",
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
fun ExplorerPointDetailCard(
    explorer: MapExplorerPoint?,
    onCopyCoords: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.92f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(InkBrown.copy(alpha = 0.4f)))
    ) {
        if (explorer != null) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = explorer.title.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = InkBlack
                        )
                        Text(
                            text = "${explorer.category} • Rec: ${explorer.recommendedTame} (${explorer.editionSupport})",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = InkBrown,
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
                        modifier = Modifier.height(34.dp)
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
fun RegionZoneDetailCard(region: MapRegionZone?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.92f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(InkBrown.copy(alpha = 0.4f)))
    ) {
        if (region != null) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = region.name.uppercase(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = InkBlack
                        )
                        Text(
                            text = "Temp: ${region.tempRange} • GPS %.1f, %.1f (${region.editionSupport})".format(region.latitude, region.longitude),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = InkBrown,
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
 * Details card for the Waypoint (Name)_WP Map overlay with coordinate telemetry.
 */
@Composable
fun WaypointOverlayDetailCard(
    customWaypoint: Pair<Float, Float>?,
    mapInfo: ArkMapInfo,
    onCopyTeleport: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ParchmentTan.copy(alpha = 0.92f)),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(InkBrown.copy(alpha = 0.4f)))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "IN-GAME ${mapInfo.shortName.uppercase()}_WP WAYPOINT OVERLAY",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = InkBlack
            )
            Text(
                text = "Texture: ${mapInfo.getWaypointMapUrl().substringAfterLast('/')}",
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                color = InkBrown,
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
                        modifier = Modifier.height(34.dp)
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
                    text = "Tap anywhere directly on the map above to drop a GPS waypoint marker and generate an in-game SetPlayerPos teleport command.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkBrown
                )
            }
        }
    }
}

/**
 * Clickable index row for selecting any node, cave, biome, or spawn zone without tapping tiny pins.
 */
@Composable
fun DataMapIndexRow(
    title: String,
    subtitle: String,
    lat: Float,
    lon: Float,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (isSelected) ArkAmber.copy(alpha = 0.22f) else JournalLeatherSurface,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) ArkAmber else InkBrown.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = title,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = ParchmentLight
                    )
                    Text(
                        text = subtitle,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = ParchmentTan
                    )
                }
            }
            Text(
                text = "%.1f° / %.1f°".format(lat, lon),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = TekCyan
            )
        }
    }
}
