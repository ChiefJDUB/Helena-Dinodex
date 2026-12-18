package com.example.data

import com.example.R

/**
 * Official and expansion map catalog across Ark: Survival Ascended (ASA)
 * and Ark: Survival Evolved (ASE), including DLC and community expansions.
 * Stores direct high-resolution map URLs for both ASA and ASE releases,
 * as well as the associated (Name)_WP in-game waypoint and terrain textures.
 */
enum class ArkMapCategory(val label: String) {
    ALL("All Maps"),
    OFFICIAL("Official ASA Maps"),
    MODDED("Custom Maps")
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
    val wpMapUrl: String = "",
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

    /**
     * Returns the official associated in-game (Name)_WP waypoint / navigation map URL.
     */
    fun getWaypointMapUrl(): String {
        return if (wpMapUrl.isNotBlank()) wpMapUrl else aseMapUrl
    }
}

object ArkMapRegistry {

    // ==========================================
    // 1. ALL CANONICAL ASA & OFFICIAL EXPANSION MAPS (15)
    // ==========================================
    val ASA_OFFICIAL_MAPS: List<ArkMapInfo> = listOf(
        ArkMapInfo(
            id = "the_island",
            displayName = "The Island",
            shortName = "Island",
            era = "ASA Core",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/The_Island_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/The_Island_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/The_Island_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/The_Island_WP.png",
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
            era = "ASA Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_WP.png",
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
            era = "ASA Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/The_Center_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/The_Center_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/The_Center_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/The_Center_WP.png",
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
            era = "ASA Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Aberration_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Aberration_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Aberration_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Aberration_WP.png",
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
            era = "ASA Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Extinction_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Extinction_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Extinction_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Extinction_WP.png",
            localFallbackResId = null,
            mapTheme = "Ruined Earth & Elemental Sanctuaries",
            environmentDescription = "The ravaged surface of Earth overrun by Corrupted Element. Features the derelict high-tech Sanctuary City, the Snow and Desert Proto-ARMs, and the Crater Forest.",
            primaryColorHex = 0xFFC2185B, // Corrupted Magenta / Tech
            secondaryColorHex = 0xFFF06292,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "genesis_1",
            displayName = "Genesis 1",
            shortName = "Gen 1",
            era = "ASA Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Genesis_Part_1_Map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Genesis_Part_1_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Genesis_Part_1_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Genesis_Part_1_WP.png",
            localFallbackResId = null,
            mapTheme = "Five-Biome Simulation Matrix",
            environmentDescription = "A virtual reality testbed with five disconnected extreme simulations: Bog, Arctic, Ocean, Volcanic, and the low-gravity Lunar biome.",
            primaryColorHex = 0xFF00ACC1, // Simulation Cyan
            secondaryColorHex = 0xFF80DEEA,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "genesis_2",
            displayName = "Genesis 2",
            shortName = "Gen 2",
            era = "ASA Upcoming (ASE Map Active)",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Genesis_Part_2_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Genesis_Part_2_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Genesis_Part_2_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Genesis_Part_2_WP.png",
            localFallbackResId = null,
            mapTheme = "Colony Starship Eden & Rockwell Flesh",
            environmentDescription = "A gigantic colony starship. (When officially added to ASA the ASA map will be added; currently using high-res ASE map).",
            primaryColorHex = 0xFFE53935, // Rockwell Crimson
            secondaryColorHex = 0xFFEF9A9A,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "lost_colony",
            displayName = "Lost Colony",
            shortName = "Lost Colony",
            era = "ASA Official DLC Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Extinction_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Extinction_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Extinction_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Lost_Colony_WP.png",
            localFallbackResId = null,
            mapTheme = "Derelict Orbital Colony & Terraformed Biospheres",
            environmentDescription = "An abandoned orbital colony facility with overgrown terraforming domes, derelict sci-fi labs, radiation zones, and corrupted cybernetic wildlife.",
            primaryColorHex = 0xFF00E5FF, // Sci-Fi Cyan
            secondaryColorHex = 0xFF546E7A,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "ragnarok",
            displayName = "Ragnarok",
            shortName = "Ragnarok",
            era = "ASA Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Ragnarok_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Ragnarok_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Ragnarok_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Ragnarok_WP.png",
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
            era = "ASA Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Valguero_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Valguero_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Valguero_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Valguero_WP.png",
            localFallbackResId = null,
            mapTheme = "White Cliffs & Emerald Redwood Valleys",
            environmentDescription = "Majestic white chalk spires, lush central lakes, a sprawling underground abyss trench, and snow-capped mountain ranges.",
            primaryColorHex = 0xFF455A64, // Slate Chalk
            secondaryColorHex = 0xFF90A4AE,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "astraeos",
            displayName = "Astraeos",
            shortName = "Astraeos",
            era = "ASA Official DLC Expansion",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Astraeos_Map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Astraeos_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Astraeos_Map_ASA.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Astraeos_WP.png",
            localFallbackResId = null,
            mapTheme = "Greco-Roman Mythic Realm",
            environmentDescription = "A monumental Mediterranean official Ark expansion featuring Mount Olympus, Aegean archipelagos, marble ruins, and mythological titans.",
            primaryColorHex = 0xFF3F51B5, // Mythic Royal Blue
            secondaryColorHex = 0xFF7986CB,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "crystal_isles",
            displayName = "Crystal Isles",
            shortName = "Crystal Isles",
            era = "ASA Upcoming (ASE Map Active)",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_WP.png",
            localFallbackResId = null,
            mapTheme = "Eldritch Crystal Archipelago",
            environmentDescription = "A wonderland of floating crystal islands and elder groves. (When officially added to ASA the ASA map will be added; for now using Crystal Isles Map from ASE).",
            primaryColorHex = 0xFF8E24AA, // Crystal Amethyst
            secondaryColorHex = 0xFFCE93D8,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "fjordur",
            displayName = "Fjordor",
            shortName = "Fjordor",
            era = "ASA Realm (ASE Map Active)",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Fjordur_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Fjordur_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Fjordur_WP.png",
            localFallbackResId = null,
            mapTheme = "Norse Realms & Mythological Portals",
            environmentDescription = "A cold Nordic archipelago and portal gates to three mystical mythical realms. (For now using Fjordur Map from ASE).",
            primaryColorHex = 0xFF1976D2, // Norse Frost Blue
            secondaryColorHex = 0xFF90CAF9,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "lost_island",
            displayName = "Lost Island",
            shortName = "Lost Island",
            era = "ASA Realm (ASE Map Active)",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Lost_Island_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Lost_Island_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Lost_Island_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Lost_Island_WP.png",
            localFallbackResId = null,
            mapTheme = "Volcanic Jungle & Temple Ruins",
            environmentDescription = "A sprawling 150-sq-km wilderness of volcanic peaks and ancient temples. (For now using Lost Island Map from ASE).",
            primaryColorHex = 0xFF00796B, // Tropical Teal
            secondaryColorHex = 0xFF80CBC4,
            category = ArkMapCategory.OFFICIAL
        ),
        ArkMapInfo(
            id = "dragontopia",
            displayName = "Dragontopia",
            shortName = "Dragontopia",
            era = "ASA Official Skyworld DLC (Dragontopia_WP • v102.5)",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Dragontopia_map.png",
            aseMapUrl = "https://ark.wiki.gg/images/Dragontopia_map.png",
            topographicMapUrl = "https://ark.wiki.gg/images/Dragontopia_map.png",
            wpMapUrl = "https://ark.wiki.gg/images/Dragontopia_WP.png",
            localFallbackResId = null,
            mapTheme = "Skyworld, 6x Alchemy Crystals, Watchtowers & Sanctum",
            environmentDescription = "Official ASA ~53.7 km skyworld expansion (Dragontopia_WP, updated Patch v102.5) with 5 core biomes mapped across real sky-quadrants (Scarlet Frostlands NW, Stormspire Crags NE, Elemental Sanctum Center, Elder Tree Wilds SW, Ashbloom Peaks SE) plus drifting Golden Isles (2x spawns & Gold yields). Features Watchtower & Outpost Mission Maps, cyan wind currents, Crystal Cacti Sap, Elder Tree Rockarrots, Ashbloom Magmasaur egg nests, Sloop/Brigantine airships, free Dragon Sprint, 1 SP Dive, 5 SP Qilin flight, and Drathorak Altar.",
            primaryColorHex = 0xFFFF6F00, // Dragon Fire Amber
            secondaryColorHex = 0xFFFFB300,
            category = ArkMapCategory.OFFICIAL
        )
    )

