package com.example.data

import java.util.UUID

object ServerModParser {

    data class ParsedDinoResult(
        val name: String,
        val blueprint: String,
        val diet: String = "Carnivore",
        val modName: String = "Server Mod",
        val tamingMethod: String = "Knockout",
        val preferredFood: String = "Exceptional Kibble > Prime Meat",
        val suggestedSaddleLevel: Int = 60,
        val detectedFrom: String = "Blueprint Scan"
    )

    data class DualIniScanResult(
        val allCreatures: List<CreatureEntity>,
        val detectedModIds: List<String>,
        val detectedBlueprints: List<String>,
        val gameIniCreatureCount: Int,
        val gameUserSettingsCreatureCount: Int,
        val activeModsSummary: String,
        val summaryMessage: String
    )

    /**
     * Parses BOTH Game.ini and GameUserSettings.ini simultaneously from separate inputs.
     * Uses GameUserSettings.ini to extract ActiveMods=... and server mod configurations,
     * while using Game.ini to extract NPCSpawnEntriesContainer, DinoSpawnWeightMultipliers,
     * NPCReplacements, and exact creature blueprint classes.
     * Combines findings with Beaconapp and Ark Wiki intelligence.
     */
    fun parseDualIniConfigs(
        gameIniText: String,
        gameUserSettingsIniText: String,
        defaultModName: String = "Server Cluster Mod"
    ): DualIniScanResult {
        val detectedModIds = mutableListOf<String>()
        val detectedBlueprints = mutableListOf<String>()
        val combinedCreatures = mutableListOf<CreatureEntity>()

        // 1. Parse GameUserSettings.ini (ActiveMods, server settings, mod headers)
        val gusClean = gameUserSettingsIniText.trim()
        val gusCreatures = mutableListOf<CreatureEntity>()
        if (gusClean.isNotBlank()) {
            val activeModsRegex = Regex("ActiveMods[\\s]*=[\\s]*([0-9,;\\s]+)", RegexOption.IGNORE_CASE)
            val matches = activeModsRegex.findAll(gusClean)
            for (match in matches) {
                val rawIds = match.groupValues[1]
                val ids = rawIds.split(Regex("[,;\\s]+")).map { it.trim() }.filter { it.isNotBlank() }
                detectedModIds.addAll(ids)
            }

            // Also check for ModId=... in custom blocks
            val modIdRegex = Regex("(?:ModId|Mod_ID|CurseForgeId)[\\s]*=[\\s]*([0-9]+)", RegexOption.IGNORE_CASE)
            modIdRegex.findAll(gusClean).forEach { m ->
                val id = m.groupValues[1].trim()
                if (id.isNotBlank() && !detectedModIds.contains(id)) {
                    detectedModIds.add(id)
                }
            }

            // Ingest all creatures for discovered mod IDs
            for (modId in detectedModIds.distinct()) {
                val beaconMod = BeaconModRegistry.resolveModWithBeaconIntelligence(modId)
                if (beaconMod.creatures.isNotEmpty()) {
                    gusCreatures.addAll(beaconMod.creatures.map { it.copy(modName = beaconMod.name) })
                }
                val cfResult = CurseForgeModScanner.scanCurseForgeModIds(modId)
                if (cfResult.allCreatures.isNotEmpty()) {
                    gusCreatures.addAll(cfResult.allCreatures)
                }
            }

            // Also parse any direct blueprints or tags present in GameUserSettings.ini
            val directGus = parseServerConfigOrCodes(gusClean, defaultModName)
            gusCreatures.addAll(directGus)
        }

        // 2. Parse Game.ini (NPCSpawnEntriesContainer, DinoSpawnWeightMultipliers, NPCReplacements, Character_BP)
        val gameIniClean = gameIniText.trim()
        val gameIniCreatures = mutableListOf<CreatureEntity>()
        if (gameIniClean.isNotBlank()) {
            val bpRegex = Regex("([A-Za-z0-9_]+)_Character_BP(?:_C)?", RegexOption.IGNORE_CASE)
            bpRegex.findAll(gameIniClean).forEach { m ->
                val bp = m.groupValues[0]
                if (!detectedBlueprints.contains(bp)) {
                    detectedBlueprints.add(bp)
                }
            }

            val parsedGameIni = parseServerConfigOrCodes(gameIniClean, defaultModName)
            gameIniCreatures.addAll(parsedGameIni)
        }

        // 3. Merge, Deduplicate and Enrich with canonical dossiers
        val allDinos = (gusCreatures + gameIniCreatures)
        val seenKeys = mutableSetOf<String>()

        for (dino in allDinos) {
            val key = PreloadedDinoData.deduplicationKey(dino)
            if (!seenKeys.contains(key)) {
                seenKeys.add(key)
                if (dino.isBlankDossier()) {
                    combinedCreatures.add(dino)
                } else {
                    val highResUrl = ArkWikiSteamParserService.resolveHighResDossierUrl(dino)
                    combinedCreatures.add(dino.copy(dossierUrl = highResUrl))
                }
            }
        }

        val activeSummary = if (detectedModIds.isNotEmpty()) {
            "Active Mods Detected: ${detectedModIds.distinct().joinToString(", ")}"
        } else "No ActiveMods directive detected"

        val summary = "Discovered ${combinedCreatures.size} species (${gameIniCreatures.size} from Game.ini, ${gusCreatures.size} from GameUserSettings.ini, ${detectedModIds.size} mod IDs)."

        return DualIniScanResult(
            allCreatures = combinedCreatures,
            detectedModIds = detectedModIds.distinct(),
            detectedBlueprints = detectedBlueprints.distinct(),
            gameIniCreatureCount = gameIniCreatures.size,
            gameUserSettingsCreatureCount = gusCreatures.size,
            activeModsSummary = activeSummary,
            summaryMessage = summary
        )
    }

