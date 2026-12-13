package com.example.data

/**
 * Official complete creature data from:
 * 1. Guishan's Collection Information Guide (CurseForge Mod ID: 1473299 / Steam Workshop ID: 2865615910 — by EliteDodo / GUISHANMOON)
 *    Covers 16 documented species (1-Deinocheirus through 14-Diploceraspis, plus Segnosaurus and Sinosauropteryx with authentic
 *    user-provided Helena Walker field dossiers) plus 13 upcoming TBD blank-dossier species (Wellnhoferia, Stethacanthus,
 *    Protoceratops, Gorgosaurus, Cryptoclidus, Shonisaurus, Shantungosaurus, Archaeopotamus, Platecarpus, Palaeoloxodon,
 *    Propotamochoerus, Sinotyrannus, and Paradolichopithecus).
 * 2. Kami's Feral Critters: Origin Pack (CurseForge Mod ID: 1071375 — by ScorchingKami)
 *    Covers all 4 creatures (Kurupi, Titanophoneus, Camarillasaurus, Taniwhasaurus) with photos.
 */
object GuishanAndKamiModsData {

    const val GUISHAN_MOD_ID = "1473299"
    const val GUISHAN_STEAM_ID = "2865615910"
    const val GUISHAN_MOD_NAME = "GuiShan's Collection"
    const val GUISHAN_AUTHOR = "EliteDodo (GUISHANMOON)"

    const val KAMI_MOD_ID = "1071375"
    const val KAMI_MOD_NAME = "Kami's Feral Critters: Origin Pack"
    const val KAMI_AUTHOR = "ScorchingKami"

    fun getAllCreatures(): List<CreatureEntity> {
        return getGuishanCollectionCreatures() + getKamisFeralCrittersCreatures()
    }

