package com.example.data

/**
 * Official Creature Roster & Dossier Data for:
 * 1. Birdwatcher's Collection (Mod ID: 1457043 — Author: EliteDodo)
 *    - 11 Creatures: Giant Spino, Torvosaurus, Shonisaurus, Birdwatcher Saurophaganax,
 *      Birdwatcher Austroraptor, Maip, Birdwatcher Dilophosaurus, Tupandactylus,
 *      Mapusaurus, Birdwatcher Argentinosaurus, Birdwatcher Ceratosaurus
 * 2. Sparky (Freemium) (Mod ID: 1101570 — Author: brunoamaraltm)
 *    - Sparky (Nocturnal sleep tame dragon companion with Level 50 Skill Tree & Jetpack Mode)
 * 3. Cyrus' Dragons: Drakyros (Mod ID: 1395262 — Author: cyrusCreates)
 *    - Drakyros & Aberrant Drakyros (Charge-based lightning dragon & wingless Aberration variant)
 * 4. Additional Creatures: Wild Ark (Mod ID: 1009115 / Steam Guide: 3232207657 — Author: TheRealShadlos)
 *    - 14 Creatures: Aerosteon, Albertosaurus, Cedarosaurus, Apatosaurus, Anteosaurus,
 *      Angaturama, Brachauchenius, Magnapaulia, Skorpiovenator, Gigatitan, Torosaurus,
 *      Phosphatodraco, Wild Ark Brachiosaurus, Wild Ark Concavenator
 * 5. Pyria Standalones: Orthros (Mod ID: 1200419 — Author: TheRealShadlos)
 *    - Orthros (Two-headed mammal-like dragon with Alpha Mimicry & Fusion-Fission grouping)
 */
object BirdwatcherSparkyDrakyrosWildArkData {

    const val BIRDWATCHER_MOD_ID = "1457043"
    const val BIRDWATCHER_MOD_NAME = "Birdwatcher's Collection"
    const val BIRDWATCHER_AUTHOR = "EliteDodo"

    const val SPARKY_MOD_ID = "1101570"
    const val SPARKY_MOD_NAME = "Sparky (Freemium)"
    const val SPARKY_AUTHOR = "brunoamaraltm"

    const val DRAKYROS_MOD_ID = "1395262"
    const val DRAKYROS_MOD_NAME = "Cyrus' Dragons: Drakyros"
    const val DRAKYROS_AUTHOR = "cyrusCreates"

    const val WILD_ARK_MOD_ID = "1009115"
    const val WILD_ARK_STEAM_ID = "3232207657"
    const val WILD_ARK_MOD_NAME = "Additional Creatures: Wild Ark"
    const val WILD_ARK_AUTHOR = "TheRealShadlos"

    const val ORTHROS_MOD_ID = "1200419"
    const val ORTHROS_MOD_NAME = "Pyria Standalones: Orthros"
    const val ORTHROS_AUTHOR = "TheRealShadlos"

