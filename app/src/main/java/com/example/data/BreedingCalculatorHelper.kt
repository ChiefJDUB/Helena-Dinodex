package com.example.data

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure breeding, egg incubation temperature, gestation, and maturation calculator
 * supporting official ARK creatures (with curated Wiki/Dododex baseline data) and
 * sensible tier-based estimates for modded/custom creatures.
 */
object BreedingCalculatorHelper {

    enum class ReproductionType {
        EGG,
        GESTATION,
        NONE
    }

    data class BreedingProfile(
        val reproductionType: ReproductionType,
        val minTempCelsius: Float = 0f,
        val maxTempCelsius: Float = 0f,
        val baseIncubationSeconds: Long = 0L, // Egg incubation OR gestation duration at 1x
        val baseMaturationSeconds: Long = 0L, // Total Baby -> Adult duration at 1x
        val isEstimated: Boolean = false,
        val specialNote: String = ""
    )

    data class BreedingCalculationResult(
        val profile: BreedingProfile,
        val hatchSpeedMultiplier: Float,
        val matureSpeedMultiplier: Float,
        val incubationSeconds: Long,
        val totalMaturationSeconds: Long,
        val babySeconds: Long,        // 0% -> 10% (hand-feeding required)
        val juvenileSeconds: Long,    // 10% -> 50% (trough-feeding begins)
        val adolescentSeconds: Long,  // 50% -> 100% (final growth)
        val estimatedAirConditioners: Int,
        val cuddleCountEstimate: Int
    ) {
        val isBreedable: Boolean get() = profile.reproductionType != ReproductionType.NONE
        val isEggLayer: Boolean get() = profile.reproductionType == ReproductionType.EGG
    }

    private data class SpeciesSeed(
        val keywords: List<String>,
        val type: ReproductionType,
        val minC: Float = 0f,
        val maxC: Float = 0f,
        val incubationSec: Long = 0L,
        val maturationSec: Long = 0L,
        val note: String = ""
    )

