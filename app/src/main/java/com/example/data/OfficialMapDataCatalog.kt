package com.example.data

/**
 * Deep-dive Official & Expansion DLC Data Maps catalog for both
 * ARK: Survival Evolved (ASE) and ARK: Survival Ascended (ASA).
 * Covers all 15 Official Maps across Resources, Explorer Notes/Artifact Caves/Obelisks,
 * Region Biomes, and ASE vs ASA cartographic differences.
 */
object OfficialMapDataCatalog {

    fun getResourcePoints(mapId: String): List<MapResourcePoint>? {
        return when (mapId) {
            "the_island" -> listOf(
                MapResourcePoint("isl_res_1", "Grand Peak & Volcano Metal Veins", "Metal", 42.5f, 36.8f, "Rich Pure Veins", "Pair Ankylo with Argentavis carry; dense pure iron clusters ring the rim.", 0xFFC0C0C0),
                MapResourcePoint("isl_res_8", "Frozen Tooth Metal Ridges", "Metal", 34.4f, 56.2f, "High-Yield Pure Metal", "Abundant pure metal outcrops circling the central slope below the crystal crown.", 0xFFC0C0C0),
                MapResourcePoint("isl_res_9", "Far's Peak Summit Metal", "Metal", 33.6f, 84.5f, "Rich Mountain Iron", "Dense northeastern mountain veins ideal for Argentavis + Ankylo mining runs.", 0xFFC0C0C0),
                MapResourcePoint("isl_res_10", "Redwood Mountain Iron Deposits", "Metal", 57.8f, 41.2f, "Central Forest Ore", "Mid-map metal ridge overlooking the Redwoods; watch for Thylacoleos on nearby trunks.", 0xFFC0C0C0),
                MapResourcePoint("isl_res_11", "Herbivore Island Metal Sanctuary", "Metal", 85.0f, 82.5f, "Starter Safe Metal", "Safe, carnivore-free southeastern island with starter pure metal boulders.", 0xFFC0C0C0),
                MapResourcePoint("isl_res_2", "Volcano Caldera Obsidian", "Obsidian", 43.1f, 39.2f, "Abundant Solid Obsidian", "Watch caldera magma pools in ASA; harvest obsidian for Fabricator polymer.", 0xFF5C6BC0),
                MapResourcePoint("isl_res_12", "Frozen Tooth Obsidian Rim", "Obsidian", 36.5f, 58.6f, "Dense Black Glass", "Concentrated obsidian boulders just below Frozen Tooth's crystal spires.", 0xFF5C6BC0),
                MapResourcePoint("isl_res_13", "Far's Peak Obsidian Slopes", "Obsidian", 34.8f, 83.2f, "High-Altitude Obsidian", "Mine rich obsidian beside pure metal veins on Far's Peak upper ledges.", 0xFF5C6BC0),
                MapResourcePoint("isl_res_14", "Whitesky Peak North Obsidian", "Obsidian", 27.4f, 24.8f, "Glacial Ridge Obsidian", "Bring Fur Armor and an Ankylo to harvest steep obsidian ridges.", 0xFF5C6BC0),
                MapResourcePoint("isl_res_15", "Northwest Iceberg Kairuku Colony", "Polymer", 11.8f, 22.0f, "Abundant Organic Polymer", "Best ASA Island Organic Polymer farm: harvest Kairuku penguins with Pelagornis or wooden club.", 0xFF00897B),
                MapResourcePoint("isl_res_16", "Whitesky Glacier Penguin Floes", "Polymer", 20.5f, 19.5f, "High-Yield Organic Polymer", "Dense Kairuku packs along icy western shelves near Blue Obelisk waters.", 0xFF00897B),
                MapResourcePoint("isl_res_17", "Redwood & Swamp Hesperornis Pools", "Polymer", 61.5f, 42.5f, "Hesperornis Organic Polymer", "Wild ducks along interior ponds yield early Organic Polymer without freezing gear.", 0xFF00897B),
                MapResourcePoint("isl_res_3", "Frozen Tooth Crystal Spires", "Crystal", 35.2f, 57.6f, "Massive Pure Clusters", "Essential for spyglasses, cryofridges, and greenhouse fabrication.", 0xFF80DEEA),
                MapResourcePoint("isl_res_4", "Northern Iceberg Oil Rocks", "Oil", 11.2f, 21.5f, "Subsea & Ice Sheet Oil", "Smash surface oil nodes on ice floes or dive along northern shelves.", 0xFF2E3440),
                MapResourcePoint("isl_res_5", "Hidden Lake Beaver Dams", "Beaver Dam", 22.4f, 68.3f, "Cementing Paste & Pearls", "Clear dams completely so Castoroides rebuild fresh paste caches for Hard Polymer.", 0xFF8D6E63),
                MapResourcePoint("isl_res_6", "Southern Islets Silica Beds", "Silica Pearls", 83.0f, 40.0f, "Shallow & Trench Clams", "Gather safely in shallow southern coves or deep western pearl caves.", 0xFFE0E0E0),
                MapResourcePoint("isl_res_7", "Blue Obelisk & Tek Cave Shards", "Element", 25.5f, 25.6f, "Overseer Boss Tribute", "Element on The Island is earned by defeating Broodmother, Megapithecus & Dragon.", 0xFF9C27B0)
            )
            "scorched_earth" -> listOf(
                MapResourcePoint("se_res_1", "World's Scar Wyvern Trench", "Element", 64.0f, 21.0f, "Boss & Sulfur Rich", "Defeat the Manticore for Element; trench walls hold raw sulfur and crystal.", 0xFF9C27B0),
                MapResourcePoint("se_res_2", "Mountains of Sorrow Metal", "Metal", 48.0f, 62.0f, "Rich Red-Rock Metal", "Use Wind Turbines near mountain peaks; avoid Rock Elemental ambushes.", 0xFFC0C0C0),
                MapResourcePoint("se_res_8", "Northern Badlands Metal Ridges", "Metal", 29.5f, 42.0f, "Dense Canyon Iron", "High concentration of pure metal veins across rocky northern canyon ledges.", 0xFFC0C0C0),
                MapResourcePoint("se_res_9", "Southern Canyon Metal Peaks", "Metal", 74.0f, 58.0f, "High-Yield Plateau Ore", "Accessible basalt metal spires overlooking the southern oasis basin.", 0xFFC0C0C0),
                MapResourcePoint("se_res_10", "World's Scar Rim Iron Veins", "Metal", 58.0f, 22.0f, "Cliffside Pure Metal", "Rich metal nodes lining the western rim above the Wyvern trench.", 0xFFC0C0C0),
                MapResourcePoint("se_res_3", "Central Canyon Oil Seeps", "Oil", 73.0f, 35.0f, "Natural Petroleum Veins", "Place automated Oil Pumps on glowing black ground seeps.", 0xFF2E3440),
                MapResourcePoint("se_res_4", "Northern Badlands Obsidian", "Obsidian", 31.0f, 45.0f, "Black Glass Ridges", "Abundant obsidian scattered along basalt mesas and canyon rims.", 0xFF5C6BC0),
                MapResourcePoint("se_res_11", "Red Obelisk Basalt Obsidian", "Obsidian", 74.5f, 76.5f, "Dense Desert Obsidian", "Easy-access obsidian outcrops encircling the southeastern desert mesas.", 0xFF5C6BC0),
                MapResourcePoint("se_res_12", "Southern Badlands Obsidian Crags", "Obsidian", 77.0f, 44.0f, "Rich Volcanic Glass", "Pairs closely with metal cliffs for desert Fabricator polymer crafting.", 0xFF5C6BC0),
                MapResourcePoint("se_res_13", "The Great Dunes Mantis Grounds", "Polymer", 26.0f, 22.0f, "Top Organic Polymer Farm", "Harvest wild Mantises with a Chainsaw, Direbear, or Pelagornis for massive Organic Polymer.", 0xFF00897B),
                MapResourcePoint("se_res_14", "High Desert Mantis Dunes", "Polymer", 68.0f, 82.0f, "Abundant Mantis Swarms", "Steady Mantis spawns along eastern sand dunes; watch for Deathworms.", 0xFF00897B),
                MapResourcePoint("se_res_15", "Green Obelisk Dune Rim Mantis", "Polymer", 55.0f, 74.0f, "Fast Organic Polymer Run", "Open desert fringes with frequent Mantis, Vulture, and Oil Jug Bug spawns.", 0xFF00897B),
                MapResourcePoint("se_res_5", "Eastern Salt Flats Crystal & Salt", "Crystal", 60.0f, 78.0f, "Preserving Salt & Crystal", "Raw salt spoils slow down wyvern milk decay when combined with sulfur.", 0xFF80DEEA),
                MapResourcePoint("se_res_6", "Badlands Silica Riverbed", "Silica Pearls", 55.2f, 45.8f, "Dry Oasis Clam Pockets", "Silica pearls line shallow oasis ponds inside the central canyon.", 0xFFE0E0E0),
                MapResourcePoint("se_res_7", "Central Canyon Beaver Dams (ASA)", "Beaver Dam", 53.5f, 48.0f, "Oasis Castoroides (ASA)", "Bob's Tall Tales OASIS & canyon springs feature upgraded water hubs.", 0xFF8D6E63, "ASA Only")
            )
            "the_center" -> listOf(
                MapResourcePoint("tc_res_1", "Floating Island Underbelly", "Crystal", 39.0f, 54.0f, "Zero-G Crystal Spires", "Monumental sky island cavern loaded with crystal & metal overhangs.", 0xFF80DEEA),
                MapResourcePoint("tc_res_2", "Half-Burnt Lava Island Obsidian", "Obsidian", 15.0f, 60.0f, "Volcanic Glass Fields", "Massive obsidian fields next to basalt iron formations; bring flyers.", 0xFF5C6BC0),
                MapResourcePoint("tc_res_3", "Jungle Mid & Blue Obelisk Metal", "Metal", 52.0f, 44.0f, "Dense Surface Ore", "Accessible early-game iron nodes bordering ruins and waterfalls.", 0xFFC0C0C0),
                MapResourcePoint("tc_res_4", "Deep Ocean Trench Oil Veins", "Oil", 68.0f, 82.0f, "Abyssal Seabed Seeps", "Huge subsea trench oil nodes guarded by Shasta, Tusoteuthis & Mosas.", 0xFF2E3440),
                MapResourcePoint("tc_res_5", "Jungle North & South Beaver Dams", "Beaver Dam", 36.2f, 63.4f, "Giant Dam Ponds", "High cluster of dams around inland redwood and jungle ponds.", 0xFF8D6E63),
                MapResourcePoint("tc_res_6", "Redwoods Cliffside Pearls", "Silica Pearls", 82.4f, 42.1f, "Waterfall Pool Clams", "Deep river pools and sunken air bubbles teem with Silica Pearls.", 0xFFE0E0E0),
                MapResourcePoint("tc_res_7", "Center Boss Terminal Rewards", "Element", 44.8f, 34.2f, "Dual-Boss Arena Drops", "Summon Broodmother & Megapithecus together at Center tribute terminals.", 0xFF9C27B0)
            )
            "aberration" -> listOf(
                MapResourcePoint("ab_res_1", "The Grave of the Lost Element Falls", "Element", 82.0f, 48.0f, "Liquid Element & Ore", "Craft Element directly at Charge Nodes in the irradiated Red Zone.", 0xFFD500F9),
                MapResourcePoint("ab_res_2", "Portal & Fertile River Pearls", "Silica Pearls", 31.0f, 64.0f, "Freshwater Clam Beds", "Abundant Silica Pearls in Green Zone streams guarded by Spinos.", 0xFFE0E0E0),
                MapResourcePoint("ab_res_3", "Luminous Marsh Blue & Green Gems", "Crystal", 52.0f, 67.0f, "Crystalline Gem Clusters", "Blue & Green Gems double as Crystal substitutes for Hazard & Climbing Picks.", 0xFF00B0FF),
                MapResourcePoint("ab_res_4", "Blue Zone Pure Metal Veins", "Metal", 46.5f, 58.2f, "Glowing Iron Seams", "Best ASA Aberration metal run: Ankylo + Karkinos duo clears glowing blue-flecked veins.", 0xFFC0C0C0),
                MapResourcePoint("ab_res_7", "Fertile-to-Blue Cliffside Metal", "Metal", 42.0f, 44.0f, "Accessible Iron Ridges", "Safe transition shelf rich in metal boulders before deep Nameless territory.", 0xFFC0C0C0),
                MapResourcePoint("ab_res_8", "Red Zone Radiation Slope Metal", "Metal", 74.0f, 54.0f, "Dense Heavy Iron", "Pure metal clusters surrounding upper radiation walkways; Hazard Suit required.", 0xFFC0C0C0),
                MapResourcePoint("ab_res_5", "Northwest Surface Obsidian", "Obsidian", 18.0f, 22.0f, "Night-Only Surface Slabs", "Surface craters contain dense obsidian & high-tier drops; flee before 05:30!", 0xFF5C6BC0),
                MapResourcePoint("ab_res_9", "Northeast Surface Obsidian Crater", "Obsidian", 22.0f, 78.0f, "High-Yield Night Obsidian", "Rich surface obsidian outcrops reachable via Rock Drake or Yi Ling glide; exit before dawn.", 0xFF5C6BC0),
                MapResourcePoint("ab_res_10", "Southwest Surface Obsidian Basin", "Obsidian", 72.0f, 20.0f, "Night Surface Glass", "Western surface flats rich in obsidian & surface beacons during 90% night cycles.", 0xFF5C6BC0),
                MapResourcePoint("ab_res_11", "Luminous Marsh Karkinos Basin", "Polymer", 50.5f, 56.0f, "Top Organic Polymer Farm", "Chainsaw or Moschops wild Karkinos crabs in Blue Zone pools for massive Organic Polymer.", 0xFF00897B),
                MapResourcePoint("ab_res_12", "Fertile River Karkinos Shallows", "Polymer", 36.0f, 52.0f, "Early Organic Polymer", "Hunt giant river Karkinos along Green Zone streams with a Spino or Chainsaw.", 0xFF00897B),
                MapResourcePoint("ab_res_13", "Upper Surface Tunnel Crab Edge", "Polymer", 33.0f, 28.0f, "Cave & River Polymer", "Consistent Karkinos & Trilobite spawns guarding subterranean river crossings.", 0xFF00897B),
                MapResourcePoint("ab_res_6", "Subterranean Trilobite & Oil Rocks", "Oil", 41.0f, 61.0f, "Gas Balls & Red Zone Drops", "Harvest Trilobites in rivers or tame Dung Beetles for steady oil.", 0xFF2E3440)
            )
            "extinction" -> listOf(
                MapResourcePoint("ext_res_1", "Forbidden Zone Element Veins", "Element", 55.0f, 60.0f, "Dynamic Vein Waves", "Defend 10k-50k HP Element veins against Corrupted Wyverns & Reapers.", 0xFFE91E63),
                MapResourcePoint("ext_res_2", "Sanctuary City Lamp Posts & Scrap", "Metal", 48.0f, 50.0f, "Element Dust, Electronics & Metal", "Harvest benches/lamps with Doedicurus/Ankylo or hunt Enforcers & Tek Dinos for Scrap Metal.", 0xFFC0C0C0),
                MapResourcePoint("ext_res_7", "Wasteland Crater Scrap & Metal", "Metal", 42.0f, 72.0f, "High-Purity Wasteland Ore", "Dense rich metal boulders along jagged wasteland rims bordering Eastern roads.", 0xFFC0C0C0),
                MapResourcePoint("ext_res_8", "Desert Dome Perimeter Iron", "Metal", 75.0f, 74.0f, "Rich Red-Rock Metal", "Thick clusters of pure metal nodes around the Desert Proto-ARK outer cliffs.", 0xFFC0C0C0),
                MapResourcePoint("ext_res_9", "Sunken Forest Tree-Root Iron", "Metal", 16.0f, 22.0f, "Safe Subterranean Metal", "Peaceful non-corrupted iron deposits tucked inside the Sunken Forest.", 0xFFC0C0C0),
                MapResourcePoint("ext_res_3", "Wasteland Obsidian Crags", "Obsidian", 34.0f, 36.0f, "Corrupted Ash Ridges", "Concentrated obsidian boulders just outside the Snow & Desert Domes.", 0xFF5C6BC0),
                MapResourcePoint("ext_res_10", "Forbidden Zone North Obsidian", "Obsidian", 22.0f, 52.0f, "Northern Ash Glass", "Dense volcanic-ash obsidian fields near northern orbital drop zones.", 0xFF5C6BC0),
                MapResourcePoint("ext_res_11", "Southeast Sulfur Trench Obsidian", "Obsidian", 68.0f, 72.0f, "Wasteland Obsidian Ridge", "Plentiful obsidian clusters along sulfur trenches west of the Desert Dome.", 0xFF5C6BC0),
                MapResourcePoint("ext_res_12", "Wasteland Corrupted Nodule Grounds", "Polymer", 58.0f, 48.0f, "Top Corrupted Polymer Farm", "Corrupted Nodules drop directly as Organic Polymer substitutes—harvest Corrupted Packs with Giga/Mantis!", 0xFF00897B),
                MapResourcePoint("ext_res_13", "Central Sulfur Corrupted Spawns", "Polymer", 39.0f, 58.0f, "Dense Corrupted Nodules", "High respawn rate of Corrupted Stegos, Trikes, and Wyverns for endless Polymer Nodules.", 0xFF00897B),
                MapResourcePoint("ext_res_14", "Snow Dome Kairuku & Ice Pools", "Polymer", 23.0f, 35.0f, "Safe Dome Organic Polymer", "Harvest Kairuku penguins inside the Snow Proto-ARK without Corrupted interference.", 0xFF00897B),
                MapResourcePoint("ext_res_15", "Desert Dome Mantis Dunes", "Polymer", 74.0f, 82.0f, "Desert Mantis Polymer", "Chainsaw wild Mantises patrolling sandy ridges inside the Desert Dome.", 0xFF00897B),
                MapResourcePoint("ext_res_4", "Sunken Forest Crystal Groves", "Crystal", 15.0f, 20.0f, "Subterranean Pure Crystal", "Crystal nodes and Gacha crystals thrive safely beneath Sanctuary.", 0xFF80DEEA),
                MapResourcePoint("ext_res_5", "Desert Proto-ARK Sulfurous Oil", "Oil", 76.0f, 78.0f, "Desert Oil & Crystal", "Oil rocks circle the perimeter domes; tame Gasbags for fuel transport.", 0xFF2E3440),
                MapResourcePoint("ext_res_6", "Sunken Forest Beaver Dams", "Beaver Dam", 18.5f, 24.0f, "Protected Dome Dams", "Castoroides build dams undisturbed inside the tranquil Sunken Forest.", 0xFF8D6E63)
            )
            "genesis_1" -> listOf(
                MapResourcePoint("gen1_res_1", "Lunar Biome Element Shards", "Element", 50.0f, 50.0f, "Green Shard Spires", "Mine Element Shards directly in the low-gravity Lunar Asteroid field!", 0xFF9C27B0),
                MapResourcePoint("gen1_res_2", "Volcanic Caldera Pure Metal", "Metal", 78.0f, 75.0f, "Rich Basalt Iron", "Skiff or Magmasaur farming makes Volcano biome unmatched for raw metal.", 0xFFC0C0C0),
                MapResourcePoint("gen1_res_3", "Arctic Glacier Ambergris & Crystal", "Crystal", 22.0f, 74.0f, "Ice Caves & Spires", "Frozen caverns hold dense crystal spires and icy obsidian outcrops.", 0xFF80DEEA),
                MapResourcePoint("gen1_res_4", "Ocean Pillar Oil & Silica Trench", "Oil", 68.0f, 24.0f, "Deep Reef Oil Nodes", "Ocean whirlpool caves contain underwater oil nodes and massive pearl reefs.", 0xFF2E3440),
                MapResourcePoint("gen1_res_5", "Bog Canopy Obsidian & Green Gems", "Obsidian", 28.0f, 28.0f, "Root Hollow Veins", "Use HLN-A Hexagon Store or mine volcanic sulfur slopes for obsidian.", 0xFF37474F),
                MapResourcePoint("gen1_res_6", "Ocean Deep Reef Pearls", "Silica Pearls", 62.0f, 30.0f, "Giant Clam Beds", "Collect pearls atop colossal stone archways and Megachelon shells.", 0xFFE0E0E0)
            )
            "genesis_2" -> listOf(
                MapResourcePoint("gen2_res_1", "Space Bridge Rotational Veins", "Element", 50.0f, 50.0f, "Rotating Asteroid Cycles", "Every midnight Tek warp switches asteroids: Element Shards, Ambergris, Oil, Obsidian!", 0xFF9C27B0),
                MapResourcePoint("gen2_res_2", "Eden Trench Pure Metal Ridges", "Metal", 34.0f, 76.0f, "High-Yield Ring Veins", "Tek Federation Suits let survivors hover & mine rich eastern ring metal endlessly.", 0xFFC0C0C0),
                MapResourcePoint("gen2_res_3", "Rockwell Gardens Acid Crystal", "Crystal", 42.0f, 24.0f, "Mutagel & Crystal Nodes", "Beware Summoners inside Rockwell's Proliferation when mining crystal & Mutagel.", 0xFF80DEEA),
                MapResourcePoint("gen2_res_4", "Eden Waterfall Beaver Dams", "Beaver Dam", 58.0f, 72.0f, "Clear River Dams", "Peaceful Eden eastern rivers host dozens of Beaver Dams & Pearls.", 0xFF8D6E63),
                MapResourcePoint("gen2_res_5", "Oceanic Bottom Basin Oil & Pearls", "Silica Pearls", 65.0f, 68.0f, "Abyssal Hydro-Tubes", "Submerged deep trench in the Eden ring holds Silica & Black Pearls.", 0xFFE0E0E0),
                MapResourcePoint("gen2_res_6", "Space Black-Asteroid Obsidian", "Obsidian", 50.0f, 47.0f, "Cyan/Black Comet Cycle", "Mine Black Pearls & Obsidian straight from zero-G space rocks.", 0xFF37474F)
            )
            "lost_colony" -> listOf(
                MapResourcePoint("lc_res_1", "Arat Prime Cryo-Vault Element", "Element", 48.0f, 44.0f, "Corrupted Thrall Shards", "High-energy Element condensers deep within Lost King citadel vaults.", 0xFF00E5FF, "ASA Only"),
                MapResourcePoint("lc_res_2", "Glacial Bastion Pure Metal", "Metal", 28.0f, 38.0f, "Reinforced Iron Seams", "Frozen gothic cliffs hide massive high-purity metal veins.", 0xFFC0C0C0, "ASA Only"),
                MapResourcePoint("lc_res_3", "Frostfire Rift Obsidian", "Obsidian", 68.0f, 34.0f, "Geothermal Black Glass", "Steam vents cut through permafrost exposing rich obsidian & sulfur.", 0xFF37474F, "ASA Only"),
                MapResourcePoint("lc_res_4", "Permafrost Crystal Spires", "Crystal", 32.0f, 72.0f, "Ice-Locked Crystals", "Translucent blue crystal clusters prized for Lost Colony Tek gear.", 0xFF80DEEA, "ASA Only"),
                MapResourcePoint("lc_res_5", "Frozen Fjord Oil Seeps", "Oil", 76.0f, 66.0f, "Sub-Glacial Oil Pools", "Geothermal fissures keep deep oil pools unfrozen along coastal shelves.", 0xFF2E3440, "ASA Only"),
                MapResourcePoint("lc_res_6", "Hot Spring Basin Silica Pearls", "Silica Pearls", 55.0f, 60.0f, "Thermal River Clams", "Steaming mineral pools sustain clam beds inside the freezing expanse.", 0xFFE0E0E0, "ASA Only")
            )
            "ragnarok" -> listOf(
                MapResourcePoint("rag_res_1", "Highland & Beaver Lake Dams", "Beaver Dam", 24.0f, 72.0f, "Castoroides Paradise", "Both Hidden Pond & Highland streams overflow with Cementing Paste.", 0xFF8D6E63),
                MapResourcePoint("rag_res_2", "Volcano Caldera & Black Sand Obsidian", "Obsidian", 33.0f, 40.0f, "Endless Obsidian Plains", "Black volcanic beaches hold easily accessible obsidian and black pearls.", 0xFF37474F),
                MapResourcePoint("rag_res_3", "Triple Waterfall & Desert Metal", "Metal", 42.0f, 32.0f, "Pure Mountain Iron", "Massive iron veins along canyon ridges and Viking Bay mountain slopes.", 0xFFC0C0C0),
                MapResourcePoint("rag_res_4", "Snowy MurderSnow Crystal Caves", "Crystal", 38.0f, 55.0f, "Rich Crystal Pockets", "Huge crystal clusters inside waterfall caves and desert cliff overhangs.", 0xFF80DEEA),
                MapResourcePoint("rag_res_5", "Canyon & Tundra Oil Pumps", "Oil", 68.0f, 65.0f, "Desert & Snow Oil Pumps", "Place oil pumps across the Southwestern Desert and North-West icebergs.", 0xFF2E3440),
                MapResourcePoint("rag_res_6", "Viking Bay & Canyon Silica Pearls", "Silica Pearls", 22.0f, 32.0f, "Shallow & Shipwreck Clams", "Gather Silica Pearls right under the sunken Viking Bay shipwreck or canyon shallows.", 0xFFE0E0E0)
            )
            "valguero" -> listOf(
                MapResourcePoint("val_res_1", "White Cliffs Metal & Oil", "Metal", 65.0f, 75.0f, "Massive Metal Ridges", "Chalk plateaus overflow with metal, oil veins, and deinonychus nests.", 0xFFC0C0C0),
                MapResourcePoint("val_res_2", "Emerald Lake Beaver Dams", "Beaver Dam", 45.0f, 68.0f, "Beaver Island Chain", "Castoroides dams line the central island and Chalk Hills waterfalls.", 0xFF8D6E63),
                MapResourcePoint("val_res_3", "Aberration Emerald Trench Crystal", "Crystal", 36.0f, 52.0f, "Green & Blue Gem Caverns", "Descend into Valguero's subterranean Aberration cave for endless crystal & metal.", 0xFF80DEEA),
                MapResourcePoint("val_res_4", "Oil Cave & Chalk Pump Oil", "Oil", 78.0f, 70.0f, "Oil Jugs & Seep Pumps", "Dense oil veins scattered throughout the White Cliffs and icy northern ocean.", 0xFF2E3440),
                MapResourcePoint("val_res_5", "The Great Trench Obsidian", "Obsidian", 18.0f, 82.0f, "Fire/Ice Wyvern Trench", "Obsidian lines the lava rim of the northeastern Wyvern Gorge.", 0xFF37474F),
                MapResourcePoint("val_res_6", "Abyssal Underground Lake Pearls", "Silica Pearls", 50.0f, 55.0f, "Submerged Sea Pearls", "Dive into the central lake tunnel to reach the hidden underwater ocean pearl beds.", 0xFFE0E0E0)
            )
            "astraeos" -> listOf(
                MapResourcePoint("ast_res_1", "Olympian Summit Forge Metal", "Metal", 45.0f, 48.0f, "Massive Marble Veins", "Colossal mountain iron deposits surrounded by Spartan marble colonnades.", 0xFFC0C0C0, "ASA Only"),
                MapResourcePoint("ast_res_2", "Aegean Coral Archipelago Pearls", "Silica Pearls", 75.0f, 25.0f, "Sunlit Clam Lagoons", "Abundant Silica and Black Pearls inside sunken Greek amphora ruins.", 0xFFE0E0E0, "ASA Only"),
                MapResourcePoint("ast_res_3", "Colossus Crystal Peaks", "Crystal", 30.0f, 65.0f, "Pure Mythic Crystal", "Luminous crystal clusters flanking Mount Olympus cliffs.", 0xFF80DEEA, "ASA Only"),
                MapResourcePoint("ast_res_4", "Tartarus Volcanic Obsidian", "Obsidian", 18.0f, 74.0f, "Basalt Obsidian Fields", "Volcanic island forged from black glass, sulfur, and magma streams.", 0xFF37474F, "ASA Only"),
                MapResourcePoint("ast_res_5", "Therma Sea Trench Oil", "Oil", 64.0f, 78.0f, "Deep Marine Oil Nodes", "Rich petroleum vents along Aegean seabed trenches.", 0xFF2E3440, "ASA Only"),
                MapResourcePoint("ast_res_6", "River Arcadia Beaver Dams", "Beaver Dam", 55.0f, 42.0f, "Pastoral Castoroides", "Dense cementing paste dams near classical aqueduct rivers.", 0xFF8D6E63, "ASA Only"),
                MapResourcePoint("ast_res_7", "Hades Chasm Element Veins", "Element", 24.0f, 22.0f, "Glowing Chasm Shards", "Rare Element ore pockets inside Astraeos' volcanic underworld.", 0xFF9C27B0, "ASA Only")
            )
            "crystal_isles" -> listOf(
                MapResourcePoint("ci_res_1", "Eldritch Isle Floating Element", "Element", 32.0f, 76.0f, "Raw Element Shards!", "Harvest pure Element Shards directly from glowing cyan bubbles on the Eldritch Isle!", 0xFF9C27B0),
                MapResourcePoint("ci_res_2", "Desert & Ember Fall Metal", "Metal", 72.0f, 78.0f, "Mountain Ore Clusters", "Rich metal nodes cover the floating Blood/Ember Crystal Wyvern peaks.", 0xFFC0C0C0),
                MapResourcePoint("ci_res_3", "Crystal Forest Primal Crystal", "Crystal", 42.0f, 48.0f, "Pure & Primal Crystal", "Every colored crystal formation yields crystal + tame food for Crystal Wyverns.", 0xFF80DEEA),
                MapResourcePoint("ci_res_4", "Emberfall Magma Obsidian", "Obsidian", 68.0f, 84.0f, "Volcanic Obsidian Rim", "High-concentration obsidian along the Ember Wyvern volcanic trench.", 0xFF37474F),
                MapResourcePoint("ci_res_5", "Halcyon River Beaver Dams", "Beaver Dam", 54.0f, 38.0f, "Lush Valley Dams", "Dozens of Castoroides dams tucked inside crystal river valleys.", 0xFF8D6E63),
                MapResourcePoint("ci_res_6", "Water Bubble Sphere Pearls", "Silica Pearls", 40.0f, 65.0f, "Suspended Sky Spheres", "Floating water bubbles contain easy-to-gather Silica Pearls & Oil!", 0xFFE0E0E0)
            )
            "fjordur" -> listOf(
                MapResourcePoint("fjo_res_1", "Vannaland & Asgard Metal", "Metal", 40.0f, 50.0f, "Dense Realm Iron", "Both Vannaland peaks and Asgard plains hold massive iron deposits.", 0xFFC0C0C0),
                MapResourcePoint("fjo_res_2", "Jotunheim Permafrost Crystal", "Crystal", 70.0f, 30.0f, "Sub-Zero Crystal Ice", "Bring a Desmodus/Fjordhawk & max Fur Armor to mine Jotunheim crystal & polymer.", 0xFF80DEEA),
                MapResourcePoint("fjo_res_3", "Balheimr Magma Island Element", "Element", 88.0f, 85.0f, "Magma Trench & Bosses", "Farm Element Shards in Magmasaur caverns or defeat World Mini-Bosses (Beyla, Hati & Skoll).", 0xFFFF5722),
                MapResourcePoint("fjo_res_4", "Vanaheim Beaver Dams", "Beaver Dam", 32.0f, 58.0f, "Giant Nordic Dams", "Massive wooden dams clustered along Vanaheim and central Vannaland streams.", 0xFF8D6E63),
                MapResourcePoint("fjo_res_5", "Deep Space/Trench Abyssal Oil", "Oil", 62.0f, 24.0f, "Underwater Oil Pockets", "Abundant submerged oil veins along deep Nordic fjords.", 0xFF2E3440),
                MapResourcePoint("fjo_res_6", "Balheimr Obsidian Crags", "Obsidian", 82.0f, 78.0f, "Volcanic Obsidian Slabs", "Clean obsidian outcrops surrounding the Balheimr lava island.", 0xFF37474F)
            )
            "lost_island" -> listOf(
                MapResourcePoint("li_res_1", "Volcanic Crater Obsidian & Sulfur", "Obsidian", 22.0f, 62.0f, "High-Yield Magma Glass", "Active volcano rim lined with dense obsidian and crystal outcrops.", 0xFF37474F),
                MapResourcePoint("li_res_2", "Tumash Bay Metal Plateaus", "Metal", 48.0f, 54.0f, "Pristine Temple Iron", "Rich metal clusters throughout central rocky badlands and snowy peaks.", 0xFFC0C0C0),
                MapResourcePoint("li_res_3", "Central Redwood Beaver Dams", "Beaver Dam", 55.0f, 44.0f, "Massive Pond Dams", "Large beaver populations guard huge stacks of Cementing Paste.", 0xFF8D6E63),
                MapResourcePoint("li_res_4", "Shoola Desert Oil Wells", "Oil", 76.0f, 24.0f, "Desert Oil Pumps", "Scorching dunes contain oil seeps and oil-rich ocean bays.", 0xFF2E3440),
                MapResourcePoint("li_res_5", "Northern Trench Silica & Black Pearls", "Silica Pearls", 15.0f, 42.0f, "Deep Reef Clams", "High concentration of Black Pearls and Silica Pearls in deep sea canyons.", 0xFFE0E0E0),
                MapResourcePoint("li_res_6", "Crystal Grotto Spires", "Crystal", 38.0f, 34.0f, "Canyon Crystal Caves", "Walk-in caverns filled with harvestable crystal near Sinomacrops jungles.", 0xFF80DEEA)
            )
            "dragontopia" -> listOf(
                MapResourcePoint("drag_res_1", "Ashbloom Caldera Obsidian & Volcano Alchemy Crystals", "Obsidian", 78.0f, 78.0f, "SE Volcanic Glass & Volcano Crystals", "Dense obsidian slabs and Volcano Alchemy Crystals along Ashbloom Peaks molten rivers—essential for Pyraxus saddles & Lava Ward Potions.", 0xFF37474F, "ASA Only"),
                MapResourcePoint("drag_res_2", "Elemental Sanctum Element Veins & Catalysts", "Element", 50.0f, 49.0f, "Central Sanctum Shutdown Veins", "Monitor the central beacon for fleeting Energy Shutdowns to mine Element Veins, Potion Catalysts, and 75x Element Alchemy Crystals for Drathorak's Platform Saddle.", 0xFF9C27B0, "ASA Only"),
                MapResourcePoint("drag_res_3", "Stormspire & 6x Alchemy Crystal Matrix + Crystal Cacti Sap", "Crystal", 22.0f, 76.0f, "6x Alchemy Crystals & Fixed Cacti Sap", "Mine Grass (SW), Electric (NE), Glacier (NW), Volcano (SE), Element (Center) & Stone Army outpost Alchemy Crystals. Patch v102.5 fixed Crystal Cacti to yield Sap.", 0xFF80DEEA, "ASA Only"),
                MapResourcePoint("drag_res_4", "Golden Isles 2x Gold Ingot & Sky-Isle Metal Veins", "Metal", 64.0f, 58.0f, "2x Golden Isles & Sky Iron (v102.5)", "Patch v102.5 DOUBLED Golden Isle spawn frequency and Gold yields! Smelt Gold Ore 2:1 in Forges or 3:2 in Steam Forges for Lv.52–68 Dragon Saddles.", 0xFFC0C0C0, "ASA Only"),
                MapResourcePoint("drag_res_5", "Ashbloom Magmasaur Egg Nests & Geothermal Oil", "Oil", 75.0f, 82.0f, "v102.5 Magmasaur Nests & Airship Fuel", "Patch v102.5 added Magmasaur nests with eggs near Ashbloom Magmasaur spawns alongside geothermal oil & Potion Station fuels.", 0xFF2E3440, "ASA Only"),
                MapResourcePoint("drag_res_6", "Elder Tree Wilds Rockarrots & Hollow Beaver Dams", "Beaver Dam", 76.0f, 22.0f, "v102.5 Wild Rockarrots & Woodland Dams", "Patch v102.5 added wild Rockarrots to SW Elder Tree Wilds for Qilin taming! Clear Castoroides dams & hollow-tree roots for Paste & Grass Crystals.", 0xFF8D6E63, "ASA Only"),
                MapResourcePoint("drag_res_7", "Scarlet Frostlands Melt & Aquifer Silica Pearls", "Silica Pearls", 18.0f, 22.0f, "NW Glacial Melt Clams", "High-purity Silica Pearls gathered from NW Scarlet Frostlands melt pools—key material for Nanuqo, Lumina, Khoron & 200x Drathorak saddles.", 0xFFE0E0E0, "ASA Only"),
                MapResourcePoint("drag_res_8", "Scarlet Frostlands Kairuku & Ashbloom Mantis Polymer", "Polymer", 24.0f, 26.0f, "High-Yield Organic Polymer", "Harvest Kairuku along NW Scarlet Frostlands floes or Mantises on SE Ashbloom ridges for quick Organic Polymer without waiting for Obsidian crafts.", 0xFF00897B, "ASA Only")
            )
            else -> null
        }
    }