    // =========================================================================
    // 1. GUISHAN'S COLLECTION (Mod ID: 1473299 — 14 Official Guide Species)
    // =========================================================================
    fun getGuishanCollectionCreatures(): List<CreatureEntity> {
        return listOf(
            // 1-Deinocheirus
            CreatureEntity(
                id = "gsc_deinocheirus",
                name = "Deinocheirus",
                speciesName = "Deinocheirus mirificus",
                timePeriod = "Late Cretaceous",
                diet = "Omnivore",
                temperament = "Neutral usually, attacks tamed carnivores with drag weight > 450",
                tamingMethod = "Challenge Tame (Level 92 Challenge Entry in GSC Smithy)",
                preferredFood = "Exceptional Kibble > Raw Prime Fish Meat > Raw Fish Meat > Standard Herbivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Deinocheirus is a challenge tame unlocked at Level 92. Players must unlock the Challenge Entry at Level 92, crafted with Tyrannosaurus Arms, Allosaurus Brains, and Spino Sails in the GSC Smithy. Consuming the item applies the challenge effect.\n" +
                    "• Once Deinocheirus detects a player with the effect, it enters its Challenge State for 150 seconds and forcefully heals to max health (players need to make it attack you to start the challenge). In this state, Deinocheirus gains +150% increased damage and 80% damage resistance, deals 50% more damage on top to carnivores, has 50% extra ranged damage resistance against any sources allied with the challenger, and can damage metal structures. Being too far away or taking off causes it to give up the challenge; immobile Deinocheirus won't enter the challenge state. For every tamed carnivore detected within 6000 units under its challenge state, Deinocheirus gains +50% more damage and +50% more resistance.\n" +
                    "• If Deinocheirus's health is below 15% when the challenge state ends, it enters a permanent friendly state with neutral temperament along with healing to 50% health. In this state, it is immune to damage from its tamer's tribe and can be fed by players at or above Level 92. Being attacked will not decrease its taming progress or effectiveness.\n" +
                    "• Takes Exceptional Kibble, Raw Fish Meat, Raw Prime Fish Meat, and standard herbivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: A lot of Raw Meat, Hide, Pelt, and a few Raw Prime Meat, Keratin.\n" +
                    "• Base Stats & Growth: Health 1250 (+250, +5.4%) | Stamina 600 (+60, +10%) | Oxygen 450 (+45, +10%) | Food 5000 (+500, +10%) | Weight 1000 (+20, +4%) | Melee 100%/175% (+5%, +1.7%) | Speed 100%/125% (+0, +2.5%) | Wild Speed: 400, 1200 (land) / 900 (water) | Tamed Speed: 400, 1600 (land) / 900 (water) | Torpor: 1250 (+75, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 555 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (InlandWater, Swamp), Extinction (Ext_Forest), The Center (InlandWater_Generic, Swamp_Generic), Ragnarok (InlandWater_Generic, Ragnarok_CenterWater, Swamp_Generic), Valguero (InlandWater_Generic, Swamp_Generic).",
                domesticatedNotes = "GUISHAN'S COLLECTION PRODUCT, BREEDING & PASSIVE ABILITIES:\n" +
                    "• Product — 【Mixed Berry Juice】: Made in Deinocheirus's inventory (consumes 20 Tintoberry + 20 Mejoberry), provides 1800 points of taming value (15x Mejoberry). Both players and herbivores can drink it for a 10s Mixed Berry Juice effect recovering 20 health (10 for player) and 10 water/sec (stacks up to 120s).\n" +
                    "• Breeding: Can be bred; lays eggs used for Exceptional Kibble.\n" +
                    "• Passive 1 (Unmatched Valor): If 450+ drag weight non-allied creatures are within 60m, gains +50% damage, +25% movement speed, +25% stamina consumption, 2x Power Gauge gain, and immunity to all debuffs.\n" +
                    "• Passive 2: Below 70% health, recovers health twice as fast and consumes food twice as fast.\n" +
                    "• Passive 3: Gains Hydration effect when touching water.\n" +
                    "• Passive 4: 25% damage resistance and 50% ranged damage resistance on torso; +200 rider insulation; immune to Reaper acid, Lymantria powder, Dilo venom, Shadowmane venom, and knockback.\n" +
                    "• Passive 5: 50% weight reduction on all items (80% on wood and fish); 3x harvesting for berries, fish, and prime fish; 6x harvest bonus for wood and rare mushrooms.\n" +
                    "• Passive 6 (Power Gauge): Max 100 units (+1 per attack, +2 per kill, +0.25% damage per unit up to +25%, unlocks Spacebar Roar at 100; decays by 5 every 10s out of combat).\n" +
                    "• Passive 7: Can turn in place.",
                baseHealth = 1250,
                baseStamina = 600,
                baseOxygen = 450,
                baseFood = 5000,
                baseWeight = 1000,
                baseMelee = 55,
                baseTorpor = 1250,
                torporDepletionRate = "Medium (+75/lvl)",
                saddleLevel = 92,
                saddleCrafting = "GSC Deinocheirus Saddle (Unlocked Level 92 in GSC Smithy under GSC folder, 25 Base Armor, supports rider weaponry; 20% drop from wild Deinocheirus)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Claws): 25% armor pierce, 55x3 base damage, harvests berries, wood, and meat.\n" +
                    "• Left Click Hold (Triple Strike): Costs 250 stamina, 105 base damage/hit with 75% armor pierce, inflicts 8s Cripple and 5s Stun (requires Guardian effect, 20s CD).\n" +
                    "• Right Click (Claw Thump): Costs 100 stamina, 85 base damage, 4s Cripple, flings creatures < 350 drag weight, deals 1.5x damage to crippled targets (5s CD).\n" +
                    "• R1 (Wheel): Sit Down/Stand Up (automatically drinks Mixed Berry Juice when sitting). | R2 (Wheel): Toggle turning in place.\n" +
                    "• C (Jumping Stomp): Costs 200 stamina, 135 base damage, 50% armor pierce, 8s Cripple, harvests trees, meat, and rocks (15s CD).\n" +
                    "• X (Bite): 35 base damage, harvests berries and wood. | X Hold (Eating Fish): Costs 300 Raw Fish Meat, heals 7500 Food, grants 20s Rapid Regeneration (30 HP/s & 15 Stamina/s, 20s CD).\n" +
                    "• Spacebar (Roar): Requires full Power Gauge (200 stamina, 30s CD); grants 30s Taunt and 180s Guardian (+25% DR, Yuty/Mammoth fear immunity, 2x Right-Click damage vs Cripple, 2x Power Gauge damage bonus, destroys rocks while running).",
                harvestingRatings = "Wood & Rare Mushrooms: 5/5 ★★★★★ (6x, 80% Wood WR) | Berries, Fish & Prime Fish: 5/5 ★★★★★ (3x, 80% Fish WR) | All Items: 50% WR",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Deinocheirus/Deinocheirus_Character_BP_GSC.Deinocheirus_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Deinocheirus_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/kpzGSymqlIw/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 201,
                iconKey = "deinocheirus",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Raw Prime Fish Meat > Raw Fish Meat > Herbivore Food"
            ),

            // 2-Prenocephale
            CreatureEntity(
                id = "gsc_prenocephale",
                name = "Prenocephale",
                speciesName = "Prenocephale prenes",
                timePeriod = "Late Cretaceous",
                diet = "Herbivore",
                temperament = "Neutral",
                tamingMethod = "Passive Tame (Unlocked at Level 18)",
                preferredFood = "Simple Kibble > Standard Herbivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Prenocephale is a passive tame unlocked at Level 18.\n" +
                    "• It takes Simple Kibble and standard herbivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: Raw Meat, Hide, and a few Keratin.\n" +
                    "• Base Stats & Growth: Health 300 (+60, +5.4%) | Stamina 600 (+60, +10%) | Oxygen 150 (+15, +10%) | Food 2000 (+200, +10%) | Weight 400 (+8, +4%) | Melee 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +2%) | Wild Speed: 350, 1400 (land) / 300 (water) | Tamed Speed: 350, 1400 (land) / 300 (water) | Torpor: 300 (+18, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 150 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (Grassland, Mountain), Scorched Earth (GreenDesert), Extinction (Ext_DesertOasis), The Center (Grassland, Jungle_Generic), Ragnarok (Grassland_Generic, Mountain_Generic), Valguero (Grassland_Generic, Mountain_Generic).",
                domesticatedNotes = "GUISHAN'S COLLECTION BREEDING & PASSIVE ABILITIES:\n" +
                    "• Breeding: Can be bred; lays eggs that can be made into Simple Kibble.\n" +
                    "• Passive 1 (Charge Mechanic): Charges like a Woolly Rhino; above 50% charge its Left Click gains more damage and breaks rocks along its path. At full charge, headbutt deals 5x more damage, has increased knockback, and slows the target for 5s.\n" +
                    "• Passive 2 (Gang Boost): Spawns in groups; each stack up to 4 provides +10% damage and +15% resistance.\n" +
                    "• Passive 3: If Melee stat >= 600%, causes 2x torpor; if Speed stat >= 120%, gains +20% damage bonus.\n" +
                    "• Passive 4: 5x harvest bonus for Flint; 2x harvest bonus for Stone, Metal, Crystal, Obsidian, and Salt with 75% weight reduction for them. Head has 80% ranged damage resistance (like Trikes) and is resistant to knockback.\n" +
                    "• Passive 5: Eating 1 berry recovers 3 Health.\n" +
                    "• Passive 6 (Patrol Mode): Automatically harvests rocks until its weight exceeds 80%.",
                baseHealth = 300,
                baseStamina = 600,
                baseOxygen = 150,
                baseFood = 2000,
                baseWeight = 400,
                baseMelee = 25,
                baseTorpor = 300,
                torporDepletionRate = "Slow (+18/lvl)",
                saddleLevel = 18,
                saddleCrafting = "GSC Prenocephale Saddle (Unlocked Level 18 in Player's Inventory, 25 Base Armor, supports rider weaponry; 20% drop from wild Prenocephale)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Headbutt): 25 base damage, inflicts torpor equal to 2.5x damage dealt. Harvests Thatch, Flint, Metal, Crystal, Obsidian, and Salt effectively (Wood and Stone with lower efficiency).\n" +
                    "• Right Click (Bite): 15 base damage, harvests meat, berries, and fiber.\n" +
                    "• C (Strike): Consumes 100 stamina, 35 base damage, inflicts torpor equal to 3x damage dealt, causes 2x damage and a 5s Crippling effect.\n" +
                    "• X (Smash): Consumes 150 stamina, 45 base damage, inflicts torpor equal to 3.5x damage dealt, stuns creatures under 250 drag weight for 5s (10s CD).\n" +
                    "• Spacebar: Jump.",
                harvestingRatings = "Flint: 5/5 ★★★★★ (5x, 75% WR) | Stone, Metal, Crystal, Obsidian & Salt: 5/5 ★★★★★ (2x, 75% WR)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Prenocephale/Prenocephale_Character_BP_GSC.Prenocephale_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Prenocephale_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/p5jiW5WOaFo/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 202,
                iconKey = "prenocephale",
                kibbleType = "Simple Kibble",
                dododexTamingFood = "Simple Kibble > Standard Herbivore Food"
            ),

            // 3-Probactrosaurus
            CreatureEntity(
                id = "gsc_probactrosaurus",
                name = "Probactrosaurus",
                speciesName = "Probactrosaurus gobiensis",
                timePeriod = "Early Cretaceous",
                diet = "Herbivore",
                temperament = "Neutral",
                tamingMethod = "Passive Tame (Unlocked at Level 38)",
                preferredFood = "Regular Kibble > Standard Herbivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Probactrosaurus is a passive tame unlocked at Level 38.\n" +
                    "• It takes Regular Kibble and standard herbivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: Raw Meat, Hide.\n" +
                    "• Base Stats & Growth: Health 550 (+110, +5.4%) | Stamina 450 (+45, +10%) | Oxygen 300 (+30, +10%) | Food 3000 (+300, +10%) | Weight 500 (+10, +4%) | Melee 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +1%) | Wild Speed: 350, 1050 (land) / 300 (water) | Tamed Speed: 350, 1800 (land) / 300 (water) | Torpor: 550 (+33, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 300 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (Beach, Jungle), Scorched Earth (SE_EZMode, SE_Oasis), Extinction (CityCenter, Ext_DesertOasis), The Center (Beach, Jungle), Ragnarok (Beach, Ragnarok_Jungle, SE_Oasis), Valguero (Beach, Jungle).",
                domesticatedNotes = "GUISHAN'S COLLECTION PRODUCTS, BREEDING & PASSIVE ABILITIES:\n" +
                    "• Products (Made in Inventory): 【Narcotic】 (consumes 20 Narcoberry) | 【Stimulant】 (consumes 20 Stimberry) | 【Bug Repellant】 (consumes 25 Fiber, 10 Narcotic, 5 Citronal).\n" +
                    "• Breeding: Can be bred; lays eggs that can be made into Regular Kibble.\n" +
                    "• Passive 1 (Suppressed Effect): Using 1 Narcotic in its inventory grants 10s Suppressed effect (stacks up to 300s): +25% damage resistance, -30% speed, recovers 40 HP/s and 40 Stamina/s.\n" +
                    "• Passive 2 (Calming Fragrance): While Suppressed, all wild creatures within 1500 units recover 5 HP/s and have halved torpor drain speed (stops healing if torpor > 95%).\n" +
                    "• Passive 3 (Excited Effect): Using 1 Stimulant in its inventory grants 10s Excited effect (stacks up to 300s, mutually exclusive with Suppressed): +25% damage, +30% speed, reduces 40 torpor/s, and allows Left Click to harvest corpses.\n" +
                    "• Passive 4 (Hungry Aura): While Excited, all wild creatures within 1500 units get Hungry effect (drains 2x food/sec).\n" +
                    "• Passive 5: 90% weight reduction for Narcoberry, Stimberry, Citronal, Narcotic, Stimulant, and Bug Repellant.\n" +
                    "• Passive 6: Immune to sandstorms and grants rider resistance to Extinction's wasteland effect.",
                baseHealth = 550,
                baseStamina = 450,
                baseOxygen = 300,
                baseFood = 3000,
                baseWeight = 500,
                baseMelee = 40,
                baseTorpor = 550,
                torporDepletionRate = "Slow (+33/lvl)",
                saddleLevel = 38,
                saddleCrafting = "GSC Probactrosaurus Saddle (Unlocked Level 38 in GSC Smithy under GSC folder, 25 Base Armor, supports rider weaponry; 20% drop from wild Probactrosaurus)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Stab): 40 base damage, harvests bushes and trees (and corpses while Excited).\n" +
                    "• Right Click (Bite): 20 base damage, harvests bushes and trees, obtains bonus Citronals equal to 10% of Mejoberries harvested.\n" +
                    "• C Forward (Hit): Costs 50 stamina, 50 base damage.\n" +
                    "• C Backward (Tailwhip): Costs 50 stamina, 45 base damage.\n" +
                    "• X (Fear Roar): Costs 200 stamina, forces unridden creatures under 210 drag weight to flee (30s Hoarse CD).",
                harvestingRatings = "Narcoberry, Stimberry & Citronal: 5/5 ★★★★★ (90% WR) | Narcotic, Stimulant & Bug Repellant: 5/5 ★★★★★ (90% WR)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Probactrosaurus/Probactrosaurus_Character_BP_GSC.Probactrosaurus_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Probactrosaurus_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/xIRws475cRE/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 203,
                iconKey = "probactrosaurus",
                kibbleType = "Regular Kibble",
                dododexTamingFood = "Regular Kibble > Standard Herbivore Food"
            ),

            // 4-Tarchia
            CreatureEntity(
                id = "gsc_tarchia",
                name = "Tarchia",
                speciesName = "Tarchia kielanae",
                timePeriod = "Late Cretaceous",
                diet = "Herbivore",
                temperament = "Neutral",
                tamingMethod = "Passive Tame (Level 76 Chain Bola + 100x Wooden Club Strikes)",
                preferredFood = "Exceptional Kibble > Standard Herbivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Tarchia is a passive tame unlocked at Level 76.\n" +
                    "• Tarchia is disabled from moving or attacking after being trapped by a Chain Bola. When its thighs are beaten with a Wooden Club 100 times during the trapping period, Tarchia enters a 1200s Depressed State.\n" +
                    "• In the Depressed State, players at or above Level 76 are allowed to feed it Exceptional Kibble and standard herbivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: A lot of Raw Meat, Hide, Keratin, and a few Raw Prime Meat.\n" +
                    "• Base Stats & Growth: Health 800 (+160, +5.4%) | Stamina 400 (+40, +10%) | Oxygen 300 (+30, +10%) | Food 4500 (+450, +10%) | Weight 800 (+16, +4%) | Melee 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +1%) | Wild Speed: 300, 900 (land) / 600 (water) | Tamed Speed: 300, 1500 (land) / 600 (water) | Torpor: 800 (+48, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 500 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (Mountain), Scorched Earth (SE_Mountain, SE_GreenDesert), Extinction (Ext_DesertOasis), The Center (Mountain_Generic), Ragnarok (Mountain_Generic, SE_Mountain, SE_GreenDesert), Valguero (Mountain_Generic).",
                domesticatedNotes = "GUISHAN'S COLLECTION PRODUCT, BREEDING & PASSIVE ABILITIES:\n" +
                    "• Product — 【Composite Element】: Crafted in Tarchia's inventory (with saddle), consumes 1 Element + 10 Thatch + 10 Flint; functions like Element and can be transferred to other maps (spoils after 3 hours).\n" +
                    "• Breeding: Can be bred; lays eggs that can be made into Exceptional Kibble.\n" +
                    "• Passive 1: 50% melee damage reduction, 75% ranged damage reduction, and immune to debuffs caused by melee attacks.\n" +
                    "• Passive 2: When hit by melee attacks, only takes 75% of the damage while the remaining 25% is converted into food consumption (2x the 25% damage amount).\n" +
                    "• Passive 3: 90% weight reduction for Fiber, Stone, Metal, Metal Ingot, Crystal, Obsidian, all three Gems, and Element items.\n" +
                    "• Passive 4: 5x harvest bonus for Metal and 5x harvest bonus for Element items.\n" +
                    "• Passive 5: Can turn in place and is resistant to knockback.\n" +
                    "• Passive 6: Automatically harvests nearby metal rocks until its weight exceeds 80%.",
                baseHealth = 800,
                baseStamina = 400,
                baseOxygen = 300,
                baseFood = 4500,
                baseWeight = 800,
                baseMelee = 60,
                baseTorpor = 800,
                torporDepletionRate = "Slow (+48/lvl)",
                saddleLevel = 76,
                saddleCrafting = "GSC Tarchia Saddle (Unlocked Level 76 in GSC Smithy under GSC folder, 25 Base Armor, supports rider weaponry; 20% drop from wild Tarchia)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Tailwhip): 60 base damage, 50% armor pierce, ignores Rock Elemental resistance, inflicts 20s Blunt Trauma debuff (stacks up to 10x, +5% incoming damage per stack), applies Cripple to creatures < 350 drag weight and deals 1.5x damage to crippled targets.\n" +
                    "• Right Click (Headbutt): 40 base damage. | R (Wheel): Toggle turning in place.\n" +
                    "• C (Taunt Roar): Costs 100 stamina, grants 30s Taunt effect (+25% damage bonus, 5s CD).\n" +
                    "• X (Feed): 20 base damage, harvests fiber.\n" +
                    "• Spacebar (Defense Mode): Immobile but gains Absolute Defense (+40% melee DR and 30% damage reflect); Left Click becomes Tailsmash (80 base damage) and Right Click becomes Chew (consumes 250 Fiber for 4x regeneration effect, 10s CD).",
                harvestingRatings = "Metal & Element Items: 5/5 ★★★★★ (5x, 90% WR) | Stone, Metal Ingot, Crystal, Obsidian & Gems: 5/5 ★★★★★ (90% WR)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Tarchia/Tarchia_Character_BP_GSC.Tarchia_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Tarchia_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/W-2FsOxw-nk/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 204,
                iconKey = "tarchia",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Standard Herbivore Food"
            ),

            // 5-Arambourgiania
            CreatureEntity(
                id = "gsc_arambourgiania",
                name = "Arambourgiania",
                speciesName = "Arambourgiania philadelphiae",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Neutral usually, attacks tamed flyers with drag weight > 416",
                tamingMethod = "Passive Tame like Equus (Unlocked at Level 88)",
                preferredFood = "Exceptional Kibble > Standard Carnivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Arambourgiania is a passive tame like Equus unlocked at Level 88.\n" +
                    "• It takes Exceptional Kibble and standard carnivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: A lot of Raw Meat, Hide, and a few Raw Prime Meat, Pelt.\n" +
                    "• Base Stats & Growth: Health 1000 (+200, +5.4%) | Stamina 1000 (+100, +10%) | Oxygen 150 (+15, +10%) | Food 4500 (+450, +10%) | Weight 800 (+16, +4%) | Melee 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +0%/+1%) | Wild Speed: 350, 1400 (land) / 750, 1500 (air) | Tamed Speed: 350, 1400 (land) / 750, 3000 (air) | Torpor: 1000 (+60, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 500 drag weight, can enter a part of boss arenas.\n" +
                    "• Spawn Locations: The Island (Sky), Scorched Earth (SE_Mountain), Extinction (Sky), The Center (Sky), Ragnarok (Sky, SE_Mountain), Valguero (Sky).",
                domesticatedNotes = "GUISHAN'S COLLECTION BREEDING & PASSIVE ABILITIES:\n" +
                    "• Breeding: Can be bred; lays eggs that can be made into Exceptional Kibble.\n" +
                    "• Passive 1 (Wind Master): When sprint-flying, each wing flap fills its momentum gauge by half of current wind speed. At 100%, receives Wind Master: stops flapping wings, consumes zero stamina when moving, speed value increases to 6000, turning radius is reduced by 70%, and gains 50% damage resistance to elemental attacks (wyvern breaths, manticore barbs, mana breath, fire barbs) until momentum drains.\n" +
                    "• Passive 2: Recovers 10% stamina per second while hovering.\n" +
                    "• Passive 3: Can turn in place while hovering.\n" +
                    "• Passive 4: 20% damage resistance against flying dinos.\n" +
                    "• Passive 5: Momentum gauge is automatically cleared upon landing.",
                baseHealth = 1000,
                baseStamina = 1000,
                baseOxygen = 150,
                baseFood = 4500,
                baseWeight = 800,
                baseMelee = 60,
                baseTorpor = 1000,
                torporDepletionRate = "Medium (+60/lvl)",
                saddleLevel = 88,
                saddleCrafting = "GSC Arambourgiania Saddle (Unlocked Level 88 in GSC Smithy under GSC folder, 25 Base Armor, supports rider weaponry; 20% drop from wild Arambourgiania)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): 50% armor pierce, 60 base damage (90 with Wind Master while sprint-flying); instakills unridden creatures < 125 drag weight and heals 50% of that creature's max HP.\n" +
                    "• Left Click Hold (Spin): Costs 150 stamina, 6 melee hits of 50 base damage each (1.5x damage with Wind Master, 5s CD).\n" +
                    "• O: Toggle death-falling grab. | Right Click (Grab): Peacefully grabs creatures < 350 drag weight (also collects eggs). If death-falling grab is on and dropped from 3000+ units above ground, target takes 1000 damage ignoring all armor.\n" +
                    "• C (Roar): 25 base damage, causes Intimidated (with Wind Master: 100 base damage, stuns creatures < 600 drag weight for 5s, clears momentum gauge, 15s CD).\n" +
                    "• X (Land): Sit down/stand up (recovers 0.5% HP/s, 2.5x food drain). | X (Air — Airflow Change): Requires Wind Master; speed increases to 9000, generates a wind aura while sprint-flying dealing 15 damage/0.1s to non-flyers and 45 damage/0.1s to flyers & thatch/wood/greenhouse structures, instantly destroying trees.",
                harvestingRatings = "Raw Meat & Prime Meat: 5/5 ★★★★★ | Wild Egg Collection (Right Click): 5/5 ★★★★★ | Hide & Pelt: 4/5 ★★★★☆",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Arambourgiania/Arambourgiania_Character_BP_GSC.Arambourgiania_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Arambourgiania_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/4KrCWT11_o8/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 205,
                iconKey = "arambourgiania",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Standard Carnivore Food"
            ),

            // 6-Inostrancevia
            CreatureEntity(
                id = "gsc_inostrancevia",
                name = "GuiShan Inostrancevia",
                speciesName = "Inostrancevia alexandri (GSC)",
                timePeriod = "Late Permian",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout Tame (KO)",
                preferredFood = "Superior Kibble > Standard Carnivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Inostrancevia can be KO (Knockout) tamed.\n" +
                    "• It takes Superior Kibble and standard carnivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: Raw Meat, Hide.\n" +
                    "• Base Stats & Growth: Health 700 (+140, +5.4%) | Stamina 500 (+50, +10%) | Oxygen 150 (+15, +10%) | Food 3000 (+300, +10%) | Weight 450 (+9, +4%) | Damage 100%/175% (+5%, +1.7%) | Speed 100%/125% (+0, +2.5%) | Wild Speed: 350, 700 (land) / 300 (water) | Tamed Speed: 350, 1400 (land) / 300 (water) | Torpor: 1400 (+84, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 250 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (Grassland, Mountain), Scorched Earth (SE_Mountain), Extinction (Ext_DesertMountain), Lost Colony (Dark_Mountain), The Center (Grassland, Mountain), Ragnarok (Grassland, Mountain, SE_Mountain), Valguero (Grassland, Mountain), Genesis 1 (Gen1_Arctic_Forest).",
                domesticatedNotes = "GUISHAN'S COLLECTION BREEDING & PASSIVE ABILITIES:\n" +
                    "• Breeding: Can be bred; lays eggs that can be made into Superior Kibble.\n" +
                    "• Passive 1: Causes 1.2x damage to creatures under 75% health and 1.5x damage to creatures under 50% health.\n" +
                    "• Passive 2 (Permian Sword): After killing creatures <= 400 drag weight, gains 30s Permian Sword effect (+30% damage, +15% speed, +30% steering efficiency, and 50% critical hit chance on Left Click and C attack).\n" +
                    "• Passive 3: After killing a creature <= 400 drag weight affected by Fear, immediately restores health equal to (2% * max health * target level / 100).\n" +
                    "• Passive 4: Gains a Speed Up effect when feared creatures are nearby.\n" +
                    "• Passive 5: 90% weight reduction for Hide and Fur; 50% weight reduction for Raw Meat and Raw Prime Meat; harvests Hide and Fur effectively.",
                baseHealth = 700,
                baseStamina = 500,
                baseOxygen = 150,
                baseFood = 3000,
                baseWeight = 450,
                baseMelee = 45,
                baseTorpor = 1400,
                torporDepletionRate = "Medium (+84/lvl)",
                saddleLevel = 54,
                saddleCrafting = "GSC Inostrancevia Saddle (Unlocked Level 54 in GSC Smithy under GSC folder, 25 Base Armor, supports rider weaponry; 20% drop from wild Inostrancevia)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): 50% armor pierce, 45 base damage, 25% chance to deal 1.5x damage; attacking corpses grants 20s Rapid Regeneration (20 HP/s & 10 Stamina/s).\n" +
                    "• Right Click (Scratch): 35 base damage, causes 4s Stunned effect to creatures <= 300 drag weight.\n" +
                    "• O: Turn on/off Predator Vision. | Spacebar: Jump.\n" +
                    "• C (Double Bite): 50% armor pierce, 50x2 base damage (25% chance for 1.5x damage), inflicts 10s Bleeding (30 base damage/s and -30% speed), and triggers Rapid Regeneration on corpses (10s CD).\n" +
                    "• X (Roar): Consumes 200 stamina, causes 20s Fear effect on creatures <= 300 drag weight (5s CD).",
                harvestingRatings = "Hide & Fur: 5/5 ★★★★★ (90% WR) | Raw Meat & Prime Meat: 5/5 ★★★★★ (50% WR)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Inostrancevia/Inostrancevia_Character_BP_GSC.Inostrancevia_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Inostrancevia_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/hbW2Z-J4yK8/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 206,
                iconKey = "inostrancevia",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Standard Carnivore Food"
            ),

            // 7-Arganodus
            CreatureEntity(
                id = "gsc_arganodus",
                name = "Arganodus",
                speciesName = "Arganodus atlantis",
                timePeriod = "Late Triassic",
                diet = "Carnivore",
                temperament = "Neutral",
                tamingMethod = "Passive Tame (Unlocked at Level 39)",
                preferredFood = "Regular Kibble > Standard Carnivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Arganodus is a passive tame unlocked at Level 39.\n" +
                    "• It takes Regular Kibble and standard carnivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: Raw Fish Meat.\n" +
                    "• Base Stats & Growth: Health 450 (+90, +5.4%) | Stamina 400 (+40, +10%) | Oxygen N/A | Food 2000 (+200, +10%) | Weight 500 (+10, +4%) | Melee 100%/175% (+0, +1%) | Speed 100%/100% (+0, +1%) | Wild Speed: 140, 350 (land) / 450, 900 (water) | Tamed Speed: 200, 500 (land) / 450, 1800 (water) | Torpor: 450 (+27, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 180 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (Inlandwater, Deepwater), Scorched Earth (SE_Water), The Center (InlandWater_Generic, Ocean_Generic), Ragnarok (InlandWater_Generic, Ragnarok_Ocean), Valguero (InlandWater_Generic).",
                domesticatedNotes = "GUISHAN'S COLLECTION BREEDING & PASSIVE ABILITIES:\n" +
                    "• Breeding: Can be bred and lay eggs.\n" +
                    "• Passive 1: Deals 3x damage to creatures < 35 drag weight and gains +500 bonus XP from killing them.\n" +
                    "• Passive 2: 20% damage resistance, knockback resistant, immune to vanilla bleed debuffs and electrocution damage/debuffs from Eels and Jellyfish.\n" +
                    "• Passive 3: 2x harvest bonus for Stone and Oil; 90% weight reduction for Stone, Metal, Sand, Clay, Sparkpowder, Gunpowder, Charcoal, Obsidian, and Oil.\n" +
                    "• Passive 4 (Patrol Mode): Automatically harvests rocks until weight exceeds 80%.\n" +
                    "• Passive 5: Can be set to sleep via radial wheel (recovers 25 HP/s while sleeping).\n" +
                    "• Passive 6: Sand in Arganodus's inventory is automatically converted into Clay when touching water!\n" +
                    "• Passive 7: Rider's oxygen consumption rate is reduced by 75% while riding Arganodus.",
                baseHealth = 450,
                baseStamina = 400,
                baseOxygen = 9999,
                baseFood = 2000,
                baseWeight = 500,
                baseMelee = 35,
                baseTorpor = 450,
                torporDepletionRate = "Slow (+27/lvl)",
                saddleLevel = 39,
                saddleCrafting = "GSC Arganodus Saddle (Unlocked Level 39 in GSC Smithy under GSC folder, 25 Base Armor, supports rider weaponry; 20% drop from wild Arganodus)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): 50% armor pierce, 35 base damage, causes 10s Armor Reduction debuff, harvests meat and stone.\n" +
                    "• Right Click Land (Crunch Converter — scales with Melee up to 600%, switch recipe with C):\n" +
                    "  - Sand: Consumes (10 x Melee) Stone -> gains (50 x Melee) Sand.\n" +
                    "  - Gunpowder: Consumes (20 x Melee) Sparkpowder + (20 x Melee) Charcoal -> gains (20 x Melee) Gunpowder.\n" +
                    "  - Cementing Paste: Consumes (20 x Melee) Chitin + (40 x Melee) Stone -> gains (20 x Melee) Cementing Paste.\n" +
                    "• Right Click Water (Double Bite): Costs 100 stamina, 75% armor pierce, 35x2 base damage, 10s Armor Reduction, harvests meat, stone, and metal (3s CD).\n" +
                    "• C (Water): Descend rapidly.",
                harvestingRatings = "Stone & Oil: 5/5 ★★★★★ (2x, 90% WR) | Sand, Clay, Gunpowder & Cementing Paste: 5/5 ★★★★★ (90% WR)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Arganodus/Arganodus_Character_BP_GSC.Arganodus_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Arganodus_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/HscW-BqOBMg/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 207,
                iconKey = "arganodus",
                kibbleType = "Regular Kibble",
                dododexTamingFood = "Regular Kibble > Standard Carnivore Food"
            ),

            // 8-Ichthyostega
            CreatureEntity(
                id = "gsc_ichthyostega",
                name = "Ichthyostega",
                speciesName = "Ichthyostega stensioei",
                timePeriod = "Late Devonian",
                diet = "Carnivore",
                temperament = "Neutral",
                tamingMethod = "Passive Tame (Unlocked at Level 27)",
                preferredFood = "Simple Kibble > Standard Carnivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Ichthyostega is a passive tame unlocked at Level 27.\n" +
                    "• It takes Simple Kibble and standard carnivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: Raw Meat, Hide.\n" +
                    "• Base Stats & Growth: Health 400 (+80, +5.4%) | Stamina 300 (+30, +10%) | Oxygen N/A | Food 2000 (+200, +10%) | Weight 400 (+8, +4%) | Damage 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +1%) | Wild Speed: 200, 300 (land) / 400, 800 (water) | Tamed Speed: 200, 400 (land) / 400, 1600 (water) | Torpor: 400 (+24, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 160 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (InlandWater, Swamp), Scorched Earth (SE_Water), Extinction (ParkWater2), The Center (InlandWater_Generic, Swamp_Generic), Ragnarok (InlandWater_Generic, Swamp_Generic, Ragnarok_CenterWater), Valguero (InlandWater_Generic, Swamp_Generic).",
                domesticatedNotes = "GUISHAN'S COLLECTION BREEDING & PASSIVE ABILITIES:\n" +
                    "• Breeding: Can be bred and lay eggs.\n" +
                    "• Passive 1: Immune to Araneo web, Ammonite rage, and Eel/Cnidaria shocks; provides +200 rider insulation and 80% reduced water drain.\n" +
                    "• Passive 2 (Insect Killer): Deals 3x damage to Coelacanth, Salmon, Piranha, Insects, Araneo, Dung Beetle, Achatina, Pulmonoscorpius, Arthropleura, and Mantis (with 75% DR against them and immunity to Salmon bleed). Attacking insects/arthropods grants Insect Killer (+150% damage, +75% DR, +25% speed).\n" +
                    "• Passive 3: Gains Hydration effect in water; eating 1 Raw Fish or Prime Fish recovers 10 HP.\n" +
                    "• Passive 4: 75% weight reduction and 2x harvest bonus on Raw Fish Meat, Raw Prime Fish Meat, Chitin, Organic Polymer, and Oil.\n" +
                    "• Passive 5 (Strange Smell): On land, drains 3 Food/sec from wild creatures within 15m (down to 50% food).\n" +
                    "• Passive 6: Can turn in place.",
                baseHealth = 400,
                baseStamina = 300,
                baseOxygen = 9999,
                baseFood = 2000,
                baseWeight = 400,
                baseMelee = 25,
                baseTorpor = 400,
                torporDepletionRate = "Slow (+24/lvl)",
                saddleLevel = 27,
                saddleCrafting = "GSC Ichthyostega Saddle (Unlocked Level 27 in Player's Inventory, 25 Base Armor, supports rider weaponry; 20% drop from wild Ichthyostega)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): 25 base damage; harvesting Coelacanth/Salmon/Piranha yields Oil equal to 1/2 of Fish Meat; harvesting insects/scorpions/spiders/Arthropleura yields Organic Polymer equal to 1/2 of Chitin.\n" +
                    "• Right Click Land (Slime Shot): Costs 50 stamina, 20 base damage, inflicts 3x damage as torpor and 10s Slowed effect.\n" +
                    "• Right Click Water (Bitetwice): Costs 50 stamina, 30x2 base damage (3s CD).\n" +
                    "• C (Headbutt) & X (Belly Flop): 20 / 35 base damage; deals up to 2x damage scaling with target's Torpor.\n" +
                    "• Spacebar (Rest): Recovers 20 HP/s, reduces 20 torpor/s, and grants 60s Cozy effect (+15% speed, 50% stamina drain, 2x HP recovery).",
                harvestingRatings = "Organic Polymer & Oil: 5/5 ★★★★★ (2x, 75% WR) | Chitin & Fish Meat: 5/5 ★★★★★ (2x, 75% WR)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Ichthyostega/Ichthyostega_Character_BP_GSC.Ichthyostega_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Ichthyostega_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/8lRpNOI7LYo/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 208,
                iconKey = "ichthyostega",
                kibbleType = "Simple Kibble",
                dododexTamingFood = "Simple Kibble > Standard Carnivore Food"
            ),

            // 9-Archelon
            CreatureEntity(
                id = "gsc_archelon",
                name = "GuiShan Archelon",
                speciesName = "Archelon ischyros (GSC)",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Neutral",
                tamingMethod = "Passive Tame (Unlocked at Level 63)",
                preferredFood = "Superior Kibble > Ammonite Bile > Bio Toxin > Standard Carnivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Archelon is a passive tame unlocked at Level 63.\n" +
                    "• It takes Superior Kibble, Ammonite Bile, Bio Toxin, and standard carnivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: A lot of Raw Meat, Hide, and a few Raw Prime Meat, Keratin.\n" +
                    "• Base Stats & Growth: Health 1000 (+200, +5.4%) | Stamina 750 (+750, +10%) | Oxygen N/A | Food 4500 (+450, +10%) | Weight 1000 (+20, +4%) | Melee 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +0%/+1%) | Wild Speed: 100, 200 (land) / 750, 1500 (water) | Tamed Speed: 100, 200 (land) / 750, 3000 (water) | Torpor: 1000 (+60, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 525 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (Beach, Ocean), The Center (Beach_Generic, Ocean, Ocean_Generic), Ragnarok (Beach_Generic, Ragnarok_Ocean), Valguero (Beach_Generic, Ocean).",
                domesticatedNotes = "GUISHAN'S COLLECTION BREEDING & PASSIVE ABILITIES:\n" +
                    "• Breeding: Can be bred; lays eggs that can be made into Superior Kibble.\n" +
                    "• Passive 1: Immune to Tusoteuthis grab and ink, Ammonite rage, and Eel and Cnidaria shocks.\n" +
                    "• Passive 2: 20% damage resistance; can turn in place.\n" +
                    "• Passive 3 (Archelon Resistance): While around non-allied creatures, gains +25% damage bonus and +25% bite speed bonus.\n" +
                    "• Passive 4: Deals 2.5x damage to Tusoteuthis, 5x damage to Ammonites and Cnidaria, and takes 50% reduced damage from them.\n" +
                    "• Passive 5: 5x harvest bonus for Bio Toxin and 10x harvest bonus for Ammonite Bile, with a 16x spoiling timer extension on both items.",
                baseHealth = 1000,
                baseStamina = 750,
                baseOxygen = 9999,
                baseFood = 4500,
                baseWeight = 1000,
                baseMelee = 55,
                baseTorpor = 1000,
                torporDepletionRate = "Slow (+60/lvl)",
                saddleLevel = 63,
                saddleCrafting = "GSC Archelon Saddle (Unlocked Level 63 in GSC Smithy under GSC folder, 25 Base Armor, Gasoline Diving Vision & Oxygen function; 20% drop from wild Archelon)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): 55 base damage, harvests Meat, Bio Toxin, and Ammonite Bile effectively.\n" +
                    "• Right Click (Headbutt): Costs 100 stamina, 70 base damage, stuns creatures smaller than Megalodon for 10s, inflicts 3x damage as torpor (5s CD).\n" +
                    "• Right Click Hold (Finslap): Costs 100 stamina, 60x2 base damage, inflicts 1.5x damage as torpor (3s CD).\n" +
                    "• R1 (Wheel): Activates saddle diving function (provides rider with clear vision and oxygen supply; consumes Gasoline). | R2: Toggle turning in place.\n" +
                    "• X (Gorge): Consumes 150 Ammonite Bile or Bio Toxin for 15s regeneration (+25% damage, 100 HP/s, 50 Stamina/s; 15s CD).\n" +
                    "• Spacebar / C: Ascend / Descend rapidly.",
                harvestingRatings = "Ammonite Bile: 5/5 ★★★★★ (10x, 16x Spoil Timer) | Bio Toxin: 5/5 ★★★★★ (5x, 16x Spoil Timer)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Archelon/Archelon_Character_BP_GSC.Archelon_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Archelon_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/QeBUG7y2tJo/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 209,
                iconKey = "archelon",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Ammonite Bile > Bio Toxin"
            ),

            // 10-Mawsonia
            CreatureEntity(
                id = "gsc_mawsonia",
                name = "Mawsonia",
                speciesName = "Mawsonia gigas",
                timePeriod = "Cretaceous",
                diet = "Carnivore",
                temperament = "Neutral in groups <= 2, aggressive in larger groups (wild won't attack tamed)",
                tamingMethod = "Passive Tame (Unlocked at Level 58)",
                preferredFood = "Superior Kibble > Standard Carnivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Mawsonia is a passive tame unlocked at Level 58.\n" +
                    "• It takes Superior Kibble and standard carnivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: A lot of Raw Fish Meat and a few Raw Prime Fish Meat.\n" +
                    "• Base Stats & Growth: Health 800 (+160, +5.4%) | Stamina 400 (+40, +10%) | Oxygen N/A | Food 4500 (+450, +10%) | Weight 800 (+16, +4%) | Damage 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +1%) | Wild Speed: 800, 1200 | Tamed Speed: 800, 2400 | Torpor: 800 (+48, +0%).\n" +
                    "• Other: Needs a saddle to be ridden, 500 drag weight, can enter a part of boss arenas.\n" +
                    "• Spawn Locations: The Island (Deepwater), The Center (Ocean, Ocean_Generic), Ragnarok (Ragnarok_Ocean), Valguero (Ocean).",
                domesticatedNotes = "GUISHAN'S COLLECTION BREEDING & PASSIVE ABILITIES:\n" +
                    "• Breeding: Can be bred and lay cubs.\n" +
                    "• Passive 1 (Gang Bonus): Every stack grants +15% damage and +7.5% resistance, stacking up to 8x.\n" +
                    "• Passive 2: 20% damage resistance; immune to vanilla bleed debuffs and electrocution damage/debuffs from Eels and Jellyfish.\n" +
                    "• Passive 3 (Giant's Court): With 1+ gang boost stacks, allies within 6000 units gain immunity to Ammonite Bile and Rare Flower rage, and wild creatures below (Stack Count x 125, up to 1000) drag weight will not be aggressive.\n" +
                    "• Passive 4 (Satiety Gauge): Harvesting corpses fills Satiety by (harvested meat / 50) up to 100; each point grants 0.4 HP/s and 0.5 Food/s regen.\n" +
                    "• Passive 5: Deals 100x damage to Coelacanth, Piranha, Salmon, Trilobites, and Eurypterids.\n" +
                    "• Passive 6: 50% weight reduction on all items in its inventory.",
                baseHealth = 800,
                baseStamina = 400,
                baseOxygen = 9999,
                baseFood = 4500,
                baseWeight = 800,
                baseMelee = 50,
                baseTorpor = 800,
                torporDepletionRate = "Slow (+48/lvl)",
                saddleLevel = 58,
                saddleCrafting = "GSC Mawsonia Saddle (Unlocked Level 58 in GSC Smithy under GSC folder, 25 Base Armor, supports rider weaponry; 20% drop from wild Mawsonia)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): 50 base damage; each bite fills the HeavyBite gauge by 10%.\n" +
                    "• Left Click Hold (Heavybite): Requires full HeavyBite gauge; deals 150 base damage and stuns creatures <= 500 drag weight for 4 seconds.\n" +
                    "• Right Click (Swallow): Gulps down up to 4 creatures smaller than an Anglerfish, gaining +7.5% damage resistance per held creature (up to +30%).\n" +
                    "• C: Release swallowed creatures.\n" +
                    "• X (Spit): Fires a swallowed creature with force (100 x Special Coefficient base damage, range 0.5–16), stunning targets and granting rapid regeneration (10s CD).",
                harvestingRatings = "All Inventory Items: 50% Weight Reduction | Fish, Trilobites & Eurypterids: 5/5 ★★★★★ (100x Damage)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Mawsonia/Mawsonia_Character_BP_GSC.Mawsonia_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Mawsonia_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://83374.media.forgecdn.net/attachments/1820/622/mawsonia002-jpg.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 210,
                iconKey = "mawsonia",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Standard Carnivore Food"
            ),

            // 11-Oxalaia
            CreatureEntity(
                id = "gsc_oxalaia",
                name = "Oxalaia",
                speciesName = "Oxalaia quilombensis",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Neutral",
                tamingMethod = "Passive Tame While Sitting/Resting (Unlocked at Level 86)",
                preferredFood = "Exceptional Kibble > Standard Carnivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Oxalaia is a passive tame unlocked at Level 86. When Oxalaia sits down to rest, players whose level is above 86 are allowed to feed it.\n" +
                    "• It takes Exceptional Kibble and standard carnivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: A lot of Raw Meat, Hide, and a few Raw Prime Meat.\n" +
                    "• Base Stats & Growth: Health 1300 (+260, +5.4%) | Stamina 600 (+60, +10%) | Oxygen 900 (+90, +10%) | Food 4500 (+450, +10%) | Weight 900 (+18, +4%) | Melee 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +0%/+1%) | Wild Speed: 325, 975 (land) / 700, 2100 (water) | Tamed Speed: 325, 1300 (land) / 700, 2100 (water) | Torpor: 1300 (+78, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 555 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (Beach, InlandWater), Scorched Earth (SE_Water), Extinction (Ext_DesertOasis, Wasteland_Sulfur), Lost Colony (Water_LC), The Center (Beach_Generic, InlandWater_Generic), Ragnarok (Beach_Generic, InlandWater_Generic), Valguero (Beach_Generic, InlandWater_Generic).",
                domesticatedNotes = "GUISHAN'S COLLECTION BREEDING & PASSIVE ABILITIES:\n" +
                    "• Breeding: Can be bred; lays eggs that can be made into Exceptional Kibble.\n" +
                    "• Passive 1 (Temperature Gauge, max 100%): Above 30°C (+5%/s) or Enflamed (+20%/s), Hot value rises and sail glows red. Below 0°C (+5%/s) or Freezing (+20%/s), Cold value rises and sail glows blue.\n" +
                    "• Passive 2: Provides +200 rider insulation and gains Temp Boost (+X% damage and resistance equal to absolute world temperature, max 25%).\n" +
                    "• Passive 3: Deals 2x damage to fish-meat-dropping creatures < 200 drag weight; killing them grants Rapid Regeneration (30 HP/s & 15 Stamina/s, stacks up to 180s).\n" +
                    "• Passive 4: Gains Hydration effect when touching water.\n" +
                    "• Passive 5: Can turn in place and is resistant to knockback.",
                baseHealth = 1300,
                baseStamina = 600,
                baseOxygen = 900,
                baseFood = 4500,
                baseWeight = 900,
                baseMelee = 55,
                baseTorpor = 1300,
                torporDepletionRate = "Medium (+78/lvl)",
                saddleLevel = 86,
                saddleCrafting = "GSC Oxalaia Saddle (Unlocked Level 86 in GSC Smithy under GSC folder, 25 Base Armor, supports rider weaponry; 20% drop from wild Oxalaia)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): 50 base damage. | Right Click (Claws): 55x2 base damage, causes 10s Armor Reduction debuff.\n" +
                    "• R1 (Wheel): Sit Down/Stand Up (recovers 0.5% HP/s while sitting up to 50% HP). | R2: Toggle turning in place.\n" +
                    "• C (Pounce): Costs 200 stamina, 75% armor pierce, 115 base damage, causes 15s Bleeding (reduces target HP by 10%, 15s CD).\n" +
                    "• X (Tailwhip): Costs 100 stamina, 85 base damage (3s CD).\n" +
                    "• Spacebar (Temp Roar, 200 stamina, 95s CD): At 100% Hot Temp, enters Extremely Hot for 90s (doubles temperature damage bonus to 25%–50%, recovers 0.25% HP/s up to 150 HP/s, torpor immune). At 100% Cold Temp, enters Extremely Cold for 90s (doubles temperature DR bonus to 25%–50%, immune to almost all debuffs).",
                harvestingRatings = "Raw Prime Meat & Raw Meat: 5/5 ★★★★★ | Fish Meat: 5/5 ★★★★★ (2x Damage & Regen Stack)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Oxalaia/Oxalaia_Character_BP_GSC.Oxalaia_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Oxalaia_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/wMEET_kiHgA/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 211,
                iconKey = "oxalaia",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Standard Carnivore Food"
            ),

            // 12-Chinlea
            CreatureEntity(
                id = "gsc_chinlea",
                name = "Chinlea",
                speciesName = "Chinlea sorenseni",
                timePeriod = "Late Triassic",
                diet = "Carnivore",
                temperament = "Neutral",
                tamingMethod = "Passive Tame (Unlocked at Level 15)",
                preferredFood = "Basic Kibble > Standard Carnivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Chinlea is a passive tame unlocked at Level 15.\n" +
                    "• It takes Basic Kibble and standard carnivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: Raw Fish Meat and a few Raw Prime Fish Meat.\n" +
                    "• Base Stats & Growth: Health 350 (+70, +5.4%) | Stamina 300 (+30, +10%) | Oxygen N/A | Food 2000 (+200, +10%) | Weight 350 (+7, +4%) | Melee 100%/175% (+0, +1%) | Speed 100%/100% (+0, +1%) | Wild Speed: 400 / 1200 | Tamed Speed: 400 / 2000 | Torpor: 350 (+21, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 160 drag weight, can enter a part of boss arenas.\n" +
                    "• Spawn Locations: The Island (Inlandwater, Deepwater), The Center (InlandWater_Generic, Ocean, Ocean_Generic), Ragnarok (InlandWater_Generic, Ragnarok_CenterWater, Ragnarok_Ocean), Valguero (InlandWater_Generic, Ocean).",
                domesticatedNotes = "GUISHAN'S COLLECTION BREEDING & PASSIVE ABILITIES:\n" +
                    "• Breeding: Can be bred and lay cubs.\n" +
                    "• Passive 1 (Refreshing Oxygen): Gives its rider a Refreshing Oxygen effect that slowly recovers player health and oxygen.\n" +
                    "• Passive 2: Deals 5x damage to Coelacanth, Salmon, and Piranha, and gains bonus XP from killing them.\n" +
                    "• Passive 3: 80% weight reduction for Raw Fish Meat, Raw Prime Fish Meat, Silica Pearls, and Black Pearls. At 600%+ Melee damage, its bite harvests 2x pearls from Coelacanth, Salmon, and Piranha!\n" +
                    "• Passive 4 (Tempting Fish): Applies Tempting Fish effect to carnivores within 5m, decreasing their Food by 3 per second.\n" +
                    "• Passive 5: Can be set to sleep via radial wheel (recovers 25 HP/s while sleeping, drains food 5x faster).",
                baseHealth = 350,
                baseStamina = 300,
                baseOxygen = 9999,
                baseFood = 2000,
                baseWeight = 350,
                baseMelee = 20,
                baseTorpor = 350,
                torporDepletionRate = "Slow (+21/lvl)",
                saddleLevel = 15,
                saddleCrafting = "GSC Chinlea Saddle (Unlocked Level 15 in Player's Inventory, 25 Base Armor, supports rider weaponry; 20% drop from wild Chinlea)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): 20 base damage, harvests meat and hide; killing Coelacanth, Salmon, and Piranha grants 4–6 Silica Pearls or Black Pearls (50% chance each; 2x at 600%+ Melee), and harvesting their corpses grants 10s regeneration (10 HP/s & 10 Stamina/s, stacks up to 4x).\n" +
                    "• Right Click (Tailwhip): Costs 50 stamina, 30x2 base damage.\n" +
                    "• C: Turn on/off Predator Vision.\n" +
                    "• Spacebar (Taunt): Grants 30s Taunt effect (+25% damage bonus, 30s CD).",
                harvestingRatings = "Black Pearls & Silica Pearls: 5/5 ★★★★★ (80% WR, 2x at 600% Melee) | Fish & Prime Fish: 5/5 ★★★★★ (80% WR)",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Chinlea/Chinlea_Character_BP_GSC.Chinlea_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Chinlea_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://83374.media.forgecdn.net/attachments/1820/625/chinlea002-jpg.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 212,
                iconKey = "chinlea",
                kibbleType = "Basic Kibble",
                dododexTamingFood = "Basic Kibble > Standard Carnivore Food"
            ),

            // 13-Charonosaurus
            CreatureEntity(
                id = "gsc_charonosaurus",
                name = "Charonosaurus",
                speciesName = "Charonosaurus jiayinensis",
                timePeriod = "Late Cretaceous",
                diet = "Herbivore",
                temperament = "Neutral",
                tamingMethod = "Passive Wardrum Tame (Unlocked at Level 83)",
                preferredFood = "Exceptional Kibble > Standard Herbivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Charonosaurus is a passive tame unlocked at Level 83.\n" +
                    "• When players sit on a Wardrum and strike it (Left or Right Click), surrounding Charonosaurus will actively approach and follow. Each drum strike increases Satisfaction by 2%. Once Satisfaction reaches 100%, the Charonosaurus will roar, allowing players at or above Level 83 to feed it.\n" +
                    "• It takes Exceptional Kibble and standard herbivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: A lot of Raw Meat, Hide, and a few Raw Prime Meat, Keratin.\n" +
                    "• Base Stats & Growth: Health 1000 (+200, +5.4%) | Stamina 500 (+50, +10%) | Oxygen 300 (+30, +10%) | Food 4500 (+450, +10%) | Weight 750 (+15, +4%) | Melee 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +1%) | Wild Speed: 325, 1300 (land) / 600, 600 (water) | Tamed Speed: 325, 1625 (land) / 600, 600 (water) | Torpor: 1000 (+60, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 525 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (Mountain, Grassland), Scorched Earth (SE_GreenDesert), Extinction (CityCenter), Lost Colony (TW_Forest_Open), The Center (Mountain_Generic, Grassland_Generic), Ragnarok (Mountain_Generic, Grassland_Generic), Valguero (Mountain_Generic, Tundra).",
                domesticatedNotes = "GUISHAN'S COLLECTION PRODUCTS, BREEDING & PASSIVE ABILITIES:\n" +
                    "• Products (Made in Inventory): 【Medical Brew】 (consumes 20 Tintoberry) | 【Energy Brew】 (consumes 20 Azulberry).\n" +
                    "• Breeding: Can be bred; lays eggs that can be made into Exceptional Kibble.\n" +
                    "• Passive 1: Males have a Bellicose Energy bar (filled +0.25% per Azulberry); Females have a Tender Energy bar (filled +0.25% per Tintoberry).\n" +
                    "• Passive 2: For every allied herbivore > 450 drag weight within 30m, male Charonosaurus gains +7.5% damage and +7.5% DR (up to +30% each).\n" +
                    "• Passive 3: While sitting, female Charonosaurus grants a Comfortable effect to juvenile egg-laying herbivores (increasing growth speed and reducing food drain).\n" +
                    "• Passive 4: 4x harvest bonus and 90% weight reduction for Thatch, Tintoberries, and Azulberries.\n" +
                    "• Passive 5: Mate Boost grants +50% damage and +50% damage resistance. | Passive 6: Can turn in place.",
                baseHealth = 1000,
                baseStamina = 500,
                baseOxygen = 300,
                baseFood = 4500,
                baseWeight = 750,
                baseMelee = 50,
                baseTorpor = 1000,
                torporDepletionRate = "Medium (+60/lvl)",
                saddleLevel = 83,
                saddleCrafting = "GSC Charonosaurus Saddle (Unlocked Level 83 in GSC Smithy under GSC folder, 25 Base Armor, supports rider weaponry; 20% drop from wild Charonosaurus)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Headbutt): 50 base damage, harvests berries and wood.\n" +
                    "• Left Click Hold (Ram): Costs 100 stamina, 75 base damage, inflicts 2.5x damage as torpor and Cripple (5s CD).\n" +
                    "• Right Click (Kick): Costs 50 stamina, 45x2 base damage. | X (Tailwhip): Costs 100 stamina, 65 base damage, 4s Stun on targets <= 300 drag weight.\n" +
                    "• R1: Toggle Roar Boost Mode | R2: Toggle turning in place | R3: Sit/Stand (recovers 0.5% HP/s up to 50% HP) | Spacebar: Standing Mode (2x roar range).\n" +
                    "• C (Gender Roar, 250 stamina, 3s CD):\n" +
                    "  - Male (Inspiring Bugle, 30s): -25 torpor/s, +10% damage & DR (+20% for herbivores); in Roar Boost Mode: +20% damage & DR (+40% for herbivores).\n" +
                    "  - Female (Healing Song, 30s): Heals 0.375% max HP/s (0.5% for herbivores); in Roar Boost Mode: heals 0.75% max HP/s (1% for herbivores).",
                harvestingRatings = "Thatch, Tintoberries & Azulberries: 5/5 ★★★★★ (4x, 90% WR) | Medical & Energy Brews: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Charonosaurus/Charonosaurus_Character_BP_GSC.Charonosaurus_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Charonosaurus_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/jwfqeFG-kxQ/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 213,
                iconKey = "charonosaurus",
                kibbleType = "Exceptional Kibble",
                dododexTamingFood = "Exceptional Kibble > Standard Herbivore Food (Wardrum)"
            ),

            // 14-Diploceraspis
            CreatureEntity(
                id = "gsc_diploceraspis",
                name = "Diploceraspis",
                speciesName = "Diploceraspis burkei",
                timePeriod = "Early Permian",
                diet = "Carnivore",
                temperament = "Coward when alone, neutral when in a group",
                tamingMethod = "Passive Tame (Unlocked at Level 21)",
                preferredFood = "Simple Kibble > Standard Carnivore Food",
                tamingStrategy = "GUISHAN'S COLLECTION OFFICIAL TAMING GUIDE:\n" +
                    "• Diploceraspis is a passive tame unlocked at Level 21.\n" +
                    "• It takes Simple Kibble and standard carnivore food.",
                wildNotes = "GUISHAN'S COLLECTION BASE INFO & SPAWN LOCATIONS:\n" +
                    "• Drops: Raw Meat, Hide.\n" +
                    "• Base Stats & Growth: Health 250 (+50, +5.4%) | Stamina 250 (+25, +10%) | Oxygen N/A | Food 1500 (+150, +10%) | Weight 200 (+4, +4%) | Melee 100%/175% (+5%, +1.7%) | Speed 100%/100% (+0, +1%) | Wild Speed: 75, 150 (land) / 250, 750 (water) | Tamed Speed: 75, 300 (land) / 250, 1500 (water) | Torpor: 250 (+15, +0%).\n" +
                    "• Other: Cannot be ridden without a saddle, 120 drag weight, can enter all boss arenas.\n" +
                    "• Spawn Locations: The Island (InlandWater, Swamp), Extinction (ParkWater2), The Center (InlandWater_Generic, Swamp_Generic), Ragnarok (InlandWater_Generic, Swamp_Generic), Valguero (InlandWater_Generic, Swamp_Generic).",
                domesticatedNotes = "GUISHAN'S COLLECTION PRODUCTS, BREEDING & PASSIVE ABILITIES:\n" +
                    "• Products: 【Diploceraspis Poison】 (1 unit every 2 min in inventory, max 30) | 【Leech Blood】 (saddled: 10 Chitin + 10 Raw Meat) | 【Poison Arrow】 (saddled: 1 Diploceraspis Poison + 1 Stone Arrow; 80/120/108 base damage on bow/crossbow/compound bow + Lepospondyli Toxin) | 【Advanced Antidote】 (saddled: 1 Diploceraspis Poison + 20 Leech Blood + 10 Rare Flower + 10 Rare Mushroom; clears all red debuffs and grants 600s of +15% DR, +30% speed, +200 insulation, -10 torpor/s, and immunity to Lepospondyli Toxin, Acidic Blood, Venom, Swamp Fever, Mega Rabies, and Bleeding).\n" +
                    "• Breeding: Can be bred and lay eggs.\n" +
                    "• Passive 1 (Armor-Ignoring Damage Reflect): Reflects melee damage equal to 20 x (120 / attacker drag weight)² scaling with Melee and ignoring 100% armor.\n" +
                    "• Passive 2 & 3 (Lepospondyli Toxin): Reflects/applies 15s Lepospondyli Toxin (up to 10 stacks: halves movement speed, -5% target damage per stack, and deals 50 true damage if target HP <= 50,000 or 0.1% max HP true damage if target HP > 50,000).\n" +
                    "• Passive 4: 5x damage to Trilobite & Leech; 75% weight reduction on Raw Meat, Chitin, and Leech Blood; 2x Chitin and 10x Leech Blood harvest bonus.\n" +
                    "• Passive 5–7: Gains Hydration in water, manual Bury In/Out, and can turn in place.",
                baseHealth = 250,
                baseStamina = 250,
                baseOxygen = 9999,
                baseFood = 1500,
                baseWeight = 200,
                baseMelee = 25,
                baseTorpor = 250,
                torporDepletionRate = "Slow (+15/lvl)",
                saddleLevel = 21,
                saddleCrafting = "GSC Diploceraspis Saddle (Unlocked Level 21 in Player's Inventory, 25 Base Armor, supports rider weaponry; 20% drop from wild Diploceraspis)",
                specialAbilities = "⚔️ ATTACKS:\n" +
                    "• Left Click (Bite): 10 base damage.\n" +
                    "• Right Click Land (Tailwhip): 15 base damage (+1 stack Lepospondyli Toxin).\n" +
                    "• Right Click Water (Dash): Costs 50 stamina, 25 base damage (+1 stack Lepospondyli Toxin, 3s CD).\n" +
                    "• C (Lunge): Costs 50 stamina, 25 base damage (+1 stack Lepospondyli Toxin, 3s CD).\n" +
                    "• X Water (Oxygen Supply): Grants 15s Adequate Oxygen (+25% underwater speed and +5 player oxygen/sec).\n" +
                    "• Spacebar (Bury In/Out): Moves at high speed while buried, regenerates 25 HP/s when resting, and makes both Diploceraspis and rider invulnerable while buried (5s CD).",
                harvestingRatings = "Leech Blood: 5/5 ★★★★★ (10x, 75% WR) | Chitin & Raw Meat: 5/5 ★★★★★ (2x Chitin, 75% WR) | Poison & Antidotes: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Diploceraspis/Diploceraspis_Character_BP_GSC.Diploceraspis_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Diploceraspis_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "https://i.ytimg.com/vi/aUv0JyGEKEs/maxresdefault.jpg",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 214,
                iconKey = "diploceraspis",
                kibbleType = "Simple Kibble",
                dododexTamingFood = "Simple Kibble > Standard Carnivore Food"
            ),

            // 15. Segnosaurus (Documented with User-Provided Helena Walker Dossier)
            CreatureEntity(
                id = "gsc_segnosaurus",
                name = "Segnosaurus",
                speciesName = "Segnosaurus galbinensis",
                timePeriod = "Late Cretaceous (~ 90 million years ago)",
                diet = "Herbivore",
                temperament = "Neutral",
                tamingMethod = "Passive or Knockout Tame",
                preferredFood = "Superior Kibble > Crops > Mejoberry > Berries",
                tamingStrategy = "SEGNOSAURUS OFFICIAL HELENA WALKER TAMING GUIDE:\n" +
                    "• Temperament: Neutral. Despite its intimidating claws, Segnosaurus is surprisingly docile and slow-moving among dense vegetation.\n" +
                    "• Preferred Food: Vegetation (Superior Kibble, Crops, Berries).\n" +
                    "• Approach cautiously in forests and floodplains. Most predators think twice before challenging one, as its massive 30cm claws make it a formidable defender.",
                wildNotes = "HELENA WALKER FIELD OBSERVATIONS:\n" +
                    "• Species: Segnosaurus galbinensis | Habitat: Forests, Floodplains | Time: Late Cretaceous (~ 90 million years ago).\n" +
                    "• Despite its intimidating claws, Segnosaurus is surprisingly docile. I often find it slowly browsing among dense vegetation, using its lengthy forelimbs to pull branches within reach. Most predators think twice before challenging one. Those massive claws seem more than capable of defending the creature when threatened.\n" +
                    "• Anatomical Studies: Beaked snout for cropping vegetation; feathered body likely provided insulation and display; each claw can grow over 30 cm in length; ~6 - 7 meters in length. A gentle giant, but never underestimate those claws.",
                domesticatedNotes = "HELENA WALKER DOMESTICATION & UTILITY:\n" +
                    "• Tamed Segnosaurus serve as exceptional gatherers of plant resources. Their long reach allows them to harvest foliage inaccessible to many other creatures.\n" +
                    "• Although not naturally aggressive, a trained Segnosaurus becomes a formidable defender, capable of discouraging even large carnivores from pressing an attack.\n" +
                    "• Utility: Exceptional Harvesting (Wood, Thatch, Fiber, Berries, Rare Flowers) & Strong Base Defense.\n" +
                    "• Quote: 'A remarkable creature, beauty and power in balance.' — Helena Walker",
                baseHealth = 1100,
                baseStamina = 420,
                baseOxygen = 150,
                baseFood = 4000,
                baseWeight = 650,
                baseMelee = 52,
                baseTorpor = 1200,
                torporDepletionRate = "Medium",
                saddleLevel = 54,
                saddleCrafting = "GSC Segnosaurus Saddle (Smithy under GSC folder, 25 Base Armor, supports rider weaponry)",
                specialAbilities = "⚔️ HARVESTING & COMBAT ATTACKS:\n" +
                    "• Left Click (Slash & Crop): Massive 30cm claws slash for 52 base damage, harvesting berries, crops, fiber, and wood.\n" +
                    "• Right Click (High Reach Foliage Harvest): Reaches into high canopy branches to gather rare flowers, seeds, and dense foliage inaccessible to other herbivores.\n" +
                    "• C Key (Defensive Sweep): Powerful wide sweep knocking back medium carnivores.\n" +
                    "• Spacebar (Feather Display & Roar): Shakes feathered body and roars, discouraging mid-tier predators.",
                harvestingRatings = "High Foliage & Rare Flowers: 5/5 ★★★★★ | Berries & Crops: 5/5 ★★★★★ | Wood, Thatch & Fiber: 5/5 ★★★★★ (Long Reach) | Base Defense: 4/5 ★★★★☆",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Segnosaurus/Segnosaurus_Character_BP_GSC.Segnosaurus_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Segnosaurus_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "drawable://img_dossier_segnosaurus",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 215,
                iconKey = "segnosaurus",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "Superior Kibble > Crops > Mejoberry > Berries",
                fitsThrough = "Dino Gate",
                carryableBy = "Quetzal, Wyvern",
                rideable = true,
                breedable = true
            ),

            // 16. Sinosauropteryx (Documented with User-Provided Helena Walker Dossier)
            CreatureEntity(
                id = "gsc_sinosauropteryx",
                name = "Sinosauropteryx",
                speciesName = "Sinosauropteryx prima",
                timePeriod = "Early Cretaceous",
                diet = "Carnivore (Small prey, lizards, insects)",
                temperament = "Skittish (Alert, Agile, highly cautious)",
                tamingMethod = "Passive Tame (Hand-feed while cloaked or stealthy)",
                preferredFood = "Simple Kibble > Raw Prime Meat > Raw Fish Meat > Raw Meat",
                tamingStrategy = "SINOSAURUPTERYX OFFICIAL HELENA WALKER TAMING GUIDE:\n" +
                    "• Temperament: Skittish. Highly alert and cautious; flees rapidly at high speed when startled.\n" +
                    "• Taming Method: Passive Tame. Sneak up using Ghillie armor or crouching, and hand-feed preferred food (Small Lizards, Raw Prime Meat, Simple Kibble) from your last hotbar slot.\n" +
                    "• Natural Habitat: Woodlands, Forest floors, and Dense Brush.",
                wildNotes = "HELENA WALKER FIELD OBSERVATIONS:\n" +
                    "• Feathered Theropod — Early Cretaceous | Diet: Carnivore (Small prey, lizards, insects) | Temperament: Skittish.\n" +
                    "• Alert, agile, and highly cautious, Sinosauropteryx darts through dense woodlands and brush. Its foraging technique relies on quick bursts of speed to capture lizards and insects.\n" +
                    "• Anatomical Studies by Helena Walker:\n" +
                    "  - Primitive Plumage: Graphite study of feather structure providing natural camouflage and thermal insulation.\n" +
                    "  - Tail Stripes: Distinct banding pattern for camouflage in brush.\n" +
                    "  - Cranial Study: Small skull, sharp teeth, and specialized jaw structure.\n" +
                    "  - Gastrointestinal Evidence: Dissections and stomach contents show small lizard jaws and bone fragments.\n" +
                    "  - Claw Morphology: Grasping digit equipped with sickle-like claws.",
                domesticatedNotes = "HELENA WALKER DOMESTICATION & UTILITY:\n" +
                    "• Shoulder Mount Scout & Alarm: Mounts comfortably on the survivor's shoulder, using keen eyesight and hearing to chirp and detect approaching predators and hostile survivors.\n" +
                    "• Thermal Insulation: Its dense primitive plumage provides hypothermic and hyperthermic insulation to the carrier.\n" +
                    "• Agile Pest Hunter: When set to wander, rapidly forages and hunts small insects, lizards, and pests, retrieving rare materials.",
                baseHealth = 280,
                baseStamina = 360,
                baseOxygen = 150,
                baseFood = 1800,
                baseWeight = 120,
                baseMelee = 24,
                baseTorpor = 350,
                torporDepletionRate = "Fast",
                saddleLevel = 0,
                saddleCrafting = "No Saddle Required (Shoulder Mount / Companion)",
                specialAbilities = "🐾 SHOULDER MOUNT & COMPANION ABILITIES:\n" +
                    "• Shoulder Mount: Carried on survivor's shoulder without encumbering movement.\n" +
                    "• Predator Detection Radar: Alerts survivor to nearby predators and enemy players with directional warning chirps.\n" +
                    "• Thermal Feather Insulation: Buffs player insulation against extreme temperatures.\n" +
                    "• High-Speed Foraging Sprint: Rapid bursts of speed to pounce on small pests and insects.\n" +
                    "• Camouflage Tail Stripes: Blends naturally into woodland foliage.",
                harvestingRatings = "Insects, Lizards & Small Game: 5/5 ★★★★★ | Chitin & Hide: 4/5 ★★★★☆ | Scout & Weather Insulation: 5/5 ★★★★★",
                spawnCommand = "cheat spawndino \"/GuiShanCollection/Sinosauropteryx/Sinosauropteryx_Character_BP_GSC.Sinosauropteryx_Character_BP_GSC_C\" 500 0 0 150\nadmincheat SDF Sinosauropteryx_Character_BP_GSC_C 1 150 1 1",
                dossierUrl = "drawable://img_dossier_sinosauropteryx",
                isModded = true,
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 216,
                iconKey = "sinosauropteryx",
                kibbleType = "Simple Kibble",
                dododexTamingFood = "Simple Kibble > Raw Prime Meat > Raw Fish Meat > Raw Meat",
                fitsThrough = "Standard Doorway, Windowframe",
                carryableBy = "Survivor, Pteranodon, Argentavis, Quetzal",
                rideable = false,
                breedable = true
            ),

            // 17–29: GuiShan's Collection Remaining TBD Roster (Blank dossiers awaiting documentation)
            CreatureEntity.blankTbdDossier(
                id = "gsc_wellnhoferia",
                name = "Wellnhoferia",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 217
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_stethacanthus",
                name = "Stethacanthus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 218
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_protoceratops",
                name = "Protoceratops",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 219
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_gorgosaurus",
                name = "Gorgosaurus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 220
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_cryptoclidus",
                name = "Cryptoclidus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 221
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_shonisaurus",
                name = "Shonisaurus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 222
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_shantungosaurus",
                name = "Shantungosaurus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 223
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_archaeopotamus",
                name = "Archaeopotamus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 224
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_platecarpus",
                name = "Platecarpus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 225
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_palaeoloxodon",
                name = "Palaeoloxodon",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 226
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_propotamochoerus",
                name = "Propotamochoerus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 227
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_sinotyrannus",
                name = "Sinotyrannus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 228
            ),
            CreatureEntity.blankTbdDossier(
                id = "gsc_paradolichopithecus",
                name = "Paradolichopithecus",
                modName = GUISHAN_MOD_NAME,
                modId = GUISHAN_MOD_ID,
                pageNumber = 229
            )
        )
    }