    // =========================================================================
    // 1. BIRDWATCHER'S COLLECTION (Mod ID: 1457043 — 11 Dinosaurs & Reptiles)
    // =========================================================================
    fun getBirdwatcherCollectionCreatures(): List<CreatureEntity> {
        return listOf(
            // 1. Giant Spino
            CreatureEntity(
                id = "bw_giant_spino",
                name = "Giant Spino",
                speciesName = "Spinosaurus aegyptiacus gigas (Birdwatcher)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore / Piscivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Exceptional Kibble > Raw Mutton > Raw Prime Fish Meat",
                tamingStrategy = "BIRDWATCHER'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Taming Method: Knockout (KO).\n" +
                    "• Drag Weight: 950.\n" +
                    "• Has Normal, Aberrant, X-Variant (Gen1), and Alpha variants. Defeating Alpha Giant Spinos awards high-quality Giant Spino Saddles, blueprints, chibi pets, and Element.",
                wildNotes = "BIRDWATCHER'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drag Weight: 950.\n" +
                    "• Spawn Locations: Ext_DinoSpawnEntries_Forest, DinoSpawnEntries_InlandWater, AB_DinoSpawnEntries_ElementalChamber, DinoSpawnEntries_InlandWater_Generic, DinoSpawnEntries_Water_Shallow_LC.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION SCALE PATTERNS & PASSIVE ABILITIES:\n" +
                    "• Passive 1 (Water Affinity & Gain): Amphibious creatures and fast-swimming creatures near Giant Spino gain a +10% boost.\n" +
                    "• Passive 2 (Natural Armor): Base natural armor of 5, plus (wild + mutation Health points) / 2 up to a maximum of 80 natural armor.\n" +
                    "• Passive 3 (Four Switchable Scale Patterns via Left CTRL):\n" +
                    "  - Normal Scale Mode: Balanced combat stats.\n" +
                    "  - Hardening (Red): Immune to red negative debuffs and +40% damage reduction (2x stamina drain, 50% stamina recovery).\n" +
                    "  - Thorn (Green): 25% melee damage reflection and +25% melee damage (+10% on Aberrant variant with built-in Charge Light); disables HP recovery while active.\n" +
                    "  - Regeneration (Cyan): Killing aquatic creatures restores (1% max HP × target size coefficient), up to 1000 HP per kill.",
                baseHealth = 2200,
                baseStamina = 650,
                baseOxygen = 9999,
                baseFood = 4500,
                baseWeight = 950,
                baseMelee = 360,
                baseTorpor = 3200,
                torporDepletionRate = "Fast",
                saddleLevel = 85,
                saddleCrafting = "Birdwatcher Giant Spino Saddle (Smithy / Alpha Giant Spino Drop)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite / Tail Flick): 360 base damage bite; looking backward triggers a 240 base damage Tail Flick with strong knockback.\n" +
                    "• Right Click (Claw / Charged Bite — switch with Q): Two-hit claw combo for 480 total base damage + 2 stacks of Bleeding (240 + 1 stack underwater). Hold Right Click for Accumulated Power Bite (500–1500 base damage, 50% armor piercing + bleed, 15s CD).\n" +
                    "• C Key (Roar): Removes fear from allies and boosts attack by +10% (60s CD).\n" +
                    "• R Key (Rest): Below 50% HP, recovers 0.5% max HP/sec while stationary.\n" +
                    "• Spacebar (Stomp): 700 base AoE damage, knockback, and lameness (15s independent cooldown per leg).\n" +
                    "• Underwater Thrust Bite: 800 base damage forward dash scaling with target drag weight; killing a target immediately resets its 15s cooldown.\n" +
                    "• Left CTRL: Cycle Normal, Red, Green, and Cyan scale patterns.",
                harvestingRatings = "Raw Prime Fish Meat: 5/5 ★★★★★ | Raw Prime Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/GiantSpino/GiantSpino_Character_BP_BC.GiantSpino_Character_BP_BC'\" 200 0 0 150\ncheat spawndino \"Blueprint'/BirdwatcherCollection/GiantSpino/GiantSpino_Character_BP_BC_Alpha.GiantSpino_Character_BP_BC_Alpha'\" 200 0 0 150",
                dossierUrl = "https://i.ytimg.com/vi/qJ4bo3bc-RU/maxresdefault.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 220,
                iconKey = "spino",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Raw Mutton > Raw Prime Fish Meat"
            ),

            // 2. Torvosaurus
            CreatureEntity(
                id = "bw_torvosaurus",
                name = "Torvosaurus",
                speciesName = "Torvosaurus tanneri (Birdwatcher)",
                timePeriod = "Late Jurassic",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "BIRDWATCHER'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Taming Method: Knockout (KO).\n" +
                    "• Drag Weight: 550.\n" +
                    "• Known as the 'Barbarian King', relying on sturdy hide, brute force, and its Indomitable passive when below 25% HP.",
                wildNotes = "BIRDWATCHER'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drag Weight: 550.\n" +
                    "• Spawn Locations: DinoSpawnEntriesMountain, SE_DinoSpawnEntriesMountain, DinoSpawnEntriesRedwoods, Ext_DinoSpawnEntries_DesertMountain, DinoSpawnEntries_Dark_Mountain, Gen1 Volcano.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION PASSIVE SKILLS:\n" +
                    "• Passive 1 (Strong Confrontation): Deals +15% extra damage and takes 15% less damage against Alpha/elite creatures, bosses, and creatures with Drag Weight >= 700.\n" +
                    "• Passive 2 (Indomitable): When HP drops below 25%, automatically clears all red negative debuffs, fully restores Stamina, grants torpor immunity, and provides +20% damage and +20% damage reduction for 90s (210s CD, stacks additively with Block Mode).\n" +
                    "• Passive 3 (Morrison's Top Flank): Takes 25% reduced damage from targets afflicted with Lameness/Limp.",
                baseHealth = 1350,
                baseStamina = 500,
                baseOxygen = 150,
                baseFood = 3500,
                baseWeight = 620,
                baseMelee = 90,
                baseTorpor = 2100,
                torporDepletionRate = "Medium",
                saddleLevel = 75,
                saddleCrafting = "Birdwatcher Torvosaurus Saddle (Smithy)",
                specialAbilities = "⚔️ SKILLS & COMBAT READINESS:\n" +
                    "• Left Click (Bite): 90 base damage; eating corpses grants a Quick Regeneration buff.\n" +
                    "• Right Click (Wound Bite): 103 base damage; inflicts Wound for 8s (-50% enemy armor and 2% max HP/sec bleed). Attacking a Wounded target grants 15% lifesteal (12s CD; Torvosaurus is immune to Wound).\n" +
                    "• C Key (Combat Readiness Roar): Fills Combat Readiness bar by attacking or taking hits (UI turns yellow when full); unleashes a roar granting self and allies +25% damage, +25% speed, knockback resistance for 60s, and 30s Perseverance.\n" +
                    "• X Key (Stomp): 98 base damage, knockback, and Limp debuff (10s CD).\n" +
                    "• R Key (Rest / Parry Bash): Restores 0.5% max HP/sec up to 50% HP; in Block/Parry Mode, pressing R executes a 52 base damage Bash that damages metal structures.\n" +
                    "• Left CTRL (Block Mode): Toggles Block Mode (+20% damage reduction and turn-in-place); disengaging unleashes a 35 base damage knockback wave.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Raw Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/Torvosaurus/Torvosaurus_Character_BP_BC.Torvosaurus_Character_BP_BC'\" 200 0 0 150\ncheat spawndino \"Blueprint'/BirdwatcherCollection/Torvosaurus/Alpha/Torvosaurus_Character_BP_BC_Alpha.Torvosaurus_Character_BP_BC_Alpha'\" 200 0 0 150",
                dossierUrl = "https://i.ytimg.com/vi/E2i1B6pMn5g/maxresdefault.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 221,
                iconKey = "torvosaurus",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat"
            ),

            // 3. Shonisaurus
            CreatureEntity(
                id = "bw_shonisaurus",
                name = "Shonisaurus",
                speciesName = "Shonisaurus popularis (Birdwatcher)",
                timePeriod = "Late Triassic",
                diet = "Piscivore / Carnivore",
                temperament = "Neutral (Aggressive to Drag Weight >= 250)",
                tamingMethod = "Peaceful / Passive Tame (Unlocked at Level 84)",
                preferredFood = "Exceptional Kibble (BC Kibble)",
                tamingStrategy = "BIRDWATCHER'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Required Level: Level 84.\n" +
                    "• Taming Method: Peaceful / Passive taming using Exceptional Kibble (BC Kibble).\n" +
                    "• Note: Neutral temperament toward survivors, but aggressively attacks wild creatures with Drag Weight >= 250. Clear nearby large sea predators before feeding.",
                wildNotes = "BIRDWATCHER'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drag Weight: 1500.\n" +
                    "• Spawn Locations: DinoSpawnEntries_DarkWater_Mosa (Deep Ocean).\n" +
                    "• Supports both a Regular Saddle and a Platform Saddle.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION PASSIVE EFFECTS:\n" +
                    "• Passive 1: Immune to Cnidaria shock, Electrophorus stun, and Tusoteuthis ink debuff.\n" +
                    "• Passive 2: 50% weight reduction for all resources in its inventory.\n" +
                    "• Passive 3 (Squid & Ammonite Slayer): Deals +50% extra damage and takes 50% less damage against Tusoteuthis and Ammonite; killing them (or force-feeding BC Kibble via the radial wheel) grants the Energized buff (1.5x damage).\n" +
                    "• Passive 4 (Abyssal Cruiser): Sprinting in deep water or near the seafloor consumes zero Stamina.\n" +
                    "• Passive 5: Ignored by wild creatures from long distance (4500+ range).",
                baseHealth = 2800,
                baseStamina = 750,
                baseOxygen = 9999,
                baseFood = 5000,
                baseWeight = 1500,
                baseMelee = 76,
                baseTorpor = 3500,
                torporDepletionRate = "Slow",
                saddleLevel = 84,
                saddleCrafting = "Birdwatcher Shonisaurus Regular Saddle & Shonisaurus Platform Saddle",
                specialAbilities = "⚔️ SKILLS:\n" +
                    "• Left Click (Armor-Penetrating Bite): 76 base damage; reduces enemy armor with the same armor-penetration effect as Amargasaurus spines.\n" +
                    "• Right Click (Tail Whip): 90 base damage; inflicts Trike stun and leg injury on targets with Drag Weight <= 550.\n" +
                    "• C Key (Internal Bleeding Roar): 30s CD; inflicts Internal Bleeding on enemies within 6000 range for 10s (0.2% max HP every 0.5s, or every 0.25s if the target is running; Shonisaurus is immune).\n" +
                    "• X Key (Crush): 150 base damage multiplied by (1000 / Target Drag Weight), clamped between 1x and 5x damage against smaller targets!\n" +
                    "• Left CTRL (Abyssal Fear): 180s CD; terrifies creatures with Drag Weight <= 550 within 3000 range.",
                harvestingRatings = "Bio Toxin & Black Pearls: 5/5 ★★★★★ | Raw Prime Fish Meat: 5/5 ★★★★★ | All Resources: 50% Weight Reduction",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/Shonisaurus/Shonisaurus_Character_BP_BC.Shonisaurus_Character_BP_BC'\" 200 0 0 150\ncheat spawndino \"Blueprint'/BirdwatcherCollection/Shonisaurus/Alpha/Shonisaurus_Character_BP_BC_Alpha.Shonisaurus_Character_BP_BC_Alpha'\" 200 0 0 150",
                dossierUrl = "https://i.ytimg.com/vi/YUWAtdUz5GQ/maxresdefault.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 222,
                iconKey = "shonisaurus",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble (BC Kibble — Passive Tame at Level 84)"
            ),

            // 4. Birdwatcher Saurophaganax
            CreatureEntity(
                id = "bw_saurophaganax",
                name = "Birdwatcher Saurophaganax",
                speciesName = "Saurophaganax maximus (Birdwatcher)",
                timePeriod = "Late Jurassic",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout During Weakened State (Post-Bloodburning)",
                preferredFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "BIRDWATCHER'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Saurophaganax can ONLY be tranquilized and tamed while in its Weakened state immediately after its Bloodburning mode ends!\n" +
                    "• Engage or bait it into activating Bloodburning mode (drains 0.5% max HP/sec until it drops below 10% HP or exits Bloodburn), then fire tranq darts while it is Weakened.",
                wildNotes = "BIRDWATCHER'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Spawn Locations: The Island (Mountain, Grassland), Scorched Earth (SE_Mountain), Extinction (Wasteland_North), Lost Island (Dark_Mountain), and Mountain_Generic on other maps.\n" +
                    "• Wild Saurophaganax in Bloodburning mode can damage metal structures.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION PASSIVES & BLOODBURNING MODE:\n" +
                    "• Passive 1 (Herbivore & Titan Slayer): Gains +23% damage reduction vs all non-carnivores, plus an additive +29% DR vs herbivores with Drag Weight >= 550 and +19% DR vs sauropods.\n" +
                    "• Passive 2: Immune to Limp and Heal Reduction debuffs; deals +25% bonus damage to targets afflicted with Saurophaganax Limp.\n" +
                    "• Passive 3 (Gang Buff): Stacks up to 3 times (+5% Attack and +5% Defense per stack).\n" +
                    "• Bloodburning Mode: Drains 0.5% max HP/sec while active in exchange for +35% damage, +25% damage reduction, +20% attack speed, 50% reduced stamina drain, +50% movement speed, +50% healing effectiveness, and knockback resistance (auto-ends below 10% HP).",
                baseHealth = 1500,
                baseStamina = 520,
                baseOxygen = 150,
                baseFood = 3600,
                baseWeight = 640,
                baseMelee = 79,
                baseTorpor = 2300,
                torporDepletionRate = "Immune Until Weakened Post-Bloodburn",
                saddleLevel = 78,
                saddleCrafting = "Birdwatcher Saurophaganax Saddle (Smithy)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): Damages stone structures; in Bloodburn state, 50% chance to perform a double bite (2x 80% base damage).\n" +
                    "• Right Click (Axe Bite): Inflicts Allosaurus Bleeding and grants self rapid regeneration (1% max HP every 3s for 15s); becomes a double bite in Bloodburn state.\n" +
                    "• C Key (Roar): +17% ally damage and -19% enemy damage for 31s.\n" +
                    "• R Key (Headbutt / 6-Hit Trample): Knockback + Saurophaganax Limp; in Bloodburn state, unleashes a 6-hit trampling combo at 79 base damage per hit.\n" +
                    "• X Key (Claw Slash & Execution Grab): Reduces target healing by 37% and grabs targets with Drag Weight <= 250 (Left Click while holding executes for 250 armor-ignoring damage with 15% lifesteal; in Bloodburn state becomes a 1.6x stationary triple strike).",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Raw Meat: 5/5 ★★★★★ | Hide & Keratin: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"Blueprint'/Game/Mods/BirdwatcherCollection/Saurophaganax/Saurophaganax_Character_BP.Saurophaganax_Character_BP'\" 500 0 0 150",
                dossierUrl = "https://i.ytimg.com/vi/rupajY_I9kI/maxresdefault.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 223,
                iconKey = "saurophaganax",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat (Tranquilize in Weakened State)"
            ),

            // 5. Birdwatcher Austroraptor
            CreatureEntity(
                id = "bw_austroraptor",
                name = "Birdwatcher Austroraptor",
                speciesName = "Austroraptor cabazai (Birdwatcher)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore / Piscivore",
                temperament = "Aggressive",
                tamingMethod = "Passive Tame",
                preferredFood = "Regular Kibble > Raw Prime Fish Meat > Raw Mutton",
                tamingStrategy = "BIRDWATCHER'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Taming Method: Passive Tame.\n" +
                    "• Drag Weight: 250.\n" +
                    "• Approach carefully in swamp and hotspring biomes with preferred kibble or prime fish in your last hotbar slot.",
                wildNotes = "BIRDWATCHER'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drag Weight: 250.\n" +
                    "• Spawn Locations: DinoSpawnEntriesSwamp, DinoSpawnEntriesSwamp_Generic, DinoSpawnEntries_Hotsprings_G_LC, AB_DinoSpawnEntries_TwitchFertileLand.\n" +
                    "• Wild kicks have a chance to inflict torpor.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION PASSIVE ABILITIES:\n" +
                    "• Passive 1 (Inventory Resource Conversion): Special resource conversion recipes can be crafted directly inside Austroraptor's inventory.\n" +
                    "• Passive 2 (Austroraptor Wet Buff): Contact with water grants the Austroraptor Wet Buff, providing +25% melee damage and complete immunity to Fire debuffs.",
                baseHealth = 650,
                baseStamina = 420,
                baseOxygen = 450,
                baseFood = 2200,
                baseWeight = 340,
                baseMelee = 42,
                baseTorpor = 950,
                torporDepletionRate = "Medium",
                saddleLevel = 40,
                saddleCrafting = "Birdwatcher Austroraptor Saddle (Smithy)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): Fast snapping bite.\n" +
                    "• Right Click (Bleed Kick): Jumping talon kick that inflicts the Deinonychus stacking bleed effect.\n" +
                    "• C Key (Scalding Water Spray): Sprays pressurized water that inflicts the Scald debuff on enemies while granting the Austroraptor Wet Buff (+25% damage & fire immunity) to friendly amphibious creatures.",
                harvestingRatings = "Raw Fish Meat & Prime Fish: 5/5 ★★★★★ | Raw Meat & Hide: 4/5 ★★★★☆",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/Austroraptor/Austroraptor_Character_BP_BC.Austroraptor_Character_BP_BC'\" 200 0 0 150\ncheat spawndino \"Blueprint'/BirdwatcherCollection/Austroraptor/Alpha/Austroraptor_Character_BP_BC_Alpha.Austroraptor_Character_BP_BC_Alpha'\" 200 0 0 150",
                dossierUrl = "https://i.ytimg.com/vi/dvt65ge-y2I/maxresdefault.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 224,
                iconKey = "raptor",
                kibbleType = "Regular Kibble",
                dododexTamingFood = "Regular Kibble > Raw Prime Fish Meat > Raw Mutton (Passive)"
            ),

            // 6. Maip
            CreatureEntity(
                id = "bw_maip",
                name = "Maip",
                speciesName = "Maip macrothorax (Birdwatcher)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive (Hyper-Aggressive at Night)",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "BIRDWATCHER'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Taming Method: Knockout (KO).\n" +
                    "• Drag Weight: 500.\n" +
                    "• Caution: At night, Maip gains the 'Night Feeder' buff, which dramatically increases its aggression and Torpor depletion rate! Tranquilize during daylight hours or bring abundant Narcotics/Bio Toxin.",
                wildNotes = "BIRDWATCHER'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drag Weight: 500.\n" +
                    "• Spawn Locations: DinoSpawnEntriesSnow, DinoSpawnEntriesSnow_Generic, AB_DinoSpawnEntries_TwitchBioLand, DinoSpawnEntries_TW_Mountain, DinoSpawnEntriesSnow_Astraeos.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION PASSIVE ABILITIES:\n" +
                    "• Passive 1 (Night Feeder & Cloak): Becomes stronger at night and gains a Megaraptor-style stealth cloak at night or while in Ambush Mode.\n" +
                    "• Passive 2 (Arctic Apex): In low-temperature snow environments, movement speed increases by +20% and running consumes ZERO Stamina!\n" +
                    "• Passive 3 (Rider Protection): Grants the rider full temperature insulation and prevents the rider from being grabbed.\n" +
                    "• Passive 4 (Backstab Ambush): Deals 1.5x damage when striking creatures facing away from it.\n" +
                    "• Passive 5 (Bloodbath Meter): Attacks fill its Bloodbath meter; each 1% grants +0.25 HP/sec regeneration.",
                baseHealth = 1280,
                baseStamina = 540,
                baseOxygen = 150,
                baseFood = 3400,
                baseWeight = 560,
                baseMelee = 68,
                baseTorpor = 2200,
                torporDepletionRate = "Medium by Day / Very Fast at Night (Night Feeder)",
                saddleLevel = 72,
                saddleCrafting = "Birdwatcher Maip Saddle (Smithy)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Lifesteal Bite): Bite with built-in 5% lifesteal.\n" +
                    "• Right Click (90% Armor-Piercing Claw Strike): Devastating scythe-claw slash with 90% armor penetration; holding Right Click unleashes continuous slashes culminating in a double claw strike.\n" +
                    "• C Key (Yuty-Style Fear Roar): Terrifies creatures with Drag Weight <= 250 during the day, or Drag Weight <= 450 at night.\n" +
                    "• X Key (Ambush Cloak Mode): Cloaks and reduces enemy aggro radius; pressing X again exits Ambush Mode with a powerful Hunting Buff.\n" +
                    "• Spacebar Hold (Bloodbath Roar): Restores 50 HP/sec and grants immunity to Bleed and negative debuffs.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Hide & Pelt: 5/5 ★★★★★ | Chitin: 4/5 ★★★★☆",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/Maip/Maip_Character_BP_BC.Maip_Character_BP_BC'\" 200 0 0 150\ncheat spawndino \"Blueprint'/BirdwatcherCollection/Maip/Alpha/Maip_Character_BP_BC_Alpha.Maip_Character_BP_BC_Alpha'\" 200 0 0 150",
                dossierUrl = "https://i.ytimg.com/vi/yGZ9lDGrDW4/maxresdefault.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 225,
                iconKey = "maip",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat"
            ),

            // 7. Birdwatcher Dilophosaurus
            CreatureEntity(
                id = "bw_dilophosaurus",
                name = "Birdwatcher Dilophosaurus",
                speciesName = "Dilophosaurus wetherilli (Birdwatcher Overhaul)",
                timePeriod = "Early Jurassic",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Regular Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "BIRDWATCHER'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Taming Method: Knockout (KO).\n" +
                    "• Drag Weight: 300.\n" +
                    "• A large, rideable, paleo-accurate venomous theropod overhaul with a dedicated Dilo Venom resource pool and illusion-cloning capabilities.",
                wildNotes = "BIRDWATCHER'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drag Weight: 300.\n" +
                    "• Spawn Locations: The Island (Grassland, Mountain), Aberration (AB_TwitchFertileLand), Extinction (Ext_Forest), Genesis Part 1 (Gen1_Bog_Plains), Lost Colony (Dark_Mountain), and Grassland/Mountain_Generic.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION VENOM SYSTEM & PASSIVES:\n" +
                    "• Dilo Venom Pool: Max Venom = (base + mutation Damage points) × 20. Regenerates 10s after skill use (full recovery in ~200s), or consume Bio Toxin to restore 10 Venom per unit.\n" +
                    "• Bio Toxin Storage: 75% weight reduction and 5x extended spoil time for Bio Toxin.\n" +
                    "• Deadly Venom Armor Shred & Drain: Bite ramps up Deadly Venom over 20s to drain (50 base HP × Melee Damage Multiplier)/sec and shred -50% enemy armor! Hitting a max-venom target grants Rapid Regeneration.\n" +
                    "• Gang Bonus: Stacks up to 4 times (+17.5% damage and +7.5% damage reduction per stack; 1.5x damage and 75% DR against targets afflicted by Deadly Venom).",
                baseHealth = 850,
                baseStamina = 450,
                baseOxygen = 150,
                baseFood = 2500,
                baseWeight = 400,
                baseMelee = 50,
                baseTorpor = 1200,
                torporDepletionRate = "Medium",
                saddleLevel = 45,
                saddleCrafting = "Birdwatcher Dilophosaurus Saddle (GFI DilophosaurusSaddle_BC_C 1 0 0)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Deadly Venom Bite): Inflicts and extends Deadly Venom up to 30s; harvesting corpses grants Rapid Regeneration and bonus Bio Toxin equal to 10% of Raw Meat harvested.\n" +
                    "• Right Click (Venom Spit — 25 Venom): Inflicts 200% damage as instant Torpor + 350% damage as Torpor over 5s, applies 10s Sense Loss (-75% movement speed), and drains 100 Food.\n" +
                    "• C Key (Fear Roar): Applies Parasaur Fear to enemy creatures with Drag Weight <= 300 within 3000 radius (45s CD).\n" +
                    "• Left CTRL Hold (Crouch Mode): Reduces enemy aggro, grants knockback immunity (-20% speed), and upgrades Right Click Venom Spit into a Double Shot!\n" +
                    "• X Key (Predator Vision): Thermal predator vision.\n" +
                    "• O Key (Summon Dilophosaurus Illusion — costs 50 + 10% max Venom): Summons a clone inheriting 50% of the original's stats for 60s!",
                harvestingRatings = "Bio Toxin: 5/5 ★★★★★ (Auto-harvests from corpses, 75% WR) | Raw Meat & Hide: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/Dilophosaurus/Dilophosaurus_Character_BP_BC.Dilophosaurus_Character_BP_BC'\" 200 0 0 150\nadmincheat SDF Dilophosaurus_Character_BP_BC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/250ykkjIy9o/maxresdefault.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 226,
                iconKey = "dilo",
                kibbleType = "Regular Kibble",
                dododexTamingFood = "Regular Kibble > Raw Mutton > Raw Prime Meat"
            ),

            // 8. Tupandactylus (Birdwatcher's Collection Roadmap / Roster)
            CreatureEntity(
                id = "bw_tupandactylus",
                name = "Tupandactylus",
                speciesName = "Tupandactylus imperator (Birdwatcher)",
                timePeriod = "Early Cretaceous",
                diet = "Omnivore / Piscivore",
                temperament = "Skittish / Neutral",
                tamingMethod = "Knockout Tame (Bola / Net)",
                preferredFood = "Regular Kibble > Raw Prime Fish Meat > Giant Bee Honey",
                tamingStrategy = "BIRDWATCHER'S COLLECTION TAMING GUIDE:\n" +
                    "• Immobilize with a Bola or Net Projectile before it takes flight, then tranquilize with headshots targeting its massive cranial sail crest.",
                wildNotes = "BIRDWATCHER'S COLLECTION ROSTER NOTES:\n" +
                    "• Famous for its sweeping, vividly colored soft-tissue cranial crest, Tupandactylus glides effortlessly along coastal cliffs, jungle canopies, and riverbanks.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION UTILITY & FLIGHT:\n" +
                    "• An agile aerial scout capable of multi-directional wall-clinging, sharp thermal turns, and rapid fish skimming across water surfaces.",
                baseHealth = 520,
                baseStamina = 480,
                baseOxygen = 150,
                baseFood = 1800,
                baseWeight = 320,
                baseMelee = 35,
                baseTorpor = 780,
                torporDepletionRate = "Fast",
                saddleLevel = 42,
                saddleCrafting = "Birdwatcher Tupandactylus Saddle (Smithy)",
                specialAbilities = "• Cranial Crest Thermal Glide: High-speed directional gliding and cliff latching.\n• Surface Skim Bite: Snatches fish directly from river surfaces mid-flight.",
                harvestingRatings = "Raw Prime Fish Meat: 4/5 ★★★★☆ | Hide: 3/5 ★★★☆☆",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/Tupandactylus/Tupandactylus_Character_BP_BC.Tupandactylus_Character_BP_BC'\" 200 0 0 150",
                dossierUrl = "https://upload.wikimedia.org/wikipedia/commons/7/78/Tupandactylus_skeleton_-_Museu_Nacional%2C_Rio_de_Janeiro.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 227,
                iconKey = "tapejara",
                kibbleType = "Regular Kibble",
                dododexTamingFood = "Regular Kibble > Raw Prime Fish Meat > Giant Bee Honey"
            ),

            // 9. Mapusaurus (Birdwatcher's Collection Roadmap / Roster)
            CreatureEntity(
                id = "bw_mapusaurus",
                name = "Mapusaurus",
                speciesName = "Mapusaurus roseae (Birdwatcher)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive (Pack Apex)",
                tamingMethod = "Knockout Tame (Metal Gate Trap)",
                preferredFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "BIRDWATCHER'S COLLECTION TAMING GUIDE:\n" +
                    "• A giant carcharodontosaurid related to Giganotosaurus that hunts in coordinated packs to bring down titan-class sauropods. Isolate one individual in a metal gateway trap and tranquilize.",
                wildNotes = "BIRDWATCHER'S COLLECTION ROSTER NOTES:\n" +
                    "• Unlike solitary Giganotosaurus, Mapusaurus roams badlands and mountain plateaus in small family packs, using serrated blade-teeth to shear flesh from massive herbivores.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION PACK & BLEED MECHANICS:\n" +
                    "• Gains a stacking Pack Tear aura when allied Mapusaurus are nearby, increasing bleed severity and resistance against giant sauropods and bosses.",
                baseHealth = 1950,
                baseStamina = 500,
                baseOxygen = 150,
                baseFood = 4000,
                baseWeight = 780,
                baseMelee = 95,
                baseTorpor = 3100,
                torporDepletionRate = "Fast",
                saddleLevel = 88,
                saddleCrafting = "Birdwatcher Mapusaurus Saddle (Smithy)",
                specialAbilities = "• Flesh-Shearing Bite: Inflicts deep carcharodontosaurid hemorrhage.\n• Sauropod Hunter Pack Roar: Boosts pack damage against targets with Drag Weight >= 700.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Raw Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/Mapusaurus/Mapusaurus_Character_BP_BC.Mapusaurus_Character_BP_BC'\" 200 0 0 150",
                dossierUrl = "https://i.ytimg.com/vi/N3ht0LhkF00/maxresdefault.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 228,
                iconKey = "giga",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat"
            ),

            // 10. Birdwatcher Argentinosaurus
            CreatureEntity(
                id = "bw_argentinosaurus",
                name = "Birdwatcher Argentinosaurus",
                speciesName = "Argentinosaurus huinculensis (Birdwatcher)",
                timePeriod = "Late Cretaceous",
                diet = "Herbivore",
                temperament = "Docile / Territorial",
                tamingMethod = "Passive / Siege Tame",
                preferredFood = "Extraordinary Kibble > Exceptional Kibble > Crops",
                tamingStrategy = "BIRDWATCHER'S COLLECTION TAMING GUIDE:\n" +
                    "• One of the largest land animals to ever walk the Earth. Approach with high-tier kibble or siege-weaken according to server config.",
                wildNotes = "BIRDWATCHER'S COLLECTION ROSTER NOTES:\n" +
                    "• A colossal titanosaurian sauropod whose footsteps shake the plains; virtually immune to small and medium predators.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION MOBILE FORTRESS:\n" +
                    "• Serves as a living siege fortress and mobile base carrier capable of crushing stone and metal fortifications with seismic stomps.",
                baseHealth = 4500,
                baseStamina = 600,
                baseOxygen = 150,
                baseFood = 8000,
                baseWeight = 3000,
                baseMelee = 140,
                baseTorpor = 6000,
                torporDepletionRate = "Slow",
                saddleLevel = 95,
                saddleCrafting = "Birdwatcher Argentinosaurus Platform Saddle (Smithy)",
                specialAbilities = "• Seismic Titan Stomp: Massive AoE shockwave.\n• Sweeping Tail Crusher: High-knockback rear defense.\n• Colossus Weight Capacity: Carries immense quantities of building materials.",
                harvestingRatings = "Berries & Crops: 5/5 ★★★★★ | Wood & Thatch: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/Argentinosaurus/Argentinosaurus_Character_BP_BC.Argentinosaurus_Character_BP_BC'\" 200 0 0 150",
                dossierUrl = "https://upload.wikimedia.org/wikipedia/commons/0/06/Argentinosaurus_skeleton%2C_PLoS_ONE.png",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 229,
                iconKey = "bronto",
                kibbleType = "Extraordinary Kibble",
                dododexTamingFood = "Extraordinary Kibble > Exceptional Kibble > Sweet Vegetable Cake"
            ),

            // 11. Birdwatcher Ceratosaurus
            CreatureEntity(
                id = "bw_ceratosaurus",
                name = "Birdwatcher Ceratosaurus",
                speciesName = "Ceratosaurus nasicornis (Birdwatcher)",
                timePeriod = "Late Jurassic",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Superior Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "BIRDWATCHER'S COLLECTION TAMING GUIDE:\n" +
                    "• Trap in a stone doorway pen and tranquilize with Tranq Darts. Watch out for its horn gore charge.",
                wildNotes = "BIRDWATCHER'S COLLECTION ROSTER NOTES:\n" +
                    "• A horned Jurassic predator with osteoderm armor running down its spine and elongated blade-like upper teeth.",
                domesticatedNotes = "BIRDWATCHER'S COLLECTION COMBAT MOUNT:\n" +
                    "• Combines fast sprint speed with bleeding horn thrusts and osteoderm damage resistance.",
                baseHealth = 1050,
                baseStamina = 460,
                baseOxygen = 150,
                baseFood = 3000,
                baseWeight = 500,
                baseMelee = 64,
                baseTorpor = 1650,
                torporDepletionRate = "Medium",
                saddleLevel = 65,
                saddleCrafting = "Birdwatcher Ceratosaurus Saddle (Smithy)",
                specialAbilities = "• Nasal Horn Gore: Armor-piercing charge that inflicts bleeding.\n• Osteoderm Back Plating: Reduces incoming projectile and bite damage.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Chitin & Keratin: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"Blueprint'/BirdwatcherCollection/Ceratosaurus/Ceratosaurus_Character_BP_BC.Ceratosaurus_Character_BP_BC'\" 200 0 0 150",
                dossierUrl = "https://i.ytimg.com/vi/4PDOaNH00wo/maxresdefault.jpg",
                isModded = true,
                modName = BIRDWATCHER_MOD_NAME,
                modId = BIRDWATCHER_MOD_ID,
                pageNumber = 230,
                iconKey = "carno",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Raw Mutton > Raw Prime Meat"
            )
        )
    }