    fun getExplorerPoints(mapId: String): List<MapExplorerPoint>? {
        return when (mapId) {
            "the_island" -> listOf(
                MapExplorerPoint("isl_exp_1", "Helena Walker: Island Note #1", "Helena Note", 70.4f, 40.1f, null, "Raptor / Parasaur", "Helena: 'Day 1 on the Island. The ecology of this place defies all known logic. Cretaceous beasts coexisting alongside Pleistocene mammals.'"),
                MapExplorerPoint("isl_exp_2", "Lower South Cave", "Artifact Cave", 80.2f, 53.5f, "Artifact of the Hunter", "Baryonyx / Megalania", "Damp limestone cave teeming with Titanoboa & Megalania. Best starter cave."),
                MapExplorerPoint("isl_exp_3", "Central Cave (Chasm)", "Artifact Cave", 41.5f, 46.9f, "Artifact of the Clever", "Baryonyx / Thylacoleo", "Steep rocky canyon with Araneo, Onyc, and lethal pitfall drops."),
                MapExplorerPoint("isl_exp_4", "Swamp Cave (Redwoods)", "Artifact Cave", 62.7f, 37.3f, "Artifact of the Immune", "Megatherium (Gas Mask)", "Toxic spore atmosphere — Scuba/Gas Mask mandatory! Massive chitin & paste yield."),
                MapExplorerPoint("isl_exp_5", "Tek Cave & Overseer Ascent", "Tek Terminal", 42.8f, 39.2f, "Alpha Overseer Trophy", "Rex / Yuty / Carcha Army", "Inside the Volcano crater; requires Artifacts & Alpha trophies to ascend."),
                MapExplorerPoint("isl_exp_6", "Green Obelisk (Broodmother)", "Obelisk", 59.8f, 76.6f, null, "Megatherium / Rex", "Southeastern spire used to initiate Broodmother Lysrix boss encounters.")
            )
            "scorched_earth" -> listOf(
                MapExplorerPoint("se_exp_1", "Helena Walker: Desert Note #1", "Helena Note", 52.0f, 38.0f, null, "Morellatops", "Helena: 'A world without oceans. The sun is an executioner here.'"),
                MapExplorerPoint("se_exp_2", "Ruins of Nosti", "Artifact Cave", 78.5f, 75.6f, "Artifact of the Destroyer", "Thylacoleo / Direwolf", "Subterranean ruins of an ancient desert city swallowed by dunes."),
                MapExplorerPoint("se_exp_3", "Old Town Canyon Cave", "Artifact Cave", 28.5f, 29.0f, "Artifact of the Gatekeeper", "Megatherium", "Canyon labyrinth infested with Rubble Golems, Mantis & Arthropluera."),
                MapExplorerPoint("se_exp_4", "Grave of the Tyrants", "Artifact Cave", 58.6f, 47.7f, "Artifact of the Crag", "Baryonyx / Shadowmane", "Collapsed desert quarry overlooking World's Scar filled with Arthros."),
                MapExplorerPoint("se_exp_5", "Blue Obelisk (Manticore Oasis)", "Obelisk", 34.0f, 80.0f, null, "Fasolasuchus / Wyverns", "Scenic oasis monument guarding the Manticore tribute terminal.")
            )
            "the_center" -> listOf(
                MapExplorerPoint("tc_exp_1", "Floating Island Sanctuary", "Helena Note", 38.5f, 52.0f, null, "Argentavis / Pyromane", "Giant airborne plateau above the abyss — center point of this Ark."),
                MapExplorerPoint("tc_exp_2", "Jungle South Ice Palace", "Artifact Cave", 59.8f, 30.8f, "Artifact of the Massive & Clever", "Thylacoleo / Pyromane", "Two-part labyrinth descending into ancient subterranean lava halls."),
                MapExplorerPoint("tc_exp_3", "The North Ice Cave", "Artifact Cave", 18.7f, 29.7f, "Artifact of the Pack & Strong", "Procoptodon / Baryonyx", "Treacherous sub-zero cavern yielding twin boss Artifacts."),
                MapExplorerPoint("tc_exp_4", "Red Obelisk (Center Arena)", "Obelisk", 82.0f, 58.0f, null, "Rex / Megatherium", "Southern tribute obelisk launching the dual Broodmother + Megapithecus fight.")
            )
            "aberration" -> listOf(
                MapExplorerPoint("ab_exp_1", "Helena Walker: Broken Ark", "Helena Note", 48.0f, 27.0f, null, "Ravager / Yi Ling", "Helena: 'This Ark is broken. The sky itself burns like a furnace, forcing life underground.'"),
                MapExplorerPoint("ab_exp_2", "The Hidden Grotto", "Artifact Cave", 48.2f, 27.2f, "Artifact of the Shadows", "Rock Drake / Shadowmane", "Bioluminescent Blue Zone cave filled with Seekers & drowning currents."),
                MapExplorerPoint("ab_exp_3", "Element Vault Stalker Cave", "Artifact Cave", 89.2f, 51.0f, "Artifact of the Stalker", "Rock Drake (Hazard Suit)", "Radiation-soaked Red Zone tunnel guarded by Purlovia and Reaper Queens."),
                MapExplorerPoint("ab_exp_4", "Rockwell Elemental Terminal", "Tek Terminal", 45.2f, 52.8f, "Rockwell Prime Trophy", "Megalosaurus / Stego + Shotguns", "Found beneath the Element Falls inside the deepest abyssal spine.")
            )
            "extinction" -> listOf(
                MapExplorerPoint("ext_exp_1", "Helena Walker: Homo Deus Log", "Helena Note", 42.0f, 52.0f, null, "Enforcer / Dreadnoughtus", "Helena: 'Earth... What happened to you? The Element consumed everything.'"),
                MapExplorerPoint("ext_exp_2", "Ice Titan Cavern", "Artifact Cave", 20.3f, 61.4f, "Artifact of the Void", "Giganotosaurus / Carcha", "Sub-zero frozen tomb guarding the summoning terminal of the Ice Titan."),
                MapExplorerPoint("ext_exp_3", "Desert Titan Labyrinth", "Artifact Cave", 87.4f, 70.4f, "Artifact of the Chaos", "Rex / Dreadnoughtus", "Ancient subterranean aqueduct housing the Desert Titan tribute shrine."),
                MapExplorerPoint("ext_exp_4", "King Titan Terminal (Forbidden Zone)", "Tek Terminal", 8.0f, 47.0f, "Alpha King Titan Trophy", "Mega Mek + 3 Titans + Giga Army", "Final battleground atop corrupted Earth against the colossal King Titan.")
            )
            "genesis_1" -> listOf(
                MapExplorerPoint("gen1_exp_1", "HLN-A Bog Simulation Log", "Helena Note", 24.0f, 34.0f, null, "Bloodstalker", "HLN-A: 'Welcome to the Genesis simulation, survivor! Five extreme trials stand between you and the Colony Ship.'"),
                MapExplorerPoint("gen1_exp_2", "Volcano Magma Mission Cave", "Artifact Cave", 75.0f, 78.0f, "Volcano Magmasaur Eggs", "Bloodstalker / Ferox", "Scorching lava cavern overflowing with wild Magmasaurs protecting fertile eggs."),
                MapExplorerPoint("gen1_exp_3", "Corrupted Master Controller Arena", "Tek Terminal", 50.0f, 50.0f, "VR Master Controller Trophy", "Therizinos / Rexes + Tek Rifle", "Unlock by completing Simulation Missions via HLN-A radial wheel.")
            )
            "genesis_2" -> listOf(
                MapExplorerPoint("gen2_exp_1", "Santiago: Federation Colony Note", "Helena Note", 45.0f, 72.0f, null, "Tek Federation Suit / Shadowmane", "Santiago: 'This ship holds humanity's final gamble — if we can keep Rockwell out of the Eden ring.'"),
                MapExplorerPoint("gen2_exp_2", "Rockwell's Innards Acid Cavern", "Artifact Cave", 52.0f, 22.0f, "Mutagen Bulbs", "Shadowmane / Stryder", "Biomechanical heart inside the corrupted port ring; avoid acid pools & Summoners."),
                MapExplorerPoint("gen2_exp_3", "Rockwell Prime Mission Bridge", "Tek Terminal", 50.0f, 50.0f, "Alpha Rockwell Prime Trophy", "Exo-Mek + Shadowmanes", "Central bridge terminal leading to the climactic final boss of ARK 1.")
            )
            "lost_colony" -> listOf(
                MapExplorerPoint("lc_exp_1", "Helena / Mei-Yin: Arat Prime Log", "Helena Note", 44.0f, 48.0f, null, "Pyromane / Armadoggo", "Chronicles the aftermath of Extinction at Arat Prime, where the Lost King guards ancient dark Element vaults.", "ASA Only"),
                MapExplorerPoint("lc_exp_2", "Catacomb of the Lost King", "Artifact Cave", 62.0f, 41.0f, "Artifact of the Thrall", "Carcharodontosaurus / Direwolf", "Gothic underground fortress carved beneath frozen cliffs.", "ASA Only"),
                MapExplorerPoint("lc_exp_3", "Arat Prime Citadel Spire", "Obelisk", 30.0f, 50.0f, null, "Gigantoraptor / Wyvern", "Frozen orbital spire linking Earth's shattered moon relay to the Genesis Colony Ship.", "ASA Only")
            )
            "ragnarok" -> listOf(
                MapExplorerPoint("rag_exp_1", "Life's Labyrinth (Desert Dungeon)", "Artifact Cave", 51.6f, 77.5f, "Artifact of the Devious & Massive", "Raptor / Tek Armor", "Deadly trap puzzle dungeon featuring spike pits, riddles & sacrificing chambers."),
                MapExplorerPoint("rag_exp_2", "Iceworm Queen Cavern", "Artifact Cave", 30.9f, 37.8f, "Artifact of the Pack", "Thylacoleo / Pyro", "Sub-zero glacier maze guarded by aggressive Iceworms and the Iceworm Queen."),
                MapExplorerPoint("rag_exp_3", "Carnivorous Coast Lava Golem Cave", "Artifact Cave", 18.7f, 27.9f, "Artifact of the Hunter", "Grappling Hooks / Velonasaur", "Coastal cavern culminating in the Magma Elemental Lava Golem mini-boss."),
                MapExplorerPoint("rag_exp_4", "Blue Obelisk Tribute Summit", "Obelisk", 18.1f, 17.4f, null, "Rex / Therizinosaurus", "Coastal northern obelisk for initiating the Dragon & Manticore dual battle.")
            )
            "valguero" -> listOf(
                MapExplorerPoint("val_exp_1", "The Lair & Spider Cave", "Artifact Cave", 73.1f, 40.6f, "Artifact of the Crag & Skylord", "Baryonyx / Megatherium", "Massive multi-branching cave under the White Cliffs with toxic pools."),
                MapExplorerPoint("val_exp_2", "Lost Temple (Radiation Cave)", "Artifact Cave", 34.4f, 51.4f, "Artifact of the Gatekeeper & Strong", "Deinosuchus / Rock Drake", "Deep inside the Emerald Aberration biome; full Hazard gear recommended."),
                MapExplorerPoint("val_exp_3", "Emerald Lake Obelisk (Tri-Boss)", "Obelisk", 51.2f, 47.0f, null, "Rex / Deinonychus + Yuty", "Summons Dragon, Manticore & Megapithecus simultaneously in the Forsaken Arena.")
            )
            "astraeos" -> listOf(
                MapExplorerPoint("ast_exp_1", "Oracle's Marble Note #1", "Helena Note", 48.0f, 52.0f, null, "Pegasus / Ceratosaurus", "Mythos Log: 'The Builders fashioned this Aegean sanctuary after ancient Greece, carving Titans into Olympus itself.'", "ASA Only"),
                MapExplorerPoint("ast_exp_2", "Minos Labyrinth Cavern", "Artifact Cave", 36.4f, 44.2f, "Artifact of the Labyrinth", "Baryonyx / Shadowmane", "Subterranean marble maze filled with traps and guardian predators.", "ASA Only"),
                MapExplorerPoint("ast_exp_3", "Temple of Zeus Obelisk", "Obelisk", 45.0f, 48.0f, null, "Rex / Cyclops", "Summit monument towering over Mount Olympus for mythical boss tributes.", "ASA Only")
            )
            "crystal_isles" -> listOf(
                MapExplorerPoint("ci_exp_1", "Eldritch Swamp Cavern", "Artifact Cave", 26.8f, 67.4f, "Artifact of the Depths", "Crystal Wyvern / Baryonyx", "Floating root dungeon submerged beside glowing Eldritch pools."),
                MapExplorerPoint("ci_exp_2", "Apotheosis Floating Temple", "Obelisk", 59.8f, 56.2f, "Artifact of the Skylord", "Tropical Crystal Wyvern", "Floating sky-ruins leading into the Crystal Wyvern Queen boss arena.")
            )
            "fjordur" -> listOf(
                MapExplorerPoint("fjo_exp_1", "Runestone Lore Chamber", "Helena Note", 40.0f, 40.0f, null, "Desmodus / Andrewsarchus", "Lore: 'Ancient survivors etched 200 runestones across Midgard, Asgard, Jotunheim, and Vanaheim.'"),
                MapExplorerPoint("fjo_exp_2", "Mines of Moria Cavern", "Artifact Cave", 86.0f, 13.0f, "Artifact of the Clever", "Desmodus / Shadowmane", "Colossal underground dwarven bridge overlooking magma chasms."),
                MapExplorerPoint("fjo_exp_3", "Beyla's Hive & Fenrisulfr Portal", "Tek Terminal", 39.2f, 57.6f, "Artifact of the Strong & Fenrir", "Rex / Shadowmane / Megatherium", "Collect relics from Broodmother, Megapithecus & Dragon to challenge Fenrisulfr.")
            )
            "lost_island" -> listOf(
                MapExplorerPoint("li_exp_1", "Labyrinth of Tumash", "Artifact Cave", 59.5f, 38.4f, "Artifact of the Brutal & Cunning", "Dinopithecus / Sinomacrops", "Overgrown jungle temple filled with pressure traps and onyx swarms."),
                MapExplorerPoint("li_exp_2", "Caverns of the Dinopithecus King", "Obelisk", 38.2f, 60.4f, null, "Rex / Dinopithecus", "Ancient central ruins where boss tributes open the Dinopithecus King arena.")
            )
            "dragontopia" -> listOf(
                MapExplorerPoint("drag_exp_1", "Elder Tree Sanctuary & Dragon Horn Shrine", "Helena Note", 76.0f, 22.0f, null, "Silvanor / Zuffin / Qilin", "Colossal SW hollow-tree starter sanctuary where survivors harvest newly added v102.5 wild Rockarrots, build Sky Platforms, and craft Dragon Horns.", "ASA Only"),
                MapExplorerPoint("drag_exp_2", "Hollow Floating-Island Core, Underside Caves & Outpost Missions", "Artifact Cave", 78.0f, 76.0f, "Stone Alchemy Crystals & Dragon Scales", "Pyraxus / Khoron / Gargantar", "Underside caverns plus dynamic Stone Army Outposts (Fortress Assault, Free the Dragons, Wounded Rescue). Use the Outpost Mission Map item to reveal active raids.", "ASA Only"),
                MapExplorerPoint("drag_exp_3", "4 Elemental Runic Watchtowers & Sky Wind Currents", "Obelisk", 22.0f, 76.0f, "Watchtower Offerings (Silvanor / Vitryon / Nanuqo / Pyraxus)", "Lumina / Umbra / Qilin", "Fast-travel skyworld relays linked by cyan wind currents (use Watchtower Map to spot unlit towers; v102.5 blocks wild spawns on towers). Simplified offerings unlock Trials of Courage.", "ASA Only"),
                MapExplorerPoint("drag_exp_4", "Elemental Sanctum Dragon Altar (Drathorak Arena)", "Tek Terminal", 50.0f, 49.0f, "Drathorak Boss & Claim (Gamma Lv.55 → Alpha Lv.95)", "Flyers + Draconic Tek Sword", "Flyers-only central arena: break 3 stone armor plates with dragons, slash exposed crystal with Draconic Tek Sword. Rewards 100–750 Element & 25/50/75% (100% SP) Drathorak tame (20s teleport prep in v102.5).", "ASA Only")
            )
            else -> null
        }
    }