    /**
     * Parse raw text from Ark server Game.ini, GameUserSettings.ini, ActiveMods directives, spawn codes, or JSON.
     */
    fun parseServerConfigOrCodes(rawText: String, defaultModName: String = "Custom Server Mod"): List<CreatureEntity> {
        val creatures = mutableListOf<CreatureEntity>()
        val cleaned = rawText.trim()

        if (cleaned.isEmpty()) return emptyList()

        // 1. Check for ActiveMods= in GameUserSettings.ini / Game.ini
        val activeModsRegex = Regex("ActiveMods[\\s]*=[\\s]*([0-9,;\\s]+)", RegexOption.IGNORE_CASE)
        val activeModsMatch = activeModsRegex.find(rawText)
        if (activeModsMatch != null) {
            val modIdsRaw = activeModsMatch.groupValues[1]
            val cfResult = CurseForgeModScanner.scanCurseForgeModIds(modIdsRaw)
            if (cfResult.allCreatures.isNotEmpty()) {
                creatures.addAll(cfResult.allCreatures)
            }
        }

        // 2. Check for JSON format
        if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
            val jsonParsed = parseSimpleJsonArray(cleaned, defaultModName)
            if (jsonParsed.isNotEmpty()) {
                creatures.addAll(jsonParsed)
                return creatures.distinctBy { it.id }
            }
        }

        // 3. Parse INI lines & Blueprint strings
        val blueprintRegex = Regex("([A-Za-z0-9_]+)_Character_BP(?:_C)?", RegexOption.IGNORE_CASE)
        val dinoNameTagRegex = Regex("DinoNameTag[\\s]*=[\\s]*([A-Za-z0-9_]+)", RegexOption.IGNORE_CASE)
        val summonRegex = Regex("(?:cheat\\s+)?(?:summon|gfi|SpawnDino)\\s+([A-Za-z0-9_]+)", RegexOption.IGNORE_CASE)
        val modIdRegex = Regex("ModId[\\s]*=[\\s]*([0-9]+)", RegexOption.IGNORE_CASE)

        val detectedModId = modIdRegex.find(rawText)?.groupValues?.getOrNull(1) ?: "server_mod"

        val foundNames = mutableSetOf<String>()

        // Find by Character_BP
        blueprintRegex.findAll(rawText).forEach { match ->
            val rawName = match.groupValues[1]
            foundNames.add(cleanDinoName(rawName))
        }

        // Find by DinoNameTag
        dinoNameTagRegex.findAll(rawText).forEach { match ->
            val rawName = match.groupValues[1]
            foundNames.add(cleanDinoName(rawName))
        }