    // =========================================================================
    // 2. SPARKY (FREEMIUM) (Mod ID: 1101570 — Author: brunoamaraltm)
    // =========================================================================
    fun getSparkyModCreatures(): List<CreatureEntity> {
        return listOf(
            CreatureEntity(
                id = "sparky_dragon",
                name = "Sparky",
                speciesName = "Draco scintilla (Sparky Companion Dragon)",
                timePeriod = "Fantasy / Mythic Ascended",
                diet = "Omnivore / Carnivore",
                temperament = "Friendly by Day / Sleeps at Night",
                tamingMethod = "Nocturnal Sleep Stealth Passive Tame",
                preferredFood = "Extraordinary Kibble > Exceptional Kibble > Raw Mutton > Sweet Vegetable Cake",
                tamingStrategy = "SPARKY (MOD ID: 1101570 by brunoamaraltm) OFFICIAL TAMING GUIDE:\n" +
                    "• Wait for Nightfall: Sparky cannot be tamed during the day—it only curls up and goes to sleep once the sun sets.\n" +
                    "• Approach Stealthily: Wait until Sparky is sound asleep at night so you do not startle or wake it.\n" +
                    "• Offer Food: Place its preferred food in your last hotbar slot and feed it while sleeping to gain its trust and claim Sparky as your dragon companion!",
                wildNotes = "SPARKY MOD OVERVIEW & ECOLOGY:\n" +
                    "• Created by brunoamaraltm (CurseForge Project ID: 1101570).\n" +
                    "• Sparky is a versatile, expressive fantasy dragon companion designed for exploration, aerial propulsion, resource gathering, and combat.\n" +
                    "• Wild Sparkys roam playfully during daylight hours and curl into restorative slumber after sunset.",
                domesticatedNotes = "SPARKY SKILL TREE & TRANSFORMATION MODES:\n" +
                    "• Level 50 Customizable Skill Tree: Earn skill points up to Level 50 to evolve Sparky's flame, propulsion, and utility stats (can be reset anytime using a Mindwipe Tonic in inventory).\n" +
                    "• Jetpack Mode: Shrinks Sparky onto your back as a living fiery jetpack, propelling you skyward while burning enemies beneath you.\n" +
                    "• Parachute Mode: Controls your descent with timed bursts of dragon fire.\n" +
                    "• Superman Flight Propulsion Mode: Transforms the survivor into a high-speed human jet propelled by Sparky across the map.\n" +
                    "• Handheld Flamethrower Mode: Mounts on your shoulder/arm to act as a portable continuous flamethrower weapon.\n" +
                    "• Restorative Sleep & Agile Swimming: Recovers health rapidly while sleeping and swims swiftly underwater.",
                baseHealth = 1150,
                baseStamina = 700,
                baseOxygen = 9999,
                baseFood = 2800,
                baseWeight = 520,
                baseMelee = 58,
                baseTorpor = 1800,
                torporDepletionRate = "Slow (Nocturnal Sleep Tame)",
                saddleLevel = 1,
                saddleCrafting = "No Saddle Required (Companion Jetpack / Shoulder Harness Built-In)",
                specialAbilities = "🔥 SPARKY MODES & ABILITIES:\n" +
                    "• Jetpack Mode & Superman Propulsion: High-speed vertical thrust and horizontal jet flight.\n" +
                    "• Parachute Mode: Safe aerial descent with fiery braking bursts.\n" +
                    "• Shoulder Flamethrower & Continuous Fire Breath: Uninterrupted stream of dragon fire until stamina depletes.\n" +
                    "• Aerial Dive & Evasive Dodge: Accelerates sharply when diving downward and dodges incoming attacks.\n" +
                    "• Level 50 Skill Tree: Custom progression tree with Mindwipe Tonic respec support.",
                harvestingRatings = "Cooked Meat & Prime Meat: 5/5 ★★★★★ | Berries & Fiber: 4/5 ★★★★☆ | Exploration Mobility: 5/5 ★★★★★",
                spawnCommand = "cheat summon Sparky_Character_BP_C\nadmincheat SDF Sparky_Character_BP_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/lsfFpczlK14/maxresdefault.jpg",
                isModded = true,
                modName = SPARKY_MOD_NAME,
                modId = SPARKY_MOD_ID,
                pageNumber = 231,
                iconKey = "draconis",
                kibbleType = "Extraordinary Kibble",
                dododexTamingFood = "Nocturnal Sleep Tame: Feed Preferred Food While Sleeping at Night"
            )
        )
    }

