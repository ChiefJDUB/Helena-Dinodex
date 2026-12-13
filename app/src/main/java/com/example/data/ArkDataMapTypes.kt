package com.example.data

/**
 * Data map layers corresponding to the official Ark Wiki Data Maps catalog
 * (https://ark.wiki.gg/wiki/Data_maps):
 * - Creature Spawn Maps (wild dino habitats, nests, rarity, telemetry)
 * - Resource Maps (metal, crystal, obsidian, oil, pearls, beaver dams, element)
 * - Explorer Maps (Helena's notes, dossier caches, artifact caves, obelisks/terminals)
 * - Region Maps (biomes, climate temperatures, hazard ratings)
 * - Waypoint (Name)_WP Maps (in-game GPS coordinate grid & terrain overlay)
 * - Topographic Maps (elevation contours, radiation hazards)
 */
enum class ArkDataMapLayer(
    val title: String,
    val subtitle: String,
    val iconEmoji: String
) {
    SPAWN("Creature Map", "Wild Dino Habitats & GPS Radar", "🦖"),
    RESOURCE("Resource Map", "Metal, Obsidian, Oil & Crystals", "⛏️"),
    EXPLORER("Explorer Map", "Helena's Notes & Artifact Caves", "📜"),
    REGIONS("Region Map", "Biomes, Climates & Hazards", "🗺️"),
    WAYPOINTS("Waypoint (WP) Map", "Official (Name)_WP GPS Grid", "📍"),
    TOPOGRAPHIC("Topographic Map", "Elevation Contours & Hazards", "🏔️")
}

/**
 * Biome, climate zone, or environmental region on an Ark map.
 */
data class MapRegionZone(
    val id: String,
    val name: String,
    val latitude: Float,
    val longitude: Float,
    val tempRange: String, // e.g. "18°C - 28°C"
    val hazardRating: String, // "Safe", "Mild", "High Threat", "Extreme Hazard"
    val biomes: String,
    val description: String,
    val primaryColorHex: Long = 0xFF4CAF50,
    val editionSupport: String = "ASE & ASA" // "ASE & ASA", "ASA Only", "ASE Only"
)

/**
 * High-value resource deposit on an Ark map.
 */
data class MapResourcePoint(
    val id: String,
    val name: String,
    val resourceType: String, // "Metal", "Obsidian", "Crystal", "Oil", "Silica Pearls", "Beaver Dam", "Element"
    val latitude: Float,
    val longitude: Float,
    val density: String,
    val harvestTip: String,
    val primaryColorHex: Long = 0xFFD4AF37,
    val editionSupport: String = "ASE & ASA"
)

/**
 * Explorer note, dossier cache, artifact cave, or obelisk/terminal location on an Ark map.
 */
data class MapExplorerPoint(
    val id: String,
    val title: String,
    val category: String, // "Helena Note", "Artifact Cave", "Obelisk", "Tek Terminal"
    val latitude: Float,
    val longitude: Float,
    val artifactName: String?,
    val recommendedTame: String,
    val journalExcerpt: String,
    val editionSupport: String = "ASE & ASA"
)

/**
 * Deep-dive cartography & progression summary for each ARK map across ASE and ASA.
 */
data class ArkMapTelemetry(
    val mapId: String,
    val mapSizeSqKm: String,
    val aseStatus: String,
    val asaStatus: String,
    val explorerNoteCount: Int,
    val artifactCaveCount: Int,
    val obeliskTerminalCount: Int,
    val bossArenas: String,
    val asaVsAseHighlights: String
)

/**
 * Unified catalog of authentic Ark resource deposits, explorer notes/caves,
 * biome regions, and ASE vs ASA telemetry across all official DLC and custom maps.
 */
object MapDataCatalog {

    private fun resolveCanonicalMapId(mapId: String): String {
        return ArkMapRegistry.getMapById(mapId).id
    }

    fun getResourcePointsForMap(mapId: String): List<MapResourcePoint> {
        val canonicalId = resolveCanonicalMapId(mapId)
        return OfficialMapDataCatalog.getResourcePoints(canonicalId)
            ?: CustomMapDataCatalog.getResourcePoints(canonicalId)
    }

    fun getExplorerPointsForMap(mapId: String): List<MapExplorerPoint> {
        val canonicalId = resolveCanonicalMapId(mapId)
        return OfficialMapDataCatalog.getExplorerPoints(canonicalId)
            ?: CustomMapDataCatalog.getExplorerPoints(canonicalId)
    }

    fun getRegionZonesForMap(mapId: String): List<MapRegionZone> {
        val canonicalId = resolveCanonicalMapId(mapId)
        return OfficialMapDataCatalog.getRegionZones(canonicalId)
            ?: CustomMapDataCatalog.getRegionZones(canonicalId)
    }

    fun getTelemetryForMap(mapId: String): ArkMapTelemetry {
        val canonicalId = resolveCanonicalMapId(mapId)
        return OfficialMapDataCatalog.getTelemetry(canonicalId)
            ?: CustomMapDataCatalog.getTelemetry(canonicalId)
    }

    fun matchesEdition(editionSupport: String, preferAsa: Boolean): Boolean {
        val norm = editionSupport.uppercase()
        return if (preferAsa) {
            norm.contains("ASA")
        } else {
            norm.contains("ASE")
        }
    }

    fun filterResources(
        resources: List<MapResourcePoint>,
        resourceFilter: String,
        query: String = ""
    ): List<MapResourcePoint> {
        val byType = when {
            resourceFilter.equals("All", ignoreCase = true) -> resources
            resourceFilter.equals("Crafting Trio", ignoreCase = true) -> resources.filter {
                it.resourceType.equals("Metal", ignoreCase = true) ||
                    it.resourceType.equals("Obsidian", ignoreCase = true) ||
                    it.resourceType.equals("Polymer", ignoreCase = true)
            }
            else -> resources.filter { it.resourceType.equals(resourceFilter, ignoreCase = true) }
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return byType
        return byType.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.resourceType.contains(trimmed, ignoreCase = true) ||
                it.density.contains(trimmed, ignoreCase = true) ||
                it.harvestTip.contains(trimmed, ignoreCase = true)
        }
    }
}
