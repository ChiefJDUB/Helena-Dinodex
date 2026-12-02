package com.example.data

/**
 * Data map layers corresponding to the official Ark Wiki Data Maps catalog
 * (https://ark.wiki.gg/wiki/Data_maps):
 * - Creature Spawn Maps (dino habitats, nests, rarity, telemetry)
 * - Resource Maps (metal, crystal, obsidian, oil, pearls, beaver dams)
 * - Explorer Maps (Helena's notes, dossier caches, artifact caves, obelisks)
 * - Topographic Maps (elevation contours, biomes, radiation hazards)
 */
enum class ArkDataMapLayer(
    val title: String,
    val subtitle: String,
    val iconEmoji: String
) {
    SPAWN("Spawn Map", "Wild Dino Habitats & GPS Radar", "🦖"),
    RESOURCE("Resource Map", "Metal, Obsidian, Oil & Crystals", "⛏️"),
    EXPLORER("Explorer Map", "Helena's Notes & Artifact Caves", "📜"),
    TOPOGRAPHIC("Topographic Map", "Elevation Contours & Hazards", "🗺️")
}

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
    val primaryColorHex: Long = 0xFFD4AF37
)

/**
 * Explorer note, dossier cache, or artifact cave location on an Ark map.
 */
data class MapExplorerPoint(
    val id: String,
    val title: String,
    val category: String, // "Helena Note", "Artifact Cave", "Obelisk", "Tek Terminal"
    val latitude: Float,
    val longitude: Float,
    val artifactName: String?,
    val recommendedTame: String,
    val journalExcerpt: String
)

/**
 * Catalog of authentic Ark resource deposits and Helena Walker expedition notes
 * across all official and modded maps.
 */
object MapDataCatalog {

