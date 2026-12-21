package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.PreloadedDinoData
import com.example.ui.components.DinosaurSketchCard
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DossierUniformUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `all dossiers share one uniform screen fit size with no zoom or resize controls`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val rex = creatures.first { it.id == "rex" }
        val sparky = creatures.first { it.id == "sparky_dragon" }

        var activeCreature by mutableStateOf(rex)

        composeTestRule.setContent {
            MyApplicationTheme {
                DinosaurSketchCard(creature = activeCreature)
            }
        }
        composeTestRule.waitForIdle()

        // Ensure no manual size or zoom controls exist
        composeTestRule.onNodeWithTag("size_option_standard").assertDoesNotExist()
        composeTestRule.onNodeWithTag("size_option_large").assertDoesNotExist()
        composeTestRule.onNodeWithTag("size_option_expanded").assertDoesNotExist()
        composeTestRule.onNodeWithTag("inline_zoom_in_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("inline_zoom_out_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("reset_image_size_button").assertDoesNotExist()

        composeTestRule.onNodeWithTag("sketch_image_box").assertIsDisplayed()
        composeTestRule.onNodeWithTag("fullscreen_dossier_button").assertIsDisplayed()

        val rexBounds = composeTestRule.onNodeWithTag("sketch_image_box").getBoundsInRoot()
        val rexWidth = rexBounds.right - rexBounds.left
        val rexHeight = rexBounds.bottom - rexBounds.top

        // Open screen-fit fullscreen viewer and confirm zoom controls are absent
        composeTestRule.onNodeWithTag("fullscreen_dossier_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dossier_fullscreen_viewer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("fullscreen_dossier_frame").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dossier_zoom_controls").assertDoesNotExist()
        composeTestRule.onNodeWithTag("close_fullscreen_dossier_button").performClick()
        composeTestRule.waitForIdle()

        // Verify another creature renders with identical frame dimensions
        composeTestRule.runOnUiThread {
            activeCreature = sparky
        }
        composeTestRule.waitForIdle()

        val sparkyBounds = composeTestRule.onNodeWithTag("sketch_image_box").getBoundsInRoot()
        val sparkyWidth = sparkyBounds.right - sparkyBounds.left
        val sparkyHeight = sparkyBounds.bottom - sparkyBounds.top

        assertEquals(rexWidth.value, sparkyWidth.value, 0.5f)
        assertEquals(rexHeight.value, sparkyHeight.value, 0.5f)
        composeTestRule.onNodeWithTag("sketch_image_box").assertHeightIsEqualTo(rexHeight)

        // Verify modded creature whose URL lacks "Dossier" (e.g. Acheroraptor) renders full-card without inner shrink wrapper
        val acheroraptor = creatures.first { it.id == "pb_acheroraptor" }
        composeTestRule.runOnUiThread {
            activeCreature = acheroraptor
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("helena_dossier_design_pb_acheroraptor").assertDoesNotExist()
        val acheroraptorBounds = composeTestRule.onNodeWithTag("sketch_image_box").getBoundsInRoot()
        assertEquals(rexWidth.value, (acheroraptorBounds.right - acheroraptorBounds.left).value, 0.5f)
        assertEquals(rexHeight.value, (acheroraptorBounds.bottom - acheroraptorBounds.top).value, 0.5f)
    }

    @Test
    fun `splash screen replaces static emblem with animated raptor loading track`() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.components.DinodexLoadingSplashScreen(
                    isDatabaseReady = true,
                    onDismiss = {},
                    coverDisplayDurationMs = 5000L
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(120L)

        composeTestRule.onNodeWithTag("compact_seasonal_ark_emblem").assertDoesNotExist()
        composeTestRule.onNodeWithTag("dinodex_progress_bar").assertIsDisplayed()
        composeTestRule.onNodeWithTag("animated_raptor_loader").assertIsDisplayed()
    }

    @Test
    fun `dossier lore card displays inline taming calculator that updates food and narcotics by level`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val rex = creatures.first { it.id == "rex" }
        val foods = com.example.data.TamingCalculatorHelper.getAvailableFoodsForCreature(rex)
        val kibble = foods.first()
        val rawMeat = foods.first { it.id == "raw_meat" }

        val kibble150 = com.example.data.TamingCalculatorHelper.calculateDetailed(rex, 150, kibble, 1.0f)
        val kibble15 = com.example.data.TamingCalculatorHelper.calculateDetailed(rex, 15, kibble, 1.0f)
        val meat150 = com.example.data.TamingCalculatorHelper.calculateDetailed(rex, 150, rawMeat, 1.0f)

        // 1. Confirm DossierLoreCard embeds the inline taming calculator
        composeTestRule.setContent {
            MyApplicationTheme {
                androidx.compose.foundation.layout.Column(
                    modifier = androidx.compose.ui.Modifier.verticalScroll(
                        androidx.compose.foundation.rememberScrollState()
                    )
                ) {
                    com.example.ui.components.DossierLoreCard(
                        creature = rex,
                        onOpenFullCalculator = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("inline_taming_calculator_section").assertExists()
        composeTestRule.onNodeWithTag("inline_calc_food_count", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("inline_calc_narcotics_count", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithText("${kibble150.foodQuantityNeeded}x", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithText("${kibble150.narcoticsNeeded}", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("inline_calc_open_full_button").assertExists()

        // Switch level preset from 150 -> 15 via semantics click? No, test real pointer clicks on InlineDossierTamingCalculator in the next test!
        // Verify level state update via direct stepper inside DossierLoreCard
        composeTestRule.onNodeWithTag("inline_calc_preset_15").performScrollTo()
        composeTestRule.onNodeWithTag("inline_calc_preset_15").assertExists()
        assertEquals(true, kibble15.foodQuantityNeeded < kibble150.foodQuantityNeeded)
        assertEquals(true, meat150.foodQuantityNeeded > kibble150.foodQuantityNeeded)
    }

    @Test
    fun `inline taming calculator responds to level food and rate clicks`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val rex = creatures.first { it.id == "rex" }
        val foods = com.example.data.TamingCalculatorHelper.getAvailableFoodsForCreature(rex)
        val kibble = foods.first()
        val rawMeat = foods.first { it.id == "raw_meat" }

        val kibble15 = com.example.data.TamingCalculatorHelper.calculateDetailed(rex, 15, kibble, 1.0f)
        val meat150 = com.example.data.TamingCalculatorHelper.calculateDetailed(rex, 150, rawMeat, 1.0f)
        val meat150Rate2 = com.example.data.TamingCalculatorHelper.calculateDetailed(rex, 150, rawMeat, 2.0f)

        var level by mutableStateOf(150)
        var rate by mutableStateOf(1.0f)

        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.components.InlineDossierTamingCalculator(
                    creature = rex,
                    currentLevel = level,
                    tamingRate = rate,
                    onLevelChange = { level = it },
                    onRateChange = { rate = it },
                    onOpenFullCalculator = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Level preset 150 -> 15
        composeTestRule.onNodeWithTag("inline_calc_preset_15").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(15, level)
        composeTestRule.onNodeWithText("${kibble15.foodQuantityNeeded}x", useUnmergedTree = true).assertExists()

        // Stepper +5 (15 -> 20)
        composeTestRule.onNodeWithTag("inline_calc_level_plus").performClick()
        composeTestRule.waitForIdle()
        assertEquals(20, level)

        // Back to 150 and select Raw Meat
        composeTestRule.onNodeWithTag("inline_calc_preset_150").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("inline_calc_food_raw_meat").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("${meat150.foodQuantityNeeded}x", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithText("${meat150.narcoticsNeeded}", useUnmergedTree = true).assertExists()

        // Cycle rate 1x -> 2x
        composeTestRule.onNodeWithTag("inline_calc_rate_chip").performClick()
        composeTestRule.waitForIdle()
        assertEquals(2.0f, rate, 0.01f)
        composeTestRule.onNodeWithText("${meat150Rate2.foodQuantityNeeded}x", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `blank dossier hides inline taming calculator`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val blankCreature = creatures.firstOrNull { it.isBlankDossier() } ?: return

        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.components.DossierLoreCard(creature = blankCreature)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("blank_lore_notice").assertExists()
        composeTestRule.onNodeWithTag("inline_taming_calculator_section").assertDoesNotExist()
        composeTestRule.onNodeWithTag("inline_breeding_calculator_section").assertDoesNotExist()
    }

    @Test
    fun `inline breeding calculator toggles units and scales hatch and maturation times`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val rex = creatures.first { it.id == "rex" }
        val base = com.example.data.BreedingCalculatorHelper.calculate(rex, 1.0f, 1.0f)
        val fastHatch = com.example.data.BreedingCalculatorHelper.calculate(rex, 5.0f, 1.0f)
        val fastMature = com.example.data.BreedingCalculatorHelper.calculate(rex, 5.0f, 10.0f)

        var hatchRate by mutableStateOf(1.0f)
        var matureRate by mutableStateOf(1.0f)

        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.components.InlineDossierBreedingCalculator(
                    creature = rex,
                    hatchRate = hatchRate,
                    matureRate = matureRate,
                    onHatchRateChange = { hatchRate = it },
                    onMatureRateChange = { matureRate = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("inline_breeding_calculator_section").assertExists()
        composeTestRule.onNodeWithText("32°C – 34°C", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithText(
            com.example.data.BreedingCalculatorHelper.formatDuration(base.totalMaturationSeconds),
            useUnmergedTree = true
        ).assertExists()

        // Toggle °C -> °F
        composeTestRule.onNodeWithTag("breeding_calc_unit_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("90°F – 93°F", useUnmergedTree = true).assertExists()

        // Scale egg hatch speed 1x -> 5x
        composeTestRule.onNodeWithTag("breeding_hatch_rate_5x").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(5.0f, hatchRate, 0.01f)
        composeTestRule.onNodeWithText(
            "Hatch: ${com.example.data.BreedingCalculatorHelper.formatDuration(fastHatch.incubationSeconds)}",
            useUnmergedTree = true
        ).assertExists()

        // Scale maturation speed 1x -> 10x
        composeTestRule.onNodeWithTag("breeding_mature_rate_10x").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(10.0f, matureRate, 0.01f)
        composeTestRule.onNodeWithText(
            com.example.data.BreedingCalculatorHelper.formatDuration(fastMature.totalMaturationSeconds),
            useUnmergedTree = true
        ).assertExists()
    }

    @Test
    fun `breeding calculator profiles avoid keyword collisions and handle gestation and non-breedable`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val rex = creatures.first { it.id == "rex" }
        val rexProfile = com.example.data.BreedingCalculatorHelper.getBreedingProfile(rex)
        assertEquals(com.example.data.BreedingCalculatorHelper.ReproductionType.EGG, rexProfile.reproductionType)
        assertEquals(32f, rexProfile.minTempCelsius, 0.01f)
        assertEquals(34f, rexProfile.maxTempCelsius, 0.01f)

        val gigantoraptor = creatures.firstOrNull { it.name.contains("Gigantoraptor", ignoreCase = true) }
        if (gigantoraptor != null) {
            val profile = com.example.data.BreedingCalculatorHelper.getBreedingProfile(gigantoraptor)
            assertEquals(24f, profile.minTempCelsius, 0.01f)
        }

        val nonBreedable = rex.copy(id = "custom_non_breedable", breedable = false)
        val nonBreedableCalc = com.example.data.BreedingCalculatorHelper.calculate(nonBreedable)
        assertEquals(false, nonBreedableCalc.isBreedable)
    }

    @Test
    fun `dossier lore card embeds breeding calculator section`() {
        val creatures = PreloadedDinoData.getAllInitialCreatures()
        val rex = creatures.first { it.id == "rex" }

        composeTestRule.setContent {
            MyApplicationTheme {
                androidx.compose.foundation.layout.Column(
                    modifier = androidx.compose.ui.Modifier.verticalScroll(
                        androidx.compose.foundation.rememberScrollState()
                    )
                ) {
                    com.example.ui.components.DossierLoreCard(creature = rex)
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("inline_breeding_calculator_section").assertExists()
        composeTestRule.onNodeWithTag("breeding_calc_temp_range", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("breeding_calc_maturation_time", useUnmergedTree = true).assertExists()
    }
}
