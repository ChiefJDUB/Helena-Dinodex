package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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
}
