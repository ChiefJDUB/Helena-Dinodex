package com.example.data

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

object TamingCalculatorHelper {

    data class FoodOption(
        val id: String,
        val displayName: String,
        val category: String, // Kibble, Premium Meat, Standard Meat, Crops, Berries, Special
        val affinityMultiplier: Float, // Relative affinity compared to standard baseline
        val foodValue: Int, // Food points restored per item
        val decayPerBitePercent: Float, // How much effectiveness drops per feeding
        val description: String
    )

    data class DetailedTamingResult(
        val level: Int,
        val foodOption: FoodOption,
        val tamingMultiplier: Float,
        val totalTorpor: Int,
        val tamingEffectivenessPercent: Float,
        val bonusLevels: Int,
        val postTameLevel: Int,
        val foodQuantityNeeded: Int,
        val estimatedTimeMinutes: Int,
        val estimatedTimeSeconds: Int,
        val starveFoodDrainNeeded: Int,
        val narcoticsNeeded: Int,
        val tranqDartsNeeded: Int,
        val shockingTranqDartsNeeded: Int,
        val crossbowTranqArrowsNeeded: Int,
        val bowTranqArrowsNeeded: Int,
        val isNonViolent: Boolean
    )

    // Legacy calculation for quick card summaries
    data class CalculationResult(
        val totalTorpor: Int,
        val tranqDartsNeeded: Int,
        val shockingTranqDartsNeeded: Int,
        val crossbowTranqArrowsNeeded: Int,
        val bowTranqArrowsNeeded: Int,
        val primaryFoodAmount: Int,
        val secondaryFoodAmount: Int,
        val estimatedTimeMinutes: Int,
        val narcoticsNeeded: Int,
        val isNonViolent: Boolean
    )

    /**
     * Returns the available food options for a given dinosaur based on its diet and species.
     */
    fun getAvailableFoodsForCreature(creature: CreatureEntity): List<FoodOption> {
        val dietLower = creature.diet.lowercase()
        val isHerbivore = dietLower.contains("herbivore")
        val isPiscivore = dietLower.contains("piscivore") || creature.id.contains("xiphactinus") || creature.id.contains("baryonyx") || creature.id.contains("archelon")

        val list = mutableListOf<FoodOption>()

        // Kibble (Top Tier for all species)
        val preferredKibbleName = extractPreferredKibble(creature.preferredFood)
        list.add(
            FoodOption(
                id = "kibble",
                displayName = preferredKibbleName,
                category = "Kibble",
                affinityMultiplier = 1.0f,
                foodValue = 80,
                decayPerBitePercent = 0.05f,
                description = "Maximum taming efficiency, fastest speed, and near-zero effectiveness loss."
            )
        )

        if (isHerbivore) {
            // Herbivore Diet Options
            list.add(
                FoodOption(
                    id = "sweet_veggie_cake",
                    displayName = "Sweet Vegetable Cake",
                    category = "Crops & Specialty",
                    affinityMultiplier = 0.85f,
                    foodValue = 100,
                    decayPerBitePercent = 0.12f,
                    description = "High tier vegetarian delicacy, exceptional for select herbivores."
                )
            )
            list.add(
                FoodOption(
                    id = "crops",
                    displayName = "Advanced Crops (Rockarrot / Savoroot)",
                    category = "Crops",
                    affinityMultiplier = 0.70f,
                    foodValue = 40,
                    decayPerBitePercent = 0.28f,
                    description = "Superior to wild berries; maintains high effectiveness for herbivores."
                )
            )
            list.add(
                FoodOption(
                    id = "mejoberries",
                    displayName = "Mejoberries",
                    category = "Berries",
                    affinityMultiplier = 0.45f,
                    foodValue = 30,
                    decayPerBitePercent = 0.65f,
                    description = "The premier wild berry, favored by nearly all Island herbivores."
                )
            )
            list.add(
                FoodOption(
                    id = "standard_berries",
                    displayName = "Standard Berries (Tintoberry / Amarberry)",
                    category = "Berries",
                    affinityMultiplier = 0.28f,
                    foodValue = 20,
                    decayPerBitePercent = 1.15f,
                    description = "Common emergency food; causes moderate effectiveness decay."
                )
            )
        } else if (isPiscivore) {
            // Fish Specialist Options
            list.add(
                FoodOption(
                    id = "raw_prime_fish",
                    displayName = "Raw Prime Fish Meat",
                    category = "Premium Fish",
                    affinityMultiplier = 0.85f,
                    foodValue = 50,
                    decayPerBitePercent = 0.22f,
                    description = "Harvested from Megalodons, Dunkleosteus, and Salmon."
                )
            )
            list.add(
                FoodOption(
                    id = "cooked_prime_fish",
                    displayName = "Cooked Prime Fish Meat",
                    category = "Cooked",
                    affinityMultiplier = 0.60f,
                    foodValue = 40,
                    decayPerBitePercent = 0.45f,
                    description = "Longer spoil timer than raw prime fish."
                )
            )
            list.add(
                FoodOption(
                    id = "raw_fish_meat",
                    displayName = "Raw Fish Meat",
                    category = "Standard Fish",
                    affinityMultiplier = 0.35f,
                    foodValue = 20,
                    decayPerBitePercent = 1.05f,
                    description = "Basic fish meat harvested from Coelacanth."
                )
            )
        } else {
            // Carnivore Diet Options
            list.add(
                FoodOption(
                    id = "raw_mutton",
                    displayName = "Raw Mutton (Ovis)",
                    category = "Premium Meat",
                    affinityMultiplier = 0.90f,
                    foodValue = 50,
                    decayPerBitePercent = 0.18f,
                    description = "Harvested from Ovis sheep. Rivals kibble in taming speed."
                )
            )
            list.add(
                FoodOption(
                    id = "raw_prime_meat",
                    displayName = "Raw Prime Meat",
                    category = "Premium Meat",
                    affinityMultiplier = 0.75f,
                    foodValue = 50,
                    decayPerBitePercent = 0.32f,
                    description = "Harvested from large creatures like Stegos, Rexes, and Brontos."
                )
            )
            list.add(
                FoodOption(
                    id = "cooked_lamb_chop",
                    displayName = "Cooked Lamb Chop",
                    category = "Cooked Meat",
                    affinityMultiplier = 0.65f,
                    foodValue = 40,
                    decayPerBitePercent = 0.40f,
                    description = "Great spoil time and high affinity for long journeys."
                )
            )
            list.add(
                FoodOption(
                    id = "raw_meat",
                    displayName = "Raw Meat",
                    category = "Standard Meat",
                    affinityMultiplier = 0.35f,
                    foodValue = 20,
                    decayPerBitePercent = 1.10f,
                    description = "Common meat. Requires high quantity and reduces effectiveness."
                )
            )
            list.add(
                FoodOption(
                    id = "cooked_meat",
                    displayName = "Cooked Meat",
                    category = "Standard Meat",
                    affinityMultiplier = 0.25f,
                    foodValue = 20,
                    decayPerBitePercent = 1.45f,
                    description = "Slower taming speed and lower effectiveness than raw meat."
                )
            )
        }

        // Modded / Unique specials
        if (creature.id.contains("cerato", ignoreCase = true)) {
            list.add(
                0,
                FoodOption(
                    id = "cerato_venom_cocktail",
                    displayName = "Ceratosaurus Hemotoxin Cocktail",
                    category = "Special",
                    affinityMultiplier = 1.25f,
                    foodValue = 120,
                    decayPerBitePercent = 0.02f,
                    description = "Brewed at Cooking Pot from Cerato venom glands. Guarantees 99.9% tame."
                )
            )
        }

        return list
    }

