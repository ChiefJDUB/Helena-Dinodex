package com.example.data

/**
 * Deep-dive Custom & Community Map Data Maps catalog for both
 * ARK: Survival Evolved (ASE) and ARK: Survival Ascended (ASA).
 * Covers all 20 Custom Maps across Resources, Explorer Notes/Caves, Region Biomes,
 * and ASE vs ASA telemetry.
 */
object CustomMapDataCatalog {

    fun getResourcePoints(mapId: String): List<MapResourcePoint> {
        return when (mapId) {
            "thaloria" -> listOf(
                MapResourcePoint("tha_res_1", "Crystal Citadel Iron Seams", "Metal", 31.0f, 45.0f, "Arcane Rich Ore", "Dense pure metal veins flanking enchanted citadel cliffs.", 0xFFC0C0C0, "ASA Only"),
                MapResourcePoint("tha_res_2", "Enchanted Prism Crystal", "Crystal", 38.0f, 54.0f, "Luminescent Clusters", "Glowing magenta & cyan crystals along floating bridges.", 0xFF80DEEA, "ASA Only"),
                MapResourcePoint("tha_res_3", "Roost Caldera Obsidian", "Obsidian", 22.0f, 78.0f, "Draconic Basalt Glass", "Harvest near volcanic dragon roosts.", 0xFF37474F, "ASA Only"),
                MapResourcePoint("tha_res_4", "Fae Brook Beaver Dams", "Beaver Dam", 58.0f, 34.0f, "Highland Wood & Paste", "Abundant Castoroides dams in enchanted glades.", 0xFF8D6E63, "ASA Only"),
                MapResourcePoint("tha_res_5", "Citadel Rift Element", "Element", 25.0f, 74.0f, "Charged Arcane Shards", "Concentrated Element nodes inside floating spire vents.", 0xFF9C27B0, "ASA Only")
            )
            "the_volcano" -> listOf(
                MapResourcePoint("vol_res_1", "Central Caldera Obsidian", "Obsidian", 45.0f, 50.0f, "Extreme Glass Density", "Ringed around molten lava falls inside the massive crater.", 0xFF37474F),
                MapResourcePoint("vol_res_2", "Sulfur Badlands Iron Veins", "Metal", 35.0f, 38.0f, "Primordial Metal", "Abundant iron nodes on cooling basalt ridges.", 0xFFC0C0C0),
                MapResourcePoint("vol_res_3", "Black Beach Oil & Tar", "Oil", 66.0f, 62.0f, "Coastal Tar Seeps", "Easy beach access oil vents.", 0xFF2E3440),
                MapResourcePoint("vol_res_4", "Crystal Geyser Caverns", "Crystal", 52.0f, 30.0f, "Geothermal Crystal", "High-yield crystal nodes along canyon walls.", 0xFF80DEEA)
            )
            "bjarnheim" -> listOf(
                MapResourcePoint("bja_res_1", "Glacial Fjord Crystal", "Crystal", 26.0f, 42.0f, "Blue Ice Spires", "Clear ice crystals atop northern Viking cliffs.", 0xFF80DEEA),
                MapResourcePoint("bja_res_2", "Ironhelm Ridge Metal", "Metal", 48.0f, 56.0f, "Rich Nordic Ore", "Heavy metal seams above pine fjords.", 0xFFC0C0C0),
                MapResourcePoint("bja_res_3", "Hot Spring Basin Beaver Dams", "Beaver Dam", 64.0f, 48.0f, "Thermal River Dams", "Unfrozen geothermal rivers full of Castoroides dams.", 0xFF8D6E63),
                MapResourcePoint("bja_res_4", "Permafrost Shelf Oil", "Oil", 18.0f, 24.0f, "Iceberg Oil Nodes", "Abundant oil deposits on sea ice shelves.", 0xFF2E3440)
            )
            "lost_protocol" -> listOf(
                MapResourcePoint("lp_res_1", "Reactor Core Element Veins", "Element", 52.0f, 48.0f, "Unstable Element Shards", "Charged Tek shards inside collapsed containment bays.", 0xFF00E5FF, "ASA Only"),
                MapResourcePoint("lp_res_2", "Scrapyard Conduit Metal", "Metal", 38.0f, 62.0f, "Salvageable Alloy & Ore", "High-purity metal nodes mixed with derelict satellite ribs.", 0xFFC0C0C0, "ASA Only"),
                MapResourcePoint("lp_res_3", "Cooling Tower Obsidian", "Obsidian", 68.0f, 34.0f, "Slag Obsidian", "Vitrified glass boulders around thermal vents.", 0xFF37474F, "ASA Only"),
                MapResourcePoint("lp_res_4", "Cryo-Lab Crystal Arrays", "Crystal", 28.0f, 40.0f, "Optic Crystal Clusters", "Refined crystal formations inside shattered domes.", 0xFF80DEEA, "ASA Only")
            )
            "tharat_ancient_sands" -> listOf(
                MapResourcePoint("tha_s_1", "Sun Pyramid Ridge Metal", "Metal", 46.0f, 52.0f, "Sandstone Ore", "Rich iron veins carved into desert mesa cliffs.", 0xFFC0C0C0),
                MapResourcePoint("tha_s_2", "Ancient Bitumen Oil Pits", "Oil", 68.0f, 34.0f, "Desert Crude Seeps", "Large black tar lakes supporting oil pumps.", 0xFF2E3440),
                MapResourcePoint("tha_s_3", "Aquifer Cave Silica Pearls", "Silica Pearls", 58.0f, 64.0f, "Subterranean Pearl Beds", "Secret underground oasis caves overflowing with Silica Pearls.", 0xFFE0E0E0),
                MapResourcePoint("tha_s_4", "Canyon Obsidian Outcrops", "Obsidian", 30.0f, 40.0f, "Scorched Obsidian", "Concentrated obsidian boulders beside sunken temple arches.", 0xFF37474F)
            )
            "forglar_part_1", "forglar_part_2", "forglar" -> listOf(
                MapResourcePoint("for_res_1", "Highland Mist Metal Peaks", "Metal", 38.0f, 42.0f, "Pure Fantasy Ore", "Rich iron boulders scattered across floating highlands.", 0xFFC0C0C0),
                MapResourcePoint("for_res_2", "Willow Brook Beaver Dams", "Beaver Dam", 56.0f, 52.0f, "Ancient Wood & Paste", "Dense dams lining Forglar's misty streams.", 0xFF8D6E63),
                MapResourcePoint("for_res_3", "Prismatic Cavern Crystal", "Crystal", 44.0f, 64.0f, "Enchanted Crystal", "Translucent emerald & violet crystals along cliff ledges.", 0xFF80DEEA),
                MapResourcePoint("for_res_4", "Eastern Dragon Crag Obsidian", "Obsidian", 28.0f, 76.0f, "Wyvern Obsidian", "Volcanic black glass around Part 2 dragon spires.", 0xFF37474F),
                MapResourcePoint("for_res_5", "Glimmering Bay Silica Pearls", "Silica Pearls", 74.0f, 66.0f, "Shallow Glow Clams", "Glowing nighttime coral shallows packed with pearls.", 0xFFE0E0E0)
            )
            "atlantis", "aquatica" -> listOf(
                MapResourcePoint("aq_res_1", "Abyssal Trench Black Pearls & Oil", "Oil", 72.0f, 52.0f, "Thermal Vent Oil & Pearls", "Hydrothermal ocean vents bursting with oil and deep sea pearls.", 0xFF2E3440),
                MapResourcePoint("aq_res_2", "Sunken Capitol Silica Pearls", "Silica Pearls", 38.5f, 44.0f, "Dense Reef Clams", "Coral palaces surrounded by countless clam beds.", 0xFFE0E0E0),
                MapResourcePoint("aq_res_3", "Submerged Seamount Metal", "Metal", 50.0f, 30.0f, "Marine Iron Nodes", "Deep-water Dunkleosteus easily harvests underwater metal veins.", 0xFFC0C0C0),
                MapResourcePoint("aq_res_4", "Bio-Dome Crystal Vaults", "Crystal", 26.0f, 64.0f, "Quartz Spires", "Pressurized cavern pockets packed with clear crystal.", 0xFF80DEEA),
                MapResourcePoint("aq_res_5", "Marianas Abyss Element Vents", "Element", 80.0f, 50.0f, "Subsea Element Nodes", "Deepest trench vents guarded by Abyssal Leviathans.", 0xFF9C27B0)
            )
            "svartalfheim" -> listOf(
                MapResourcePoint("sva_res_1", "Dwarven Forge Gold & Metal", "Metal", 50.0f, 45.0f, "Colossal Dwarven Mines", "Massive underground ore chambers built for ground caravan transport.", 0xFFC0C0C0),
                MapResourcePoint("sva_res_2", "Nidavellir Crystal Quarries", "Crystal", 35.0f, 60.0f, "Cavern Crystal Veins", "Mine crystal along subterranean rail tunnels.", 0xFF80DEEA),
                MapResourcePoint("sva_res_3", "Blackrock Quarry Obsidian", "Obsidian", 65.0f, 35.0f, "Smelting Glass", "Dense volcanic obsidian near the Dwarven foundries.", 0xFF37474F),
                MapResourcePoint("sva_res_4", "Pine Fjord Beaver Dams", "Beaver Dam", 68.0f, 40.0f, "Nordic Stream Dams", "Castoroides line the fast-flowing mountain rivers.", 0xFF8D6E63)
            )
            "islands_of_epoch", "emerald_isles", "shigo_islands" -> listOf(
                MapResourcePoint("isl_c_1", "Central Atoll Metal Cliffs", "Metal", 42.0f, 46.0f, "Archipelago Iron", "Exposed sea cliffs packed with clean iron deposits.", 0xFFC0C0C0),
                MapResourcePoint("isl_c_2", "Lagoon Coral Silica Pearls", "Silica Pearls", 68.0f, 34.0f, "Shallow Lagoon Clams", "Turquoise lagoons brimming with easy starter pearls.", 0xFFE0E0E0),
                MapResourcePoint("isl_c_3", "Volcanic Peak Obsidian", "Obsidian", 26.0f, 64.0f, "Caldera Black Glass", "Concentrated obsidian at the northern volcanic island.", 0xFF37474F),
                MapResourcePoint("isl_c_4", "Deep Trench Oil Seep", "Oil", 74.0f, 70.0f, "Pelagic Oil Shelf", "Subsea oil veins between main island shipping channels.", 0xFF2E3440)
            )
            "asarik_asain_lands", "vintal", "amissa", "althemia", "caballus" -> listOf(
                MapResourcePoint("cont_res_1", "Alpine Pagoda & Citadel Metal", "Metal", 40.0f, 52.0f, "Highland Iron Seams", "Pure metal clusters running along alpine passes & mountain peaks.", 0xFFC0C0C0),
                MapResourcePoint("cont_res_2", "Crystal Waterfall Caverns", "Crystal", 32.0f, 64.0f, "Prism Cave Veins", "Rich crystal shelves inside mountain waterfall chambers.", 0xFF80DEEA),
                MapResourcePoint("cont_res_3", "Valley River Beaver Dams", "Beaver Dam", 62.0f, 46.0f, "Lush River Dams", "Abundant cementing paste & rare flowers along valley rivers.", 0xFF8D6E63),
                MapResourcePoint("cont_res_4", "Northern Ridge Obsidian", "Obsidian", 24.0f, 36.0f, "Volcanic Ridge Glass", "Dense obsidian deposits flanking upper highland craters.", 0xFF37474F)
            )
            "ark_ice_age" -> listOf(
                MapResourcePoint("ice_res_1", "Glacier Wall Crystal Spires", "Crystal", 34.0f, 46.0f, "Permafrost Crystal", "Vast ice formations yielding abundant crystal & polymer.", 0xFF80DEEA),
                MapResourcePoint("ice_res_2", "Sub-Zero Tundra Oil", "Oil", 68.0f, 52.0f, "Frozen Oil Wells", "Dark crude frozen into exposed permafrost shelves.", 0xFF2E3440),
                MapResourcePoint("ice_res_3", "Tundra Crag Metal Veins", "Metal", 48.0f, 32.0f, "Exposed Iron Ore", "Dark iron rocks visible against white snowfields.", 0xFFC0C0C0),
                MapResourcePoint("ice_res_4", "Hot Spring Basin Obsidian", "Obsidian", 76.0f, 66.0f, "Volcanic Obsidian", "Steam fissures thaw black volcanic rock beneath snow.", 0xFF37474F)
            )
            else -> listOf(
                MapResourcePoint("gen_res_1", "Central Mountain Metal", "Metal", 50.0f, 50.0f, "High-Purity Ore", "Found on rugged mountain peaks across this map.", 0xFFC0C0C0),
                MapResourcePoint("gen_res_2", "Caldera Obsidian", "Obsidian", 45.0f, 35.0f, "Dark Volcanic Glass", "Essential for polymers and high-grade armor.", 0xFF37474F),
                MapResourcePoint("gen_res_3", "Glacier Crystal Spires", "Crystal", 25.0f, 65.0f, "Pure Clear Crystal", "Crucial for scopes, explosives, and greenhouse walls.", 0xFF80DEEA),
                MapResourcePoint("gen_res_4", "River Basin Beaver Dams", "Beaver Dam", 65.0f, 40.0f, "Organic Paste Cache", "Dams built by wild Castoroides along freshwater streams.", 0xFF8D6E63)
            )
        }
    }

