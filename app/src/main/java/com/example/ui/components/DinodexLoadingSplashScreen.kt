package com.example.ui.components

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Calendar
import kotlin.math.roundToInt

/**
 * Real-Life Calendar Seasons for the Dinodex Cover itself (zero red).
 *
 * Automatically transitions the Dinodex cover armor & central crest colors to match
 * the real-life calendar season for its entire duration until the next season begins,
 * or can be customized via the Seasonal Cover Settings:
 * - Spring (Mar 20 – Jun 20): Vernal Sprout Green, Emerald Canopy, Cherry Blossom Rose, and Spring Dew Cyan.
 * - Summer (Jun 21 – Sep 21): Solstice Sun Gold, Sunfire Amber, Tropical Lagoon Cyan, and Radiant Tek Cyan.
 * - Fall (Sep 22 – Dec 20): Harvest Gold, Autumn Maple Crimson, Burnt Amber, and Crisp Autumn Sky Cyan.
 * - Winter (Dec 21 – Mar 19): Glacial Peak White-Blue, Deep Boreal Ice, Frostbite Cyan, and Frozen Tek Crystal.
 */
enum class ArkCalendarSeason(
    val displayName: String,
    val dateRangeLabel: String,
    @DrawableRes val coverDrawableRes: Int,
    val leftFacetColor: Color,
    val leftFacetColorName: String,
    val canopyOrDepthColor: Color,
    val canopyOrDepthColorName: String,
    val rightFacetColor: Color,
    val rightFacetColorName: String,
    val tekCoreCyanColor: Color,
    val tekCoreCyanColorName: String
) {
    SPRING(
        displayName = "Spring",
        dateRangeLabel = "Mar 20 – Jun 20",
        coverDrawableRes = R.drawable.img_dinodex_splash_spring,
        leftFacetColor = Color(0xFF66BB6A),
        leftFacetColorName = "Vernal Sprout Green",
        canopyOrDepthColor = Color(0xFF2E7D32),
        canopyOrDepthColorName = "Emerald Canopy",
        rightFacetColor = Color(0xFFF48FB1),
        rightFacetColorName = "Cherry Blossom Rose",
        tekCoreCyanColor = Color(0xFF26C6DA),
        tekCoreCyanColorName = "Spring Dew Cyan"
    ),
    SUMMER(
        displayName = "Summer",
        dateRangeLabel = "Jun 21 – Sep 21",
        coverDrawableRes = R.drawable.img_dinodex_splash_summer,
        leftFacetColor = Color(0xFFFFD54F),
        leftFacetColorName = "Solstice Sun Gold",
        canopyOrDepthColor = Color(0xFFFF8F00),
        canopyOrDepthColorName = "Sunfire Amber",
        rightFacetColor = Color(0xFF00BFA5),
        rightFacetColorName = "Tropical Lagoon Cyan",
        tekCoreCyanColor = Color(0xFF00E5FF),
        tekCoreCyanColorName = "Radiant Tek Cyan"
    ),
    FALL(
        displayName = "Fall",
        dateRangeLabel = "Sep 22 – Dec 20",
        coverDrawableRes = R.drawable.img_dinodex_splash_fall,
        leftFacetColor = Color(0xFFFFB300),
        leftFacetColorName = "Harvest Gold",
        canopyOrDepthColor = Color(0xFFC66900),
        canopyOrDepthColorName = "Autumn Maple Crimson",
        rightFacetColor = Color(0xFFE65100),
        rightFacetColorName = "Burnt Amber",
        tekCoreCyanColor = Color(0xFF29B6F6),
        tekCoreCyanColorName = "Crisp Autumn Sky Cyan"
    ),
    WINTER(
        displayName = "Winter",
        dateRangeLabel = "Dec 21 – Mar 19",
        coverDrawableRes = R.drawable.img_dinodex_splash_winter,
        leftFacetColor = Color(0xFFE1F5FE),
        leftFacetColorName = "Glacial Peak White-Blue",
        canopyOrDepthColor = Color(0xFF0277BD),
        canopyOrDepthColorName = "Deep Boreal Ice",
        rightFacetColor = Color(0xFF00E5FF),
        rightFacetColorName = "Frostbite Cyan",
        tekCoreCyanColor = Color(0xFF80D8FF),
        tekCoreCyanColorName = "Frozen Tek Crystal"
    );

    val colorNamesSummary: List<String>
        get() = listOf(
            leftFacetColorName,
            canopyOrDepthColorName,
            rightFacetColorName,
            tekCoreCyanColorName
        )
}

