package com.example.data

object PreloadedDinoData {
    fun getAllInitialCreatures(): List<CreatureEntity> {
        return listOf(
            CreatureEntity(
                id = "rex",
                name = "Tyrannosaurus Rex",
                speciesName = "Tyrannosaurus dominum",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout",
                preferredFood = "Exceptional Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "Standard metal gate trap (3-4 dinosaur gateways with large bear trap in center). Lure the Rex into the trap, loop around to close the final gate, and fire Tranquilizer Darts or Shocking Tranquilizer Darts into its head. Aim for steady cadence to avoid wasting shots. Beware of wandering alpha predators while guarding its unconscious body.",
                wildNotes = "Among the deadliest predators on the Island, Tyrannosaurus dominum is an apex hunter whose terrifying roar can paralyze lesser beasts with fear. Its sheer mass and crushing jaw pressure allow it to shrug off trauma that would fell lesser beasts.",
                domesticatedNotes = "Taming a Rex is a hallmark achievement of any established tribe. Their unmatched bulk and destructive melee make them the indispensable backbone of boss arena battle parties against the Broodmother, Megapithecus, and Overseer.",
                baseHealth = 1100,
                baseStamina = 420,
                baseOxygen = 150,
                baseFood = 3000,
                baseWeight = 500,
                baseMelee = 62,
                baseTorpor = 1550,
                torporDepletionRate = "Medium",
                saddleLevel = 74,
                saddleCrafting = "Smithy: 380x Hide, 200x Fiber, 50x Metal Ingot",
                specialAbilities = "• Roar: Induces fear in creatures below level 50, causing them to poop and freeze in terror for 10 seconds.\n• High knockback resistance on standard attacks.\n• Boss arena primary damage dealer.",
                harvestingRatings = "Raw Meat: 5/5 ★★★★★ | Raw Prime Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★ | Chitin: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Rex_Character_BP_C\ncheat gfi RexSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA",
                modId = "vanilla",
                pageNumber = 1,
                iconKey = "rex"
            ),
            CreatureEntity(
                id = "argentavis",
                name = "Argentavis",
                speciesName = "Argentavis atrocollis",
                timePeriod = "Late Miocene",
                diet = "Carnivore",
                temperament = "Short-Tempered",
                tamingMethod = "Knockout",
                preferredFood = "Superior Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "Trap with 3-4 stone doorframes and 2 reinforced doors, or use a Net Projectile. Shoot with Tranquilizer Darts. Avoid letting it feast on wild corpses during the knockout, as its rapid healing buff will restore its health and clear torpor.",
                wildNotes = "Argentavis atrocollis is an enormous condor-like bird that patrols mountainous crags. It displays a fierce territorial disposition and will attack any survivor that ventures too near its aerial perch.",
                domesticatedNotes = "The quintessential mid-to-late game workhorse. Its saddle functions as a portable Smithy, and its talon carry enables transporting heavy mining dinosaurs like the Ankylosaurus and Doedicurus directly to metal nodes.",
                baseHealth = 365,
                baseStamina = 400,
                baseOxygen = 150,
                baseFood = 2000,
                baseWeight = 400,
                baseMelee = 25,
                baseTorpor = 600,
                torporDepletionRate = "Slow",
                saddleLevel = 62,
                saddleCrafting = "Smithy: 350x Hide, 185x Fiber, 150x Chitin/Keratin",
                specialAbilities = "• Mobile Smithy: Craft metal tools and saddles in flight.\n• Weight Reduction: 50% weight reduction on Metal, Metal Ingot, Obsidian, Crystal, and Stone.\n• Rapid Health Regeneration: Eating corpses triggers a massive healing aura.\n• Dual Grab: Talons carry medium creatures; beak carries small creatures.",
                harvestingRatings = "Raw Meat: 4/5 ★★★★☆ | Prime Meat: 4/5 ★★★★☆ | Hide: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Argent_Character_BP_C\ncheat gfi ArgentavisSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA",
                modId = "vanilla",
                pageNumber = 2,
                iconKey = "argentavis"
            ),
            CreatureEntity(
                id = "carcharodontosaurus",
                name = "Carcharodontosaurus",
                speciesName = "Carcharodontosaurus medicurator",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Special Mechanic (Friendliness & Hunt)",
                preferredFood = "Dead Corpses (Rex / Bronto) for Friendliness > Wild Creature Kills",
                tamingStrategy = "NON-VIOLENT UNIQUE TAMING: Do NOT tranquilize. Drag large dead corpses (e.g. Baby Rexes or Brontos) to its feet. Once the Friendliness meter fills, mount it and ride it to slaughter wild dinos within 10 minutes. The higher the target's HP, the faster the taming percentage rises.",
                wildNotes = "Towering even over the Tyrannosaurus, Carcharodontosaurus is a relentless bloodthirsty powerhouse. Its frenzy builds with each kill, entering a bloodrage that boosts movement and healing to terrifying heights.",
                domesticatedNotes = "Possessing the 'Bloodrage' mechanic, each kill stacks damage up to 100 times. In prolonged combat or OSD defenses, a fully stacked Carcharodontosaurus out-damages nearly every creature in existence.",
                baseHealth = 70000,
                baseStamina = 400,
                baseOxygen = 150,
                baseFood = 4000,
                baseWeight = 950,
                baseMelee = 211,
                baseTorpor = 9000,
                torporDepletionRate = "Extreme",
                saddleLevel = 96,
                saddleCrafting = "Smithy: 500x Hide, 350x Fiber, 180x Metal Ingot, 20x Chitin",
                specialAbilities = "• Bloodrage Stacks: Gains up to 100 stacks from killing creatures, ramping up damage by up to +275% and massively accelerating health regen.\n• Tail Sweep: 360-degree tail attack that shatters armor and knocks enemies back.\n• Inciting Roar: Grants movement speed and attack buffs to allied tames.",
                harvestingRatings = "Raw Meat: 5/5 ★★★★★ | Raw Prime Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                spawnCommand = "cheat summon Carcha_Character_BP_C\ncheat gfi CarchaSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA",
                modId = "vanilla",
                pageNumber = 3,
                iconKey = "carcha"
            ),
            CreatureEntity(
                id = "ankylosaurus",
                name = "Ankylosaurus",
                speciesName = "Ankylosaurus magnaffinis",
                timePeriod = "Late Cretaceous",
                diet = "Herbivore",
                temperament = "Docile",
                tamingMethod = "Knockout",
                preferredFood = "Regular Kibble > Crops (Savoroot/Rockarrot) > Mejoberries",
                tamingStrategy = "Easily outpaced on foot. Backpedal while firing Tranquilizer Arrows from a Crossbow or Tranquilizer Darts. Watch its club tail if it closes the distance. Its heavy armored shell deflects body damage, so aim directly for its unarmored head.",
                wildNotes = "A docile, low-slung living tank with thick osteoderm scutes and a massive bony tail club. It spends peaceful days stripping boulders and flora along river valleys, striking back with pulverizing force only when provoked.",
                domesticatedNotes = "The premier metal excavator in Ark. Reduces the weight of raw Metal in its inventory by 85%, turning mineral gathering expeditions into monumental hauls.",
                baseHealth = 700,
                baseStamina = 175,
                baseOxygen = 150,
                baseFood = 3000,
                baseWeight = 250,
                baseMelee = 50,
                baseTorpor = 420,
                torporDepletionRate = "Very Slow",
                saddleLevel = 36,
                saddleCrafting = "Smithy: 260x Hide, 140x Fiber, 10x Metal Ingot",
                specialAbilities = "• 85% Metal Weight Reduction: Allows hoarding massive quantities of raw metal.\n• Premier harvester of Metal, Flint, Crystal, and Obsidian.\n• Heavy Armor: High passive damage resistance on its back shell.",
                harvestingRatings = "Metal: 5/5 ★★★★★ | Flint: 5/5 ★★★★★ | Crystal: 4/5 ★★★★☆ | Obsidian: 4/5 ★★★★☆ | Berries: 3/5 ★★★☆☆",
                spawnCommand = "cheat summon Ankylo_Character_BP_C\ncheat gfi AnkyloSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA",
                modId = "vanilla",
                pageNumber = 4,
                iconKey = "ankylo"
            ),
            CreatureEntity(
                id = "therizinosaurus",
                name = "Therizinosaurus",
                speciesName = "Therizinosaurus multiensifer",
                timePeriod = "Late Cretaceous",
                diet = "Herbivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout",
                preferredFood = "Exceptional Kibble > Crops > Mejoberries",
                tamingStrategy = "Extremely dangerous. Build a 3x3 stone trap with ramps or shoot from high rock platforms. Its torpor drops rapidly, so carry dozens of Narcotics or Bio-Toxin and keep its head full of tranq darts until down.",
                wildNotes = "Locally nicknamed the 'Tickle Monster' by wry survivors, there is nothing humorous about its razor-sharp six-foot scythe claws. It guards its feeding territories with venomous aggression.",
                domesticatedNotes = "One of the most versatile herbivores in existence. Can be specialized in either 'Delicate Harvesting' (Fiber, Rare Flowers) or 'Power Harvesting' (Wood, Hide, Raw Meat), and matches carnivores in combat capability.",
                baseHealth = 870,
                baseStamina = 300,
                baseOxygen = 150,
                baseFood = 3000,
                baseWeight = 365,
                baseMelee = 52,
                baseTorpor = 925,
                torporDepletionRate = "Fast",
                saddleLevel = 69,
                saddleCrafting = "Smithy: 285x Hide, 160x Fiber, 55x Metal Ingot, 120x Wood",
                specialAbilities = "• Dual Harvest Focus: Level up Power or Delicate harvesting stats.\n• Harvests almost all resources: Wood, Fiber, Rare Flowers, Rare Mushrooms, Hide.\n• Vegetarian Boss Arena Mount: Immune to Dragon's bonus carnivore fire multiplier; consumes Sweet Vegetable Cake for rapid healing in combat.",
                harvestingRatings = "Wood: 5/5 ★★★★★ | Fiber: 5/5 ★★★★★ | Rare Flowers: 5/5 ★★★★★ | Hide: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Therizino_Character_BP_C\ncheat gfi TherizinosaurusSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA",
                modId = "vanilla",
                pageNumber = 5,
                iconKey = "therizino"
            ),
            CreatureEntity(
                id = "gigantoraptor",
                name = "Gigantoraptor",
                speciesName = "Gigantoraptor regalis",
                timePeriod = "Late Cretaceous",
                diet = "Omnivore",
                temperament = "Territorial",
                tamingMethod = "Special Mechanic (Baby Dance Tame)",
                preferredFood = "Dance Mini-Game (No food required directly)",
                tamingStrategy = "Locate an active wild nest guarded by a parent Gigantoraptor. Distract the adult with fertilized eggs, then approach the nest baby. Play the imitation dance mini-game (matching gestures in rhythm) until the baby imprint bond reaches 100%.",
                wildNotes = "A majestic, feathered theropod of staggering size with a maternal devotion unmatched on the Island. It will defend its nestlings to the death against any intruder.",
                domesticatedNotes = "The ultimate breeding nursery companion. Can adopt orphaned wild babies, hold young tames in its protective saddle pouch, and significantly accelerate imprinting progress on baby dinosaurs.",
                baseHealth = 1250,
                baseStamina = 420,
                baseOxygen = 150,
                baseFood = 3200,
                baseWeight = 520,
                baseMelee = 48,
                baseTorpor = 1200,
                torporDepletionRate = "Medium",
                saddleLevel = 68,
                saddleCrafting = "Smithy: 320x Hide, 220x Fiber, 45x Metal Ingot, 75x Feathers",
                specialAbilities = "• Baby Nursery Saddle: Carries up to 2 baby creatures safely in specialized feather pouches.\n• Imprint Booster: Grants full imprint bonus to adopted offspring.\n• Feather Flap & Jump: High leaps with feathered glide descent.",
                harvestingRatings = "Meat: 3/5 ★★★☆☆ | Berries: 4/5 ★★★★☆ | Fiber: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Gigantoraptor_Character_BP_C\ncheat gfi GigantoRaptorSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA (Community Vote)",
                modId = "vanilla",
                pageNumber = 6,
                iconKey = "gigantoraptor"
            ),
            CreatureEntity(
                id = "fasolasuchus",
                name = "Fasolasuchus",
                speciesName = "Fasolasuchus sabulensis",
                timePeriod = "Late Triassic",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Special Mechanic (Sand Rodeo)",
                preferredFood = "Extraordinary Kibble > Raw Mutton > Prime Meat",
                tamingStrategy = "Find a Fasolasuchus submerged in the Scorched Earth dunes. Throw an explosive or shock projectile to force it up, then mount its back. Steer it into rocks and stone spires to build its torpor until it knocks itself out!",
                wildNotes = "Submerged beneath desert sand like an armored prehistoric submarine, Fasolasuchus sabulensis ambush-drags prey under the dunes in swirling sand vortices.",
                domesticatedNotes = "A desert behemoth. It can burrow survivors through desert sand, deliver devastating tail sweeps that strip armor, and its corrosive sand attacks shred Deathworm carapaces.",
                baseHealth = 1400,
                baseStamina = 380,
                baseOxygen = 150,
                baseFood = 3500,
                baseWeight = 600,
                baseMelee = 55,
                baseTorpor = 2000,
                torporDepletionRate = "Medium",
                saddleLevel = 70,
                saddleCrafting = "Smithy: 350x Hide, 250x Fiber, 80x Sand, 60x Metal Ingot",
                specialAbilities = "• Sand Burrowing: Submerge entirely beneath desert sands for stealth and thermal insulation.\n• Sand Vortex: Creates a quicksand trap immobilizing surrounding enemies.\n• Tail Sweep: Massive area-of-effect stun on pursuers.",
                harvestingRatings = "Raw Meat: 4/5 ★★★★☆ | Hide: 5/5 ★★★★★ | Chitin: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Fasolasuchus_Character_BP_C\ncheat gfi FasolasuchusSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA (Scorched Earth)",
                modId = "vanilla",
                pageNumber = 7,
                iconKey = "fasolasuchus"
            ),
            CreatureEntity(
                id = "yi_ling",
                name = "Yi Ling",
                speciesName = "Yi qi / Yi ling",
                timePeriod = "Late Jurassic",
                diet = "Carnivore",
                temperament = "Skittish / Opportunistic",
                tamingMethod = "Knockout (Unique Dodging)",
                preferredFood = "Exceptional Kibble > Congealed Gas Balls > Raw Mutton",
                tamingStrategy = "Engage in open cavern spaces. It glides and fires poisonous feather darts. Dodge its volley of feathers, and shoot it with Tranquilizer Darts immediately after it lands on walls or ceilings.",
                wildNotes = "A bizarre scansoriopterygid with bat-like membranous wings and long quill feathers. It glides along Aberration's subterranean fungal canopy, raining corrosive quills upon subterranean stalkers.",
                domesticatedNotes = "A supreme reconnaissance and harrying mount. Can scale vertical rock walls, glide silently between bioluminescent caverns, and fire customizeable feather volleys that debilitate enemies with stacking acid or torpor.",
                baseHealth = 480,
                baseStamina = 450,
                baseOxygen = 150,
                baseFood = 1800,
                baseWeight = 280,
                baseMelee = 32,
                baseTorpor = 700,
                torporDepletionRate = "Fast",
                saddleLevel = 60,
                saddleCrafting = "Smithy: 220x Hide, 180x Fiber, 40x Green Gem, 30x Metal Ingot",
                specialAbilities = "• Wall Clinging & Gliding: Clings to walls and performs directional aerodynamic glides.\n• Feather Volley: Fires projectile feathers with stacking elemental effects.\n• Aerial Agility: Can execute mid-air 180-degree pivots.",
                harvestingRatings = "Meat: 3/5 ★★★☆☆ | Hide: 3/5 ★★★☆☆ | Organic Polymer: 4/5 ★★★★☆",
                spawnCommand = "cheat summon YiLing_Character_BP_C\ncheat gfi YiLingSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA (Aberration)",
                modId = "vanilla",
                pageNumber = 8,
                iconKey = "yiling"
            ),
            // OFFICIAL BASE GAME ADDITIONS SECTION (OFFICIALLY INTEGRATED INTO ASA)
            CreatureEntity(
                id = "mod_ceratosaurus",
                name = "Ceratosaurus",
                speciesName = "Ceratosaurus punctatura",
                timePeriod = "Late Jurassic",
                diet = "Carnivore",
                temperament = "Territorial",
                tamingMethod = "Special Mechanic (Venom Cocktail)",
                preferredFood = "Superior Kibble > Raw Mutton > Prime Meat",
                tamingStrategy = "OFFICIAL ASA TAMING PROCESS: Brew Ceratosaurus Venom Hemotoxin Cocktail at an Alchemy / Cooking Pot. Feed the cocktail to a sacrificial tamed dino (such as a Stego or Rex). Allow the wild Ceratosaurus to attack your poisoned dino until its venom intoxication reaches 100%, causing it to pass out peacefully for passive feeding!",
                wildNotes = "Officially integrated into Ark: Survival Ascended base game. A fierce horned carnivore known for its necrotic venom glands and hyper-aggressive pack hierarchy. Its horn secretions cause hemorrhaging venom decay in any wounded flesh.",
                domesticatedNotes = "An elite hit-and-run combat mount. Its primary horn thrust applies a venom bleed that heals the Ceratosaurus while draining enemy stamina. Its burst of sprint speed enables outrunning nearly any land adversary.",
                baseHealth = 950,
                baseStamina = 420,
                baseOxygen = 150,
                baseFood = 2800,
                baseWeight = 420,
                baseMelee = 42,
                baseTorpor = 1100,
                torporDepletionRate = "Medium",
                saddleLevel = 65,
                saddleCrafting = "Smithy: 280x Hide, 180x Fiber, 45x Metal Ingot, 12x Cerato Horn Spike",
                specialAbilities = "• Necrotic Horn Bleed: Stacking venom bleed that saps target stamina and heals the rider's mount.\n• Tail Thrash: Flings pursuing raptors and small carnivores.\n• Bloodrush Sprint: Temporary massive burst of velocity.",
                harvestingRatings = "Raw Meat: 4/5 ★★★★☆ | Prime Meat: 5/5 ★★★★★ | Keratin: 5/5 ★★★★★",
                spawnCommand = "cheat summon Ceratosaurus_Character_BP_C\ncheat gfi CeratoSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA (Base Addition)",
                modId = "vanilla_additions",
                pageNumber = 9,
                iconKey = "ceratosaurus"
            ),
            CreatureEntity(
                id = "mod_deinosuchus",
                name = "Deinosuchus",
                speciesName = "Deinosuchus riograndensis",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Passive (Bask Feed) or Knockout",
                preferredFood = "Superior Kibble > Raw Mutton > Raw Prime Meat",
                tamingStrategy = "OFFICIAL ASA TAMING: Wait for the Deinosuchus to open its jaws while basking on the riverbank ('Giga-Bask' stance). Carefully sneak up in Ghillie armor directly in front of its open mouth and feed it Superior Kibble. Back away before it snaps its jaws shut!",
                wildNotes = "Officially integrated into Ark: Survival Ascended base game. The colossal terror of swamp estuaries. Its skull is equipped with bone-crushing jaw muscles capable of biting through heavy metal armor and crushing entire boats.",
                domesticatedNotes = "Unrivaled amphibious heavy brawler. Its charged 'Giga-Bite' delivers hundreds of percent armor-piercing damage, capable of obliterating Alpha creatures in a single crushing snap.",
                baseHealth = 1500,
                baseStamina = 320,
                baseOxygen = 800,
                baseFood = 3500,
                baseWeight = 650,
                baseMelee = 60,
                baseTorpor = 1800,
                torporDepletionRate = "Slow",
                saddleLevel = 72,
                saddleCrafting = "Smithy: 390x Hide, 220x Fiber, 70x Metal Ingot, 40x Cementing Paste",
                specialAbilities = "• Charged Giga-Bite: Hold secondary attack to charge up a devastating crushing clamp that shatters armor.\n• Basking Armor Buff: Takes reduced damage on land while sunning.\n• 360-degree Tail Sweep: Clear surrounding hostiles in water or mud.",
                harvestingRatings = "Raw Meat: 5/5 ★★★★★ | Raw Prime Meat: 5/5 ★★★★★ | Hide: 5/5 ★★★★★",
                spawnCommand = "cheat summon Deinosuchus_Character_BP_C\ncheat gfi DeinosuchusSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA (Base Addition)",
                modId = "vanilla_additions",
                pageNumber = 10,
                iconKey = "deinosuchus"
            ),
            CreatureEntity(
                id = "mod_brachiosaurus",
                name = "Brachiosaurus",
                speciesName = "Brachiosaurus altithorax",
                timePeriod = "Late Jurassic",
                diet = "Herbivore",
                temperament = "Docile",
                tamingMethod = "Special Knockout (Bipedal Stomp Stun)",
                preferredFood = "Exceptional Kibble > Sweet Vegetable Cake > Crops",
                tamingStrategy = "OFFICIAL ASA TAMING: Attack the legs of a Brachiosaurus to enrage it until it rises onto its hind legs for a colossal earthquake stomp. While it is reared up on two legs, fire explosive cannon shells, boulders, or high-tier tranq rockets at its unarmored underbelly to force its torpor to spike!",
                wildNotes = "Officially integrated into Ark: Survival Ascended base game. A monumental sauropod whose head scrapes the clouds. Gentle by nature, its immense weight can trigger localized shockwaves if disturbed.",
                domesticatedNotes = "The pinnacle resource gathering and siege dinosaur. Its high reach allows harvesting redwood canopy flora and mountainsides, while its tectonic foot stomps disintegrate enemy stone and greenhouse fortifications.",
                baseHealth = 4200,
                baseStamina = 450,
                baseOxygen = 150,
                baseFood = 12000,
                baseWeight = 2800,
                baseMelee = 75,
                baseTorpor = 8500,
                torporDepletionRate = "Slow",
                saddleLevel = 88,
                saddleCrafting = "Smithy: 650x Hide, 450x Fiber, 120x Metal Ingot, 80x Wood",
                specialAbilities = "• Bipedal Earthquake Stomp: Rears up to crush entire formations with devastating tectonic damage.\n• Colossal Weight Capacity: Can transport thousands of pounds of ores and timber.\n• Sweeping Tail Swipe: Defends flank against carnivore packs.",
                harvestingRatings = "Wood: 5/5 ★★★★★ | Berries: 5/5 ★★★★★ | Thatch: 5/5 ★★★★★",
                spawnCommand = "cheat summon Brachiosaurus_Character_BP_C\ncheat gfi BrachioSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA (Base Addition)",
                modId = "vanilla_additions",
                pageNumber = 11,
                iconKey = "brachiosaurus",
                dossierUrl = "https://ark.wiki.gg/images/Mod_ARK_Additions_Dossier_Brachiosaurus.png"
            ),
            CreatureEntity(
                id = "mod_archelon",
                name = "Archelon",
                speciesName = "Archelon ischyros",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore (Jellyfish Specialist)",
                temperament = "Docile",
                tamingMethod = "Passive (Sushi / Fish)",
                preferredFood = "Superior Kibble > Raw Prime Fish Meat > Cooked Prime Fish Meat",
                tamingStrategy = "OFFICIAL ASA TAMING: Prepare Fish Sushi or Raw Prime Fish Meat. Swim alongside the gentle giant using SCUBA gear and hand-feed it every few minutes. Keep sea predators like Megalodons away during the feeding cycle.",
                wildNotes = "Officially integrated into Ark: Survival Ascended base game. An ancient marine turtle of immense proportions. Its leathery carapace and thick blubber provide complete immunity to the bio-electrical stings of Cnidaria jellyfish.",
                domesticatedNotes = "The premier ocean harvester and deep-sea submarine. It harvests Bio-Toxin by the thousands without taking electrical shock or stun damage, and its saddle provides a localized breathable air bubble for divers.",
                baseHealth = 1800,
                baseStamina = 350,
                baseOxygen = 2000,
                baseFood = 4000,
                baseWeight = 850,
                baseMelee = 45,
                baseTorpor = 1400,
                torporDepletionRate = "Slow",
                saddleLevel = 58,
                saddleCrafting = "Smithy: 280x Hide, 190x Fiber, 60x Chitin, 30x Metal Ingot",
                specialAbilities = "• Cnidaria Jellyfish Immunity: Unaffected by electric stings; gathers massive quantities of Bio-Toxin.\n• Submarine Oxygen Dome: Saddle supplies breathable air to rider and nearby swimmers.\n• Shell Shield Defense: Enters defensive shell tuck to shrug off 80% incoming damage.",
                harvestingRatings = "Bio-Toxin: 5/5 ★★★★★ | Prime Fish Meat: 4/5 ★★★★☆ | Chitin: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Archelon_Character_BP_C\ncheat gfi ArchelonSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA (Base Addition)",
                modId = "vanilla_additions",
                pageNumber = 12,
                iconKey = "archelon"
            ),
            CreatureEntity(
                id = "mod_xiphactinus",
                name = "Xiphactinus",
                speciesName = "Xiphactinus audax",
                timePeriod = "Late Cretaceous",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Special Passive (Cloud Blood Frenzy / Tranqs)",
                preferredFood = "Superior Kibble > Raw Prime Fish Meat > Raw Mutton",
                tamingStrategy = "OFFICIAL ASA TAMING: Lure into open water or a deep sea cage. When it goes into its feeding frenzy mode, lure it into swallowing tranq-soaked fish chunks, or fire tranq harpoons directly into its gullet as it lunges.",
                wildNotes = "Officially integrated into Ark: Survival Ascended base game. A terrifying predatory teleost fish known colloquially as the 'swordfish'. Its gargantuan jaws lined with dagger-like teeth swallow whole prey in a single gulp.",
                domesticatedNotes = "The supreme ocean attack submarine. Its thrashing speed allows leaping clean out of water, snatching coastal flyers, and grinding enemy hulls to driftwood.",
                baseHealth = 1100,
                baseStamina = 420,
                baseOxygen = 1000,
                baseFood = 3200,
                baseWeight = 520,
                baseMelee = 55,
                baseTorpor = 1350,
                torporDepletionRate = "Medium",
                saddleLevel = 64,
                saddleCrafting = "Smithy: 320x Hide, 210x Fiber, 55x Metal Ingot",
                specialAbilities = "• Swallow Whole: Consumes small aquatic predators and survivors instantly.\n• Blood Frenzy: Attack speed doubles when wounded prey bleed in water.\n• Breaching Jump: Can propel itself into midair to tackle aerial flyers.",
                harvestingRatings = "Fish Meat: 5/5 ★★★★★ | Prime Fish Meat: 5/5 ★★★★★ | Chitin: 4/5 ★★★★☆",
                spawnCommand = "cheat summon Xiphactinus_Character_BP_C\ncheat gfi XiphactinusSaddle 1 0 0",
                isModded = false,
                modName = "Official ASA (Base Addition)",
                modId = "vanilla_additions",
                pageNumber = 13,
                iconKey = "xiphactinus"
            )
        ).plus(GenesisAndOfficialDossierData.getGenesisAndOfficialCreatures())
            .plus(ClassicIslandDossierData.getClassicCreatures())
            .plus(ASECoreCreaturesData.getCoreIslandCreatures())
            .plus(ASEScorchedAndAberrationData.getScorchedAndAberrationCreatures())
            .plus(ASEExtinctionAndGenesis2Data.getExtinctionAndGenesis2Creatures())
            .plus(PrehistoricBeastsDossierData.getAllCreatures())
            .plus(ASANewCreaturesAndModsData.getNewCreatures())
            .plus(ArkAscendedCreatureSyncManager.getCuratedPreReleaseAndRecentIntel().map { it.creature })
            .let { list -> deduplicateCreatures(list) }
            .map { creature ->
                if (creature.isBlankDossier()) {
                    return@map creature
                }
                val isPrehistoricBeast = PrehistoricBeastsImageUrls.isPrehistoricBeast(creature)
                val pbUrl = if (isPrehistoricBeast) {
                    PrehistoricBeastsImageUrls.getPrehistoricBeastImageUrl(creature)
                } else null
                val officialUrl = if (!isPrehistoricBeast && !creature.isModded) {
                    com.example.ui.components.getOfficialDossierUrl(creature)
                } else null
                val bestUrl = pbUrl
                    ?: officialUrl
                    ?: creature.dossierUrl?.takeIf { it.isNotBlank() && !it.contains("placeholder", ignoreCase = true) }
                    ?: if (!isPrehistoricBeast) com.example.ui.components.getOfficialDossierUrl(creature) else null
                    ?: if (!creature.isModded) com.example.ui.components.getWikiCreatureRenderUrl(creature) else null
                if (bestUrl != null && bestUrl != creature.dossierUrl) {
                    creature.copy(dossierUrl = bestUrl)
                } else {
                    creature
                }
            }
            .sortedBy { it.listDisplayName().lowercase().trim() }
            .mapIndexed { idx, creature ->
                creature.copy(pageNumber = idx + 1)
            }
    }