    fun getResourcePointsForMap(mapId: String): List<MapResourcePoint> {
        return when (mapId.lowercase()) {
            "the_island" -> listOf(
                MapResourcePoint("isl_res_1", "Grand Peak Metal Veins", "Metal", 42.5f, 36.8f, "Rich Pure Veins", "Use an Ankylo with high melee; watch for Argentavis swarms.", 0xFFC0C0C0),
                MapResourcePoint("isl_res_2", "Volcano Caldera Obsidian", "Obsidian", 43.1f, 39.2f, "Abundant Solid Obsidian", "Harvest obsidian before filling inventory with heavy stone.", 0xFF212121),
                MapResourcePoint("isl_res_3", "Frozen Tooth Crystal Spires", "Crystal", 35.2f, 57.6f, "Massive Pure Clusters", "Essential for spyglasses and fabricator electronics.", 0xFF80DEEA),
                MapResourcePoint("isl_res_4", "Underwater Oil Rocks (North)", "Oil", 11.2f, 21.5f, "Black Gold Seeps", "Subsea oil rocks yield refined gas and gasoline fuel.", 0xFF2E3440),
                MapResourcePoint("isl_res_5", "Hidden Lake Beaver Dams", "Beaver Dam", 22.4f, 68.3f, "Cementing Paste & Pearls", "Castoroides will turn hostile immediately when dam is accessed.", 0xFF8D6E63),
                MapResourcePoint("isl_res_6", "Southern Islets Silica Beds", "Silica Pearls", 83.0f, 40.0f, "Clam Beds", "Gather along shallow seabed shallows without scuba gear.", 0xFFE0E0E0),
                MapResourcePoint("isl_res_7", "Weathertop Iron Node", "Metal", 74.0f, 34.0f, "Early Game Veins", "Safest starter metal deposits in the south.", 0xFFC0C0C0)
            )
            "scorched_earth" -> listOf(
                MapResourcePoint("se_res_1", "World's Scar Wyvern Trench", "Element", 64.0f, 21.0f, "Wyvern Milk & Sulfur", "Deadly magmatic trench home to fire, poison, and lightning wyverns.", 0xFF9C27B0),
                MapResourcePoint("se_res_2", "Mountains of Sorrow Metal", "Metal", 48.0f, 62.0f, "Rich Red-Rock Metal", "Extreme heat exhaustion during heatwaves; carry water skins.", 0xFFC0C0C0),
                MapResourcePoint("se_res_3", "Oasis Oil Seeps", "Oil", 73.0f, 35.0f, "Natural Tar Pits", "Use oil pumps to continuously collect petroleum reserves.", 0xFF2E3440),
                MapResourcePoint("se_res_4", "High Desert Obsidian Ridge", "Obsidian", 31.0f, 45.0f, "Glass Ridge", "Watch for Rock Golems camouflaged as boulders.", 0xFF212121),
                MapResourcePoint("se_res_5", "Salt Flats Raw Salt Deposit", "Crystal", 60.0f, 78.0f, "Preserving Salt & Sand", "Crucial for crafting preserving salt to keep milk fresh.", 0xFF80DEEA)
            )
            "the_center" -> listOf(
                MapResourcePoint("tc_res_1", "Floating Island Underbelly", "Crystal", 39.0f, 54.0f, "Zero-G Crystal Spires", "Giant floating rock with rich ceiling crystal clusters.", 0xFF80DEEA),
                MapResourcePoint("tc_res_2", "Lava Biome Obsidian Field", "Obsidian", 15.0f, 60.0f, "Volcanic Obsidian", "Dangerous carnivores roam the scorched black sands.", 0xFF212121),
                MapResourcePoint("tc_res_3", "Seaplane Island Metal Nodes", "Metal", 60.0f, 40.0f, "Pristine Veins", "Abundant and relatively safe mid-game iron ore.", 0xFFC0C0C0),
                MapResourcePoint("tc_res_4", "Underground World Sun Shards", "Element", 45.0f, 65.0f, "Subterranean Veins", "A prehistoric lost world underneath the ocean surface.", 0xFF00E5FF)
            )
            "aberration" -> listOf(
                MapResourcePoint("ab_res_1", "The Spine Element Falls", "Element", 82.0f, 48.0f, "Liquid Element Nodes", "Extreme hazard zone! Hazard suit mandatory to avoid radiation.", 0xFFD500F9),
                MapResourcePoint("ab_res_2", "Fertile Lake Silica Rocks", "Silica Pearls", 31.0f, 64.0f, "Bioluminescent Clams", "Spinos and Karkinos guard these freshwater banks.", 0xFFE0E0E0),
                MapResourcePoint("ab_res_3", "Luminous Marsh Blue Gems", "Crystal", 52.0f, 67.0f, "Blue Crystalline Clusters", "Essential for Tek and Glider suit crafting.", 0xFF00B0FF),
                MapResourcePoint("ab_res_4", "Surface Terminal Metal Deposit", "Metal", 28.0f, 25.0f, "Surface Iron Slabs", "Accessible ONLY at night! Daytime surface sun is instantly fatal.", 0xFFC0C0C0)
            )
            "extinction" -> listOf(
                MapResourcePoint("ext_res_1", "Wasteland Corrupted Element", "Element", 55.0f, 60.0f, "Element Veins", "Defend the mining drill from waves of corrupted dinosaurs.", 0xFFE91E63),
                MapResourcePoint("ext_res_2", "Sanctuary City Scrap Metal", "Metal", 48.0f, 50.0f, "Enforcers & Street Nodes", "Enforcers and Tek Dinos drop scrap metal and electronics.", 0xFFC0C0C0),
                MapResourcePoint("ext_res_3", "Sunken Forest Green Obelisk", "Crystal", 15.0f, 20.0f, "Subterranean Crystals", "Lush tranquil forest far below the apocalyptic surface.", 0xFF80DEEA)
            )
            "ragnarok" -> listOf(
                MapResourcePoint("rag_res_1", "Highland Beaver Dams", "Beaver Dam", 24.0f, 72.0f, "Massive Castoroides Haven", "Huge concentrations of cementing paste, wood, and rare flowers.", 0xFF8D6E63),
                MapResourcePoint("rag_res_2", "Volcano Coast Obsidian", "Obsidian", 33.0f, 40.0f, "Black Glass Beaches", "Volcanic fields filled with obsidian and sulfur.", 0xFF212121),
                MapResourcePoint("rag_res_3", "Triple Waterfall Metal", "Metal", 42.0f, 32.0f, "Rich Iron Veins", "Sprawling metal nodes nestled between dramatic cascades.", 0xFFC0C0C0)
            )
            "fjordur" -> listOf(
                MapResourcePoint("fjo_res_1", "Asgard Golden Plains Metal", "Metal", 40.0f, 50.0f, "Divine Gold Veins", "Travel through the realm portal room to access Asgard.", 0xFFC0C0C0),
                MapResourcePoint("fjo_res_2", "Jotunheim Glacier Crystal", "Crystal", 70.0f, 30.0f, "Absolute Zero Ice Spires", "Freezing temperatures require fur armor and campfire otters.", 0xFF80DEEA),
                MapResourcePoint("fjo_res_3", "Volcanic Island Magmasaur Eggs", "Element", 88.0f, 85.0f, "Magmatic Nests", "High tier element shards and obsidian in lava caldera.", 0xFFFF5722)
            )
            "astraeos" -> listOf(
                MapResourcePoint("ast_res_1", "Olympian Summit Metal", "Metal", 45.0f, 48.0f, "Ancient Forge Deposits", "Pristine mountain metal veins among classical ruins.", 0xFFC0C0C0),
                MapResourcePoint("ast_res_2", "Aegean Seabed Pearls", "Silica Pearls", 75.0f, 25.0f, "Deep Sea Clam Fields", "Vast pearl beds along sunlit Mediterranean coral reefs.", 0xFFE0E0E0),
                MapResourcePoint("ast_res_3", "Colossus Crystal Peak", "Crystal", 30.0f, 65.0f, "Mythic Crystal Crystals", "High yield crystal clusters beside marble temples.", 0xFF80DEEA)
            )
            else -> listOf(
                MapResourcePoint("gen_res_1", "Central Mountain Metal", "Metal", 50.0f, 50.0f, "High-Purity Ore", "Found on rugged mountain peaks across this map.", 0xFFC0C0C0),
                MapResourcePoint("gen_res_2", "Caldera Obsidian", "Obsidian", 45.0f, 35.0f, "Dark Volcanic Glass", "Essential for polymers and high-grade armor.", 0xFF212121),
                MapResourcePoint("gen_res_3", "Glacier Crystal Spires", "Crystal", 25.0f, 65.0f, "Pure Clear Crystal", "Crucial for scopes, explosives, and greenhouse walls.", 0xFF80DEEA),
                MapResourcePoint("gen_res_4", "River Basin Beaver Dams", "Beaver Dam", 65.0f, 40.0f, "Organic Paste Cache", "Dams built by wild Castoroides along freshwater streams.", 0xFF8D6E63)
            )
        }
    }