/**
 * Seasonal Cover Setting Mode: either AUTO (real-life calendar season) or a specific season override.
 */
enum class DinodexCoverSeasonSetting(val key: String, val label: String) {
    AUTO("AUTO", "Auto Calendar"),
    SPRING("SPRING", "Spring"),
    SUMMER("SUMMER", "Summer"),
    FALL("FALL", "Fall"),
    WINTER("WINTER", "Winter");

    fun resolveSeason(calendar: Calendar = Calendar.getInstance()): ArkCalendarSeason {
        return when (this) {
            AUTO -> ArkSeasonalLogoHelper.getCurrentSeason(calendar)
            SPRING -> ArkCalendarSeason.SPRING
            SUMMER -> ArkCalendarSeason.SUMMER
            FALL -> ArkCalendarSeason.FALL
            WINTER -> ArkCalendarSeason.WINTER
        }
    }
}

object ArkSeasonalLogoHelper {
    private const val PREFS_NAME = "dinodex_cover_season_prefs"
    private const val KEY_COVER_SEASON_MODE = "key_cover_season_mode"

    private val _coverSeasonSetting = MutableStateFlow(DinodexCoverSeasonSetting.AUTO)
    val coverSeasonSetting: StateFlow<DinodexCoverSeasonSetting> = _coverSeasonSetting

    fun init(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedKey = prefs.getString(KEY_COVER_SEASON_MODE, DinodexCoverSeasonSetting.AUTO.key)
        _coverSeasonSetting.value = DinodexCoverSeasonSetting.entries.firstOrNull { it.key == savedKey }
            ?: DinodexCoverSeasonSetting.AUTO
    }

    fun setCoverSeasonSetting(context: Context, setting: DinodexCoverSeasonSetting) {
        _coverSeasonSetting.value = setting
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_COVER_SEASON_MODE, setting.key)
            .apply()
    }

    /**
     * Resolves the active [ArkCalendarSeason] for any 1-indexed month (1 = Jan .. 12 = Dec)
     * and day of month (1..31) according to the real-life calendar dates:
     * - Spring: Mar 20 – Jun 20
     * - Summer: Jun 21 – Sep 21
     * - Fall: Sep 22 – Dec 20
     * - Winter: Dec 21 – Mar 19
     */
    fun getSeasonForMonthDay(month: Int, dayOfMonth: Int): ArkCalendarSeason {
        return when {
            (month == 3 && dayOfMonth >= 20) || month == 4 || month == 5 || (month == 6 && dayOfMonth <= 20) ->
                ArkCalendarSeason.SPRING
            (month == 6 && dayOfMonth >= 21) || month == 7 || month == 8 || (month == 9 && dayOfMonth <= 21) ->
                ArkCalendarSeason.SUMMER
            (month == 9 && dayOfMonth >= 22) || month == 10 || month == 11 || (month == 12 && dayOfMonth <= 20) ->
                ArkCalendarSeason.FALL
            else ->
                ArkCalendarSeason.WINTER
        }
    }

    /**
     * Returns the current real-life calendar season based on the device's system clock.
     */
    fun getCurrentSeason(calendar: Calendar = Calendar.getInstance()): ArkCalendarSeason {
        val month = calendar.get(Calendar.MONTH) + 1 // Calendar.MONTH is 0-indexed
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return getSeasonForMonthDay(month, day)
    }
}

/**
 * Transparent Seasonal Facet Aura (`SeasonalArkAscendedLogo`)
 *
 * Preserves 100% of the original 3D weathered metallic ARK "A" logo and its
 * "Ark Survival Ascended" text underneath on the Dinodex cover image.
 */
@Composable
fun SeasonalArkAscendedLogo(
    season: ArkCalendarSeason = remember { ArkSeasonalLogoHelper.getCurrentSeason() },
    pulseAlpha: Float = 0.85f,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.testTag("seasonal_ark_ascended_logo")
    ) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    season.tekCoreCyanColor.copy(alpha = 0.25f * pulseAlpha),
                    Color.Transparent
                ),
                center = Offset(w * 0.48f, h * 0.24f),
                radius = w * 0.20f
            ),
            center = Offset(w * 0.48f, h * 0.24f),
            radius = w * 0.20f,
            blendMode = BlendMode.Screen
        )
    }
}

/**
 * Compact Seasonal Ark Emblem (`CompactSeasonalArkEmblem`)
 */
