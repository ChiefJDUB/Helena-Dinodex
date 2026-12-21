package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BreedingCalculatorHelper
import com.example.data.CreatureEntity
import com.example.ui.theme.ArkAmber
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkFaded
import com.example.ui.theme.ParchmentDark
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.StampHerbivore
import com.example.ui.theme.TekCyan
import kotlin.math.abs

private val BREEDING_SPEED_PRESETS = listOf(1.0f, 2.0f, 5.0f, 10.0f, 25.0f, 50.0f)

@Composable
fun InlineDossierBreedingCalculator(
    creature: CreatureEntity,
    hatchRate: Float = 1.0f,
    matureRate: Float = 1.0f,
    onHatchRateChange: ((Float) -> Unit)? = null,
    onMatureRateChange: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var useFahrenheit by remember { mutableStateOf(false) }
    var localHatchRate by remember(creature.id) { mutableStateOf(hatchRate) }
    var localMatureRate by remember(creature.id) { mutableStateOf(matureRate) }

    val effectiveHatch = if (onHatchRateChange != null) hatchRate else localHatchRate
    val effectiveMature = if (onMatureRateChange != null) matureRate else localMatureRate

    val handleHatchChange: (Float) -> Unit = { next ->
        if (onHatchRateChange != null) onHatchRateChange(next) else localHatchRate = next
    }
    val handleMatureChange: (Float) -> Unit = { next ->
        if (onMatureRateChange != null) onMatureRateChange(next) else localMatureRate = next
    }

    val result = remember(creature, effectiveHatch, effectiveMature) {
        BreedingCalculatorHelper.calculate(
            creature = creature,
            hatchSpeedMultiplier = effectiveHatch,
            matureSpeedMultiplier = effectiveMature
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ParchmentLight.copy(alpha = 0.90f), RoundedCornerShape(8.dp))
            .border(1.2.dp, TekCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(12.dp)
            .testTag("inline_breeding_calculator_section")
    ) {
        // Header + Temperature Unit Toggle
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
                    imageVector = Icons.Default.Egg,
                    contentDescription = "Breeding and Incubation Calculator",
                    tint = TekCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "BREEDING & INCUBATION",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = InkBlack,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (result.profile.isEstimated && result.isBreedable) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(InkBrown.copy(alpha = 0.12f), RoundedCornerShape(3.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "EST",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            color = InkBrown
                        )
                    }
                }
            }

            if (result.isEggLayer) {
                Surface(
                    onClick = { useFahrenheit = !useFahrenheit },
                    shape = RoundedCornerShape(4.dp),
                    color = TekCyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, TekCyan.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("breeding_calc_unit_toggle")
                ) {
                    Text(
                        text = if (useFahrenheit) "°F" else "°C",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = InkBlack,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!result.isBreedable) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ParchmentDark.copy(alpha = 0.30f), RoundedCornerShape(6.dp))
                    .border(1.dp, InkBrown.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                    .padding(10.dp)
                    .testTag("breeding_not_breedable_notice"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Block,
                    contentDescription = null,
                    tint = InkBrown,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = result.profile.specialNote.ifBlank { "This creature cannot be bred." },
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = InkBrown,
                    lineHeight = 14.sp
                )
            }
            return@Column
        }

        // Primary Readout Grid: Egg Temp (or Gestation) & Total Maturation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (result.isEggLayer) {
                val tempLabel = BreedingCalculatorHelper.formatTemperatureRange(
                    minCelsius = result.profile.minTempCelsius,
                    maxCelsius = result.profile.maxTempCelsius,
                    useFahrenheit = useFahrenheit
                )
                BreedingMetricTile(
                    label = "INCUBATION TEMP",
                    value = tempLabel,
                    detail = "~${result.estimatedAirConditioners} AC${if (result.estimatedAirConditioners == 1) "" else "s"} or Incubator",
                    icon = Icons.Default.Thermostat,
                    accentColor = TekCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("breeding_calc_temp_range")
                )
            } else {
                BreedingMetricTile(
                    label = "REPRODUCTION",
                    value = "Live Birth",
                    detail = "Gestation • No egg temp",
                    icon = Icons.Default.Favorite,
                    accentColor = TekCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("breeding_calc_temp_range")
                )
            }

            BreedingMetricTile(
                label = "TOTAL MATURATION",
                value = BreedingCalculatorHelper.formatDuration(result.totalMaturationSeconds),
                detail = "Baby → Adult (${formatMultiplier(effectiveMature)})",
                icon = Icons.Default.ChildCare,
                accentColor = StampHerbivore,
                modifier = Modifier
                    .weight(1f)
                    .testTag("breeding_calc_maturation_time")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Incubation / Gestation & Baby Stage Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ParchmentDark.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("breeding_calc_incubation_time")
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = InkBrown,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (result.isEggLayer) {
                        "Hatch: ${BreedingCalculatorHelper.formatDuration(result.incubationSeconds)}"
                    } else {
                        "Gestate: ${BreedingCalculatorHelper.formatDuration(result.incubationSeconds)}"
                    },
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = InkBlack
                )
            }

            Text(
                text = "Baby (10%): ${BreedingCalculatorHelper.formatDuration(result.babySeconds)}",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = ArkAmber,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("breeding_calc_baby_time")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Growth Stage Visual Timeline Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .weight(0.10f)
                    .height(8.dp)
                    .background(ArkAmber)
            )
            Box(
                modifier = Modifier
                    .weight(0.40f)
                    .height(8.dp)
                    .background(TekCyan)
            )
            Box(
                modifier = Modifier
                    .weight(0.50f)
                    .height(8.dp)
                    .background(StampHerbivore)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Baby ${BreedingCalculatorHelper.formatDuration(result.babySeconds)}",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = ArkAmber,
                maxLines = 1
            )
            Text(
                text = "Juv ${BreedingCalculatorHelper.formatDuration(result.juvenileSeconds)}",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = InkBrown,
                maxLines = 1
            )
            Text(
                text = "Adol ${BreedingCalculatorHelper.formatDuration(result.adolescentSeconds)}",
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                color = StampHerbivore,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Hatch / Gestation Speed Multiplier Chips
        Text(
            text = if (result.isEggLayer) "EGG HATCH SPEED" else "GESTATION SPEED",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = InkFaded,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(3.dp))
        BreedingRateChipRow(
            selectedRate = effectiveHatch,
            tagPrefix = "breeding_hatch_rate",
            accentColor = TekCyan,
            onSelect = handleHatchChange
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Baby Mature Speed Multiplier Chips
        Text(
            text = "MATURATION SPEED",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = InkFaded,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(3.dp))
        BreedingRateChipRow(
            selectedRate = effectiveMature,
            tagPrefix = "breeding_mature_rate",
            accentColor = StampHerbivore,
            onSelect = handleMatureChange
        )

        // Notes / Imprint Tip
        val noteLine = buildString {
            if (result.profile.specialNote.isNotBlank()) {
                append(result.profile.specialNote)
                append(" ")
            }
            append("Est. ~${result.cuddleCountEstimate} imprint cuddle${if (result.cuddleCountEstimate == 1) "" else "s"} (8h base interval).")
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = noteLine,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            color = InkFaded
        )
    }
}

@Composable
private fun BreedingRateChipRow(
    selectedRate: Float,
    tagPrefix: String,
    accentColor: Color,
    onSelect: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BREEDING_SPEED_PRESETS.forEach { preset ->
            val isSelected = abs(selectedRate - preset) < 0.05f
            val label = formatMultiplier(preset)
            Surface(
                onClick = { onSelect(preset) },
                shape = RoundedCornerShape(5.dp),
                color = if (isSelected) accentColor else ParchmentDark.copy(alpha = 0.35f),
                border = BorderStroke(
                    1.dp,
                    if (isSelected) accentColor else InkBrown.copy(alpha = 0.25f)
                ),
                modifier = Modifier.testTag("${tagPrefix}_${preset.toInt()}x")
            ) {
                Text(
                    text = label,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = if (isSelected) Color.White else InkBrown,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun BreedingMetricTile(
    label: String,
    value: String,
    detail: String,
    icon: ImageVector,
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
            fontSize = 14.sp,
            color = InkBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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

private fun formatMultiplier(rate: Float): String {
    return if (rate % 1f == 0f) "${rate.toInt()}x" else "${rate}x"
}
