package com.example.data

data class CurseForgeModInfo(
    val modId: String,
    val name: String,
    val author: String,
    val description: String,
    val version: String,
    val creatureCount: Int,
    val creatures: List<CreatureEntity>,
    val saddles: List<String> = emptyList(),
    val edition: String = "ASA"
)

data class CurseForgeScanResult(
    val inputQuery: String,
    val parsedIds: List<String>,
    val foundMods: List<CurseForgeModInfo>,
    val allCreatures: List<CreatureEntity>,
    val unrecognizedCount: Int
)

object CurseForgeModScanner {

    const val DEFAULT_PREHISTORIC_BEASTS_IDS = "929532, 930104, 931557, 933454, 935391"

    /**
     * Parse a comma-separated list of CurseForge Mod IDs, Steam Workshop IDs, or creature names
     * and retrieve all associated creature entities and mod info with Beaconapp intelligence.
     */
    fun scanCurseForgeModIds(rawIds: String): CurseForgeScanResult {
        val cleanedInput = rawIds.trim()
        if (cleanedInput.isEmpty()) {
            return CurseForgeScanResult(
                inputQuery = rawIds,
                parsedIds = emptyList(),
                foundMods = emptyList(),
                allCreatures = emptyList(),
                unrecognizedCount = 0
            )
        }

        // Split by comma or semicolon or newline, trim each token and filter out blanks
        val ids = cleanedInput.split(",", ";", "\n")
            .map { it.trim().filter { char -> char.isDigit() || char.isLetter() || char == '_' || char == '-' || char == ' ' } }
            .filter { it.isNotEmpty() }
            .distinct()

        val foundMods = mutableListOf<CurseForgeModInfo>()
        val allCreatures = mutableListOf<CreatureEntity>()
        var unrecognizedCount = 0

        for (id in ids) {
            val modInfo = getModById(id)
            if (modInfo != null) {
                foundMods.add(modInfo)
                allCreatures.addAll(modInfo.creatures)
            } else {
                // Dynamically construct an active server entry using Beacon discovery intelligence
                val generatedMod = generateCustomCurseForgeMod(id)
                foundMods.add(generatedMod)
                allCreatures.addAll(generatedMod.creatures)
                unrecognizedCount++
            }
        }

        return CurseForgeScanResult(
            inputQuery = rawIds,
            parsedIds = ids,
            foundMods = foundMods,
            allCreatures = PreloadedDinoData.deduplicateCreatures(allCreatures),
            unrecognizedCount = unrecognizedCount
        )
    }

    /**
     * Search mods by keyword, mod title, author, or creature name using Beacon Mod Registry.
     */
    fun searchMods(query: String): List<CurseForgeModInfo> {
        return BeaconModRegistry.searchMods(query).map { mod ->
            CurseForgeModInfo(
                modId = mod.curseForgeId.ifEmpty { mod.id },
                name = mod.name,
                author = mod.author,
                description = mod.description,
                version = mod.version,
                creatureCount = mod.creatures.size,
                creatures = mod.creatures,
                saddles = mod.saddles,
                edition = mod.gameEdition
            )
        }
    }

    /**
     * Retrieve all curated Beacon and CurseForge mods available for one-click discovery.
     */
    fun getAllCuratedMods(): List<CurseForgeModInfo> {
        return BeaconModRegistry.getAllKnownMods().map { mod ->
            CurseForgeModInfo(
                modId = mod.curseForgeId.ifEmpty { mod.id },
                name = mod.name,
                author = mod.author,
                description = mod.description,
                version = mod.version,
                creatureCount = mod.creatures.size,
                creatures = mod.creatures,
                saddles = mod.saddles,
                edition = mod.gameEdition
            )
        }
    }