@Composable
fun CompactSeasonalArkEmblem(
    season: ArkCalendarSeason = remember { ArkSeasonalLogoHelper.getCurrentSeason() },
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        season.canopyOrDepthColor.copy(alpha = 0.35f),
                        Color(0xFF101615)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        season.leftFacetColor,
                        season.tekCoreCyanColor,
                        season.rightFacetColor
                    )
                ),
                shape = RoundedCornerShape(5.dp)
            )
            .padding(3.dp)
            .testTag("compact_seasonal_ark_emblem"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val leftPath = Path().apply {
                moveTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.12f, h * 0.90f)
                lineTo(w * 0.34f, h * 0.90f)
                lineTo(w * 0.50f, h * 0.38f)
                close()
            }
            val rightPath = Path().apply {
                moveTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.50f, h * 0.38f)
                lineTo(w * 0.66f, h * 0.90f)
                lineTo(w * 0.88f, h * 0.90f)
                close()
            }
            val centerCore = Path().apply {
                moveTo(w * 0.50f, h * 0.45f)
                lineTo(w * 0.74f, h * 0.68f)
                lineTo(w * 0.50f, h * 0.84f)
                lineTo(w * 0.26f, h * 0.68f)
                close()
            }

            drawPath(path = leftPath, color = season.leftFacetColor)
            drawPath(path = rightPath, color = season.rightFacetColor)
            drawPath(path = centerCore, color = season.tekCoreCyanColor)
        }
    }
}

/**
 * Dinodex Opening Startup Splash Screen & Seasonal Cover Viewer
 *
 * Displays the non-red seasonal Dinodex cover image where the cover of the Dinodex
 * itself changes color for each season (Spring Emerald/Green, Summer Tropical/Gold,
 * Fall Harvest Gold/Amber, Winter Glacial Ice/Cyan) and provides Seasonal Cover Settings.
 */
const val DINODEX_COVER_DISPLAY_DURATION_MS = 38_000L