    private fun extractPreferredKibble(preferredFood: String): String {
        return when {
            preferredFood.contains("Extraordinary Kibble", ignoreCase = true) -> "Extraordinary Kibble (Special)"
            preferredFood.contains("Exceptional Kibble", ignoreCase = true) -> "Exceptional Kibble (Yellow)"
            preferredFood.contains("Superior Kibble", ignoreCase = true) -> "Superior Kibble (Purple)"
            preferredFood.contains("Regular Kibble", ignoreCase = true) -> "Regular Kibble (Blue)"
            preferredFood.contains("Simple Kibble", ignoreCase = true) -> "Simple Kibble (Green)"
            preferredFood.contains("Basic Kibble", ignoreCase = true) -> "Basic Kibble (White)"
            else -> "Preferred Kibble"
        }
    }

    /**
     * Computes complete taming parameters, effectiveness percentage, bonus levels,
     * food quantity, and time for a specific dinosaur, level, and selected food type.
     */
    fun calculateDetailed(
        creature: CreatureEntity,
        level: Int,
        foodOption: FoodOption,
        multiplier: Float = 1.0f
    ): DetailedTamingResult {
        val safeMultiplier = max(0.5f, multiplier)
        val isNonViolent = creature.tamingMethod.contains("Passive", ignoreCase = true) ||
                creature.tamingMethod.contains("Special", ignoreCase = true)

        // Torpor scaling
        val scalingTorpor = creature.baseTorpor + ((level - 1) * (creature.baseTorpor * 0.06)).toInt()

        // Tranq ammunition calculation
        val regularDart = ceil(scalingTorpor.toDouble() / 156.0).toInt().coerceAtLeast(1)
        val shockingDart = ceil(scalingTorpor.toDouble() / 312.0).toInt().coerceAtLeast(1)
        val crossbowTranq = ceil(scalingTorpor.toDouble() / 157.5).toInt().coerceAtLeast(1)
        val bowTranq = ceil(scalingTorpor.toDouble() / 90.0).toInt().coerceAtLeast(1)

        // Base affinity points needed to tame this creature at this level
        val baseAffinityRequired = (creature.baseHealth * 0.12f) + (level * 18.0f)
        val effectiveAffinityPerItem = (foodOption.foodValue * foodOption.affinityMultiplier) * safeMultiplier

        // Food quantity needed
        val rawFoodCount = ceil(baseAffinityRequired / effectiveAffinityPerItem).toInt().coerceAtLeast(1)

        // Taming Effectiveness calculation
        // Ark formula: starts at 99.9%, decays with each feeding based on food decay coefficient
        val totalEffectivenessDecay = (rawFoodCount * (foodOption.decayPerBitePercent / safeMultiplier)).coerceAtLeast(0.1f)
        val finalEffectiveness = (99.9f - totalEffectivenessDecay).coerceIn(40.0f, 99.9f)

        // Bonus levels granted: floor( (wildLevel / 2) * (effectiveness / 100) )
        val maxPotentialBonus = level / 2.0f
        val bonusLevels = floor(maxPotentialBonus * (finalEffectiveness / 100.0f)).toInt()
        val postTameLevel = level + bonusLevels

        // Starve food drain amount
        val starveFoodDrain = rawFoodCount * foodOption.foodValue

        // Time estimation: seconds based on hunger drain rate
        val baseSecondsPerBite = when (creature.torporDepletionRate.lowercase()) {
            "extreme" -> 15f
            "fast" -> 22f
            "medium" -> 35f
            "slow" -> 50f
            "very slow" -> 70f
            else -> 35f
        }
        val totalSeconds = ceil((rawFoodCount * baseSecondsPerBite) / safeMultiplier).toInt().coerceAtLeast(20)
        val minutes = totalSeconds / 60
        val remainingSeconds = totalSeconds % 60

        // Narcotics needed to sustain sleep
        val narcoticMultiplier = when (creature.torporDepletionRate.lowercase()) {
            "extreme" -> 4.5f
            "fast" -> 2.2f
            "medium" -> 1.0f
            "slow" -> 0.3f
            "very slow" -> 0.1f
            else -> 1.0f
        }
        val torporDrainedOverTime = (totalSeconds * 0.65f) * narcoticMultiplier
        val narcotics = if (torporDrainedOverTime > scalingTorpor) {
            ceil((torporDrainedOverTime - (scalingTorpor * 0.5f)) / 40.0f).toInt().coerceAtLeast(0)
        } else {
            0
        }

        return DetailedTamingResult(
            level = level,
            foodOption = foodOption,
            tamingMultiplier = safeMultiplier,
            totalTorpor = scalingTorpor,
            tamingEffectivenessPercent = (finalEffectiveness * 10.0f).roundToInt() / 10.0f,
            bonusLevels = bonusLevels,
            postTameLevel = postTameLevel,
            foodQuantityNeeded = rawFoodCount,
            estimatedTimeMinutes = minutes,
            estimatedTimeSeconds = remainingSeconds,
            starveFoodDrainNeeded = starveFoodDrain,
            narcoticsNeeded = if (isNonViolent) 0 else narcotics,
            tranqDartsNeeded = if (isNonViolent) 0 else regularDart,
            shockingTranqDartsNeeded = if (isNonViolent) 0 else shockingDart,
            crossbowTranqArrowsNeeded = if (isNonViolent) 0 else crossbowTranq,
            bowTranqArrowsNeeded = if (isNonViolent) 0 else bowTranq,
            isNonViolent = isNonViolent
        )
    }

