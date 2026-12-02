package com.example.data

import com.example.R

/**
 * Official and expansion map catalog across Ark: Survival Ascended (ASA)
 * and Ark: Survival Evolved (ASE), including DLC and community expansions.
 * Stores direct high-resolution map URLs for both ASA and ASE releases.
 */
enum class ArkMapCategory(val label: String) {
    ALL("All Maps"),
    OFFICIAL("Official"),
    MODDED("Modded Maps")
}

data class ArkMapInfo(
    val id: String,
    val displayName: String,
    val shortName: String,
    val era: String, // "ASA & ASE", "ASA DLC", "ASE DLC (ASA Upcoming)", etc.
    val isAsaReleased: Boolean,
    val hasAsaVersion: Boolean,
    val asaMapUrl: String?,
    val aseMapUrl: String,
    val topographicMapUrl: String?,
    val localFallbackResId: Int?,
    val mapTheme: String,
    val environmentDescription: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val category: ArkMapCategory = ArkMapCategory.OFFICIAL
) {
    /**
     * Returns the preferred map URL based on user selected edition ("ASA" vs "ASE").
     */
    fun getMapImageUrl(preferAsa: Boolean): String {
        return if (preferAsa && !asaMapUrl.isNullOrBlank()) {
            asaMapUrl
        } else {
            aseMapUrl
        }
    }
}

object ArkMapRegistry {