    // ==========================================
    // 2. CUSTOM & COMMUNITY EXPANSION MAPS (20 CUSTOM MAPS)
    // ==========================================
    val CUSTOM_MAPS: List<ArkMapInfo> = listOf(
        ArkMapInfo(
            id = "thaloria",
            displayName = "Thaloria",
            shortName = "Thaloria",
            era = "ASA Custom Fantasy Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Thaloria_WP.png",
            localFallbackResId = null,
            mapTheme = "Mystic High-Fantasy & Crystal Citadels",
            environmentDescription = "A lush, enchanted high-fantasy realm of glowing fairy glens, crystalline mountain citadels, ancient ruins, and mythical dragon roosts.",
            primaryColorHex = 0xFF8E24AA, // Mystic Amethyst
            secondaryColorHex = 0xFF00E676,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "the_volcano",
            displayName = "The Volcano",
            shortName = "The Volcano",
            era = "ASA Custom Primordial Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Volcano_Topographic_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Volcano_Topographic_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Volcano_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Volcano_WP.png",
            localFallbackResId = null,
            mapTheme = "Primordial Caldera & Elemental Islands",
            environmentDescription = "An explosive volcanic realm characterized by glowing magma rivers, dense jungle perimeters, and mineral-rich craters.",
            primaryColorHex = 0xFFD84315, // Magma Orange
            secondaryColorHex = 0xFFFF7043,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "bjarnheim",
            displayName = "Bjarnheim",
            shortName = "Bjarnheim",
            era = "ASA Custom Norse Wilderness",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Fjordur_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Fjordur_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Bjarnheim_WP.png",
            localFallbackResId = null,
            mapTheme = "Sub-Arctic Fjords & Viking Glaciers",
            environmentDescription = "A rugged Nordic survival expanse featuring towering fjord cliffs, geothermal hot springs, pine forests, and frozen glacial peaks.",
            primaryColorHex = 0xFF283593, // Deep Navy
            secondaryColorHex = 0xFF5C6BC0,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "lost_protocol",
            displayName = "Lost Protocol",
            shortName = "Lost Protocol",
            era = "ASA Custom Sci-Fi Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Extinction_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Extinction_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Extinction_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Lost_Protocol_WP.png",
            localFallbackResId = null,
            mapTheme = "Derelict Facilities & Corrupted Labs",
            environmentDescription = "A high-tech post-apocalyptic facility overrun by cybernetic flora and corrupted experimental fauna.",
            primaryColorHex = 0xFF00B4D8, // Tek Cyan
            secondaryColorHex = 0xFF90E0EF,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "tharat_ancient_sands",
            displayName = "Tharat Ancient Sands",
            shortName = "Tharat",
            era = "ASA Custom Desert Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Scorched_Earth_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Tharat_WP.png",
            localFallbackResId = null,
            mapTheme = "Ancient Dunes & Sunken Pyramids",
            environmentDescription = "An expansive desert map boasting sunken desert palaces, subterranean water aquifers, and scorching sand dunes.",
            primaryColorHex = 0xFFE65100, // Desert Orange
            secondaryColorHex = 0xFFFFB74D,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "forglar_part_1",
            displayName = "Forglar part 1",
            shortName = "Forglar 1",
            era = "ASA Custom Fantasy Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Forglar_WP.png",
            localFallbackResId = null,
            mapTheme = "Western Enchanted Glens & Crystal Springs",
            environmentDescription = "Part 1 of the renowned Forglar map: lush western elven valleys, glowing willow groves, and misty rivers.",
            primaryColorHex = 0xFF4A148C, // Enchanted Purple
            secondaryColorHex = 0xFFBA68C8,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "forglar_part_2",
            displayName = "Forglar Part 2",
            shortName = "Forglar 2",
            era = "ASA Custom Fantasy Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Forglar_WP.png",
            localFallbackResId = null,
            mapTheme = "Eastern Dragon Roosts & Celestial Peaks",
            environmentDescription = "Part 2 of the Forglar expanse: soaring mountain citadels, floating island peaks, and primordial caverns.",
            primaryColorHex = 0xFF6A1B9A, // Royal Violet
            secondaryColorHex = 0xFFCE93D8,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "atlantis",
            displayName = "Atlantis",
            shortName = "Atlantis",
            era = "ASA Custom Aquatic Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/The_Center_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/The_Center_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/The_Center_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Atlantis_WP.png",
            localFallbackResId = null,
            mapTheme = "Sunken Ocean Metropolis & Abyssal Trenches",
            environmentDescription = "A legendary sunken ocean realm featuring submerged oxygen domes, bioluminescent coral reefs, and colossal deep-sea predators.",
            primaryColorHex = 0xFF006064, // Abyssal Cyan
            secondaryColorHex = 0xFF00E5FF,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "svartalfheim",
            displayName = "Svartalfheim",
            shortName = "Svartalfheim",
            era = "ASA Custom Dwarven Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Fjordur_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Svartalfheim_WP.png",
            localFallbackResId = null,
            mapTheme = "Dwarven Mines & Gold Caverns",
            environmentDescription = "A no-flyer custom dwarven experience with extensive subterranean dwarven fortresses, gold mines, and legendary smithies.",
            primaryColorHex = 0xFFB78103, // Dwarven Gold
            secondaryColorHex = 0xFFFFD54F,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "islands_of_epoch",
            displayName = "Islands Of Epoch",
            shortName = "Epoch",
            era = "ASA Custom Prehistoric Archipelago",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/The_Island_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/The_Island_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/The_Island_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Epoch_WP.png",
            localFallbackResId = null,
            mapTheme = "Temporal Archipelagos & Age-Old Biomes",
            environmentDescription = "A breathtaking archipelago where different prehistoric geological eras converge across islands.",
            primaryColorHex = 0xFF33691E, // Epoch Green
            secondaryColorHex = 0xFF8BC34A,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "emerald_isles",
            displayName = "Emerald Isles",
            shortName = "Emerald Isles",
            era = "ASA Custom Tropical Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Emerald_Isles_WP.png",
            localFallbackResId = null,
            mapTheme = "Tropical Volcanic Chain & Emerald Lagoons",
            environmentDescription = "A lush chain of tropical islands surrounded by shimmering turquoise waters, dense rainforests, and sea caves.",
            primaryColorHex = 0xFF00796B, // Emerald Teal
            secondaryColorHex = 0xFF48CAE4,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "asarik_asain_lands",
            displayName = "Asarik - Asain Lands",
            shortName = "Asarik",
            era = "ASA Custom Asian Wilderness",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Valguero_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Valguero_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Valguero_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Asarik_WP.png",
            localFallbackResId = null,
            mapTheme = "Eastern Pagodas, Bamboo & Cherry Groves",
            environmentDescription = "An Asian-inspired paradise featuring bamboo groves, misty mountain passes, traditional pagodas, and lotus rivers.",
            primaryColorHex = 0xFFAD1457, // Cherry Blossom Red
            secondaryColorHex = 0xFFF06292,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "vintal",
            displayName = "Vintal",
            shortName = "Vintal",
            era = "ASA Custom Continental Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Ragnarok_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Ragnarok_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Ragnarok_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Vintal_WP.png",
            localFallbackResId = null,
            mapTheme = "Alpine Continental Valleys & Fjord Rivers",
            environmentDescription = "A massive continental continent featuring dramatic alpine valleys, sprawling pine taiga, and navigable river canyons.",
            primaryColorHex = 0xFF1565C0, // Alpine Blue
            secondaryColorHex = 0xFF64B5F6,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "ark_ice_age",
            displayName = "ARK Ice Age",
            shortName = "Ice Age",
            era = "ASA Custom Glacial Wilderness",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Fjordur_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Fjordur_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Ice_Age_WP.png",
            localFallbackResId = null,
            mapTheme = "Permafrost Tundras & Glacial Caverns",
            environmentDescription = "An unforgiving sub-zero map where glacial sheets and frozen oceans dominate, home to woolly mammoths and saber predators.",
            primaryColorHex = 0xFF0097A7, // Ice Cyan
            secondaryColorHex = 0xFF80DEEA,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "amissa",
            displayName = "Amissa",
            shortName = "Amissa",
            era = "ASA Custom High-Fantasy Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Crystal_Isles_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Amissa_WP.png",
            localFallbackResId = null,
            mapTheme = "Floating Spires & Elder Woodland",
            environmentDescription = "A magnificent floating continent filled with ancient stone archways, crystalline waterfalls, and enchanted meadows.",
            primaryColorHex = 0xFF7B1FA2, // Fantasy Violet
            secondaryColorHex = 0xFFE1BEE7,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "althemia",
            displayName = "Althemia",
            shortName = "Althemia",
            era = "ASA Custom Diverse Expanse",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Althemia_WP.png",
            localFallbackResId = null,
            mapTheme = "Grand Diverse Continents & Bioluminescent Caves",
            environmentDescription = "A sprawling fantasy realm with golden sunlit savannahs, dense temperate redwood groves, and glowing underground caverns.",
            primaryColorHex = 0xFF2E7D32, // Continental Forest Green
            secondaryColorHex = 0xFFA5D6A7,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "aquatica",
            displayName = "Aquatica",
            shortName = "Aquatica",
            era = "ASA Custom Oceanic Deep Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/The_Center_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/The_Center_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/The_Center_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Aquatica_WP.png",
            localFallbackResId = null,
            mapTheme = "Sunken Abyssal Trenches & Submerged Sea Domes",
            environmentDescription = "A revolutionary underwater Ark dominated by abyssal oceanic trenches, submerged oxygen domes, and colossal sea leviathans.",
            primaryColorHex = 0xFF006064,
            secondaryColorHex = 0xFF00B0FF,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "forglar",
            displayName = "Forglar",
            shortName = "Forglar",
            era = "ASA Custom Fantasy Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Forglar_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Forglar_WP.png",
            localFallbackResId = null,
            mapTheme = "Enchanted Fantasy Highlands & Mist",
            environmentDescription = "A high-fantasy landscape with enchanted crystal woods, floating ruins, sprawling mist valleys, and primordial caverns.",
            primaryColorHex = 0xFF6A1B9A,
            secondaryColorHex = 0xFFAB47BC,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "caballus",
            displayName = "Caballus",
            shortName = "Caballus",
            era = "ASA Custom Steppes",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Valguero_map_ASA.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Valguero_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Valguero_Topographic_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Caballus_WP.png",
            localFallbackResId = null,
            mapTheme = "Equine Haven & Sprawling Meadows",
            environmentDescription = "A vast equine-focused paradise featuring sprawling grasslands, ancient Greek ruins, and coastal cliffs.",
            primaryColorHex = 0xFF4E342E,
            secondaryColorHex = 0xFF8D6E63,
            category = ArkMapCategory.MODDED
        ),
        ArkMapInfo(
            id = "shigo_islands",
            displayName = "Shigo Islands",
            shortName = "Shigo",
            era = "ASA Custom Oceanic Realm",
            isAsaReleased = true,
            hasAsaVersion = true,
            asaMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_Map.jpg",
            aseMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_Map.jpg",
            topographicMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_Map.jpg",
            wpMapUrl = "https://ark.wiki.gg/images/Shigo_Islands_WP.png",
            localFallbackResId = null,
            mapTheme = "Tropical Archipelagos & Coral Reefs",
            environmentDescription = "A sprawling collection of diverse islands surrounded by marine trenches, shallow atolls, and shipwreck bays.",
            primaryColorHex = 0xFF00695C,
            secondaryColorHex = 0xFF4DB6AC,
            category = ArkMapCategory.MODDED
        )
    )

