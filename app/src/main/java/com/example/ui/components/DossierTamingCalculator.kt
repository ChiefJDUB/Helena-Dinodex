package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatureEntity
import com.example.data.TamingCalculatorHelper
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.HealthColor
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.JournalLeatherCard
import com.example.ui.theme.JournalLeatherDark
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentTan
import com.example.ui.theme.StampCarnivore
import com.example.ui.theme.StampHerbivore
import com.example.ui.theme.StampPassive
import com.example.ui.theme.StampViolent
import com.example.ui.theme.TekCyan
import com.example.ui.theme.TorporColor

@Composable
fun DossierTamingCalculator(
    creature: CreatureEntity,
    currentLevel: Int,
    tamingRate: Float,
    onLevelChange: (Int) -> Unit,
    onRateChange: (Float) -> Unit,
    onOpenCreateDossier: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isBlank = creature.isBlankDossier()

    // List of available foods tailored to this dinosaur
    val availableFoods = remember(creature) {
        TamingCalculatorHelper.getAvailableFoodsForCreature(creature)
    }

    // Selected food state
    var selectedFoodIndex by remember(creature) {
        mutableStateOf(0)
    }
    val currentFood = availableFoods.getOrElse(selectedFoodIndex) {
        availableFoods.first()
    }

    // Direct input level text field state
    var levelInputText by remember(currentLevel) {
        mutableStateOf(currentLevel.toString())
    }

    // Compute detailed taming effectiveness and stats
    val calculation = TamingCalculatorHelper.calculateDetailed(
        creature = creature,
        level = currentLevel,
        foodOption = currentFood,
        multiplier = tamingRate
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("taming_calculator_card"),
        colors = CardDefaults.cardColors(
            containerColor = ParchmentTan.copy(alpha = 0.70f)
        ),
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
            if (isBlank) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TAMING PROTOCOL — BLANK DOSSIER",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = InkBlack
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentLight.copy(alpha = 0.90f), RoundedCornerShape(6.dp))
                        .border(1.5.dp, ArkAmber.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(12.dp)
                        .testTag("taming_blank_dossier_notice")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Taming method, preferred food, kibble tier, and trap strategies for ${creature.listDisplayName()} have not been documented yet.",
                            fontSize = 12.sp,
                            color = InkBlack,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "Once mod documentation is released or you create a custom dossier, exact knockout & food calculations will appear here.",
                            fontSize = 11.sp,
                            color = InkBrown,
                            lineHeight = 16.sp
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
                                    .testTag("taming_create_dossier_button")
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
            // Header: Title & Server Multiplier
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = ArkAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TAMING EFFECTIVENESS CALCULATOR",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = InkBlack
                    )
                }

                Box(
                    modifier = Modifier
                        .background(ArkAmber.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .border(1.dp, ArkAmber, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${tamingRate.toInt()}x SERVER SPEED",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = ArkAmber
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dododex Quick Reference Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ParchmentLight.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                    .border(1.dp, ArkAmber.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = ArkAmber,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "DODODEX KIBBLE & TORPOR TARGETS (LVL 150)",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = InkBrown
                    )
                    Text(
                        text = "Kibble: ${creature.kibbleType.ifBlank { "Standard" }} • Ammo: ~${creature.tranqDartsRequired150} Darts / ~${creature.tranqArrowsRequired150} Arrows • Fits: ${creature.fitsThrough.ifBlank { "Standard Gate" }}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = InkBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 1. DINOSAUR LEVEL INPUT (Slider + Number Stepper / Direct Input)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TARGET DINOSAUR LEVEL",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = InkBrown
                )

                // Direct number input with quick increment buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            val newLvl = (currentLevel - 10).coerceAtLeast(1)
                            onLevelChange(newLvl)
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Text(
                            text = "-10",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = InkBrown
                        )
                    }

                    IconButton(
                        onClick = {
                            val newLvl = (currentLevel - 1).coerceAtLeast(1)
                            onLevelChange(newLvl)
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Decrease Level",
                            tint = InkBrown,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(ParchmentLight, RoundedCornerShape(4.dp))
                            .border(1.dp, ArkAmber, RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "LVL $currentLevel",
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = ArkAmber
                        )
                    }

                    IconButton(
                        onClick = {
                            val newLvl = (currentLevel + 1).coerceAtMost(300)
                            onLevelChange(newLvl)
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase Level",
                            tint = InkBrown,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val newLvl = (currentLevel + 10).coerceAtMost(300)
                            onLevelChange(newLvl)
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Text(
                            text = "+10",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = InkBrown
                        )
                    }
                }
            }

            Slider(
                value = currentLevel.toFloat(),
                onValueChange = { onLevelChange(it.toInt()) },
                valueRange = 1f..300f,
                steps = 299,
                colors = SliderDefaults.colors(
                    thumbColor = ArkAmber,
                    activeTrackColor = ArkAmber,
                    inactiveTrackColor = InkFaded.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("taming_level_slider")
            )

            // Server Rates Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Server Rate:",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkFaded
                )
                listOf(1.0f, 2.0f, 3.0f, 5.0f, 10.0f).forEach { rate ->
                    FilterChip(
                        selected = tamingRate == rate,
                        onClick = { onRateChange(rate) },
                        label = {
                            Text(
                                text = "${rate.toInt()}x",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ArkAmber,
                            selectedLabelColor = Color.White,
                            containerColor = ParchmentDark.copy(alpha = 0.4f),
                            labelColor = InkBrown
                        ),
                        modifier = Modifier.height(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. FOOD TYPE SELECTION CAROUSEL / CHIPS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SELECT FOOD TYPE",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = InkBrown
                )
                Text(
                    text = "${availableFoods.size} Options Available",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = InkFaded
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Food Type Scrollable Selection Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                availableFoods.forEachIndexed { idx, food ->
                    val isSelected = idx == selectedFoodIndex
                    val chipBorderColor = if (isSelected) ArkAmber else InkBrown.copy(alpha = 0.3f)
                    val chipBgColor = if (isSelected) ArkAmber.copy(alpha = 0.18f) else ParchmentLight.copy(alpha = 0.6f)

                    Box(
                        modifier = Modifier
                            .background(chipBgColor, RoundedCornerShape(6.dp))
                            .border(if (isSelected) 1.5.dp else 1.dp, chipBorderColor, RoundedCornerShape(6.dp))
                            .clickable { selectedFoodIndex = idx }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("food_chip_${food.id}")
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = food.displayName,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                    color = if (isSelected) InkBlack else InkBrown
                                )
                            }
                            Text(
                                text = food.category.uppercase(),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (isSelected) ArkAmber else InkFaded
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. TAMING EFFECTIVENESS HERO DASHBOARD
            TamingEffectivenessHero(calculation = calculation)

            Spacer(modifier = Modifier.height(12.dp))

            // 4. RESOURCE REQUIREMENTS GRID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorStatBox(
                    title = "REQUIRED FOOD",
                    value = "${calculation.foodQuantityNeeded}x ${currentFood.displayName.take(16)}",
                    subtext = "Food Value: +${currentFood.foodValue} each",
                    icon = Icons.Default.Restaurant,
                    accentColor = ArkAmber,
                    modifier = Modifier.weight(1f)
                )

                CalculatorStatBox(
                    title = "ESTIMATED TIME",
                    value = if (calculation.estimatedTimeMinutes > 0) {
                        "${calculation.estimatedTimeMinutes}m ${calculation.estimatedTimeSeconds}s"
                    } else {
                        "${calculation.estimatedTimeSeconds}s"
                    },
                    subtext = "at ${tamingRate.toInt()}x server rate",
                    icon = Icons.Default.HourglassBottom,
                    accentColor = TekCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Knockout, Torpor, Narcotics & Starve Row
            if (calculation.isNonViolent) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TekCyan.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                        .border(1.dp, TekCyan.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = TekCyan, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "NON-VIOLENT / PASSIVE TAMING METHOD",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TekCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Do NOT knock out this creature. Sneak from behind and hand-feed ${calculation.foodQuantityNeeded}x ${currentFood.displayName} when hungry.",
                            fontSize = 11.sp,
                            color = InkBrown
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalculatorStatBox(
                        title = "TRANQ DARTS",
                        value = "${calculation.tranqDartsNeeded} standard",
                        subtext = "or ${calculation.shockingTranqDartsNeeded} shocking tranq",
                        icon = Icons.Default.Bolt,
                        accentColor = ArkAmber,
                        modifier = Modifier.weight(1f)
                    )

                    CalculatorStatBox(
                        title = "NARCOTICS REQUIRED",
                        value = "${calculation.narcoticsNeeded} Narcotics",
                        subtext = "to maintain torpor",
                        icon = Icons.Default.Eco,
                        accentColor = TorporColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalculatorStatBox(
                        title = "CROSSBOW ARROWS",
                        value = "${calculation.crossbowTranqArrowsNeeded} Tranq Arrows",
                        subtext = "(${calculation.bowTranqArrowsNeeded} with bow)",
                        icon = Icons.Default.Shield,
                        accentColor = StampViolent,
                        modifier = Modifier.weight(1f)
                    )

                    CalculatorStatBox(
                        title = "STARVE DRAIN TARGET",
                        value = "${calculation.starveFoodDrainNeeded} Food Points",
                        subtext = "Wait for food drop to feed 100%",
                        icon = Icons.Default.TrendingUp,
                        accentColor = InkBrown,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. STARVE TAMING PRO TIP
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
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = ArkAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "SURVIVOR'S STARVE TAMING STRATEGY",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = InkBrown
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "To minimize the risk of predator attacks or wasted food, leave the dinosaur's inventory empty while keeping it asleep with Narcotics. Wait until its Food stat drops by ${calculation.starveFoodDrainNeeded} points, then place all ${calculation.foodQuantityNeeded}x ${currentFood.displayName} into its inventory to complete the tame in one rapid sequence!",
                        fontSize = 11.sp,
                        color = InkBlack,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Trap Blueprint & Capture Strategy
            Text(
                text = "TRAP & CAPTURE BLUEPRINT",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = InkBrown
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ParchmentLight.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                    .border(1.dp, InkBrown.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = creature.tamingStrategy,
                    fontSize = 11.sp,
                    color = InkBlack,
                    lineHeight = 16.sp
                )
            }
            }
        }
    }
}

@Composable
fun TamingEffectivenessHero(
    calculation: TamingCalculatorHelper.DetailedTamingResult
) {
    val eff = calculation.tamingEffectivenessPercent
    val effColor = when {
        eff >= 95.0f -> TekCyan
        eff >= 85.0f -> ArkAmber
        else -> StampViolent
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(JournalLeatherDark, RoundedCornerShape(8.dp))
            .border(1.5.dp, effColor, RoundedCornerShape(8.dp))
            .padding(12.dp)
            .testTag("taming_effectiveness_hero")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = effColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TAMING EFFECTIVENESS",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = ParchmentTan
                    )
                }

                Text(
                    text = "$eff%",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = effColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Effectiveness Visual Gauge
            LinearProgressIndicator(
                progress = { (eff / 100.0f).coerceIn(0.1f, 1.0f) },
                color = effColor,
                trackColor = JournalLeatherCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Bonus Levels Callout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BASE: LVL ${calculation.level}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ParchmentDark
                )

                Text(
                    text = "➔ POST-TAME: LVL ${calculation.postTameLevel} (+${calculation.bonusLevels} LEVELS)",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = effColor
                )
            }
        }
    }
}

@Composable
fun CalculatorStatBox(
    title: String,
    value: String,
    subtext: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(ParchmentLight.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(8.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = InkFaded
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                color = InkBlack
            )
            Text(
                text = subtext,
                fontSize = 10.sp,
                color = InkBrown
            )
        }
    }
}