    val ALL_MAPS: List<ArkMapInfo> = listOf(
        ArkMapInfo(
            id = "the_island",
            displayName = "The Island",
            shortName = "Island",
            era = "ASA & ASE Core",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/The_Island_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/The_Island_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/The_Island_Topographic_Map.jpg",
            localFallbackResId = R.drawable.bg_island_map,
            mapTheme = "Tropical Island & Prehistoric Calderas",
            environmentDescription = "The canonical Ark with temperate coastlines, dense southern jungles, inland redwood forests, and freezing northern peaks.",
            primaryColorHex = 0xFF2E7D32, // Forest Green
            secondaryColorHex = 0xFF81C784,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "scorched_earth",
            displayName = "Scorched Earth",
            shortName = "Scorched",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Desert Wasteland & Great Dunes",
            environmentDescription = "An unforgiving desert world afflicted by electrical storms, sandstorms, intense heatwaves, and deep trench wyvern nests.",
            primaryColorHex = 0xFFD87D2A, // Desert Amber / Terracotta
            secondaryColorHex = 0xFFFFB74D,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "the_center",
            displayName = "The Center",
            shortName = "Center",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/The_Center_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/The_Center_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/The_Center_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Floating Island & Oceanic Trench",
            environmentDescription = "A colossal floating island suspended above an immense subterranean biosphere, surrounded by oceanic archipelagos and lava biomes.",
            primaryColorHex = 0xFF00838F, // Deep Cyan
            secondaryColorHex = 0xFF4DD0E1,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "aberration",
            displayName = "Aberration",
            shortName = "Aberration",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Aberration_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Aberration_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Aberration_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Subterranean Bioluminescent Chasm",
            environmentDescription = "A malfunctioning, subterranean Ark exposed to deadly solar radiation. Features fertile marshes, bioluminescent fungal forests, and radioactive element depths.",
            primaryColorHex = 0xFF7B1FA2, // Bioluminescent Violet
            secondaryColorHex = 0xFFBA68C8,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "extinction",
            displayName = "Extinction",
            shortName = "Extinction",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Extinction_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Extinction_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Extinction_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Ruined Earth & Elemental Sanctuaries",
            environmentDescription = "The ravaged surface of Earth overrun by Corrupted Element. Features the derelict high-tech Sanctuary City, the Snow and Desert Proto-ARMs, and the Crater Forest.",
            primaryColorHex = 0xFFC2185B, // Corrupted Magenta / Tech
            secondaryColorHex = 0xFFF06292,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "ragnarok",
            displayName = "Ragnarok",
            shortName = "Ragnarok",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Ragnarok_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Ragnarok_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Ragnarok_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Nordic Highlands & Volcanic Coast",
            environmentDescription = "A vast 144-square-kilometer realm combining active volcanoes, rolling green highlands, sprawling desert plateaus, and ocean canyons.",
            primaryColorHex = 0xFF388E3C, // Highland Green
            secondaryColorHex = 0xFFA5D6A7,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "valguero",
            displayName = "Valguero",
            shortName = "Valguero",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Valguero_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Valguero_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Valguero_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "White Cliffs & Emerald Redwood Valleys",
            environmentDescription = "Majestic white chalk spires, lush central lakes, a sprawling underground abyss trench, and snow-capped mountain ranges.",
            primaryColorHex = 0xFF455A64, // Slate Chalk
            secondaryColorHex = 0xFF90A4AE,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "genesis_1",
            displayName = "Genesis Part 1",
            shortName = "Gen 1",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Genesis_Part_1_Map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Genesis_Part_1_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Genesis_Part_1_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Five-Biome Simulation Matrix",
            environmentDescription = "A virtual reality testbed with five disconnected extreme simulations: Bog, Arctic, Ocean, Volcanic, and the low-gravity Lunar biome.",
            primaryColorHex = 0xFF00ACC1, // Simulation Cyan
            secondaryColorHex = 0xFF80DEEA,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "genesis_2",
            displayName = "Genesis Part 2",
            shortName = "Gen 2",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Genesis_Part_2_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Genesis_Part_2_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Genesis_Part_2_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Colony Starship Eden & Rockwell Flesh",
            environmentDescription = "A gigantic colony starship divided into the pristine ring of the Eden Biosphere and the nightmarish mutated flesh of Rockwell's Garden.",
            primaryColorHex = 0xFFE53935, // Rockwell Crimson
            secondaryColorHex = 0xFFEF9A9A,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "lost_colony",
            displayName = "Lost Colony",
            shortName = "Lost Colony",
            era = "ASA Sci-Fi Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Extinction_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Extinction_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Extinction_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Derelict Orbital Colony & Terraformed Biospheres",
            environmentDescription = "An abandoned orbital colony facility with overgrown terraforming domes, derelict sci-fi labs, radiation zones, and corrupted cybernetic wildlife.",
            primaryColorHex = 0xFF00E5FF, // Sci-Fi Cyan
            secondaryColorHex = 0xFF546E7A,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "crystal_isles",
            displayName = "Crystal Isles",
            shortName = "Crystal",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_Topographic_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Eldritch Crystal Archipelago",
            environmentDescription = "A visually stunning wonderland of floating crystal islands, elder groves, glowing blossom trees, and crystalline wyvern sanctuaries.",
            primaryColorHex = 0xFF8E24AA, // Crystal Amethyst
            secondaryColorHex = 0xFFCE93D8,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "lost_island",
            displayName = "Lost Island",
            shortName = "Lost Isle",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Lost_Island_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Lost_Island_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Lost_Island_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Volcanic Jungle & Temple Ruins",
            environmentDescription = "A sprawling 150-sq-km wilderness dominated by volcanic peaks, ancient jungle temples, and expansive coral coastlines.",
            primaryColorHex = 0xFF00796B, // Tropical Teal
            secondaryColorHex = 0xFF80CBC4,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "fjordur",
            displayName = "Fjordor",
            shortName = "Fjordor",
            era = "ASA & ASE Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Fjordur_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Norse Realms & Mythological Portals",
            environmentDescription = "A cold Nordic archipelago coupled with portal gates to three mystical mythical realms: Jotunheim, Vanaheim, and Asgard.",
            primaryColorHex = 0xFF1976D2, // Norse Frost Blue
            secondaryColorHex = 0xFF90CAF9,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "thaloria",
            displayName = "Thaloria",
            shortName = "Thaloria",
            era = "ASA Fantasy Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Mystic High-Fantasy & Crystal Citadels",
            environmentDescription = "A lush, enchanted high-fantasy realm of glowing fairy glens, crystalline mountain citadels, ancient elven ruins, and mythical dragon roosts.",
            primaryColorHex = 0xFF8E24AA, // Mystic Amethyst
            secondaryColorHex = 0xFF00E676,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "astraeos",
            displayName = "Astraeos",
            shortName = "Astraeos",
            era = "ASA & ASE Modded Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Astraeos_Map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Astraeos_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Astraeos_Map_ASA.jpg",
            localFallbackResId = null,
            mapTheme = "Greco-Roman Mythic Realm",
            environmentDescription = "A monumental Mediterranean modded Ark featuring Mount Olympus, Aegean archipelagos, marble ruins, and mythological titans.",
            primaryColorHex = 0xFF3F51B5, // Mythic Royal Blue
            secondaryColorHex = 0xFF7986CB,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "the_volcano",
            displayName = "The Volcano",
            shortName = "Volcano",
            era = "ASE & ASA Modded Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Volcano_Topographic_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Volcano_Topographic_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Volcano_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Primordial Caldera & Elemental Islands",
            environmentDescription = "An explosive volcanic realm characterized by glowing magma rivers, dense jungle perimeters, and mineral-rich craters.",
            primaryColorHex = 0xFFD84315, // Magma Orange
            secondaryColorHex = 0xFFFF7043,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "aquatica",
            displayName = "Aquatica",
            shortName = "Aquatica",
            era = "ASA Oceanic Deep Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/The_Center_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/The_Center_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/The_Center_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Sunken Abyssal Trenches & Submerged Sea Domes",
            environmentDescription = "A revolutionary underwater Ark dominated by abyssal oceanic trenches, submerged oxygen domes, bioluminescent kelp biomes, and colossal sea leviathans.",
            primaryColorHex = 0xFF006064, // Abyssal Deep Ocean
            secondaryColorHex = 0xFF00B0FF,
            category = ArkMapCategory.MODDED
        ),
        // Additional Community & Modded Maps
        ArkMapInfo(
            id = "forglar",
            displayName = "Forglar",
            shortName = "Forglar",
            era = "ASA & ASE Modded Fantasy",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Enchanted Fantasy Highlands & Mist",
            environmentDescription = "A high-fantasy landscape with enchanted crystal woods, floating ruins, sprawling mist valleys, and primordial caverns.",
            primaryColorHex = 0xFF6A1B9A, // Enchanted Violet
            secondaryColorHex = 0xFFAB47BC,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "svartalfheim",
            displayName = "Svartalfheim",
            shortName = "Svartalf",
            era = "ASA & ASE Dwarven Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Fjordur_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Dwarven Mines & Gold Caverns",
            environmentDescription = "A no-flyer custom dwarven experience with extensive subterranean dwarven fortresses, gold mines, and legendary smithies.",
            primaryColorHex = 0xFFB78103, // Dwarven Gold
            secondaryColorHex = 0xFFFFD54F,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "caballus",
            displayName = "Caballus",
            shortName = "Caballus",
            era = "ASE & ASA Modded Steppes",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Valguero_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Valguero_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Valguero_Topographic_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Equine Haven & Sprawling Meadows",
            environmentDescription = "A vast equine-focused paradise featuring sprawling grasslands, ancient Greek ruins, and coastal cliffs.",
            primaryColorHex = 0xFF4E342E, // Steppe Umber
            secondaryColorHex = 0xFF8D6E63,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "shigo_islands",
            displayName = "Shigo Islands",
            shortName = "Shigo",
            era = "ASE & ASA Oceanic Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_Map.jpg",
            localFallbackResId = null,
            mapTheme = "Tropical Archipelagos & Coral Reefs",
            environmentDescription = "A sprawling collection of diverse islands surrounded by expansive marine trenches, shallow atolls, and shipwreck bays.",
            primaryColorHex = 0xFF00695C, // Oceanic Emerald
            secondaryColorHex = 0xFF4DB6AC,
            category = ArkMapCategory.MODDED
        )
    )

    fun getMapById(mapId: String): ArkMapInfo {
        val clean = mapId.lowercase().trim().replace(" ", "_")
        return ALL_MAPS.find { map ->
            val id = map.id.lowercase()
            id == clean ||
            (clean == "aquaria" && id == "aquatica") ||
            (clean == "aquatica" && id == "aquatica") ||
            (clean == "fjordor" && id == "fjordur") ||
            (clean == "fjordur" && id == "fjordur") ||
            (clean == "genesis_part_1" && id == "genesis_1") ||
            (clean == "genesis_1" && id == "genesis_1") ||
            (clean == "genesis_part_2" && id == "genesis_2") ||
            (clean == "genesis_2" && id == "genesis_2") ||
            (clean == "volcano" && id == "the_volcano") ||
            map.displayName.equals(mapId.trim(), ignoreCase = true) ||
            map.displayName.replace(":", "").equals(mapId.trim().replace(":", ""), ignoreCase = true) ||
            map.shortName.equals(mapId.trim(), ignoreCase = true)
        } ?: ALL_MAPS.first()
    }
}
