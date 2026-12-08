package com.example.data

/**
 * Biome-aware creature spawn coordinates for all 20 Custom & Community ARK maps.
 * Classifies aquatic, aerial/dragon, carnivore apex, and herbivore grazers into
 * map-appropriate regions so marine tames never spawn on dry mountaintops.
 */
object CustomMapSpawnCatalog {

    internal fun isAquaticCreature(id: String, diet: String): Boolean {
        return id.contains("mega") || id.contains("mosa") || id.contains("plesi") ||
            id.contains("tuso") || id.contains("basi") || id.contains("dunk") ||
            id.contains("ichy") || id.contains("ichthy") || id.contains("shasta") ||
            id.contains("xiph") || id.contains("archelon") || id.contains("leviathan") ||
            id.contains("serpent") || id.contains("hydrodrake") || id.contains("siren") ||
            id.contains("isopod") || id.contains("tortoise") || id.contains("helicoprion") ||
            id.contains("livyatan") || id.contains("tylo") || id.contains("notho") ||
            diet.contains("piscivore")
    }

    internal fun isDragonOrFlyer(id: String): Boolean {
        return id.contains("dragon") || id.contains("drake") || id.contains("wyvern") ||
            id.contains("griffin") || id.contains("argy") || id.contains("argentavis") ||
            id.contains("ptera") || id.contains("quetz") || id.contains("tapejara") ||
            id.contains("desmo") || id.contains("rhynio") || id.contains("snow_owl") ||
            id.contains("yi_ling") || id.contains("eagle") || id.contains("tropeo")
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

    fun getSpawnsForCustomMap(mapId: String, id: String, diet: String, name: String): List<SpawnRegion> {
        val aquatic = isAquaticCreature(id, diet)
        val flyer = isDragonOrFlyer(id)
        val herbivore = diet.contains("herbivore")

        return when (mapId.lowercase()) {
            "thaloria" -> when {
                aquatic -> listOf(
                    spawn("tha_aq_1", "thaloria", "Crystal Bay Reefs", 74.0f, 36.0f, SpawnDensity.HIGH, "Marine Sanctuary", "Glowing Reef", "Aquatic Threat", "$name cruises beneath crystal arches along Thaloria's western lagoon."),
                    spawn("tha_aq_2", "thaloria", "Deep Sea Starlight Trench", 82.0f, 70.0f, SpawnDensity.MEDIUM, "Pelagic Trench", "Deep Ocean", "Crushing Depth", "Deep pelagic channel patrolled by large oceanic predators.")
                )
                flyer -> listOf(
                    spawn("tha_fl_1", "thaloria", "Crystal Spire Citadel Valleys", 31.0f, 45.0f, SpawnDensity.VERY_HIGH, "Citadel Roosts", "Crystal Peaks", "High Danger", "$name nests atop floating crystalline spires."),
                    spawn("tha_fl_2", "thaloria", "Dragon Roost Caldera", 22.0f, 78.0f, SpawnDensity.HIGH, "Wyvern Peaks", "Volcanic Crag", "Extreme Threat", "Thermal updrafts make aerial taming agile.")
                )
                herbivore -> listOf(
                    spawn("tha_hb_1", "thaloria", "Enchanted Fae Glades", 52.0f, 48.0f, SpawnDensity.VERY_HIGH, "Peaceful Herds", "Fae Meadow", "Safe / Serene", "$name grazes safely amid luminous willow groves."),
                    spawn("tha_hb_2", "thaloria", "Whisper Mist Highlands", 42.0f, 68.0f, SpawnDensity.HIGH, "Highland Mist", "Alpine Heath", "Moderate Danger", "Gentle rolling hills with plentiful berries.")
                )
                else -> listOf(
                    spawn("tha_sp_1", "thaloria", "Mystic Elven Redwood Groves", 58.5f, 32.0f, SpawnDensity.HIGH, "Apex Canopy", "Enchanted Redwoods", "High Threat", "Massive sequoias frequented by $name and stealth hunters."),
                    spawn("tha_sp_2", "thaloria", "Crystal Spire Foothills", 34.0f, 52.0f, SpawnDensity.MEDIUM, "Citadel Perimeter", "Arcane Ridges", "High Danger", "Rocky mountain passes overlooking the Citadel.")
                )
            }

            "forglar", "forglar_part_1", "forglar_part_2" -> when {
                aquatic -> listOf(
                    spawn("for_aq_1", mapId, "Glimmering Bay Shallows", 74.0f, 66.0f, SpawnDensity.HIGH, "Luminescent Lagoon", "Crystal Coast", "Aquatic", "$name patrols glowing coral reefs along Forglar's coast.")
                )
                else -> listOf(
                    spawn("for_sp_1", mapId, "Enchanted Mist Highlands", 38.0f, 42.0f, SpawnDensity.HIGH, "Highland Mist", "Enchanted Forest", "Mystic Aura", "$name tracks across lush emerald highlands in morning mist."),
                    spawn("for_sp_2", mapId, "Elderwood Primordial Vale", 58.0f, 52.0f, SpawnDensity.HIGH, "Primordial Canopy", "Deep Vale", "High Threat", "Dense ancient redwoods harboring $name habitats."),
                    spawn("for_sp_3", mapId, "Eastern Dragon Spires", 28.0f, 74.0f, SpawnDensity.MEDIUM, "High Altitude", "Dragon Peaks", "High Danger", "Eastern Forglar peaks favored by aerial & apex tames.")
                )
            }

            "the_volcano", "volcano" -> when {
                aquatic -> listOf(
                    spawn("volc_aq_1", "the_volcano", "Obsidian Lagoon & Outer Sea", 76.0f, 62.0f, SpawnDensity.HIGH, "Coastal Trench", "Black Sand Ocean", "Aquatic", "$name circles the volcanic island reef shelf.")
                )
                else -> listOf(
                    spawn("volc_sp_1", "the_volcano", "Central Magma Caldera", 45.0f, 50.0f, SpawnDensity.VERY_HIGH, "Active Eruption", "Volcano Caldera", "Lethal Heat", "Boiling lava rivers surrounded by fiery $name spawns."),
                    spawn("volc_sp_2", "the_volcano", "Sulfur Badlands & Ash Hills", 35.0f, 38.0f, SpawnDensity.HIGH, "Ash Fields", "Sulfur Desolation", "Extreme Hazard", "Dense deposits of obsidian beside roaming predators."),
                    spawn("volc_sp_3", "the_volcano", "Black Glass Coastline", 65.0f, 60.0f, SpawnDensity.HIGH, "Coastal Beaches", "Tropical Perimeter", "Moderate", "Accessible waterfront beaches for trap construction.")
                )
            }

            "svartalfheim" -> when {
                aquatic -> listOf(
                    spawn("svart_aq_1", "svartalfheim", "Deep Dwarven Canal & Sea", 78.0f, 48.0f, SpawnDensity.HIGH, "Fjord Trench", "Cold Northern Sea", "Aquatic", "$name hunts along frigid coastal shipping lanes.")
                )
                flyer -> emptyList() // Svartalfheim is canonically a strict no-flyer Dwarven realm!
                else -> listOf(
                    spawn("svart_sp_1", "svartalfheim", "Dwarven Gate Mountain Foothills", 40.0f, 48.0f, SpawnDensity.HIGH, "Dwarven Realm", "Mountain Gate", "High Danger", "Strict no-flyer zone; deploy ground caravans when hunting $name."),
                    spawn("svart_sp_2", "svartalfheim", "Gold Cavern Glade", 55.0f, 62.0f, SpawnDensity.HIGH, "Aurum Caverns", "Golden Meadow", "Moderate Threat", "Home to subterranean gold veins and tough wild beasts."),
                    spawn("svart_sp_3", "svartalfheim", "Southern Pine Fjords", 68.0f, 38.0f, SpawnDensity.MEDIUM, "Pine Basin", "Boreal Coast", "Chilly Climate", "Dense pine woods bordered by timber and stone.")
                )
            }

            "bjarnheim", "ark_ice_age" -> when {
                aquatic -> listOf(
                    spawn("ice_aq_1", mapId, "Sub-Zero Glacier Trench", 18.0f, 26.0f, SpawnDensity.HIGH, "Arctic Shelf", "Freezing Ocean", "Hypothermia Hazard", "$name patrols deep under glacial ice sheets.")
                )
                else -> listOf(
                    spawn("ice_sp_1", mapId, "Permafrost Fjord Cliffs", 30.0f, 46.0f, SpawnDensity.HIGH, "Frozen Tundra", "Glacial Ridges", "Extreme Cold", "Bring high-hyperthermic Fur Armor when tracking $name."),
                    spawn("ice_sp_2", mapId, "Geothermal Hot Spring Basin", 64.0f, 48.0f, SpawnDensity.MEDIUM, "Thermal Haven", "Steaming Pines", "Moderate Threat", "Warm mineral basins ideal for taming stations.")
                )
            }

            "lost_protocol" -> listOf(
                spawn("lp_sp_1", "lost_protocol", "Derelict Containment Sector", 42.0f, 52.0f, SpawnDensity.HIGH, "Corrupted Sector", "Tek Ruins", "Extreme Hazard", "$name roams shattered laboratory corridors and cargo bays."),
                spawn("lp_sp_2", "lost_protocol", "Overgrown Test Dome", 58.0f, 64.0f, SpawnDensity.HIGH, "Reclaimed Jungle", "Dome Biosphere", "Moderate Threat", "Lush overgrown testing grounds flanking reactor conduits.")
            )

            "tharat_ancient_sands" -> listOf(
                spawn("tha_s_1", "tharat_ancient_sands", "Sunken Pyramid Sand Sea", 44.0f, 50.0f, SpawnDensity.HIGH, "Desert Dunes", "Great Sand Sea", "Extreme Heat", "Track $name footprints near sandstone ruins at dawn."),
                spawn("tha_s_2", "tharat_ancient_sands", "Subterranean Aquifer Valley", 64.0f, 56.0f, SpawnDensity.MEDIUM, "Aquifer Oasis", "Shaded Canyon", "Safe / Moderate", "Cool aquifer waters attracting varied desert wildlife.")
            )

            "atlantis", "aquatica", "aquaria" -> listOf(
                spawn("aqu_sp_1", mapId, "Abyssal Mariana Trench (800m+)", 72.0f, 52.0f, SpawnDensity.VERY_HIGH, "Oceanic Abyss", "Bottomless Trench", "Crushing Pressure", "Pitch-black depths where $name, Abyssal Leviathans & Mosasaurs roam."),
                spawn("aqu_sp_2", mapId, "Submerged Sea Dome Alpha", 38.5f, 44.0f, SpawnDensity.HIGH, "Sunken Dome", "Oxygen Biosphere", "Safe Enclave", "Massive pressurized glass dome providing air for terrestrial breeding & taming."),
                spawn("aqu_sp_3", mapId, "Bioluminescent Kelp Forest", 48.0f, 26.5f, SpawnDensity.HIGH, "Glowing Forest", "Deep Kelp", "Moderate Danger", "Towering glowing kelp reeds teeming with pelagic life.")
            )

            "islands_of_epoch", "emerald_isles", "shigo_islands" -> when {
                aquatic -> listOf(
                    spawn("islc_aq_1", mapId, "Turquoise Atoll Shelf & Trench", 68.0f, 34.0f, SpawnDensity.VERY_HIGH, "Pelagic Reef", "Coral Atoll", "Aquatic", "$name swims among vibrant coral reefs and sunken shipwrecks.")
                )
                else -> listOf(
                    spawn("islc_sp_1", mapId, "Central Emerald Jungle Island", 46.0f, 48.0f, SpawnDensity.HIGH, "Tropical Rainforest", "Island Interior", "Moderate Threat", "Warm island forests ideal for taming $name."),
                    spawn("islc_sp_2", mapId, "Northern Caldera Peak", 26.0f, 64.0f, SpawnDensity.MEDIUM, "Volcanic Peak", "Basalt Ridge", "High Danger", "Rocky mountain summit overlooking the archipelago.")
                )
            }

            "asarik_asain_lands", "vintal", "amissa", "althemia", "caballus" -> when {
                aquatic -> listOf(
                    spawn("cont_aq_1", mapId, "Deep Coastal Channel & Reef", 74.0f, 34.0f, SpawnDensity.HIGH, "Marine Basin", "Deep Coastline", "Aquatic", "$name patrols offshore sea shelves.")
                )
                else -> listOf(
                    spawn("cont_sp_1", mapId, "Central Steppes & Meadowlands", 52.0f, 48.0f, SpawnDensity.VERY_HIGH, "Open Plains", "Sprawling Steppes", "Moderate Danger", "Wide grasslands where $name ranges alongside wild herds."),
                    spawn("cont_sp_2", mapId, "Northern Alpine Spires & Passes", 32.0f, 62.0f, SpawnDensity.HIGH, "Mountain Frontier", "Alpine Crags", "High Threat", "High-elevation stone arches overlooking dense valleys.")
                )
            }

            else -> listOf(
                spawn("gen_fb_1", mapId, "Central Lowlands & River Plains", 52.0f, 48.0f, SpawnDensity.HIGH, "Indigenous Spawns", "River Valley", "Moderate Threat", "Confirmed wild $name spawns along central water corridors."),
                spawn("gen_fb_2", mapId, "Highland Ridge Perimeter", 38.0f, 62.0f, SpawnDensity.MEDIUM, "Highland Territory", "Alpine Foothills", "High Threat", "Higher level specimens frequently patrol elevated crags.")
            )
        }
    }
}
