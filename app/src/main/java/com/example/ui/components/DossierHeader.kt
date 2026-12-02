package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatureEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.StampCarnivore
import com.example.ui.theme.StampHerbivore
import com.example.ui.theme.StampModded
import com.example.ui.theme.StampOmnivore
import com.example.ui.theme.StampPassive
import com.example.ui.theme.StampPiscivore
import com.example.ui.theme.StampViolent
import com.example.ui.theme.TekCyan

import androidx.compose.material.icons.filled.Explore

@Composable
fun DossierPageHeader(
    creature: CreatureEntity,
    currentPage: Int,
    totalPages: Int,
    onToggleFavorite: () -> Unit,
    onDeleteCreature: (() -> Unit)? = null,
    onOpenSpawnMap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Top Ribbon: Page number & Mod/Official indicator & Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Page stamp
            Box(
                modifier = Modifier
                    .background(InkBrown.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                    .border(1.dp, InkBrown.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "PAGE ${String.format("%02d", currentPage)} / ${String.format("%02d", totalPages)}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBrown
                )
            }

            // Origin Badge (Official vs Modded)
            if (creature.isModded) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(StampModded.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .border(1.dp, StampModded, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Extension,
                        contentDescription = "Server Modded",
                        tint = StampModded,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "MOD: ${creature.modName.take(18)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = StampModded
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(TekCyan.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                        .border(1.dp, TekCyan.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = "Official ASA",
                        tint = TekCyan,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "OFFICIAL ASA",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TekCyan
                    )
                }
            }

            // Bookmark Star & Delete
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (creature.isModded && onDeleteCreature != null) {
                    IconButton(
                        onClick = onDeleteCreature,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("delete_creature_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove mod creature",
                            tint = StampViolent.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (onOpenSpawnMap != null) {
                    IconButton(
                        onClick = onOpenSpawnMap,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("open_spawn_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = "View Spawn Locations Map",
                            tint = ArkAmber,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("favorite_button")
                ) {
                    Icon(
                        imageVector = if (creature.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Favorite Dossier",
                        tint = if (creature.isFavorite) ArkAmber else InkFaded,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Common Name
        Text(
            text = creature.name.uppercase(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = InkBlack,
            letterSpacing = 0.5.sp
        )

        // Latin Name & Epoch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = creature.speciesName,
                fontSize = 14.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
                color = InkBrown
            )
            Text(
                text = creature.timePeriod,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = InkFaded
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Ink Stamps Row (Diet, Temperament, Taming)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Diet Stamp
            val dietColor = when {
                creature.diet.contains("Carnivore", ignoreCase = true) -> StampCarnivore
                creature.diet.contains("Herbivore", ignoreCase = true) -> StampHerbivore
                creature.diet.contains("Piscivore", ignoreCase = true) -> StampPiscivore
                else -> StampOmnivore
            }
            DossierStamp(
                label = creature.diet.uppercase(),
                color = dietColor,
                angle = -1.5f
            )

            // Temperament Stamp
            DossierStamp(
                label = creature.temperament.uppercase().take(12),
                color = InkBrown,
                angle = 1.0f
            )

            // Taming Method Stamp
            val tamingColor = if (creature.tamingMethod.contains("Passive", ignoreCase = true)) {
                StampPassive
            } else {
                StampViolent
            }
            DossierStamp(
                label = creature.tamingMethod.uppercase().take(14),
                color = tamingColor,
                angle = -0.8f
            )
        }
    }
}

@Composable
fun DossierStamp(
    label: String,
    color: Color,
    angle: Float = 0f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(angle)
            .border(1.5.dp, color.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
            .background(color.copy(alpha = 0.08f), RoundedCornerShape(2.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            color = color,
            letterSpacing = 0.8.sp
        )
    }
}