    fun getExplorerPoints(mapId: String): List<MapExplorerPoint> {
        return when (mapId) {
            "thaloria" -> listOf(
                MapExplorerPoint("tha_exp_1", "Thaloria Arcane Obelisk", "Obelisk", 31.0f, 45.0f, null, "Dragon / Griffin", "Central crystal obelisk hovering over the Citadel Valleys.", "ASA Only"),
                MapExplorerPoint("tha_exp_2", "Vault of the Fae Queen", "Artifact Cave", 58.5f, 32.0f, "Artifact of the Mystics", "Baryonyx / Pygmy Dragon", "Glowing botanical cavern tucked beneath ancient sequoia roots.", "ASA Only")
            )
            "svartalfheim" -> listOf(
                MapExplorerPoint("sva_exp_1", "Great Dwarven Forge Hall", "Artifact Cave", 50.0f, 45.0f, "Artifact of the Smith", "Baryonyx / Thylacoleo", "Vast subterranean dwarven fortress guarding the golden smithy artifact."),
                MapExplorerPoint("sva_exp_2", "No-Flyer Runic Terminal", "Obelisk", 32.0f, 62.0f, null, "Rex / Andrewsarchus", "Dwarven stone tribute altar accessible strictly by land mount caravan.")
            )
            "atlantis", "aquatica" -> listOf(
                MapExplorerPoint("aq_exp_1", "Poseidon's Sunken Temple", "Artifact Cave", 48.0f, 26.5f, "Artifact of the Abyss", "Abyssal Leviathan / Basilosaurus", "Pressurized sea temple buried inside bioluminescent kelp canyons."),
                MapExplorerPoint("aq_exp_2", "Atlantis Bio-Dome Obelisk", "Obelisk", 38.5f, 44.0f, null, "Hydrodrake / Shastasaurus", "Submerged oxygen dome housing the underwater boss tribute terminal.")
            )
            "forglar_part_1", "forglar_part_2", "forglar" -> listOf(
                MapExplorerPoint("for_exp_1", "Elderwood Sanctuary Cave", "Artifact Cave", 54.0f, 50.0f, "Artifact of the Glade", "Baryonyx / Deinonychus", "Luminous forest cavern threaded with crystal roots and glowing fungi."),
                MapExplorerPoint("for_exp_2", "Dragon Roost Obelisk", "Obelisk", 26.0f, 74.0f, null, "Griffin / Wyvern", "High-altitude peak shrine overlooking Forglar's dual valleys.")
            )
            "the_volcano" -> listOf(
                MapExplorerPoint("volc_exp_1", "Caldera Lava Tunnel", "Artifact Cave", 46.0f, 52.0f, "Artifact of the Caldera", "Rex / Shadowmane", "Scorching basalt labyrinth winding underneath the active volcano core."),
                MapExplorerPoint("volc_exp_2", "Obsidian Rim Obelisk", "Obelisk", 64.0f, 58.0f, null, "Argentavis", "Coastal tribute shrine situated safely away from active lava streams.")
            )
            else -> listOf(
                MapExplorerPoint("cust_exp_1", "Surveyor's Realm Log #1", "Helena Note", 48.0f, 46.0f, null, "Allosaurus / Argentavis", "Expedition Notes: 'Distinct ecological patterns recorded across this custom Ark expansion.'"),
                MapExplorerPoint("cust_exp_2", "Ancestral Relic Cavern", "Artifact Cave", 36.0f, 62.0f, "Artifact of the Massive", "Baryonyx / Thylacoleo", "Deep cavern labyrinth housing boss tribute relics."),
                MapExplorerPoint("cust_exp_3", "Central Realm Obelisk", "Obelisk", 62.0f, 38.0f, null, "Rex / Argentavis", "Monumental tribute terminal for boss summoning and survivor transfers.")
            )
        }
    }