        // Find by summon commands
        summonRegex.findAll(rawText).forEach { match ->
            val rawName = match.groupValues[1].replace("_Character_BP_C", "").replace("_Character_BP", "")
            foundNames.add(cleanDinoName(rawName))
        }

        // If simple comma or newline list was provided (e.g., "Acrocanthosaurus\nHelicoprion")
        if (foundNames.isEmpty()) {
            val lines = rawText.lines()
            for (line in lines) {
                val trimmed = line.trim()
                if (trimmed.isNotEmpty() && !trimmed.startsWith("#") && !trimmed.startsWith("//") && trimmed.length in 3..40) {
                    foundNames.add(cleanDinoName(trimmed))
                }
            }
        }

        var pageCounter = 100
        for (name in foundNames) {
            val beaconMatch = BeaconModRegistry.searchMods(name)
                .flatMap { it.creatures }
                .firstOrNull { it.name.equals(name, ignoreCase = true) || it.name.lowercase().contains(name.lowercase()) }

            if (beaconMatch != null) {
                creatures.add(beaconMatch.copy(modName = defaultModName))
                continue
            }

            val bpClass = "${name.replace(" ", "")}_Character_BP_C"
            val isHerbivore = guessHerbivore(name)
            val diet = if (isHerbivore) "Herbivore" else "Carnivore"
            val food = if (isHerbivore) "Exceptional Kibble > Sweet Veggie Cake > Crops" else "Exceptional Kibble > Raw Mutton > Prime Meat"
            val tamingMethod = "Knockout / Server Modded Procedure"

            val displayName = CreatureEntity.formatCreatureNameWithoutMod(name, defaultModName, isModded = true)
            val cleanId = "mod_${displayName.lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }}"
            val entity = CreatureEntity(
                id = cleanId,
                name = displayName,
                speciesName = "$displayName sp.",
                timePeriod = "Prehistoric / Modded Server",
                diet = diet,
                temperament = if (isHerbivore) "Docile / Defensive" else "Aggressive",
                tamingMethod = tamingMethod,
                preferredFood = food,
                tamingStrategy = "Imported from server configuration. Recommended setup: standard metal doorframe cage trap. Use Tranq Darts or Shocking Tranqs until knocked out.",
                wildNotes = "Specimen discovered via Ark server mod configuration ($defaultModName). Displays modified stats and custom behaviors specific to the host server ecosystem.",
                domesticatedNotes = "Provides high utility for tribe defense, resource acquisition, and mod-specific combat abilities on this server.",
                baseHealth = if (isHerbivore) 1200 else 1050,
                baseStamina = 400,
                baseOxygen = 150,
                baseFood = 3000,
                baseWeight = 500,
                baseMelee = 55,
                baseTorpor = 1400,
                torporDepletionRate = "Medium",
                saddleLevel = 65,
                saddleCrafting = "Smithy: 320x Hide, 180x Fiber, 40x Metal Ingot",
                specialAbilities = "• Modded server specimen with custom stat scaling and combat abilities.\n• Configured for server spawn table.",
                harvestingRatings = if (isHerbivore) "Berries: 5/5 ★★★★★ | Wood: 4/5 ★★★★☆ | Thatch: 4/5 ★★★★☆" else "Raw Meat: 5/5 ★★★★★ | Prime Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                spawnCommand = "cheat summon $bpClass\ncheat gfi ${name.replace(" ", "")}Saddle 1 0 0",
                isModded = true,
                modName = defaultModName,
                modId = detectedModId,
                pageNumber = pageCounter++,
                iconKey = "modded"
            )
            creatures.add(entity)
        }

