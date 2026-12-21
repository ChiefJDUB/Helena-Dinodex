package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreatureEntity
import com.example.data.TamingCalculatorHelper
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.TekCyan
import com.example.ui.theme.TorporColor
import kotlin.math.ceil

private val QUICK_LEVEL_PRESETS = listOf(1, 15, 50, 100, 150, 225, 300)
private val QUICK_RATE_PRESETS = listOf(1.0f, 2.0f, 3.0f, 5.0f, 10.0f)

@Composable
fun InlineDossierTamingCalculator(
    creature: CreatureEntity,
    currentLevel: Int,
    tamingRate: Float,
    onLevelChange: (Int) -> Unit,
    onRateChange: ((Float) -> Unit)? = null,
    onOpenFullCalculator: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val availableFoods = remember(creature) {
        TamingCalculatorHelper.getAvailableFoodsForCreature(creature)
    }
    var selectedFoodIndex by remember(creature.id) {
        mutableStateOf(0)
    }
    val currentFood = availableFoods.getOrElse(selectedFoodIndex) {
        availableFoods.first()
    }
    var levelText by remember(currentLevel) {
        mutableStateOf(currentLevel.toString())
    }

    val calculation = remember(creature, currentLevel, currentFood, tamingRate) {
        TamingCalculatorHelper.calculateDetailed(
            creature = creature,
            level = currentLevel,
            foodOption = currentFood,
            multiplier = tamingRate
        )
    }
    val narcoberriesEq = remember(calculation.narcoticsNeeded) {
        ceil(calculation.narcoticsNeeded * (40.0 / 7.5)).toInt()
    }
    val formattedRate = remember(tamingRate) {
        if (tamingRate % 1f == 0f) "${tamingRate.toInt()}x" else "${tamingRate}x"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ParchmentLight.copy(alpha = 0.90f), RoundedCornerShape(8.dp))
            .border(1.2.dp, ArkAmber.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(12.dp)
            .testTag("inline_taming_calculator_section")
    ) {
        // Header + Rate Chip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = "Taming Calculator",
                    tint = ArkAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TAMING CALCULATOR",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = InkBlack,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val rateLabel = "RATE $formattedRate"
            if (onRateChange != null) {
                Surface(
                    onClick = {
                        val currentIdx = QUICK_RATE_PRESETS.indexOfFirst { kotlin.math.abs(it - tamingRate) < 0.05f }
                        val nextRate = QUICK_RATE_PRESETS[(currentIdx + 1) % QUICK_RATE_PRESETS.size]
                        onRateChange(nextRate)
                    },
                    shape = RoundedCornerShape(4.dp),
                    color = ArkAmber.copy(alpha = 0.16f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ArkAmber.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("inline_calc_rate_chip")
                ) {
                    Text(
                        text = rateLabel,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = InkBrown,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .background(ArkAmber.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
                        .border(1.dp, ArkAmber.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("inline_calc_rate_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rateLabel,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = InkBrown,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Level Controls Row (-5, Editable Input, +5)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "LEVEL",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = InkBrown,
                modifier = Modifier.padding(end = 2.dp)
            )

            IconButton(
                onClick = {
                    val next = (currentLevel - 5).coerceIn(1, 300)
                    onLevelChange(next)
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ParchmentDark.copy(alpha = 0.45f))
                    .testTag("inline_calc_level_minus")
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease level by 5",
                    tint = InkBlack,
                    modifier = Modifier.size(18.dp)
                )
            }

            OutlinedTextField(
                value = levelText,
                onValueChange = { raw ->
                    val digitsOnly = raw.filter { it.isDigit() }.take(3)
                    levelText = digitsOnly
                    digitsOnly.toIntOrNull()?.let { parsed ->
                        if (parsed in 1..300) {
                            onLevelChange(parsed)
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = InkBlack,
                    textAlign = TextAlign.Center
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArkAmber,
                    unfocusedBorderColor = InkBrown.copy(alpha = 0.35f),
                    focusedContainerColor = Color.White.copy(alpha = 0.65f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("inline_calc_level_input")
            )

            IconButton(
                onClick = {
                    val next = (currentLevel + 5).coerceIn(1, 300)
                    onLevelChange(next)
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ParchmentDark.copy(alpha = 0.45f))
                    .testTag("inline_calc_level_plus")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase level by 5",
                    tint = InkBlack,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Quick Level Preset Chips
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QUICK_LEVEL_PRESETS.forEach { preset ->
                val isSelected = currentLevel == preset
                Surface(
                    onClick = { onLevelChange(preset) },
                    shape = RoundedCornerShape(5.dp),
                    color = if (isSelected) ArkAmber else ParchmentDark.copy(alpha = 0.35f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) ArkAmber else InkBrown.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.testTag("inline_calc_preset_$preset")
                ) {
                    Text(
                        text = "$preset",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = if (isSelected) Color.White else InkBrown,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Food Selector Chips
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "FOOD ITEM",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = InkFaded,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            availableFoods.forEachIndexed { index, food ->
                val isSelected = index == selectedFoodIndex
                Surface(
                    onClick = { selectedFoodIndex = index },
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) ArkAmber.copy(alpha = 0.18f) else ParchmentDark.copy(alpha = 0.25f),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) ArkAmber else InkBrown.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier.testTag("inline_calc_food_${food.id}")
                ) {
                    Text(
                        text = food.displayName,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        fontSize = 10.sp,
                        color = if (isSelected) InkBlack else InkBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Primary Readout Grid: Food Items & Narcotics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InlineEstimateTile(
                label = "REQUIRED FOOD",
                value = "${calculation.foodQuantityNeeded}x",
                detail = currentFood.displayName,
                icon = Icons.Default.Restaurant,
                accentColor = ArkAmber,
                modifier = Modifier
                    .weight(1f)
                    .testTag("inline_calc_food_count")
            )

            InlineEstimateTile(
                label = if (calculation.isNonViolent) "NARCOTICS" else "NARCOTICS NEEDED",
                value = if (calculation.isNonViolent) "Passive" else "${calculation.narcoticsNeeded}",
                detail = when {
                    calculation.isNonViolent -> "No knockout required"
                    calculation.narcoticsNeeded == 0 -> "Base torpor holds sleep"
                    else -> "or ~$narcoberriesEq narcoberries"
                },
                icon = Icons.Default.Eco,
                accentColor = if (calculation.isNonViolent) TekCyan else TorporColor,
                modifier = Modifier
                    .weight(1f)
                    .testTag("inline_calc_narcotics_count")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Compact Secondary Metrics Strip
        val timeText = if (calculation.estimatedTimeMinutes > 0) {
            "${calculation.estimatedTimeMinutes}m ${calculation.estimatedTimeSeconds}s"
        } else {
            "${calculation.estimatedTimeSeconds}s"
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ParchmentDark.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.HourglassBottom,
                    contentDescription = null,
                    tint = InkBrown,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Est. $timeText",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = InkBlack
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = if (calculation.isNonViolent) TekCyan else ArkAmber,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (calculation.isNonViolent) {
                        "Post Lv. ${calculation.postTameLevel} (+${calculation.bonusLevels})"
                    } else {
                        "KO: ${calculation.tranqDartsNeeded} darts • ${calculation.crossbowTranqArrowsNeeded} arrows"
                    },
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = InkBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (onOpenFullCalculator != null) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onOpenFullCalculator,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("inline_calc_open_full_button")
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInFull,
                    contentDescription = null,
                    tint = InkBrown,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Open Full Calculator (Effectiveness & Torpor)",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = InkBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun InlineEstimateTile(
    label: String,
    value: String,
    detail: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(accentColor.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            color = InkBlack,
            maxLines = 1
        )
        Text(
            text = detail,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            color = InkFaded,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
