package com.example.data

enum class SpawnDensity(val label: String, val weight: Int) {
    VERY_HIGH("Very High Density", 5),
    HIGH("High Density", 4),
    MEDIUM("Medium Density", 3),
    LOW("Low Density", 2),
    RARE("Very Rare / Apex", 1)
}

data class SpawnRegion(
    val id: String,
    val mapId: String = "the_island",
    val regionName: String,
    val normalizedX: Float, // 0.0 to 1.0 (relative map coordinates)
    val normalizedY: Float, // 0.0 to 1.0 (relative map coordinates)
    val density: SpawnDensity,
    val rarityText: String,
    val latitude: Float,
    val longitude: Float,
    val biome: String,
    val dangerLevel: String,
    val survivorTip: String
)

object DinosaurSpawnData {

    /**
     * Returns spawn locations for a creature on a specific map across all
     * 12 official and expansion maps from ASE to ASA.
     */
    fun getSpawnLocationsForCreatureAndMap(
        creature: CreatureEntity,
        mapId: String
    ): List<SpawnRegion> {
        return DinosaurMapSpawnCatalog.getSpawnsForMap(
            creatureId = creature.id,
            mapId = mapId,
            creatureDiet = creature.diet,
            creatureName = creature.name
        )
    }

    /**
     * Backward-compatible default query: returns spawn locations on the creature's
     * primary native map (e.g. Scorched Earth for Fasolasuchus, Aberration for Rock Drake, etc.).
     */
    fun getSpawnLocationsForCreature(creature: CreatureEntity): List<SpawnRegion> {
        val primaryMap = getPrimaryNativeMapForCreature(creature)
        val spawns = getSpawnLocationsForCreatureAndMap(creature, primaryMap.id)
        return if (spawns.isNotEmpty()) spawns else getSpawnLocationsForCreatureAndMap(creature, "the_island")
    }

    /**
     * Returns all maps where this dinosaur has confirmed natural wild spawns.
     */
    fun getSupportedMapsForCreature(creature: CreatureEntity): List<ArkMapInfo> {
        return ArkMapRegistry.ALL_MAPS.filter { map ->
            getSpawnLocationsForCreatureAndMap(creature, map.id).isNotEmpty()
        }
    }

    /**
     * Returns creatures spawning on [mapId] with creatures native to [mapId] ordered first.
     */
    fun prioritizeMapCreatures(
        allCreatures: List<CreatureEntity>,
        mapId: String,
        isCustomMap: Boolean = false
    ): List<CreatureEntity> {
        val canonicalMapId = ArkMapRegistry.getMapById(mapId).id
        val matching = allCreatures.filter { creature ->
            getSpawnLocationsForCreatureAndMap(creature, mapId).isNotEmpty()
        }.sortedByDescending { creature ->
            getPrimaryNativeMapForCreature(creature).id == canonicalMapId
        }
        return matching.ifEmpty {
            if (isCustomMap) allCreatures.filter { it.isModded }
            else allCreatures.take(15)
        }
    }

    /**
     * Determines the primary native map for a creature based on its taxonomy and origin.
     */
    fun getPrimaryNativeMapForCreature(creature: CreatureEntity): ArkMapInfo {
        val id = creature.id.lowercase()
        val mod = creature.modName.lowercase()
        return when {
            id.contains("dragontopia") || mod.contains("dragontopia") ->
                ArkMapRegistry.getMapById("dragontopia")

            id.contains("fasola") || id.contains("oasisaur") || id.contains("jerboa") || id.contains("thorny") || id.contains("morella") ->
                ArkMapRegistry.getMapById("scorched_earth")

            id.contains("yi_ling") || id.contains("yiling") || id.contains("rock_drake") || id.contains("reaper") || id.contains("karkinos") || id.contains("ravager") || id.contains("roll_rat") || id.contains("featherlight") || id.contains("glowtail") ->
                ArkMapRegistry.getMapById("aberration")

            id.contains("managarmr") || id.contains("snow_owl") || id.contains("velona") || id.contains("gacha") || id.contains("enforcer") || id.contains("dreadnoughtus") ->
                ArkMapRegistry.getMapById("extinction")

            id.contains("bloodstalker") || id.contains("magmasaur") || id.contains("ferox") || id.contains("megachelon") || id.contains("astrocetus") ->
                ArkMapRegistry.getMapById("genesis_1")

            id.contains("shadowmane") || id.contains("maewing") || id.contains("astrodelphis") || id.contains("voidwyrm") || id.contains("noglin") ->
                ArkMapRegistry.getMapById("genesis_2")

            id.contains("shasta") ->
                ArkMapRegistry.getMapById("the_center")

            id.contains("deinonychus") ->
                ArkMapRegistry.getMapById("valguero")

            id.contains("wyvern") && !id.contains("crystal") ->
                ArkMapRegistry.getMapById("scorched_earth")

            id.contains("griffin") ->
                ArkMapRegistry.getMapById("ragnarok")

            else -> {
                // If it spawns on The Island, default to The Island, else the first supported map
                val supported = getSupportedMapsForCreature(creature)
                supported.find { it.id == "the_island" } ?: supported.firstOrNull() ?: ArkMapRegistry.getMapById("the_island")
            }
        }
    }
}