        return PreloadedDinoData.deduplicateCreatures(creatures)
    }

    private fun cleanDinoName(raw: String): String {
        var result = raw.replace("_Character_BP_C", "", ignoreCase = true)
            .replace("_Character_BP", "", ignoreCase = true)
            .replace("Mod_", "", ignoreCase = true)
            .replace("_", " ")
            .trim()

        // CamelCase to words (e.g., PaleoRex -> Paleo Rex)
        result = result.replace(Regex("(?<=[a-z])(?=[A-Z])"), " ")
        return result.split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
    }

    private fun guessHerbivore(name: String): Boolean {
        val lower = name.lowercase()
        return lower.contains("brachio") || lower.contains("sauropod") || lower.contains("stego") ||
                lower.contains("ankylo") || lower.contains("trike") || lower.contains("parasaur") ||
                lower.contains("diplodocus") || lower.contains("paracer") || lower.contains("chalicotherium") ||
                lower.contains("therizino") || lower.contains("archelon") || lower.contains("mammoth")
    }

    private fun parseSimpleJsonArray(json: String, defaultModName: String): List<CreatureEntity> {
        // Lightweight regex-based JSON parser without external schema fragility
        val items = mutableListOf<CreatureEntity>()
        val objectRegex = Regex("\\{[^}]+\\}")
        val matches = objectRegex.findAll(json)

        var pageIndex = 120
        for (match in matches) {
            val block = match.value
            val name = extractJsonField(block, "name") ?: continue
            val species = extractJsonField(block, "species") ?: "$name sp."
            val diet = extractJsonField(block, "diet") ?: "Carnivore"
            val modName = extractJsonField(block, "modName") ?: defaultModName
            val tamingMethod = extractJsonField(block, "tamingMethod") ?: "Knockout"
            val food = extractJsonField(block, "preferredFood") ?: "Exceptional Kibble > Prime Meat"
            val hp = extractJsonField(block, "baseHealth")?.toIntOrNull() ?: 1100
            val torpor = extractJsonField(block, "baseTorpor")?.toIntOrNull() ?: 1500
            val saddleLvl = extractJsonField(block, "saddleLevel")?.toIntOrNull() ?: 65
            val bp = extractJsonField(block, "blueprint") ?: "${name.replace(" ", "")}_Character_BP_C"

            val cleanId = "mod_${name.lowercase().replace(" ", "_").filter { it.isLetterOrDigit() || it == '_' }}"
            items.add(
                CreatureEntity(
                    id = cleanId,
                    name = name,
                    speciesName = species,
                    timePeriod = "Modded Server Specimen",
                    diet = diet,
                    temperament = extractJsonField(block, "temperament") ?: "Territorial",
                    tamingMethod = tamingMethod,
                    preferredFood = food,
                    tamingStrategy = extractJsonField(block, "tamingStrategy") ?: "Server mod creature. Use standard knockout trap with Tranq Darts.",
                    wildNotes = extractJsonField(block, "wildNotes") ?: "Documented from server mod $modName. Highly valued addition to the local Ark ecosystem.",
                    domesticatedNotes = extractJsonField(block, "domesticatedNotes") ?: "Tamed for combat and specialized tribe utility.",
                    baseHealth = hp,
                    baseStamina = extractJsonField(block, "baseStamina")?.toIntOrNull() ?: 420,
                    baseOxygen = 150,
                    baseFood = 3000,
                    baseWeight = extractJsonField(block, "baseWeight")?.toIntOrNull() ?: 500,
                    baseMelee = extractJsonField(block, "baseMelee")?.toIntOrNull() ?: 60,
                    baseTorpor = torpor,
                    torporDepletionRate = "Medium",
                    saddleLevel = saddleLvl,
                    saddleCrafting = "Smithy: 350x Hide, 200x Fiber, 50x Metal Ingot",
                    specialAbilities = "• Custom modded creature abilities.\n• Server verified spawn.",
                    harvestingRatings = "Raw Meat: 4/5 ★★★★☆ | Prime Meat: 4/5 ★★★★☆ | Hide: 4/5 ★★★★☆",
                    spawnCommand = "cheat summon $bp",
                    isModded = true,
                    modName = modName,
                    modId = extractJsonField(block, "modId") ?: "mod_json",
                    pageNumber = pageIndex++,
                    iconKey = "modded"
                )
            )
        }
        return PreloadedDinoData.deduplicateCreatures(items)
    }

    private fun extractJsonField(jsonBlock: String, fieldName: String): String? {
        val regex = Regex("\"$fieldName\"\\s*:\\s*\"?([^,\"}]+)\"?", RegexOption.IGNORE_CASE)
        return regex.find(jsonBlock)?.groupValues?.getOrNull(1)?.trim()
    }

    /**
     * Famous ASA Mod Packs presets ready to inject into the journal
     */
    fun getPresetPack(packName: String): List<CreatureEntity> {
        return when (packName) {
            "Ark Additions: The Ascended (Expansion Pack)" -> listOf(
                CreatureEntity(
                    id = "mod_acrocanthosaurus",
                    name = "Acrocanthosaurus",
                    speciesName = "Acrocanthosaurus atokensis",
                    timePeriod = "Early Cretaceous",
                    diet = "Carnivore",
                    temperament = "Aggressive",
                    tamingMethod = "Special Knockout (Shield Intoxication)",
                    preferredFood = "Extraordinary Kibble > Raw Mutton > Prime Meat",
                    tamingStrategy = "MODDED TAMING: Equip a heavy riot or metal shield. When the Acro enters its enraged defensive stance, it will unleash massive bites. Block its heavy attacks with your shield; the deflection forces its torpor to shoot up until it collapses!",
                    wildNotes = "Added via 'Ark Additions: The Ascended'. An armored apex theropod with heavy spinal ridges that absorb kinetic shock. In combat, it enters a juggernaut stance that converts incoming damage into defensive buffs.",
                    domesticatedNotes = "An unmatched boss brawler. Its adrenaline stance nullifies incoming damage and reflects trauma back onto attackers.",
                    baseHealth = 1350,
                    baseStamina = 420,
                    baseOxygen = 150,
                    baseFood = 3500,
                    baseWeight = 620,
                    baseMelee = 58,
                    baseTorpor = 1900,
                    torporDepletionRate = "Medium",
                    saddleLevel = 78,
                    saddleCrafting = "Smithy: 420x Hide, 240x Fiber, 90x Metal Ingot",
                    specialAbilities = "• Kinetic Adrenaline Stance: Shrugs off 75% damage and amplifies outgoing damage.\n• Intimidating Roar: Buffs tribe carnivores.",
                    harvestingRatings = "Raw Meat: 5/5 ★★★★★ | Prime Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                    spawnCommand = "cheat summon Acro_Character_BP_C\ncheat gfi AcroSaddle 1 0 0",
                    isModded = true,
                    modName = "Ark Additions: The Ascended",
                    modId = "900062",
                    pageNumber = 14,
                    iconKey = "acro"
                ),
                CreatureEntity(
                    id = "mod_xiphactinus",
                    name = "Xiphactinus",
                    speciesName = "Xiphactinus audax",
                    timePeriod = "Late Cretaceous",
                    diet = "Carnivore",
                    temperament = "Aggressive",
                    tamingMethod = "Knockout (Harpoon / Crossbow)",
                    preferredFood = "Superior Kibble > Raw Prime Fish Meat",
                    tamingStrategy = "MODDED TAMING: Lure into a water pen or fire Tranq Harpoon Bolts while riding a fast aquatic mount like an Ichthyosaurus or Megalodon. Beware of its thrash frenzy when surrounded by wild schools.",
                    wildNotes = "Added via 'Ark Additions: The Ascended'. The voracious 'Bulldog Fish' of the prehistoric oceans. It forms frenzy packs capable of shredding marine predators twice its size.",
                    domesticatedNotes = "The fastest aquatic raider in the sea. Possesses a swallowing thrash attack that can latch onto small prey and devour them whole.",
                    baseHealth = 750,
                    baseStamina = 500,
                    baseOxygen = 1000,
                    baseFood = 2500,
                    baseWeight = 420,
                    baseMelee = 40,
                    baseTorpor = 900,
                    torporDepletionRate = "Fast",
                    saddleLevel = 64,
                    saddleCrafting = "Smithy: 260x Hide, 160x Fiber, 35x Metal Ingot",
                    specialAbilities = "• Frenzy Pack Roar: Increases attack speed of nearby fish.\n• Grab & Thrash: Latches onto medium prey and executes a blood thrash.",
                    harvestingRatings = "Prime Fish Meat: 5/5 ★★★★★ | Raw Meat: 4/5 ★★★★☆",
                    spawnCommand = "cheat summon Xiphactinus_Character_BP_C\ncheat gfi XiphactinusSaddle 1 0 0",
                    isModded = true,
                    modName = "Ark Additions: The Ascended",
                    modId = "900062",
                    pageNumber = 15,
                    iconKey = "xiphactinus"
                ),
                CreatureEntity(
                    id = "mod_cryolophosaurus",
                    name = "Cryolophosaurus",
                    speciesName = "Cryolophosaurus ellioti",
                    timePeriod = "Early Jurassic",
                    diet = "Carnivore",
                    temperament = "Aggressive",
                    tamingMethod = "Knockout (Antifreeze Trap)",
                    preferredFood = "Superior Kibble > Raw Mutton > Prime Meat",
                    tamingStrategy = "MODDED TAMING: Stay at range. The Cryolophosaurus spits freezing liquid that slows and dismounts survivors. Use Otters or fur armor, trap in stone, and shoot through door gaps.",
                    wildNotes = "Added via 'Ark Additions: The Ascended'. Known as the 'Frozen Crested Tyrant', it roams icy tundras and snow peaks, spitting cryogenic bile that flash-freezes prey.",
                    domesticatedNotes = "Exceptional utility mount. Its cryogenic spit can freeze enemy dinosaurs solid for 8 seconds, providing unmatched crowd control.",
                    baseHealth = 820,
                    baseStamina = 400,
                    baseOxygen = 150,
                    baseFood = 2600,
                    baseWeight = 380,
                    baseMelee = 38,
                    baseTorpor = 950,
                    torporDepletionRate = "Medium",
                    saddleLevel = 61,
                    saddleCrafting = "Smithy: 270x Hide, 175x Fiber, 40x Metal Ingot",
                    specialAbilities = "• Cryogenic Freeze Spit: Freezes targets in a block of ice.\n• Crest Frost Aura: Insulates rider in cold biomes.",
                    harvestingRatings = "Raw Meat: 4/5 ★★★★☆ | Prime Meat: 4/5 ★★★★☆ | Organic Polymer: 4/5 ★★★★☆",
                    spawnCommand = "cheat summon Cryolo_Character_BP_C\ncheat gfi CryoloSaddle 1 0 0",
                    isModded = true,
                    modName = "Ark Additions: The Ascended",
                    modId = "900062",
                    pageNumber = 16,
                    iconKey = "cryolo"
                )
            )
            "Paleo ARK: Ascended (Apex Overhaul)" -> listOf(
                CreatureEntity(
                    id = "mod_paleo_giga",
                    name = "Paleo Giganotosaurus",
                    speciesName = "Giganotosaurus furiosus (Paleo)",
                    timePeriod = "Late Cretaceous",
                    diet = "Carnivore",
                    temperament = "Hyper-Aggressive",
                    tamingMethod = "Knockout (Reinforced Metal Cage)",
                    preferredFood = "Exceptional Kibble > Raw Mutton",
                    tamingStrategy = "MODDED VARIANT (Paleo ARK): Requires 4 metal dinosaur gates and at least 3 large bear traps. Torpor depletes with staggering speed. Keep 400+ Narcotics or Bio-Toxin ready.",
                    wildNotes = "A remastered behemoth from Paleo ARK. Possesses realistic feathered neck crests and an earth-trembling stride that shatters boulders.",
                    domesticatedNotes = "The pinnacle land siege engine. Its Paleo roar stuns smaller predators and grants fear immunity to your tribe's battle herd.",
                    baseHealth = 80000,
                    baseStamina = 400,
                    baseOxygen = 150,
                    baseFood = 4000,
                    baseWeight = 700,
                    baseMelee = 200,
                    baseTorpor = 10000,
                    torporDepletionRate = "Extreme",
                    saddleLevel = 96,
                    saddleCrafting = "Smithy: 680x Hide, 350x Fiber, 120x Metal Ingot",
                    specialAbilities = "• Paleo Roar: Terrifies surrounding predators.\n• Bleed Jaw: Inflicts 5% HP bleed on heavy targets.\n• Colossal siege damage against stone and wood.",
                    harvestingRatings = "Raw Meat: 5/5 ★★★★★ | Prime Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                    spawnCommand = "cheat summon Paleo_Giga_Character_BP_C\ncheat gfi GigaSaddle 1 0 0",
                    dossierUrl = "https://i.ytimg.com/vi/NrL9sBo41_g/maxresdefault.jpg",
                    isModded = true,
                    modName = "Paleo ARK: Ascended",
                    modId = "928793",
                    pageNumber = 17,
                    iconKey = "paleo_giga"
                )
            )
            else -> emptyList()
        }
    }
}