    fun getModById(modId: String): CurseForgeModInfo? {
        val clean = modId.trim()
        val beaconMod = BeaconModRegistry.findModById(clean)
        if (beaconMod != null) {
            return CurseForgeModInfo(
                modId = beaconMod.curseForgeId.ifEmpty { beaconMod.id },
                name = beaconMod.name,
                author = beaconMod.author,
                description = beaconMod.description,
                version = beaconMod.version,
                creatureCount = beaconMod.creatures.size,
                creatures = beaconMod.creatures,
                saddles = beaconMod.saddles,
                edition = beaconMod.gameEdition
            )
        }

        return when (clean) {
            "929532" -> getPrehistoricBeastsPart1()
            "930104" -> getPrehistoricBeastsPart2()
            "931557" -> getPrehistoricBeastsPart3()
            "933454" -> getPrehistoricBeastsPart4()
            "935391" -> getPrehistoricBeastsPart5()
            "900062" -> getArkAdditionsMod()
            "928793" -> getPaleoArkMod()
            "929878" -> getHelicoprionMod()
            "937248" -> getMorosTylosaurusMod()
            "934281" -> getDraconisGlaucusMod()
            else -> null
        }
    }

    /**
     * Prehistoric Beasts Part 1 - Mod ID: 929532 (Queen_Crysta)
     */
    private fun getPrehistoricBeastsPart1(): CurseForgeModInfo {
        val creatures = PrehistoricBeastsDossierData.getPart1Creatures()
        return CurseForgeModInfo(
            modId = "929532",
            name = "Prehistoric Beasts Part 1",
            author = PrehistoricBeastsDossierData.STEAM_LEGACY_AUTHOR,
            description = "The premier installment of the Prehistoric Beasts ASA expansion. Adds Nasutoceratops, Neovenator, Postosuchus, Yangchuanosaurus, Tsintaosaurus, Dearc, Inostrancevia, Neimongosaurus, Pyroraptor, and Siamosaurus with authentic Steam Legacy Helena Walker dossiers, custom taming, sounds, and saddles.",
            version = "v3.1.2",
            creatureCount = creatures.size,
            creatures = creatures,
            saddles = creatures.map { "${it.name} Saddle" },
            edition = "ASA & ASE"
        )
    }

    /**
     * Prehistoric Beasts Part 2 - Mod ID: 930104 (Queen_Crysta)
     */
    private fun getPrehistoricBeastsPart2(): CurseForgeModInfo {
        val creatures = PrehistoricBeastsDossierData.getPart2Creatures()
        return CurseForgeModInfo(
            modId = "930104",
            name = "Prehistoric Beasts Part 2",
            author = PrehistoricBeastsDossierData.STEAM_LEGACY_AUTHOR,
            description = "The second entry in the Prehistoric Beasts saga. Introduces Mapusaurus, Anzu, Jiangjunosaurus, Genyodectes, Zuniceratops, Baculites, Lualabaea, Ornithocheirus, Ouranosaurus, and Paraxenisaurus with full Steam Legacy dossiers and specialized mechanics.",
            version = "v3.0.4",
            creatureCount = creatures.size,
            creatures = creatures,
            saddles = creatures.map { "${it.name} Saddle" },
            edition = "ASA & ASE"
        )
    }

    /**
     * Prehistoric Beasts Part 3 - Mod ID: 931557 (Queen_Crysta)
     */
    private fun getPrehistoricBeastsPart3(): CurseForgeModInfo {
        val creatures = PrehistoricBeastsDossierData.getPart3Creatures()
        return CurseForgeModInfo(
            modId = "931557",
            name = "Prehistoric Beasts Part 3",
            author = PrehistoricBeastsDossierData.STEAM_LEGACY_AUTHOR,
            description = "Part 3 adds Cryodrakon, Lythronax, Koolasuchus, Dolichorhynchops, Axelrodichthys, Giant Sea Slug, Hainosaurus, Pinacosaurus, Prionosuchus, and Saltasaurus to Ark Survival Ascended with complete Steam Legacy dossiers.",
            version = "v2.8.0",
            creatureCount = creatures.size,
            creatures = creatures,
            saddles = creatures.map { "${it.name} Saddle" },
            edition = "ASA & ASE"
        )
    }