@Composable
fun DinodexLoadingSplashScreen(
    isDatabaseReady: Boolean,
    onDismiss: () -> Unit,
    seasonOverride: ArkCalendarSeason? = null,
    coverDisplayDurationMs: Long = DINODEX_COVER_DISPLAY_DURATION_MS,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        ArkSeasonalLogoHelper.init(context)
    }

    val currentSetting by ArkSeasonalLogoHelper.coverSeasonSetting.collectAsState()
    val calendarSeason = remember { ArkSeasonalLogoHelper.getCurrentSeason() }
    val activeSeason = seasonOverride ?: when (currentSetting) {
        DinodexCoverSeasonSetting.AUTO -> calendarSeason
        DinodexCoverSeasonSetting.SPRING -> ArkCalendarSeason.SPRING
        DinodexCoverSeasonSetting.SUMMER -> ArkCalendarSeason.SUMMER
        DinodexCoverSeasonSetting.FALL -> ArkCalendarSeason.FALL
        DinodexCoverSeasonSetting.WINTER -> ArkCalendarSeason.WINTER
    }

    val totalSeconds = remember(coverDisplayDurationMs) {
        (coverDisplayDurationMs / 1000L).toInt().coerceAtLeast(30)
    }
    var secondsRemaining by remember { mutableStateOf(totalSeconds) }
    var progress by remember { mutableFloatStateOf(0.03f) }
    var statusMessage by remember {
        mutableStateOf("INSPECTING DINODEX ARMORED COVER // ${activeSeason.displayName.uppercase()} EDITION...")
    }
    var isReadyToEnter by remember { mutableStateOf(true) }
    var userInteractedWithSettings by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "LedPulse")
    val ledAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LedPulseAlpha"
    )

    // Keep the Dinodex book cover present for 38 seconds (30–45s window) before opening the journal
    LaunchedEffect(coverDisplayDurationMs) {
        val totalTicks = totalSeconds * 2 // 500ms ticks for smooth progress bar
        for (tick in 0 until totalTicks) {
            val fraction = (tick + 1).toFloat() / totalTicks.toFloat()
            progress = fraction.coerceIn(0.03f, 1.0f)
            secondsRemaining = ((totalTicks - tick + 1) / 2).coerceAtLeast(0)

            statusMessage = when {
                fraction < 0.20f ->
                    "POWERING UP DINODEX SURVIVAL OS (${activeSeason.displayName.uppercase()} COVER)..."
                fraction < 0.40f ->
                    "CALIBRATING LAT 25.3 LON 40.7 THE ISLAND & 17 ARK MAPS..."
                fraction < 0.60f ->
                    "AWAKENING LUMINA DRAGON NEST & HELENA WALKER DOSSIERS..."
                fraction < 0.85f ->
                    "INDEXING ALL 49 PREHISTORIC BEASTS & WORKSHOP MODS..."
                else ->
                    "DINODEX BOOK READY — OPENING JOURNAL IN ${secondsRemaining}S..."
            }
            delay(500)
        }

        var waitDbMs = 0
        while (!isDatabaseReady && waitDbMs < 3000) {
            delay(100)
            waitDbMs += 100
        }

        progress = 1.0f
        secondsRemaining = 0
        statusMessage = "SURVIVAL DEX READY — OPENING FIRST PAGE"
        isReadyToEnter = true

        if (!userInteractedWithSettings) {
            onDismiss()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D09))
            .testTag("dinodex_splash_screen")
    ) {
        val density = LocalDensity.current
        val boxWidthPx = constraints.maxWidth.toFloat()
        val boxHeightPx = constraints.maxHeight.toFloat()

        val imgAspect = 1024f / 1536f
        val boxAspect = if (boxHeightPx > 0f) boxWidthPx / boxHeightPx else imgAspect

        val displayedWidthPx: Float
        val displayedHeightPx: Float
        if (boxAspect > imgAspect) {
            displayedWidthPx = boxWidthPx
            displayedHeightPx = boxWidthPx / imgAspect
        } else {
            displayedHeightPx = boxHeightPx
            displayedWidthPx = boxHeightPx * imgAspect
        }
        val offsetX = (boxWidthPx - displayedWidthPx) / 2f
        val offsetY = (boxHeightPx - displayedHeightPx) / 2f

        val plateLeftPx = offsetX + displayedWidthPx * 0.146f
        val plateTopPx = offsetY + displayedHeightPx * 0.030f
        val plateWidthDp = with(density) { (displayedWidthPx * 0.244f).toDp() }
        val plateHeightDp = with(density) { (displayedHeightPx * 0.132f).toDp() }

        // 1. Non-Red Seasonal Dinodex Cover Image (Spring Green, Summer Cyan/Gold, Fall Harvest Gold, Winter Glacial Blue)
        Crossfade(
            targetState = activeSeason,
            animationSpec = tween(400),
            label = "SeasonalCoverCrossfade"
        ) { targetSeason ->
            Image(
                painter = painterResource(id = targetSeason.coverDrawableRes),
                contentDescription = "Dinodex ${targetSeason.displayName} Cover - Gotta Tame 'Em All",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("dinodex_cover_image")
            )
        }

        // 2. Subtle Seasonal Rim & LED Telemetry Highlights on the Dinodex Cover
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("seasonal_splash_ambient_overlay")
        ) {
            val crestCenter = Offset(
                x = offsetX + displayedWidthPx * 0.50f,
                y = offsetY + displayedHeightPx * 0.345f
            )

            // Seasonal Rim Highlight around the Central Dinodex Circle
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        activeSeason.leftFacetColor.copy(alpha = 0.45f * ledAlpha),
                        activeSeason.canopyOrDepthColor.copy(alpha = 0.45f * ledAlpha),
                        activeSeason.rightFacetColor.copy(alpha = 0.45f * ledAlpha),
                        activeSeason.tekCoreCyanColor.copy(alpha = 0.55f * ledAlpha),
                        activeSeason.leftFacetColor.copy(alpha = 0.45f * ledAlpha)
                    ),
                    center = crestCenter
                ),
                center = crestCenter,
                radius = displayedWidthPx * 0.288f,
                style = Stroke(width = displayedWidthPx * 0.008f),
                blendMode = BlendMode.Screen
            )

            // Top-Right Dinodex Telemetry LED Light Bar Seasonal Glow
            val ledStripLeft = offsetX + displayedWidthPx * 0.545f
            val ledStripTop = offsetY + displayedHeightPx * 0.033f
            val ledStripWidth = displayedWidthPx * 0.305f
            val ledStripHeight = displayedHeightPx * 0.028f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        activeSeason.leftFacetColor.copy(alpha = 0.65f * ledAlpha),
                        activeSeason.tekCoreCyanColor.copy(alpha = 0.85f * ledAlpha),
                        activeSeason.rightFacetColor.copy(alpha = 0.65f * ledAlpha)
                    ),
                    startX = ledStripLeft,
                    endX = ledStripLeft + ledStripWidth
                ),
                topLeft = Offset(ledStripLeft, ledStripTop),
                size = Size(ledStripWidth, ledStripHeight),
                cornerRadius = CornerRadius(12f, 12f),
                blendMode = BlendMode.Screen
            )
        }

        // 3. Transparent Seasonal Facet Aura over the Original Top-Left 3D ARK Logo
        SeasonalArkAscendedLogo(
            season = activeSeason,
            pulseAlpha = ledAlpha,
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = plateLeftPx.roundToInt(),
                        y = plateTopPx.roundToInt()
                    )
                }
                .size(width = plateWidthDp, height = plateHeightDp)
        )

        // 4. Bottom Telemetry & Seasonal Cover Settings Console
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.82f),
                            Color.Black.copy(alpha = 0.96f)
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Active Season Info & Swatch Dots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CompactSeasonalArkEmblem(season = activeSeason)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "DINODEX COVER: ${activeSeason.displayName.uppercase()} (${activeSeason.dateRangeLabel})",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = activeSeason.leftFacetColor,
                                modifier = Modifier.testTag("seasonal_logo_active_season_text")
                            )
                            Text(
                                text = "${activeSeason.leftFacetColorName} • ${activeSeason.canopyOrDepthColorName} • ${activeSeason.tekCoreCyanColorName}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                color = activeSeason.tekCoreCyanColor.copy(alpha = 0.9f),
                                maxLines = 1
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        listOf(
                            activeSeason.leftFacetColor,
                            activeSeason.canopyOrDepthColor,
                            activeSeason.rightFacetColor,
                            activeSeason.tekCoreCyanColor
                        ).forEachIndexed { idx, swatchColor ->
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(0.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                            )
                            if (idx < 3) {
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                        }
                    }
                }

                // Seasonal Cover Settings Selector Row (Auto Calendar / Spring / Summer / Fall / Winter)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .testTag("dinodex_cover_season_settings_row"),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Seasonal Cover Settings",
                        tint = activeSeason.leftFacetColor,
                        modifier = Modifier.size(14.dp)
                    )
                    DinodexCoverSeasonSetting.entries.forEach { option ->
                        val isSelected = currentSetting == option
                        val optionSeason = option.resolveSeason()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSelected) optionSeason.leftFacetColor.copy(alpha = 0.25f)
                                    else Color(0xFF161C18)
                                )
                                .border(
                                    width = if (isSelected) 1.2.dp else 0.7.dp,
                                    color = if (isSelected) optionSeason.leftFacetColor else Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable {
                                    userInteractedWithSettings = true
                                    ArkSeasonalLogoHelper.setCoverSeasonSetting(context, option)
                                }
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (option == DinodexCoverSeasonSetting.AUTO) "AUTO" else option.label.uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 9.sp,
                                color = if (isSelected) optionSeason.leftFacetColor else Color(0xFFB8C2BE)
                            )
                        }
                    }
                }

                // Tactical Status Text & Percentage
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isReadyToEnter) Icons.Default.CheckCircle else Icons.Default.Bolt,
                            contentDescription = null,
                            tint = if (isReadyToEnter) activeSeason.tekCoreCyanColor else activeSeason.leftFacetColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = statusMessage,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = Color(0xFFE2E2E2),
                            maxLines = 1
                        )
                    }

                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = if (isReadyToEnter) activeSeason.tekCoreCyanColor else activeSeason.leftFacetColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .testTag("dinodex_progress_bar"),
                    color = if (isReadyToEnter) activeSeason.tekCoreCyanColor else activeSeason.leftFacetColor,
                    trackColor = Color(0xFF232B23)
                )

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedVisibility(
                    visible = isReadyToEnter || userInteractedWithSettings,
                    enter = fadeIn(animationSpec = tween(300)),
                    exit = fadeOut(animationSpec = tween(200))
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = activeSeason.leftFacetColor,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("dinodex_enter_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (secondsRemaining > 0 && !userInteractedWithSettings) {
                                "OPEN FIRST PAGE OF DINODEX (${secondsRemaining}s)"
                            } else {
                                "OPEN HELENA WALKER'S JOURNAL"
                            },
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                if (!isReadyToEnter && !userInteractedWithSettings) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = activeSeason.tekCoreCyanColor.copy(alpha = 0.7f),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "LOADING CLUSTER & BIOME DATABASE IN BACKGROUND...",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.alpha(0.85f)
                        )
                    }
                }
            }
        }
    }
}