    private val DISTINCT_MOD_COLLECTION_IDS = setOf(
        GuishanAndKamiModsData.GUISHAN_MOD_ID,
        GuishanAndKamiModsData.KAMI_MOD_ID,
        BirdwatcherSparkyDrakyrosWildArkData.BIRDWATCHER_MOD_ID,
        BirdwatcherSparkyDrakyrosWildArkData.WILD_ARK_MOD_ID,
        BirdwatcherSparkyDrakyrosWildArkData.SPARKY_MOD_ID,
        BirdwatcherSparkyDrakyrosWildArkData.DRAKYROS_MOD_ID,
        BirdwatcherSparkyDrakyrosWildArkData.ORTHROS_MOD_ID,
        "929532", // Prehistoric Beasts Part 1
        "930104", // Prehistoric Beasts Part 2
        "931557", // Prehistoric Beasts Part 3
        "933454", // Prehistoric Beasts Part 4
        "935391", // Prehistoric Beasts Part 5
        "928793", // Paleo ARK: Ascended
        "928923", // Gryphons Ascended
        "930882", // MarniiMods: Horses Ascended
        "931201", // S-Dinos Ascended
        "938412", // Pyroraptor Ascended
        "941203", // Edmontosaurus Ascended
        "942150"  // Saurophaganax Ascended
    )

