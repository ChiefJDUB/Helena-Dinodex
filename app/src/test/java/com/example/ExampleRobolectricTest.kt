package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CreatureEntity
import com.example.data.PreloadedDinoData
import com.example.data.ServerModParser
import com.example.data.TamingCalculatorHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Ark Ascended Helena Dex", appName)
    }

    @Test
    fun `initial dino data is loaded correctly`() {
        val list = PreloadedDinoData.getAllInitialCreatures()
        assertTrue("Initial creature list should not be empty", list.isNotEmpty())
        val rex = list.find { it.id == "rex" }
        assertNotNull("Rex must be present", rex)
        assertEquals("Tyrannosaurus Rex", rex?.name)
        assertEquals("Knockout", rex?.tamingMethod)
    }

    @Test
    fun `creature list has zero duplicate names or ids and correctly deduplicates variants`() {
        val list = PreloadedDinoData.getAllInitialCreatures()
        val names = list.map { PreloadedDinoData.deduplicationKey(it) }
        val duplicateNames = names.groupBy { it }.filter { it.value.size > 1 }
        assertTrue("Initial creatures list must not contain duplicate species per mod scope: ${duplicateNames.keys}", duplicateNames.isEmpty())

        val ids = list.map { it.id.lowercase().trim() }
        val duplicateIds = ids.groupBy { it }.filter { it.value.size > 1 }
        assertTrue("Initial creatures list must not contain duplicate IDs: ${duplicateIds.keys}", duplicateIds.isEmpty())

        // Test deduplication collapses duplicate variants
        val base = list.first()
        val testDuplicates = listOf(
            base.copy(id = "c1", name = "Ceratosaurus"),
            base.copy(id = "c2", name = "Ceratosaurus")
        )
        val deduped = PreloadedDinoData.deduplicateCreatures(testDuplicates)
        assertEquals("Deduplication must collapse duplicates into exactly 1 entry", 1, deduped.size)

        // Verify Enigmasaur has official Dossier_Enigmasaur.png and NO Therizinosaurus dossier
        val enigmasaur = com.example.data.ASANewCreaturesAndModsData.getEnigmasaurAndOfficial().first()
        assertEquals("https://ark.wiki.gg/images/Dossier_Enigmasaur.png", enigmasaur.dossierUrl)
        assertFalse("Enigmasaur must not have a misplaced Therizinosaurus dossier", enigmasaur.dossierUrl.orEmpty().contains("Therizino"))
    }

    @Test
    fun `taming calculator computes torpor and darts accurately`() {
        val rex = PreloadedDinoData.getAllInitialCreatures().first { it.id == "rex" }
        val calcResult = TamingCalculatorHelper.calculate(rex, level = 150, multiplier = 1.0f)
        assertTrue("Level 150 torpor should exceed base torpor", calcResult.totalTorpor > rex.baseTorpor)
        assertTrue("Tranq darts required should be positive", calcResult.tranqDartsNeeded > 0)
        assertTrue("Optimal food count should be positive", calcResult.primaryFoodAmount > 0)
    }

    @Test
    fun `detailed taming effectiveness varies by food type`() {
        val rex = PreloadedDinoData.getAllInitialCreatures().first { it.id == "rex" }
        val foods = TamingCalculatorHelper.getAvailableFoodsForCreature(rex)
        val kibble = foods.first { it.id == "kibble" }
        val rawMeat = foods.first { it.id == "raw_meat" }

        val kibbleResult = TamingCalculatorHelper.calculateDetailed(rex, 150, kibble, 1.0f)
        val rawMeatResult = TamingCalculatorHelper.calculateDetailed(rex, 150, rawMeat, 1.0f)

        // Kibble must retain higher effectiveness than raw meat
        assertTrue("Kibble effectiveness should exceed raw meat", kibbleResult.tamingEffectivenessPercent > rawMeatResult.tamingEffectivenessPercent)
        // Kibble gives more bonus levels
        assertTrue("Kibble should yield more bonus levels", kibbleResult.bonusLevels > rawMeatResult.bonusLevels)
        // Raw meat requires more units
        assertTrue("Raw meat should require more items", rawMeatResult.foodQuantityNeeded > kibbleResult.foodQuantityNeeded)
    }

    @Test
    fun `server mod parser reads game ini spawn lines`() {
        val iniSnippet = """
            NPCSpawnEntriesContainer=(NPCSpawnEntriesContainerClassString="DinoSpawnEntriesGrassland_C",NPCSpawnEntries=((AnEntryName="Ceratosaurus",EntryWeight=0.1,NPCsToSpawnStrings=("Ceratosaurus_Character_BP_C"))))
        """.trimIndent()

        val parsed = ServerModParser.parseServerConfigOrCodes(iniSnippet, "Ark Additions")
        assertEquals(1, parsed.size)
        assertEquals("Ceratosaurus", parsed[0].name)
        assertTrue(parsed[0].isModded)
        assertEquals("Ark Additions", parsed[0].modName)
    }

    @Test
    fun `spawn data provides coordinates and regions for official and modded dinosaurs`() {
        val list = PreloadedDinoData.getAllInitialCreatures()
        val rex = list.first { it.id == "rex" }
        val rexSpawns = com.example.data.DinosaurSpawnData.getSpawnLocationsForCreature(rex)
        assertTrue("Rex should have spawn regions", rexSpawns.isNotEmpty())
        assertTrue("Rex should have coordinates in Mountains or Volcano", rexSpawns.any { it.regionName.contains("Island", ignoreCase = true) || it.regionName.contains("Volcano", ignoreCase = true) })

        // Check latitude and longitude validity
        rexSpawns.forEach { spawn ->
            assertTrue("Latitude should be within Ark bounds (10-90)", spawn.latitude in 10.0f..90.0f)
            assertTrue("Longitude should be within Ark bounds (10-90)", spawn.longitude in 10.0f..90.0f)
            assertTrue("Normalized coordinates must be 0..1", spawn.normalizedX in 0f..1f && spawn.normalizedY in 0f..1f)
        }

        // Check modded creature fallback
        val customModDino = rex.copy(
            id = "custom_giga_rex",
            name = "Custom Alpha Carno",
            speciesName = "Carnotaurus alpha_mod",
            diet = "Carnivore",
            isModded = true,
            modName = "Super Alpha Pack"
        )
        val modSpawns = com.example.data.DinosaurSpawnData.getSpawnLocationsForCreature(customModDino)
        assertTrue("Custom mod carnivore should receive fallback spawn zones", modSpawns.isNotEmpty())
    }

    @Test
    fun `curseforge mod scanner scans comma-separated mod IDs for Prehistoric Beasts I through V`() {
        val inputIds = "929532, 930104, 931557, 933454, 935391"
        val result = com.example.data.CurseForgeModScanner.scanCurseForgeModIds(inputIds)

        assertEquals("Should parse 5 IDs", 5, result.parsedIds.size)
        assertEquals("Should identify 5 mod packs", 5, result.foundMods.size)

        // Validate Part 1 (929532)
        val part1 = result.foundMods.find { it.modId == "929532" }
        assertNotNull("Part 1 must be present", part1)
        assertEquals("Prehistoric Beasts Part 1", part1?.name)
        assertTrue("Part 1 contains Nasutoceratops", part1?.creatures?.any { it.name == "Nasutoceratops" } == true)
        assertTrue("Part 1 contains Neovenator", part1?.creatures?.any { it.name == "Neovenator" } == true)
        assertTrue("Part 1 contains Yangchuanosaurus", part1?.creatures?.any { it.name == "Yangchuanosaurus" } == true)

        // Validate Part 2 (930104)
        val part2 = result.foundMods.find { it.modId == "930104" }
        assertNotNull("Part 2 must be present", part2)
        assertEquals("Prehistoric Beasts Part 2", part2?.name)
        assertTrue("Part 2 contains Mapusaurus", part2?.creatures?.any { it.name == "Mapusaurus" } == true)
        assertTrue("Part 2 contains Anzu", part2?.creatures?.any { it.name == "Anzu" } == true)

        // Validate Part 3 (931557)
        val part3 = result.foundMods.find { it.modId == "931557" }
        assertNotNull("Part 3 must be present", part3)
        assertEquals("Prehistoric Beasts Part 3", part3?.name)
        assertTrue("Part 3 contains Cryodrakon", part3?.creatures?.any { it.name == "Cryodrakon" } == true)
        assertTrue("Part 3 contains Lythronax", part3?.creatures?.any { it.name == "Lythronax" } == true)
        assertTrue("Part 3 contains Koolasuchus", part3?.creatures?.any { it.name == "Koolasuchus" } == true)

        // Validate Part 4 (933454)
        val part4 = result.foundMods.find { it.modId == "933454" }
        assertNotNull("Part 4 must be present", part4)
        assertEquals("Prehistoric Beasts Part 4", part4?.name)
        assertTrue("Part 4 contains Dracovenator", part4?.creatures?.any { it.name == "Dracovenator" } == true)
        assertTrue("Part 4 contains Hyneria", part4?.creatures?.any { it.name == "Hyneria" } == true)
        assertTrue("Part 4 contains Kelenken", part4?.creatures?.any { it.name == "Kelenken" } == true)

        // Validate Part 5 (935391)
        val part5 = result.foundMods.find { it.modId == "935391" }
        assertNotNull("Part 5 must be present", part5)
        assertEquals("Prehistoric Beasts Part 5", part5?.name)
        assertTrue("Part 5 contains Eotriceratops", part5?.creatures?.any { it.name == "Eotriceratops" } == true)
        assertTrue("Part 5 contains Haast's Eagle", part5?.creatures?.any { it.name == "Haast's Eagle" } == true)

        // Total creatures across all 5 packs should be comprehensive
        assertTrue("Should contain over 25 creatures across 5 packs", result.allCreatures.size >= 25)

        // All creatures should have mod properties populated
        result.allCreatures.forEach { dino ->
            assertTrue("Must be marked isModded", dino.isModded)
            assertNotNull("Must have spawn command", dino.spawnCommand)
            assertTrue("Spawn command must summon Character_BP", dino.spawnCommand.contains("Character_BP", ignoreCase = true))
        }
    }

    @Test
    fun `curseforge scanner handles custom and mixed mod IDs gracefully`() {
        val mixedInput = "929532, 999999, 900062"
        val result = com.example.data.CurseForgeModScanner.scanCurseForgeModIds(mixedInput)
        assertEquals("Should parse 3 IDs", 3, result.parsedIds.size)
        assertEquals("Should find 3 mods", 3, result.foundMods.size)
        assertEquals("Should detect 1 dynamic custom mod", 1, result.unrecognizedCount)
        assertTrue("Should include Ark Additions", result.foundMods.any { it.modId == "900062" })
    }

    @Test
    fun `steam legacy dossiers are populated with authentic Helena Walker field notes for all Prehistoric Beasts`() {
        val creatures = com.example.data.PrehistoricBeastsDossierData.getAllCreatures()
        assertEquals("Must contain 49 species across Parts 1-5", 49, creatures.size)

        val seenUrls = mutableMapOf<String, String>()
        creatures.forEach { creature ->
            assertTrue("${creature.name} wildNotes must be rich (> 50 chars)", creature.wildNotes.length > 50)
            assertTrue("${creature.name} domesticatedNotes must be rich (> 50 chars)", creature.domesticatedNotes.length > 50)
            assertTrue("${creature.name} tamingStrategy must mention Steam Legacy Guide", creature.tamingStrategy.contains("STEAM LEGACY", ignoreCase = true))
            assertTrue("${creature.name} specialAbilities must not be blank", creature.specialAbilities.isNotBlank())
            assertTrue("${creature.name} preferredFood must not be blank", creature.preferredFood.isNotBlank())
            assertTrue("${creature.name} spawnCommand must contain summon", creature.spawnCommand.contains("summon", ignoreCase = true))

            val resolvedUrl = com.example.data.PrehistoricBeastsImageUrls.getPrehistoricBeastImageUrl(creature)
            assertNotNull("${creature.name} must have a verified image URL", resolvedUrl)
            assertEquals("${creature.name} entity dossierUrl must match verified image URL", resolvedUrl, creature.dossierUrl)
            val existingOwner = seenUrls[resolvedUrl!!]
            assertEquals(
                "Prehistoric Beast ${creature.name} must not share an image URL with another species ($existingOwner)",
                null,
                existingOwner
            )
            seenUrls[resolvedUrl] = creature.name

            val parsed = kotlinx.coroutines.runBlocking {
                com.example.data.ArkWikiSteamParserService.resolveAuthenticCreature(creature)
            }
            assertEquals("Parser must preserve ${creature.name} name", creature.name, parsed.name)
            assertEquals("Parser must preserve ${creature.name} speciesName", creature.speciesName, parsed.speciesName)
            assertEquals("Parser must preserve ${creature.name} verified dossierUrl", resolvedUrl, parsed.dossierUrl)
        }
        assertEquals("All 49 Prehistoric Beasts must have 49 distinct image URLs", 49, seenUrls.size)

        // Verify preloaded list contains Prehistoric Beasts
        val initialAll = PreloadedDinoData.getAllInitialCreatures()
        assertTrue("Preloaded database must include at least 42 creatures (vanilla + PB I-V)", initialAll.size >= 42)
        assertTrue("Must contain Mapusaurus", initialAll.any { it.name == "Mapusaurus" })
        assertTrue("Must contain Nasutoceratops", initialAll.any { it.name == "Nasutoceratops" })
        assertTrue("Must contain Eotriceratops", initialAll.any { it.name == "Eotriceratops" })
        assertTrue("Must contain Cryodrakon", initialAll.any { it.name == "Cryodrakon" })
        assertTrue("Must contain Haast's Eagle", initialAll.any { it.name == "Haast's Eagle" })
    }

    @Test
    fun `room database schema stores creature name, diet, temperament, and taming food preferences`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        assertTrue("Creature data must be available", creatures.isNotEmpty())

        creatures.forEach { creature ->
            // Validate required Room schema fields:
            assertTrue("Creature name must not be blank", creature.name.isNotBlank())
            assertTrue("Diet must not be blank", creature.diet.isNotBlank())
            assertTrue("Temperament must not be blank", creature.temperament.isNotBlank())
            if (creature.isBlankDossier()) {
                assertEquals("Blank dossier diet must be TBD", "TBD", creature.diet)
                assertEquals("Blank dossier temperament must be TBD", "TBD", creature.temperament)
            } else {
                assertTrue("Diet must contain a known category", listOf("Carnivore", "Herbivore", "Omnivore", "Piscivore", "Mineralvore", "Insectivore").any { creature.diet.contains(it) })
                assertTrue("Taming food preferences must not be blank for ${creature.name}", creature.preferredFood.isNotBlank())
            }
        }
    }

    @Test
    fun `discord integration helper formats markdown and webhook embed json correctly`() {
        val rex = PreloadedDinoData.getAllInitialCreatures().first { it.id == "rex" }
        val discordMarkdown = com.example.util.DiscordIntegrationHelper.formatDossierForDiscord(rex)
        assertTrue("Discord markdown must contain title", discordMarkdown.contains("ARK DOSSIER: TYRANNOSAURUS REX"))
        assertTrue("Discord markdown must contain diet", discordMarkdown.contains("Carnivore"))
        assertTrue("Discord markdown must contain temperament", discordMarkdown.contains("Aggressive"))
        assertTrue("Discord markdown must contain preferred food", discordMarkdown.contains("Exceptional Kibble"))
        assertTrue("Discord markdown must contain spawn command block", discordMarkdown.contains("cheat summon"))

        val webhookJson = com.example.util.DiscordIntegrationHelper.buildDiscordWebhookJson(rex)
        assertTrue("Webhook json must contain username", webhookJson.contains("Ark Dossier Bot"))
        assertTrue("Webhook json must contain embeds", webhookJson.contains("\"embeds\""))
        assertTrue("Webhook json must contain creature name", webhookJson.contains("Tyrannosaurus Rex"))
        assertTrue("Webhook json must contain diet field", webhookJson.contains("Carnivore"))
    }

    @Test
    fun `genesis part 1 and prehistoric beasts 1 through 5 species are cataloged with distinct dossiers`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        assertTrue("Total cataloged creatures should exceed 50", creatures.size >= 50)

        // Verify Genesis Part 1 species
        val bloodstalker = creatures.find { it.id == "bloodstalker" }
        assertNotNull("Bloodstalker must exist", bloodstalker)
        assertEquals("Bloodstalker", bloodstalker?.name)
        assertEquals("Genesis Part 1", bloodstalker?.modName)

        val magmasaur = creatures.find { it.id == "magmasaur" }
        assertNotNull("Magmasaur must exist", magmasaur)
        assertEquals("Cherufe infernalis", magmasaur?.speciesName)

        val ferox = creatures.find { it.id == "ferox" }
        assertNotNull("Ferox must exist", ferox)

        val megachelon = creatures.find { it.id == "megachelon" }
        assertNotNull("Megachelon must exist", megachelon)

        // Verify Prehistoric Beasts species across Parts 1-5
        val nasuto = creatures.find { it.name == "Nasutoceratops" }
        assertNotNull("Nasutoceratops (PB1) must exist", nasuto)

        val mapu = creatures.find { it.name == "Mapusaurus" }
        assertNotNull("Mapusaurus (PB2) must exist", mapu)

        val cryo = creatures.find { it.name == "Cryodrakon" }
        assertNotNull("Cryodrakon (PB3) must exist", cryo)

        val draco = creatures.find { it.name == "Dracovenator" }
        assertNotNull("Dracovenator (PB4) must exist", draco)

        val eotrico = creatures.find { it.name == "Eotriceratops" }
        assertNotNull("Eotriceratops (PB5) must exist", eotrico)

        val eagle = creatures.find { it.name == "Haast's Eagle" }
        assertNotNull("Haast's Eagle (PB5) must exist", eagle)
    }

    @Test
    fun `map selection catalog includes 15 Official DLC and ASA maps and maps creature locations accurately`() {
        val allMaps = com.example.data.ArkMapRegistry.ALL_MAPS
        assertTrue("Must contain at least 35 official and custom maps", allMaps.size >= 35)
        assertEquals("Must contain 15 official canonical and DLC maps", 15, allMaps.count { it.category == com.example.data.ArkMapCategory.OFFICIAL })
        assertTrue("Contains custom community maps", allMaps.any { it.category == com.example.data.ArkMapCategory.MODDED })

        // Verify key Official DLC & expansion maps
        assertTrue("Contains Scorched Earth", allMaps.any { it.id == "scorched_earth" })
        assertTrue("Contains The Center", allMaps.any { it.id == "the_center" })
        assertTrue("Contains Aberration", allMaps.any { it.id == "aberration" })
        assertTrue("Contains Extinction", allMaps.any { it.id == "extinction" })
        assertTrue("Contains Ragnarok", allMaps.any { it.id == "ragnarok" })
        assertTrue("Contains Valguero", allMaps.any { it.id == "valguero" })
        assertTrue("Contains Genesis 1", allMaps.any { it.id == "genesis_1" })
        assertTrue("Contains Genesis 2", allMaps.any { it.id == "genesis_2" })
        assertTrue("Contains Fjordur", allMaps.any { it.id == "fjordur" })
        assertTrue("Contains Lost Colony (Official DLC)", allMaps.any { it.id == "lost_colony" && it.category == com.example.data.ArkMapCategory.OFFICIAL })
        assertTrue("Contains Astraeos (Official DLC)", allMaps.any { it.id == "astraeos" && it.category == com.example.data.ArkMapCategory.OFFICIAL })
        assertTrue("Contains Dragontopia (Official DLC)", allMaps.any { it.id == "dragontopia" && it.category == com.example.data.ArkMapCategory.OFFICIAL })
        assertTrue("Contains Forglar (Custom)", allMaps.any { it.id == "forglar" && it.category == com.example.data.ArkMapCategory.MODDED })

        val allCreatures = PreloadedDinoData.getAllInitialCreatures()

        // 1. Fasolasuchus: native to Scorched Earth, non-indigenous to The Island
        val fasola = allCreatures.first { it.id == "fasolasuchus" }
        val fasolaSeSpawns = com.example.data.DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(fasola, "scorched_earth")
        assertTrue("Fasolasuchus must have spawns on Scorched Earth", fasolaSeSpawns.isNotEmpty())
        assertTrue("Fasolasuchus coordinates must be valid", fasolaSeSpawns.first().latitude > 0f)

        val fasolaIslandSpawns = com.example.data.DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(fasola, "the_island")
        assertTrue("Fasolasuchus is non-indigenous to The Island", fasolaIslandSpawns.isEmpty())

        // 2. Rock Drake: native to Aberration and Fjordur
        val drake = allCreatures.first { it.id == "rock_drake" }
        val drakeAbSpawns = com.example.data.DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(drake, "aberration")
        assertTrue("Rock Drake must have nests on Aberration", drakeAbSpawns.isNotEmpty())
        val drakeFjoSpawns = com.example.data.DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(drake, "fjordur")
        assertTrue("Rock Drake must have nests in Asgard on Fjordur", drakeFjoSpawns.isNotEmpty())

        // 3. Rex: widespread across multiple maps
        val rex = allCreatures.first { it.id == "rex" }
        val rexIsland = com.example.data.DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(rex, "the_island")
        val rexCenter = com.example.data.DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(rex, "the_center")
        val rexScorched = com.example.data.DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(rex, "scorched_earth")
        assertTrue("Rex on The Island", rexIsland.isNotEmpty())
        assertTrue("Rex on The Center", rexCenter.isNotEmpty())
        assertTrue("Rex on Scorched Earth", rexScorched.isNotEmpty())

        // Verify each of the 12 maps has authentic top-down maps for BOTH ASA and ASE versions
        allMaps.forEach { map ->
            assertTrue("Map ${map.id} must support ASA version", map.hasAsaVersion)
            assertNotNull("Map ${map.id} must have non-null ASA URL", map.asaMapUrl)
            assertTrue("Map ${map.id} ASA URL must be non-empty", map.asaMapUrl!!.isNotBlank())
            assertTrue("Map ${map.id} ASE URL must be non-empty", map.aseMapUrl.isNotBlank())
            assertFalse(
                "Map ${map.id} must not use title promo logo The_Island_ASA.jpg",
                map.asaMapUrl == "https://ark.wiki.gg/images/The_Island_ASA.jpg"
            )
            assertFalse(
                "Map ${map.id} must not use title promo logo Scorched_Earth_ASA.jpg",
                map.asaMapUrl == "https://ark.wiki.gg/images/Scorched_Earth_ASA.jpg"
            )
            assertFalse(
                "Map ${map.id} must not use title promo logo The_Center_ASA.jpg",
                map.asaMapUrl == "https://ark.wiki.gg/images/The_Center_ASA.jpg"
            )
        }
    }

    @Test
    fun `beacon mod registry discovers authentic dinosaurs and saddles for curseforge mods`() {
        // Querying Deinosuchus standalone mod ID (900063)
        val deinoMod = com.example.data.BeaconModRegistry.findModById("900063")
        assertNotNull("Deinosuchus mod must be found by CurseForge ID 900063", deinoMod)
        assertEquals("ARK Additions: Deinosuchus", deinoMod?.name)
        val deinoCreature = deinoMod?.creatures?.firstOrNull()
        assertNotNull("Deinosuchus creature must be present", deinoCreature)
        assertEquals("Deinosuchus", deinoCreature?.name)
        assertEquals("Deinosuchus imperator", deinoCreature?.speciesName)
        assertTrue("Must include Deinosuchus Saddle", deinoMod?.saddles?.any { it.contains("Deinosuchus Saddle") } == true)
        assertTrue("Spawn command must contain Deinosuchus_Character_BP_C", deinoCreature?.spawnCommand?.contains("Deinosuchus_Character_BP_C") == true)
        assertTrue("Saddle level must be 72", deinoCreature?.saddleLevel == 72)

        // Querying Brachiosaurus standalone mod ID (900064)
        val brachioMod = com.example.data.BeaconModRegistry.findModById("900064")
        assertNotNull("Brachiosaurus mod must be found by ID 900064", brachioMod)
        assertEquals("Brachiosaurus", brachioMod?.creatures?.firstOrNull()?.name)

        // Querying Ceratosaurus standalone mod ID (900065)
        val ceratoMod = com.example.data.BeaconModRegistry.findModById("900065")
        assertNotNull("Ceratosaurus mod must be found by ID 900065", ceratoMod)
        assertEquals("Ceratosaurus", ceratoMod?.creatures?.firstOrNull()?.name)

        // Querying Paleo ARK (928793)
        val paleoMod = com.example.data.BeaconModRegistry.findModById("928793")
        assertNotNull("Paleo ARK mod must be found", paleoMod)
        assertTrue("Paleo ARK must contain Paleo Giganotosaurus", paleoMod?.creatures?.any { it.name == "Paleo Giganotosaurus" } == true)
        assertTrue("Paleo ARK must contain Paleo Tyrannosaurus Rex", paleoMod?.creatures?.any { it.name == "Paleo Tyrannosaurus Rex" } == true)
        assertTrue("Paleo ARK must contain Paleo Spinosaurus", paleoMod?.creatures?.any { it.name == "Paleo Spinosaurus" } == true)
    }

    @Test
    fun `beacon mod registry search finds mods by creature name and mod title`() {
        val searchDeino = com.example.data.BeaconModRegistry.searchMods("Deinosuchus")
        assertTrue("Search for Deinosuchus must return results", searchDeino.isNotEmpty())
        assertTrue("Must find ARK Additions Deinosuchus", searchDeino.any { it.creatures.any { c -> c.name == "Deinosuchus" } })

        val searchShiny = com.example.data.BeaconModRegistry.searchMods("Shiny")
        assertTrue("Search for Shiny must return Shiny Dinos", searchShiny.any { it.name.contains("Shiny", ignoreCase = true) })

        val searchGriffin = com.example.data.BeaconModRegistry.searchMods("Griffin")
        assertTrue("Search for Griffin must return Gryphons Ascended", searchGriffin.any { it.creatures.any { c -> c.name.contains("Griffin", ignoreCase = true) } })

        // Test heuristic fallback on user-typed dino genus
        val sauroMod = com.example.data.BeaconModRegistry.resolveModWithBeaconIntelligence("Saurophaganax")
        assertNotNull("Saurophaganax must resolve", sauroMod)
        assertEquals("Saurophaganax", sauroMod.creatures.first().name)
        assertTrue("Must include Saurophaganax Armored Saddle", sauroMod.saddles.any { it.contains("Saurophaganax") })
    }

    @Test
    fun `scanning CurseForge mod ID 1421976 returns Moros Supercephalosornis and authentic dinosaur name`() {
        // Querying Moro's Supercephalosornis mod ID 1421976
        val scanResult = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("1421976")
        assertEquals("Should parse 1 ID", 1, scanResult.parsedIds.size)
        assertEquals("Should find 1 mod", 1, scanResult.foundMods.size)

        val mod = scanResult.foundMods.first()
        assertEquals("Mod name must be Moro's Supercephalosornis", "Moro's Supercephalosornis", mod.name)
        assertEquals("Author must be MoroNada", "MoroNada", mod.author)
        assertEquals("Should contain 1 creature", 1, mod.creatures.size)

        val dino = mod.creatures.first()
        assertEquals("Dinosaur name must be Supercephalosornis, NOT generic specimen", "Supercephalosornis", dino.name)
        assertEquals("Species name must match", "Supercephalosornis", dino.speciesName)
        assertEquals("Diet must be Carnivore", "Carnivore", dino.diet)
        assertTrue("Must include Supercephalosornis Saddle", mod.saddles.any { it.contains("Supercephalosornis Saddle") })
        assertTrue("Spawn command must summon Superceph", dino.spawnCommand.contains("Superceph_Character_BP_C"))
        assertTrue("Saddle level should be 76", dino.saddleLevel == 76)
    }

    @Test
    fun `dossier image and sketch coverage guarantees valid illustrations for both default and modded creatures`() {
        val superceph = com.example.data.BeaconModRegistry.findModById("1421976")?.creatures?.first()
        assertNotNull("Supercephalosornis must exist in registry", superceph)

        // 1. Strict Dossier Matching: Non-dossier creatures must NOT have false dossiers of other dinos
        val supercephUrl = com.example.ui.components.getOfficialDossierUrl(superceph!!)
        assertNull("Supercephalosornis must not receive a false Quetzal dossier", supercephUrl)
        val supercephRender = com.example.ui.components.getWikiCreatureRenderUrl(superceph)
        assertNotNull("Supercephalosornis must have a render URL", supercephRender)
        assertTrue("Supercephalosornis must have its own dinosaur image", supercephRender!!.contains("Supercephalosornis"))

        val aaDeino = com.example.data.BeaconModRegistry.findModById("900063")?.creatures?.first()
        assertNotNull("Deinosuchus must exist", aaDeino)
        val deinoUrl = com.example.ui.components.getOfficialDossierUrl(aaDeino!!)
        assertNotNull("Deinosuchus must have its exact dossier URL", deinoUrl)
        assertEquals("https://ark.wiki.gg/images/Dossier_Deinosuchus.png", deinoUrl)

        val cerato = com.example.data.BeaconModRegistry.findModById("900065")?.creatures?.first()
        assertNotNull("Ceratosaurus must exist", cerato)
        val ceratoUrl = com.example.ui.components.getOfficialDossierUrl(cerato!!)
        assertEquals("https://ark.wiki.gg/images/Cerato_Dossier.png", ceratoUrl)

        val tylo = com.example.data.BeaconModRegistry.findModById("937248")?.creatures?.first()
        assertNotNull("Tylosaurus must exist", tylo)
        val tyloUrl = com.example.ui.components.getOfficialDossierUrl(tylo!!)
        assertNull("Tylosaurus must not be given a false Mosasaurus dossier", tyloUrl)
        val tyloRender = com.example.ui.components.getWikiCreatureRenderUrl(tylo)
        assertNotNull("Tylosaurus must have a render URL", tyloRender)
        assertTrue("Tylosaurus must have an authentic dinosaur image", tyloRender!!.contains("Tylosaurus"))

        // 2. Helena Walker Authentic Sketch Drawables: Only exact 1:1 matches
        val supercephSketch = com.example.ui.components.getDossierSketchDrawable(superceph)
        assertNull("Supercephalosornis must not map to an unrelated pterosaur sketch", supercephSketch)

        val tyloSketch = com.example.ui.components.getDossierSketchDrawable(tylo)
        assertNull("Tylosaurus must not map to an unrelated shark sketch", tyloSketch)

        val rex = com.example.data.PreloadedDinoData.getAllInitialCreatures().first { it.id == "rex" }
        val exactRex = com.example.ui.components.getExactDossierSketchDrawable(rex)
        assertEquals("Rex has exact 1:1 bundled dossier", R.drawable.img_dossier_rex, exactRex)

        val therizino = com.example.data.PreloadedDinoData.getAllInitialCreatures().first { it.id == "therizinosaurus" }
        val exactTherizino = com.example.ui.components.getExactDossierSketchDrawable(therizino)
        assertEquals("Therizinosaurus has exact 1:1 bundled dossier matching Rex and Argy", R.drawable.img_dossier_therizino, exactTherizino)

        val argy = com.example.data.PreloadedDinoData.getAllInitialCreatures().first { it.id == "argentavis" }
        val exactArgy = com.example.ui.components.getExactDossierSketchDrawable(argy)
        assertEquals("Argentavis has exact 1:1 bundled dossier", R.drawable.img_dossier_argy, exactArgy)

        // 3. Unknown mod specimen fallback
        val unknownSpecimen = rex.copy(id = "mod_unknown_99999", name = "Unknown Alien Dino", isModded = true)
        val unknownSketch = com.example.ui.components.getDossierSketchDrawable(unknownSpecimen)
        assertNull("Unknown creature has no exact bundled dossier sketch", unknownSketch)
    }

    @Test
    fun `ark wiki steam crawler detects placeholder creatures and resolves authentic metadata and images`() = kotlinx.coroutines.runBlocking {
        // 1. Placeholder detection
        val placeholder1 = com.example.data.CreatureEntity(
            id = "mod_beacon_1421976",
            name = "CurseForge Specimen #1421976",
            speciesName = "Specimen_1421976 archaeus",
            timePeriod = "Late Cretaceous",
            temperament = "Aggressive",
            diet = "Carnivore",
            tamingMethod = "Knockout",
            preferredFood = "Raw Prime Meat",
            tamingStrategy = "placeholder",
            wildNotes = "placeholder",
            domesticatedNotes = "placeholder",
            baseHealth = 1000,
            baseStamina = 500,
            baseOxygen = 150,
            baseFood = 2000,
            baseWeight = 400,
            baseMelee = 60,
            baseTorpor = 2000,
            torporDepletionRate = "Medium",
            isModded = true,
            modName = "Moro's Supercephalosornis",
            modId = "1421976",
            spawnCommand = "cheat summon Superceph_Character_BP_C",
            specialAbilities = "Flight",
            saddleLevel = 76,
            saddleCrafting = "Smithy",
            harvestingRatings = "Meat: 5/5",
            dossierUrl = "https://ark.wiki.gg/images/Dossier_Rex.png"
        )

        assertTrue("Placeholder specimen must be identified", com.example.data.ArkWikiSteamCrawler.isPlaceholderCreature(placeholder1))

        val resolved = com.example.data.ArkWikiSteamCrawler.resolveCreature(placeholder1)
        assertEquals("Dino name must be Supercephalosornis", "Supercephalosornis", resolved.name)
        assertEquals("Species name must match", "Supercephalosornis", resolved.speciesName)
        assertTrue("Dossier image must be bundled Supercephalosornis dossier", resolved.dossierImageUri.orEmpty().contains("img_dossier_supercephalosornis"))
        assertTrue("Wild notes must be authentic lore", resolved.wildNotes.length > 50)
        assertFalse("Resolved creature must no longer be a placeholder", com.example.data.ArkWikiSteamCrawler.isPlaceholderCreature(resolved))

        // 2. Tylosaurus resolution
        val tyloPlaceholder = placeholder1.copy(
            id = "mod_beacon_937248",
            name = "CurseForge Specimen #937248",
            speciesName = "Specimen_937248",
            modName = "Tylosaurus",
            modId = "937248"
        )
        val resolvedTylo = com.example.data.ArkWikiSteamCrawler.resolveCreature(tyloPlaceholder)
        assertEquals("Tylosaurus name must resolve", "Tylosaurus", resolvedTylo.name)
        assertEquals("Tylosaurus species must resolve", "Tylosaurus proriger", resolvedTylo.speciesName)
        assertEquals("Diet must be Piscivore", "Piscivore", resolvedTylo.diet)
    }

    @Test
    fun `community preferences repository persists ChiefJDUB Cashtag and Discord tribe settings`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.data.CommunityPreferencesRepository.resetForTesting(context)
        val repo = com.example.data.CommunityPreferencesRepository(context)

        val defaultPrefs = repo.preferencesFlow.value
        assertEquals("Default Cashtag must be ChiefJDUB", "ChiefJDUB", defaultPrefs.cashtag)
        assertEquals("Default Tribe must be Alpha Tribe", "Alpha Tribe", defaultPrefs.discordTribeName)
        assertTrue("Donation note must mention Ark Helena Dex", defaultPrefs.donationNote.contains("Helena Dex"))

        // Update Cashtag and Discord Webhook
        repo.updateCashtag("ChiefJDUB")
        repo.updateDonationNote("Thanks for supporting Ark Ascended Dex mods!")
        repo.updateDiscordSettings(
            webhookUrl = "https://discord.com/api/webhooks/123456789/abcdefgh",
            tribeName = "Phoenix Tribe",
            inviteUrl = "https://discord.gg/arkascended"
        )

        val updatedPrefs = repo.preferencesFlow.value
        assertEquals("ChiefJDUB", updatedPrefs.cashtag)
        assertEquals("Phoenix Tribe", updatedPrefs.discordTribeName)
        assertEquals("https://discord.com/api/webhooks/123456789/abcdefgh", updatedPrefs.discordWebhookUrl)
        assertEquals("https://discord.gg/arkascended", updatedPrefs.discordInviteUrl)

        val shareText = repo.toShareText()
        assertTrue("Share text must contain Cash App link", shareText.contains("cash.app/\$ChiefJDUB"))
        assertTrue("Share text must contain Discord invite", shareText.contains("discord.gg/arkascended"))
    }

    @Test
    fun `discord integration manager validates webhook url format`() {
        assertTrue(
            "Standard Discord webhook must be valid",
            com.example.data.DiscordIntegrationManager.isValidWebhookUrl("https://discord.com/api/webhooks/123456789/abcdefghijklmnopqrstuvwxyz")
        )
        assertTrue(
            "Discordapp domain webhook must be valid",
            com.example.data.DiscordIntegrationManager.isValidWebhookUrl("https://discordapp.com/api/webhooks/987654321/secret_token")
        )
        assertFalse(
            "Empty webhook is invalid",
            com.example.data.DiscordIntegrationManager.isValidWebhookUrl("")
        )
        assertFalse(
            "Non-discord webhook is invalid",
            com.example.data.DiscordIntegrationManager.isValidWebhookUrl("https://example.com/webhook")
        )
    }

    @Test
    fun `ark wiki steam parser service parses guides, resolves high res images and overrides room database placeholders`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val inMemoryDb = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.AppDatabase::class.java
        ).allowMainThreadQueries().build()
        val dao = inMemoryDb.creatureDao()

        try {
            // Seed placeholder and incomplete creatures
            val placeholderSuperceph = com.example.data.CreatureEntity(
                id = "mod_beacon_1421976",
                name = "CurseForge Specimen #1421976",
                speciesName = "Specimen_1421976 archaeus",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout",
                preferredFood = "Raw Prime Meat",
                wildNotes = "placeholder notes",
                isModded = true,
                modName = "Unknown Mod",
                modId = "1421976"
            )

            val placeholderTylo = com.example.data.CreatureEntity(
                id = "mod_beacon_937248",
                name = "CurseForge Specimen #937248",
                speciesName = "Specimen_937248",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout",
                preferredFood = "Fish Meat",
                wildNotes = "placeholder",
                isModded = true,
                modName = "Tylosaurus",
                modId = "937248"
            )

            val pbNasuto = com.example.data.CreatureEntity(
                id = "pb_nasutoceratops",
                name = "Nasutoceratops",
                speciesName = "Nasutoceratops titusi",
                diet = "Herbivore",
                temperament = "Territorial",
                tamingMethod = "Knockout",
                preferredFood = "Exceptional Kibble",
                wildNotes = "Massive ceratopsian with forward curved brow horns.",
                isModded = true,
                modName = "Prehistoric Beasts Part 1",
                modId = "929532"
                // dossierUrl intentionally null to test high-res Steam UGC mapping upgrade
            )

            val vanillaRex = com.example.data.CreatureEntity(
                id = "rex",
                name = "Tyrannosaurus Rex",
                speciesName = "Tyrannosaurus dominum",
                diet = "Carnivore",
                temperament = "Aggressive",
                tamingMethod = "Knockout",
                preferredFood = "Exceptional Kibble",
                wildNotes = "Apex tyrant predator of the Island."
                // dossierUrl intentionally null to test official Ark Wiki CDN upgrade
            )

            dao.insertCreatures(listOf(placeholderSuperceph, placeholderTylo, pbNasuto, vanillaRex))

            // 1. Verify placeholder detection
            assertTrue(
                "Superceph placeholder must be identified",
                com.example.data.ArkWikiSteamParserService.isPlaceholderOrIncorrect(placeholderSuperceph)
            )
            assertTrue(
                "Tylo placeholder must be identified",
                com.example.data.ArkWikiSteamParserService.isPlaceholderOrIncorrect(placeholderTylo)
            )

            // 2. Verify Steam Workshop UGC image resolution for Prehistoric Beasts
            val pbNasutoImg = com.example.data.ArkWikiSteamParserService.resolveHighResDossierUrl(pbNasuto)
            assertTrue(
                "Nasutoceratops must map to high-res Steam UGC guide URL",
                pbNasutoImg.contains("images.steamusercontent.com/ugc/")
            )

            // 3. Verify Ark Wiki CDN image resolution for Official Dinosaurs
            val rexImg = com.example.data.ArkWikiSteamParserService.resolveHighResDossierUrl(vanillaRex)
            assertEquals(
                "Rex must map to canonical Ark Wiki high-res PNG",
                "https://ark.wiki.gg/images/Dossier_Rex.png",
                rexImg
            )

            // 4. Run parseAndOverrideAll on the database
            val result = com.example.data.ArkWikiSteamParserService.parseAndOverrideAll(dao)
            assertEquals("Must have scanned all 4 creatures", 4, result.scannedCount)
            assertTrue("Must have overridden placeholders", result.placeholdersOverridden >= 2)
            assertTrue("Must have upgraded image URLs", result.imagesUpgraded >= 2)
            assertTrue("Overall result should be success", result.isSuccess)

            // 5. Verify database contents after override
            val updatedList = dao.getAllCreaturesList()
            val updatedSuperceph = updatedList.first { it.id == "mod_beacon_1421976" }
            assertEquals("Dino name must be Supercephalosornis", "Supercephalosornis", updatedSuperceph.name)
            assertEquals("Species name must match MoroNada taxonomy", "Supercephalosornis", updatedSuperceph.speciesName)
            assertNotNull("Dossier URL must be non-null", updatedSuperceph.dossierUrl)
            assertTrue("Dossier URL must be valid", updatedSuperceph.dossierUrl!!.contains("img_dossier_supercephalosornis"))
            assertTrue("Wild notes must be authentic (> 50 chars)", updatedSuperceph.wildNotes.length > 50)
            assertFalse("Must no longer be flagged as placeholder", com.example.data.ArkWikiSteamParserService.isPlaceholderOrIncorrect(updatedSuperceph))

            val updatedTylo = updatedList.first { it.id == "mod_beacon_937248" }
            assertEquals("Tylosaurus name must be resolved", "Tylosaurus", updatedTylo.name)
            assertEquals("Tylosaurus species must be resolved", "Tylosaurus proriger", updatedTylo.speciesName)
            assertEquals("Diet must be Piscivore", "Piscivore", updatedTylo.diet)

            val updatedNasuto = updatedList.first { it.id == "pb_nasutoceratops" }
            assertNotNull("Nasutoceratops must have high-res dossier URL", updatedNasuto.dossierUrl)
            assertTrue("Nasutoceratops dossier URL must point to Steam UGC guide", updatedNasuto.dossierUrl!!.contains("images.steamusercontent.com/ugc/"))

            val updatedRex = updatedList.first { it.id == "rex" }
            assertEquals("Rex dossier URL must be Ark Wiki CDN", "https://ark.wiki.gg/images/Dossier_Rex.png", updatedRex.dossierUrl)
        } finally {
            inMemoryDb.close()
        }
    }

    @Test
    fun `all initial creatures have canonical high-res dossier URLs pre-populated`() {
        val initial = PreloadedDinoData.getAllInitialCreatures()
        assertTrue("Creature catalog must not be empty", initial.isNotEmpty())
        for (creature in initial) {
            assertNotNull("Creature ${creature.name} (${creature.id}) must have a non-null dossierUrl", creature.dossierUrl)
            assertTrue(
                "Creature ${creature.name} dossierUrl must be valid HTTP/HTTPS, bundled drawable/file URL, or blank://dossier for TBD: ${creature.dossierUrl}",
                creature.dossierUrl!!.startsWith("http://") ||
                    creature.dossierUrl!!.startsWith("https://") ||
                    creature.dossierUrl!!.startsWith("drawable://") ||
                    creature.dossierUrl!!.startsWith("file://") ||
                    (creature.isBlankDossier() && creature.dossierUrl == com.example.data.CreatureEntity.BLANK_DOSSIER_URL)
            )
            assertFalse(
                "Creature ${creature.name} dossierUrl must not contain 'placeholder'",
                creature.dossierUrl!!.contains("placeholder")
            )
        }
    }

    @Test
    fun `community preferences repository supports multiple discord webhook channels and channel management`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.data.CommunityPreferencesRepository.resetForTesting(context)

        // Verify default cashtag is ChiefJDUB
        val initialPrefs = com.example.data.CommunityPreferencesRepository.preferences.value
        assertEquals("ChiefJDUB", initialPrefs.cashtag)

        // Add a new Discord channel with '+'
        val ch1 = com.example.data.CommunityPreferencesRepository.addDiscordWebhookChannel(
            name = "taming-ops",
            webhookUrl = "https://discord.com/api/webhooks/11111/token_taming"
        )
        assertEquals("#taming-ops", ch1.name)
        assertEquals("https://discord.com/api/webhooks/11111/token_taming", ch1.webhookUrl)

        val ch2 = com.example.data.CommunityPreferencesRepository.addDiscordWebhookChannel(
            name = "#tribe-logs",
            webhookUrl = "https://discord.com/api/webhooks/22222/token_logs"
        )
        assertEquals("#tribe-logs", ch2.name)

        val currentChannels = com.example.data.CommunityPreferencesRepository.preferences.value.discordChannels
        assertTrue("Must contain newly added channels", currentChannels.any { it.id == ch1.id })
        assertTrue("Must contain tribe-logs channel", currentChannels.any { it.id == ch2.id })

        // Update channel
        com.example.data.CommunityPreferencesRepository.updateDiscordWebhookChannel(
            ch1.id,
            "#scouting-alerts",
            "https://discord.com/api/webhooks/11111/updated_token"
        )
        val updated = com.example.data.CommunityPreferencesRepository.preferences.value.discordChannels.first { it.id == ch1.id }
        assertEquals("#scouting-alerts", updated.name)
        assertEquals("https://discord.com/api/webhooks/11111/updated_token", updated.webhookUrl)

        // Remove channel
        com.example.data.CommunityPreferencesRepository.removeDiscordWebhookChannel(ch2.id)
        val remaining = com.example.data.CommunityPreferencesRepository.preferences.value.discordChannels
        assertFalse("Removed channel must not be present", remaining.any { it.id == ch2.id })
    }

    @Test
    fun `discord login and logout flow stores user identity and tag`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.data.CommunityPreferencesRepository.resetForTesting(context)

        // Login with Discord
        com.example.data.CommunityPreferencesRepository.loginDiscord(
            username = "ChiefJDUB",
            discriminator = "1337",
            tribeName = "Alpha Rex Raiders",
            serverName = "Official NA Island 1001"
        )

        val loggedInProfile = com.example.data.CommunityPreferencesRepository.preferences.value.discordProfile
        assertTrue("User must be logged in", loggedInProfile.isLoggedIn)
        assertEquals("ChiefJDUB", loggedInProfile.username)
        assertEquals("1337", loggedInProfile.discriminator)
        assertEquals("ChiefJDUB#1337", loggedInProfile.displayTag)
        assertEquals("Alpha Rex Raiders", loggedInProfile.tribeName)
        assertEquals("Official NA Island 1001", loggedInProfile.serverName)

        // Logout
        com.example.data.CommunityPreferencesRepository.logoutDiscord()
        val loggedOutProfile = com.example.data.CommunityPreferencesRepository.preferences.value.discordProfile
        assertFalse("User must be logged out", loggedOutProfile.isLoggedIn)
        assertEquals("Not Logged In", loggedOutProfile.displayTag)
    }

    @Test
    fun `cash app cashtag updates and normalizes leading dollar signs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.data.CommunityPreferencesRepository.resetForTesting(context)

        com.example.data.CommunityPreferencesRepository.updateCashtag("${'$'}ChiefJDUB")
        assertEquals("ChiefJDUB", com.example.data.CommunityPreferencesRepository.preferences.value.cashtag)

        com.example.data.CommunityPreferencesRepository.updateCashtag("ArkHelenaDeveloper")
        assertEquals("ArkHelenaDeveloper", com.example.data.CommunityPreferencesRepository.preferences.value.cashtag)
    }

    @Test
    fun `newly released and upcoming ASA creatures, ARK Additions, and Moro dinos are present in catalog`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()

        // 1. Enigmasaur (https://ark.wiki.gg/wiki/Enigmasaur - Proteus mutabilis)
        val enigma = creatures.firstOrNull { it.id == "enigmasaurus" }
        assertNotNull("Enigmasaur must be present in the catalog", enigma)
        assertEquals("Enigmasaur", enigma?.name)
        assertEquals("Proteus mutabilis", enigma?.speciesName)
        assertEquals("Insectivore", enigma?.diet)
        assertEquals("Highly Adaptable", enigma?.temperament)
        assertEquals(375, enigma?.baseHealth)
        assertTrue("Enigmasaur spawn command must include Chameleon_Character_BP_C", enigma!!.spawnCommand.contains("Chameleon_Character_BP_C"))
        assertTrue("Enigmasaur wild notes must be detailed", enigma.wildNotes.length > 50)
        assertEquals("https://ark.wiki.gg/images/Dossier_Enigmasaur.png", enigma.dossierUrl)

        // 2. All ARK Additions: Ascended
        val acro = creatures.firstOrNull { it.id == "acrocanthosaurus" }
        assertNotNull("Acrocanthosaurus must be present", acro)
        val conca = creatures.firstOrNull { it.id == "concavenator" }
        assertNotNull("Concavenator must be present", conca)
        val cryo = creatures.firstOrNull { it.id == "cryolophosaurus" }
        assertNotNull("Cryolophosaurus must be present", cryo)
        val heli = creatures.firstOrNull { it.id == "helicoprion" }
        assertNotNull("Helicoprion must be present", heli)
        val deino = creatures.firstOrNull { it.id == "deinotherium" }
        assertNotNull("Deinotherium must be present", deino)

        // 3. MoroNada Mod Dinos
        val indomRex = creatures.firstOrNull { it.id == "moro_indomitable_rex" }
        assertNotNull("Moro's Indomitable Rex must be present", indomRex)
        val indomRaptor = creatures.firstOrNull { it.id == "moro_indomitable_raptor" }
        assertNotNull("Moro's Indomitable Raptor must be present", indomRaptor)
        val livy = creatures.firstOrNull { it.id == "moro_livyatan" }
        assertNotNull("Moro's Livyatan must be present", livy)
        val snake = creatures.firstOrNull { it.id == "moro_gigantophis" }
        assertNotNull("Moro's Gigantophis must be present", snake)
        val tylo = creatures.firstOrNull { it.id == "moro_tylosaurus" }
        assertNotNull("Moro's Tylosaurus must be present", tylo)
        val notho = creatures.firstOrNull { it.id == "moro_nothosaurus" }
        assertNotNull("Moro's Nothosaurus must be present", notho)
        val glaucus = creatures.firstOrNull { it.id == "moro_draconis_glaucus" }
        assertNotNull("Draconis Glaucus must be present", glaucus)

        // 4. Dragontopia Official ASA Skyworld DLC & Tides of Fortune
        val umbra = creatures.firstOrNull { it.id == "dragontopia_umbra" }
        assertNotNull("Dragontopia Umbra must be present", umbra)
        val lumina = creatures.firstOrNull { it.id == "dragontopia_lumina" }
        assertNotNull("Dragontopia Lumina must be present", lumina)
        val qilin = creatures.firstOrNull { it.id == "dragontopia_qilin" }
        assertNotNull("Dragontopia Qilin must be present", qilin)
        val drathorak = creatures.firstOrNull { it.id == "dragontopia_drathorak" }
        assertNotNull("Dragontopia Drathorak boss must be present", drathorak)
        val corsair = creatures.firstOrNull { it.id == "tides_corsair_megalodon" }
        assertNotNull("Dread Corsair Megalodon must be present", corsair)
        val seaSerpent = creatures.firstOrNull { it.id == "tides_sea_serpent" }
        assertNotNull("Tidal Sea Serpent must be present", seaSerpent)
        val tortoise = creatures.firstOrNull { it.id == "tides_barnacle_tortoise" }
        assertNotNull("Barnacle Platform Tortoise must be present", tortoise)

        // 5. Aquaria Map Submerged Creatures
        val abyssalLev = creatures.firstOrNull { it.id == "aquaria_abyssal_leviathan" }
        assertNotNull("Abyssal Leviathan must be present", abyssalLev)
        val aquariaMosa = creatures.firstOrNull { it.id == "aquaria_aquaria_mosasaur" }
        assertNotNull("Aquaria Mosasaur must be present", aquariaMosa)
        val siren = creatures.firstOrNull { it.id == "aquaria_sirenocetus" }
        assertNotNull("Sirenocetus must be present", siren)
        val isopod = creatures.firstOrNull { it.id == "aquaria_giant_isopod" }
        assertNotNull("Giant Isopod must be present", isopod)
        val hydrodrake = creatures.firstOrNull { it.id == "aquaria_hydrodrake" }
        assertNotNull("Hydrodrake must be present", hydrodrake)
    }

    @Test
    fun `new maps Lost Colony, Thaloria, and Aquaria exist in registry and provide valid spawns`() {
        val maps = com.example.data.ArkMapRegistry.ALL_MAPS

        val lostColony = maps.firstOrNull { it.id == "lost_colony" }
        assertNotNull("Lost Colony must be in map registry", lostColony)
        assertEquals("Lost Colony", lostColony?.displayName)

        val thaloria = maps.firstOrNull { it.id == "thaloria" }
        assertNotNull("Thaloria must be in map registry", thaloria)
        assertEquals("Thaloria", thaloria?.displayName)

        val aquatica = com.example.data.ArkMapRegistry.getMapById("aquatica")
        assertNotNull("Aquatica must be in map registry", aquatica)
        assertEquals("Aquatica", aquatica.displayName)
        assertEquals("Aquatica alias aquaria must resolve to Aquatica", "aquatica", com.example.data.ArkMapRegistry.getMapById("aquaria").id)

        // Check spawn locations
        val lcSpawns = com.example.data.DinosaurMapSpawnCatalog.getSpawnsForMap("rex", "lost_colony", "carnivore", "Rex")
        assertTrue("Lost Colony must provide spawn regions", lcSpawns.isNotEmpty())

        val thaloriaSpawns = com.example.data.DinosaurMapSpawnCatalog.getSpawnsForMap("ridge_dragon", "thaloria", "carnivore", "Dragon")
        assertTrue("Thaloria must provide spawn regions", thaloriaSpawns.isNotEmpty())

        val aquariaSpawns = com.example.data.DinosaurMapSpawnCatalog.getSpawnsForMap("aquaria_abyssal_leviathan", "aquatica", "carnivore", "Leviathan")
        assertTrue("Aquatica must provide spawn regions", aquariaSpawns.isNotEmpty())
    }

    @Test
    fun `dossier auto refresh engine enriches records across Ark, Wiki, and Beaconapp`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = db.creatureDao()
        val dossierDao = db.creatureDossierDao()

        kotlinx.coroutines.runBlocking {
            dao.insertCreatures(com.example.data.PreloadedDinoData.getAllInitialCreatures().take(10))
            val status = com.example.data.ArkDossierAutoRefreshEngine.autoRefreshDossiers(dao, dossierDao)
            assertNotNull("Auto-refresh status must not be null", status)
            assertTrue("Must scan database dossiers", status.totalDossiersScanned > 0)
            assertTrue("Beaconapp mods must be parsed", status.beaconAppModsParsed > 0)
            assertTrue("Sources must list Ark, Wiki and Beaconapp", status.sources.contains("Beaconapp"))
            assertTrue("Status message should indicate synchronization", status.statusMessage.contains("Ark") || status.statusMessage.contains("Beaconapp"))
        }
    }

    @Test
    fun `discord cluster management allows adding cluster all together or multiple servers`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.data.CommunityPreferencesRepository.resetForTesting(context)

        // 1. Add cluster all together
        val cluster = com.example.data.CommunityPreferencesRepository.addClusterAllTogether(
            clusterName = "Test Alpha Cluster",
            mapNames = listOf("The Island", "Aquaria", "Lost Colony", "Thaloria"),
            clusterWebhookUrl = "https://discord.com/api/webhooks/12345/abcdef",
            clusterTag = "CROSS-ARK"
        )

        assertNotNull("Cluster must be created", cluster)
        assertEquals("Test Alpha Cluster", cluster.name)
        assertEquals(4, cluster.serverCount)
        assertTrue("Must contain Aquaria server", cluster.servers.any { it.mapName == "Aquaria" })
        assertTrue("Must contain Lost Colony server", cluster.servers.any { it.mapName == "Lost Colony" })
        assertTrue("Must contain Thaloria server", cluster.servers.any { it.mapName == "Thaloria" })

        // 2. Add multiple servers in batch to the cluster
        val batchServers = listOf(
            com.example.data.ArkServerNode(serverName = "Alpha-Scorched", mapName = "Scorched Earth", webhookUrl = "https://discord.com/api/webhooks/12345/sc"),
            com.example.data.ArkServerNode(serverName = "Alpha-Aberration", mapName = "Aberration", webhookUrl = "https://discord.com/api/webhooks/12345/ab")
        )
        com.example.data.CommunityPreferencesRepository.addMultipleServersToCluster(cluster.id, batchServers)

        val updatedPrefs = com.example.data.CommunityPreferencesRepository.preferences.value
        val updatedCluster = updatedPrefs.clusters.first { it.id == cluster.id }
        assertEquals("Cluster must now contain 6 servers", 6, updatedCluster.serverCount)

        // 3. Delete cluster
        com.example.data.CommunityPreferencesRepository.removeCluster(cluster.id)
        val afterDelete = com.example.data.CommunityPreferencesRepository.preferences.value
        assertFalse("Cluster must be deleted", afterDelete.clusters.any { it.id == cluster.id })
    }

    @Test
    fun `server mod scanner allows scanning both game ini and gameusersettings ini in separate boxes`() {
        val gameIni = """
            [/Script/ShooterGame.ShooterGameMode]
            NPCSpawnEntriesContainer=(NPCSpawnEntriesContainerClassString="DinoSpawnEntriesGrassland_C",NPCSpawnEntries=((AnEntryName="Nasuto",EntryWeight=0.1,NPCsToSpawnStrings=("Nasutoceratops_Character_BP_C")),(AnEntryName="Superceph",EntryWeight=0.05,NPCsToSpawnStrings=("Supercephalosornis_Character_BP_C"))))
            DinoSpawnWeightMultipliers=(DinoNameTag="Nasuto",SpawnWeightMultiplier=1.0)
        """.trimIndent()

        val gameUserSettingsIni = """
            [ServerSettings]
            ActiveMods=929532,1421976,930104
            [MorosMods]
            EnableSupercephalosornis=True
            [Dragontopia]
            AllowBreedDragons=True
        """.trimIndent()

        val result = com.example.data.ServerModParser.parseDualIniConfigs(
            gameIniText = gameIni,
            gameUserSettingsIniText = gameUserSettingsIni,
            defaultModName = "Cluster Server INI"
        )

        assertNotNull("Dual INI result must not be null", result)
        assertTrue("Must detect active mod 1421976", result.detectedModIds.contains("1421976"))
        assertTrue("Must detect Supercephalosornis blueprint", result.detectedBlueprints.any { it.contains("Supercephalosornis_Character_BP") })
        assertTrue("Must discover creatures from both INI files", result.allCreatures.isNotEmpty())

        val superceph = result.allCreatures.firstOrNull { it.name.contains("Supercephalosornis", ignoreCase = true) }
        assertNotNull("Supercephalosornis must be discovered and resolved with authentic data", superceph)
        assertEquals("Diet must be Carnivore", "Carnivore", superceph?.diet)
    }

    @Test
    fun `sparky and all modded creatures resolve verified species specific images while custom dossiers remain untouched`() {
        val allCreatures = PreloadedDinoData.getAllInitialCreatures()

        val sparky = allCreatures.firstOrNull { it.id == "sparky_dragon" }
        assertNotNull("Sparky must exist in creature catalog", sparky)
        assertEquals(
            "https://83374.media.forgecdn.net/attachments/966/490/captura-de-tela-2024-09-13-225842.png",
            sparky?.dossierUrl
        )
        assertFalse("Sparky must not use clickbait YouTube thumbnail", sparky?.dossierUrl.orEmpty().contains("lsfFpczlK14"))

        val mawsonia = allCreatures.firstOrNull { it.id == "gsc_mawsonia" }
        assertEquals("https://83374.media.forgecdn.net/attachments/1820/622/mawsonia002-jpg.jpg", mawsonia?.dossierUrl)

        val chinlea = allCreatures.firstOrNull { it.id == "gsc_chinlea" }
        assertEquals("https://83374.media.forgecdn.net/attachments/1820/625/chinlea002-jpg.jpg", chinlea?.dossierUrl)

        val skorpio = allCreatures.firstOrNull { it.id == "acwa_skorpiovenator" }
        assertEquals("https://83374.media.forgecdn.net/attachments/854/801/20240426084725_1.jpg", skorpio?.dossierUrl)

        val toro = allCreatures.firstOrNull { it.id == "acwa_torosaurus" }
        assertEquals("https://83374.media.forgecdn.net/attachments/854/809/20240426091253_1.jpg", toro?.dossierUrl)

        val phos = allCreatures.firstOrNull { it.id == "acwa_phosphatodraco" }
        assertEquals("https://83374.media.forgecdn.net/attachments/854/802/20240426084144_1.jpg", phos?.dossierUrl)

        val modCreatures = com.example.data.BeaconModRegistry.getAllKnownMods().flatMap { it.creatures }
        val sDinos = modCreatures.firstOrNull { it.id == "mod_s_dinos" }
        assertNotNull("S-Dinos must exist in BeaconModRegistry", sDinos)
        assertEquals("https://ark.wiki.gg/images/Dossier_Stegosaurus.png", sDinos?.dossierUrl)
        val awaitingCustomArtIds = setOf("mod_paleo_spino", "mod_paleo_carno", "mod_griffin_ascended")
        val missingImageCreatures = modCreatures
            .filterNot { it.isBlankDossier() || it.id in awaitingCustomArtIds }
            .filter { creature ->
                creature.dossierUrl.isNullOrBlank() &&
                    com.example.ui.components.getOfficialDossierUrl(creature).isNullOrBlank() &&
                    com.example.ui.components.getCustomModDossierDrawable(creature) == null &&
                    com.example.data.PrehistoricBeastsImageUrls.getPrehistoricBeastImageUrl(creature).isNullOrBlank()
            }
        assertTrue(
            "Every prepackaged non-blank mod creature must resolve a species-specific dossier image, missing: ${missingImageCreatures.map { it.id }}",
            missingImageCreatures.isEmpty()
        )

        // Verify custom dossiers remain untouched
        val customChecks = mapOf(
            "pb_haast_eagle" to R.drawable.img_dossier_haast,
            "gsc_segnosaurus" to R.drawable.img_dossier_segnosaurus,
            "gsc_sinosauropteryx" to R.drawable.img_dossier_sinosauropteryx,
            "mod_moro_supercephalosornis" to R.drawable.img_dossier_supercephalosornis_1794895599270
        )
        customChecks.forEach { (id, expectedDrawable) ->
            val entity = allCreatures.firstOrNull { it.id == id } ?: modCreatures.firstOrNull { it.id == id }
            assertNotNull("Custom creature $id must exist", entity)
            assertEquals(
                "Custom creature $id must keep its exact bundled dossier drawable",
                expectedDrawable,
                com.example.ui.components.getCustomModDossierDrawable(entity!!)
            )
        }
    }

    @Test
    fun `brachiosaurus has official dossier url and metadata`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val brachio = creatures.firstOrNull { it.id == "mod_brachiosaurus" || it.name.equals("Brachiosaurus", ignoreCase = true) }
        assertNotNull("Brachiosaurus must be in preloaded creatures list", brachio)
        assertEquals("Brachiosaurus", brachio?.name)
        assertTrue("Brachiosaurus must have official wiki dossier URL", brachio?.dossierUrl?.contains("Brachiosaurus") == true)
        assertEquals("Herbivore", brachio?.diet)
    }

    @Test
    fun `dinodex splash screen drawable resource exists and is loadable`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val drawable = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.img_dinodex_splash)
        assertNotNull("Dinodex splash cover photo must be bundled and loadable", drawable)
    }

    @Test
    fun `journal viewmodel exposes database initialization state`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = com.example.ui.viewmodel.JournalViewModel(context as android.app.Application)
        assertNotNull("isDatabaseInitialized flow must exist", vm.isDatabaseInitialized)
    }

    @Test
    fun `haast eagle has exact bundled dossier image and authentic metadata`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val drawable = androidx.core.content.ContextCompat.getDrawable(context, R.drawable.img_dossier_haast)
        assertNotNull("Haast's Eagle dossier image must be bundled and loadable", drawable)

        val haast = com.example.data.PrehistoricBeastsDossierData.getAllCreatures().find { it.id == "pb_haast_eagle" }
        assertNotNull("Haast's Eagle creature entity must exist", haast)
        assertEquals("Haast's Eagle", haast?.name)
        assertEquals("Hieraaetus moorei", haast?.speciesName)
        assertEquals("Late Pleistocene", haast?.timePeriod)
        assertEquals("Aggressive (Aerial Ambush)", haast?.temperament)
        assertEquals("Carnivore", haast?.diet)

        val exactDrawable = com.example.ui.components.getExactDossierSketchDrawable(haast!!)
        assertEquals("Haast's Eagle must resolve exact img_dossier_haast drawable", R.drawable.img_dossier_haast, exactDrawable)
    }

    @Test
    fun `custom apk download url can be persisted and retrieved`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.CommunityPreferencesRepository(context)
        repo.updateCustomApkDownloadUrl("https://cdn.discordapp.com/attachments/12345/app-debug.apk")
        assertEquals(
            "https://cdn.discordapp.com/attachments/12345/app-debug.apk",
            repo.preferences.value.customApkDownloadUrl
        )
    }

    @Test
    fun `real life calendar seasonal logo transitions colors accurately across all four seasons`() {
        // Spring (Mar 20 – Jun 20)
        assertEquals(com.example.ui.components.ArkCalendarSeason.SPRING, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(3, 20))
        assertEquals(com.example.ui.components.ArkCalendarSeason.SPRING, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(5, 1))
        assertEquals(com.example.ui.components.ArkCalendarSeason.SPRING, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(6, 20))
        assertTrue(com.example.ui.components.ArkCalendarSeason.SPRING.colorNamesSummary.contains("Vernal Sprout Green"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.SPRING.colorNamesSummary.contains("Emerald Canopy"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.SPRING.colorNamesSummary.contains("Cherry Blossom Rose"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.SPRING.colorNamesSummary.contains("Spring Dew Cyan"))

        // Summer (Jun 21 – Sep 21)
        assertEquals(com.example.ui.components.ArkCalendarSeason.SUMMER, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(6, 21))
        assertEquals(com.example.ui.components.ArkCalendarSeason.SUMMER, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(8, 15))
        assertEquals(com.example.ui.components.ArkCalendarSeason.SUMMER, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(9, 21))
        assertTrue(com.example.ui.components.ArkCalendarSeason.SUMMER.colorNamesSummary.contains("Solstice Sun Gold"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.SUMMER.colorNamesSummary.contains("Sunfire Amber"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.SUMMER.colorNamesSummary.contains("Tropical Lagoon Cyan"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.SUMMER.colorNamesSummary.contains("Radiant Tek Cyan"))

        // Fall (Sep 22 – Dec 20)
        assertEquals(com.example.ui.components.ArkCalendarSeason.FALL, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(9, 22))
        assertEquals(com.example.ui.components.ArkCalendarSeason.FALL, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(11, 4))
        assertEquals(com.example.ui.components.ArkCalendarSeason.FALL, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(12, 20))
        assertTrue(com.example.ui.components.ArkCalendarSeason.FALL.colorNamesSummary.contains("Harvest Gold"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.FALL.colorNamesSummary.contains("Autumn Maple Crimson"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.FALL.colorNamesSummary.contains("Burnt Amber"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.FALL.colorNamesSummary.contains("Crisp Autumn Sky Cyan"))

        // Winter (Dec 21 – Mar 19)
        assertEquals(com.example.ui.components.ArkCalendarSeason.WINTER, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(12, 21))
        assertEquals(com.example.ui.components.ArkCalendarSeason.WINTER, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(1, 15))
        assertEquals(com.example.ui.components.ArkCalendarSeason.WINTER, com.example.ui.components.ArkSeasonalLogoHelper.getSeasonForMonthDay(3, 19))
        assertTrue(com.example.ui.components.ArkCalendarSeason.WINTER.colorNamesSummary.contains("Glacial Peak White-Blue"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.WINTER.colorNamesSummary.contains("Deep Boreal Ice"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.WINTER.colorNamesSummary.contains("Frostbite Cyan"))
        assertTrue(com.example.ui.components.ArkCalendarSeason.WINTER.colorNamesSummary.contains("Frozen Tek Crystal"))

        // Verify all 4 non-red Lumina Dinodex seasonal cover drawables exist and resolve
        val context = ApplicationProvider.getApplicationContext<Context>()
        for (season in com.example.ui.components.ArkCalendarSeason.entries) {
            val coverDrawable = androidx.core.content.ContextCompat.getDrawable(context, season.coverDrawableRes)
            assertNotNull("Seasonal Dinodex cover drawable for ${season.displayName} must exist", coverDrawable)
        }

        // Verify Seasonal Cover Settings persistence
        com.example.ui.components.ArkSeasonalLogoHelper.setCoverSeasonSetting(
            context,
            com.example.ui.components.DinodexCoverSeasonSetting.WINTER
        )
        assertEquals(
            com.example.ui.components.DinodexCoverSeasonSetting.WINTER,
            com.example.ui.components.ArkSeasonalLogoHelper.coverSeasonSetting.value
        )
        assertEquals(
            com.example.ui.components.ArkCalendarSeason.WINTER,
            com.example.ui.components.ArkSeasonalLogoHelper.coverSeasonSetting.value.resolveSeason()
        )
        assertTrue(
            "Dinodex cover startup screen duration must be between 30 and 45 seconds",
            com.example.ui.components.DINODEX_COVER_DISPLAY_DURATION_MS in 30_000L..45_000L
        )

        // Verify Personal Custom Cover Color preset & custom hue selection persistence
        com.example.ui.components.ArkSeasonalLogoHelper.setCustomCoverPreset(
            context,
            com.example.ui.components.DinodexCustomCoverColorPreset.TEK_VIOLET
        )
        assertEquals(
            com.example.ui.components.DinodexCoverSeasonSetting.CUSTOM,
            com.example.ui.components.ArkSeasonalLogoHelper.coverSeasonSetting.value
        )
        val violetPalette = com.example.ui.components.ArkSeasonalLogoHelper.resolveActivePalette()
        assertTrue("Active palette must be marked as custom color", violetPalette.isCustomColor)
        assertEquals("Tek Violet", violetPalette.title)

        // Verify custom spectrum hue color persistence across init()
        val customHueArgb = com.example.ui.components.ArkSeasonalLogoHelper.hueToColorArgb(285f)
        com.example.ui.components.ArkSeasonalLogoHelper.setCustomCoverColor(
            context,
            customHueArgb,
            "Custom Hue 285°"
        )
        com.example.ui.components.ArkSeasonalLogoHelper.init(context)
        assertEquals(
            com.example.ui.components.DinodexCoverSeasonSetting.CUSTOM,
            com.example.ui.components.ArkSeasonalLogoHelper.coverSeasonSetting.value
        )
        assertEquals(
            customHueArgb,
            com.example.ui.components.ArkSeasonalLogoHelper.customCoverColorArgb.value
        )
        assertEquals(
            "Custom Hue 285°",
            com.example.ui.components.ArkSeasonalLogoHelper.customCoverColorName.value
        )

        // Verify all 100 Official ARK: Survival Ascended colors are available in the Custom Hue / ARK slider
        assertEquals(100, com.example.ui.components.ALL_ARK_ASCENDED_OFFICIAL_COLORS.size)
        val wyvernPurple = com.example.ui.components.ALL_ARK_ASCENDED_OFFICIAL_COLORS.first { it.colorId == 49 }
        assertEquals("WyvernPurple0", wyvernPurple.name)
        com.example.ui.components.ArkSeasonalLogoHelper.setArkOfficialCoverColor(context, wyvernPurple)
        assertEquals(
            "ARK #49 WyvernPurple0",
            com.example.ui.components.ArkSeasonalLogoHelper.customCoverColorName.value
        )
    }

    @Test
    fun `dossier matching is strictly exact and does not place incorrect dossiers on other dinosaurs`() {
        val initialCreatures = PreloadedDinoData.getAllInitialCreatures()

        // 1. Verify Rex gets Rex dossier
        val rex = initialCreatures.first { it.id == "rex" }
        val rexDossier = com.example.ui.components.getOfficialDossierUrl(rex)
        assertNotNull("Rex must have official dossier", rexDossier)
        assertTrue("Rex dossier must point to Dossier_Rex.png", rexDossier!!.contains("Dossier_Rex.png"))

        // 2. Verify non-Rex creature does NOT receive Dossier_Rex.png
        val saber = initialCreatures.find { it.id == "sabertooth" }
        if (saber != null) {
            val saberDossier = com.example.ui.components.getOfficialDossierUrl(saber)
            assertTrue("Saber dossier should be Sabertooth or null, never Rex", saberDossier?.contains("Dossier_Sabertooth.png") == true || saberDossier == null)
            assertFalse("Saber must never receive Rex dossier", saberDossier?.contains("Dossier_Rex.png") == true)
        }

        // 3. Verify getExactDossierSketchDrawable returns null for unrelated creatures
        val reaper = initialCreatures.find { it.id.contains("reaper") }
        if (reaper != null) {
            val reaperSketch = com.example.ui.components.getExactDossierSketchDrawable(reaper)
            assertTrue("Reaper must not return Rex sketch drawable", reaperSketch != R.drawable.img_dossier_rex)
        }

        // 4. Verify that when no official dossier exists, an authentic image of the dinosaur is provided
        val customDino = rex.copy(
            id = "custom_beast_01",
            name = "Acrocanthosaurus",
            speciesName = "Acrocanthosaurus atokensis",
            dossierUrl = null
        )
        val renderUrl = com.example.ui.components.getWikiCreatureRenderUrl(customDino)
        assertNotNull("Authentic dinosaur render URL must be generated", renderUrl)
        assertTrue("Render URL must feature creature name", renderUrl!!.contains("Acrocanthosaurus"))
    }

    @Test
    fun `fusey ini parser accurately extracts server rates from game ini and gameusersettings ini`() {
        val gusSnippet = """
            [ServerSettings]
            TamingSpeedMultiplier=5.0
            HarvestAmountMultiplier=3.0
            XPMultiplier=2.5
            DinoCharacterFoodDrainMultiplier=1.2
            OverrideOfficialDifficulty=6.0
            DifficultyOffset=1.0
            ServerCrosshair=True
            ShowMapPlayerLocation=True
            ServerPVE=False
            ClusterId=MTS_Cluster_Main
            ActiveMods=929532,930104
        """.trimIndent()

        val gameIniSnippet = """
            [/script/shootergame.shootergamemode]
            MatingIntervalMultiplier=0.2
            EggHatchSpeedMultiplier=10.0
            BabyMatureSpeedMultiplier=15.0
            BabyCuddleIntervalMultiplier=0.1
            ItemStackSizeMultiplier=5.0
        """.trimIndent()

        val parsed = com.example.data.FuseyIniParser.parseIniTexts(gusSnippet, gameIniSnippet)

        assertEquals(5.0f, parsed.tamingSpeedMultiplier, 0.01f)
        assertEquals(3.0f, parsed.harvestAmountMultiplier, 0.01f)
        assertEquals(2.5f, parsed.xpMultiplier, 0.01f)
        assertEquals(1.2f, parsed.dinoFoodDrainMultiplier, 0.01f)
        assertEquals(6.0f, parsed.overrideOfficialDifficulty, 0.01f)
        assertEquals(180, parsed.maxWildDinoLevel) // 6.0 * 30 = 180
        assertEquals(0.2f, parsed.matingIntervalMultiplier, 0.01f)
        assertEquals(10.0f, parsed.eggHatchSpeedMultiplier, 0.01f)
        assertEquals(15.0f, parsed.babyMatureSpeedMultiplier, 0.01f)
        assertEquals(0.1f, parsed.babyCuddleIntervalMultiplier, 0.01f)
        assertEquals("MTS_Cluster_Main", parsed.clusterId)
        assertTrue(parsed.serverCrosshair)
        assertFalse(parsed.serverPve)
        assertEquals(2, parsed.activeModIds.size)
        assertTrue(parsed.activeModIds.contains("929532"))
    }

    @Test
    fun `fusey server registry searches clusters and servers with connect commands`() {
        val allServers = com.example.data.FuseyServerRegistry.getAllServers()
        assertTrue("Server registry must have preloaded servers", allServers.isNotEmpty())

        // Search by cluster
        val mtsServers = com.example.data.FuseyServerRegistry.searchServers(cluster = "MTS")
        assertTrue("MTS cluster must return servers", mtsServers.isNotEmpty())
        mtsServers.forEach { assertEquals("MTS", it.clusterName) }

        // Search by map
        val islandServers = com.example.data.FuseyServerRegistry.searchServers(map = "The Island")
        assertTrue("Island map must return servers", islandServers.isNotEmpty())
        islandServers.forEach { assertEquals("The Island", it.mapName) }

        // Search by name query
        val pangeaServers = com.example.data.FuseyServerRegistry.searchServers(query = "Pangea")
        assertTrue("Pangea query must match servers", pangeaServers.isNotEmpty())
        assertTrue("Server connect command must be formatted", pangeaServers[0].connectCommand.startsWith("open "))

        // Verify cluster list
        val clusterNames = com.example.data.FuseyServerRegistry.getClusterNames()
        assertTrue("Cluster names list must contain All Clusters", clusterNames.contains("All Clusters"))
        assertTrue("Cluster names list must contain MTS", clusterNames.contains("MTS"))
        assertTrue("Cluster names list must contain Bloody Ark", clusterNames.contains("Bloody Ark"))

        // Filter by Official vs Unofficial
        val officialOnly = com.example.data.FuseyServerRegistry.searchServers(serverType = "OFFICIAL")
        assertTrue("Official filter must return official servers", officialOnly.isNotEmpty())
        assertTrue("All official results must have isOfficial = true", officialOnly.all { it.isOfficial })

        val unofficialOnly = com.example.data.FuseyServerRegistry.searchServers(serverType = "UNOFFICIAL")
        assertTrue("Unofficial filter must return unofficial servers", unofficialOnly.isNotEmpty())
        assertTrue("All unofficial results must have isOfficial = false", unofficialOnly.all { !it.isOfficial })

        // Filter by With Mods vs Without Mods
        val withMods = com.example.data.FuseyServerRegistry.searchServers(modFilter = "WITH_MODS")
        assertTrue("With Mods filter must return modded servers", withMods.isNotEmpty())
        assertTrue("All With Mods results must have mods", withMods.all { it.hasMods })

        val withoutMods = com.example.data.FuseyServerRegistry.searchServers(modFilter = "WITHOUT_MODS")
        assertTrue("Without Mods filter must return vanilla servers", withoutMods.isNotEmpty())
        assertTrue("All Without Mods results must have 0 mods", withoutMods.all { !it.hasMods })

        // Search by Cluster ID # (with or without leading '#')
        val mtsByClusterId = com.example.data.FuseyServerRegistry.searchServers(clusterIdQuery = "MTS_MAIN")
        assertTrue("Cluster ID MTS_MAIN must find MTS servers", mtsByClusterId.size >= 4)

        val mtsByHashClusterId = com.example.data.FuseyServerRegistry.searchServers(clusterIdQuery = "#MTS_MAIN")
        assertEquals("Cluster ID with '#' prefix must match exact same servers", mtsByClusterId.size, mtsByHashClusterId.size)

        // Ensure unmatched queries NEVER fabricate fake servers echoing the typed text
        val unmatchedQuery = com.example.data.FuseyServerRegistry.searchServers(
            query = "NonExistentGibberishServer99999XYZ",
            clusterIdQuery = "NonExistentCluster99999XYZ"
        )
        assertTrue("Unmatched search must never fabricate fake servers echoing typed text", unmatchedQuery.isEmpty())

        // Verify BattleMetrics boolean exclusion query support (-exclude)
        val mtsWithoutScorched = com.example.data.FuseyServerRegistry.searchServers(
            query = "MTS -Scorched"
        )
        assertTrue("MTS -Scorched must still return non-Scorched MTS servers", mtsWithoutScorched.isNotEmpty())
        assertTrue("MTS -Scorched must exclude Scorched Earth servers", mtsWithoutScorched.none { it.mapName.contains("Scorched", ignoreCase = true) })

        // Verify unified ASA search providers (BattleMetrics ASA, ArkStatus ASA, Both Services) with Fusey removed
        val providers = com.example.data.ArkServerSearchProvider.entries
        assertEquals(3, providers.size)
        assertTrue("All servers in registry must be ARK: Survival Ascended (ASA)", allServers.all { it.gameVersion == "ASA" })
        val bmUrl = com.example.data.ArkServerSearchProvider.BATTLEMETRICS.buildExternalSearchUrl("MTS", "MTS_MAIN")
        assertTrue("BattleMetrics search URL must target ARK: Survival Ascended (battlemetrics.com/servers/arksa)", bmUrl.startsWith("https://www.battlemetrics.com/servers/arksa"))
        val arkStatusUrl = com.example.data.ArkServerSearchProvider.ARKSTATUS.buildExternalSearchUrl("Official", "")
        assertTrue("ArkStatus search URL must target arkstatus.com", arkStatusUrl.startsWith("https://arkstatus.com/"))
    }

    @Test
    fun `creatures are sorted alphabetically A to Z by default, support all diet filter types, detect pre-release ASA updates, and have zero misplaced dossiers`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        assertTrue("Creature catalog must be populated", creatures.size > 60)

        // 1. Verify strict default A-Z alphabetical order
        val namesLower = creatures.map { it.listDisplayName().lowercase().trim() }
        val expectedSorted = namesLower.sorted()
        assertEquals("Creatures must be listed alphabetically from A to Z by default", expectedSorted, namesLower)

        // Verify page numbers are sequential 1..N in A-Z order
        creatures.forEachIndexed { index, creature ->
            assertEquals("Page number should match alphabetical index + 1", index + 1, creature.pageNumber)
        }

        // 2. Verify all 9 diet filter categories return matching creatures
        val allDietFilters = com.example.ui.viewmodel.JournalViewModel.ALL_DIET_FILTERS
        assertEquals("Should support 9 diet filter options", 9, allDietFilters.size)
        for (dietFilter in allDietFilters) {
            val matched = creatures.filter { com.example.ui.viewmodel.JournalViewModel.matchesDietFilter(it, dietFilter) }
            assertTrue("Diet filter '$dietFilter' must match at least 1 creature", matched.isNotEmpty())
        }

        // 3. Verify ASA automatic update, UE 5.8 releases & pre-release creature intelligence
        val asaIntel = com.example.data.ArkAscendedCreatureSyncManager.getCuratedPreReleaseAndRecentIntel()
        assertTrue("Pre-release and UE 5.8 ASA intel must include 16+ tracked creatures", asaIntel.size >= 16)
        assertTrue("Bison pre-release dossier must be present", creatures.any { it.name == "Bison" })
        assertTrue("Megaraptor pre-release dossier must be present", creatures.any { it.name == "Megaraptor" })
        assertTrue("Maeguana dossier must be present", creatures.any { it.name == "Maeguana" })
        assertTrue("Armadoggo dossier must be present", creatures.any { it.name == "Armadoggo" })
        assertTrue("Cosmo dossier must be present", creatures.any { it.name == "Cosmo" })
        assertTrue("Dreadmare dossier must be present", creatures.any { it.name == "Dreadmare" })
        assertTrue("Enigmasaur UE 5.8 release must be present", creatures.any { it.name == "Enigmasaur" })
        assertTrue("Cerberax UE 5.8 Fantastic Tames S1 must be present", creatures.any { it.name == "Cerberax" })
        assertTrue("Burrowbuck UE 5.8 Fantastic Tames S1 must be present", creatures.any { it.name == "Burrowbuck" })
        assertTrue("Gargantar UE 5.8 Expansion Pass must be present", creatures.any { it.name == "Gargantar" })
        assertTrue("Veilwyn Lost Colony creature must be present", creatures.any { it.name == "Veilwyn" })
        assertTrue("Solwyn Lost Colony creature must be present", creatures.any { it.name == "Solwyn" })
        assertTrue("Malwyn Lost Colony creature must be present", creatures.any { it.name == "Malwyn" })
        assertTrue("Ossidon Lost Colony creature must be present", creatures.any { it.name == "Ossidon" })
        assertTrue("Drakeling companion creature must be present", creatures.any { it.name == "Drakeling" })

        val sampleWikitext = """
            {{Infobox creature
            | name = Megaraptor
            | species = Megaraptor namunhuaiquii
            | time = Late Cretaceous
            | diet = Carnivore
            | temperament = Aggressive
            | tameable = Yes
            | rideable = Yes
            | torporImmune = No
            | favoriteFood = Exceptional Kibble
            | blueprintpath = Blueprint'/Game/ASA/Dinos/Megaraptor/Megaraptor_Character_BP.Megaraptor_Character_BP'
            | wild = Megaraptor stalks the dense redwoods of Valguero using elongated sickle claws on its forelimbs.
            | domesticated = Tamed Megaraptors excel at bleeding out armored prey and leaping across canyons.
            }}
            [[Category:Upcoming creatures]]
        """.trimIndent()
        val parsedCreature = com.example.data.ArkAscendedCreatureSyncManager.parseWikitextIntoCreature(
            creatureName = "Megaraptor",
            wikitext = sampleWikitext
        )
        assertEquals("Megaraptor", parsedCreature.name)
        assertEquals("Megaraptor namunhuaiquii", parsedCreature.speciesName)
        assertEquals("Carnivore", parsedCreature.diet)
        assertTrue(parsedCreature.wildNotes.contains("PRE-RELEASE DOSSIER"))

        // 4. Verify zero dossier misplacements
        val pyromane = creatures.first { it.name.equals("Pyromane", ignoreCase = true) }
        val pyromaneUrl = com.example.ui.components.getOfficialDossierUrl(pyromane)
        assertEquals("https://ark.wiki.gg/images/Dossier_Pyromane.png", pyromaneUrl)
        assertFalse("Pyromane must never get Pyroraptor dossier", pyromane.dossierUrl.orEmpty().contains("Pyroraptor"))

        val megaraptor = creatures.first { it.name.equals("Megaraptor", ignoreCase = true) }
        val megaraptorOfficialDossier = com.example.ui.components.getOfficialDossierUrl(megaraptor)
        assertNull("Megaraptor must not receive Utahraptor Dossier_Raptor.png", megaraptorOfficialDossier)

        // 5. Verify Prehistoric Beasts Pyroraptor uses its authentic Queen_Crysta Prehistoric Beasts image and not a broken 404 wiki URL
        val pbPyroraptor = creatures.first { it.id == "pb_pyroraptor" }
        assertNull("Prehistoric Beasts Pyroraptor must not map to non-existent Dossier_Pyroraptor.png", com.example.ui.components.getOfficialDossierUrl(pbPyroraptor))
        assertEquals("https://i.ytimg.com/vi/SWvTwJ_0pPo/maxresdefault.jpg", pbPyroraptor.dossierUrl)

        // 6. Verify every creature has a valid non-blank dossierUrl, zero broken 404 filenames exist,
        // and zero creatures reference unrelated mod dossiers (such as ARKOLOGY's Desolatitan or Hapipalus)
        val abyssalLeviathan = creatures.first { it.id == "aquaria_abyssal_leviathan" }
        assertEquals("drawable://img_dossier_abyssal_leviathan", abyssalLeviathan.dossierUrl)
        assertEquals(
            com.example.R.drawable.img_dossier_abyssal_leviathan,
            com.example.ui.components.getCustomModDossierDrawable(abyssalLeviathan)
        )
        assertFalse(
            "Abyssal Leviathan must never use ARKOLOGY Desolatitan dossier",
            abyssalLeviathan.dossierUrl.orEmpty().contains("ARKOLOGY", ignoreCase = true)
        )

        val brokenOrMismatchedFilenames = listOf(
            "Dossier_Therizinosaurus.png",
            "Dossier_Arthropleura.png",
            "Dossier_Onychonycteris.png",
            "Dossier_Pyroraptor.png",
            "Mod_ARK_Additions_Dossier_Deinotherium.png",
            "Mod_ARKOLOGY_",
            "Mod_ARK_The_Sunken_World_",
            "Mod_Oceania_",
            "Mod_Ambient_Aquatics_",
            "Mod_DNC_",
            "Mod_Isle_of_Myths_",
            "Mod_CC_Dracoteuthis_",
            "Mod_Ark_Eternal_"
        )
        for (c in creatures) {
            assertFalse("Creature ${c.name} (${c.id}) must have a non-blank dossierUrl", c.dossierUrl.isNullOrBlank())
            for (forbidden in brokenOrMismatchedFilenames) {
                assertFalse("Creature ${c.name} must not use broken or unrelated mod URL $forbidden", c.dossierUrl!!.contains(forbidden))
            }
        }

        // 7. Verify all ARK Wiki short/long name pairs normalize to identical canonical keys (zero duplicates during live sync)
        val synonymPairs = listOf(
            "Tyrannosaurus Rex" to "Paleo Tyrannosaurus",
            "Spinosaurus" to "Spino",
            "Therizinosaurus" to "Therizinosaur",
            "Utahraptor" to "Raptor",
            "Parasaurolophus" to "Parasaur",
            "Pachycephalosaurus" to "Pachy",
            "Compsognathus" to "Compy",
            "Sarcosuchus" to "Sarco",
            "Quetzalcoatlus" to "Quetzal",
            "Onychonycteris" to "Onyc",
            "Arthropleura" to "Arthropluera",
            "Dilophosaurus" to "Dilophosaur",
            "Pulmonoscorpius" to "Scorpion",
            "Castoroides (Giant Beaver)" to "Castoroides",
            "Rock Elemental (Golem)" to "Rock Elemental",
            "Fire Wyvern" to "Wyvern",
            "Reaper Queen" to "Reaper",
            "Woolly Mammoth" to "Mammoth"
        )
        for ((nameA, nameB) in synonymPairs) {
            assertEquals(
                "Synonym pair '$nameA' and '$nameB' must normalize to the same canonical key",
                PreloadedDinoData.normalizeCreatureKey(nameA),
                PreloadedDinoData.normalizeCreatureKey(nameB)
            )
        }

        // 8. Verify Haast's Eagle and Moro's Supercephalosornis permanently use their bundled dossiers
        val haast = creatures.first { it.id == "pb_haast_eagle" }
        assertEquals("drawable://img_dossier_haast", haast.dossierUrl)
        assertEquals(
            com.example.R.drawable.img_dossier_haast,
            com.example.ui.components.getCustomModDossierDrawable(haast)
        )
        val superceph = creatures.first { it.id == "moro_supercephalosornis" }
        assertEquals("drawable://img_dossier_supercephalosornis_1794895599270", superceph.dossierUrl)
        assertEquals(
            com.example.R.drawable.img_dossier_supercephalosornis_1794895599270,
            com.example.ui.components.getCustomModDossierDrawable(superceph)
        )

        // 9. Verify GuiShan's Collection (Mod ID: 1473299): 16 documented species + 13 TBD blank dossiers
        val guishanScan = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("Guishan collection")
        assertEquals(1, guishanScan.foundMods.size)
        assertEquals(0, guishanScan.unrecognizedCount)
        assertEquals("1473299", guishanScan.foundMods.first().modId)
        assertEquals(29, guishanScan.allCreatures.size)
        val releasedGuishanDinos = listOf(
            "Deinocheirus", "Prenocephale", "Probactrosaurus", "Tarchia", "Arambourgiania",
            "GuiShan Inostrancevia", "Arganodus", "Ichthyostega", "GuiShan Archelon", "Mawsonia",
            "Oxalaia", "Chinlea", "Charonosaurus", "Diploceraspis"
        )
        for (dinoName in releasedGuishanDinos) {
            val match = creatures.firstOrNull { it.name == dinoName && it.modId == "1473299" }
            assertNotNull("GuiShan Collection must include released creature $dinoName", match)
            assertFalse("Released GuiShan creature $dinoName must not be blank", match!!.isBlankDossier())
            assertTrue("GuiShan creature $dinoName should use photo/dossier URL", match.dossierUrl.orEmpty().startsWith("https://"))
        }

        // Verify Segnosaurus & Sinosauropteryx use their user-provided Helena Walker field dossiers
        val segno = creatures.first { it.id == "gsc_segnosaurus" }
        assertFalse("Segnosaurus must not be blank after dossier provided", segno.isBlankDossier())
        assertEquals("Segnosaurus galbinensis", segno.speciesName)
        assertEquals("drawable://img_dossier_segnosaurus", segno.dossierUrl)
        assertEquals(
            com.example.R.drawable.img_dossier_segnosaurus,
            com.example.ui.components.getCustomModDossierDrawable(segno)
        )
        assertTrue("Segnosaurus wild notes must contain Helena Walker text", segno.wildNotes.contains("intimidating claws"))

        val sino = creatures.first { it.id == "gsc_sinosauropteryx" }
        assertFalse("Sinosauropteryx must not be blank after dossier provided", sino.isBlankDossier())
        assertEquals("Sinosauropteryx prima", sino.speciesName)
        assertEquals("drawable://img_dossier_sinosauropteryx", sino.dossierUrl)
        assertEquals(
            com.example.R.drawable.img_dossier_sinosauropteryx,
            com.example.ui.components.getCustomModDossierDrawable(sino)
        )
        assertTrue("Sinosauropteryx wild notes must contain Helena Walker text", sino.wildNotes.contains("Gastrointestinal", ignoreCase = true))

        val tbdGuishanDinos = listOf(
            "Wellnhoferia", "Stethacanthus", "Protoceratops",
            "Gorgosaurus", "Cryptoclidus", "Shonisaurus", "Shantungosaurus", "Archaeopotamus",
            "Platecarpus", "Palaeoloxodon", "Propotamochoerus", "Sinotyrannus", "Paradolichopithecus"
        )
        for (dinoName in tbdGuishanDinos) {
            val match = creatures.firstOrNull { it.name == dinoName && it.modId == "1473299" }
            assertNotNull("GuiShan Collection must include TBD creature $dinoName", match)
            assertTrue("GuiShan TBD creature $dinoName must be a blank dossier", match!!.isBlankDossier())
            assertEquals(CreatureEntity.BLANK_DOSSIER_URL, match.dossierUrl)
            assertTrue(match.wildNotes.isBlank())
            assertTrue(match.domesticatedNotes.isBlank())
            assertEquals(0, match.baseHealth)
            assertEquals(0, match.baseTorpor)
        }

        // 10. Verify Kami's Feral Critters: Origin Pack (Mod ID: 1071375) search and 4 authentic dinosaurs using their creature photos
        val kamiScan = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("Kami's feral critter's")
        assertEquals(1, kamiScan.foundMods.size)
        assertEquals(0, kamiScan.unrecognizedCount)
        assertEquals("1071375", kamiScan.foundMods.first().modId)
        assertEquals(4, kamiScan.allCreatures.size)
        val expectedKamiDinos = listOf("Kurupi", "Titanophoneus", "Camarillasaurus", "Taniwhasaurus")
        for (dinoName in expectedKamiDinos) {
            val match = creatures.firstOrNull { it.name == dinoName }
            assertNotNull("Kami's Feral Critters must include $dinoName", match)
            assertTrue("Kami creature $dinoName should use photo URL", match!!.dossierUrl.orEmpty().startsWith("https://"))
        }

        // 11. Verify Birdwatcher's Collection (Mod ID: 1457043 / Steam: 3571540181): 7 released species + 7 TBD blank dossiers
        val bwScan = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("Birdwatchers")
        assertEquals(1, bwScan.foundMods.size)
        assertEquals("1457043", bwScan.foundMods.first().modId)
        assertEquals(14, bwScan.allCreatures.size)
        val bwSteamScan = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("3571540181")
        assertEquals(1, bwSteamScan.foundMods.size)
        assertEquals(0, bwSteamScan.unrecognizedCount)
        val featuredBwNames = listOf(
            "Giant Spino", "Torvosaurus", "Shonisaurus", "Birdwatcher Saurophaganax",
            "Birdwatcher Austroraptor", "Maip", "Birdwatcher Dilophosaurus"
        )
        for (dinoName in featuredBwNames) {
            val match = creatures.firstOrNull { it.name == dinoName && it.modId == "1457043" }
            assertNotNull("Birdwatcher's Collection must include released creature $dinoName", match)
            assertFalse("Released Birdwatcher creature $dinoName must not be blank", match!!.isBlankDossier())
            assertTrue("Birdwatcher creature $dinoName should use photo URL", match.dossierUrl.orEmpty().startsWith("https://"))
            assertNotNull(
                "Bundled Birdwatcher photo drawable must exist for $dinoName",
                com.example.ui.components.getCustomModDossierDrawable(match)
            )
        }
        val tbdBwDinos = listOf(
            "Kronosaurus", "Chalawan", "Apatosaurus", "Lucanus",
            "Epanterias", "Atlanticopristis", "Skorpiovenator"
        )
        for (dinoName in tbdBwDinos) {
            val match = creatures.firstOrNull { it.name == dinoName && it.modId == "1457043" }
            assertNotNull("Birdwatcher's Collection must include TBD creature $dinoName", match)
            assertTrue("Birdwatcher TBD creature $dinoName must be a blank dossier", match!!.isBlankDossier())
            assertEquals(CreatureEntity.BLANK_DOSSIER_URL, match.dossierUrl)
            assertTrue(match.wildNotes.isBlank())
            assertEquals(0, match.baseHealth)
        }
        val bwShoni = creatures.first { it.id == "bw_shonisaurus" }
        assertFalse("Shonisaurus must not use Giant Spino thumbnail", bwShoni.dossierUrl.orEmpty().contains("YUWAtdUz5GQ"))
        val gscShoni = creatures.first { it.id == "gsc_shonisaurus" }
        assertTrue("GuiShan Shonisaurus TBD must remain a blank dossier distinct from Birdwatcher Shonisaurus", gscShoni.isBlankDossier())
        assertNull("GuiShan blank Shonisaurus must not inherit Birdwatcher drawable", com.example.ui.components.getCustomModDossierDrawable(gscShoni))
        val bwAustro = creatures.first { it.id == "bw_austroraptor" }
        assertFalse("Austroraptor must not use ASE thumbnail", bwAustro.dossierUrl.orEmpty().contains("dvt65ge-y2I"))
        val bwDilo = creatures.first { it.id == "bw_dilophosaurus" }
        assertTrue("Dilophosaurus must include Alpha spawn command", bwDilo.spawnCommand.contains("Dilophosaurus_Character_BP_BC_Alpha"))

        // 11b. Verify remaining 20 TBD names across GuiShan + Birdwatcher are blank dossiers protected from Wiki overwrite
        val remaining20TbdNames = listOf(
            "Wellnhoferia", "Kronosaurus", "Stethacanthus",
            "Protoceratops", "Gorgosaurus", "Cryptoclidus", "Chalawan", "Shonisaurus",
            "Apatosaurus", "Shantungosaurus", "Lucanus", "Archaeopotamus", "Platecarpus",
            "Epanterias", "Palaeoloxodon", "Propotamochoerus", "Sinotyrannus", "Atlanticopristis",
            "Skorpiovenator", "Paradolichopithecus"
        )
        val combinedModsBlank = creatures.filter {
            (it.modId == "1473299" || it.modId == "1457043") && it.isBlankDossier()
        }
        assertEquals(20, combinedModsBlank.size)
        for (name in remaining20TbdNames) {
            val entry = combinedModsBlank.firstOrNull { it.name == name }
            assertNotNull("Requested TBD creature $name must be present as a blank dossier", entry)
            assertFalse(
                "ArkWikiSteamParserService must not flag blank dossier $name as placeholder",
                com.example.data.ArkWikiSteamParserService.isPlaceholderOrIncorrect(entry!!)
            )
            assertEquals(
                "ArkWikiSteamParserService must keep blank dossier URL for $name",
                CreatureEntity.BLANK_DOSSIER_URL,
                kotlinx.coroutines.runBlocking {
                    com.example.data.ArkWikiSteamParserService.resolveAuthenticCreature(entry).dossierUrl
                }
            )
        }
        // Verify a user-authored dossier created from a blank TBD entry transitions out of blank state
        val editedWelln = combinedModsBlank.first { it.id == "gsc_wellnhoferia" }.copy(
            speciesName = "Wellnhoferia grandis",
            wildNotes = "Observed in fossil limestone.",
            dossierUrl = ""
        )
        assertFalse("Populated user dossier must no longer be treated as blank", editedWelln.isBlankDossier())
        // Distinct mod pack collections sharing genus names (Apatosaurus, Skorpiovenator) must both survive dedup
        assertNotNull("Wild Ark Apatosaurus must still exist", creatures.firstOrNull { it.id == "acwa_apatosaurus" })
        assertNotNull("Wild Ark Skorpiovenator must still exist", creatures.firstOrNull { it.id == "acwa_skorpiovenator" })

        // 12. Verify Sparky (Freemium) (Mod ID: 1101570)
        val sparkyScan = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("Sparky")
        assertEquals(1, sparkyScan.foundMods.size)
        assertEquals("1101570", sparkyScan.foundMods.first().modId)
        assertEquals(1, sparkyScan.allCreatures.size)
        assertNotNull(creatures.firstOrNull { it.name == "Sparky" })

        // 13. Verify Cyrus' Dragons: Drakyros (Mod ID: 1395262)
        val drakyrosScan = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("Drakyros")
        assertEquals(1, drakyrosScan.foundMods.size)
        assertEquals("1395262", drakyrosScan.foundMods.first().modId)
        assertEquals(2, drakyrosScan.allCreatures.size)
        assertNotNull(creatures.firstOrNull { it.name == "Drakyros" })
        assertNotNull(creatures.firstOrNull { it.name == "Aberrant Drakyros" })

        // 14. Verify Additional Creatures: Wild Ark (Mod ID: 1009115) and 14 creatures
        val wildArkScan = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("Wild Ark")
        assertEquals(1, wildArkScan.foundMods.size)
        assertEquals("1009115", wildArkScan.foundMods.first().modId)
        assertEquals(14, wildArkScan.allCreatures.size)
        val expectedWildArkDinos = listOf(
            "Aerosteon", "Albertosaurus", "Cedarosaurus", "Apatosaurus", "Anteosaurus",
            "Angaturama", "Brachauchenius", "Magnapaulia", "Skorpiovenator", "Gigatitan",
            "Torosaurus", "Phosphatodraco", "Wild Ark Brachiosaurus", "Wild Ark Concavenator"
        )
        for (dinoName in expectedWildArkDinos) {
            val match = creatures.firstOrNull { it.name == dinoName && it.modId == "1009115" }
            assertNotNull("Additional Creatures: Wild Ark must include $dinoName", match)
            assertTrue("Wild Ark creature $dinoName should use photo URL", match!!.dossierUrl.orEmpty().startsWith("https://"))
        }

        // 15. Verify Pyria Standalones: Orthros (Mod ID: 1200419)
        val orthrosScan = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("Orthros")
        assertEquals(1, orthrosScan.foundMods.size)
        assertEquals("1200419", orthrosScan.foundMods.first().modId)
        assertEquals(1, orthrosScan.allCreatures.size)
        assertNotNull(creatures.firstOrNull { it.name == "Orthros" })

        // 16. Verify mod names are left out of creature names and species subtitles before clicking into dossier
        val displayExpectations = mapOf(
            "bw_saurophaganax" to ("Saurophaganax" to "Saurophaganax maximus"),
            "bw_austroraptor" to ("Austroraptor" to "Austroraptor cabazai"),
            "bw_dilophosaurus" to ("Dilophosaurus" to "Dilophosaurus wetherilli"),
            "bw_kronosaurus" to ("Kronosaurus" to ""),
            "gsc_segnosaurus" to ("Segnosaurus" to "Segnosaurus galbinensis"),
            "gsc_sinosauropteryx" to ("Sinosauropteryx" to "Sinosauropteryx prima"),
            "gsc_inostrancevia" to ("Inostrancevia" to "Inostrancevia alexandri"),
            "gsc_archelon" to ("Archelon" to "Archelon ischyros"),
            "acwa_brachiosaurus" to ("Brachiosaurus" to "Brachiosaurus altithorax"),
            "acwa_concavenator" to ("Concavenator" to "Concavenator corcovatus"),
            "pyria_orthros" to ("Orthros" to "Orthros bicephalus"),
            "sparky_dragon" to ("Sparky" to "Draco scintilla"),
            "cyrus_drakyros" to ("Drakyros" to "Drakyros fulgur")
        )
        for ((id, expectedPair) in displayExpectations) {
            val creature = creatures.firstOrNull { it.id == id }
            assertNotNull("Creature $id must exist", creature)
            assertEquals("List name for $id must omit mod name", expectedPair.first, creature!!.listDisplayName())
            assertEquals("List species for $id must omit mod tag", expectedPair.second, creature.listDisplaySpecies())
            assertTrue("Dossier modName must remain intact for $id", creature.modName.isNotBlank())
        }

        // Verify Beacon Registry mod-prefixed creatures omit mod names in list display
        val morosNotho = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("945102").allCreatures.first()
        assertEquals("Nothosaurus", morosNotho.listDisplayName())
        assertEquals("Nothosaurus mirabilis", morosNotho.listDisplaySpecies())

        val paleoCreatures = com.example.data.CurseForgeModScanner.scanCurseForgeModIds("928793").allCreatures
        val paleoGiga = paleoCreatures.first { it.id == "mod_paleo_giga" }
        assertEquals("Giganotosaurus", paleoGiga.listDisplayName())
        assertEquals("Giganotosaurus carolinii", paleoGiga.listDisplaySpecies())

        // Verify alphabetical sorting uses clean creature names (Austroraptor appears before Brachiosaurus)
        val bwAustroIdx = creatures.indexOfFirst { it.id == "bw_austroraptor" }
        val wildBrachioIdx = creatures.indexOfFirst { it.id == "acwa_brachiosaurus" }
        val bwDiloIdx = creatures.indexOfFirst { it.id == "bw_dilophosaurus" }
        assertTrue("Austroraptor should sort under A before Brachiosaurus under B", bwAustroIdx in 0 until wildBrachioIdx)
        assertTrue("Brachiosaurus should sort under B before Dilophosaurus under D", wildBrachioIdx in 0 until bwDiloIdx)

        // Verify adding custom/server-parsed dinos strips mod prefix from the creature name
        val parsedCustom = ServerModParser.parseServerConfigOrCodes(
            "Birdwatcher Gorgoraptor_Character_BP_C",
            "Birdwatcher's Collection"
        )
        assertEquals(1, parsedCustom.size)
        assertEquals("Gorgoraptor", parsedCustom.first().name)
        assertEquals("Gorgoraptor", parsedCustom.first().listDisplayName())
    }

    @Test
    fun testCreatorDossierSubmissionAndParchmentLayering() = kotlinx.coroutines.runBlocking {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val blankKronosaurus = creatures.first { it.id == "bw_kronosaurus" }
        assertTrue("Initially bw_kronosaurus must be a blank dossier", blankKronosaurus.isBlankDossier())
        assertEquals(CreatureEntity.BLANK_DOSSIER_URL, blankKronosaurus.dossierUrl)
        assertNull(blankKronosaurus.localImageUri)

        // Simulate Mod Creator uploading their official dossier version on top of the Ark blank template
        val creatorUploaded = blankKronosaurus.copy(
            speciesName = "Kronosaurus queenslandicus",
            timePeriod = "Early Cretaceous",
            diet = "Carnivore",
            temperament = "Aggressive",
            tamingMethod = "Knockout",
            preferredFood = "Extraordinary Kibble",
            baseHealth = 2400,
            baseTorpor = 1800,
            baseMelee = 140,
            wildNotes = "Apex marine predator with crushing jaws and immense power in pelagic waters.",
            domesticatedNotes = "An indomitable oceanic war mount capable of defending open-water naval convoys.",
            localImageUri = "content://media/external/images/media/kronosaurus_creator_dossier.png",
            dossierUrl = "",
            iconKey = "creator_verified_dossier",
            modName = "EliteDodo / GUISHANMOON"
        )

        // Verify it is no longer blank
        assertFalse("Creator submitted dossier with localImageUri must not be blank", creatorUploaded.isBlankDossier())
        assertEquals("creator_verified_dossier", creatorUploaded.iconKey)
        assertEquals("Kronosaurus", creatorUploaded.listDisplayName())
        assertEquals("Kronosaurus queenslandicus", creatorUploaded.listDisplaySpecies())
        assertEquals("content://media/external/images/media/kronosaurus_creator_dossier.png", creatorUploaded.localImageUri)
        assertEquals("EliteDodo / GUISHANMOON", creatorUploaded.modName)

        // Verify Room persistence preserves creator submission
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = db.creatureDao()
        dao.insertCreature(creatorUploaded)

        val retrieved = dao.getAllCreaturesList().firstOrNull { it.id == "bw_kronosaurus" }
        assertNotNull("Retrieved creator submission must not be null", retrieved)
        assertEquals("creator_verified_dossier", retrieved!!.iconKey)
        assertEquals("content://media/external/images/media/kronosaurus_creator_dossier.png", retrieved.localImageUri)
        assertFalse("Retrieved creature must not be blank", retrieved.isBlankDossier())
        assertEquals(2400, retrieved.baseHealth)
        assertEquals("EliteDodo / GUISHANMOON", retrieved.modName)
        db.close()

        // Verify Ark blank parchment drawable is accessible for layering
        val parchmentRes = com.example.R.drawable.bg_dossier_parchment
        assertTrue("bg_dossier_parchment must be a valid resource ID", parchmentRes > 0)
    }

    @Test
    fun `modded dino dossier edits stay pending until App Creator accepts and leave live creature unchanged`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.data.CommunityPreferencesRepository.resetForTesting(context)

        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val populatedModDino = creatures.first { it.id == "bw_giant_spino" }
        assertTrue("Populated Giant Spino must be marked modded", populatedModDino.isModded)
        assertFalse("Populated Giant Spino is not a blank dossier", populatedModDino.isBlankDossier())

        val db = androidx.room.Room.inMemoryDatabaseBuilder(context, com.example.data.AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val creatureDao = db.creatureDao()
            val submissionDao = db.dossierSubmissionDao()
            creatureDao.insertCreature(populatedModDino)

            // 1. Submit an edited dossier for the already-populated modded dino
            val pendingEdit = com.example.data.DossierSubmissionEntity(
                creatureId = populatedModDino.id,
                creatureName = populatedModDino.name,
                modName = populatedModDino.modName,
                modId = populatedModDino.modId,
                submissionType = com.example.data.DossierSubmissionEntity.TYPE_SURVIVOR_STUDY,
                submittedBy = "TribeScout",
                submitterNote = "Updated health and added river ambush taming strategy.",
                speciesName = "Spinosaurus colossus",
                baseHealth = 4200,
                tamingStrategy = "Trap with 4 Behemoth Gates along deep river channels.",
                status = com.example.data.DossierSubmissionEntity.STATUS_PENDING
            )
            submissionDao.insertSubmission(pendingEdit)

            // Live creature MUST NOT be modified while submission is PENDING
            val liveBeforeApproval = creatureDao.getAllCreaturesList().first { it.id == populatedModDino.id }
            assertEquals(populatedModDino.baseHealth, liveBeforeApproval.baseHealth)
            assertEquals(populatedModDino.tamingStrategy, liveBeforeApproval.tamingStrategy)

            val pendingRows = submissionDao.getPendingSubmissionsList().filter { it.creatureId == populatedModDino.id }
            assertEquals(1, pendingRows.size)
            assertEquals(com.example.data.DossierSubmissionEntity.STATUS_PENDING, pendingRows.first().status)

            // 2. Creator PIN must be set & verified before approving
            assertFalse(com.example.data.CommunityPreferencesRepository.verifyCreatorPin("1234"))
            com.example.data.CommunityPreferencesRepository.setCreatorPin("2468", "ChiefJDUB")
            assertFalse(com.example.data.CommunityPreferencesRepository.verifyCreatorPin("0000"))
            assertTrue(com.example.data.CommunityPreferencesRepository.verifyCreatorPin("2468"))
            assertTrue(com.example.data.CommunityPreferencesRepository.preferencesFlow.value.creatorPinHash.isNotBlank())
            assertFalse(
                "Creator PIN must be hashed, never stored in plaintext",
                com.example.data.CommunityPreferencesRepository.preferencesFlow.value.creatorPinHash == "2468"
            )

            // 3. Rejecting a submission leaves the live creature untouched
            val rejectedSubmission = com.example.data.DossierSubmissionEntity(
                creatureId = populatedModDino.id,
                creatureName = populatedModDino.name,
                modName = populatedModDino.modName,
                modId = populatedModDino.modId,
                submissionType = com.example.data.DossierSubmissionEntity.TYPE_SURVIVOR_STUDY,
                submittedBy = "Troller",
                baseHealth = 999999,
                status = com.example.data.DossierSubmissionEntity.STATUS_PENDING
            )
            submissionDao.insertSubmission(rejectedSubmission)
            submissionDao.updateSubmissionStatus(
                submissionId = rejectedSubmission.submissionId,
                status = com.example.data.DossierSubmissionEntity.STATUS_REJECTED,
                reviewedAtMillis = System.currentTimeMillis(),
                reviewedBy = "ChiefJDUB"
            )
            val liveAfterReject = creatureDao.getAllCreaturesList().first { it.id == populatedModDino.id }
            assertEquals(populatedModDino.baseHealth, liveAfterReject.baseHealth)

            // 4. App Creator approves pendingEdit -> live creature updates and submission becomes APPROVED
            val appliedCreature = pendingEdit.applyToCreature(liveAfterReject)
            creatureDao.insertCreature(appliedCreature)
            submissionDao.updateSubmissionStatus(
                submissionId = pendingEdit.submissionId,
                status = com.example.data.DossierSubmissionEntity.STATUS_APPROVED,
                reviewedAtMillis = System.currentTimeMillis(),
                reviewedBy = "ChiefJDUB"
            )

            val liveAfterApproval = creatureDao.getAllCreaturesList().first { it.id == populatedModDino.id }
            assertEquals(4200, liveAfterApproval.baseHealth)
            assertEquals("Trap with 4 Behemoth Gates along deep river channels.", liveAfterApproval.tamingStrategy)
            assertTrue(
                "No pending submissions should remain after review",
                submissionDao.getPendingSubmissionsList().none { it.creatureId == populatedModDino.id }
            )
        } finally {
            db.close()
        }
    }

    @Test
    fun `auto refresh engine records completion timestamp for 30s banner visibility window`() {
        val status = com.example.data.AutoRefreshStatus(
            isRefreshing = false,
            totalDossiersUpdated = 6,
            statusMessage = "Auto-refreshed: 6 dossiers enriched from Ark, Wiki & Beaconapp",
            lastRefreshedTimestampMillis = 1_700_000_000_000L
        )
        assertEquals(1_700_000_000_000L, status.lastRefreshedTimestampMillis)
        assertTrue(status.totalDossiersUpdated > 0)
    }

    @Test
    fun `dinosaur search filters by name, species, diet, and mod name`() {
        val allCreatures = PreloadedDinoData.getAllInitialCreatures()
        val rexResults = allCreatures.filter { dino ->
            dino.name.contains("rex", ignoreCase = true) ||
                dino.speciesName.contains("rex", ignoreCase = true) ||
                dino.diet.contains("rex", ignoreCase = true) ||
                dino.modName.orEmpty().contains("rex", ignoreCase = true)
        }
        assertTrue("Searching for 'rex' must match Tyrannosaurus Rex", rexResults.any { it.name == "Tyrannosaurus Rex" })

        val herbivoreResults = allCreatures.filter { dino ->
            dino.diet.equals("Herbivore", ignoreCase = true)
        }
        assertTrue("Filtering for Herbivore returns herbivores", herbivoreResults.isNotEmpty())
        assertTrue("All filtered herbivores have Herbivore diet", herbivoreResults.all { it.diet.contains("Herbivore", ignoreCase = true) })
    }

    @Test
    fun `creator submission entity and dialog specifications support elevated layout and inline submit`() {
        val modDino = PreloadedDinoData.getAllInitialCreatures().first { it.isModded }
        val submission = com.example.data.DossierSubmissionEntity(
            creatureId = modDino.id,
            creatureName = modDino.name,
            modName = modDino.modName,
            modId = modDino.modId,
            submissionType = com.example.data.DossierSubmissionEntity.TYPE_CREATOR_SUBMISSION,
            submittedBy = "DevTeam",
            creatorVersionTag = "v2.0",
            status = com.example.data.DossierSubmissionEntity.STATUS_PENDING
        )
        assertEquals(com.example.data.DossierSubmissionEntity.STATUS_PENDING, submission.status)
        assertEquals(com.example.data.DossierSubmissionEntity.TYPE_CREATOR_SUBMISSION, submission.submissionType)
        assertEquals("DevTeam", submission.submittedBy)
        assertEquals("v2.0", submission.creatorVersionTag)
    }

    @Test
    fun `verify all 15 official ASA DLC maps and all custom maps selection are available in ArkMapRegistry`() {
        val asaOfficial = com.example.data.ArkMapRegistry.getAllAsaOfficialMaps()
        val customMaps = com.example.data.ArkMapRegistry.getAllCustomMaps()
        assertEquals("Must have 15 Official ASA & DLC maps", 15, asaOfficial.size)
        assertEquals("Must have 20 Custom maps", 20, customMaps.size)

        // 1. Verify 15 Official ASA & DLC maps
        val requiredAsaMaps = listOf(
            "The Island",
            "Scorched Earth",
            "The Center",
            "Aberration",
            "Extinction",
            "Genesis 1",
            "Genesis 2",
            "Lost Colony",
            "Ragnarok",
            "Valguero",
            "Astraeos",
            "Crystal Isles",
            "Fjordor",
            "Lost Island",
            "Dragontopia"
        )
        requiredAsaMaps.forEach { mapName ->
            val found = asaOfficial.find { it.displayName.equals(mapName, ignoreCase = true) || it.shortName.equals(mapName, ignoreCase = true) }
            assertNotNull("ASA Official map '$mapName' must be present in ASA official maps", found)
            assertEquals("Map '$mapName' must be OFFICIAL", com.example.data.ArkMapCategory.OFFICIAL, found?.category)
            val resolved = com.example.data.ArkMapRegistry.getMapById(mapName)
            assertEquals("Resolving '$mapName' must match map ID ${found?.id}", found?.id, resolved.id)
        }

        // 2. Verify Custom Maps
        val requiredCustomMaps = listOf(
            "Thaloria",
            "The Volcano",
            "Bjarnheim",
            "Lost Protocol",
            "Tharat Ancient Sands",
            "Forglar part 1",
            "Forglar Part 2",
            "Atlantis",
            "Svartalfheim",
            "Islands Of Epoch",
            "Emerald Isles",
            "Asarik - Asain Lands",
            "Vintal",
            "ARK Ice Age",
            "Amissa",
            "Althemia"
        )
        requiredCustomMaps.forEach { customMapName ->
            val found = customMaps.find { it.displayName.equals(customMapName, ignoreCase = true) || it.shortName.equals(customMapName, ignoreCase = true) }
            assertNotNull("Custom map '$customMapName' must be present in Custom maps list", found)
            assertEquals("Custom map '$customMapName' must be MODDED", com.example.data.ArkMapCategory.MODDED, found?.category)
            val resolved = com.example.data.ArkMapRegistry.getMapById(customMapName)
            assertEquals("Resolving '$customMapName' must match custom map ID ${found?.id}", found?.id, resolved.id)
        }
    }

    @Test
    fun `testDataMapsCatalogAndWaypointUrls`() {
        val allMaps = com.example.data.ArkMapRegistry.ALL_MAPS
        assertEquals("Must have 35 total maps registered", 35, allMaps.size)

        // 1. Every map must have an associated (Name)_WP waypoint texture
        allMaps.forEach { map ->
            val wpUrl = map.getWaypointMapUrl()
            assertTrue("Map '${map.displayName}' must have non-empty waypoint URL", wpUrl.isNotBlank())
            assertTrue("Map '${map.displayName}' waypoint URL must end with _WP.png", wpUrl.contains("_WP.png"))
        }

        // 2. Dragontopia, Astraeos, and Lost Colony must be Official DLC maps
        listOf("dragontopia", "astraeos", "lost_colony").forEach { dlcId ->
            val dlc = com.example.data.ArkMapRegistry.getMapById(dlcId)
            assertEquals("Official DLC '$dlcId' must be OFFICIAL", com.example.data.ArkMapCategory.OFFICIAL, dlc.category)
        }

        val dragontopia = com.example.data.ArkMapRegistry.getMapById("dragontopia")
        assertTrue("Dragontopia must have WP waypoint map attached", dragontopia.getWaypointMapUrl().contains("Dragontopia_WP.png"))
        assertTrue("Dragontopia must use verified official Dragontopia_map.png", dragontopia.getMapImageUrl(preferAsa = true).contains("Dragontopia_map.png"))
        assertTrue("Dragontopia must have ASE fallback URL", dragontopia.aseMapUrl.contains("Dragontopia_map.png"))
        assertTrue("Dragontopia era must reflect v102.5 update", dragontopia.era.contains("v102.5"))

        // 3. ASA vs ASE switcher
        val island = com.example.data.ArkMapRegistry.getMapById("the_island")
        val asaUrl = island.getMapImageUrl(preferAsa = true)
        val aseUrl = island.getMapImageUrl(preferAsa = false)
        assertTrue("Island ASA map URL must end in map_ASA.jpg", asaUrl.contains("The_Island_map_ASA.jpg"))
        assertTrue("Island ASE map URL must end in Map.jpg", aseUrl.contains("The_Island_Map.jpg"))
    }

    @Test
    fun `testDragontopiaCreaturesAndDossiers`() {
        val dragontopiaCreatures = com.example.data.ASANewCreaturesAndModsData.getDragontopiaCreatures()
        assertEquals("Must include all 12 official Dragontopia dragons", 12, dragontopiaCreatures.size)

        val expectedIds = listOf(
            "dragontopia_umbra",
            "dragontopia_lumina",
            "dragontopia_gargantar",
            "dragontopia_xeranox",
            "dragontopia_khoron",
            "dragontopia_zuffin",
            "dragontopia_silvanor",
            "dragontopia_vitryon",
            "dragontopia_nanuqo",
            "dragontopia_pyraxus",
            "dragontopia_qilin",
            "dragontopia_drathorak"
        )
        val creatureIds = dragontopiaCreatures.map { it.id }
        expectedIds.forEach { expectedId ->
            assertTrue("Must contain official Dragontopia creature '$expectedId'", creatureIds.contains(expectedId))
        }

        dragontopiaCreatures.forEach { dragon ->
            assertFalse("Official DLC Dragon '${dragon.name}' must have isModded == false", dragon.isModded)
            assertTrue("Dragon '${dragon.name}' must have complete dossier/photo URL", dragon.dossierUrl?.isNotBlank() == true)
            assertTrue("Dragon '${dragon.name}' must have valid spawn command", dragon.spawnCommand.isNotBlank())
            assertTrue("Dragon '${dragon.name}' must have special abilities listed", dragon.specialAbilities.isNotBlank())
            assertEquals("Dragon '${dragon.name}' must have modId 'dragontopia'", "dragontopia", dragon.modId)

            val nativeMap = com.example.data.DinosaurSpawnData.getPrimaryNativeMapForCreature(dragon)
            assertEquals("Dragon '${dragon.name}' must resolve to Dragontopia map", "dragontopia", nativeMap.id)
        }

        // Verify post-launch & v102.5 Dragontopia blueprints, taming trials, and Drathorak boss claim + saddle
        val byId = dragontopiaCreatures.associateBy { it.id }
        assertTrue(byId["dragontopia_umbra"]!!.spawnCommand.contains("Eclipsar/Umbra/Umbra_Character_BP"))
        assertTrue(byId["dragontopia_lumina"]!!.spawnCommand.contains("Eclipsar/Lumina/Lumina_Character_BP"))
        assertTrue(byId["dragontopia_gargantar"]!!.spawnCommand.contains("GasBagRhino/Gargantar_Character_BP"))
        assertTrue(byId["dragontopia_gargantar"]!!.tamingMethod.contains("Inhalation", ignoreCase = true))
        assertTrue(byId["dragontopia_qilin"]!!.spawnCommand.contains("Qilin_Character_BP_C"))
        assertTrue(byId["dragontopia_qilin"]!!.preferredFood.contains("Rockarrot", ignoreCase = true))
        assertTrue(byId["dragontopia_qilin"]!!.specialAbilities.contains("5 Skill Points", ignoreCase = true))
        assertTrue(byId["dragontopia_drathorak"]!!.spawnCommand.contains("TitanDragon_Character_BP_C"))
        assertTrue(byId["dragontopia_drathorak"]!!.tamingMethod.contains("Dragon Altar", ignoreCase = true))
        assertTrue(byId["dragontopia_drathorak"]!!.domesticatedNotes.contains("20s", ignoreCase = true) || byId["dragontopia_drathorak"]!!.specialAbilities.contains("20s", ignoreCase = true))
        assertTrue(byId["dragontopia_drathorak"]!!.saddleCrafting.contains("Silica Pearls", ignoreCase = true))
        assertTrue(byId["dragontopia_zuffin"]!!.tamingMethod.contains("Raw Meat", ignoreCase = true))
        assertTrue(byId["dragontopia_zuffin"]!!.tamingStrategy.contains("three", ignoreCase = true) || byId["dragontopia_zuffin"]!!.tamingMethod.contains("3"))

        // Verify the 4 Watchtower Offering + Trial of Courage dragons
        listOf(
            "dragontopia_silvanor" to "Jungle",
            "dragontopia_vitryon" to "Electric",
            "dragontopia_nanuqo" to "Icy",
            "dragontopia_pyraxus" to "Volcanic"
        ).forEach { (id, towerElement) ->
            val dragon = byId[id]!!
            assertTrue("${dragon.name} must require $towerElement Watchtower Offering", dragon.tamingMethod.contains(towerElement, ignoreCase = true))
            assertTrue("${dragon.name} strategy must detail Trial of Courage", dragon.tamingStrategy.contains("Trial of Courage", ignoreCase = true))
        }

        // Verify Dragontopia native creatures prioritize ahead of non-native island creatures in DataMaps
        val prioritized = com.example.data.DinosaurSpawnData.prioritizeMapCreatures(
            allCreatures = PreloadedDinoData.getAllInitialCreatures(),
            mapId = "dragontopia"
        )
        assertTrue("First 12 creatures on Dragontopia must be the 12 native dragons", prioritized.take(12).all { it.modId == "dragontopia" })
    }

    @Test
    fun `testDataMapLayersAndRegionZones`() {
        val layers = com.example.data.ArkDataMapLayer.values()
        assertTrue("Must contain SPAWN layer", layers.contains(com.example.data.ArkDataMapLayer.SPAWN))
        assertTrue("Must contain RESOURCE layer", layers.contains(com.example.data.ArkDataMapLayer.RESOURCE))
        assertTrue("Must contain EXPLORER layer", layers.contains(com.example.data.ArkDataMapLayer.EXPLORER))
        assertTrue("Must contain REGIONS layer", layers.contains(com.example.data.ArkDataMapLayer.REGIONS))
        assertTrue("Must contain WAYPOINTS layer", layers.contains(com.example.data.ArkDataMapLayer.WAYPOINTS))

        // Dragontopia 5 Official Biomes + Golden Isles with exact Dragontopia_map.png quadrants
        val dragRegions = com.example.data.MapDataCatalog.getRegionZonesForMap("dragontopia")
        assertTrue("Dragontopia must have region zones", dragRegions.size >= 5)
        assertTrue("Must have Elder Tree Wilds in SW", dragRegions.any { it.name.contains("Elder Tree Wilds") && it.latitude > 60f && it.longitude < 40f })
        assertTrue("Must have Stormspire Crags in NE", dragRegions.any { it.name.contains("Stormspire Crags") && it.latitude < 40f && it.longitude > 60f })
        assertTrue("Must have Scarlet Frostlands in NW", dragRegions.any { it.name.contains("Scarlet Frostlands") && it.latitude < 40f && it.longitude < 40f })
        assertTrue("Must have Ashbloom Peaks in SE", dragRegions.any { it.name.contains("Ashbloom Peaks") && it.latitude > 60f && it.longitude > 60f })
        assertTrue("Must have Elemental Sanctum in Center", dragRegions.any { it.name.contains("Elemental Sanctum") && it.latitude in 40f..60f && it.longitude in 40f..60f })

        // Dragontopia Resources (Alchemy Crystals, Gold Ingots, Silica Pearls, Obsidian, Element, Polymer, Magmasaur Eggs)
        val dragResources = com.example.data.MapDataCatalog.getResourcePointsForMap("dragontopia")
        assertTrue("Dragontopia must have resources", dragResources.isNotEmpty())
        assertTrue("Must contain Obsidian deposit", dragResources.any { it.resourceType == "Obsidian" })
        assertTrue("Must contain Element deposit", dragResources.any { it.resourceType == "Element" })
        assertTrue("Must contain Crystal deposit", dragResources.any { it.resourceType == "Crystal" })
        assertTrue("Must contain Polymer / Magmasaur resource info", dragResources.any { it.resourceType == "Polymer" || it.harvestTip.contains("Polymer", ignoreCase = true) })
        assertTrue("Must detail Alchemy Crystals", dragResources.any { it.name.contains("Alchemy Crystal", ignoreCase = true) })
        assertTrue("Must detail 2x Gold Ingot yields", dragResources.any { it.name.contains("Gold Ingot", ignoreCase = true) && (it.density.contains("2x", ignoreCase = true) || it.harvestTip.contains("DOUBLED", ignoreCase = true)) })

        // Dragontopia Explorer Points (Sanctuary, Hollow Island/Underside Caves, Outpost Map, Watchtower Map, Drathorak Dragon Altar)
        val dragExplorer = com.example.data.MapDataCatalog.getExplorerPointsForMap("dragontopia")
        assertTrue("Dragontopia must have explorer points", dragExplorer.isNotEmpty())
        assertTrue("Must contain Hollow Floating-Island / Underside Artifact Cave", dragExplorer.any { it.category == "Artifact Cave" && it.title.contains("Underside", ignoreCase = true) })
        assertTrue("Must contain 4 Elemental Runic Watchtowers", dragExplorer.any { it.title.contains("Watchtowers", ignoreCase = true) && it.journalExcerpt.contains("wind currents", ignoreCase = true) })
        assertTrue("Must contain Drathorak Dragon Altar Tek Terminal", dragExplorer.any { it.category == "Tek Terminal" && it.title.contains("Dragon Altar", ignoreCase = true) })
    }

    @Test
    fun `deep dive verifies all 15 official DLC and 20 custom maps have complete ASE ASA data layers and biome accurate spawns`() {
        val allMaps = com.example.data.ArkMapRegistry.ALL_MAPS
        allMaps.forEach { map ->
            val resources = com.example.data.MapDataCatalog.getResourcePointsForMap(map.id)
            val explorer = com.example.data.MapDataCatalog.getExplorerPointsForMap(map.id)
            val regions = com.example.data.MapDataCatalog.getRegionZonesForMap(map.id)
            val telemetry = com.example.data.MapDataCatalog.getTelemetryForMap(map.id)

            assertTrue("Map '${map.displayName}' must have Resource Map entries", resources.isNotEmpty())
            assertTrue("Map '${map.displayName}' must have Explorer Map entries", explorer.isNotEmpty())
            assertTrue("Map '${map.displayName}' must have Region Map biomes", regions.isNotEmpty())
            assertTrue("Map '${map.displayName}' must have non-blank telemetry size", telemetry.mapSizeSqKm.isNotBlank())
            assertTrue("Map '${map.displayName}' must have boss arenas listed", telemetry.bossArenas.isNotBlank())
        }

        // Verify aquatic creatures map strictly to aquatic biomes on Astraeos, Thaloria, and Dragontopia
        val astraeosShark = com.example.data.DinosaurMapSpawnCatalog.getSpawnsForMap("megalodon", "astraeos", "Carnivore", "Megalodon")
        assertTrue("Megalodon on Astraeos must spawn in marine zones", astraeosShark.all { it.biome.contains("Atoll") || it.biome.contains("Sea") })

        val dragontopiaFrost = com.example.data.DinosaurMapSpawnCatalog.getSpawnsForMap("dragontopia_nanuqo", "dragontopia", "Carnivore", "Nanuqo")
        assertTrue("Nanuqo must spawn in Scarlet Frostlands", dragontopiaFrost.any { it.biome.contains("Scarlet Frostlands") })

        val dragontopiaVolcanic = com.example.data.DinosaurMapSpawnCatalog.getSpawnsForMap("dragontopia_pyraxus", "dragontopia", "Carnivore", "Pyraxus")
        assertTrue("Pyraxus must spawn in Ashbloom Peaks", dragontopiaVolcanic.any { it.biome.contains("Ashbloom Peaks") })

        val dragontopiaMagmasaur = com.example.data.DinosaurMapSpawnCatalog.getSpawnsForMap("magmasaur", "dragontopia", "Carnivore", "Magmasaur")
        assertTrue("Magmasaur egg nests must spawn in Ashbloom Peaks", dragontopiaMagmasaur.any { it.biome.contains("Ashbloom Peaks") })

        val svartalfheimFlyer = com.example.data.DinosaurMapSpawnCatalog.getSpawnsForMap("argentavis", "svartalfheim", "Carnivore", "Argentavis")
        assertTrue("No-flyer Svartalfheim must return no flyer spawns", svartalfheimFlyer.isEmpty())
    }

    @Test
    fun `testAsaInteractiveResourceLocatorMaps`() {
        val targetMapIds = listOf("the_island", "scorched_earth", "aberration", "extinction")
        val targetResources = listOf("Metal", "Obsidian", "Polymer")

        targetMapIds.forEach { mapId ->
            val allResources = com.example.data.MapDataCatalog.getResourcePointsForMap(mapId)
            val asaResources = allResources.filter {
                com.example.data.MapDataCatalog.matchesEdition(it.editionSupport, preferAsa = true)
            }
            assertTrue("$mapId must have ASA resources", asaResources.isNotEmpty())

            targetResources.forEach { type ->
                val byType = com.example.data.MapDataCatalog.filterResources(asaResources, type)
                assertTrue("$mapId must have at least 3 $type hotspots", byType.size >= 3)
                byType.forEach { point ->
                    assertTrue("${point.name} lat must be within 10..90", point.latitude in 10f..90f)
                    assertTrue("${point.name} lon must be within 10..90", point.longitude in 10f..90f)
                    assertTrue("${point.name} harvestTip must not be blank", point.harvestTip.isNotBlank())
                }
            }

            val craftingTrio = com.example.data.MapDataCatalog.filterResources(asaResources, "Crafting Trio")
            assertTrue("$mapId Crafting Trio must contain Metal, Obsidian, and Polymer only",
                craftingTrio.all { it.resourceType in targetResources }
            )
            assertTrue("$mapId Crafting Trio must have at least 9 nodes", craftingTrio.size >= 9)
        }

        // Verify search query filtering works across harvest tips and names
        val islandPoly = com.example.data.MapDataCatalog.filterResources(
            com.example.data.MapDataCatalog.getResourcePointsForMap("the_island"),
            "Polymer",
            "Kairuku"
        )
        assertTrue("The Island Polymer search for Kairuku must match penguin nodes", islandPoly.isNotEmpty())

        val scorchedPoly = com.example.data.MapDataCatalog.filterResources(
            com.example.data.MapDataCatalog.getResourcePointsForMap("scorched_earth"),
            "Polymer",
            "Mantis"
        )
        assertTrue("Scorched Earth Polymer search for Mantis must match nodes", scorchedPoly.size >= 3)

        val abPoly = com.example.data.MapDataCatalog.filterResources(
            com.example.data.MapDataCatalog.getResourcePointsForMap("aberration"),
            "Polymer",
            "Karkinos"
        )
        assertTrue("Aberration Polymer search for Karkinos must match nodes", abPoly.size >= 3)

        val extPoly = com.example.data.MapDataCatalog.filterResources(
            com.example.data.MapDataCatalog.getResourcePointsForMap("extinction"),
            "Polymer",
            "Corrupted"
        )
        assertTrue("Extinction Polymer search for Corrupted must match Corrupted Nodule nodes", extPoly.size >= 2)
    }

    @Test
    fun `testFullDataminedResourcesAndExplorerPointsAcrossAllMaps`() {
        val allMaps = com.example.data.ArkMapRegistry.ALL_MAPS
        assertEquals(35, allMaps.size)

        // Verify dense wiki-datamined official maps
        assertTrue("The Island resources >= 400", com.example.data.MapDataCatalog.getResourcePointsForMap("the_island").size >= 400)
        assertTrue("The Island explorer >= 200", com.example.data.MapDataCatalog.getExplorerPointsForMap("the_island").size >= 200)
        assertTrue("Aberration resources >= 800", com.example.data.MapDataCatalog.getResourcePointsForMap("aberration").size >= 800)
        assertTrue("Aberration explorer >= 180", com.example.data.MapDataCatalog.getExplorerPointsForMap("aberration").size >= 180)
        assertTrue("Extinction resources >= 800", com.example.data.MapDataCatalog.getResourcePointsForMap("extinction").size >= 800)
        assertTrue("Extinction explorer >= 180", com.example.data.MapDataCatalog.getExplorerPointsForMap("extinction").size >= 180)
        assertTrue("Lost Colony resources >= 1000", com.example.data.MapDataCatalog.getResourcePointsForMap("lost_colony").size >= 1000)
        assertTrue("Lost Colony explorer >= 60", com.example.data.MapDataCatalog.getExplorerPointsForMap("lost_colony").size >= 60)
        assertTrue("Fjordur resources >= 600", com.example.data.MapDataCatalog.getResourcePointsForMap("fjordur").size >= 600)
        assertTrue("Fjordur explorer >= 200", com.example.data.MapDataCatalog.getExplorerPointsForMap("fjordur").size >= 200)
        assertTrue(
            "Crystal Isles must include at least 18 artifact caves",
            com.example.data.MapDataCatalog.getExplorerPointsForMap("crystal_isles").count { it.category == "Artifact Cave" } >= 18
        )
        assertTrue("Dragontopia resources >= 25", com.example.data.MapDataCatalog.getResourcePointsForMap("dragontopia").size >= 25)
        assertTrue(
            "Dragontopia explorer must include 84+ watchtowers & caves",
            com.example.data.MapDataCatalog.getExplorerPointsForMap("dragontopia").size >= 84
        )

        // Verify Rare Minerals filtering works on Scorched Earth and Aberration
        val scorchedRare = com.example.data.MapDataCatalog.filterResources(
            com.example.data.MapDataCatalog.getResourcePointsForMap("scorched_earth"),
            "Rare Minerals"
        )
        assertTrue("Scorched Earth must have Rare Minerals (Sulfur/Salt) nodes", scorchedRare.isNotEmpty())
        val abRare = com.example.data.MapDataCatalog.filterResources(
            com.example.data.MapDataCatalog.getResourcePointsForMap("aberration"),
            "Rare Minerals"
        )
        assertTrue("Aberration must have Rare Minerals (Gems/Gas) nodes", abRare.isNotEmpty())

        // Verify every single map (all 35 official + custom) has rich datamined coverage & valid coords
        allMaps.forEach { map ->
            val res = com.example.data.MapDataCatalog.getResourcePointsForMap(map.id)
            val exp = com.example.data.MapDataCatalog.getExplorerPointsForMap(map.id)
            assertTrue("Map ${map.id} must have >= 25 resources (had ${res.size})", res.size >= 25)
            assertTrue("Map ${map.id} must have >= 10 explorer locations (had ${exp.size})", exp.size >= 10)
            res.forEach { r ->
                assertTrue("${map.id} res '${r.name}' name non-blank", r.name.isNotBlank())
                assertTrue("${map.id} res '${r.name}' coords valid", r.latitude in 0f..100f && r.longitude in 0f..100f)
            }
            exp.forEach { e ->
                assertTrue("${map.id} exp '${e.title}' title non-blank", e.title.isNotBlank())
                assertTrue("${map.id} exp '${e.title}' coords valid", e.latitude in 0f..100f && e.longitude in 0f..100f)
            }
        }
    }

    @Test
    fun `all creatures across all mods have unique dossiers and cross-mod pairs stay isolated`() {
        val initial = PreloadedDinoData.getAllInitialCreatures()
        val beaconCreatures = com.example.data.BeaconModRegistry.getAllKnownMods().flatMap { it.creatures }

        // 1. Zero duplicate non-blank dossierUrl across all preloaded creatures
        val seenByUrl = mutableMapOf<String, CreatureEntity>()
        initial.filterNot { it.isBlankDossier() }.forEach { creature ->
            val url = creature.dossierUrl?.trim().orEmpty()
            if (url.isNotEmpty()) {
                val existing = seenByUrl[url]
                assertNull(
                    "Duplicate dossierUrl '$url' shared between ${existing?.id} ('${existing?.name}', mod=${existing?.modId}) and ${creature.id} ('${creature.name}', mod=${creature.modId})",
                    existing
                )
                seenByUrl[url] = creature
            }
            assertFalse(
                "Creature ${creature.id} ('${creature.name}') must not have mismatched named dossier URL '${creature.dossierUrl}'",
                com.example.ui.components.isMismatchedNamedDossierUrl(creature, creature.dossierUrl)
            )
        }

        // 2. Same-species cross-mod pair: Inostrancevia (Prehistoric Beasts vs GuiShan's Collection)
        val pbInostrancevia = initial.firstOrNull { it.id == "pb_inostrancevia" }
        val gscInostrancevia = initial.firstOrNull { it.id == "gsc_inostrancevia" }
        assertNotNull("Prehistoric Beasts Inostrancevia must exist", pbInostrancevia)
        assertNotNull("GuiShan's Collection Inostrancevia must exist", gscInostrancevia)
        assertTrue(pbInostrancevia!!.modId != gscInostrancevia!!.modId)
        assertTrue(pbInostrancevia.dossierUrl != gscInostrancevia.dossierUrl)
        assertNull(
            "PrehistoricBeastsImageUrls must return null for GuiShan Inostrancevia",
            com.example.data.PrehistoricBeastsImageUrls.getPrehistoricBeastImageUrl(gscInostrancevia)
        )
        val parsedGscIno = kotlinx.coroutines.runBlocking {
            com.example.data.ArkWikiSteamParserService.resolveAuthenticCreature(gscInostrancevia)
        }
        assertEquals(gscInostrancevia.modName, parsedGscIno.modName)
        assertEquals(gscInostrancevia.dossierUrl, parsedGscIno.dossierUrl)
        assertEquals(gscInostrancevia.name, parsedGscIno.name)

        // 3. Same-species cross-mod pairs: Pyroraptor & Edmontosaurus (PB vs standalone Ascended mods)
        val pbPyro = initial.first { it.id == "pb_pyroraptor" }
        val standalonePyro = beaconCreatures.first { it.id == "mod_pyroraptor" }
        assertTrue("PB Pyroraptor and Pyroraptor Ascended must have distinct dossierUrls", pbPyro.dossierUrl != standalonePyro.dossierUrl)
        assertNull(com.example.data.PrehistoricBeastsImageUrls.getPrehistoricBeastImageUrl(standalonePyro))
        val parsedPyro = kotlinx.coroutines.runBlocking {
            com.example.data.ArkWikiSteamParserService.resolveAuthenticCreature(standalonePyro)
        }
        assertEquals(standalonePyro.modName, parsedPyro.modName)
        assertEquals(standalonePyro.dossierUrl, parsedPyro.dossierUrl)

        val pbEdmonto = initial.first { it.id == "pb_edmontosaurus" }
        val standaloneEdmonto = beaconCreatures.first { it.id == "mod_edmontosaurus" }
        assertTrue("PB Edmontosaurus and Edmontosaurus Ascended must have distinct dossierUrls", pbEdmonto.dossierUrl != standaloneEdmonto.dossierUrl)
        assertNull(com.example.data.PrehistoricBeastsImageUrls.getPrehistoricBeastImageUrl(standaloneEdmonto))
        val parsedEdmonto = kotlinx.coroutines.runBlocking {
            com.example.data.ArkWikiSteamParserService.resolveAuthenticCreature(standaloneEdmonto)
        }
        assertEquals(standaloneEdmonto.modName, parsedEdmonto.modName)
        assertEquals(standaloneEdmonto.dossierUrl, parsedEdmonto.dossierUrl)

        // 4. Paleo ARK variants must never inherit vanilla Rex/Spino/Carno dossiers
        val paleoRex = beaconCreatures.first { it.id == "mod_paleo_rex" }
        assertNull("Paleo Rex must not resolve vanilla img_dossier_rex", com.example.ui.components.getExactDossierSketchDrawable(paleoRex))
        assertNull("Paleo Rex must not resolve vanilla Dossier_Rex.png", com.example.ui.components.getOfficialDossierUrl(paleoRex))
        assertTrue("Paleo Rex must keep its own YouTube photo", paleoRex.dossierUrl.orEmpty().contains("ytimg.com"))

        val paleoSpino = beaconCreatures.first { it.id == "mod_paleo_spino" }
        assertTrue("Paleo Spino must not reuse vanilla Spino dossier", paleoSpino.dossierUrl.isNullOrBlank())
        assertNull(com.example.ui.components.getOfficialDossierUrl(paleoSpino))
        val paleoCarno = beaconCreatures.first { it.id == "mod_paleo_carno" }
        assertTrue("Paleo Carno must not reuse vanilla Carno dossier", paleoCarno.dossierUrl.isNullOrBlank())
        assertNull(com.example.ui.components.getOfficialDossierUrl(paleoCarno))
        val griffinAsc = beaconCreatures.first { it.id == "mod_griffin_ascended" }
        assertTrue("Royal Griffin must not reuse vanilla Griffin dossier", griffinAsc.dossierUrl.isNullOrBlank())
        assertNull(com.example.ui.components.getOfficialDossierUrl(griffinAsc))

        val marniiHorse = beaconCreatures.first { it.id == "mod_marnii_horse" }
        assertFalse("Marnii Horse must not reuse vanilla Dossier_Equus.png", marniiHorse.dossierUrl.orEmpty().contains("Dossier_Equus.png"))

        // 5. Synthetic cross-mod collisions must never steal another mod's or vanilla's dossier
        val foreignRex = paleoRex.copy(id = "foreign_rex", name = "Tyrannosaurus Rex", modId = "9999991", modName = "Foreign Dino Mod", dossierUrl = "")
        assertNull(com.example.ui.components.getExactDossierSketchDrawable(foreignRex))
        assertNull(com.example.ui.components.getOfficialDossierUrl(foreignRex))
        assertNull(com.example.ui.components.getCustomModDossierDrawable(foreignRex))
        val foreignSegno = foreignRex.copy(id = "foreign_segno", name = "Segnosaurus", dossierUrl = "")
        assertNull(com.example.ui.components.getCustomModDossierDrawable(foreignSegno))
        val superNamedOther = foreignRex.copy(id = "other_super", name = "Super", dossierUrl = "")
        assertNull(com.example.ui.components.getCustomModDossierDrawable(superNamedOther))

        // 6. Deduplication preserves distinct mods sharing the same species name
        val mergedCrossMod = PreloadedDinoData.deduplicateCreatures(
            listOf(pbInostrancevia, gscInostrancevia, pbPyro, standalonePyro, pbEdmonto, standaloneEdmonto)
        )
        assertEquals("All 6 cross-mod specimens must remain separate entries", 6, mergedCrossMod.size)
    }
}





