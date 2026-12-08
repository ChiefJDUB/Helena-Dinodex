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
    val primaryColorHex: Long = 0xFF4CAF50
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
            "dragontopia" -> listOf(
                MapResourcePoint("drag_res_1", "Dragon Forge Obsidian Caldera", "Obsidian", 66.0f, 32.0f, "Volcanic Glass Slabs", "Dense obsidian deposits bordering active dragon roosts.", 0xFF212121),
                MapResourcePoint("drag_res_2", "Celestial Spire Element Veins", "Element", 27.5f, 41.0f, "Pure Floating Shards", "Raw liquid Element flowing from high-altitude floating spires.", 0xFF9C27B0),
                MapResourcePoint("drag_res_3", "Crystal Eyrie Pinnacles", "Crystal", 38.0f, 75.0f, "Prismatic Crystal Spires", "Radiant crystal clusters used in dragon saddle smithing.", 0xFF80DEEA),
                MapResourcePoint("drag_res_4", "Gorge Floor Dragon Metal", "Metal", 55.0f, 48.0f, "Rich Veins", "Abundant iron ore along the riverbeds below the floating islands.", 0xFFC0C0C0)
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
            "dragontopia" -> listOf(
                MapExplorerPoint("drag_exp_1", "Helena Walker: Dragon Sanctuary Note", "Helena Note", 32.0f, 45.0f, null, "Pygmy Dragon / Ridge Dragon", "Helena: 'A realm consecrated to dragons. The creatures here display intelligence far exceeding typical theropods.'"),
                MapExplorerPoint("drag_exp_2", "Cavern of the Dragon Monarch", "Artifact Cave", 70.0f, 28.0f, "Artifact of the Dragon Lord", "Nether Shadow Drake / Imperial Dragon", "Colossal subterranean sanctum with magma rivers and the tribute shrine to the Elder Dragon Sovereign.")
            )
            else -> listOf(
                MapExplorerPoint("gen_exp_1", "Helena's Expedition Marker", "Helena Note", 50.0f, 50.0f, null, "Allosaurus / Rex", "Helena: 'Every Ark has its own ecosystem rules. Document the fauna, understand their temperaments, and survive.'"),
                MapExplorerPoint("gen_exp_2", "Ancestral Relic Cavern", "Artifact Cave", 35.0f, 65.0f, "Artifact of the Massive", "Baryonyx", "Deep cavern housing ancient tribute relics left by the builders.")
            )
        }
    }

    fun getRegionZonesForMap(mapId: String): List<MapRegionZone> {
        return when (mapId.lowercase()) {
            "the_island" -> listOf(
                MapRegionZone("isl_reg_1", "Southern Coast & Inlets", 82.0f, 45.0f, "24°C - 30°C", "Safe / Starter Zone", "Temperate Beaches & Shallows", "Mild climate, abundant dodos, moschops, and peaceful starter shallows.", 0xFF81C784),
                MapRegionZone("isl_reg_2", "Redwood Forest Canopy", 60.0f, 45.0f, "15°C - 22°C", "High Threat", "Colossal Redwoods & Deep Undergrowth", "Dense redwood woodland stalked by tree-climbing Thylacoleos and Terror Birds.", 0xFF8D6E63),
                MapRegionZone("isl_reg_3", "The Grand Hills", 38.0f, 52.0f, "8°C - 16°C", "High Threat", "Rugged Iron Mountains & Slopes", "Rich metal and obsidian deposits guarded by Argentavis, Sabertooths, and Rexes.", 0xFFB0BEC5),
                MapRegionZone("isl_reg_4", "Whitesky Peak & Glacier", 28.0f, 32.0f, "-18°C - 0°C", "Extreme Cold", "Glacial Peaks & Sub-zero Tundra", "Blizzards requiring heavy Fur Armor. Inhabited by Yutyrannus, Mammoths, and Direwolves.", 0xFF80DEEA),
                MapRegionZone("isl_reg_5", "The Volcano Caldera", 42.0f, 38.0f, "32°C - 45°C", "Extreme Heat", "Scorched Caldera & Lava Slags", "High-tier obsidian and metal core. Lethal drops and extreme hyperthermia.", 0xFFFF7043)
            )
            "scorched_earth" -> listOf(
                MapRegionZone("se_reg_1", "The Great Dunes", 20.0f, 50.0f, "35°C - 50°C", "Extreme Heat", "Shifting Dunes & Sandstorms", "Home to Deathworms, Fasolasuchus, and sudden blinding sandstorms.", 0xFFFFB74D),
                MapRegionZone("se_reg_2", "World's Scar", 65.0f, 20.0f, "48°C - 65°C", "Lethal Hazard", "Volcanic Trench & Magma Fissure", "Dense nesting grounds of Fire, Lightning, and Poison Wyverns.", 0xFFD32F2F),
                MapRegionZone("se_reg_3", "The High Desert", 50.0f, 60.0f, "28°C - 38°C", "Moderate Threat", "Arid Plateaus & Red Canyons", "Rich oil seeps, Thorny Dragons, and Morellatops drinking holes.", 0xFFD87D2A),
                MapRegionZone("se_reg_4", "The Oasis Valleys", 75.0f, 35.0f, "22°C - 28°C", "Safe Haven", "Freshwater Springs & Date Palms", "Vital life-saving water sources surrounded by lush desert vegetation.", 0xFF4CAF50)
            )
            "the_center" -> listOf(
                MapRegionZone("tc_reg_1", "The Floating Island", 40.0f, 52.0f, "12°C - 20°C", "High Threat", "Antigravity Floating Mass", "Towering airborne landmass with sheer drop-offs and rich ceiling crystal clusters.", 0xFF80CBC4),
                MapRegionZone("tc_reg_2", "Underground World", 50.0f, 62.0f, "18°C - 24°C", "Moderate Threat", "Subterranean Hollow & Miniature Sun", "Massive underground biome featuring prehistoric flora and bioluminescent caverns.", 0xFF4DD0E1),
                MapRegionZone("tc_reg_3", "Lava Biome", 18.0f, 60.0f, "40°C - 55°C", "Extreme Hazard", "Active Magma Basins & Charcoal Trees", "Teeming with aggressive Carnos, Rexes, and alpha predators.", 0xFFFF5722)
            )
            "aberration" -> listOf(
                MapRegionZone("ab_reg_1", "The Fertile Chamber (Green)", 35.0f, 60.0f, "16°C - 22°C", "Mild Threat", "Bioluminescent Moss & Giant Mushrooms", "Safest starter region with drinkable water and docile bulbdogs.", 0xFF66BB6A),
                MapRegionZone("ab_reg_2", "The Bioluminescent Chamber (Blue)", 55.0f, 65.0f, "10°C - 18°C", "High Threat", "Luminous Flora & Nameless Shadows", "Light pet mandatory to suppress aggressive Nameless swarms.", 0xFF29B6F6),
                MapRegionZone("ab_reg_3", "The Element Vault (Red)", 80.0f, 50.0f, "45°C - 70°C", "Lethal Radiation", "Liquid Element Falls & Reaper Nests", "Full Hazard Suit mandatory. Inhabited by wild Reaper Queens and Rock Drakes.", 0xFFAB47BC),
                MapRegionZone("ab_reg_4", "The Surface (Night Only)", 25.0f, 25.0f, "-10°C / +150°C", "Day: Fatal | Night: High", "Scorched Glass Surface", "Daytime incinerates everything. Night allows surface beacon and drop farming.", 0xFFFF7043)
            )
            "extinction" -> listOf(
                MapRegionZone("ext_reg_1", "Sanctuary City Ruins", 50.0f, 50.0f, "20°C - 26°C", "Safe Haven", "Tek Monolithic Ruins", "Enforcer and Scout patrol zones with non-corrupted wildlife.", 0xFF00B4D8),
                MapRegionZone("ext_reg_2", "The Wasteland", 60.0f, 70.0f, "28°C - 42°C", "High Threat", "Corrupted Element Desolation", "Meteor strikes and roving packs of corrupted dinosaurs.", 0xFFE91E63),
                MapRegionZone("ext_reg_3", "The Sunken Forest", 15.0f, 20.0f, "18°C - 22°C", "Tranquil Oasis", "Subterranean Eden", "Peaceful subterranean biosphere below the corrupted surface.", 0xFF4CAF50)
            )
            "dragontopia" -> listOf(
                MapRegionZone("drag_reg_1", "Celestial Apex Spire", 25.0f, 42.0f, "5°C - 14°C", "Extreme Hazard", "Floating Island Sanctuary & Element Cloud", "Home to Imperial Celestial Dragons gliding through element-charged air.", 0xFF7E57C2),
                MapRegionZone("drag_reg_2", "Inferno Roost Ridge", 65.0f, 32.0f, "45°C - 60°C", "Lethal Threat", "Active Magma Chimneys & Dragon Caldera", "Ridge Fire Dragons defending volcanic nests and molten metal deposits.", 0xFFFF5722),
                MapRegionZone("drag_reg_3", "Sylvan Redwood Glade", 52.0f, 68.0f, "16°C - 22°C", "Moderate Threat", "Enchanted Dragon Canopy", "Forest Drakes and Pygmy Dragons roaming massive hollow branches.", 0xFF43A047),
                MapRegionZone("drag_reg_4", "Nether Abyssal Rift", 82.0f, 48.0f, "8°C - 15°C", "Extreme Ambush", "Deep Subterranean Void Trench", "Pitch black depths where Nether Shadow Drakes cloak and hunt.", 0xFF37474F)
            )
            "thaloria" -> listOf(
                MapRegionZone("thal_reg_1", "Enchanted Fae Glade", 45.0f, 50.0f, "18°C - 24°C", "Safe / Serene", "Luminescent Flora & Fairy Brooks", "Glowing magical woodland inhabited by peaceful fantasy creatures.", 0xFF9C27B0),
                MapRegionZone("thal_reg_2", "Crystal Citadel Summit", 28.0f, 65.0f, "-5°C - 10°C", "High Danger", "Ancient Marble Ruins & Crystal Spikes", "Ancient arcane fortress with high metal yields and soaring griffins.", 0xFF00E676)
            )
            "svartalfheim" -> listOf(
                MapRegionZone("sva_reg_1", "Dwarven Forge Basin", 50.0f, 45.0f, "20°C - 35°C", "Moderate Threat", "Subterranean Mines & Stone Fortresses", "No-fly realm with extensive gold, silver, and dwarven ore deposits.", 0xFFFFB300),
                MapRegionZone("sva_reg_2", "Nordic Highlands", 30.0f, 60.0f, "5°C - 15°C", "High Threat", "Alpine Crags & Pine Valleys", "Rugged mountain crags populated by fearsome Norse predators.", 0xFF455A64)
            )
            else -> listOf(
                MapRegionZone("gen_reg_1", "Central Basin & Riverlands", 50.0f, 50.0f, "18°C - 24°C", "Moderate", "Valley Basins & Riverbanks", "Temperate valley with abundant freshwater, timber, and herbivores.", 0xFF4CAF50),
                MapRegionZone("gen_reg_2", "High Alpine Crags", 30.0f, 40.0f, "5°C - 12°C", "High Threat", "Alpine Peaks & Mineral Veins", "Dangerous ridges with metal, crystal, and apex carnivores.", 0xFF78909C)
            )
        }
    }
}