    // Quick calculation fallback for legacy card references
    fun calculate(
        creature: CreatureEntity,
        level: Int,
        multiplier: Float = 1.0f
    ): CalculationResult {
        val foods = getAvailableFoodsForCreature(creature)
        val defaultFood = foods.firstOrNull() ?: FoodOption("kibble", "Kibble", "Kibble", 1f, 80, 0.05f, "")
        val detailed = calculateDetailed(creature, level, defaultFood, multiplier)

        return CalculationResult(
            totalTorpor = detailed.totalTorpor,
            tranqDartsNeeded = detailed.tranqDartsNeeded,
            shockingTranqDartsNeeded = detailed.shockingTranqDartsNeeded,
            crossbowTranqArrowsNeeded = detailed.crossbowTranqArrowsNeeded,
            bowTranqArrowsNeeded = detailed.bowTranqArrowsNeeded,
            primaryFoodAmount = detailed.foodQuantityNeeded,
            secondaryFoodAmount = ceil(detailed.foodQuantityNeeded * 2.2).toInt(),
            estimatedTimeMinutes = detailed.estimatedTimeMinutes.coerceAtLeast(1),
            narcoticsNeeded = detailed.narcoticsNeeded,
            isNonViolent = detailed.isNonViolent
        )
    }
}