    // =========================================================================
    // 3. CYRUS' DRAGONS: DRAKYROS (Mod ID: 1395262 — Author: cyrusCreates)
    // =========================================================================
    fun getCyrusDrakyrosCreatures(): List<CreatureEntity> {
        return listOf(
            // 1. Drakyros (Lightning Dragon)
            CreatureEntity(
                id = "cyrus_drakyros",
                name = "Drakyros",
                speciesName = "Drakyros fulgur (Cyrus' Dragons)",
                timePeriod = "Mythic / Ascended Dragon",
                diet = "Carnivore / Piscivore",
                temperament = "Cautious / Territorial",
                tamingMethod = "Mountain Fish Bait Drop Timing Tame",
                preferredFood = "Crafted Fish Bait > Raw Prime Fish Meat > Raw Salmon",
                tamingStrategy = "CYRUS' DRAGONS: DRAKYROS (MOD ID: 1395262 by cyrusCreates) OFFICIAL TAMING GUIDE:\n" +
                    "• Drakyros CANNOT be knocked out traditionally.\n" +
                    "• Step 1: Craft or place Fish Bait into your hotbar/hands and locate a wild Drakyros in mountain regions.\n" +
                    "• Step 2: Approach cautiously and watch until the Drakyros stops moving and focuses its attention directly on you.\n" +
                    "• Step 3: Immediately DROP the Fish Bait on the ground! If timed right, it eats the bait and taming affinity increases. If you hesitate or move closer while it stares, it turns hostile.\n" +
                    "• Step 4 (Alpha Bond Token): Defeat an Alpha Drakyros to obtain a Bond Token, then use it via your Drakyros's radial wheel to form a permanent survivor bond!",
                wildNotes = "CYRUS' DRAGONS: DRAKYROS OVERVIEW & CHARGE SYSTEM:\n" +
                    "• Created by cyrusCreates (CurseForge Project ID: 1395262).\n" +
                    "• A sleek, large lightning dragon with custom flight physics, ambient electrical body glow, multiple head shape variants, and Alpha variants.\n" +
                    "• Charge-Based Combat System: Instead of draining stamina with ability spam, Drakyros builds electrical Charge over time and spends stored Charge on devastating lightning beams, plasma shots, and charged divebombs.",
                domesticatedNotes = "DRAKYROS BONDING PERKS & DOMESTICATED UTILITY:\n" +
                    "• Survivor Bonding (Bond Token): Only the survivor who tamed the Drakyros can bond with it using an Alpha Bond Token.\n" +
                    "• Lightning Teleportation: Bonded survivors can summon/teleport their Drakyros directly to their location in a bolt of lightning!\n" +
                    "• Charge Speed Burst & Buff: Bonded riders gain a permanent bond buff and can convert stored electrical Charge into an explosive burst of flight speed.\n" +
                    "• Full Breeding & Growth: Supports breeding, baby growth stages, and color/head-crest mutations.",
                baseHealth = 1950,
                baseStamina = 680,
                baseOxygen = 600,
                baseFood = 3800,
                baseWeight = 720,
                baseMelee = 75,
                baseTorpor = 2800,
                torporDepletionRate = "Immune (Fish Bait Drop Timing Tame)",
                saddleLevel = 75,
                saddleCrafting = "Drakyros Saddle / Bareback Bonded Riding",
                specialAbilities = "⚡ CHARGE-BASED ATTACKS & BOND ABILITIES:\n" +
                    "• Primary Attacks: Fast Bite & Claw Swipe.\n" +
                    "• Lightning Beam (Charged): Sustained high-voltage electrical beam that melts armor and flyers.\n" +
                    "• Plasma Shot (Charged): Long-range explosive electrical plasma projectile.\n" +
                    "• Fully Charged Divebomb: Supersonic aerial dive that detonates a massive lightning shockwave on impact.\n" +
                    "• Talon Carry: Picks up and transports smaller creatures, resources, or tribemates.\n" +
                    "• Bond Token Teleport: Teleports your bonded Drakyros to your side via lightning strike.",
                harvestingRatings = "Raw Prime Fish Meat & Prime Meat: 5/5 ★★★★★ | Hide & Chitin: 5/5 ★★★★★",
                spawnCommand = "cheat summon Drakyros_Character_BP_C\ncheat summon Drakyros_Character_BP_Alpha_C\nadmincheat SDF Drakyros_Character_BP_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/dqGHfAtJ75I/maxresdefault.jpg",
                isModded = true,
                modName = DRAKYROS_MOD_NAME,
                modId = DRAKYROS_MOD_ID,
                pageNumber = 232,
                iconKey = "drakyros",
                kibbleType = "Fish Bait (Custom Taming Item)",
                dododexTamingFood = "Fish Bait (Drop on Ground When Drakyros Focuses on You)"
            ),

            // 2. Aberrant Drakyros (Wingless Aberration Variant)
            CreatureEntity(
                id = "cyrus_drakyros_aberrant",
                name = "Aberrant Drakyros",
                speciesName = "Drakyros fulgur aberrans (Cyrus' Dragons)",
                timePeriod = "Mythic / Aberrant Subterranean",
                diet = "Carnivore / Piscivore",
                temperament = "Territorial",
                tamingMethod = "Fish Bait Drop Timing Tame",
                preferredFood = "Crafted Fish Bait > Raw Prime Fish Meat",
                tamingStrategy = "CYRUS' DRAGONS: ABERRANT DRAKYROS TAMING GUIDE:\n" +
                    "• Free wingless Aberration variant included in Cyrus' Dragons: Drakyros (Mod ID: 1395262).\n" +
                    "• Uses the same Fish Bait drop timing mechanic as the standard Drakyros.",
                wildNotes = "ABERRANT DRAKYROS OVERVIEW:\n" +
                    "• Adapted to the subterranean caverns of Aberration, this wingless Drakyros trades flight wings for extreme ground agility, bioluminescent electrical markings, and radiation resistance.",
                domesticatedNotes = "ABERRANT DRAKYROS UTILITY:\n" +
                    "• Retains the Charge-based combat system (Lightning Beam, Plasma Shot, Charge Speed Burst) and Bond Token lightning recall while thriving in radiation and cave environments.",
                baseHealth = 2050,
                baseStamina = 700,
                baseOxygen = 600,
                baseFood = 3800,
                baseWeight = 760,
                baseMelee = 78,
                baseTorpor = 2800,
                torporDepletionRate = "Immune (Fish Bait Drop Timing Tame)",
                saddleLevel = 75,
                saddleCrafting = "Drakyros Saddle / Bareback Bonded Riding",
                specialAbilities = "⚡ ABERRANT CHARGE ABILITIES:\n" +
                    "• Lightning Beam & Plasma Shot (Charge System).\n" +
                    "• Subterranean Charge Sprint & Radiation Immunity.\n" +
                    "• Alpha Bond Token Lightning Teleportation.",
                harvestingRatings = "Raw Prime Meat & Nameless Venom: 5/5 ★★★★★ | Hide & Chitin: 5/5 ★★★★★",
                spawnCommand = "cheat summon Drakyros_Character_BP_Ab_C\nadmincheat SDF Drakyros_Character_BP_Ab_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/3HsynWeyo0A/maxresdefault.jpg",
                isModded = true,
                modName = DRAKYROS_MOD_NAME,
                modId = DRAKYROS_MOD_ID,
                pageNumber = 233,
                iconKey = "drakyros",
                kibbleType = "Fish Bait (Custom Taming Item)",
                dododexTamingFood = "Fish Bait (Drop on Ground When Drakyros Focuses on You)"
            )
        )
    }