    /**
     * Produces the deduplication key for a creature while keeping independent mod collections
     * (such as GuiShan's Collection, Birdwatcher's Collection, and Wild Ark) distinct even when
     * they share a genus name (e.g. Shonisaurus, Apatosaurus, Skorpiovenator).
     */
    fun deduplicationKey(creature: CreatureEntity): String {
        val baseKey = normalizeCreatureKey(creature.name)
        return if (creature.isModded && (creature.isBlankDossier() || creature.modId in DISTINCT_MOD_COLLECTION_IDS)) {
            "${baseKey}__mod_${creature.modId.ifBlank { creature.id }}"
        } else {
            baseKey
        }
    }

    /**
     * Normalizes dinosaur common names into a canonical comparison key so that mod variants,
     * classic island entries, ARK Wiki short/long names, and duplicate mod IDs are merged
     * accurately into a single entry.
     */
    fun normalizeCreatureKey(name: String): String {
        var lower = name.lowercase().trim()
        val prefixes = listOf(
            "moro's ", "moros ", "moro ", "paleo ", "the ",
            "classic ", "modded ", "curseforge specimen #", "curseforge "
        )
        for (prefix in prefixes) {
            lower = lower.replace(prefix, "")
        }
        val clean = lower.filter { it.isLetterOrDigit() }
        return when (clean) {
            "tyrannosaurusrex", "tyrannosaurus", "trex", "rex" -> "rex"
            "spinosaurus", "spinosaur", "spino" -> "spinosaurus"
            "therizinosaurus", "therizinosaur", "therizino" -> "therizinosaurus"
            "utahraptor", "raptor" -> "raptor"
            "parasaurolophus", "parasaur" -> "parasaur"
            "pachycephalosaurus", "pachy" -> "pachy"
            "compsognathus", "compy" -> "compy"
            "sarcosuchus", "sarco" -> "sarco"
            "triceratops", "trike" -> "triceratops"
            "brontosaurus", "bronto" -> "brontosaurus"
            "plesiosaurus", "plesiosaur" -> "plesiosaur"
            "titanosaurus", "titanosaur" -> "titanosaur"
            "quetzalcoatlus", "quetzal" -> "quetzal"
            "onychonycteris", "onyc" -> "onyc"
            "anglerfish", "angler" -> "angler"
            "arthropleura", "arthropluera" -> "arthropleura"
            "dilophosaurus", "dilophosaur", "dilo" -> "dilophosaur"
            "pulmonoscorpius", "scorpion" -> "pulmonoscorpius"
            "castoroidesgiantbeaver", "castoroides", "giantbeaver" -> "castoroides"
            "rockelementalgolem", "rockelemental", "rockgolem" -> "rockelemental"
            "firewyvern", "lightningwyvern", "poisonwyvern", "icewyvern", "wyvern" -> "wyvern"
            "reaperqueen", "reaperking", "reaper" -> "reaper"
            "woollymammoth", "mammoth" -> "mammoth"
            "woollyrhinoceros", "woollyrhino" -> "woollyrhino"
            "direwolf" -> "direwolf"
            "direbear" -> "direbear"
            "doedicurus", "doed" -> "doedicurus"
            "paraceratherium", "paracer" -> "paraceratherium"
            "carcharodontosaurus", "carcha", "carcharo" -> "carcharodontosaurus"
            "giganotosaurus", "giga" -> "giganotosaurus"
            "enigmasaurus", "enigmasaur" -> "enigmasaur"
            "haastseagle", "haasteagle" -> "haastseagle"
            else -> clean
        }
    }