    /**
     * Prehistoric Beasts Part 4 - Mod ID: 933454 (Queen_Crysta)
     */
    private fun getPrehistoricBeastsPart4(): CurseForgeModInfo {
        val creatures = PrehistoricBeastsDossierData.getPart4Creatures()
        return CurseForgeModInfo(
            modId = "933454",
            name = "Prehistoric Beasts Part 4",
            author = PrehistoricBeastsDossierData.STEAM_LEGACY_AUTHOR,
            description = "Part 4 brings Dracovenator, Hyneria, Kelenken, Venenosaurus, Dilong, Thresher Shark, Acheroraptor, Lirainosaurus, Massospondylus, and Scelidosaurus to your server with Steam Legacy dossier lore.",
            version = "v2.5.1",
            creatureCount = creatures.size,
            creatures = creatures,
            saddles = creatures.map { "${it.name} Saddle" },
            edition = "ASA & ASE"
        )
    }

    /**
     * Prehistoric Beasts Part 5 - Mod ID: 935391 (Queen_Crysta)
     */
    private fun getPrehistoricBeastsPart5(): CurseForgeModInfo {
        val creatures = PrehistoricBeastsDossierData.getPart5Creatures()
        return CurseForgeModInfo(
            modId = "935391",
            name = "Prehistoric Beasts Part 5",
            author = PrehistoricBeastsDossierData.STEAM_LEGACY_AUTHOR,
            description = "Part 5 introduces Eotriceratops, Haast's Eagle, Sinornithoides, Gandakasia, Angulomastacator, Acrophoca, Edmontosaurus, Gomphotherium, and Purussaurus to your ASA journal with full Steam Legacy Helena dossiers.",
            version = "v2.2.0",
            creatureCount = creatures.size,
            creatures = creatures,
            saddles = creatures.map { "${it.name} Saddle" },
            edition = "ASA & ASE"
        )
    }

    fun getAllPrehistoricBeastsCreatures(): List<CreatureEntity> {
        return PrehistoricBeastsDossierData.getAllCreatures()
    }

    private fun getArkAdditionsMod(): CurseForgeModInfo {
        val beaconAA = BeaconModRegistry.findModById("900062")
        if (beaconAA != null) {
            return CurseForgeModInfo(
                modId = "900062",
                name = beaconAA.name,
                author = beaconAA.author,
                description = beaconAA.description,
                version = beaconAA.version,
                creatureCount = beaconAA.creatures.size,
                creatures = beaconAA.creatures,
                saddles = beaconAA.saddles,
                edition = beaconAA.gameEdition
            )
        }
        val creatures = ServerModParser.getPresetPack("Ark Additions: The Ascended (Expansion Pack)")
        return CurseForgeModInfo(
            modId = "900062",
            name = "Ark Additions: The Ascended",
            author = "Garuga123",
            description = "Acclaimed mod pack featuring Acrocanthosaurus, Xiphactinus, Cryolophosaurus, Brachiosaurus, Ceratosaurus, Archelon, and Deinosuchus.",
            version = "v4.2.0",
            creatureCount = creatures.size,
            creatures = creatures,
            edition = "ASA & ASE"
        )
    }

    private fun getPaleoArkMod(): CurseForgeModInfo {
        val beaconPaleo = BeaconModRegistry.findModById("928793")
        if (beaconPaleo != null) {
            return CurseForgeModInfo(
                modId = "928793",
                name = beaconPaleo.name,
                author = beaconPaleo.author,
                description = beaconPaleo.description,
                version = beaconPaleo.version,
                creatureCount = beaconPaleo.creatures.size,
                creatures = beaconPaleo.creatures,
                saddles = beaconPaleo.saddles,
                edition = beaconPaleo.gameEdition
            )
        }
        val creatures = ServerModParser.getPresetPack("Paleo ARK: Ascended (Apex Overhaul)")
        return CurseForgeModInfo(
            modId = "928793",
            name = "Paleo ARK: Ascended",
            author = "UpFromTheDepths",
            description = "Paleo-accurate remaster overhaul featuring Paleo Giganotosaurus, Paleo Rex, and Paleo Spino.",
            version = "v1.8.5",
            creatureCount = creatures.size,
            creatures = creatures,
            edition = "ASA & ASE"
        )
    }

