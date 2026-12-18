package com.example.data

/**
 * Spatially mapped spawn locations and authentic GPS coordinates for Ark dinosaurs across
 * all 15 Official/DLC maps and 20 Custom community maps from ASE to ASA.
 */
object DinosaurMapSpawnCatalog {

    fun getSpawnsForMap(creatureId: String, mapId: String, creatureDiet: String, creatureName: String): List<SpawnRegion> {
        val id = creatureId.lowercase()
        val diet = creatureDiet.lowercase()

        return when (mapId.lowercase()) {
            "the_island" -> getIslandSpawns(id, diet, creatureName)
            "scorched_earth" -> getScorchedEarthSpawns(id, diet, creatureName)
            "the_center" -> getTheCenterSpawns(id, diet, creatureName)
            "aberration" -> getAberrationSpawns(id, diet, creatureName)
            "extinction" -> getExtinctionSpawns(id, diet, creatureName)
            "ragnarok" -> getRagnarokSpawns(id, diet, creatureName)
            "valguero" -> getValgueroSpawns(id, diet, creatureName)
            "genesis_1" -> getGenesis1Spawns(id, diet, creatureName)
            "crystal_isles" -> getCrystalIslesSpawns(id, diet, creatureName)
            "genesis_2" -> getGenesis2Spawns(id, diet, creatureName)
            "lost_island" -> getLostIslandSpawns(id, diet, creatureName)
            "fjordur", "fjordor" -> getFjordurSpawns(id, diet, creatureName)
            "astraeos" -> getAstraeosSpawns(id, diet, creatureName)
            "lost_colony" -> getLostColonySpawns(id, diet, creatureName)
            "dragontopia" -> getDragontopiaSpawns(id, diet, creatureName)
            else -> CustomMapSpawnCatalog.getSpawnsForCustomMap(mapId, id, diet, creatureName)
        }
    }

    private fun spawn(
        id: String,
        mapId: String,
        regionName: String,
        lat: Float,
        lon: Float,
        density: SpawnDensity,
        rarity: String,
        biome: String,
        danger: String,
        tip: String
    ): SpawnRegion {
        return SpawnRegion(
            id = id,
            mapId = mapId,
            regionName = regionName,
            normalizedX = (lon / 100f).coerceIn(0.05f, 0.95f),
            normalizedY = (lat / 100f).coerceIn(0.05f, 0.95f),
            density = density,
            rarityText = rarity,
            latitude = lat,
            longitude = lon,
            biome = biome,
            dangerLevel = danger,
            survivorTip = tip
        )
    }