    fun getRegionZones(mapId: String): List<MapRegionZone>? {
        return when (mapId) {
            "the_island" -> listOf(
                MapRegionZone("isl_reg_1", "Southern Coast & Inlets", 82.0f, 45.0f, "24°C - 30°C", "Safe / Starter Zone", "Temperate Beaches & Shallows", "Mild climate, abundant dodos, moschops, and peaceful starter shallows.", 0xFF81C784),
                MapRegionZone("isl_reg_2", "Redwood Forest Canopy", 60.0f, 45.0f, "15°C - 22°C", "High Threat", "Colossal Redwoods & Deep Undergrowth", "Dense redwood woodland stalked by tree-climbing Thylacoleos and Terror Birds.", 0xFF8D6E63),
                MapRegionZone("isl_reg_3", "The Grand Hills", 38.0f, 52.0f, "8°C - 16°C", "High Threat", "Rugged Iron Mountains & Slopes", "Rich metal and obsidian deposits guarded by Argentavis, Sabertooths, and Rexes.", 0xFFB0BEC5),
                MapRegionZone("isl_reg_4", "Whitesky Peak & Glacier", 28.0f, 32.0f, "-18°C - 0°C", "Extreme Cold", "Glacial Peaks & Sub-zero Tundra", "Blizzards requiring heavy Fur Armor. Inhabited by Yutyrannus, Mammoths, and Direwolves.", 0xFF80DEEA),
                MapRegionZone("isl_reg_5", "The Volcano Caldera", 42.0f, 38.0f, "32°C - 45°C", "Extreme Heat", "Scorched Caldera & Lava Slags", "High-tier obsidian and metal core; leads directly to Tek Cave.", 0xFFFF7043)
            )
            "scorched_earth" -> listOf(
                MapRegionZone("se_reg_1", "The Great Dunes", 20.0f, 50.0f, "35°C - 50°C", "Extreme Heat", "Shifting Dunes & Sandstorms", "Home to Deathworms, Fasolasuchus, and sudden blinding sandstorms.", 0xFFFFB74D),
                MapRegionZone("se_reg_2", "World's Scar", 65.0f, 20.0f, "48°C - 65°C", "Lethal Hazard", "Volcanic Trench & Magma Fissure", "Dense nesting grounds of Fire, Lightning, and Poison Wyverns.", 0xFFD32F2F),
                MapRegionZone("se_reg_3", "The High Desert", 50.0f, 60.0f, "28°C - 38°C", "Moderate Threat", "Arid Plateaus & Red Canyons", "Rich oil seeps, Thorny Dragons, and Morellatops watering holes.", 0xFFD87D2A),
                MapRegionZone("se_reg_4", "The Oasis Valleys", 75.0f, 35.0f, "22°C - 28°C", "Safe Haven", "Freshwater Springs & Date Palms", "Vital life-saving water sources surrounded by lush desert palms (Oasisaur roosts in ASA).", 0xFF4CAF50)
            )
            "the_center" -> listOf(
                MapRegionZone("tc_reg_1", "The Floating Island", 40.0f, 52.0f, "12°C - 20°C", "High Threat", "Antigravity Floating Mass", "Towering airborne landmass with sheer drop-offs and ceiling crystal clusters.", 0xFF80CBC4),
                MapRegionZone("tc_reg_2", "Underground World", 50.0f, 62.0f, "18°C - 24°C", "Moderate Threat", "Subterranean Hollow & Miniature Sun", "Massive underground biome featuring prehistoric flora and bioluminescent caverns.", 0xFF4DD0E1),
                MapRegionZone("tc_reg_3", "Lava Biome (Half-Burnt Isle)", 18.0f, 60.0f, "40°C - 55°C", "Extreme Hazard", "Active Magma Basins & Charcoal Trees", "Teeming with aggressive Carnos, Rexes, Pyromanes (ASA) and Obsidian.", 0xFFFF5722),
                MapRegionZone("tc_reg_4", "Deep Sea Ocean Trench", 70.0f, 80.0f, "6°C - 12°C", "Aquatic Extreme", "Abyssal Mariana Shelf", "Submerged canyons patrolled by Shastasaurus (ASA), Tusoteuthis, and Mosas.", 0xFF00838F)
            )
            "aberration" -> listOf(
                MapRegionZone("ab_reg_1", "The Fertile Chamber (Green)", 35.0f, 60.0f, "16°C - 22°C", "Mild Threat", "Bioluminescent Moss & Giant Mushrooms", "Safest starter region with drinkable water and docile Bulbdogs.", 0xFF66BB6A),
                MapRegionZone("ab_reg_2", "The Bioluminescent Chamber (Blue)", 55.0f, 65.0f, "10°C - 18°C", "High Threat", "Luminous Flora & Nameless Shadows", "Charge Light pet mandatory to suppress aggressive Nameless swarms.", 0xFF29B6F6),
                MapRegionZone("ab_reg_3", "The Element Vault (Red)", 80.0f, 50.0f, "45°C - 70°C", "Lethal Radiation", "Liquid Element Falls & Reaper Nests", "Full Hazard Suit mandatory. Inhabited by wild Reaper Queens and Rock Drakes.", 0xFFAB47BC),
                MapRegionZone("ab_reg_4", "The Surface (Night Only)", 25.0f, 25.0f, "-10°C / +150°C", "Day: Fatal | Night: High", "Scorched Glass Surface", "Daytime incinerates everything. Night allows surface beacon and drop farming.", 0xFFFF7043)
            )
            "extinction" -> listOf(
                MapRegionZone("ext_reg_1", "Sanctuary City Ruins", 50.0f, 50.0f, "20°C - 26°C", "Safe Haven", "Tek Monolithic Ruins", "Enforcer and Scout patrol zones with safe non-corrupted wildlife.", 0xFF00B4D8),
                MapRegionZone("ext_reg_2", "The Corrupted Wasteland", 60.0f, 70.0f, "28°C - 42°C", "High Threat", "Corrupted Element Desolation", "Meteor strikes, OSD drops, and roving packs of corrupted predators.", 0xFFE91E63),
                MapRegionZone("ext_reg_3", "The Sunken Forest", 15.0f, 20.0f, "18°C - 22°C", "Tranquil Oasis", "Subterranean Eden", "Peaceful subterranean biosphere below the corrupted surface; home to Gachas.", 0xFF4CAF50),
                MapRegionZone("ext_reg_4", "Snow & Desert Proto-ARKs", 22.0f, 68.0f, "-15°C / +38°C", "Severe Weather", "Climate Simulation Domes", "Contains Snow Owls, Managarmrs, Velonasaurs & Dreadnoughtus.", 0xFF80DEEA)
            )
            "genesis_1" -> listOf(
                MapRegionZone("gen1_reg_1", "The Bog Simulation", 28.0f, 28.0f, "26°C - 34°C", "High Threat", "Fetid Canopy & Insect Swarms", "Towering mangrove trees stalked by Bloodstalkers & Insect Swarms.", 0xFF558B2F),
                MapRegionZone("gen1_reg_2", "The Arctic Simulation", 24.0f, 74.0f, "-25°C - -5°C", "Extreme Cold", "Avalanche Glaciers & Frozen Lakes", "Home to Ferox herds, Avalanches, and high-tier Fur survival.", 0xFF80DEEA),
                MapRegionZone("gen1_reg_3", "The Ocean Islands", 68.0f, 25.0f, "16°C - 24°C", "Moderate Threat", "Columnar Archipelago & Whirlpools", "Expansive seas home to Megachelon giant reef turtles & X-Mosas.", 0xFF00838F),
                MapRegionZone("gen1_reg_4", "The Lunar Biome (Space)", 50.0f, 50.0f, "-50°C / +85°C", "Zero-G / Radiation", "Shattered Asteroids & Element Wells", "Low gravity leaps & deadly cosmic solar radiation; home to Astrocetus.", 0xFF7E57C2)
            )
            "genesis_2" -> listOf(
                MapRegionZone("gen2_reg_1", "Eden Colony Ring (Starboard)", 48.0f, 76.0f, "20°C - 26°C", "Starter / Moderate", "Terraced Gardens & Tek Rivers", "Scenic sunlit pastures where Maewings, Stryders & Voidwyrms fly.", 0xFF66BB6A),
                MapRegionZone("gen2_reg_2", "Rockwell's Garden (Port)", 48.0f, 24.0f, "24°C - 35°C", "Extreme Bio-Hazard", "Corrupted Flesh Tendrils & Acid", "Mutated biosphere infested by Shadowmanes, Noglins & R-Reapers.", 0xFFAB47BC),
                MapRegionZone("gen2_reg_3", "Central Zero-G Space Bridge", 50.0f, 50.0f, "-30°C", "Vacuum / Zero-G", "Warp Hyperspace Asteroid Corridor", "Shifts asteroid resource compositions every in-game night cycle.", 0xFF00B4D8)
            )
            "lost_colony" -> listOf(
                MapRegionZone("lc_reg_1", "Arat Prime Frost Citadel", 28.0f, 44.0f, "-15°C - -2°C", "Extreme Cold / Gothic", "Frozen Bastion & Spires", "Seat of the Lost King overlooking orbital drop relays and frozen moats.", 0xFF00E5FF, "ASA Only"),
                MapRegionZone("lc_reg_2", "Terraforming Bio-Dome Gamma", 52.0f, 58.0f, "18°C - 24°C", "Moderate Threat", "Overgrown Artificial Jungle", "Glass-roofed biosphere preserving greenery amid nuclear winter.", 0xFF4CAF50, "ASA Only"),
                MapRegionZone("lc_reg_3", "Elemental Reactor Trench", 72.0f, 38.0f, "38°C - 55°C", "Radiation / High Threat", "Geothermal Element Caverns", "Deep fissures lit by molten Element conduits and thrall patrols.", 0xFF9C27B0, "ASA Only")
            )
            "ragnarok" -> listOf(
                MapRegionZone("rag_reg_1", "Viking Bay & Highlands", 22.0f, 32.0f, "14°C - 22°C", "Starter / Moderate", "Lush Fjords & Open Grasslands", "Scenic coastal bay and wide green pastures rich in Mutton & Equus.", 0xFF66BB6A),
                MapRegionZone("rag_reg_2", "The MurderSnow Tundra", 44.0f, 52.0f, "-32°C - -10°C", "Lethal Cold", "Sub-Zero Glacial Plateau", "Severe frostbite zone requiring top-tier Fur Armor and Otters.", 0xFF80DEEA),
                MapRegionZone("rag_reg_3", "Volcano & Wyvern Scar", 32.0f, 44.0f, "36°C - 54°C", "Extreme Heat", "Basalt Caldera & Sulfur Fissures", "Dense magma flows where Fire, Ice, and Lightning Wyverns nest.", 0xFFFF5722),
                MapRegionZone("rag_reg_4", "Southwestern Red Desert", 72.0f, 68.0f, "34°C - 48°C", "High Threat", "Dunes, Oasis & Canyon Oasis", "Sprawling arid wasteland with Oil Pumps, Rock Golems & Deathworms.", 0xFFFFB74D)
            )
            "valguero" -> listOf(
                MapRegionZone("val_reg_1", "The White Cliffs", 65.0f, 75.0f, "20°C - 28°C", "Moderate Threat", "Chalk Terraces & Mesas", "Dramatic limestone bluffs home to Deinonychus nests & Rich Metal.", 0xFFB0BEC5),
                MapRegionZone("val_reg_2", "Emerald Trench (Underground)", 36.0f, 52.0f, "16°C - 26°C", "Radiation Hazard", "Subterranean Aberration Forest", "Self-contained glowing underground biome featuring Ravagers & Karkinos.", 0xFF00ACC1),
                MapRegionZone("val_reg_3", "Northern Wyvern & Ice Gorge", 18.0f, 82.0f, "-12°C / +42°C", "Extreme Hazard", "Split Ice & Fire Gorge", "Ice Wyverns roost beside the trench mouth; Fire Wyverns inside deep magma tunnels.", 0xFFFF7043)
            )
            "astraeos" -> listOf(
                MapRegionZone("ast_reg_1", "Mount Olympus & Citadels", 44.0f, 48.0f, "8°C - 18°C", "High Threat", "Alpine Marble Peaks", "Monolithic Greco-Roman temples perched high above Mediterranean valleys.", 0xFF3F51B5, "ASA Only"),
                MapRegionZone("ast_reg_2", "Spartan Olive Plains", 62.0f, 36.0f, "22°C - 30°C", "Safe / Moderate", "Sunlit Meadows & Groves", "Pastoral hills and golden coastlines ideal for starter bases.", 0xFF81C784, "ASA Only"),
                MapRegionZone("ast_reg_3", "Tartarus Volcanic Wastes", 18.0f, 74.0f, "42°C - 58°C", "Lethal Hazard", "Magma Calderas & Black Rock", "Volcanic island harboring mythical fire beasts and obsidian veins.", 0xFFD84315, "ASA Only")
            )
            "crystal_isles" -> listOf(
                MapRegionZone("ci_reg_1", "Crystal Woods & White Shoals", 52.0f, 32.0f, "20°C - 26°C", "Safe / Starter", "Tropical Crystalline Shores", "Colorful beaches where Tropical Crystal Wyverns can be passively tamed.", 0xFF80DEEA),
                MapRegionZone("ci_reg_2", "The Floating Islands", 54.0f, 58.0f, "14°C - 22°C", "High Altitude", "Sky Archipelago & Waterfalls", "Multi-tiered airborne rock spires requiring flyers or grappling hooks.", 0xFF8E24AA),
                MapRegionZone("ci_reg_3", "Eldritch Isle", 30.0f, 76.0f, "16°C - 24°C", "Extreme Predator", "Dark Glowing Element Isles", "Deadly island pulsing with Element bubbles & aggressive apex carnivores.", 0xFF7B1FA2)
            )
            "fjordur" -> listOf(
                MapRegionZone("fjo_reg_1", "Vannaland (Midgard)", 48.0f, 48.0f, "8°C - 18°C", "Moderate Threat", "Nordic Fjords & Pine Ridges", "Main survival archipelago containing the Realm Portal Chamber.", 0xFF1976D2),
                MapRegionZone("fjo_reg_2", "Asgard Realm", 40.0f, 52.0f, "16°C - 24°C", "High Threat", "Golden Fields & Void Canyons", "Accessible via Portal Room; home to Shadowmanes & Rock Drake trenches.", 0xFFFFB300),
                MapRegionZone("fjo_reg_3", "Jotunheim Glacier", 72.0f, 30.0f, "-38°C - -15°C", "Lethal Frost", "Sub-Zero Ice Wasteland", "Coldest zone in ARK; required to challenge Steinbjorn & mine Jotun crystal.", 0xFF80DEEA)
            )
            "lost_island" -> listOf(
                MapRegionZone("li_reg_1", "Tumash Jungle & Ancient Ruins", 52.0f, 46.0f, "22°C - 30°C", "Moderate Threat", "Overgrown Rain Forest", "Home to Sinomacrops & Dinopithecus colonies nestled inside ruined temples.", 0xFF2E7D32),
                MapRegionZone("li_reg_2", "Northern Volcano & Ash Peaks", 22.0f, 62.0f, "38°C - 55°C", "Extreme Heat", "Basalt Craters & Amarga Ridge", "Volcanic foothills where Amargasaurus graze amid extreme heat and snow borders.", 0xFFFF5722),
                MapRegionZone("li_reg_3", "Shoola Desert", 76.0f, 24.0f, "34°C - 48°C", "High Heat", "Arid Mesa & Oasis", "Southwestern desert packed with Wyvern nests, Oil Wells & Mantis.", 0xFFD87D2A)
            )
            "dragontopia" -> listOf(
                MapRegionZone("drag_reg_1", "Elder Tree Wilds (SW)", 76.0f, 22.0f, "16°C - 24°C", "Starter / Moderate", "Blue-Veined Canopy & Hollow Tree Sanctuary", "Southwestern starter archipelago (Lat 60–88, Lon 10–40) framing the colossal hollow tree; home to Silvanor, Qilin, Zuffin, and v102.5 wild Rockarrots.", 0xFF2E7D32, "ASA Only"),
                MapRegionZone("drag_reg_2", "Stormspire Crags (NE)", 22.0f, 76.0f, "10°C - 18°C", "High Threat", "Black-Stone Crags & Amber Lightning Groves", "Northeastern highlands (Lat 15–35, Lon 56–90) filled with golden crystals, weathered castles, Electric Watchtowers, Vitryon, and Umbra/Lumina.", 0xFFFFB300, "ASA Only"),
                MapRegionZone("drag_reg_3", "Scarlet Frostlands (NW)", 18.0f, 22.0f, "-24°C - -4°C", "Extreme Cold", "Crimson Flora & Blue Ice Spires", "Northwestern glacier (Lat 8–32, Lon 10–45) where crimson trees meet blue ice chasms hunted by Nanuqo; wild spawns boosted in Patch v102.5.", 0xFF00ACC1, "ASA Only"),
                MapRegionZone("drag_reg_4", "Ashbloom Peaks (SE)", 78.0f, 78.0f, "42°C - 58°C", "Lethal Heat", "Volcanic Caldera & Scarlet Crystals", "Southeastern volcanic peaks (Lat 64–86, Lon 70–90) split by lava rivers with boosted v102.5 spawns, Magmasaur egg nests, Crystal Cacti Sap, Pyraxus & Gargantar.", 0xFFFF5722, "ASA Only"),
                MapRegionZone("drag_reg_5", "Elemental Sanctum (Center)", 50.0f, 49.0f, "12°C - 36°C", "Extreme Boss Hazard", "Corrupted Skyworld Apex Citadel", "Central purple apex (Lat 40–58, Lon 42–58) triggering Energy Shutdowns for Element Veins, Xeranox hunts, and Drathorak Arena; Void spawns halved in v102.5.", 0xFF7E57C2, "ASA Only"),
                MapRegionZone("drag_reg_6", "Golden Isles & Skyways", 64.0f, 58.0f, "18°C - 26°C", "High Threat", "Drifting Gold Treasure Islands", "Temporary open-sky islands with 2x spawn rate and 2x Gold harvesting yields in Patch v102.5, high-tier BPs, and Zuffin across all biomes.", 0xFFFFD54F, "ASA Only")
            )
            else -> null
        }
    }