    private fun getHelicoprionMod(): CurseForgeModInfo {
        val beaconMod = BeaconModRegistry.findModById("900071")
        if (beaconMod != null) {
            return CurseForgeModInfo(
                modId = "929878",
                name = "Big Shark: Helicoprion",
                author = "Garuga123 / SharkModding",
                description = "Brings the legendary Permian buzzsaw shark Helicoprion to Ark Survival Ascended ocean biomes.",
                version = "v2.1.0",
                creatureCount = beaconMod.creatures.size,
                creatures = beaconMod.creatures,
                saddles = beaconMod.saddles,
                edition = "ASA & ASE"
            )
        }
        val def = BeaconModRegistry.resolveModWithBeaconIntelligence("Helicoprion")
        return CurseForgeModInfo(
            modId = "929878",
            name = def.name,
            author = def.author,
            description = def.description,
            version = def.version,
            creatureCount = def.creatures.size,
            creatures = def.creatures,
            saddles = def.saddles,
            edition = def.gameEdition
        )
    }

    private fun getMorosTylosaurusMod(): CurseForgeModInfo {
        val beaconMod = BeaconModRegistry.findModById("937248")
        if (beaconMod != null) {
            return CurseForgeModInfo(
                modId = "937248",
                name = beaconMod.name,
                author = beaconMod.author,
                description = beaconMod.description,
                version = beaconMod.version,
                creatureCount = beaconMod.creatures.size,
                creatures = beaconMod.creatures,
                saddles = beaconMod.saddles,
                edition = beaconMod.gameEdition
            )
        }
        val def = BeaconModRegistry.resolveModWithBeaconIntelligence("Moros Tylosaurus")
        return CurseForgeModInfo(
            modId = "937248",
            name = def.name,
            author = def.author,
            description = def.description,
            version = def.version,
            creatureCount = def.creatures.size,
            creatures = def.creatures,
            saddles = def.saddles,
            edition = def.gameEdition
        )
    }

    private fun getDraconisGlaucusMod(): CurseForgeModInfo {
        val beaconMod = BeaconModRegistry.findModById("934281")
        if (beaconMod != null) {
            return CurseForgeModInfo(
                modId = "934281",
                name = beaconMod.name,
                author = beaconMod.author,
                description = beaconMod.description,
                version = beaconMod.version,
                creatureCount = beaconMod.creatures.size,
                creatures = beaconMod.creatures,
                saddles = beaconMod.saddles,
                edition = beaconMod.gameEdition
            )
        }
        val def = BeaconModRegistry.resolveModWithBeaconIntelligence("Draconis Glaucus")
        return CurseForgeModInfo(
            modId = "934281",
            name = def.name,
            author = def.author,
            description = def.description,
            version = def.version,
            creatureCount = def.creatures.size,
            creatures = def.creatures,
            saddles = def.saddles,
            edition = def.gameEdition
        )
    }

    /**
     * Fallback for any unknown or user-provided numeric CurseForge Mod ID or custom query.
     * Uses Beaconapp intelligence to detect creature names and custom saddles rather than generic placeholders.
     */
    private fun generateCustomCurseForgeMod(modId: String): CurseForgeModInfo {
        val resolved = BeaconModRegistry.resolveModWithBeaconIntelligence(modId)
        return CurseForgeModInfo(
            modId = modId,
            name = resolved.name,
            author = resolved.author,
            description = resolved.description,
            version = resolved.version,
            creatureCount = resolved.creatures.size,
            creatures = resolved.creatures,
            saddles = resolved.saddles,
            edition = resolved.gameEdition
        )
    }
}