    // =========================================================================
    // 2. KAMI'S FERAL CRITTERS: ORIGIN PACK (Mod ID: 1071375 — 4 Dinosaurs/Critters)
    // =========================================================================
    fun getKamisFeralCrittersCreatures(): List<CreatureEntity> {
        return listOf(
            CreatureEntity(
                id = "kami_kurupi",
                name = "Kurupi",
                speciesName = "Kurupi itaata",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Skittish Trickster",
                tamingMethod = "Interactive Dance Minigame (Meat / Simple Kibble)",
                preferredFood = "Simple Kibble > Raw Mutton > Raw Prime Meat > Raw Meat",
                tamingStrategy = "KAMI'S FERAL CRITTERS (#1071375) TAMING PROTOCOL: Do NOT tranquilize! Approach the wild Kurupi and feed it Meat or Simple Kibble to initiate a rhythm Dance Minigame. Match its dance prompts using Primary Attack, Secondary Attack, and X (or Gamepad Left Shoulder) in sequence to build affinity until tamed.",
                wildNotes = "KAMI'S FERAL CRITTERS DOSSIER (ScorchingKami): Named after the mischievous spirit of Guarani folklore, Kurupi itaata is a swift, three-toed Brazilian abelisaurid theropod with reduced forelimbs and rugged pelvic musculature. Found in standard, Scorched, and Aberrant variants, it darts through underbrush almost unseen.",
                domesticatedNotes = "An invaluable early-to-mid game infiltration and taming-assistant mount! Activating its Sneak/Stealth Mode cloaks both rider and mount like an upgraded Cactus Broth so wild predators ignore you. Even better, its 'Pacification Charm Dance' charms nearby aggressive wild creatures into a temporary passive state!",
                baseHealth = 420,
                baseStamina = 520,
                baseOxygen = 150,
                baseFood = 1800,
                baseWeight = 320,
                baseMelee = 32,
                baseTorpor = 650,
                torporDepletionRate = "Medium",
                saddleLevel = 25,
                saddleCrafting = "Smithy / Inventory: 140x Hide, 90x Fiber, 25x Keratin",
                specialAbilities = "• Stealth Camouflage Mode: Conceals mount and rider from wild creature aggro (enhanced Cactus Broth effect).\n• Pacification Charm Dance: Performs a hypnotic dance that calms aggressive wild creatures into a passive state.\n• Agile Abelisaur Sprint: High-speed traversal with low stamina drain across Island, Scorched, and Aberrant biomes.",
                harvestingRatings = "Raw Meat: 4/5 ★★★★☆ | Hide: 4/5 ★★★★☆ | Chitin: 3/5 ★★★☆☆",
                spawnCommand = "cheat gmsummon \"K_Kurupi_Character_BP_C\" 150\ncheat gmsummon \"K_Kurupi_Character_BP_SE_C\" 150\ncheat gmsummon \"K_Kurupi_Character_BP_AB_C\" 150",
                dossierUrl = "https://i.ytimg.com/vi/S6DjZx_dkaY/maxresdefault.jpg",
                isModded = true,
                modName = KAMI_MOD_NAME,
                modId = KAMI_MOD_ID,
                pageNumber = 215,
                iconKey = "kurupi",
                kibbleType = "Simple Kibble",
                dododexTamingFood = "Simple Kibble > Raw Mutton > Raw Meat (Dance Minigame)"
            ),
            CreatureEntity(
                id = "kami_titanophoneus",
                name = "Titanophoneus",
                speciesName = "Titanophoneus potens",
                timePeriod = "Middle Permian",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Special Passive (Level 64+ Dodo Egg + Live Tamed Dodos)",
                preferredFood = "Dodo Egg (Initial Bribe) > High-Level Tamed Dodos > Superior Kibble",
                tamingStrategy = "KAMI'S FERAL CRITTERS (#1071375) TAMING PROTOCOL: Requires Survivor Level 64+. Sneak up on a wild Titanophoneus and feed it a Dodo Egg to break its aggro and initiate taming. Once initiated, carry tamed Dodos up to it and feed them to the Titanophoneus—higher-level Dodos grant significantly more taming progress!",
                wildNotes = "KAMI'S FERAL CRITTERS DOSSIER (ScorchingKami): Meaning 'Titanic Murderer', Titanophoneus potens is a massive Permian dinocephalian synapsid with a heavy bone-reinforced skull and saber-like incisors. Spawns in Standard, Scorched, Aberrant, and terrifying Alpha variants that drop exclusive cosmetic trophies.",
                domesticatedNotes = "A rugged, self-healing Permian war-mount with a protective 2-passenger saddle. Titanophoneus can snatch smaller annoying creatures (like Pegomastax, Microraptors, or dilos) in its jaws and devour them to trigger a powerful self-healing regeneration burst!",
                baseHealth = 950,
                baseStamina = 480,
                baseOxygen = 200,
                baseFood = 3200,
                baseWeight = 580,
                baseMelee = 54,
                baseTorpor = 1500,
                torporDepletionRate = "Medium",
                saddleLevel = 64,
                saddleCrafting = "Smithy (Level 64 Two-Seat Armored Saddle): 320x Hide, 190x Fiber, 55x Metal Ingot",
                specialAbilities = "• Jaw Snatch & Devour Heal: Grabs small creatures in its jaws; executing a grabbed target rapidly heals Titanophoneus.\n• Protective Passenger Saddle: Carries a second tribe passenger safely across hostile terrain.\n• Permian Bone Skull Crush: High-impact bite with strong knockback resistance.",
                harvestingRatings = "Raw Prime Meat: 5/5 ★★★★★ | Raw Meat: 5/5 ★★★★★ | Hide & Keratin: 5/5 ★★★★★",
                spawnCommand = "cheat gmsummon \"K_Titanophoneus_Character_BP_C\" 150\ncheat gmsummon \"K_Titanophoneus_Character_BP_SE_C\" 150\ncheat gmsummon \"K_Titanophoneus_Character_BP_Aberrant_C\" 150",
                dossierUrl = "https://i.ytimg.com/vi/Yb3GGZw01Y8/maxresdefault.jpg",
                isModded = true,
                modName = KAMI_MOD_NAME,
                modId = KAMI_MOD_ID,
                pageNumber = 216,
                iconKey = "titanophoneus",
                kibbleType = "Superior Kibble",
                dododexTamingFood = "1x Dodo Egg + Live Tamed Dodos (Level 64+)"
            ),
            CreatureEntity(
                id = "kami_camarillasaurus",
                name = "Camarillasaurus",
                speciesName = "Camarillasaurus cirugedae",
                timePeriod = "Early Cretaceous",
                diet = "Carnivore / Piscivore",
                temperament = "Territorial Pack Hunter",
                tamingMethod = "Interactive Prompt Taming (Custom Mod Indicators)",
                preferredFood = "Regular Kibble > Raw Prime Fish Meat > Raw Prime Meat",
                tamingStrategy = "KAMI'S FERAL CRITTERS (#1071375) TAMING PROTOCOL: Inhabits forests, grasslands, and Aberration radiation zones. Follow the custom on-screen interaction indicators to appease and feed the Camarillasaurus without triggering pack hostility.",
                wildNotes = "KAMI'S FERAL CRITTERS DOSSIER (ScorchingKami): A distinctive Early Cretaceous ceratosaur/spinosaurid relative from Spain. While the standard island variant is a nimble companion, the radiation-mutated Aberrant Camarillasaurus grows to the size of a Triceratops and rules underground rivers!",
                domesticatedNotes = "Available as both an agile pack-hunting companion (Standard) and a full-sized rideable amphibious mount (Aberrant Variant). Deals armor-piercing bite damage, pins small prey, tilts smoothly in 360 degrees underwater, and can breach-leap high out of lakes and rivers.",
                baseHealth = 680,
                baseStamina = 460,
                baseOxygen = 850,
                baseFood = 2600,
                baseWeight = 440,
                baseMelee = 44,
                baseTorpor = 1100,
                torporDepletionRate = "Medium",
                saddleLevel = 42,
                saddleCrafting = "Smithy: 240x Hide, 150x Fiber, 35x Chitin (Rideable Aberrant & Standard Harness)",
                specialAbilities = "• Armor-Piercing Jaws: Bites penetrate target armor and snag small targets.\n• Aberrant Giant Variant: Radiation-adapted variant grows to full rideable mount size.\n• Hydro-Breach Leap: Tilts freely underwater and launches out of river surfaces with momentum.\n• Pack Skirmisher Synergy: Boosts attack speed and defense when hunting alongside packmates.",
                harvestingRatings = "Prime Fish Meat: 5/5 ★★★★★ | Raw Meat: 4/5 ★★★★☆ | Chitin: 4/5 ★★★★☆",
                spawnCommand = "cheat gmsummon \"K_Camarillasaurus_Character_BP_C\" 150\ncheat gmsummon \"K_Camarillasaurus_Character_BP_Aberrant_C\" 150",
                dossierUrl = "https://i.ytimg.com/vi/fEwPHNHOULM/maxresdefault.jpg",
                isModded = true,
                modName = KAMI_MOD_NAME,
                modId = KAMI_MOD_ID,
                pageNumber = 217,
                iconKey = "camarillasaurus",
                kibbleType = "Regular Kibble",
                dododexTamingFood = "Regular Kibble > Prime Fish Meat > Raw Prime Meat"
            ),
            CreatureEntity(
                id = "kami_taniwhasaurus",
                name = "Taniwhasaurus",
                speciesName = "Taniwhasaurus oweni",
                timePeriod = "Late Cretaceous",
                diet = "Piscivore / Carnivore",
                temperament = "Agile Aquatic Hunter",
                tamingMethod = "Active Ride Taming (Equus-Style) / Otter-Style (Dwarf)",
                preferredFood = "Simple Kibble > Raw Prime Fish Meat > Raw Fish Meat",
                tamingStrategy = "KAMI'S FERAL CRITTERS (#1071375) TAMING PROTOCOL: Standard rideable variant uses an Equus-style active ocean ride tame! Feed it Simple Kibble or Prime Fish Meat from your hotbar, mount it, and feed it on prompt while it swims (wild sea creatures will not aggro while riding unless you get bucked off). The rare Dwarf shoulder-pet variant is tamed by dragging dead fish to it like an Otter.",
                wildNotes = "KAMI'S FERAL CRITTERS DOSSIER (ScorchingKami): Named after the supernatural aquatic Taniwha beings of Māori legend, Taniwhasaurus oweni is a sleek, hyper-agile tylosaurine mosasaurid that patrols coastal shallows and deep ocean trenches in both full-sized rideable and Dwarf shoulder-pet forms.",
                domesticatedNotes = "The ultimate deep-sea scout and treasure hunter! Possesses built-in sonar that detects Deep Sea Loot Crates, a high-speed Directional Water Dash, and the ability to vault onto beaches to escape alpha predators. Its Dwarf shoulder-pet variant can carry cave Artifacts and unleash a hunger-draining roar on wild creatures to speed up knockout taming!",
                baseHealth = 720,
                baseStamina = 580,
                baseOxygen = 9999,
                baseFood = 2800,
                baseWeight = 460,
                baseMelee = 46,
                baseTorpor = 1050,
                torporDepletionRate = "Medium",
                saddleLevel = 35,
                saddleCrafting = "Smithy: 210x Hide, 140x Fiber, 30x Silica Pearls",
                specialAbilities = "• Deep Sea Loot Crate Radar: Passively detects and highlights submerged Deep Sea Loot Crates.\n• Directional Water Dash (Right Click) & Thrash (X): Instant underwater dodge-dash and 360-degree bite thrash.\n• Shoreline Vault: Can leap onto land beaches to escape deep-ocean apex threats.\n• Dwarf Variant Hunger Roar (Z) & Artifact Carrier: Dwarf shoulder pet holds Artifacts and drains wild dino food for fast taming.",
                harvestingRatings = "Prime Fish Meat: 5/5 ★★★★★ | Raw Fish Meat: 5/5 ★★★★★ | Silica Pearls: 4/5 ★★★★☆",
                spawnCommand = "cheat gmsummon \"K_Taniwhasaurus_Character_BP_C\" 150\ncheat gmsummon \"K_Taniwhasaurus_Character_BP_Dwarf_C\" 150",
                dossierUrl = "https://i.ytimg.com/vi/uNGUeWfCZZY/maxresdefault.jpg",
                isModded = true,
                modName = KAMI_MOD_NAME,
                modId = KAMI_MOD_ID,
                pageNumber = 218,
                iconKey = "taniwhasaurus",
                kibbleType = "Simple Kibble",
                dododexTamingFood = "Simple Kibble > Prime Fish Meat > Raw Fish Meat"
            )
        )
    }
}