    // ==========================================
    // 1. THE ISLAND
    // ==========================================
    private fun getIslandSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            // Carcharodontosaurus & Giganotosaurus
            id.contains("carcha") || id.contains("giga") -> listOf(
                spawn("isl_carcha_1", "the_island", "Whitesky Peak (Snow Mountain)", 28.5f, 24.2f, SpawnDensity.RARE, "Very Rare Apex", "Glacial Summit", "Extreme Danger", "Spotted hunting Mammoth herds on northern snow slopes. Bring metal behemoth gates to trap."),
                spawn("isl_carcha_2", "the_island", "The Volcano (Northern Rim)", 42.1f, 37.4f, SpawnDensity.RARE, "Summit Apex", "Volcanic Ridge", "Extreme Danger", "Patrols around the caldera edge. High torpor pool requires multiple rifles or harpoon nets."),
                spawn("isl_carcha_3", "the_island", "Far's Peak (North-East Mount)", 34.0f, 84.0f, SpawnDensity.RARE, "Eastern Summit", "Alpine Peak", "Extreme Threat", "Frequently wanders down into the coastal river mouth to attack Brontos."),
                spawn("isl_carcha_4", "the_island", "Frozen Tooth (Central Alpine)", 35.2f, 57.6f, SpawnDensity.RARE, "Alpine Crag", "Sub-Zero Crag", "High Threat", "Scout the valleys between the peaks before dismounting.")
            )
            // Tyrannosaurus Rex & Paleo Rex
            id.contains("rex") -> listOf(
                spawn("isl_rex_1", "the_island", "Carno Island (Dead Island)", 18.2f, 83.5f, SpawnDensity.VERY_HIGH, "Apex Density", "North-East Island", "Extreme Danger", "Teeming with Alpha predators. Scout from a high cliff before landing."),
                spawn("isl_rex_2", "the_island", "The Volcano & Grand Hills", 42.1f, 37.4f, SpawnDensity.HIGH, "Alpine Spawns", "Volcanic Slopes", "High Danger", "Spotted hunting along sulfur trails; easy to trap in open terrain."),
                spawn("isl_rex_3", "the_island", "Western Coastline Plains", 53.0f, 16.5f, SpawnDensity.MEDIUM, "Shore Patrols", "Coastal Plains", "Moderate Danger", "Ideal flat zone for trapping with stone dinosaur gateways.")
            )
            // Argentavis
            id.contains("argentavis") || id.contains("argy") -> listOf(
                spawn("isl_argy_1", "the_island", "Whitesky Peak & Winter's Mouth", 29.8f, 28.5f, SpawnDensity.VERY_HIGH, "Flock Density", "Snow Mountain", "Freezing / High", "Argentavis rule the frozen skies. Bring warm fur armor."),
                spawn("isl_argy_2", "the_island", "Volcano Crater Perch", 41.5f, 39.0f, SpawnDensity.HIGH, "Continuous Patrols", "Central Crater", "High Danger", "Lure down into a taming cage with raw mutton."),
                spawn("isl_argy_3", "the_island", "Far's Peak Eastern Ridge", 34.2f, 83.0f, SpawnDensity.HIGH, "Cliff Roosts", "East Alpine", "Cold Threat", "Abundant flocking near metal nodes.")
            )
            // Ankylosaurus & Doedicurus
            id.contains("ankyl") || id.contains("doedic") -> listOf(
                spawn("isl_ank_1", "the_island", "The Volcano Slopes", 43.1f, 39.2f, SpawnDensity.VERY_HIGH, "Ore Grazers", "Volcanic Crag", "High Hazard", "Harvests pure metal ore; tame near mountain base."),
                spawn("isl_ank_2", "the_island", "Herbivore Island (South Haven)", 85.0f, 82.5f, SpawnDensity.HIGH, "Sanctuary Island", "South-East Island", "Safe Haven", "No carnivores spawn here. Safest early-game mining dinosaur taming area."),
                spawn("isl_ank_3", "the_island", "Weathertop & Footpaw Ridge", 74.0f, 34.0f, SpawnDensity.MEDIUM, "Southern Hills", "Coastal Ridge", "Low Threat", "Easily knocked out with regular tranquilizer arrows.")
            )
            // Therizinosaurus
            id.contains("theriz") -> listOf(
                spawn("isl_theri_1", "the_island", "The Footpaw River Flats", 72.0f, 35.0f, SpawnDensity.HIGH, "Jungle Boundary", "River Savannah", "Lethal Claws", "Known as the 'Tickle Monster'. Massive damage shreds flak armor; keep distance."),
                spawn("isl_theri_2", "the_island", "Western Coast Jungle", 55.0f, 18.0f, SpawnDensity.HIGH, "Coastal Woods", "Coast Jungle", "High Danger", "Requires high torpor maintenance; pack plenty of narcotics or biotoxin."),
                spawn("isl_theri_3", "the_island", "Cragg's Island Perimeter", 82.0f, 20.0f, SpawnDensity.MEDIUM, "Estuary Woods", "Southern Isle", "Moderate", "Isolated spawns allow safe kiting from rafts.")
            )
            // Gigantoraptor
            id.contains("gigantoraptor") -> listOf(
                spawn("isl_grapt_1", "the_island", "Western Plains Feather Glade", 58.5f, 22.0f, SpawnDensity.MEDIUM, "Nesting Territory", "Savannah Plains", "Maternal Defense", "Sneak into the nest while mother is distracted by fertilized eggs to tame chicks."),
                spawn("isl_grapt_2", "the_island", "Southern Jungle Glades", 68.0f, 50.0f, SpawnDensity.MEDIUM, "River Woods", "Inland Jungle", "High Threat", "Protect the nest from wandering Dilophosaurs and Raptors.")
            )
            // Ceratosaurus (Additions Ascended)
            id.contains("cerato") -> listOf(
                spawn("isl_cerato_1", "the_island", "Redwood Forest Outer Perimeter", 62.0f, 48.0f, SpawnDensity.HIGH, "Venomous Stalkers", "Redwood Boundary", "Venom Hazard", "Inflicts hemorrhagic venom. Feed Ceratosaurus venom cocktail to tame."),
                spawn("isl_cerato_2", "the_island", "Western Coast Plains", 52.0f, 18.0f, SpawnDensity.HIGH, "Coastal Patrol", "Coast Plains", "High Threat", "Fast sprint speed; trap with bear traps or heavy gates.")
            )
            // Deinosuchus (Additions Ascended)
            id.contains("deinosuch") -> listOf(
                spawn("isl_deino_1", "the_island", "The Writhing Swamps (Central Delta)", 64.0f, 54.0f, SpawnDensity.VERY_HIGH, "Colossal Apex Croc", "Swamp Bayou", "Giga Bite Threat", "Massive jaws capable of crushing armor. Wait for its gaping mouth basking animation to feed."),
                spawn("isl_deino_2", "the_island", "Southern River Estuary", 78.0f, 46.0f, SpawnDensity.HIGH, "River Apex", "Southern River", "High Hazard", "Can ambush survivors wading in shallow waters.")
            )
            // Brachiosaurus (Additions Ascended)
            id.contains("brachio") -> listOf(
                spawn("isl_brachio_1", "the_island", "Western Open Plains", 56.0f, 24.0f, SpawnDensity.HIGH, "Towering Titan", "Savannah Plains", "Stomp Hazard", "Shoot its hind legs while rearing to make it collapse for knockout."),
                spawn("isl_brachio_2", "the_island", "The Footpaw Meadow Basin", 74.0f, 38.0f, SpawnDensity.HIGH, "Gentle Giant", "Coastal Meadow", "Massive Trample", "Enormous carry weight and tree-clearing harvest capacity.")
            )
            // Archelon & Xiphactinus (Additions Ascended Aquatic)
            id.contains("archelon") -> listOf(
                spawn("isl_arch_1", "the_island", "Southern Islets Coral Shallows", 86.0f, 50.0f, SpawnDensity.HIGH, "Pelagic Sea Turtle", "Coral Reefs", "Peaceful", "Feeds passively on Cnidaria jellyfish; produces superior sushi and organic paste."),
                spawn("isl_arch_2", "the_island", "Western Shoreline Reefs", 60.0f, 12.0f, SpawnDensity.MEDIUM, "Coastal Shallows", "Coast Waters", "Low Threat", "Immune to jellyfish stings; ideal underwater mount.")
            )
            id.contains("xiphact") -> listOf(
                spawn("isl_xiph_1", "the_island", "Southern Ocean Abyss", 92.0f, 45.0f, SpawnDensity.VERY_HIGH, "Frenzied Deep Sea Fish", "Deep Ocean", "Feeding Frenzy", "Pack hunters with ferocious bite. Inflicts bleed in open sea waters."),
                spawn("isl_xiph_2", "the_island", "Northern Frozen Pelagic Waters", 12.0f, 30.0f, SpawnDensity.HIGH, "Frigid Pelagic Predators", "Sub-Zero Ocean", "Extreme Cold", "Can jump out of water to grab beach survivors.")
            )
            // Rhyniognatha
            id.contains("rhynio") -> listOf(
                spawn("isl_rhyn_1", "the_island", "The Writhing Swamps (Central River)", 63.4f, 56.1f, SpawnDensity.RARE, "Rare Aerial Titan", "Swamp Bayou", "Extreme Hazard", "Fires resin missiles; use large pheromone-baited tames to induce pregnancy.")
            )
            // Spino & Baryonyx
            id.contains("spino") || id.contains("bary") -> listOf(
                spawn("isl_spino_1", "the_island", "Southern River Delta & Marsh", 73.0f, 44.5f, SpawnDensity.HIGH, "River Basin Apex", "Freshwater River", "Hydration Threat", "Gains 15% speed and damage hydration buff in water. Lure onto land to tranquilize."),
                spawn("isl_spino_2", "the_island", "Writhing Swamp Waterways", 62.0f, 52.0f, SpawnDensity.HIGH, "Swamp Apex", "Swamp Waterway", "High Threat", "Abundant Megapiranha and Coelacanth sustain active feeding.")
            )
            // Yutyrannus & Direwolf & Mammoth
            id.contains("yuty") || id.contains("wolf") || id.contains("mammoth") -> listOf(
                spawn("isl_snow_1", "the_island", "Whitesky Peak Frozen Tundra", 30.0f, 25.0f, SpawnDensity.VERY_HIGH, "Glacial Roamers", "Snow Tundra", "Extreme Cold", "Yutyrannus fear roar sends tames fleeing; bring Carnos to counter."),
                spawn("isl_snow_2", "the_island", "Winter's Mouth Pine Slopes", 24.0f, 55.0f, SpawnDensity.HIGH, "Northern Glacier", "Pine Glacier", "Pack Threat", "Direwolves hunt in packs with alpha howl buff.")
            )
            // Prehistoric Beasts: Haast's Eagle, Genyodectes, Neovenator, Postosuchus
            id.contains("haast") -> listOf(
                spawn("isl_haast_1", "the_island", "Whitesky Peak Snowy Pinnacle", 25.0f, 26.0f, SpawnDensity.HIGH, "Giant Apex Bird of Prey", "Alpine Summit", "Dive Strike", "Preys on Moa and small mammals. Uses high velocity aerial dive bombing."),
                spawn("isl_haast_2", "the_island", "Winter's Mouth Glacial Cliffs", 22.0f, 52.0f, SpawnDensity.MEDIUM, "Perched Hunter", "Glacial Crags", "High Hazard", "Nests along sheer frozen precipices.")
            )
            id.contains("genyodectes") || id.contains("neovenator") || id.contains("mapusaurus") -> listOf(
                spawn("isl_pb_apex_1", "the_island", "Grand Hills Highland Plateau", 44.0f, 42.0f, SpawnDensity.HIGH, "Prehistoric Beast Apex", "Inland Ridge", "Apex Bleed", "Savage predatory carnivore with devastating crushing bite."),
                spawn("isl_pb_apex_2", "the_island", "Redwood Forest Boundary", 60.0f, 45.0f, SpawnDensity.HIGH, "Ambush Territory", "Redwood Edge", "Extreme Danger", "Stalks open clearings near the redwood riverbanks.")
            )
            // Acrocanthosaurus, Saurophaganax, Majungasaurus (Beacon / Additions)
            id.contains("acro") || id.contains("sauro") || id.contains("majunga") -> listOf(
                spawn("isl_acro_1", "the_island", "Grand Hills Highland Plateau", 43.5f, 40.0f, SpawnDensity.HIGH, "Jurassic Apex", "Inland Ridge", "Apex Bleed", "Endures extreme firepower with neural spine shield. Lure to behemoth gates."),
                spawn("isl_acro_2", "the_island", "Smuggler's Pass Gorge", 46.0f, 64.0f, SpawnDensity.HIGH, "Canyon Stalker", "Gorge Ambush", "High Threat", "Patrols rocky choke points.")
            )
            // Cryolophosaurus (Beacon / Additions)
            id.contains("cryo") -> listOf(
                spawn("isl_cryo_1", "the_island", "Whitesky Peak Snowy Pinnacle", 28.0f, 22.0f, SpawnDensity.HIGH, "Cryogenic Hunter", "Glacial Summit", "Frost Hazard", "Spits flash-freezing liquid. Wear fur armor and maintain range."),
                spawn("isl_cryo_2", "the_island", "Winter's Mouth Pine Slopes", 25.0f, 54.0f, SpawnDensity.HIGH, "Northern Glacier", "Sub-Zero Crag", "High Threat", "Roams with direwolves across the northern snow shelf.")
            )
            // Concavenator & Pyroraptor (Beacon / Additions)
            id.contains("conca") || id.contains("pyro") -> listOf(
                spawn("isl_conca_1", "the_island", "Western Coastal Dunes & Plains", 54.0f, 16.0f, SpawnDensity.HIGH, "Burrowing Hunter", "Coast Dunes", "High Speed", "Rapid sprinter with pouncing leaps. Trap with large bear traps."),
                spawn("isl_conca_2", "the_island", "The Footpaw Savannah", 72.0f, 32.0f, SpawnDensity.MEDIUM, "Plains Ambush", "River Savannah", "Moderate Danger", "Hunts in open grasslands.")
            )
            // Helicoprion & Moros Tylosaurus (Beacon Ocean Apex)
            id.contains("helico") || id.contains("tylo") -> listOf(
                spawn("isl_tylo_1", "the_island", "Southern Ocean Abyssal Trench", 90.0f, 48.0f, SpawnDensity.HIGH, "Abyssal Leviathan", "Ocean Trench", "Ramming Hazard", "Deep sea apex with massive ramming snout and sonar. Hunt in SCUBA gear."),
                spawn("isl_tylo_2", "the_island", "Western Ocean Shelf", 55.0f, 8.0f, SpawnDensity.HIGH, "Pelagic Apex", "Deep Waters", "High Threat", "Armed with buzzsaw tooth whorls and armor piercing jaws.")
            )
            // Draconis Glaucus (Beacon Sea Dragon)
            id.contains("glaucus") -> listOf(
                spawn("isl_glauc_1", "the_island", "South Islets Reef & Lagoon", 84.0f, 52.0f, SpawnDensity.HIGH, "Sea Dragon Shallows", "Coral Lagoon", "Plasma Hazard", "Glides between water and sky. Passively feed Bio-Toxin."),
                spawn("isl_glauc_2", "the_island", "Western Sea Caves Shallows", 62.0f, 10.0f, SpawnDensity.MEDIUM, "Lagoon Glider", "Coastal Shallows", "Moderate Danger", "Iridescent sea dragon soaring over waves.")
            )
            // Royal Griffin (Beacon / Gryphons Ascended)
            id.contains("griffin") -> listOf(
                spawn("isl_griff_1", "the_island", "Far's Peak Eastern Precipice", 33.0f, 84.0f, SpawnDensity.HIGH, "Royal Eyrie", "Alpine Heights", "Dive Threat", "Commands mountain roosts. Dive-bombs prey with supersonic speed."),
                spawn("isl_griff_2", "the_island", "Frozen Tooth Alpine Perch", 36.0f, 56.0f, SpawnDensity.MEDIUM, "Glacial Eyrie", "Alpine Crag", "High Hazard", "Nests on narrow stone arches.")
            )
            // Marnii Horses & Pegasus & Edmontosaurus (Beacon Herbivores)
            id.contains("marnii") || id.contains("horse") || id.contains("pegasus") || id.contains("edmonto") -> listOf(
                spawn("isl_horse_1", "the_island", "Western Coastal Plains", 58.0f, 20.0f, SpawnDensity.VERY_HIGH, "Great Plains Herds", "Open Plains", "Docile", "Noble wild steeds and hadrosaurs grazing in lush grasslands. Tame with Rockarrots."),
                spawn("isl_horse_2", "the_island", "The Footpaw River Basin", 75.0f, 36.0f, SpawnDensity.HIGH, "Meadow Grazers", "River Savannah", "Safe Haven", "Peaceful grazing grounds.")
            )
            // Shiny Dinos & S-Dinos (Beacon Anomalies)
            id.contains("shiny") || id.contains("s_dino") -> listOf(
                spawn("isl_shiny_1", "the_island", "The Volcano Slopes", 42.0f, 38.0f, SpawnDensity.MEDIUM, "Anomalous Phenotypes", "Volcanic Ridge", "Empowered Specimen", "Radiates elemental auras. Use Shiny Tracker to zero in on GPS coordinates."),
                spawn("isl_shiny_2", "the_island", "Redwood River Glade", 62.0f, 44.0f, SpawnDensity.MEDIUM, "Subterranean Strain", "Redwood Boundary", "High Hazard", "Glowing bio-luminescent specimens roaming river edges.")
            )
            // Moros Indomitable
            id.contains("indomitable") -> listOf(
                spawn("isl_indom_1", "the_island", "Redwood Deep Forest", 64.0f, 46.0f, SpawnDensity.RARE, "Cloaked Apex Terror", "Redwood Interior", "Apex Camouflage", "Uses active camouflage cloaking. Keep high vigilance and bring night vision."),
                spawn("isl_indom_2", "the_island", "Dead Island (Carno Island)", 17.5f, 84.0f, SpawnDensity.RARE, "Apex Island Sovereign", "North-East Island", "Extreme Lethality", "Raid-tier apex with bone crushing jaws.")
            )
            // Moro's Supercephalosornis (Giant Hybrid Azhdarchid)
            id.contains("superceph") -> listOf(
                spawn("isl_superceph_1", "the_island", "Whitesky Peak Glacial Pinnacles", 24.5f, 25.0f, SpawnDensity.HIGH, "Hybrid Azhdarchid Eyrie", "Glacial Summit", "Apex Dive Threat", "Guarded nests along sheer frozen cliffs. Dive-bombs and latches onto vertical ice."),
                spawn("isl_superceph_2", "the_island", "Far's Peak Eastern Precipice", 32.5f, 85.0f, SpawnDensity.HIGH, "Alpine Perch", "East Summit", "Extreme Hazard", "Spotted patrolling the coastal updrafts near the redwood borders.")
            )
            // Non-indigenous checks
            id.contains("fasola") || id.contains("wyvern") || id.contains("rock_drake") || id.contains("managarmr") || id.contains("bloodstalker") || id.contains("shadowmane") || id.contains("oasisaur") || id.contains("shasta") || id.contains("yi_ling") -> emptyList()
            // Generic Herbivores
            diet.contains("herbivore") -> listOf(
                spawn("isl_herb_1", "the_island", "Herbivore Island (South Haven)", 85.0f, 82.5f, SpawnDensity.VERY_HIGH, "Sanctuary", "South-East Island", "Safe Haven", "Safe beginner taming environment with peaceful grazers."),
                spawn("isl_herb_2", "the_island", "The Footpaw River Flats", 74.0f, 36.0f, SpawnDensity.HIGH, "Meadow Grazers", "River Savannah", "Low Hazard", "Abundant berry bushes attract grazing herds.")
            )
            // Generic Carnivores
            else -> listOf(
                spawn("isl_carn_1", "the_island", "Redwood Forest Perimeter", 61.0f, 48.0f, SpawnDensity.HIGH, "Ambush Woods", "Redwood Canopy", "High Threat", "Beware Thylacoleos dropping from redwood trunks."),
                spawn("isl_carn_2", "the_island", "Smuggler's Pass Canyons", 45.0f, 65.0f, SpawnDensity.HIGH, "Canyon Stalkers", "Rocky Ravines", "Moderate Danger", "Frequent raptor packs and sabertooth prides.")
            )
        }
    }

    // ==========================================
    // 2. SCORCHED EARTH
    // ==========================================
    private fun getScorchedEarthSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            // Fasolasuchus
            id.contains("fasola") -> listOf(
                spawn("se_fasola_1", "scorched_earth", "The Great Desert Dunes (West)", 31.5f, 18.0f, SpawnDensity.VERY_HIGH, "Buried Sand Apex", "Outer Dunes", "Extreme Heat", "Look for shifting sand ripples; steer it into rocks to knock it out."),
                spawn("se_fasola_2", "scorched_earth", "Southern Dune Outskirts", 82.0f, 42.0f, SpawnDensity.HIGH, "Shifting Sands", "Dune Ridge", "Heat Hazard", "Use an explosive or thumper to force it to surface."),
                spawn("se_fasola_3", "scorched_earth", "Eastern Sand Sea", 48.0f, 86.0f, SpawnDensity.HIGH, "Sand Swimmer", "Eastern Dunes", "Heatstroke Threat", "Swims rapidly beneath sand dunes; ambush predator.")
            )
            // Wyverns
            id.contains("wyvern") && !id.contains("crystal") -> listOf(
                spawn("se_wyv_1", "scorched_earth", "The World Scar (Wyvern Trench)", 48.0f, 17.5f, SpawnDensity.VERY_HIGH, "Lava Trench Caverns", "Lava Ravine", "Lethal Fire/Shock", "Steal fertilized eggs from rock crevices and escape on a high-stamina flyer.")
            )
            // Oasisaur
            id.contains("oasisaur") -> listOf(
                spawn("se_oasis_1", "scorched_earth", "High Desert Oasis Meadows", 38.0f, 74.0f, SpawnDensity.RARE, "Floating Sanctuary", "Desert Oasis", "Gentle Giant", "Docile colossal oasis turtle. Feed potted plants and defend from vulture waves."),
                spawn("se_oasis_2", "scorched_earth", "Southern Oasis Springs", 72.0f, 36.0f, SpawnDensity.RARE, "Mirage Island", "Freshwater Spring", "Peaceful", "Provides potable water and resuscitates lost tames.")
            )
            // Carcharodontosaurus & Rex
            id.contains("carcha") || id.contains("rex") || id.contains("giga") -> listOf(
                spawn("se_apex_1", "scorched_earth", "Mountains of Sorrow", 48.0f, 62.0f, SpawnDensity.HIGH, "Badlands Apex", "Rocky Mesas", "Extreme Danger", "Patrols red canyon passes hunting Paracer and Morellatops."),
                spawn("se_apex_2", "scorched_earth", "Northern Badlands Plateau", 32.0f, 50.0f, SpawnDensity.HIGH, "Mesa Predators", "Desert Plateau", "High Threat", "Beware heat exhaustion while taming in open sun.")
            )
            // Argentavis & Rock Golem
            id.contains("argentavis") || id.contains("golem") -> listOf(
                spawn("se_argy_1", "scorched_earth", "Red Mesa Peaks", 34.0f, 54.0f, SpawnDensity.VERY_HIGH, "Ridge Roosts", "Red Mesas", "Aerial Patrol", "Abundant near high elevation metal nodes."),
                spawn("se_golem_1", "scorched_earth", "The Mountain Passes", 32.0f, 65.0f, SpawnDensity.VERY_HIGH, "Camouflaged Boulders", "Rocky Peaks", "Heavy Armor", "Disguised as ordinary rocks until approached.")
            )
            // Non-indigenous
            id.contains("rock_drake") || id.contains("managarmr") || id.contains("bloodstalker") || id.contains("shadowmane") || id.contains("shasta") || id.contains("deinosuch") || id.contains("xiphact") || id.contains("archelon") -> emptyList()
            else -> listOf(
                spawn("se_gen_1", "scorched_earth", "Oasis Springs & Canyons", 56.0f, 49.0f, SpawnDensity.HIGH, "Watering Hole", "Desert Canyon", "Heatstroke Hazard", "Wildlife concentrates heavily near water reservoirs."),
                spawn("se_gen_2", "scorched_earth", "The Low Desert Dunes", 68.0f, 38.0f, SpawnDensity.MEDIUM, "Arid Shrubland", "Low Desert", "Sandstorm Threat", "Abundant Thorny Dragons and Doedicurus.")
            )
        }
    }

    // ==========================================
    // 3. THE CENTER
    // ==========================================
    private fun getTheCenterSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            // Shastasaurus
            id.contains("shasta") -> listOf(
                spawn("tc_shasta_1", "the_center", "The Deep Ocean Trench", 54.0f, 16.0f, SpawnDensity.VERY_HIGH, "Abyssal Basin", "Abyssal Trench", "Extreme Depth", "Colossal submarine whale. Remove parasitic ichthyophthirius to tame passively."),
                spawn("tc_shasta_2", "the_center", "Southern Trench Depths", 82.0f, 55.0f, SpawnDensity.HIGH, "Deep Sea Shelf", "Ocean Shelf", "Crushing Pressure", "Equip SCUBA gear and high-stamina aquatic mounts.")
            )
            // Carcharodontosaurus & Giganotosaurus
            id.contains("carcha") || id.contains("giga") -> listOf(
                spawn("tc_giga_1", "the_center", "Half-Burnt Lava Island", 22.0f, 26.0f, SpawnDensity.HIGH, "Volcanic Apex", "Volcanic Ash", "Extreme Danger", "Highest max-level giga spawn frequency in the game."),
                spawn("tc_giga_2", "the_center", "North Snowy Mountain Summit", 34.0f, 36.0f, SpawnDensity.HIGH, "Glacial Peaks", "Snow Mountain", "Freezing Hazard", "Spotted hunting Mammoth packs on northern slopes.")
            )
            // Rex / Spino / Ceratosaurus
            id.contains("rex") || id.contains("spino") || id.contains("cerato") -> listOf(
                spawn("tc_carn_1", "the_center", "The Floating Island Waterfalls", 50.0f, 52.0f, SpawnDensity.HIGH, "Floating Rivers", "Cascading Lakes", "Moderate Danger", "Hunts coelacanth and grazers along floating river channels."),
                spawn("tc_carn_2", "the_center", "Lava Biome Black Sands", 18.0f, 60.0f, SpawnDensity.VERY_HIGH, "Volcanic Predator", "Ash Fields", "Extreme Heat", "Pack plenty of gates and cooling drinks.")
            )
            // Rhyniognatha & Deinosuchus
            id.contains("rhynio") || id.contains("deinosuch") -> listOf(
                spawn("tc_swamp_1", "the_center", "Redwood Marsh Delta", 56.0f, 64.0f, SpawnDensity.HIGH, "Swamp Bayou", "Redwood Delta", "High Threat", "Patrols the broad waterways bordering the Redwood Island.")
            )
            // Non-indigenous
            id.contains("fasola") || id.contains("rock_drake") || id.contains("managarmr") || id.contains("shadowmane") || id.contains("oasisaur") -> emptyList()
            else -> listOf(
                spawn("tc_gen_1", "the_center", "North Tropical Island", 32.0f, 74.0f, SpawnDensity.HIGH, "Jungle Coastline", "Lush Tropic", "Moderate", "Dense jungle foliage with regular dinosaur migrations."),
                spawn("tc_gen_2", "the_center", "The Underground World", 45.0f, 65.0f, SpawnDensity.HIGH, "Subterranean Biosphere", "Underworld", "Pristine", "Sun-lit cavern underneath the ocean surface.")
            )
        }
    }

    // ==========================================
    // 4. ABERRATION
    // ==========================================
    private fun getAberrationSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            // Yi Ling
            id.contains("yi_ling") || id.contains("yiling") -> listOf(
                spawn("ab_yi_1", "aberration", "Luminous Marsh (Blue Zone)", 54.0f, 68.0f, "Very High Density".let { SpawnDensity.VERY_HIGH }, "Gliding Raptor", "Bioluminescent Forest", "Venom Feather Hazard", "Feather-flinging glider. Avoid barbed plumage and shoot during ground perches."),
                spawn("ab_yi_2", "aberration", "The Fertile Valley (Green Zone)", 36.0f, 42.0f, SpawnDensity.HIGH, "Upper Cavern Roamer", "Green Chamber", "Moderate Threat", "Found gliding between giant fungal mushrooms.")
            )
            // Rock Drake
            id.contains("rock_drake") || id.contains("drake") -> listOf(
                spawn("ab_drake_1", "aberration", "Dragon's Maw (Radiation Trench)", 78.0f, 62.0f, SpawnDensity.VERY_HIGH, "Bioluminescent Nests", "Radioactive Core", "Lethal Radiation", "Requires Hazard Suit. Steal fertilized eggs from high wall perches.")
            )
            // Reaper
            id.contains("reaper") -> listOf(
                spawn("ab_reaper_1", "aberration", "The Element Vault & Red Zone", 82.0f, 54.0f, SpawnDensity.VERY_HIGH, "Subterranean Queens", "Molten Element Basin", "Fatal Biohazard", "Trap the Queen at low health, turn off Charge light, and receive the chest impregnation.")
            )
            // Karkinos & Spino
            id.contains("karkinos") || id.contains("spino") -> listOf(
                spawn("ab_kark_1", "aberration", "Luminous Marsh & Fertile River", 48.0f, 43.0f, SpawnDensity.VERY_HIGH, "Amphibious Titan", "Bioluminescent Swamp", "High Pinch Threat", "Catapult cannon balls at shell to inflict torpor without breaking legs.")
            )
            // Basilisk
            id.contains("basilisk") -> listOf(
                spawn("ab_basi_1", "aberration", "The Portal & Edge of Green Zone", 30.0f, 36.0f, SpawnDensity.HIGH, "Buried Serpent", "Fertile Chamber", "Venom Threat", "Drops fertilized Rock Drake or Magmasaur eggs to tame passively.")
            )
            // Non-indigenous
            id.contains("fasola") || id.contains("wyvern") || id.contains("managarmr") || id.contains("snow_owl") || id.contains("argentavis") || id.contains("ptera") || id.contains("quetzal") -> emptyList()
            else -> listOf(
                spawn("ab_gen_1", "aberration", "The Fertile River Valley", 38.0f, 33.0f, SpawnDensity.HIGH, "Upper Cavern", "Green Chamber", "Safe from Radiation", "Abundant natural mushrooms and pure water sources.")
            )
        }
    }

    // ==========================================
    // 5. EXTINCTION
    // ==========================================
    private fun getExtinctionSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            id.contains("managarmr") -> listOf(
                spawn("ext_mana_1", "extinction", "Snow Proto-ARK Dome", 24.0f, 35.0f, SpawnDensity.VERY_HIGH, "Sub-Zero Aerial Jets", "Snow Dome Glacier", "Freezing Hazard", "Shoots ice breath and air-dashes. Trap with large bear traps or net projectiles.")
            )
            id.contains("snow_owl") -> listOf(
                spawn("ext_owl_1", "extinction", "Snow Proto-ARK Forest", 27.0f, 41.0f, SpawnDensity.VERY_HIGH, "Canopy Healers", "Boreal Woods", "Cold Threat", "Possesses predator thermal vision and freeze-healing abilities.")
            )
            id.contains("velona") -> listOf(
                spawn("ext_velo_1", "extinction", "Desert Proto-ARK Canyons", 72.0f, 79.0f, SpawnDensity.VERY_HIGH, "Spine Gatling Guns", "Desert Spires", "High Ranged Threat", "Circling fast or approaching with high-armor shields avoids spine bursts.")
            )
            id.contains("carcha") || id.contains("giga") || id.contains("rex") -> listOf(
                spawn("ext_apex_1", "extinction", "The Corrupted Wasteland Ring", 65.0f, 56.0f, SpawnDensity.HIGH, "Corrupted Apex", "Barren Wasteland", "Extreme Hazard", "Standard and Corrupted Titans stalk outside the Sanctuary walls.")
            )
            id.contains("fasola") || id.contains("oasisaur") || id.contains("rock_drake") -> emptyList()
            else -> listOf(
                spawn("ext_gen_1", "extinction", "Sanctuary City Center", 48.0f, 49.0f, SpawnDensity.HIGH, "Urban Ruins", "Derelict Metropolis", "Low Hazard", "Protected high-tech enclosure with peaceful Enforcers and herbivores.")
            )
        }
    }

    // ==========================================
    // 6. RAGNAROK
    // ==========================================
    private fun getRagnarokSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            id.contains("griffin") -> listOf(
                spawn("rag_griff_1", "ragnarok", "The Highlands Rolling Meadows", 34.0f, 76.0f, SpawnDensity.VERY_HIGH, "Highland Roosts", "Highlands", "Moderate Danger", "Dive-bomb aerial tame. Build a wooden doorframe trap to box them in.")
            )
            id.contains("wyvern") -> listOf(
                spawn("rag_wyv_1", "ragnarok", "Dragonmaw (Wyvern Trench)", 36.0f, 23.0f, SpawnDensity.VERY_HIGH, "Wyvern Trench", "Coastal Trench", "Extreme Threat", "Lava caverns packed with Fire, Lightning, and Poison nests.")
            )
            id.contains("giga") || id.contains("carcha") -> listOf(
                spawn("rag_giga_1", "ragnarok", "Highlands Coastal Plains", 40.0f, 81.0f, SpawnDensity.HIGH, "Apex Grasslands", "Rolling Hills", "Apex Predators", "Spotted hunting Ovis sheep and Equus in wide open fields.")
            )
            id.contains("spino") || id.contains("deinosuch") -> listOf(
                spawn("rag_spino_1", "ragnarok", "Green Canyon River Basin", 55.0f, 46.0f, SpawnDensity.HIGH, "Canyon Waterfalls", "River Gorge", "Moderate Threat", "Abundant fish and river channels make taming easy.")
            )
            id.contains("fasola") || id.contains("rock_drake") || id.contains("managarmr") -> emptyList()
            else -> listOf(
                spawn("rag_gen_1", "ragnarok", "Viking Bay Coastline", 32.0f, 26.0f, SpawnDensity.HIGH, "Sheltered Harbor", "Coastal Bay", "Low Hazard", "Beach paradise with beached Basilosaurus carcasses.")
            )
        }
    }

    // ==========================================
    // 7. VALGUERO
    // ==========================================
    private fun getValgueroSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            id.contains("deinonychus") -> listOf(
                spawn("val_deino_1", "valguero", "The White Cliffs & Chalk Ridges", 66.0f, 73.0f, SpawnDensity.VERY_HIGH, "Pack Nests", "Chalk Hills", "Bleed Hazard", "Steal fertilized eggs from ground nests while dodging leaping pack strikes.")
            )
            id.contains("giga") || id.contains("carcha") || id.contains("rex") -> listOf(
                spawn("val_apex_1", "valguero", "The Great Tundra & Boreal Woods", 26.0f, 33.0f, SpawnDensity.HIGH, "Snow Forest", "Glacial Valley", "Cold Threat", "Patrols open ice lakes hunting woolly rhinos.")
            )
            id.contains("karkinos") || id.contains("rock_drake") -> listOf(
                spawn("val_abyss_1", "valguero", "The Unknown (Underground Radiation Abyss)", 76.0f, 46.0f, SpawnDensity.HIGH, "Chasm Depths", "Abyssal Cavern", "Radiation Hazard", "Subterranean ecosystem hosting Aberration species.")
            )
            id.contains("fasola") || id.contains("oasisaur") -> emptyList()
            else -> listOf(
                spawn("val_gen_1", "valguero", "Lake Valguero Shallows", 49.0f, 53.0f, SpawnDensity.HIGH, "Central Basin", "Emerald Coast", "Low Hazard", "Broad lake beaches with gentle slopes for taming pens.")
            )
        }
    }

    // ==========================================
    // 8. GENESIS PART 1
    // ==========================================
    private fun getGenesis1Spawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            id.contains("bloodstalker") -> listOf(
                spawn("gen1_blood_1", "genesis_1", "The Bog Simulation (Giant Tree Canopy)", 72.0f, 66.0f, SpawnDensity.VERY_HIGH, "High Canopy Webbers", "Deep Bog", "Insect Swarms", "Let it reel you up into tree canopy while holding 500+ blood bags.")
            )
            id.contains("magmasaur") -> listOf(
                spawn("gen1_magma_1", "genesis_1", "Volcanic Simulation Core", 29.0f, 33.0f, SpawnDensity.VERY_HIGH, "Lava Caldera Nests", "Active Volcanic Chamber", "Eruption Threat", "Wear Hazard Gear or Cactus Broth to steal eggs from boiling lava pools.")
            )
            id.contains("ferox") -> listOf(
                spawn("gen1_ferox_1", "genesis_1", "Arctic Simulation Blizzards", 65.0f, 26.0f, SpawnDensity.HIGH, "Cute Yet Lethal", "Glacial Peaks", "Freezing / Frenzy", "Hand-feed Element to watch it transform into a giant berserker.")
            )
            id.contains("megachelon") -> listOf(
                spawn("gen1_chel_1", "genesis_1", "Ocean Simulation Coral Lagoons", 46.0f, 46.0f, SpawnDensity.HIGH, "Living Island Sanctuary", "Open Ocean", "Underwater", "Guide a school of Microbe Swarms to its shell to tame passively.")
            )
            id.contains("fasola") || id.contains("oasisaur") -> emptyList()
            else -> listOf(
                spawn("gen1_gen_1", "genesis_1", "The Bog Marshlands", 68.0f, 61.0f, SpawnDensity.HIGH, "Bog Marshes", "Biometric Marsh", "Poison Gas", "Dangerous mangrove environment requiring HLN-A teleportation.")
            )
        }
    }

    // ==========================================
    // 9. CRYSTAL ISLES
    // ==========================================
    private fun getCrystalIslesSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            id.contains("wyvern") -> listOf(
                spawn("ci_wyv_1", "crystal_isles", "The Great Valley & Desert Wyverns", 69.0f, 73.0f, SpawnDensity.VERY_HIGH, "Passive Crystal Wyverns", "Crystal Desert", "Passive Tame", "Jump on the back of Tropical, Blood, or Ember Wyverns and feed Primal Crystal.")
            )
            id.contains("spino") -> listOf(
                spawn("ci_spino_1", "crystal_isles", "Eldritch Isle Swamp Rivers", 33.0f, 39.0f, SpawnDensity.HIGH, "Glow Rivers", "Eldritch Biome", "Abyssal Fog", "Dark purple waters teeming with giant amphibious predators.")
            )
            id.contains("fasola") || id.contains("shadowmane") || id.contains("reaper") -> emptyList()
            else -> listOf(
                spawn("ci_gen_1", "crystal_isles", "Apotheosis (Floating Crystal Isles)", 43.0f, 49.0f, SpawnDensity.HIGH, "Floating Spires", "Sky Sanctuary", "Fall Hazard", "Breath-taking floating islands with crystal deposits and gentle flyers.")
            )
        }
    }

    // ==========================================
    // 10. GENESIS PART 2
    // ==========================================
    private fun getGenesis2Spawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            id.contains("shadowmane") -> listOf(
                spawn("gen2_shadow_1", "genesis_2", "Rockwell's Garden River Trenches", 63.0f, 76.0f, SpawnDensity.VERY_HIGH, "Cloaked Apex Pride", "Corrupted Jungle", "Stealth Hazard", "Approach in Ghillie suit during daytime while sleeping; hand-feed fish baskets.")
            )
            id.contains("maewing") -> listOf(
                spawn("gen2_mae_1", "genesis_2", "Eden Ring Pastoral Plains", 43.0f, 33.0f, SpawnDensity.VERY_HIGH, "Gliding Nurseries", "Eden Biosphere", "Peaceful", "Fastest glider on the ship. Use net projectiles before tranquilizing.")
            )
            id.contains("reaper") -> listOf(
                spawn("gen2_reaper_1", "genesis_2", "Rockwell's Proliferation Innards", 53.0f, 86.0f, SpawnDensity.VERY_HIGH, "Mutated Queens", "Organic Core", "Extreme Corruption", "R-Reaper Queens roam the fleshy walls of the corrupted ring.")
            )
            id.contains("fasola") || id.contains("oasisaur") -> emptyList()
            else -> listOf(
                spawn("gen2_gen_1", "genesis_2", "Eden Ring Lakefront", 49.0f, 29.0f, SpawnDensity.HIGH, "Colony Bio-Dome", "Eden Biome", "Low Hazard", "High-tech futuristic starship ring with free Tek Suit mobility.")
            )
        }
    }

    // ==========================================
    // 11. LOST ISLAND
    // ==========================================
    private fun getLostIslandSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            id.contains("rhynio") || id.contains("deinosuch") -> listOf(
                spawn("lost_rhynio_1", "lost_island", "The Central Mangrove Swamps", 59.0f, 49.0f, SpawnDensity.MEDIUM, "Giant Swamp Patrol", "Mangrove Delta", "High Hazard", "Patrols broad mangrove water channels.")
            )
            id.contains("managarmr") -> listOf(
                spawn("lost_mana_1", "lost_island", "Mount Kortz Glacier Ridge", 26.0f, 33.0f, SpawnDensity.HIGH, "Alpine Snow Jumper", "Alpine Glaciers", "Freezing Threat", "Found leaping along northern ice summits.")
            )
            id.contains("magmasaur") -> listOf(
                spawn("lost_magma_1", "lost_island", "Mount Bin Volcano Crater", 31.0f, 66.0f, SpawnDensity.HIGH, "Volcanic Lava Pits", "Volcano Interior", "Lava Hazard", "Nest caverns filled with wild Magmasaur eggs.")
            )
            id.contains("giga") || id.contains("carcha") -> listOf(
                spawn("lost_giga_1", "lost_island", "Zahara Desert Highlands", 40.0f, 62.0f, SpawnDensity.HIGH, "Desert Apex", "Arid Plateau", "Extreme Threat", "Open desert plateau with wandering giganotosaurus.")
            )
            id.contains("fasola") || id.contains("oasisaur") -> emptyList()
            else -> listOf(
                spawn("lost_gen_1", "lost_island", "Tumash Bay Coastlines", 73.0f, 56.0f, SpawnDensity.HIGH, "Tropical Jungle", "Jungle Bay", "Moderate", "Warm tropical bays with abundant creature variety.")
            )
        }
    }

    // ==========================================
    // 12. FJORDUR
    // ==========================================
    private fun getFjordurSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        return when {
            id.contains("rock_drake") -> listOf(
                spawn("fjo_drake_1", "fjordur", "Asgard Drakenspire Grotto", 49.0f, 43.0f, SpawnDensity.VERY_HIGH, "Mythical Realm Nest", "Asgard Realm", "Golden Spires", "Travel through portal room to Asgard to discover Drake nests.")
            )
            id.contains("magmasaur") -> listOf(
                spawn("fjo_magma_1", "fjordur", "Balheimr Volcanic Trenches", 86.0f, 89.0f, SpawnDensity.HIGH, "Lava Trench Caverns", "Volcano Island", "Lethal Heat", "Massive underground lava trench filled with Magmasaur and Fire Wyvern nests.")
            )
            id.contains("wyvern") -> listOf(
                spawn("fjo_wyv_1", "fjordur", "Balheimr Wyvern Trench", 81.0f, 86.0f, SpawnDensity.VERY_HIGH, "Elemental Wyverns", "Volcanic Chasm", "Lethal", "Fire, Lightning, and Poison wyverns nested together.")
            )
            id.contains("shadowmane") -> listOf(
                spawn("fjo_shadow_1", "fjordur", "Asgard Luminous Groves", 53.0f, 39.0f, SpawnDensity.HIGH, "Golden Forest Stalkers", "Asgard Glades", "Moderate Threat", "Found roaming the golden forests of Asgard.")
            )
            id.contains("carcha") || id.contains("giga") -> listOf(
                spawn("fjo_giga_1", "fjordur", "Vannaland North Snowy Plateau", 31.0f, 44.0f, SpawnDensity.HIGH, "Nordic Apex", "Frozen Highlands", "High Hazard", "Patrols cold northern pine forests.")
            )
            id.contains("fasola") || id.contains("oasisaur") -> emptyList()
            else -> listOf(
                spawn("fjo_gen_1", "fjordur", "Vannaland Central Fjords", 46.0f, 53.0f, SpawnDensity.HIGH, "Nordic Coast", "Main Continent", "Chilly Climate", "Cold northern waters bordered by tall sea cliffs.")
            )
        }
    }

    // ==========================================
    // 13. ASTRAEOS (ASA OFFICIAL DLC)
    // ==========================================
    private fun getAstraeosSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        val isAquatic = CustomMapSpawnCatalog.isAquaticCreature(id, diet)
        val isFlyer = CustomMapSpawnCatalog.isDragonOrFlyer(id)
        val isHerbivore = diet.contains("herbivore")
        return when {
            isAquatic -> listOf(
                spawn("ast_aq_1", "astraeos", "Aegean Coral Archipelago", 75.0f, 25.0f, SpawnDensity.HIGH, "Reef Basin", "Coral Atoll", "Aquatic Threat", "$name patrols turquoise reefs and submerged Greek colonnades."),
                spawn("ast_aq_2", "astraeos", "Therma Abyssal Sea Trench", 64.0f, 78.0f, SpawnDensity.MEDIUM, "Marine Trench", "Deep Sea", "Extreme Depth", "Deep seabed trenches harboring oversized pelagic hunters.")
            )
            isFlyer -> listOf(
                spawn("ast_fl_1", "astraeos", "Mount Olympus Summit Peaks", 42.0f, 45.0f, SpawnDensity.VERY_HIGH, "Mythic Alpine", "Mount Olympus", "Extreme Altitude", "$name roosts along dizzying marble cliff-sides and cyclopean ruins."),
                spawn("ast_fl_2", "astraeos", "Tartarus Volcanic Rim", 18.0f, 74.0f, SpawnDensity.HIGH, "Obsidian Caldera", "Volcanic Isle", "Lethal Heat", "Thermal updrafts draw high-level aerial predators.")
            )
            isHerbivore -> listOf(
                spawn("ast_hb_1", "astraeos", "Spartan Olive Plains", 60.0f, 35.0f, SpawnDensity.VERY_HIGH, "Aegean Pastures", "Olive Groves", "Moderate Threat", "Sunlit pastoral meadows frequented by grazing $name herds."),
                spawn("ast_hb_2", "astraeos", "River Arcadia Aqueducts", 55.0f, 42.0f, SpawnDensity.HIGH, "Riverbanks", "Verdant Valley", "Low Hazard", "Freshwater valleys ideal for taming herbivores safely.")
            )
            else -> listOf(
                spawn("ast_sp_1", "astraeos", "Mount Olympus Foothills", 44.0f, 48.0f, SpawnDensity.HIGH, "Mythic Highlands", "Alpine Crags", "High Threat", "$name hunts along marble colonnades overlooking the valley."),
                spawn("ast_sp_2", "astraeos", "Spartan Coastal Plains", 60.0f, 35.0f, SpawnDensity.HIGH, "Aegean Pastures", "Olive Groves", "Moderate Threat", "Broad Mediterranean plains with plentiful prey herds.")
            )
        }
    }

    // ==========================================
    // 14. LOST COLONY (ASA OFFICIAL DLC)
    // ==========================================
    private fun getLostColonySpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        val isAquatic = CustomMapSpawnCatalog.isAquaticCreature(id, diet)
        val isHerbivore = diet.contains("herbivore")
        return when {
            isAquatic -> listOf(
                spawn("lc_aq_1", "lost_colony", "Sub-Glacial Fjord Shelf", 76.0f, 66.0f, SpawnDensity.HIGH, "Thermal Sea", "Geothermal Fjord", "Aquatic Cold", "$name hunts in unfrozen waters heated by deep reactor vents.")
            )
            isHerbivore -> listOf(
                spawn("lc_hb_1", "lost_colony", "Terraforming Bio-Dome Gamma", 52.0f, 58.4f, SpawnDensity.VERY_HIGH, "Bio-Sanctuary", "Lush Artificial Jungle", "Moderate Danger", "Controlled dome climate sustaining thick $name grazing herds."),
                spawn("lc_hb_2", "lost_colony", "Exo-Plains & Relay Spire", 38.0f, 74.5f, SpawnDensity.MEDIUM, "Highland Savannah", "Windblown Steppe", "Moderate", "Wide frost-steppe meadows outside citadel walls.")
            )
            else -> listOf(
                spawn("lc_sp_1", "lost_colony", "Arat Prime Citadel & Drop Hangars", 24.5f, 36.2f, SpawnDensity.VERY_HIGH, "Colony Ruins", "Frost Citadel", "Extreme Hazard", "$name stalks derelict landing pads and gothic fortress approaches."),
                spawn("lc_sp_2", "lost_colony", "Overgrown Reactor Cooling Trench", 68.2f, 42.0f, SpawnDensity.HIGH, "Irradiated Basin", "Elemental Trench", "High Threat", "Hazard protection recommended along glowing Element trenches."),
                spawn("lc_sp_3", "lost_colony", "Terraforming Bio-Dome Perimeter", 52.0f, 58.4f, SpawnDensity.MEDIUM, "Dome Jungle", "Bio-Dome Edge", "Moderate Danger", "Flanks herbivore herds feeding inside the heated dome.")
            )
        }
    }

    // ==========================================
    // 15. DRAGONTOPIA (ASA OFFICIAL SKYWORLD DLC • PATCH v102.5)
    // ==========================================
    private fun getDragontopiaSpawns(id: String, diet: String, name: String): List<SpawnRegion> {
        val isAquatic = CustomMapSpawnCatalog.isAquaticCreature(id, diet)
        return when {
            id.contains("umbra") -> listOf(
                spawn("drag_umb_1", "dragontopia", "Elemental Sanctum Night Skies", 50.0f, 49.0f, SpawnDensity.HIGH, "Central Apex Sky-Heart", "Elemental Sanctum", "Extreme Boss Hazard", "Spawns dynamically at night over Dragontopia_WP; wait to perch, use Cactus Broth/Bug Repellent, grapple with Drake Claw, and bond via Dragon Horn (Twin Bond <=100m with Lumina)."),
                spawn("drag_umb_2", "dragontopia", "Stormspire & Golden Isles Night Skies", 25.0f, 74.0f, SpawnDensity.MEDIUM, "NE Cloud Corridors", "Stormspire Crags", "High Threat", "Circles northeastern black-stone crags and 2x Golden Isles; free Dragon Sprint & 1 SP Dive unlocked in v102.5.")
            )
            id.contains("lumina") -> listOf(
                spawn("drag_lum_1", "dragontopia", "Elemental Sanctum Sunlit Ring", 48.0f, 52.0f, SpawnDensity.HIGH, "Solar Sky-Lane", "Elemental Sanctum", "Extreme Hazard", "Soars in daytime clouds; lower HP to ~20% with firearms to start its obstacle & beacon flight trial, then feed Superior Kibble/Mutton (v102.5 fixed Heavy Bite CD)."),
                spawn("drag_lum_2", "dragontopia", "Stormspire Runic Watchtowers", 22.0f, 76.0f, SpawnDensity.HIGH, "NE Wind-Current Spires", "Stormspire Crags", "High Threat", "Patrols northeastern Runic Watchtowers and cyan wind-current lanes.")
            )
            id.contains("gargantar") -> listOf(
                spawn("drag_gar_1", "dragontopia", "Ashbloom Resource Plateaus", 76.0f, 74.0f, SpawnDensity.HIGH, "SE Cloud Fortress", "Ashbloom Peaks", "High Threat", "Do not tranq—aggro it, stay nearby until suction cone activates to be inhaled whole into its belly, feed spare armor & harvest HUD goals (66% weight cut!)."),
                spawn("drag_gar_2", "dragontopia", "Elemental Sanctum Airspace", 53.0f, 52.0f, SpawnDensity.MEDIUM, "Sanctum Outskirts", "Elemental Sanctum", "Extreme Hazard", "Stages right outside Energy Shutdowns to haul Element Veins and Gold Ore to Air Sloop forges.")
            )
            id.contains("xeranox") -> listOf(
                spawn("drag_xer_1", "dragontopia", "Elemental Sanctum Outer Bastions", 50.0f, 48.0f, SpawnDensity.HIGH, "Central Sanctum Rim", "Elemental Sanctum", "Extreme Hazard", "Feed leashed disposable tames, grapple onto Xeranox, and hunt marked prey. v102.5 DOUBLED timer 3→6 min, scaled progress by target size & excluded Stone Army!"),
                spawn("drag_xer_2", "dragontopia", "Stormspire Highland Ruins", 24.0f, 72.0f, SpawnDensity.MEDIUM, "NE Weathered Castles", "Stormspire Crags", "High Threat", "Flight regenerates stamina in air; has no Dragon Skill Tree.")
            )
            id.contains("khoron") -> listOf(
                spawn("drag_kho_1", "dragontopia", "Ashbloom Caldera Foothills", 74.0f, 78.0f, SpawnDensity.HIGH, "SE Sulfur Slopes", "Ashbloom Peaks", "Lethal Heat", "Two-headed siege beast (stone & poison); v102.5 DOUBLED timer 3→6 min, eased Alchemy Shield deflection & fixed both Heavy Bite snaps dealing damage."),
                spawn("drag_kho_2", "dragontopia", "Stormspire Basalt & Stone Bastions", 26.0f, 78.0f, SpawnDensity.MEDIUM, "NE Highland Crags", "Stormspire Crags", "High Threat", "Supports 2-player tandem flight across northeastern stone battlements.")
            )
            id.contains("zuffin") -> listOf(
                spawn("drag_zuf_1", "dragontopia", "Elder Tree Wilds Hollow Sanctuary", 76.0f, 22.0f, SpawnDensity.VERY_HIGH, "SW Blue-Veined Canopy", "Elder Tree Wilds", "Starter / Moderate", "Toss ANY Meat (Raw/Prime/Cooked—Kibble doesn't work!) on the ground, pick up onto shoulder, and pass 3 mini-games."),
                spawn("drag_zuf_2", "dragontopia", "All-Biome Spawns (Frostlands / Stormspire / Ashbloom)", 22.0f, 74.0f, SpawnDensity.HIGH, "v102.5 All-Biome Expansion", "Golden Isles & All Biomes", "High Threat", "Patch v102.5 expanded Zuffin across ALL Dragontopia biomes! Steals nest eggs unseen, shields your back, or launches as an explosive bomb.")
            )
            id.contains("silvanor") -> listOf(
                spawn("drag_sil_1", "dragontopia", "Elder Tree Wilds Canopy", 75.0f, 20.0f, SpawnDensity.VERY_HIGH, "SW Emerald Sanctuary", "Elder Tree Wilds", "Starter / Moderate", "Tranq KO + Jungle Watchtower Offering (simplified in v102.5) → 2-min root & consume Trial of Courage."),
                spawn("drag_sil_2", "dragontopia", "Elder Tree Springs & Groves", 79.0f, 26.0f, SpawnDensity.HIGH, "SW Wildflower Glade", "Elder Tree Wilds", "Low Threat", "Premier squad healer & Potion Bomber for Wounded Dragon Rescue outposts.")
            )
            id.contains("vitryon") -> listOf(
                spawn("drag_vit_1", "dragontopia", "Stormspire Crags Gold Crystal Peaks", 22.0f, 76.0f, SpawnDensity.VERY_HIGH, "NE Charged Crags", "Stormspire Crags", "High Threat", "Claim Electric Watchtower Offering (Gamma/Beta/Alpha tiers, simplified in v102.5) + Tranq KO → 6-min crystal-kill Trial (scaled by target size in v102.5!)."),
                spawn("drag_vit_2", "dragontopia", "Amber Grove Storm Uplands", 19.0f, 82.0f, SpawnDensity.HIGH, "NE Amber Groves", "Stormspire Crags", "High Threat", "Homing stun lightning & highest base melee (64) of the 4 Classic Dragons.")
            )
            id.contains("nanuqo") -> listOf(
                spawn("drag_nan_1", "dragontopia", "Scarlet Frostlands Ice Spires", 18.0f, 22.0f, SpawnDensity.VERY_HIGH, "NW Glacial Chasm (v102.5+)", "Scarlet Frostlands", "Extreme Cold", "Patch v102.5 increased Scarlet Frostlands wild spawns & simplified Icy Watchtower Offering; Tranq KO → Freeze-Shatter Trial."),
                spawn("drag_nan_2", "dragontopia", "Scarlet Tundra Crimson Woods", 14.0f, 16.0f, SpawnDensity.HIGH, "NW Crimson Snowfields", "Scarlet Frostlands", "Extreme Cold", "Freezes agile targets solid with Frost Rain before delivering shattering bite finishers.")
            )
            id.contains("pyraxus") -> listOf(
                spawn("drag_pyr_1", "dragontopia", "Ashbloom Peaks Smoldering Caldera", 80.0f, 76.0f, SpawnDensity.VERY_HIGH, "SE Molten Caldera (v102.5+)", "Ashbloom Peaks", "Lethal Heat", "Patch v102.5 increased Ashbloom Peaks wild spawns & simplified Volcanic Watchtower Offering; Tranq KO → Wildfire Burn Trial."),
                spawn("drag_pyr_2", "dragontopia", "Ashbloom Lava Cavern Rim", 76.0f, 82.0f, SpawnDensity.HIGH, "SE Volcanic Rim", "Ashbloom Peaks", "Extreme Heat", "Patrols Obsidian & Volcano Alchemy Crystal rivers beside v102.5 Magmasaur egg nests.")
            )
            id.contains("qilin") -> listOf(
                spawn("drag_qil_1", "dragontopia", "Elder Tree Emerald Cliffs", 74.0f, 25.0f, SpawnDensity.MEDIUM, "SW Cloud-Rim Cliffs", "Elder Tree Wilds", "Starter / Moderate", "Place Rockarrots (added to Elder Tree in v102.5!) in slot 0, ride through glowing cloud Wind Booster Rings, feed Rockarrot (Flight now only 5 SP in v102.5!)."),
                spawn("drag_qil_2", "dragontopia", "Stormspire & Golden Isles Skyways", 28.0f, 70.0f, SpawnDensity.RARE, "Runic Skyways", "Stormspire Crags", "Moderate Threat", "Lv. 52 saddle acts as a Mobile Smithy & conjures shimmering Wind Bridges across gaps.")
            )
            id.contains("drathorak") -> listOf(
                spawn("drag_dra_1", "dragontopia", "Elemental Sanctum Dragon Altar", 50.0f, 49.0f, SpawnDensity.RARE, "Flyers-Only Sky Arena", "Elemental Sanctum", "Endgame Boss", "Defeat Gamma (Lv.55)/Beta (Lv.70)/Alpha (Lv.95) for 25/50/75% (100% SP) Drathorak claim (350k HP, 20s teleport prep in v102.5, Lv.97 Platform Saddle).")
            )
            id.contains("magmasaur") -> listOf(
                spawn("drag_mag_1", "dragontopia", "Ashbloom Magmasaur Nest Basins", 79.0f, 81.0f, SpawnDensity.HIGH, "v102.5 Magmasaur Egg Nests", "Ashbloom Peaks", "Lethal Heat", "Patch v102.5 added Magmasaur nests with stealable fertile eggs near existing Ashbloom Magmasaur spawns; smelts Gold Ore 2:1.")
            )
            isAquatic -> listOf(
                spawn("drag_aq_1", "dragontopia", "Scarlet Frostlands Glacial Melt Basin", 18.0f, 22.0f, SpawnDensity.HIGH, "NW Glacial Melt Pool", "Scarlet Frostlands", "Aquatic Cold", "$name inhabits deep crystal meltwaters and Silica Pearl pools beneath NW Scarlet Frostlands."),
                spawn("drag_aq_2", "dragontopia", "Elder Tree Sanctuary Springs", 74.0f, 24.0f, SpawnDensity.MEDIUM, "SW Emerald Sky-Spring", "Elder Tree Wilds", "Aquatic", "$name swims within glowing aquifer lakes suspended in SW Elder Tree Wilds.")
            )
            else -> listOf(
                spawn("drag_sp_1", "dragontopia", "Elder Tree Wilds Canopy", 76.0f, 22.0f, SpawnDensity.HIGH, "SW Blue-Veined Canopy", "Elder Tree Wilds", "Starter / Moderate", "$name roams lush SW floating emerald islands near Jungle Watchtowers (v102.5 keeps Watchtower decks spawn-free)."),
                spawn("drag_sp_2", "dragontopia", "Stormspire Crags Highland Ruins", 22.0f, 76.0f, SpawnDensity.HIGH, "NE Black-Stone Crags", "Stormspire Crags", "High Threat", "Windy northeastern cliffs and Electric Alchemy Crystal veins contested by dragons and Stone Army scouts."),
                spawn("drag_sp_3", "dragontopia", "Ashbloom Peaks Foothills", 78.0f, 78.0f, SpawnDensity.HIGH, "SE Ash-White Slopes (v102.5+)", "Ashbloom Peaks", "Lethal Heat", "Volatile southeastern slopes with boosted v102.5 spawns, Magmasaur egg nests, Crystal Cacti Sap & Obsidian.")
            )
        }
    }
}