    fun getRegionZones(mapId: String): List<MapRegionZone> {
        return when (mapId) {
            "thaloria" -> listOf(
                MapRegionZone("thal_reg_1", "Enchanted Fae Glade", 45.0f, 50.0f, "18°C - 24°C", "Safe / Serene", "Luminescent Flora & Fairy Brooks", "Glowing magical woodland inhabited by peaceful fantasy creatures.", 0xFF9C27B0, "ASA Only"),
                MapRegionZone("thal_reg_2", "Crystal Citadel Summit", 28.0f, 65.0f, "-5°C - 10°C", "High Danger", "Ancient Marble Ruins & Crystal Spikes", "Ancient arcane fortress with rich metal yields and soaring flyers.", 0xFF00E676, "ASA Only")
            )
            "svartalfheim" -> listOf(
                MapRegionZone("sva_reg_1", "Dwarven Forge Basin", 50.0f, 45.0f, "20°C - 35°C", "Moderate Threat", "Subterranean Mines & Stone Fortresses", "No-fly realm with extensive gold, silver, and dwarven ore deposits.", 0xFFFFB300),
                MapRegionZone("sva_reg_2", "Nordic Highlands", 30.0f, 60.0f, "5°C - 15°C", "High Threat", "Alpine Crags & Pine Valleys", "Rugged mountain crags populated by fearsome Norse predators.", 0xFF455A64)
            )
            "atlantis", "aquatica" -> listOf(
                MapRegionZone("aq_reg_1", "Submerged Sea Dome Alpha", 38.5f, 44.0f, "20°C - 24°C", "Safe Oxygen Hub", "Pressurized Glass Enclave", "Breathable dome sanctuary for terrestrial breeding and crafting.", 0xFF00E5FF),
                MapRegionZone("aq_reg_2", "Abyssal Trench (800m+)", 72.0f, 52.0f, "2°C - 6°C", "Crushing Pressure", "Bottomless Marine Abyss", "Patrolled by Abyssal Leviathans, Mosasaurs & Giant Isopods.", 0xFF006064)
            )
            "the_volcano" -> listOf(
                MapRegionZone("volc_reg_1", "Central Magma Caldera", 45.0f, 50.0f, "42°C - 62°C", "Lethal Heat", "Active Lava Rivers", "Boiling magma fields rich in obsidian, metal, and fiery predators.", 0xFFD84315),
                MapRegionZone("volc_reg_2", "Black Glass Perimeter Coast", 65.0f, 60.0f, "22°C - 28°C", "Moderate", "Obsidian Beaches & Jungle", "Coastal plains offering freshwater access and starter resources.", 0xFF4CAF50)
            )
            "bjarnheim", "ark_ice_age" -> listOf(
                MapRegionZone("ice_reg_1", "Permafrost Tundra & Glaciers", 28.0f, 44.0f, "-28°C - -5°C", "Extreme Cold", "Glacial Ice Sheets", "Blizzard expanse populated by Mammoths, Woolly Rhinos, and Direwolves.", 0xFF80DEEA),
                MapRegionZone("ice_reg_2", "Geothermal Pine Valleys", 62.0f, 48.0f, "8°C - 16°C", "Moderate Threat", "Heated Fjord Springs", "Warm steam pools offering safe shelter amid frozen mountains.", 0xFF1976D2)
            )
            "tharat_ancient_sands" -> listOf(
                MapRegionZone("tha_s_reg_1", "Sunken Pyramid Dunes", 44.0f, 50.0f, "36°C - 52°C", "Extreme Heat", "Golden Sand Sea", "Towering ancient ruins flanked by blinding sandstorms & oil pits.", 0xFFE65100),
                MapRegionZone("tha_s_reg_2", "Subterranean Aquifer Palms", 64.0f, 56.0f, "20°C - 26°C", "Safe Haven", "Underground Oasis", "Cool shaded oasis caverns rich in water and silica pearls.", 0xFF4CAF50)
            )
            else -> listOf(
                MapRegionZone("gen_reg_1", "Central Basin & Riverlands", 50.0f, 50.0f, "18°C - 24°C", "Moderate", "Valley Basins & Riverbanks", "Temperate valley with abundant freshwater, timber, and herbivores.", 0xFF4CAF50),
                MapRegionZone("gen_reg_2", "High Alpine Crags", 30.0f, 40.0f, "5°C - 12°C", "High Threat", "Alpine Peaks & Mineral Veins", "Dangerous ridges with metal, crystal, and apex carnivores.", 0xFF78909C)
            )
        }
    }

