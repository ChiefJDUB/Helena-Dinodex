package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatureEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.HealthColor
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.MeleeColor
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StaminaColor
import com.example.ui.theme.TekCyan
import com.example.ui.theme.TorporColor
import com.example.ui.theme.WeightColor

@Composable
fun DossierStatsCard(
    creature: CreatureEntity,
    onOpenCreateDossier: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isBlank = creature.isBlankDossier()

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = ParchmentTan.copy(alpha = 0.65f)
        ),
        shape = RoundedCornerShape(8.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(InkBrown.copy(alpha = 0.35f)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Equalizer,
                    contentDescription = null,
                    tint = ArkAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isBlank) {
                        "BASE ATTRIBUTES & SADDLE — BLANK DOSSIER"
                    } else {
                        "SPECIMEN BASE ATTRIBUTES (LVL 1)"
                    },
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = InkBlack
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isBlank) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentLight.copy(alpha = 0.90f), RoundedCornerShape(6.dp))
                        .border(1.5.dp, ArkAmber.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(12.dp)
                        .testTag("stats_blank_dossier_notice")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Base stats, saddle engram level, harvesting proficiency, and Dododex knockout targets have not been documented for ${creature.listDisplayName()} yet.",
                            fontSize = 12.sp,
                            color = InkBlack,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "Photo / Info Source: Wikipedia (Mod release & documentation TBD)",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = InkBrown
                        )
                        if (onOpenCreateDossier != null) {
                            Button(
                                onClick = onOpenCreateDossier,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArkAmber,
                                    contentColor = JournalLeatherDark
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("stats_create_dossier_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Create Dossier",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "CREATE DOSSIER",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            } else {
                // Stat Bars
                StatBarRow("HEALTH", creature.baseHealth, 2000, HealthColor)
                Spacer(modifier = Modifier.height(6.dp))
                StatBarRow("STAMINA", creature.baseStamina, 600, StaminaColor)
                Spacer(modifier = Modifier.height(6.dp))
                StatBarRow("WEIGHT", creature.baseWeight, 1000, WeightColor)
                Spacer(modifier = Modifier.height(6.dp))
                StatBarRow("MELEE BASE", creature.baseMelee, 100, MeleeColor)
                Spacer(modifier = Modifier.height(6.dp))
                StatBarRow("BASE TORPOR", creature.baseTorpor, 3000, TorporColor)
                Spacer(modifier = Modifier.height(6.dp))
                StatBarRow("FOOD", creature.baseFood, 5000, InkBrown)

            Spacer(modifier = Modifier.height(14.dp))

            // Saddle Engram Requirement Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ParchmentLight.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                    .border(1.dp, ArkAmber.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                    .padding(10.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                tint = ArkAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "SADDLE ENGRAM",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = InkBrown
                            )
                        }

                        Text(
                            text = if (creature.saddleLevel > 0) "ENGRAM LVL ${creature.saddleLevel}" else "NO SADDLE REQUIRED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = if (creature.saddleLevel > 0) ArkAmber else TekCyan
                        )
                    }

                    if (creature.saddleLevel > 0) {
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = creature.saddleCrafting,
                            fontSize = 11.sp,
                            color = InkBlack,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Harvesting Efficiency Ratings
            if (creature.harvestingRatings.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentLight.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .border(1.dp, InkBrown.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Grass,
                                contentDescription = null,
                                tint = InkBrown,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "RESOURCE HARVESTING PROFICIENCY",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = InkBrown
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = creature.harvestingRatings,
                            fontSize = 11.sp,
                            color = InkBlack,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dododex Survival & Taming Intel Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ParchmentLight.copy(alpha = 0.90f), RoundedCornerShape(6.dp))
                    .border(1.5.dp, ArkAmber.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(10.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = ArkAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "DODODEX COMPANION INTEL",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = InkBlack
                            )
                        }

                        // Rideable & Breedable Badges
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (creature.rideable) TekCyan.copy(alpha = 0.15f) else InkFaded.copy(alpha = 0.15f),
                                        RoundedCornerShape(3.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (creature.rideable) TekCyan else InkFaded,
                                        RoundedCornerShape(3.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = if (creature.rideable) "RIDEABLE" else "UNRIDEABLE",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (creature.rideable) TekCyan else InkFaded
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (creature.breedable) ArkAmber.copy(alpha = 0.15f) else InkFaded.copy(alpha = 0.15f),
                                        RoundedCornerShape(3.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (creature.breedable) ArkAmber else InkFaded,
                                        RoundedCornerShape(3.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = if (creature.breedable) "BREEDABLE" else "NO BREED",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (creature.breedable) ArkAmber else InkFaded
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Preferred Kibble Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RECOMMENDED KIBBLE:",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = InkBrown
                        )
                        Text(
                            text = creature.kibbleType.ifBlank { "Basic / Standard Kibble" },
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            color = ArkAmber
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Lvl 150 Knockout Tranqs & Taming Time
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LVL 150 KNOCKOUT AMMO",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = InkBrown
                            )
                            Text(
                                text = "⚡ ${creature.tranqDartsRequired150} Darts  |  🏹 ${creature.tranqArrowsRequired150} Arrows",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TorporColor
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "EST. 1X TAMING TIME",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = InkBrown
                            )
                            Text(
                                text = "⏱️ ${creature.tamingTimeMinutes150} mins",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Trapping Gateway Fit
                    if (creature.fitsThrough.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "🚪 FITS THROUGH: ",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = InkBrown
                            )
                            Text(
                                text = creature.fitsThrough,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = InkBlack
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Carryable By Flyers
                    if (creature.carryableBy.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "🦅 CARRYABLE BY: ",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = InkBrown
                            )
                            Text(
                                text = creature.carryableBy,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = InkBlack
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    // Dododex Food Priority
                    if (creature.dododexTamingFood.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "🥩 FOOD RANK: ",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = InkBrown
                            )
                            Text(
                                text = creature.dododexTamingFood,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = InkBlack
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
fun StatBarRow(
    label: String,
    value: Int,
    maxReference: Int,
    color: Color
) {
    val progress = (value.toFloat() / maxReference.toFloat()).coerceIn(0.05f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = InkBrown
            )
            Text(
                text = "$value",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = InkBlack
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = color,
            trackColor = ParchmentLight.copy(alpha = 0.9f)
        )
    }
}