    // =========================================================================
    // 4. ADDITIONAL CREATURES: WILD ARK (Mod ID: 1009115 / Steam: 3232207657)
    // =========================================================================
    fun getAdditionalCreaturesWildArk(): List<CreatureEntity> {
        return listOf(
            // 1. Aerosteon
            CreatureEntity(
                id = "acwa_aerosteon",
                name = "Aerosteon",
                speciesName = "Aerosteon riocoloradensis (Wild Ark)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive (Nocturnal Frenzy)",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK (MOD ID: 1009115 / STEAM GUIDE: 3232207657):\n" +
                    "• Taming Method: Standard Knockout Tame.\n" +
                    "• Trap during daytime before its nocturnal bloodlust frenzy activates at night.",
                wildNotes = "WILD ARK SPECIES GUIDE — AEROSTEON:\n" +
                    "• A large, hollow-boned megaraptoran theropod built for hit-and-run ambushes.\n" +
                    "• Excels at agile evasive maneuvers and grows increasingly frenzied after nightfall.",
                domesticatedNotes = "WILD ARK DOMESTICATED MECHANICS:\n" +
                    "• Features a Bloodlust meter that builds during combat, granting enhanced attack speed and damage at night, plus an evasive combat backflip to dodge incoming boss or apex strikes.",
                baseHealth = 1150,
                baseStamina = 560,
                baseOxygen = 150,
                baseFood = 3200,
                baseWeight = 510,
                baseMelee = 62,
                baseTorpor = 1950,
                torporDepletionRate = "Medium",
                saddleLevel = 68,
                saddleCrafting = "Wild Ark Aerosteon Saddle (Smithy)",
                specialAbilities = "• Evasive Backflip Dodge: Flips backward out of harm's way during combat.\n• Megaraptoran Hook-Claw Bleed: Inflicts deep lacerations.\n• Nocturnal Bloodlust Frenzy: Boosts attack and speed at night.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★ | Chitin: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Aerosteon_Character_BP_ACWA_C\nadmincheat SDF Aerosteon_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/lOe3-CJjELo/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 234,
                iconKey = "aerosteon",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat"
            ),

            // 2. Albertosaurus
            CreatureEntity(
                id = "acwa_albertosaurus",
                name = "Albertosaurus",
                speciesName = "Albertosaurus sarcophagus (Wild Ark)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Superior Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Knockout tame using a stone gateway trap. Watch out for its high sprint speed and packmates.",
                wildNotes = "WILD ARK SPECIES GUIDE — ALBERTOSAURUS:\n" +
                    "• A fast-moving tyrannosaurid predator that stalks forests and plains, closing distance rapidly on medium-to-large prey.",
                domesticatedNotes = "WILD ARK HUNT POINT SYSTEM:\n" +
                    "• Features the signature Albertosaurus Hunt Point system: killing prey accumulates Hunt Points that can be spent to unlock and trigger specialized combat buffs, skin abilities, and speed bursts.",
                baseHealth = 1080,
                baseStamina = 500,
                baseOxygen = 150,
                baseFood = 3000,
                baseWeight = 540,
                baseMelee = 58,
                baseTorpor = 1750,
                torporDepletionRate = "Medium",
                saddleLevel = 64,
                saddleCrafting = "Wild Ark Albertosaurus Saddle (Smithy)",
                specialAbilities = "• Hunt Point Progression System: Earn Hunt Points from kills to activate combat buffs.\n• Tyrannosaurid Sprint Charge: High-velocity pursuit bite.\n• Pack Hunt Roar: Buffs nearby allied tyrannosaurids.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Raw Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                spawnCommand = "cheat summon Albertosaurus_Character_BP_ACWA_C\nadmincheat SDF Albertosaurus_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/cqGZOEGs4CY/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 235,
                iconKey = "rex",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Raw Mutton > Raw Prime Meat"
            ),

            // 3. Cedarosaurus
            CreatureEntity(
                id = "acwa_cedarosaurus",
                name = "Cedarosaurus",
                speciesName = "Cedarosaurus weiskopfae (Wild Ark)",
                timePeriod = "Early Cretaceous",
                diet = "Herbivore",
                temperament = "Docile / Defensive",
                tamingMethod = "Passive / Crop Blend Feeding",
                preferredFood = "Exceptional Kibble > Wild Ark Crop Blend > Strawberries > Savaroot",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Tamed using Exceptional Kibble or Wild Ark's custom Crop Blend and Strawberries.",
                wildNotes = "WILD ARK SPECIES GUIDE — CEDAROSAURUS:\n" +
                    "• A mid-to-large early Cretaceous brachiosaurid sauropod known for coating its hide in mud for natural armor and temperature regulation.",
                domesticatedNotes = "WILD ARK DOMESTICATED UTILITY:\n" +
                    "• An exceptional bulk berry, wood, and thatch harvester with mud-armor damage reduction.",
                baseHealth = 1800,
                baseStamina = 450,
                baseOxygen = 150,
                baseFood = 5000,
                baseWeight = 1100,
                baseMelee = 65,
                baseTorpor = 2600,
                torporDepletionRate = "Slow",
                saddleLevel = 62,
                saddleCrafting = "Wild Ark Cedarosaurus Saddle (Smithy)",
                specialAbilities = "• Mud-Coating Armor: Increases damage resistance and heat insulation.\n• Forelimb Sauropod Slam: High-knockback stomp.",
                harvestingRatings = "Berries & Strawberries: 5/5 ★★★★★ | Wood & Thatch: 5/5 ★★★★★",
                spawnCommand = "cheat summon Cedarosaurus_Character_BP_ACWA_C\nadmincheat SDF Cedarosaurus_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/5SGaBrIMVuk/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 236,
                iconKey = "bronto",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Crop Blend > Strawberries"
            ),

            // 4. Apatosaurus
            CreatureEntity(
                id = "acwa_apatosaurus",
                name = "Apatosaurus",
                speciesName = "Apatosaurus ajax (Wild Ark)",
                timePeriod = "Late Jurassic",
                diet = "Herbivore",
                temperament = "Docile (Territorial When Provoked)",
                tamingMethod = "Knockout / Passive Sauropod Tame",
                preferredFood = "Exceptional Kibble > Crop Blend > Mejoberries",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Feed Exceptional Kibble or Wild Ark Crop Blend. Beware of its supersonic whip-tail strike if aggravated.",
                wildNotes = "WILD ARK SPECIES GUIDE — APATOSAURUS:\n" +
                    "• A heavily built diplodocid sauropod with a thick neck and a tapering whip-like tail capable of producing sonic booms that deter apex predators.",
                domesticatedNotes = "WILD ARK DOMESTICATED UTILITY:\n" +
                    "• Combines heavy cargo transport with a devastating 360-degree tail whip and neck sweep that clears entire forests and repels predators.",
                baseHealth = 2400,
                baseStamina = 480,
                baseOxygen = 150,
                baseFood = 6500,
                baseWeight = 1650,
                baseMelee = 85,
                baseTorpor = 3400,
                torporDepletionRate = "Slow",
                saddleLevel = 74,
                saddleCrafting = "Wild Ark Apatosaurus Saddle (Smithy)",
                specialAbilities = "• Supersonic Whip-Tail Crack: Stuns and knocks back predators behind it.\n• Heavy Neck Sweep: Harvests massive swaths of berries and wood.",
                harvestingRatings = "Berries & Crops: 5/5 ★★★★★ | Wood & Thatch: 5/5 ★★★★★",
                spawnCommand = "cheat summon Apatosaurus_Character_BP_ACWA_C\nadmincheat SDF Apatosaurus_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/hnR6858YBxM/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 237,
                iconKey = "bronto",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Crop Blend > Mejoberries"
            ),

            // 5. Anteosaurus
            CreatureEntity(
                id = "acwa_anteosaurus",
                name = "Anteosaurus",
                speciesName = "Anteosaurus magnificus (Wild Ark)",
                timePeriod = "Middle Permian",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Superior Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Knockout tame near riverbanks and swamps. Its thickened skull boss reduces headshot torpor, so aim for the body or flanks.",
                wildNotes = "WILD ARK SPECIES GUIDE — ANTEOSAURUS:\n" +
                    "• A massive, semi-aquatic carnivorous dinocephalian synapsid from the Permian period with bone-crushing jaws and a thickened skull roof for headbutting rivals.",
                domesticatedNotes = "WILD ARK CAVING & AMPHIBIOUS BRAWLER:\n" +
                    "• Compact enough for large caves while boasting heavyweight bite force, amphibious swimming speed, and a concussive headbutt.",
                baseHealth = 980,
                baseStamina = 440,
                baseOxygen = 450,
                baseFood = 2800,
                baseWeight = 480,
                baseMelee = 60,
                baseTorpor = 1450,
                torporDepletionRate = "Medium",
                saddleLevel = 52,
                saddleCrafting = "Wild Ark Anteosaurus Saddle (Smithy)",
                specialAbilities = "• Dinocephalian Skull Ram: High-torpor concussive headbutt.\n• Bone-Crushing Clamp Bite: Armor-piercing jaw strike.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Hide & Chitin: 5/5 ★★★★★",
                spawnCommand = "cheat summon Anteosaurus_Character_BP_ACWA_C\nadmincheat SDF Anteosaurus_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/rOwb68iP2M8/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 238,
                iconKey = "anteosaurus",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Raw Mutton > Raw Prime Meat"
            ),

            // 6. Angaturama
            CreatureEntity(
                id = "acwa_angaturama",
                name = "Angaturama",
                speciesName = "Angaturama limai (Wild Ark)",
                timePeriod = "Early Cretaceous",
                diet = "Piscivore / Carnivore",
                temperament = "Dynamic Temperament System",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Superior Kibble > Raw Prime Fish Meat > Raw Mutton",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Knockout tame along rivers and coastlines. Prefers Superior Kibble and Raw Prime Fish Meat.",
                wildNotes = "WILD ARK SPECIES GUIDE — ANGATURAMA:\n" +
                    "• A Brazilian spinosaurid relative featuring Wild Ark's unique 'Temperament' mechanic: each individual spawns with or shifts between distinct Temperaments that alter its buffs, combat strengths, and weaknesses.",
                domesticatedNotes = "WILD ARK TEMPERAMENT STANCES:\n" +
                    "• Riders can leverage Angaturama's Temperament stances and water-hydration buffs for versatile amphibious combat and prime fish harvesting.",
                baseHealth = 1020,
                baseStamina = 470,
                baseOxygen = 800,
                baseFood = 2900,
                baseWeight = 500,
                baseMelee = 56,
                baseTorpor = 1600,
                torporDepletionRate = "Medium",
                saddleLevel = 58,
                saddleCrafting = "Wild Ark Angaturama Saddle (Smithy)",
                specialAbilities = "• Dynamic Temperament Buffs: Alters offensive, defensive, and speed multipliers.\n• Spinosaurid Claw & Snout Strike: Rapid aquatic and shoreline combo.",
                harvestingRatings = "Raw Prime Fish Meat: 5/5 ★★★★★ | Raw Fish Meat: 5/5 ★★★★★ | Hide: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Angaturama_Character_BP_ACWA_C\nadmincheat SDF Angaturama_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/VL8iwAIxuNc/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 239,
                iconKey = "spino",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Raw Prime Fish Meat > Raw Mutton"
            ),

            // 7. Brachauchenius
            CreatureEntity(
                id = "acwa_brachauchenius",
                name = "Brachauchenius",
                speciesName = "Brachauchenius lucasi (Wild Ark)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore / Piscivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (Underwater Harpoon / Crossbow)",
                preferredFood = "Exceptional Kibble > Raw Mutton > Raw Prime Fish Meat",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Lure toward underwater caves or shallow shelf ledges and tranquilize with Shocking Harpoon Tranq Darts.",
                wildNotes = "WILD ARK SPECIES GUIDE — BRACHAUCHENIUS:\n" +
                    "• One of the last known giant pliosaurs of the Late Cretaceous oceans, armed with a massive, triangular skull and interlocking conical teeth.",
                domesticatedNotes = "WILD ARK OCEAN APEX:\n" +
                    "• Faster and more maneuverable than Mosasaurus, capable of lunging jaw-clamps and deep-sea pressure immunity.",
                baseHealth = 1850,
                baseStamina = 600,
                baseOxygen = 9999,
                baseFood = 4200,
                baseWeight = 820,
                baseMelee = 82,
                baseTorpor = 2700,
                torporDepletionRate = "Fast",
                saddleLevel = 80,
                saddleCrafting = "Wild Ark Brachauchenius Saddle (Smithy)",
                specialAbilities = "• Pliosaur Death-Clamp Lunge: High-speed underwater rush that locks onto marine quarry.\n• Deep-Sea Apex Hide: Resists Cnidaria stun and abyssal pressure.",
                harvestingRatings = "Raw Prime Fish Meat: 5/5 ★★★★★ | Bio Toxin & Black Pearls: 5/5 ★★★★★",
                spawnCommand = "cheat summon Brachauchenius_Character_BP_ACWA_C\nadmincheat SDF Brachauchenius_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/t4GoKK51J-Q/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 240,
                iconKey = "megalodon",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Raw Mutton > Raw Prime Fish Meat"
            ),

            // 8. Magnapaulia
            CreatureEntity(
                id = "acwa_magnapaulia",
                name = "Magnapaulia",
                speciesName = "Magnapaulia laticaudus (Wild Ark)",
                timePeriod = "Late Cretaceous",
                diet = "Herbivore",
                temperament = "Defensive / Proud",
                tamingMethod = "Worthy Challenge Combat & Defense Tame (25% HP)",
                preferredFood = "Exceptional Kibble > Crop Blend > Strawberries > Mejoberries",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK OFFICIAL MAGNAPAULIA TAMING GUIDE:\n" +
                    "• Step 1: Acquire the 'A Worthy Challenge' buff (by holding an Artifact in your inventory) and challenge the wild Magnapaulia in combat.\n" +
                    "• Step 2: Battle the Magnapaulia down to 25% HP to knock it down into a submission state.\n" +
                    "• Step 3: While it rests and calls out, wild carnivores will be lured in to attack it—defend the Magnapaulia from all waves of attackers and feed it Crop Blend or Exceptional Kibble to complete the tame!",
                wildNotes = "WILD ARK SPECIES GUIDE — MAGNAPAULIA:\n" +
                    "• One of the largest lambeosaurine hadrosaurs ever discovered, reaching colossal proportions with a tall hollow cranial crest and deep paddle-like tail.",
                domesticatedNotes = "WILD ARK HADROSAUR TITAN:\n" +
                    "• Unleashes resonant acoustic crest blasts that buff allied creatures and disorient attackers, while swimming swiftly across lakes and rivers.",
                baseHealth = 1750,
                baseStamina = 550,
                baseOxygen = 600,
                baseFood = 4800,
                baseWeight = 980,
                baseMelee = 70,
                baseTorpor = 2500,
                torporDepletionRate = "Special (Worthy Challenge 25% HP Defense Tame)",
                saddleLevel = 70,
                saddleCrafting = "Wild Ark Magnapaulia Saddle (Smithy)",
                specialAbilities = "• Acoustic Crest Resonance Call: Buffs allies and staggers nearby predators.\n• Heavy Paddle-Tail Sweep & Rapid Swimming.\n• Worthy Challenger Resilience: High resistance against mid-sized carnivores.",
                harvestingRatings = "Berries & Strawberries: 5/5 ★★★★★ | Thatch & Wood: 5/5 ★★★★★ | Fiber: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Magnapaulia_Character_BP_ACWA_C\nadmincheat SDF Magnapaulia_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/csdzJg5KKhQ/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 241,
                iconKey = "parasaur",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Worthy Challenge (Artifact in Inventory -> Reduce to 25% HP -> Defend & Feed Crop Blend / Kibble)"
            ),

            // 9. Skorpiovenator
            CreatureEntity(
                id = "acwa_skorpiovenator",
                name = "Skorpiovenator",
                speciesName = "Skorpiovenator bustingorryi (Wild Ark)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Regular Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Knockout tame using Bolas/Bear Traps or a stone pen. Fast and relentless in arid and scrubland biomes.",
                wildNotes = "WILD ARK SPECIES GUIDE — SKORPIOVENATOR:\n" +
                    "• The 'Scorpion Hunter' abelisaurid from Patagonia, thriving in scorpion-infested badlands and deserts with short, deep jaws.",
                domesticatedNotes = "WILD ARK ARTHROPOD & BADLANDS HUNTER:\n" +
                    "• Immune to scorpion and spider torpor venom, dealing bonus damage to chitinous arthropods and harvesting large amounts of chitin and bio-venom.",
                baseHealth = 780,
                baseStamina = 460,
                baseOxygen = 150,
                baseFood = 2400,
                baseWeight = 410,
                baseMelee = 48,
                baseTorpor = 1150,
                torporDepletionRate = "Medium",
                saddleLevel = 44,
                saddleCrafting = "Wild Ark Skorpiovenator Saddle (Smithy)",
                specialAbilities = "• Scorpion Hunter Immunity: Immune to Pulmonoscorpius and Araneo torpor poison.\n• Serrated Abelisaurid Snap: Rapid bite combo with bonus chitin yield.",
                harvestingRatings = "Chitin & Keratin: 5/5 ★★★★★ | Raw Meat & Hide: 5/5 ★★★★★",
                spawnCommand = "cheat summon Skorpiovenator_Character_BP_ACWA_C\nadmincheat SDF Skorpiovenator_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/cmB9cA4Pm0M/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 242,
                iconKey = "carno",
                kibbleType = "Regular Kibble",
                dododexTamingFood = "Regular Kibble > Raw Mutton > Raw Prime Meat"
            ),

            // 10. Gigatitan
            CreatureEntity(
                id = "acwa_gigatitan",
                name = "Gigatitan",
                speciesName = "Gigatitan vulgaris (Wild Ark)",
                timePeriod = "Late Permian",
                diet = "Carnivore",
                temperament = "Aggressive / Ambush",
                tamingMethod = "Passive Stealth Tame (Bug Repellant)",
                preferredFood = "Spoiled Meat > Raw Mutton > Giant Bee Honey",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Apply Bug Repellant and wear Ghillie armor to approach from behind without triggering aggro, then feed Spoiled Meat or Giant Bee Honey.",
                wildNotes = "WILD ARK SPECIES GUIDE — GIGATITAN:\n" +
                    "• A giant Permian titanopteran insect resembling a prehistoric praying mantis with raptorial forelegs and broad patterned wings.",
                domesticatedNotes = "WILD ARK FLIGHT & STANCE MANTIS:\n" +
                    "• Features toggleable flight mechanics, multiple combat stances, armor-shredding raptorial foreleg strikes, and a defensive hair-scattering irritant cloud that blinds and slows attackers.",
                baseHealth = 680,
                baseStamina = 480,
                baseOxygen = 150,
                baseFood = 2100,
                baseWeight = 390,
                baseMelee = 52,
                baseTorpor = 980,
                torporDepletionRate = "Fast",
                saddleLevel = 50,
                saddleCrafting = "Wild Ark Gigatitan Saddle (Smithy)",
                specialAbilities = "• Toggleable Insect Flight & Hover.\n• Armor-Shredding Raptorial Foreleg Slash.\n• Irritant Hair-Scattering Cloud: Blinds and slows nearby pursuers.",
                harvestingRatings = "Chitin & Organic Polymer: 5/5 ★★★★★ | Raw Meat: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Gigatitan_Character_BP_ACWA_C\nadmincheat SDF Gigatitan_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/88CmX0VQlSs/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 243,
                iconKey = "gigatitan",
                kibbleType = "Spoiled Meat / Giant Bee Honey",
                dododexTamingFood = "Bug Repellant Passive Tame: Spoiled Meat > Giant Bee Honey"
            ),

            // 11. Torosaurus
            CreatureEntity(
                id = "acwa_torosaurus",
                name = "Torosaurus",
                speciesName = "Torosaurus latus (Wild Ark)",
                timePeriod = "Late Cretaceous",
                diet = "Herbivore",
                temperament = "Territorial",
                tamingMethod = "Knockout Tame (Aim for Flanks)",
                preferredFood = "Superior Kibble > Crop Blend > Strawberries > Mejoberries",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Its enormous fenestrated skull shield blocks frontal projectile damage and torpor—flank it or trap it to shoot the body.",
                wildNotes = "WILD ARK SPECIES GUIDE — TOROSAURUS:\n" +
                    "• Possesses one of the largest skulls of any known land animal, featuring a sweeping perforated bone frill and long brow horns.",
                domesticatedNotes = "WILD ARK SHIELD-WALL CERATOPSIAN:\n" +
                    "• Excels at frontal damage mitigation, impaling charges, and harvesting berries, thatch, and rare mushrooms.",
                baseHealth = 1250,
                baseStamina = 440,
                baseOxygen = 150,
                baseFood = 3800,
                baseWeight = 660,
                baseMelee = 58,
                baseTorpor = 1800,
                torporDepletionRate = "Medium",
                saddleLevel = 55,
                saddleCrafting = "Wild Ark Torosaurus Saddle (Smithy)",
                specialAbilities = "• Colossal Frill Shield Wall: Blocks 80% of frontal projectile and bite damage.\n• Brow-Horn Impale Charge: High-momentum charge attack.",
                harvestingRatings = "Berries & Strawberries: 5/5 ★★★★★ | Thatch: 5/5 ★★★★★ | Wood: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Torosaurus_Character_BP_ACWA_C\nadmincheat SDF Torosaurus_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/JTPIwRqFs1g/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 244,
                iconKey = "trike",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Crop Blend > Strawberries > Mejoberries"
            ),

            // 12. Phosphatodraco
            CreatureEntity(
                id = "acwa_phosphatodraco",
                name = "Phosphatodraco",
                speciesName = "Phosphatodraco mauritanicus (Wild Ark)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore / Scavenger",
                temperament = "Neutral / Opportunistic",
                tamingMethod = "Knockout Tame (Net Projectile)",
                preferredFood = "Superior Kibble > Raw Mutton > Carrion / Spoiled Meat",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Ground with a Net Projectile or Chain Bola while it scavenges on the ground, then tranquilize quickly.",
                wildNotes = "WILD ARK SPECIES GUIDE — PHOSPHATODRACO:\n" +
                    "• A large Moroccan azhdarchid pterosaur that stalks open plains on long legs and soars effortlessly on thermal currents.",
                domesticatedNotes = "WILD ARK LONG-RANGE AZHDARCHID FLYER:\n" +
                    "• Offers high stamina efficiency for cross-map travel and rapid terrestrial stalking.",
                baseHealth = 820,
                baseStamina = 580,
                baseOxygen = 150,
                baseFood = 2600,
                baseWeight = 440,
                baseMelee = 48,
                baseTorpor = 1350,
                torporDepletionRate = "Fast",
                saddleLevel = 60,
                saddleCrafting = "Wild Ark Phosphatodraco Saddle (Smithy)",
                specialAbilities = "• Azhdarchid Spear-Beak Strike: Long-reach ground and aerial peck.\n• Thermal Soaring: Low stamina consumption during long-distance flight.",
                harvestingRatings = "Raw Meat & Spoiled Meat: 4/5 ★★★★☆ | Hide: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Phosphatodraco_Character_BP_ACWA_C\nadmincheat SDF Phosphatodraco_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/o-3AkJYDdWI/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 245,
                iconKey = "pteranodon",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Raw Mutton > Raw Prime Meat"
            ),

            // 13. Wild Ark Brachiosaurus
            CreatureEntity(
                id = "acwa_brachiosaurus",
                name = "Wild Ark Brachiosaurus",
                speciesName = "Brachiosaurus altithorax (Wild Ark)",
                timePeriod = "Late Jurassic",
                diet = "Herbivore",
                temperament = "Docile / Defensive",
                tamingMethod = "Knockout / Sauropod Leg-Shot Tame",
                preferredFood = "Extraordinary Kibble > Exceptional Kibble > Crop Blend",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Target its front legs when it rears up to build torpor, then feed Extraordinary Kibble or Wild Ark Crop Blend.",
                wildNotes = "WILD ARK SPECIES GUIDE — BRACHIOSAURUS:\n" +
                    "• Towering vertical sauropod that browses from the highest redwood canopies and intimidates nearby carnivores with thunderous bellows.",
                domesticatedNotes = "WILD ARK SIEGE & HARVEST TITAN:\n" +
                    "• Rears up on its hind legs to deliver a cataclysmic front-foot stomp that shatters stone structures and harvests massive quantities of wood, thatch, and berries.",
                baseHealth = 3800,
                baseStamina = 550,
                baseOxygen = 150,
                baseFood = 7500,
                baseWeight = 2400,
                baseMelee = 125,
                baseTorpor = 5200,
                torporDepletionRate = "Slow",
                saddleLevel = 86,
                saddleCrafting = "Wild Ark Brachiosaurus Saddle (Smithy)",
                specialAbilities = "• Rearing Foreleg Cataclysm Stomp: Massive AoE structural and creature damage.\n• Canopy Bellow: Fears medium carnivores.",
                harvestingRatings = "Wood & Thatch: 5/5 ★★★★★ | Berries & Crops: 5/5 ★★★★★",
                spawnCommand = "cheat summon Brachiosaurus_Character_BP_ACWA_C\nadmincheat SDF Brachiosaurus_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/SJTOPV4sHrg/hqdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 246,
                iconKey = "bronto",
                kibbleType = "Extraordinary Kibble",
                dododexTamingFood = "Extraordinary Kibble > Exceptional Kibble > Crop Blend"
            ),

            // 14. Wild Ark Concavenator
            CreatureEntity(
                id = "acwa_concavenator",
                name = "Wild Ark Concavenator",
                speciesName = "Concavenator corcovatus (Wild Ark)",
                timePeriod = "Early Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Regular Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "ADDITIONAL CREATURES: WILD ARK SPECIES GUIDE:\n" +
                    "• Immobilize with a Large Bear Trap or Net Projectile and tranquilize with Tranq Darts.",
                wildNotes = "WILD ARK SPECIES GUIDE — CONCAVENATOR:\n" +
                    "• A distinctive carcharodontosaurid theropod sporting a pointed dorsal hump above its hips and quill knobs along its forearms.",
                domesticatedNotes = "WILD ARK DESERT & PLAINS PURSUIT MOUNT:\n" +
                    "• Fast, agile bleeder with high heat resistance and stamina recovery in arid environments.",
                baseHealth = 860,
                baseStamina = 490,
                baseOxygen = 150,
                baseFood = 2600,
                baseWeight = 430,
                baseMelee = 52,
                baseTorpor = 1300,
                torporDepletionRate = "Medium",
                saddleLevel = 48,
                saddleCrafting = "Wild Ark Concavenator Saddle (Smithy)",
                specialAbilities = "• Serrated Carcharodontosaurid Slash: Inflicts bleeding wounds.\n• Dorsal Hump Thermoregulation: Reduces stamina drain in hot biomes.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                spawnCommand = "cheat summon Concavenator_Character_BP_ACWA_C\nadmincheat SDF Concavenator_Character_BP_ACWA_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/VluYHkKiK7o/maxresdefault.jpg",
                isModded = true,
                modName = WILD_ARK_MOD_NAME,
                modId = WILD_ARK_MOD_ID,
                pageNumber = 247,
                iconKey = "allo",
                kibbleType = "Regular Kibble",
                dododexTamingFood = "Regular Kibble > Raw Mutton > Raw Prime Meat"
            )
        )
    }