    fun getTelemetry(mapId: String): ArkMapTelemetry? {
        return when (mapId) {
            "the_island" -> ArkMapTelemetry("the_island", "48 km²", "Story Launch Map", "ASA Launch Core + UE5 Overhaul", 122, 11, 3, "Broodmother, Megapithecus, Dragon, Overseer", "ASA adds Rhyniognatha, Gigantoraptor, Fasolasuchus-adjacent terrain cliffs, upgraded Underwater Caves & volumetric clouds.")
            "scorched_earth" -> ArkMapTelemetry("scorched_earth", "48 km²", "Story DLC #1", "ASA Canon DLC + Bob's Tall Tales", 98, 3, 3, "Manticore", "ASA introduces Fasolasuchus, Oasisaur, Train Tracks, Windmill mechanics, and redesigned sandstorms.")
            "the_center" -> ArkMapTelemetry("the_center", "70 km²", "Official Free DLC", "ASA Rebuilt UE5 Expansion", 0, 6, 3, "Broodmother + Megapithecus", "ASA adds Shastasaurus, Pyromane in Lava Island, dramatic ocean floor trenches, and marble ruins.")
            "aberration" -> ArkMapTelemetry("aberration", "52 km²", "Story DLC #2", "ASA Canon DLC + Bob's Tall Tales", 110, 3, 3, "Rockwell", "ASA adds Yi Ling, Cosmo, Steampunk Forge/Airships, and brighter bioluminescent foliage.")
            "extinction" -> ArkMapTelemetry("extinction", "52 km²", "Story DLC #3", "ASA Canon DLC + Wasteland War", 104, 3, 4, "Forest, Ice, Desert & King Titan", "ASA adds Dreadnoughtus, Armadoggo, BattleRig vehicles, and expanded Sanctuary ruins.")
            "genesis_1" -> ArkMapTelemetry("genesis_1", "5 Separate Biomes", "Season Pass Part 1", "ASA Story Expansion", 45, 5, 5, "Corrupted Master Controller", "5 teleported simulation zones; HLN-A Hexagon shop and 170+ Missions.")
            "genesis_2" -> ArkMapTelemetry("genesis_2", "144+ km²", "Season Pass Finale", "ASA Upcoming (ASE Active)", 42, 3, 2, "Rockwell Prime", "Two-ring colony starship with shifting Zero-G Space asteroids and Federation Exo-Suit.")
            "lost_colony" -> ArkMapTelemetry("lost_colony", "68 km²", "N/A (ASA Exclusive)", "ASA Official Story Expansion", 64, 4, 3, "The Lost King / Arat Citadels", "ASA Official DLC set at Arat Prime connecting Extinction's conclusion directly to Genesis.")
            "ragnarok" -> ArkMapTelemetry("ragnarok", "144 km²", "Official Free DLC", "ASA Expanded Edition", 0, 5, 3, "Dragon + Manticore", "Combines The Island + Scorched Earth biomes, Griffins, Ice Wyverns, and massive Castle ruins.")
            "valguero" -> ArkMapTelemetry("valguero", "81 km²", "Official Free DLC", "ASA Official Expansion", 0, 3, 3, "Dragon + Manticore + Megapithecus", "Famous for White Cliffs, Deinonychus nests, and a built-in underground Aberration trench.")
            "astraeos" -> ArkMapTelemetry("astraeos", "264 km²", "Mod Origins (ASE/ASA)", "Official ASA Partner DLC", 30, 4, 3, "Mythical Titans & Cyclops Arena", "Massive Greco-Roman expansion featuring Mount Olympus, Spartan plains, and Mediterranean islands.")
            "crystal_isles" -> ArkMapTelemetry("crystal_isles", "150 km²", "Official Free DLC", "ASA Upcoming (ASE Active)", 0, 3, 3, "Crystal Wyvern Queen", "Three passive-tame Crystal Wyvern variants, Floating Isles & Eldritch Element Nodes.")
            "fjordur" -> ArkMapTelemetry("fjordur", "140 km²", "Official Free DLC", "ASA Realm (ASE Active)", 200, 7, 3, "Beyla, Hati/Skoll, Steinbjorn, Fenrisulfr", "Multi-realm Norse expansion (Midgard, Asgard, Jotunheim, Vanaheim) with Desmodus & Andrew.")
            "lost_island" -> ArkMapTelemetry("lost_island", "150 km²", "Official Free DLC", "ASA Realm (ASE Active)", 0, 4, 3, "Dinopithecus King", "Ancient jungles & snow peaks introducing Sinomacrops glider pets & Amargasaurus.")
            "dragontopia" -> ArkMapTelemetry("dragontopia", "53.7 km Span (Dragontopia_WP)", "N/A (ASA Official DLC)", "ASA Official Skyworld Expansion (Patch v102.5)", 36, 5, 6, "Drathorak Dragon Altar (Flyers Only • Lv.55/70/95 • 25/50/75% & 100% SP Drop)", "Updated v102.5: 2x Golden Isles & Gold yields, Watchtower Map & Outpost Mission Map, no wild spawns on Watchtowers, Elder Tree Rockarrots, Crystal Cacti Sap, Magmasaur egg nests, Zuffin in all biomes, free Dragon Sprint, 1 SP Dive, 5 SP Qilin flight, 6-min Xeranox/Khoron/Vitryon trials, and 20s Drathorak teleport prep.")
            else -> null
        }
    }
}