    fun getExplorerPointsForMap(mapId: String): List<MapExplorerPoint> {
        return when (mapId.lowercase()) {
            "the_island" -> listOf(
                MapExplorerPoint("isl_exp_1", "Helena Walker: Island Note #1", "Helena Note", 70.4f, 40.1f, null, "Raptor / Parasaur", "Helena: 'Day 1 on the Island. The ecology of this place defies all known logic. Cretaceous beasts coexisting alongside Pleistocene mammals.'"),
                MapExplorerPoint("isl_exp_2", "Lower South Cave", "Artifact Cave", 80.2f, 53.5f, "Artifact of the Hunter", "Baryonyx / Megalania", "Damp limestone cave teeming with Titanoboa and Megalania. Easy entry cave for novice survivors."),
                MapExplorerPoint("isl_exp_3", "Central Cave (Chasm)", "Artifact Cave", 41.5f, 46.9f, "Artifact of the Clever", "Baryonyx / Thylacoleo", "Steep downward canyon with lethal fall hazards. Home to Araneo arachnids and Onyc bats."),
                MapExplorerPoint("isl_exp_4", "Green Obelisk", "Obelisk", 59.8f, 76.6f, null, "Argentavis / Pteranodon", "Massive alien spire pulsing with energy. Used for summoning the Broodmother Lysrix."),
                MapExplorerPoint("isl_exp_5", "Red Obelisk", "Obelisk", 79.8f, 17.4f, null, "Rex / Yutyrannus", "Southwestern monument guarding the tribute terminal for the Megapithecus arena.")
            )
            "scorched_earth" -> listOf(
                MapExplorerPoint("se_exp_1", "Helena Walker: Desert Note #1", "Helena Note", 52.0f, 38.0f, null, "Morellatops", "Helena: 'A world without oceans. The sun is an executioner here. Even the flora fights for every molecule of moisture.'"),
                MapExplorerPoint("se_exp_2", "Ruins of Nosti", "Artifact Cave", 78.5f, 75.6f, "Artifact of the Destroyer", "Direwolf / Thylacoleo", "Subterranean ruins of a destroyed ancient desert city swallowed by quicksand."),
                MapExplorerPoint("se_exp_3", "Old Town Canyon Cave", "Artifact Cave", 28.5f, 29.0f, "Artifact of the Gatekeeper", "Megatherium", "Canyon labyrinth infested with Rubble Golems and Mantis."),
                MapExplorerPoint("se_exp_4", "Blue Obelisk (Oasis)", "Obelisk", 34.0f, 80.0f, null, "Fasolasuchus", "Oasis landmark where the Manticore boss tribute terminal awaits.")
            )
            "the_center" -> listOf(
                MapExplorerPoint("tc_exp_1", "The Center Floating Sanctuary", "Helena Note", 38.5f, 52.0f, null, "Argentavis", "Helena: 'The geology here defies gravity itself. An island suspended in thin air above an abyss.'"),
                MapExplorerPoint("tc_exp_2", "Subterranean World Entrance", "Artifact Cave", 55.0f, 62.0f, "Artifact of the Devious", "Basilosaurus / Megalodon", "Massive oceanic waterfall draining directly into a prehistoric underground realm.")
            )
            "aberration" -> listOf(
                MapExplorerPoint("ab_exp_1", "Helena Walker: Aberration Note #1", "Helena Note", 48.0f, 27.0f, null, "Ravager / Bulbdog", "Helena: 'This Ark is broken. The atmosphere is burned away, forced all life underground into endless bioluminescent caverns.'"),
                MapExplorerPoint("ab_exp_2", "The Hidden Grotto", "Artifact Cave", 48.2f, 27.2f, "Artifact of the Shadows", "Rock Drake / Reaper", "Poisonous fungal cave guarded by nameless hordes and radiation vents.")
            )
            "extinction" -> listOf(
                MapExplorerPoint("ext_exp_1", "Helena Walker: Homo Deus Note", "Helena Note", 42.0f, 52.0f, null, "Enforcer / Scout", "Helena: 'Earth... What happened to you? The Element consumed everything. Only ruins remain.'"),
                MapExplorerPoint("ext_exp_2", "Ice Titan Cave", "Artifact Cave", 20.3f, 61.4f, "Artifact of the Void", "Giganotosaurus", "Sub-zero frozen tomb housing the terminal to awaken the primordial Ice Titan.")
            )
            "ragnarok" -> listOf(
                MapExplorerPoint("rag_exp_1", "Jungle Dungeon (Labyrinth)", "Artifact Cave", 18.0f, 28.0f, "Artifact of the Hunter", "Thylacoleo", "Multi-stage trap dungeon with pressure plates, swinging blades, and Lava Golem boss."),
                MapExplorerPoint("rag_exp_2", "Carnivorous Coast Cave", "Artifact Cave", 45.0f, 38.0f, "Artifact of the Pack", "Baryonyx", "Underwater cave labyrinth hiding precious relics of past survivors.")
            )
            "fjordur" -> listOf(
                MapExplorerPoint("fjo_exp_1", "Runestone of the Gods", "Helena Note", 40.0f, 40.0f, null, "Andrewsarchus / Desmodus", "Helena: 'Ancient survivors etched runic markers into this Norse archipelago. The portal chamber connects realms.'"),
                MapExplorerPoint("fjo_exp_2", "Moria Dwarven Caverns", "Artifact Cave", 86.0f, 13.0f, "Artifact of the Clever", "Shadowmane", "Massive underground dwarven halls with bottomless chasms and lava bridges.")
            )
            else -> listOf(
                MapExplorerPoint("gen_exp_1", "Helena's Expedition Marker", "Helena Note", 50.0f, 50.0f, null, "Allosaurus / Rex", "Helena: 'Every Ark has its own ecosystem rules. Document the fauna, understand their temperaments, and survive.'"),
                MapExplorerPoint("gen_exp_2", "Ancestral Relic Cavern", "Artifact Cave", 35.0f, 65.0f, "Artifact of the Massive", "Baryonyx", "Deep cavern housing ancient tribute relics left by the builders.")
            )
        }
    }
}