    // =========================================================================
    // 5. PYRIA STANDALONES: ORTHROS (Mod ID: 1200419 — Author: TheRealShadlos)
    // =========================================================================
    fun getPyriaOrthrosCreatures(): List<CreatureEntity> {
        return listOf(
            CreatureEntity(
                id = "pyria_orthros",
                name = "Orthros",
                speciesName = "Orthros bicephalus (Pyria Standalones)",
                timePeriod = "Mythic / Pyria Universe",
                diet = "Carnivore",
                temperament = "Aggressive (Fusion-Fission Pack Dynamic)",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Superior Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "PYRIA STANDALONES: ORTHROS (MOD ID: 1200419 by TheRealShadlos) OFFICIAL TAMING GUIDE:\n" +
                    "• Taming Method: Standard Knockout (KO) Tame.\n" +
                    "• Preferred Food: Superior Kibble (same kibble tier as a Rex), Raw Mutton, or Raw Prime Meat.\n" +
                    "• Alpha Mimicry Progression: Once tamed, challenge and battle wild Alpha Orthros with your Orthros! Your mount observes the Alpha Orthros in combat and permanently learns the Alpha's special combat abilities for itself!",
                wildNotes = "PYRIA STANDALONES: ORTHROS ECOLOGY & OVERVIEW:\n" +
                    "• Created by TheRealShadlos (CurseForge Project ID: 1200419).\n" +
                    "• A mammal-like, two-headed dragon from the Pyria universe balanced as a mid-to-late-game apex predator.\n" +
                    "• Multi-Headed Dynamic: Each of its two heads acts with its own personality (often bickering when idle), but when locked onto prey they coordinate savage twin-jaw strikes.\n" +
                    "• Fusion-Fission Grouping: Naturally solitary, but when multiple Orthros cross paths they form loose hunting packs that scan for targets and Alpha Orthros.",
                domesticatedNotes = "PYRIA STANDALONES: ORTHROS ABILITIES & ALPHA LEARNING:\n" +
                    "• Alpha Mimicry / Ability Learning: Fighting and defeating an Alpha Orthros allows your tamed Orthros to observe and unlock the Alpha Orthros's unique elemental/combat attacks.\n" +
                    "• Sit Rapid Healing: Command Orthros to 'Sit' via the multi-use radial wheel to rapidly accelerate passive health regeneration between battles.\n" +
                    "• Fusion-Fission Pack Synergy: Gains coordinated pack awareness when hunting alongside other Orthros.",
                baseHealth = 1450,
                baseStamina = 540,
                baseOxygen = 250,
                baseFood = 3500,
                baseWeight = 620,
                baseMelee = 68,
                baseTorpor = 2250,
                torporDepletionRate = "Medium",
                saddleLevel = 65,
                saddleCrafting = "Pyria Orthros Saddle (Smithy)",
                specialAbilities = "🐉 MULTI-HEADED & ALPHA MIMICRY ABILITIES:\n" +
                    "• Twin-Head Coordinated Bite: Simultaneous dual-jaw tear dealing heavy burst damage.\n" +
                    "• Alpha Mimicry Learning: Challenges wild Alpha Orthros to permanently learn and use Alpha combat abilities.\n" +
                    "• Fusion-Fission Pack Awareness: Dynamic group buff when multiple Orthros operate together.\n" +
                    "• Radial Wheel 'Sit' Restorative Healing: Rapidly regenerates HP while seated.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Raw Meat: 5/5 ★★★★★ | Hide & Pelt: 5/5 ★★★★★",
                spawnCommand = "cheat summon Orthros_Character_bp_C\ncheat summon Orthros_Character_bp_Alpha_C\ncheat gmsummon \"Orthros_Character_bp_C\" 150",
                dossierUrl = "https://i.ytimg.com/vi/1EFDcr6rqY8/maxresdefault.jpg",
                isModded = true,
                modName = ORTHROS_MOD_NAME,
                modId = ORTHROS_MOD_ID,
                pageNumber = 248,
                iconKey = "orthros",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Raw Mutton > Raw Prime Meat (KO Tame)"
            )
        )
    }

    fun getAllCreatures(): List<CreatureEntity> {
        return getBirdwatcherCollectionCreatures() +
            getSparkyModCreatures() +
            getCyrusDrakyrosCreatures() +
            getAdditionalCreaturesWildArk() +
            getPyriaOrthrosCreatures()
    }
}