    // Official ARK: Survival Ascended / Evolved baseline values at 1x rates
    private val OFFICIAL_PROFILES: List<SpeciesSeed> = listOf(
        // Apex & Endgame (specific names checked before short aliases)
        SpeciesSeed(listOf("gigantoraptor"), ReproductionType.EGG, 24f, 28f, 9000L, 166667L, "Boosts nearby baby imprinting and protects nests."),
        SpeciesSeed(listOf("gigantopithecus"), ReproductionType.GESTATION, incubationSec = 24000L, maturationSec = 266667L),
        SpeciesSeed(listOf("giganotosaurus"), ReproductionType.EGG, 43f, 44f, 179999L, 864000L, "Extreme incubation & maturation cycle; use an Egg Incubator or heavy AC cluster."),
        SpeciesSeed(listOf("carcharodontosaurus"), ReproductionType.EGG, 43f, 44f, 179999L, 864000L, "Requires sustained high heat similar to Giganotosaurus eggs."),
        SpeciesSeed(listOf("rhyniognatha"), ReproductionType.GESTATION, incubationSec = 18000L, maturationSec = 333333L, note = "Host-impregnation gestation; keep host fed with cravings to maximize stats."),
        SpeciesSeed(listOf("magmasaur"), ReproductionType.EGG, 90f, 100f, 17998L, 444444L, "Requires intense volcanic heat or many ACs; feed Ambergris while maturing."),
        SpeciesSeed(listOf("rock drake", "rock_drake"), ReproductionType.EGG, -90f, -80f, 17998L, 333333L, "Requires extreme cold; babies eat Nameless Venom until adult."),
        SpeciesSeed(listOf("wyvern"), ReproductionType.EGG, 80f, 90f, 17998L, 333333L, "Requires very high heat; babies require Wyvern Milk (or Primal Crystal for Crystal Wyverns)."),
        SpeciesSeed(listOf("deinonychus"), ReproductionType.EGG, 80f, 90f, 17998L, 133333L),
        SpeciesSeed(listOf("yutyrannus", "yuty"), ReproductionType.EGG, 32f, 34f, 18000L, 666667L),
        SpeciesSeed(listOf("quetzal"), ReproductionType.EGG, 5f, 6f, 60000L, 666667L, "Chilly incubation range; very long maturation."),
        SpeciesSeed(listOf("tyrannosaurus", "rex"), ReproductionType.EGG, 32f, 34f, 17998L, 333333L),
        SpeciesSeed(listOf("spinosaurus", "spino"), ReproductionType.EGG, 30f, 32f, 13846L, 256410L),
        SpeciesSeed(listOf("therizino"), ReproductionType.EGG, 26f, 32f, 7200L, 416667L),
        SpeciesSeed(listOf("brontosaurus", "bronto"), ReproductionType.EGG, 28f, 31f, 17998L, 333333L),
        SpeciesSeed(listOf("diplodocus"), ReproductionType.EGG, 26f, 29f, 17998L, 333333L),
        SpeciesSeed(listOf("allosaurus", "allo"), ReproductionType.EGG, 26f, 32f, 6000L, 166667L),
        SpeciesSeed(listOf("carnotaurus", "carno"), ReproductionType.EGG, 26f, 32f, 6000L, 166667L),
        SpeciesSeed(listOf("baryonyx"), ReproductionType.EGG, 29f, 35f, 7200L, 166667L, "Babies eat raw fish meat."),
        SpeciesSeed(listOf("megalosaurus"), ReproductionType.EGG, 26f, 32f, 6000L, 166667L),
        SpeciesSeed(listOf("argentavis", "argy"), ReproductionType.EGG, 12f, 13.5f, 10588L, 196078L),
        SpeciesSeed(listOf("snow owl", "snow_owl"), ReproductionType.EGG, 8f, 11f, 9500L, 175439L),
        SpeciesSeed(listOf("pteranodon", "ptera"), ReproductionType.EGG, 29f, 32f, 6000L, 133333L),
        SpeciesSeed(listOf("tapejara"), ReproductionType.EGG, 29f, 32f, 6000L, 196078L),
        SpeciesSeed(listOf("ankylosaurus", "anky"), ReproductionType.EGG, 16f, 20f, 9474L, 175439L),
        SpeciesSeed(listOf("stegosaurus", "stego"), ReproductionType.EGG, 22f, 28f, 10000L, 185185L),
        SpeciesSeed(listOf("triceratops", "trike"), ReproductionType.EGG, 20f, 28f, 9000L, 166667L),
        SpeciesSeed(listOf("microraptor"), ReproductionType.EGG, 24f, 28f, 5143L, 95238L),
        SpeciesSeed(listOf("raptor"), ReproductionType.EGG, 20f, 28f, 7200L, 133333L),
        SpeciesSeed(listOf("parasaur"), ReproductionType.EGG, 24f, 28f, 5294L, 95238L),
        SpeciesSeed(listOf("dilophosaur", "dilo"), ReproductionType.EGG, 28f, 32f, 4000L, 76923L),
        SpeciesSeed(listOf("dodo"), ReproductionType.EGG, 22f, 30f, 3000L, 55556L),
        SpeciesSeed(listOf("carbonemys", "turtle"), ReproductionType.EGG, 30f, 34f, 4500L, 83333L),
        SpeciesSeed(listOf("sarco"), ReproductionType.EGG, 30f, 34f, 7200L, 166667L),
        SpeciesSeed(listOf("kaprosuchus"), ReproductionType.EGG, 29f, 35f, 7200L, 133333L),
        SpeciesSeed(listOf("velonasaur"), ReproductionType.EGG, 28f, 32f, 9000L, 166667L),
        SpeciesSeed(listOf("dimorphodon"), ReproductionType.EGG, 35f, 38f, 4800L, 90909L),
        SpeciesSeed(listOf("compy"), ReproductionType.EGG, 24f, 32f, 3000L, 55556L),
        SpeciesSeed(listOf("pegomastax"), ReproductionType.EGG, 28f, 32f, 4800L, 90909L),
        SpeciesSeed(listOf("pachy"), ReproductionType.EGG, 24f, 32f, 5143L, 95238L),
        SpeciesSeed(listOf("iguanodon"), ReproductionType.EGG, 24f, 28f, 5294L, 95238L),
        SpeciesSeed(listOf("kentrosaurus"), ReproductionType.EGG, 24f, 30f, 10000L, 185185L),
        SpeciesSeed(listOf("gallimimus"), ReproductionType.EGG, 24f, 28f, 5294L, 95238L),
        SpeciesSeed(listOf("terror bird"), ReproductionType.EGG, 20f, 28f, 7200L, 133333L),
        SpeciesSeed(listOf("ceratosaurus"), ReproductionType.EGG, 28f, 34f, 12000L, 222222L),
        SpeciesSeed(listOf("deinosuchus"), ReproductionType.EGG, 32f, 36f, 14400L, 266667L),
        SpeciesSeed(listOf("xiphactinus"), ReproductionType.EGG, 18f, 24f, 7200L, 133333L),
        SpeciesSeed(listOf("archelon"), ReproductionType.EGG, 22f, 28f, 9000L, 166667L),
        SpeciesSeed(listOf("yi ling"), ReproductionType.EGG, 26f, 32f, 7200L, 133333L),
        SpeciesSeed(listOf("fasolasuchus"), ReproductionType.EGG, 40f, 45f, 15000L, 280000L),
        SpeciesSeed(listOf("maewing"), ReproductionType.EGG, 19f, 21f, 6000L, 111111L, "Maewing can nurse nearby babies automatically!"),
        SpeciesSeed(listOf("gigantoraptor"), ReproductionType.EGG, 24f, 28f, 9000L, 166667L, "Boosts nearby baby imprinting and protects nests."),
        SpeciesSeed(listOf("dreadmare"), ReproductionType.GESTATION, incubationSec = 18000L, maturationSec = 333333L),
        SpeciesSeed(listOf("dreadnoughtus"), ReproductionType.EGG, 28f, 34f, 28800L, 533333L),
        // Mammals / Live Birth (Gestation)
        SpeciesSeed(listOf("managarmr"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 333333L),
        SpeciesSeed(listOf("shadowmane"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 266667L),
        SpeciesSeed(listOf("thylacoleo", "thyla"), ReproductionType.GESTATION, incubationSec = 17998L, maturationSec = 175439L),
        SpeciesSeed(listOf("doedicurus", "doed"), ReproductionType.GESTATION, incubationSec = 17998L, maturationSec = 208333L),
        SpeciesSeed(listOf("direwolf", "dire wolf"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 175439L),
        SpeciesSeed(listOf("dire bear", "direbear"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 166667L),
        SpeciesSeed(listOf("sabertooth"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 175439L),
        SpeciesSeed(listOf("megatherium"), ReproductionType.GESTATION, incubationSec = 17998L, maturationSec = 256410L),
        SpeciesSeed(listOf("mammoth"), ReproductionType.GESTATION, incubationSec = 28800L, maturationSec = 300000L),
        SpeciesSeed(listOf("woolly rhino", "rhino"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 166667L),
        SpeciesSeed(listOf("daeodon"), ReproductionType.GESTATION, incubationSec = 28800L, maturationSec = 175439L),
        SpeciesSeed(listOf("basilosaurus", "basilo"), ReproductionType.GESTATION, incubationSec = 28800L, maturationSec = 333333L),
        SpeciesSeed(listOf("megalodon"), ReproductionType.GESTATION, incubationSec = 17998L, maturationSec = 175439L),
        SpeciesSeed(listOf("mosasaurus", "mosa"), ReproductionType.GESTATION, incubationSec = 28800L, maturationSec = 533333L),
        SpeciesSeed(listOf("plesiosaur"), ReproductionType.GESTATION, incubationSec = 28800L, maturationSec = 416667L),
        SpeciesSeed(listOf("equus"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 166667L),
        SpeciesSeed(listOf("ovis"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 175439L),
        SpeciesSeed(listOf("otter"), ReproductionType.GESTATION, incubationSec = 10800L, maturationSec = 76923L, note = "Babies eat raw fish meat."),
        SpeciesSeed(listOf("castoroides", "beaver"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 222222L),
        SpeciesSeed(listOf("procoptodon"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 166667L, note = "Adults can carry babies in pouch for boosted imprinting."),
        SpeciesSeed(listOf("gigantopithecus"), ReproductionType.GESTATION, incubationSec = 24000L, maturationSec = 266667L),
        SpeciesSeed(listOf("ravager"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 175439L),
        SpeciesSeed(listOf("roll rat"), ReproductionType.GESTATION, incubationSec = 14400L, maturationSec = 166667L),
        SpeciesSeed(listOf("bulbdog", "shinehorn", "featherlight", "glowtail"), ReproductionType.EGG, 20f, 28f, 6000L, 111111L),
        SpeciesSeed(listOf("shastasaurus"), ReproductionType.GESTATION, incubationSec = 28800L, maturationSec = 333333L),
        // Non-breedable iconic creatures
        SpeciesSeed(listOf("titanosaur"), ReproductionType.NONE, note = "Temporary raid tame; cannot breed in official ARK."),
        SpeciesSeed(listOf("phoenix"), ReproductionType.NONE, note = "Elemental creature; cannot be bred."),
        SpeciesSeed(listOf("rock elemental", "golem"), ReproductionType.NONE, note = "Inorganic construct; cannot breed."),
        SpeciesSeed(listOf("astrolophus", "reaper"), ReproductionType.NONE, note = "Cannot breed naturally; requires Reaper Queen impregnation."),
        SpeciesSeed(listOf("mek", "enforcer", "scout"), ReproductionType.NONE, note = "Crafted Tek construct; cannot breed.")
    )

    private val MAMMAL_HINTS = listOf(
        "bear", "wolf", "tiger", "lion", "cat", "panther", "smilodon", "leopard", "cougar",
        "whale", "dolphin", "shark", "hyena", "boar", "pig", "horse", "deer", "elk", "moose",
        "bison", "bull", "goat", "sheep", "ape", "monkey", "gorilla", "sloth", "elephant",
        "mastodon", "gorgonops", "inostrancevia", "mammal", "cub"
    )

    private data class FallbackEstimate(
        val minC: Float,
        val maxC: Float,
        val incubationSec: Long,
        val maturationSec: Long
    )

    private fun matchesKeyword(combined: String, tokens: Set<String>, keyword: String): Boolean {
        return if (keyword.length <= 4 && !keyword.contains(" ") && !keyword.contains("_")) {
            keyword in tokens
        } else {
            combined.contains(keyword)
        }
    }

    fun getBreedingProfile(creature: CreatureEntity): BreedingProfile {
        if (!creature.breedable) {
            return BreedingProfile(
                reproductionType = ReproductionType.NONE,
                specialNote = "This species is marked as non-breedable."
            )
        }

        val combined = "${creature.id} ${creature.name} ${creature.speciesName}".lowercase()
        val tokens = combined.split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }.toSet()
        val matched = OFFICIAL_PROFILES.firstOrNull { seed ->
            seed.keywords.any { kw -> matchesKeyword(combined, tokens, kw) }
        }
        if (matched != null) {
            return BreedingProfile(
                reproductionType = matched.type,
                minTempCelsius = matched.minC,
                maxTempCelsius = matched.maxC,
                baseIncubationSeconds = matched.incubationSec,
                baseMaturationSeconds = matched.maturationSec,
                isEstimated = false,
                specialNote = matched.note
            )
        }

        // Intelligent fallback estimate for modded / newly added species based on diet & base health
        val isLiveBirth = creature.domesticatedNotes.contains("cub", ignoreCase = true) ||
            creature.domesticatedNotes.contains("gestat", ignoreCase = true) ||
            MAMMAL_HINTS.any { combined.contains(it) }

        val hp = creature.baseHealth.coerceAtLeast(100)
        val estimate = when {
            combined.contains("dragon") || combined.contains("drake") || combined.contains("fire") ->
                FallbackEstimate(42f, 48f, 18000L, 333333L)
            combined.contains("ice") || combined.contains("frost") || combined.contains("arctic") || combined.contains("snow") ->
                FallbackEstimate(6f, 12f, 12000L, 222222L)
            hp >= 1800 -> FallbackEstimate(30f, 34f, 18000L, 360000L)
            hp >= 900 -> FallbackEstimate(26f, 32f, 12600L, 250000L)
            hp >= 400 -> FallbackEstimate(24f, 30f, 7800L, 150000L)
            else -> FallbackEstimate(22f, 28f, 5400L, 96000L)
        }

        return BreedingProfile(
            reproductionType = if (isLiveBirth) ReproductionType.GESTATION else ReproductionType.EGG,
            minTempCelsius = estimate.minC,
            maxTempCelsius = estimate.maxC,
            baseIncubationSeconds = estimate.incubationSec,
            baseMaturationSeconds = estimate.maturationSec,
            isEstimated = true,
            specialNote = if (creature.isModded) {
                "Estimated from species size & diet (mod values may vary per server)."
            } else {
                "Estimated baseline values; verify with Egg Incubator in-game."
            }
        )
    }

    fun calculate(
        creature: CreatureEntity,
        hatchSpeedMultiplier: Float = 1.0f,
        matureSpeedMultiplier: Float = 1.0f
    ): BreedingCalculationResult {
        val safeHatch = max(0.1f, hatchSpeedMultiplier)
        val safeMature = max(0.1f, matureSpeedMultiplier)
        val profile = getBreedingProfile(creature)

        if (profile.reproductionType == ReproductionType.NONE) {
            return BreedingCalculationResult(
                profile = profile,
                hatchSpeedMultiplier = safeHatch,
                matureSpeedMultiplier = safeMature,
                incubationSeconds = 0L,
                totalMaturationSeconds = 0L,
                babySeconds = 0L,
                juvenileSeconds = 0L,
                adolescentSeconds = 0L,
                estimatedAirConditioners = 0,
                cuddleCountEstimate = 0
            )
        }

        val scaledIncubation = (profile.baseIncubationSeconds / safeHatch).toLong().coerceAtLeast(1L)
        val scaledMaturation = (profile.baseMaturationSeconds / safeMature).toLong().coerceAtLeast(10L)
        val babySec = (scaledMaturation * 0.10).toLong().coerceAtLeast(1L)
        val juvenileSec = (scaledMaturation * 0.40).toLong().coerceAtLeast(1L)
        val adolescentSec = (scaledMaturation - babySec - juvenileSec).coerceAtLeast(1L)

        // Rough AC count estimate assuming ambient ~22C; each AC grants ~100 insulation (~9C shift)
        val estAcs = if (profile.reproductionType == ReproductionType.EGG) {
            val midTemp = (profile.minTempCelsius + profile.maxTempCelsius) / 2f
            val deltaFromAmbient = abs(midTemp - 22f)
            when {
                deltaFromAmbient <= 5f -> 1
                else -> ceil(deltaFromAmbient / 8.5f).toInt().coerceIn(2, 24)
            }
        } else {
            0
        }

        // Standard 8-hour (28,800s) imprint interval estimate
        val cuddleCount = if (scaledMaturation <= 28800L) 1 else (scaledMaturation / 28800L).toInt().coerceAtLeast(1)

        return BreedingCalculationResult(
            profile = profile,
            hatchSpeedMultiplier = safeHatch,
            matureSpeedMultiplier = safeMature,
            incubationSeconds = scaledIncubation,
            totalMaturationSeconds = scaledMaturation,
            babySeconds = babySec,
            juvenileSeconds = juvenileSec,
            adolescentSeconds = adolescentSec,
            estimatedAirConditioners = estAcs,
            cuddleCountEstimate = cuddleCount
        )
    }

    fun formatTemperatureRange(minCelsius: Float, maxCelsius: Float, useFahrenheit: Boolean): String {
        return if (useFahrenheit) {
            val minF = ((minCelsius * 9f / 5f) + 32f).roundToInt()
            val maxF = ((maxCelsius * 9f / 5f) + 32f).roundToInt()
            "$minF°F – $maxF°F"
        } else {
            val minLabel = formatTempNumber(minCelsius)
            val maxLabel = formatTempNumber(maxCelsius)
            "$minLabel°C – $maxLabel°C"
        }
    }

    private fun formatTempNumber(value: Float): String {
        return if (abs(value - value.roundToInt()) < 0.05f) {
            value.roundToInt().toString()
        } else {
            String.format("%.1f", value)
        }
    }

    fun formatDuration(totalSeconds: Long): String {
        if (totalSeconds <= 0L) return "0s"
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L

        return when {
            days > 0L && hours > 0L -> "${days}d ${hours}h ${minutes}m"
            days > 0L -> "${days}d ${minutes}m"
            hours > 0L -> "${hours}h ${minutes}m"
            minutes > 0L -> "${minutes}m ${seconds}s"
            else -> "${seconds}s"
        }
    }
}