    fun getTelemetry(mapId: String): ArkMapTelemetry {
        val display = ArkMapRegistry.getMapById(mapId).displayName
        return when (mapId) {
            "thaloria" -> ArkMapTelemetry("thaloria", "95 km²", "Community Modded", "ASA Custom Fantasy Realm", 18, 4, 3, "Thalorian Guardian Arena", "Crystal citadels, fairy glens, and wyvern peak roosts built for UE5 lighting.")
            "the_volcano" -> ArkMapTelemetry("the_volcano", "64 km²", "Classic ASE Custom Map", "ASA Ported Expansion", 12, 3, 3, "Volcano Triad Terminal", "Active central volcano with rich black beaches & island waterways.")
            "svartalfheim" -> ArkMapTelemetry("svartalfheim", "72 km²", "ASE Modded Realm", "ASA Official Partner Mod", 24, 5, 3, "Dwarven Forge Sovereign", "Signature no-flyer progression map featuring massive dwarven gold vaults & railways.")
            "atlantis", "aquatica" -> ArkMapTelemetry("aquatica", "110 km²", "Submerged Custom", "ASA Oceanic Deep Realm", 16, 4, 3, "Abyssal Leviathan Sanctum", "Submerged oxygen domes connected by bioluminescent abyssal trenches.")
            "forglar_part_1", "forglar_part_2", "forglar" -> ArkMapTelemetry(mapId, "120 km²", "ASE Fantasy Origin", "ASA Forglar Expansion", 22, 4, 3, "Forglar Mythic Council", "Split high-fantasy realm combining western elven glens with eastern dragon spires.")
            "bjarnheim", "ark_ice_age" -> ArkMapTelemetry(mapId, "85 km²", "ASE Survival Mod", "ASA Custom Cold Realm", 14, 3, 3, "Frost Giant Shrine", "Extreme permafrost map demanding Fur insulation and geothermal base planning.")
            else -> ArkMapTelemetry(mapId, "80 km²", "Community Modded (ASE)", "ASA Custom Map", 10, 3, 3, "$display Arena Boss", "Supports full Creature, Resource, Explorer, Region, and ${display}_WP Waypoint cartography.")
        }
    }
}