    /**
     * Deduplicates a list of dinosaurs by canonical species key, keeping the most complete entry
     * (valid official dossiers, authentic Dododex metrics, and user favorites), and orders them
     * alphabetically from A to Z by default.
     */
    fun deduplicateCreatures(creatures: List<CreatureEntity>): List<CreatureEntity> {
        val bestByKey = LinkedHashMap<String, CreatureEntity>()
        for (creature in creatures) {
            val key = deduplicationKey(creature)
            val existing = bestByKey[key]
            if (existing == null) {
                bestByKey[key] = creature
            } else {
                val shouldReplace = when {
                    existing.isBlankDossier() && !creature.isBlankDossier() -> true
                    !existing.isBlankDossier() && creature.isBlankDossier() -> false
                    (existing.dossierUrl.isNullOrBlank() || existing.dossierUrl!!.contains("placeholder")) &&
                            (!creature.dossierUrl.isNullOrBlank() && !creature.dossierUrl!!.contains("placeholder")) -> true
                    existing.isModded && !creature.isModded -> true
                    creature.dododexTamingFood.isNotBlank() && existing.dododexTamingFood.isBlank() -> true
                    existing.isFavorite || !existing.localImageUri.isNullOrBlank() -> false
                    else -> false
                }
                if (shouldReplace) {
                    val merged = creature.copy(
                        isFavorite = existing.isFavorite || creature.isFavorite,
                        localImageUri = existing.localImageUri ?: creature.localImageUri
                    )
                    bestByKey[key] = merged
                } else if (creature.isFavorite || !creature.localImageUri.isNullOrBlank()) {
                    bestByKey[key] = existing.copy(
                        isFavorite = existing.isFavorite || creature.isFavorite,
                        localImageUri = existing.localImageUri ?: creature.localImageUri
                    )
                }
            }
        }
        return bestByKey.values
            .sortedBy { it.listDisplayName().lowercase().trim() }
            .mapIndexed { idx, creature -> creature.copy(pageNumber = idx + 1) }
    }
}