    val ALL_MAPS: List<ArkMapInfo> = ASA_OFFICIAL_MAPS + CUSTOM_MAPS

    fun getAllAsaOfficialMaps(): List<ArkMapInfo> = ASA_OFFICIAL_MAPS
    fun getAllCustomMaps(): List<ArkMapInfo> = CUSTOM_MAPS

    fun getMapById(mapId: String): ArkMapInfo {
        val clean = mapId.lowercase().trim().replace(" ", "_")
        return ALL_MAPS.find { map ->
            val id = map.id.lowercase()
            id == clean ||
            (clean == "dragontopia" && id == "dragontopia") ||
            (clean == "aquaria" && id == "aquatica") ||
            (clean == "aquatica" && id == "aquatica") ||
            (clean == "fjordor" && id == "fjordur") ||
            (clean == "fjordur" && id == "fjordur") ||
            (clean == "genesis_part_1" && id == "genesis_1") ||
            (clean == "genesis_1" && id == "genesis_1") ||
            (clean == "genesis_part_2" && id == "genesis_2") ||
            (clean == "genesis_2" && id == "genesis_2") ||
            (clean == "volcano" && id == "the_volcano") ||
            (clean == "the_volcano" && id == "the_volcano") ||
            (clean == "forglar" && (id == "forglar" || id == "forglar_part_1")) ||
            (clean == "forglar_1" && id == "forglar_part_1") ||
            (clean == "forglar_part_1" && id == "forglar_part_1") ||
            (clean == "forglar_2" && id == "forglar_part_2") ||
            (clean == "forglar_part_2" && id == "forglar_part_2") ||
            (clean == "asarik" && id == "asarik_asain_lands") ||
            (clean == "asarik_asain_lands" && id == "asarik_asain_lands") ||
            (clean == "ice_age" && id == "ark_ice_age") ||
            (clean == "ark_ice_age" && id == "ark_ice_age") ||
            (clean == "epoch" && id == "islands_of_epoch") ||
            (clean == "islands_of_epoch" && id == "islands_of_epoch") ||
            (clean == "tharat" && id == "tharat_ancient_sands") ||
            (clean == "tharat_ancient_sands" && id == "tharat_ancient_sands") ||
            map.displayName.equals(mapId.trim(), ignoreCase = true) ||
            map.displayName.replace(":", "").equals(mapId.trim().replace(":", ""), ignoreCase = true) ||
            map.displayName.replace(" - ", " ").equals(mapId.trim().replace(" - ", " "), ignoreCase = true) ||
            map.shortName.equals(mapId.trim(), ignoreCase = true)
        } ?: ALL_MAPS.first()
    }
}
