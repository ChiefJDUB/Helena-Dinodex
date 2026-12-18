package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Real-Life Calendar Seasons for the Dinodex Cover itself (zero red).
 *
 * Automatically transitions the Dinodex cover armor & central crest colors to match
 * the real-life calendar season for its entire duration until the next season begins,
 * or can be customized via the Seasonal & Personal Color Cover Settings:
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
 * Curated Personal Dinodex Cover Color Presets for quick 1-tap selection.
 */
enum class DinodexCustomCoverColorPreset(
    val key: String,
    val displayName: String,
    val primaryColor: Color,
    val depthColor: Color,
    val accentColor: Color,
    val glowCoreColor: Color
) {
    TEK_VIOLET(
        key = "TEK_VIOLET",
        displayName = "Tek Violet",
        primaryColor = Color(0xFFAB47BC),
        depthColor = Color(0xFF6A1B9A),
        accentColor = Color(0xFFE040FB),
        glowCoreColor = Color(0xFFEA80FC)
    ),
    APEX_CRIMSON(
        key = "APEX_CRIMSON",
        displayName = "Apex Crimson",
        primaryColor = Color(0xFFE53935),
        depthColor = Color(0xFF8E0000),
        accentColor = Color(0xFFFF5252),
        glowCoreColor = Color(0xFFFF8A80)
    ),
    ELEMENT_MAGENTA(
        key = "ELEMENT_MAGENTA",
        displayName = "Element Pink",
        primaryColor = Color(0xFFEC407A),
        depthColor = Color(0xFF880E4F),
        accentColor = Color(0xFFFF4081),
        glowCoreColor = Color(0xFFFF80AB)
    ),
    ABERRATION_TEAL(
        key = "ABERRATION_TEAL",
        displayName = "Biolum Teal",
        primaryColor = Color(0xFF00BFA5),
        depthColor = Color(0xFF004D40),
        accentColor = Color(0xFF1DE9B6),
        glowCoreColor = Color(0xFF64FFDA)
    ),
    COBALT_CYBER(
        key = "COBALT_CYBER",
        displayName = "Cobalt Blue",
        primaryColor = Color(0xFF1E88E5),
        depthColor = Color(0xFF0D47A1),
        accentColor = Color(0xFF448AFF),
        glowCoreColor = Color(0xFF82B1FF)
    ),
    EMERALD_JUNGLE(
        key = "EMERALD_JUNGLE",
        displayName = "Jungle Green",
        primaryColor = Color(0xFF43A047),
        depthColor = Color(0xFF1B5E20),
        accentColor = Color(0xFF69F0AE),
        glowCoreColor = Color(0xFFB9F6CA)
    ),
    VOLCANIC_MAGMA(
        key = "VOLCANIC_MAGMA",
        displayName = "Magma Orange",
        primaryColor = Color(0xFFFB8C00),
        depthColor = Color(0xFFE65100),
        accentColor = Color(0xFFFF6E40),
        glowCoreColor = Color(0xFFFFD180)
    ),
    ASCENDANT_GOLD(
        key = "ASCENDANT_GOLD",
        displayName = "Royal Gold",
        primaryColor = Color(0xFFFDD835),
        depthColor = Color(0xFFF57F17),
        accentColor = Color(0xFFFFD740),
        glowCoreColor = Color(0xFFFFF59D)
    ),
    OBSIDIAN_STEALTH(
        key = "OBSIDIAN_STEALTH",
        displayName = "Obsidian Black",
        primaryColor = Color(0xFF546E7A),
        depthColor = Color(0xFF263238),
        accentColor = Color(0xFF78909C),
        glowCoreColor = Color(0xFFB0BEC5)
    ),
    ARCTIC_SILVER(
        key = "ARCTIC_SILVER",
        displayName = "Titanium Silver",
        primaryColor = Color(0xFFCFD8DC),
        depthColor = Color(0xFF607D8B),
        accentColor = Color(0xFFECEFF1),
        glowCoreColor = Color(0xFFFFFFFF)
    );
}

/**
 * Complete Official ARK: Survival Ascended Color Palette (All 100 Official ARK Creature & Dye Color IDs #1–#100).
 * Players can slide across or tap any official ARK Survival Ascended color in the Custom Hue / ARK Colors drawer.
 */
data class ArkAscendedOfficialColor(
    val colorId: Int,
    val name: String,
    val color: Color
) {
    val hexString: String
        get() = String.format("#%06X", 0xFFFFFF and color.toArgb())
}

val ALL_ARK_ASCENDED_OFFICIAL_COLORS: List<ArkAscendedOfficialColor> = listOf(
    ArkAscendedOfficialColor(1, "Red", Color(0xFFFF0000)),
    ArkAscendedOfficialColor(2, "Blue", Color(0xFF0000FF)),
    ArkAscendedOfficialColor(3, "Green", Color(0xFF00FF00)),
    ArkAscendedOfficialColor(4, "Yellow", Color(0xFFFFFF00)),
    ArkAscendedOfficialColor(5, "Cyan", Color(0xFF00FFFF)),
    ArkAscendedOfficialColor(6, "Magenta", Color(0xFFFF00FF)),
    ArkAscendedOfficialColor(7, "LightGreen", Color(0xFFC0FFBA)),
    ArkAscendedOfficialColor(8, "LightGrey", Color(0xFFC8CACA)),
    ArkAscendedOfficialColor(9, "LightBrown", Color(0xFF786759)),
    ArkAscendedOfficialColor(10, "LightOrange", Color(0xFFFFB46C)),
    ArkAscendedOfficialColor(11, "LightYellow", Color(0xFFFFFA8A)),
    ArkAscendedOfficialColor(12, "LightRed", Color(0xFFFF756C)),
    ArkAscendedOfficialColor(13, "DarkGrey", Color(0xFF7B7B7B)),
    ArkAscendedOfficialColor(14, "Black", Color(0xFF3B3B3B)),
    ArkAscendedOfficialColor(15, "Brown", Color(0xFF593A2A)),
    ArkAscendedOfficialColor(16, "DarkGreen", Color(0xFF224900)),
    ArkAscendedOfficialColor(17, "DarkRed", Color(0xFF812118)),
    ArkAscendedOfficialColor(18, "White", Color(0xFFFFFFFF)),
    ArkAscendedOfficialColor(19, "DinoLightRed", Color(0xFFFFA8A8)),
    ArkAscendedOfficialColor(20, "DinoDarkRed", Color(0xFF592B2B)),
    ArkAscendedOfficialColor(21, "DinoLightOrange", Color(0xFFFFB694)),
    ArkAscendedOfficialColor(22, "DinoDarkOrange", Color(0xFF88532F)),
    ArkAscendedOfficialColor(23, "DinoLightYellow", Color(0xFFCACAA0)),
    ArkAscendedOfficialColor(24, "DinoDarkYellow", Color(0xFF94946C)),
    ArkAscendedOfficialColor(25, "DinoLightGreen", Color(0xFFE0FFE0)),
    ArkAscendedOfficialColor(26, "DinoMediumGreen", Color(0xFF799479)),
    ArkAscendedOfficialColor(27, "DinoDarkGreen", Color(0xFF224122)),
    ArkAscendedOfficialColor(28, "DinoLightBlue", Color(0xFFD9E0FF)),
    ArkAscendedOfficialColor(29, "DinoDarkBlue", Color(0xFF394263)),
    ArkAscendedOfficialColor(30, "DinoLightPurple", Color(0xFFE4D9FF)),
    ArkAscendedOfficialColor(31, "DinoDarkPurple", Color(0xFF403459)),
    ArkAscendedOfficialColor(32, "DinoLightBrown", Color(0xFFFFE0BA)),
    ArkAscendedOfficialColor(33, "DinoMediumBrown", Color(0xFF948575)),
    ArkAscendedOfficialColor(34, "DinoDarkBrown", Color(0xFF594E41)),
    ArkAscendedOfficialColor(35, "DinoDarkerGrey", Color(0xFF595959)),
    ArkAscendedOfficialColor(36, "DinoAlbino", Color(0xFFFFFFFF)),
    ArkAscendedOfficialColor(37, "BigFoot0", Color(0xFFB79683)),
    ArkAscendedOfficialColor(38, "BigFoot4", Color(0xFFEADAD5)),
    ArkAscendedOfficialColor(39, "BigFoot5", Color(0xFFD0A794)),
    ArkAscendedOfficialColor(40, "WolfFur", Color(0xFFC3B39F)),
    ArkAscendedOfficialColor(41, "DarkWolfFur", Color(0xFF887666)),
    ArkAscendedOfficialColor(42, "DragonBase0", Color(0xFFA0664B)),
    ArkAscendedOfficialColor(43, "DragonBase1", Color(0xFFCB7956)),
    ArkAscendedOfficialColor(44, "DragonFire", Color(0xFFBC4F00)),
    ArkAscendedOfficialColor(45, "DragonGreen0", Color(0xFF79846C)),
    ArkAscendedOfficialColor(46, "DragonGreen1", Color(0xFF909C79)),
    ArkAscendedOfficialColor(47, "DragonGreen2", Color(0xFFA5A48B)),
    ArkAscendedOfficialColor(48, "DragonGreen3", Color(0xFF74939C)),
    ArkAscendedOfficialColor(49, "WyvernPurple0", Color(0xFF787496)),
    ArkAscendedOfficialColor(50, "WyvernPurple1", Color(0xFFB0A2C0)),
    ArkAscendedOfficialColor(51, "WyvernBlue0", Color(0xFF6281A7)),
    ArkAscendedOfficialColor(52, "WyvernBlue1", Color(0xFF485C75)),
    ArkAscendedOfficialColor(53, "DinoMediumBlue", Color(0xFF5FA4EA)),
    ArkAscendedOfficialColor(54, "DinoDeepBlue", Color(0xFF4568D4)),
    ArkAscendedOfficialColor(55, "NearWhite", Color(0xFFEDEDED)),
    ArkAscendedOfficialColor(56, "NearBlack", Color(0xFF515151)),
    ArkAscendedOfficialColor(57, "DarkTurquoise", Color(0xFF184546)),
    ArkAscendedOfficialColor(58, "MediumTurquoise", Color(0xFF007060)),
    ArkAscendedOfficialColor(59, "Turquoise", Color(0xFF00C5AB)),
    ArkAscendedOfficialColor(60, "GreenSlate", Color(0xFF40594C)),
    ArkAscendedOfficialColor(61, "Sage", Color(0xFF3E4F40)),
    ArkAscendedOfficialColor(62, "DarkWarmGray", Color(0xFF3B3938)),
    ArkAscendedOfficialColor(63, "MediumWarmGray", Color(0xFF585554)),
    ArkAscendedOfficialColor(64, "LightWarmGray", Color(0xFF9B9290)),
    ArkAscendedOfficialColor(65, "DarkCement", Color(0xFF525B56)),
    ArkAscendedOfficialColor(66, "LightCement", Color(0xFF8AA196)),
    ArkAscendedOfficialColor(67, "LightPink", Color(0xFFE8B0FF)),
    ArkAscendedOfficialColor(68, "DeepPink", Color(0xFFFF119A)),
    ArkAscendedOfficialColor(69, "DarkViolet", Color(0xFF730046)),
    ArkAscendedOfficialColor(70, "DarkMagenta", Color(0xFFB70042)),
    ArkAscendedOfficialColor(71, "BurntSienna", Color(0xFF7E331E)),
    ArkAscendedOfficialColor(72, "MediumAutumn", Color(0xFFA93000)),
    ArkAscendedOfficialColor(73, "Vermillion", Color(0xFFEF3100)),
    ArkAscendedOfficialColor(74, "Coral", Color(0xFFFF5834)),
    ArkAscendedOfficialColor(75, "Orange", Color(0xFFFF7F00)),
    ArkAscendedOfficialColor(76, "Peach", Color(0xFFFFA73A)),
    ArkAscendedOfficialColor(77, "ActualBlack", Color(0xFF171717)),
    ArkAscendedOfficialColor(78, "MidnightBlue", Color(0xFF191D36)),
    ArkAscendedOfficialColor(79, "LemonLime", Color(0xFF7EF000)),
    ArkAscendedOfficialColor(80, "Mint", Color(0xFF00E09A)),
    ArkAscendedOfficialColor(81, "Jade", Color(0xFF00885A)),
    ArkAscendedOfficialColor(82, "PineGreen", Color(0xFF065635)),
    ArkAscendedOfficialColor(83, "SpruceGreen", Color(0xFF00321C)),
    ArkAscendedOfficialColor(84, "LeafGreen", Color(0xFF1D8C00)),
    ArkAscendedOfficialColor(85, "DarkLavender", Color(0xFF4B3D78)),
    ArkAscendedOfficialColor(86, "MediumLavender", Color(0xFF6B59A3)),
    ArkAscendedOfficialColor(87, "Lavender", Color(0xFF9E87E3)),
    ArkAscendedOfficialColor(88, "Lilac", Color(0xFFC7B6FF)),
    ArkAscendedOfficialColor(89, "PowderBlue", Color(0xFF94C5F4)),
    ArkAscendedOfficialColor(90, "Glacial", Color(0xFFBDEDFF)),
    ArkAscendedOfficialColor(91, "Cammo", Color(0xFF525A3C)),
    ArkAscendedOfficialColor(92, "DryGrass", Color(0xFFA0985E)),
    ArkAscendedOfficialColor(93, "YellowSun", Color(0xFFFFDC00)),
    ArkAscendedOfficialColor(94, "Tangerine", Color(0xFFFF5900)),
    ArkAscendedOfficialColor(95, "Crimson", Color(0xFFB30000)),
    ArkAscendedOfficialColor(96, "Brick", Color(0xFF7A1D1D)),
    ArkAscendedOfficialColor(97, "Cantaloupe", Color(0xFFFF9A4D)),
    ArkAscendedOfficialColor(98, "Mud", Color(0xFF4A3B2C)),
    ArkAscendedOfficialColor(99, "Maul", Color(0xFF8C0027)),
    ArkAscendedOfficialColor(100, "DarkBlue", Color(0xFF0F2557))
)

/**
 * Resolved Cover Palette unifying both Seasonal covers and Personal Custom Color covers.
 */
data class DinodexCoverPalette(
    val title: String,
    val subtitle: String,
    val baseSeason: ArkCalendarSeason,
    val leftFacetColor: Color,
    val leftFacetColorName: String,
    val canopyOrDepthColor: Color,
    val canopyOrDepthColorName: String,
    val rightFacetColor: Color,
    val rightFacetColorName: String,
    val tekCoreCyanColor: Color,
    val tekCoreCyanColorName: String,
    val isCustomColor: Boolean = false,
    val customColorArgb: Int = 0
)

/**
 * Seasonal & Personal Cover Setting Mode: AUTO (real-life calendar season), a specific season override,
 * or CUSTOM (player's personal chosen Dinodex cover color).
 */
enum class DinodexCoverSeasonSetting(val key: String, val label: String) {
    AUTO("AUTO", "Auto Calendar"),
    SPRING("SPRING", "Spring"),
    SUMMER("SUMMER", "Summer"),
    FALL("FALL", "Fall"),
    WINTER("WINTER", "Winter"),
    CUSTOM("CUSTOM", "Custom Color");

    fun resolveSeason(calendar: Calendar = Calendar.getInstance()): ArkCalendarSeason {
        return when (this) {
            AUTO -> ArkSeasonalLogoHelper.getCurrentSeason(calendar)
            SPRING -> ArkCalendarSeason.SPRING
            SUMMER -> ArkCalendarSeason.SUMMER
            FALL -> ArkCalendarSeason.FALL
            WINTER -> ArkCalendarSeason.WINTER
            CUSTOM -> ArkCalendarSeason.WINTER
        }
    }
}

object ArkSeasonalLogoHelper {
    private const val PREFS_NAME = "dinodex_cover_season_prefs"
    private const val KEY_COVER_SEASON_MODE = "key_cover_season_mode"
    private const val KEY_CUSTOM_COVER_COLOR_ARGB = "key_custom_cover_color_argb"
    private const val KEY_CUSTOM_COVER_COLOR_NAME = "key_custom_cover_color_name"

    private val defaultPreset = DinodexCustomCoverColorPreset.TEK_VIOLET

    private val _coverSeasonSetting = MutableStateFlow(DinodexCoverSeasonSetting.AUTO)
    val coverSeasonSetting: StateFlow<DinodexCoverSeasonSetting> = _coverSeasonSetting

    private val _customCoverColorArgb = MutableStateFlow(defaultPreset.primaryColor.toArgb())
    val customCoverColorArgb: StateFlow<Int> = _customCoverColorArgb

    private val _customCoverColorName = MutableStateFlow(defaultPreset.displayName)
    val customCoverColorName: StateFlow<String> = _customCoverColorName

    @Volatile
    private var cachedCustomBitmapColorArgb: Int? = null

    @Volatile
    private var cachedCustomBitmap: ImageBitmap? = null

    fun init(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedKey = prefs.getString(KEY_COVER_SEASON_MODE, DinodexCoverSeasonSetting.AUTO.key)
        _coverSeasonSetting.value = DinodexCoverSeasonSetting.entries.firstOrNull { it.key == savedKey }
            ?: DinodexCoverSeasonSetting.AUTO

        val savedColorArgb = prefs.getInt(KEY_CUSTOM_COVER_COLOR_ARGB, defaultPreset.primaryColor.toArgb())
        val savedColorName = prefs.getString(KEY_CUSTOM_COVER_COLOR_NAME, defaultPreset.displayName)
            ?: defaultPreset.displayName

        _customCoverColorArgb.value = savedColorArgb
        _customCoverColorName.value = savedColorName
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
     * Selects a curated personal Dinodex cover color preset and activates CUSTOM cover mode.
     */
    fun setCustomCoverPreset(context: Context, preset: DinodexCustomCoverColorPreset) {
        setCustomCoverColor(
            context = context,
            colorArgb = preset.primaryColor.toArgb(),
            colorName = preset.displayName
        )
    }

    /**
     * Selects an official ARK: Survival Ascended color (ID 1–100) and activates CUSTOM cover mode.
     */
    fun setArkOfficialCoverColor(context: Context, arkColor: ArkAscendedOfficialColor) {
        setCustomCoverColor(
            context = context,
            colorArgb = arkColor.color.toArgb(),
            colorName = "ARK #${arkColor.colorId} ${arkColor.name}"
        )
    }

    /**
     * Sets any custom ARGB cover color (from a preset, an official ARK color ID, or the 360° custom hue slider)
     * and persists it so the Dinodex loads up with the player's personal color.
     */
    fun setCustomCoverColor(
        context: Context,
        colorArgb: Int,
        colorName: String = "Personal Custom"
    ) {
        _customCoverColorArgb.value = colorArgb
        _customCoverColorName.value = colorName
        _coverSeasonSetting.value = DinodexCoverSeasonSetting.CUSTOM
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_COVER_SEASON_MODE, DinodexCoverSeasonSetting.CUSTOM.key)
            .putInt(KEY_CUSTOM_COVER_COLOR_ARGB, colorArgb)
            .putString(KEY_CUSTOM_COVER_COLOR_NAME, colorName)
            .apply()
    }

    /**
     * Converts a 0..360° hue angle into an ARGB color for the Custom Spectrum Slider.
     */
    fun hueToColorArgb(hueDegrees: Float, saturation: Float = 0.85f, value: Float = 0.92f): Int {
        val hsv = floatArrayOf(hueDegrees.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
        return android.graphics.Color.HSVToColor(hsv)
    }

    /**
     * Resolves the active [DinodexCoverPalette] for the current setting (Auto, Season, or Custom Color).
     */
    fun resolveActivePalette(
        setting: DinodexCoverSeasonSetting = _coverSeasonSetting.value,
        customColorArgb: Int = _customCoverColorArgb.value,
        customColorName: String = _customCoverColorName.value,
        seasonOverride: ArkCalendarSeason? = null,
        calendar: Calendar = Calendar.getInstance()
    ): DinodexCoverPalette {
        if (seasonOverride != null) {
            return seasonToPalette(seasonOverride)
        }
        return when (setting) {
            DinodexCoverSeasonSetting.AUTO -> seasonToPalette(getCurrentSeason(calendar))
            DinodexCoverSeasonSetting.SPRING -> seasonToPalette(ArkCalendarSeason.SPRING)
            DinodexCoverSeasonSetting.SUMMER -> seasonToPalette(ArkCalendarSeason.SUMMER)
            DinodexCoverSeasonSetting.FALL -> seasonToPalette(ArkCalendarSeason.FALL)
            DinodexCoverSeasonSetting.WINTER -> seasonToPalette(ArkCalendarSeason.WINTER)
            DinodexCoverSeasonSetting.CUSTOM -> {
                val matchingPreset = DinodexCustomCoverColorPreset.entries.firstOrNull {
                    it.primaryColor.toArgb() == customColorArgb
                }
                if (matchingPreset != null) {
                    DinodexCoverPalette(
                        title = matchingPreset.displayName,
                        subtitle = "Personal Dinodex Cover",
                        baseSeason = ArkCalendarSeason.WINTER,
                        leftFacetColor = matchingPreset.primaryColor,
                        leftFacetColorName = matchingPreset.displayName,
                        canopyOrDepthColor = matchingPreset.depthColor,
                        canopyOrDepthColorName = "${matchingPreset.displayName} Armor",
                        rightFacetColor = matchingPreset.accentColor,
                        rightFacetColorName = "${matchingPreset.displayName} Crest",
                        tekCoreCyanColor = matchingPreset.glowCoreColor,
                        tekCoreCyanColorName = "${matchingPreset.displayName} Lumina Core",
                        isCustomColor = true,
                        customColorArgb = customColorArgb
                    )
                } else {
                    val primary = Color(customColorArgb)
                    val hsv = FloatArray(3)
                    android.graphics.Color.colorToHSV(customColorArgb, hsv)
                    val depthArgb = android.graphics.Color.HSVToColor(
                        floatArrayOf(hsv[0], (hsv[1] * 1.05f).coerceAtMost(1f), (hsv[2] * 0.55f).coerceAtLeast(0.15f))
                    )
                    val accentArgb = android.graphics.Color.HSVToColor(
                        floatArrayOf((hsv[0] + 12f) % 360f, (hsv[1] * 0.9f).coerceAtMost(1f), (hsv[2] * 1.05f).coerceAtMost(1f))
                    )
                    val glowArgb = android.graphics.Color.HSVToColor(
                        floatArrayOf(hsv[0], (hsv[1] * 0.55f).coerceAtMost(1f), 1.0f)
                    )
                    val hexLabel = String.format("#%06X", 0xFFFFFF and customColorArgb)
                    DinodexCoverPalette(
                        title = customColorName.ifBlank { "Custom $hexLabel" },
                        subtitle = "Personal Dinodex ($hexLabel)",
                        baseSeason = ArkCalendarSeason.WINTER,
                        leftFacetColor = primary,
                        leftFacetColorName = "$customColorName ($hexLabel)",
                        canopyOrDepthColor = Color(depthArgb),
                        canopyOrDepthColorName = "Custom Armor Plate",
                        rightFacetColor = Color(accentArgb),
                        rightFacetColorName = "Custom Crest Trim",
                        tekCoreCyanColor = Color(glowArgb),
                        tekCoreCyanColorName = "Custom Lumina Core",
                        isCustomColor = true,
                        customColorArgb = customColorArgb
                    )
                }
            }
        }
    }

    private fun seasonToPalette(season: ArkCalendarSeason): DinodexCoverPalette {
        return DinodexCoverPalette(
            title = season.displayName,
            subtitle = season.dateRangeLabel,
            baseSeason = season,
            leftFacetColor = season.leftFacetColor,
            leftFacetColorName = season.leftFacetColorName,
            canopyOrDepthColor = season.canopyOrDepthColor,
            canopyOrDepthColorName = season.canopyOrDepthColorName,
            rightFacetColor = season.rightFacetColor,
            rightFacetColorName = season.rightFacetColorName,
            tekCoreCyanColor = season.tekCoreCyanColor,
            tekCoreCyanColorName = season.tekCoreCyanColorName,
            isCustomColor = false,
            customColorArgb = season.leftFacetColor.toArgb()
        )
    }

    /**
     * Generates a selectively recolored Dinodex Cover [ImageBitmap] where the painted
     * Dinodex armor plate, Lumina Dragon scales, glowing spots, and ARK A-crest take on
     * the player's chosen [targetColorArgb] while preserving 100% of the weathered metal
     * frame, claw marks, gold trim, and white DINODEX lettering.
     */
    fun getOrGenerateCustomCoverBitmap(context: Context, targetColorArgb: Int): ImageBitmap? {
        if (cachedCustomBitmapColorArgb == targetColorArgb && cachedCustomBitmap != null) {
            return cachedCustomBitmap
        }
        return try {
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 2
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val src = BitmapFactory.decodeResource(
                context.resources,
                R.drawable.img_dinodex_splash_winter,
                opts
            ) ?: return null

            val w = src.width
            val h = src.height
            val pixels = IntArray(w * h)
            src.getPixels(pixels, 0, w, 0, 0, w, h)

            val tR = (targetColorArgb shr 16) and 0xFF
            val tG = (targetColorArgb shr 8) and 0xFF
            val tB = targetColorArgb and 0xFF

            for (i in pixels.indices) {
                val p = pixels[i]
                val r = (p shr 16) and 0xFF
                val g = (p shr 8) and 0xFF
                val b = p and 0xFF

                val blueExcess = b - r - 6
                if (blueExcess > 0) {
                    val mask = if (blueExcess >= 56) 1f else blueExcess / 56f
                    val shade = ((b * 3 + g) / 4f) / 235f
                    val spec = ((minOf(r, g, b) - 70).coerceAtLeast(0)) * 0.85f

                    val newR = ((tR * shade) + spec).toInt().coerceIn(0, 255)
                    val newG = ((tG * shade) + spec).toInt().coerceIn(0, 255)
                    val newB = ((tB * shade) + spec).toInt().coerceIn(0, 255)

                    val outR = (r + ((newR - r) * mask)).toInt().coerceIn(0, 255)
                    val outG = (g + ((newG - g) * mask)).toInt().coerceIn(0, 255)
                    val outB = (b + ((newB - b) * mask)).toInt().coerceIn(0, 255)

                    pixels[i] = (0xFF shl 24) or (outR shl 16) or (outG shl 8) or outB
                }
            }

            val outBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            outBitmap.setPixels(pixels, 0, w, 0, 0, w, h)
            val imgBitmap = outBitmap.asImageBitmap()
            cachedCustomBitmapColorArgb = targetColorArgb
            cachedCustomBitmap = imgBitmap
            imgBitmap
        } catch (_: Exception) {
            null
        }
    }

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

    fun getCurrentSeason(calendar: Calendar = Calendar.getInstance()): ArkCalendarSeason {
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return getSeasonForMonthDay(month, day)
    }
}

/**
 * Transparent Seasonal / Custom Color Facet Aura (`SeasonalArkAscendedLogo`)
 */
@Composable
fun SeasonalArkAscendedLogo(
    season: ArkCalendarSeason = remember { ArkSeasonalLogoHelper.getCurrentSeason() },
    glowColorOverride: Color? = null,
    pulseAlpha: Float = 0.85f,
    modifier: Modifier = Modifier
) {
    val activeGlow = glowColorOverride ?: season.tekCoreCyanColor
    Canvas(
        modifier = modifier.testTag("seasonal_ark_ascended_logo")
    ) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    activeGlow.copy(alpha = 0.28f * pulseAlpha),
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
 * Compact Seasonal / Custom Color Ark Emblem (`CompactSeasonalArkEmblem`)
 */
@Composable
fun CompactSeasonalArkEmblem(
    season: ArkCalendarSeason = remember { ArkSeasonalLogoHelper.getCurrentSeason() },
    paletteOverride: DinodexCoverPalette? = null,
    modifier: Modifier = Modifier
) {
    val leftColor = paletteOverride?.leftFacetColor ?: season.leftFacetColor
    val depthColor = paletteOverride?.canopyOrDepthColor ?: season.canopyOrDepthColor
    val rightColor = paletteOverride?.rightFacetColor ?: season.rightFacetColor
    val coreColor = paletteOverride?.tekCoreCyanColor ?: season.tekCoreCyanColor

    Box(
        modifier = modifier
            .size(22.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        depthColor.copy(alpha = 0.35f),
                        Color(0xFF101615)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        leftColor,
                        coreColor,
                        rightColor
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

            drawPath(path = leftPath, color = leftColor)
            drawPath(path = rightPath, color = rightColor)
            drawPath(path = centerCore, color = coreColor)
        }
    }
}

private fun buildInstantCustomCoverColorFilter(targetColor: Color): ColorFilter {
    val r = targetColor.red
    val g = targetColor.green
    val b = targetColor.blue
    val matrix = ColorMatrix(
        floatArrayOf(
            0.55f, 0f, 0.55f * r, 0f, 0f,
            0f, 0.55f, 0.55f * g, 0f, 0f,
            0f, 0f, 0.35f + 0.65f * b, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    return ColorFilter.colorMatrix(matrix)
}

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
    val customColorArgb by ArkSeasonalLogoHelper.customCoverColorArgb.collectAsState()
    val customColorName by ArkSeasonalLogoHelper.customCoverColorName.collectAsState()
    val calendarSeason = remember { ArkSeasonalLogoHelper.getCurrentSeason() }

    val activePalette = remember(currentSetting, customColorArgb, customColorName, seasonOverride, calendarSeason) {
        ArkSeasonalLogoHelper.resolveActivePalette(
            setting = currentSetting,
            customColorArgb = customColorArgb,
            customColorName = customColorName,
            seasonOverride = seasonOverride
        )
    }

    var customCoverBitmap by remember(customColorArgb, activePalette.isCustomColor) {
        mutableStateOf<ImageBitmap?>(null)
    }
    LaunchedEffect(activePalette.isCustomColor, customColorArgb) {
        if (activePalette.isCustomColor) {
            customCoverBitmap = withContext(Dispatchers.Default) {
                ArkSeasonalLogoHelper.getOrGenerateCustomCoverBitmap(context, customColorArgb)
            }
        } else {
            customCoverBitmap = null
        }
    }

    // Collapsible Color Selection Section controlled by the Paint Icon button (hidden by default)
    var showColorPickerSection by remember { mutableStateOf(false) }
    var showCustomSpectrumBar by remember { mutableStateOf(false) }

    // Track current Official ARK: Survival Ascended Color index (0..99 corresponding to IDs 1..100)
    var selectedArkColorIndex by remember(customColorArgb) {
        val idx = ALL_ARK_ASCENDED_OFFICIAL_COLORS.indexOfFirst { it.color.toArgb() == customColorArgb }
        mutableIntStateOf(if (idx >= 0) idx else 48) // Default to #49 WyvernPurple0
    }

    var customHueDegrees by remember(customColorArgb) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(customColorArgb, hsv)
        mutableFloatStateOf(hsv[0])
    }

    val totalSeconds = remember(coverDisplayDurationMs) {
        (coverDisplayDurationMs / 1000L).toInt().coerceAtLeast(30)
    }
    var secondsRemaining by remember { mutableStateOf(totalSeconds) }
    var progress by remember { mutableFloatStateOf(0.03f) }
    var statusMessage by remember {
        mutableStateOf("INSPECTING DINODEX ARMORED COVER // ${activePalette.title.uppercase()} EDITION...")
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

    LaunchedEffect(coverDisplayDurationMs) {
        val totalTicks = totalSeconds * 2
        for (tick in 0 until totalTicks) {
            val fraction = (tick + 1).toFloat() / totalTicks.toFloat()
            progress = fraction.coerceIn(0.03f, 1.0f)
            secondsRemaining = ((totalTicks - tick + 1) / 2).coerceAtLeast(0)

            statusMessage = when {
                fraction < 0.20f ->
                    "POWERING UP PERSONAL DINODEX OS (${activePalette.title.uppercase()} COVER)..."
                fraction < 0.40f ->
                    "CALIBRATING LAT 25.3 LON 40.7 THE ISLAND & 17 ARK MAPS..."
                fraction < 0.60f ->
                    "AWAKENING LUMINA DRAGON NEST & HELENA WALKER DOSSIERS..."
                fraction < 0.85f ->
                    "INDEXING ALL MODDED & OFFICIAL PREHISTORIC CREATURES..."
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

        // 1. Dinodex Cover Image (Seasonal OR Player's Custom Personal Cover Color)
        Crossfade(
            targetState = Pair(activePalette, customCoverBitmap),
            animationSpec = tween(350),
            label = "SeasonalOrCustomCoverCrossfade"
        ) { (targetPalette, generatedBitmap) ->
            if (targetPalette.isCustomColor && generatedBitmap != null) {
                Image(
                    bitmap = generatedBitmap,
                    contentDescription = "Dinodex ${targetPalette.title} Personal Cover - Gotta Tame 'Em All",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("dinodex_cover_image")
                )
            } else {
                Image(
                    painter = painterResource(id = targetPalette.baseSeason.coverDrawableRes),
                    contentDescription = "Dinodex ${targetPalette.title} Cover - Gotta Tame 'Em All",
                    contentScale = ContentScale.Crop,
                    colorFilter = if (targetPalette.isCustomColor) {
                        buildInstantCustomCoverColorFilter(targetPalette.leftFacetColor)
                    } else {
                        null
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("dinodex_cover_image")
                )
            }
        }

        // 2. Subtle Rim & LED Telemetry Highlights on the Dinodex Cover matching active Season or Custom Color
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("seasonal_splash_ambient_overlay")
        ) {
            val crestCenter = Offset(
                x = offsetX + displayedWidthPx * 0.50f,
                y = offsetY + displayedHeightPx * 0.345f
            )

            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        activePalette.leftFacetColor.copy(alpha = 0.45f * ledAlpha),
                        activePalette.canopyOrDepthColor.copy(alpha = 0.45f * ledAlpha),
                        activePalette.rightFacetColor.copy(alpha = 0.45f * ledAlpha),
                        activePalette.tekCoreCyanColor.copy(alpha = 0.55f * ledAlpha),
                        activePalette.leftFacetColor.copy(alpha = 0.45f * ledAlpha)
                    ),
                    center = crestCenter
                ),
                center = crestCenter,
                radius = displayedWidthPx * 0.288f,
                style = Stroke(width = displayedWidthPx * 0.008f),
                blendMode = BlendMode.Screen
            )

            val ledStripLeft = offsetX + displayedWidthPx * 0.545f
            val ledStripTop = offsetY + displayedHeightPx * 0.033f
            val ledStripWidth = displayedWidthPx * 0.305f
            val ledStripHeight = displayedHeightPx * 0.028f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        activePalette.leftFacetColor.copy(alpha = 0.65f * ledAlpha),
                        activePalette.tekCoreCyanColor.copy(alpha = 0.85f * ledAlpha),
                        activePalette.rightFacetColor.copy(alpha = 0.65f * ledAlpha)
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

        // 3. Transparent Facet Aura over the Original Top-Left 3D ARK Logo
        SeasonalArkAscendedLogo(
            season = activePalette.baseSeason,
            glowColorOverride = activePalette.tekCoreCyanColor,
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

        // 4. Bottom Telemetry, Seasonal Mode & Collapsible Paint-Icon Personal Color Picker Console
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f),
                            Color.Black.copy(alpha = 0.97f)
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Active Cover Info & Swatch Dots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(
                                text = "DINODEX COVER: ${activePalette.title.uppercase()} (${activePalette.subtitle})",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = activePalette.leftFacetColor,
                                modifier = Modifier.testTag("seasonal_logo_active_season_text")
                            )
                            Text(
                                text = "${activePalette.leftFacetColorName} • ${activePalette.canopyOrDepthColorName} • ${activePalette.tekCoreCyanColorName}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                color = activePalette.tekCoreCyanColor.copy(alpha = 0.9f),
                                maxLines = 1
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        listOf(
                            activePalette.leftFacetColor,
                            activePalette.canopyOrDepthColor,
                            activePalette.rightFacetColor,
                            activePalette.tekCoreCyanColor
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

                // Cover Mode Selector Row: [🎨 Paint Icon Button (Opens/Hides Color Picker)] + [AUTO] [SPRING] [SUMMER] [FALL] [WINTER] [CUSTOM]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .testTag("dinodex_cover_season_settings_row"),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Clickable Paint Icon Toggle Button to Open or Hide the Color Selection Section
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (showColorPickerSection || currentSetting == DinodexCoverSeasonSetting.CUSTOM) {
                                    activePalette.leftFacetColor.copy(alpha = 0.28f)
                                } else {
                                    Color(0xFF161C18)
                                }
                            )
                            .border(
                                width = if (showColorPickerSection) 1.3.dp else 0.8.dp,
                                color = if (showColorPickerSection || currentSetting == DinodexCoverSeasonSetting.CUSTOM) {
                                    activePalette.leftFacetColor
                                } else {
                                    Color.White.copy(alpha = 0.28f)
                                },
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable {
                                userInteractedWithSettings = true
                                showColorPickerSection = !showColorPickerSection
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("dinodex_toggle_color_picker_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = if (showColorPickerSection) {
                                    "Hide Cover Color Selection"
                                } else {
                                    "Open Cover Color Selection"
                                },
                                tint = activePalette.leftFacetColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(customColorArgb))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                            )
                        }
                    }

                    DinodexCoverSeasonSetting.entries.forEach { option ->
                        val isSelected = currentSetting == option
                        val optionColor = if (option == DinodexCoverSeasonSetting.CUSTOM) {
                            Color(customColorArgb)
                        } else {
                            option.resolveSeason().leftFacetColor
                        }
                        val labelText = when (option) {
                            DinodexCoverSeasonSetting.AUTO -> "AUTO"
                            DinodexCoverSeasonSetting.CUSTOM -> "CUSTOM"
                            else -> option.label.uppercase()
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSelected) optionColor.copy(alpha = 0.26f)
                                    else Color(0xFF161C18)
                                )
                                .border(
                                    width = if (isSelected) 1.2.dp else 0.7.dp,
                                    color = if (isSelected) optionColor else Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable {
                                    userInteractedWithSettings = true
                                    if (option == DinodexCoverSeasonSetting.CUSTOM) {
                                        if (currentSetting == DinodexCoverSeasonSetting.CUSTOM) {
                                            showColorPickerSection = !showColorPickerSection
                                        } else {
                                            ArkSeasonalLogoHelper.setCoverSeasonSetting(context, option)
                                            showColorPickerSection = true
                                        }
                                    } else {
                                        ArkSeasonalLogoHelper.setCoverSeasonSetting(context, option)
                                    }
                                }
                                .padding(vertical = 5.dp)
                                .testTag("dinodex_cover_mode_${option.key.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = labelText,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 8.5.sp,
                                color = if (isSelected) optionColor else Color(0xFFB8C2BE),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Collapsible Personal Dinodex "CHOOSE COVER COLOR" Panel (Toggled Open/Hidden via the Paint Icon!)
                AnimatedVisibility(
                    visible = showColorPickerSection,
                    enter = fadeIn(tween(220)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(180)) + shrinkVertically(tween(180))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF121815).copy(alpha = 0.94f))
                            .border(
                                width = 0.9.dp,
                                color = activePalette.leftFacetColor.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("dinodex_custom_color_picker_section")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    showColorPickerSection = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ColorLens,
                                    contentDescription = "Choose a Personal Cover Color",
                                    tint = activePalette.leftFacetColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "CHOOSE COVER COLOR (PERSONAL DINODEX):",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp,
                                    color = Color(0xFFE6ECE8)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                // Toggle 100 Official ARK Colors + 360° Custom Hue Slider
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(
                                            if (showCustomSpectrumBar) activePalette.leftFacetColor.copy(alpha = 0.24f)
                                            else Color(0xFF1E2622)
                                        )
                                        .border(
                                            width = 0.8.dp,
                                            color = if (showCustomSpectrumBar) activePalette.leftFacetColor else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(5.dp)
                                        )
                                        .clickable {
                                            userInteractedWithSettings = true
                                            showCustomSpectrumBar = !showCustomSpectrumBar
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .testTag("dinodex_custom_spectrum_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "All 100 ARK Colors & Custom Hue",
                                        tint = activePalette.leftFacetColor,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = if (showCustomSpectrumBar) "HIDE HUE / ARK" else "CUSTOM HUE (100 ARK)",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 7.5.sp,
                                        color = activePalette.leftFacetColor
                                    )
                                }

                                // Hide Color Picker Section Button
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(0xFF1E2622))
                                        .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(5.dp))
                                        .clickable { showColorPickerSection = false }
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                        .testTag("dinodex_hide_color_picker_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ExpandLess,
                                        contentDescription = "Hide Color Picker",
                                        tint = Color(0xFFB8C2BE),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Horizontal Row of Curated Personal Dinodex Color Swatches + Labels
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .testTag("dinodex_custom_color_swatches_row"),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DinodexCustomCoverColorPreset.entries.forEach { preset ->
                                val isPresetSelected = currentSetting == DinodexCoverSeasonSetting.CUSTOM &&
                                        customColorArgb == preset.primaryColor.toArgb()
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isPresetSelected) preset.primaryColor.copy(alpha = 0.28f)
                                            else Color(0xFF1A221E)
                                        )
                                        .border(
                                            width = if (isPresetSelected) 1.4.dp else 0.8.dp,
                                            color = if (isPresetSelected) preset.glowCoreColor else preset.primaryColor.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            userInteractedWithSettings = true
                                            ArkSeasonalLogoHelper.setCustomCoverPreset(context, preset)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                        .testTag("dinodex_custom_color_swatch_${preset.key.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(preset.primaryColor, preset.accentColor)
                                                )
                                            )
                                            .border(0.8.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isPresetSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.Black,
                                                modifier = Modifier.size(9.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = preset.displayName,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (isPresetSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        fontSize = 8.5.sp,
                                        color = if (isPresetSelected) preset.glowCoreColor else Color(0xFFD5DFDA)
                                    )
                                }
                            }
                        }

                        // Expandable Custom Hue & All 100 Official ARK: Survival Ascended Colors Drawer
                        AnimatedVisibility(
                            visible = showCustomSpectrumBar,
                            enter = fadeIn(tween(200)) + expandVertically(tween(200)),
                            exit = fadeOut(tween(150)) + shrinkVertically(tween(150))
                        ) {
                            val currentArkColor = ALL_ARK_ASCENDED_OFFICIAL_COLORS[
                                selectedArkColorIndex.coerceIn(0, ALL_ARK_ASCENDED_OFFICIAL_COLORS.lastIndex)
                            ]
                            val arkGradientColors = remember {
                                ALL_ARK_ASCENDED_OFFICIAL_COLORS.map { it.color }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 7.dp)
                            ) {
                                // 1. Official ARK: Survival Ascended 100-Color Slider Bar (#1 Red .. #100 DarkBlue)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Brush,
                                            contentDescription = null,
                                            tint = currentArkColor.color,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "ARK ASCENDED OFFICIAL COLORS (ID #1–#100):",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 8.sp,
                                            color = Color(0xFFDCE6E0)
                                        )
                                    }
                                    Text(
                                        text = "ID #${currentArkColor.colorId}: ${currentArkColor.name} (${currentArkColor.hexString})",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 8.sp,
                                        color = activePalette.leftFacetColor
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Step Previous ARK Color ID
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF1F2823))
                                            .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                            .clickable {
                                                userInteractedWithSettings = true
                                                val prevIndex = if (selectedArkColorIndex > 0) {
                                                    selectedArkColorIndex - 1
                                                } else {
                                                    ALL_ARK_ASCENDED_OFFICIAL_COLORS.lastIndex
                                                }
                                                selectedArkColorIndex = prevIndex
                                                ArkSeasonalLogoHelper.setArkOfficialCoverColor(
                                                    context,
                                                    ALL_ARK_ASCENDED_OFFICIAL_COLORS[prevIndex]
                                                )
                                            }
                                            .testTag("dinodex_ark_color_prev_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = "Previous Official ARK Color",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }

                                    // Continuous 100-Color Official ARK Survival Ascended Slider Bar
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(22.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(Brush.horizontalGradient(arkGradientColors))
                                            .border(1.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(11.dp))
                                            .pointerInput(Unit) {
                                                detectTapGestures { offset ->
                                                    val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    val idx = (fraction * ALL_ARK_ASCENDED_OFFICIAL_COLORS.lastIndex)
                                                        .roundToInt()
                                                        .coerceIn(0, ALL_ARK_ASCENDED_OFFICIAL_COLORS.lastIndex)
                                                    selectedArkColorIndex = idx
                                                    userInteractedWithSettings = true
                                                    ArkSeasonalLogoHelper.setArkOfficialCoverColor(
                                                        context,
                                                        ALL_ARK_ASCENDED_OFFICIAL_COLORS[idx]
                                                    )
                                                }
                                            }
                                            .pointerInput(Unit) {
                                                detectHorizontalDragGestures { change, _ ->
                                                    change.consume()
                                                    val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    val idx = (fraction * ALL_ARK_ASCENDED_OFFICIAL_COLORS.lastIndex)
                                                        .roundToInt()
                                                        .coerceIn(0, ALL_ARK_ASCENDED_OFFICIAL_COLORS.lastIndex)
                                                    selectedArkColorIndex = idx
                                                    userInteractedWithSettings = true
                                                    ArkSeasonalLogoHelper.setArkOfficialCoverColor(
                                                        context,
                                                        ALL_ARK_ASCENDED_OFFICIAL_COLORS[idx]
                                                    )
                                                }
                                            }
                                            .testTag("dinodex_ark_official_colors_slider"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.Black.copy(alpha = 0.62f))
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "SLIDE 100 ARK COLORS • #${currentArkColor.colorId} ${currentArkColor.name.uppercase()}",
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 8.sp,
                                                color = Color.White
                                            )
                                        }
                                    }

                                    // Step Next ARK Color ID
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF1F2823))
                                            .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                            .clickable {
                                                userInteractedWithSettings = true
                                                val nextIndex = (selectedArkColorIndex + 1) % ALL_ARK_ASCENDED_OFFICIAL_COLORS.size
                                                selectedArkColorIndex = nextIndex
                                                ArkSeasonalLogoHelper.setArkOfficialCoverColor(
                                                    context,
                                                    ALL_ARK_ASCENDED_OFFICIAL_COLORS[nextIndex]
                                                )
                                            }
                                            .testTag("dinodex_ark_color_next_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Next Official ARK Color",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(5.dp))

                                // 2. Scrollable Quick-Select Chips for All 100 Official ARK: Survival Ascended Colors
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .testTag("dinodex_ark_official_color_chips_row"),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ALL_ARK_ASCENDED_OFFICIAL_COLORS.forEachIndexed { idx, arkColor ->
                                        val isArkSelected = currentSetting == DinodexCoverSeasonSetting.CUSTOM &&
                                                customColorArgb == arkColor.color.toArgb()
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    if (isArkSelected) arkColor.color.copy(alpha = 0.32f)
                                                    else Color(0xFF1A221E)
                                                )
                                                .border(
                                                    width = if (isArkSelected) 1.3.dp else 0.7.dp,
                                                    color = if (isArkSelected) Color.White else arkColor.color.copy(alpha = 0.65f),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    userInteractedWithSettings = true
                                                    selectedArkColorIndex = idx
                                                    ArkSeasonalLogoHelper.setArkOfficialCoverColor(context, arkColor)
                                                }
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                                .testTag("dinodex_ark_color_chip_${arkColor.colorId}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(arkColor.color)
                                                    .border(0.6.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "#${arkColor.colorId} ${arkColor.name}",
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = if (isArkSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                fontSize = 7.5.sp,
                                                color = if (isArkSelected) Color.White else Color(0xFFD0DAD5)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // 3. Fine-Tune 360° Custom Spectrum Hue Bar
                                val spectrumColors = remember {
                                    listOf(
                                        Color(0xFFFF1744),
                                        Color(0xFFFF9100),
                                        Color(0xFFFFEA00),
                                        Color(0xFF00E676),
                                        Color(0xFF00E5FF),
                                        Color(0xFF2979FF),
                                        Color(0xFFD500F9),
                                        Color(0xFFFF1744)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(20.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.horizontalGradient(spectrumColors))
                                        .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                        .pointerInput(Unit) {
                                            detectTapGestures { offset ->
                                                val fraction = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                val hue = fraction * 360f
                                                customHueDegrees = hue
                                                userInteractedWithSettings = true
                                                val newArgb = ArkSeasonalLogoHelper.hueToColorArgb(hue)
                                                ArkSeasonalLogoHelper.setCustomCoverColor(
                                                    context = context,
                                                    colorArgb = newArgb,
                                                    colorName = "Custom Hue ${hue.roundToInt()}°"
                                                )
                                            }
                                        }
                                        .pointerInput(Unit) {
                                            detectHorizontalDragGestures { change, _ ->
                                                change.consume()
                                                val fraction = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                val hue = fraction * 360f
                                                customHueDegrees = hue
                                                userInteractedWithSettings = true
                                                val newArgb = ArkSeasonalLogoHelper.hueToColorArgb(hue)
                                                ArkSeasonalLogoHelper.setCustomCoverColor(
                                                    context = context,
                                                    colorArgb = newArgb,
                                                    colorName = "Custom Hue ${hue.roundToInt()}°"
                                                )
                                            }
                                        }
                                        .testTag("dinodex_custom_spectrum_bar"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.Black.copy(alpha = 0.55f))
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "360° FREE SPECTRUM HUE SLIDER (${customHueDegrees.roundToInt()}°)",
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 7.5.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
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
                            tint = if (isReadyToEnter) activePalette.tekCoreCyanColor else activePalette.leftFacetColor,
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
                        color = if (isReadyToEnter) activePalette.tekCoreCyanColor else activePalette.leftFacetColor
                    )
                }

                Spacer(modifier = Modifier.height(5.dp))

                AnimatedRaptorLoadingTrack(
                    progress = progress,
                    primaryColor = activePalette.leftFacetColor,
                    accentColor = activePalette.tekCoreCyanColor,
                    isReady = isReadyToEnter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("dinodex_progress_bar")
                )

                Spacer(modifier = Modifier.height(8.dp))

                AnimatedVisibility(
                    visible = isReadyToEnter || userInteractedWithSettings,
                    enter = fadeIn(animationSpec = tween(300)),
                    exit = fadeOut(animationSpec = tween(200))
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = activePalette.leftFacetColor,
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
                            tint = activePalette.tekCoreCyanColor.copy(alpha = 0.7f),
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

/**
 * Animated Raptor Loading Track:
 * Replaces static emblems/bars with an articulated running Velociraptor sprinting
 * along the loading bar and snapping at the leading progress beacon.
 */
@Composable
fun AnimatedRaptorLoadingTrack(
    progress: Float,
    primaryColor: Color,
    accentColor: Color,
    isReady: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "RaptorChaseLoop")
    val stridePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RaptorStride"
    )
    val orbPulse by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PreyOrbPulse"
    )

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("animated_raptor_loader")
        ) {
            val w = size.width
            val h = size.height
            val trackHeight = 6.dp.toPx()
            val trackY = h - trackHeight - 2.dp.toPx()
            val clampedProgress = progress.coerceIn(0.03f, 1f)

            // 1. Background progress track
            drawRoundRect(
                color = Color(0xFF1B231D),
                topLeft = Offset(0f, trackY),
                size = Size(w, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )

            // 2. Filled loading progress trail
            val fillWidth = (w * clampedProgress).coerceAtLeast(trackHeight)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.85f), accentColor),
                    startX = 0f,
                    endX = fillWidth
                ),
                topLeft = Offset(0f, trackY),
                size = Size(fillWidth, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )

            // 3. Leading Prey / Loading Spark Orb (the target the Raptor is chasing)
            val orbLeadPx = 12.dp.toPx() * (1f - clampedProgress * 0.45f)
            val orbX = (fillWidth + orbLeadPx).coerceIn(18.dp.toPx(), w - 7.dp.toPx())
            val orbY = trackY - 9.dp.toPx() + sin(stridePhase * 1.5f) * 2.5f
            val orbColor = if (isReady) accentColor else primaryColor

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(orbColor.copy(alpha = 0.75f), Color.Transparent),
                    center = Offset(orbX, orbY),
                    radius = 11.dp.toPx() * orbPulse
                ),
                center = Offset(orbX, orbY),
                radius = 11.dp.toPx() * orbPulse
            )
            drawCircle(
                color = Color.White,
                radius = 3.2.dp.toPx(),
                center = Offset(orbX, orbY)
            )

            // 4. Sprinting Articulated ARK Raptor right behind the target orb
            val unit = (h * 0.032f).coerceAtLeast(0.85f)
            val raptorAnchorX = (orbX - 24f * unit).coerceIn(24f * unit, w - 20f * unit)
            val gallopBounce = abs(sin(stridePhase)) * 2.8f * unit
            val groundY = trackY - 1.dp.toPx()
            val hipX = raptorAnchorX
            val hipY = groundY - 12.5f * unit - gallopBounce

            // Kick-up dust / speed streaks behind Raptor heels
            for (i in 1..3) {
                val streakPhase = ((stridePhase / (2.0 * PI)).toFloat() + i * 0.31f) % 1f
                val sx = hipX - (10f + streakPhase * 22f) * unit
                val sy = groundY - (2f + (i % 2) * 3f) * unit
                if (sx > 2f) {
                    drawLine(
                        color = accentColor.copy(alpha = (1f - streakPhase) * 0.65f),
                        start = Offset(sx, sy),
                        end = Offset((sx - 6f * unit).coerceAtLeast(0f), sy),
                        strokeWidth = 1.6f * unit,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Far leg (back stride)
            val legBAngle = sin(stridePhase + PI.toFloat()) * 0.72f
            val kneeBX = hipX + sin(legBAngle) * 6.5f * unit - 1f * unit
            val kneeBY = hipY + cos(legBAngle) * 6.2f * unit
            val footBX = kneeBX + sin(legBAngle - 0.55f) * 6.5f * unit
            val footBY = (kneeBY + cos(legBAngle - 0.55f) * 6.0f * unit).coerceAtMost(groundY)
            val farColor = primaryColor.copy(alpha = 0.65f)
            drawLine(farColor, Offset(hipX, hipY), Offset(kneeBX, kneeBY), strokeWidth = 2.4f * unit, cap = StrokeCap.Round)
            drawLine(farColor, Offset(kneeBX, kneeBY), Offset(footBX, footBY), strokeWidth = 1.9f * unit, cap = StrokeCap.Round)
            drawLine(accentColor.copy(alpha = 0.7f), Offset(footBX, footBY), Offset(footBX + 2.8f * unit, footBY - 1.4f * unit), strokeWidth = 1.6f * unit, cap = StrokeCap.Round)

            // Flowing tail (sinusoidal whip)
            val tailWag = sin(stridePhase) * 2.5f * unit
            val tailPath = Path().apply {
                moveTo(hipX - 2f * unit, hipY - 1.5f * unit)
                quadraticTo(
                    hipX - 12f * unit,
                    hipY - 5.5f * unit + tailWag,
                    hipX - 22f * unit,
                    hipY - 3.5f * unit - tailWag * 0.7f
                )
                quadraticTo(
                    hipX - 13f * unit,
                    hipY - 1.0f * unit + tailWag * 0.5f,
                    hipX - 1.5f * unit,
                    hipY + 2.0f * unit
                )
                close()
            }
            drawPath(tailPath, color = primaryColor)

            // Tail feathers / dorsal crest spikes
            for (f in 0..2) {
                val fx = hipX - (15f + f * 2.3f) * unit
                val fy = hipY - (4.2f - f * 0.4f) * unit
                drawLine(
                    color = accentColor,
                    start = Offset(fx, fy),
                    end = Offset(fx - 3f * unit, fy - 2.6f * unit),
                    strokeWidth = 1.3f * unit,
                    cap = StrokeCap.Round
                )
            }

            // Sleek torso & hunched forward chest
            val chestX = hipX + 7.5f * unit
            val chestY = hipY - 2.8f * unit
            val bodyPath = Path().apply {
                moveTo(hipX - 3f * unit, hipY + 1.5f * unit)
                quadraticTo(hipX + 2.5f * unit, hipY - 5.5f * unit, chestX + 2f * unit, chestY - 2.5f * unit)
                quadraticTo(chestX + 2.5f * unit, chestY + 2.5f * unit, hipX + 1.5f * unit, hipY + 2.8f * unit)
                close()
            }
            drawPath(bodyPath, color = primaryColor)

            // Neck & head lunging forward
            val headX = chestX + 6.5f * unit
            val headY = chestY - 5.0f * unit
            val neckPath = Path().apply {
                moveTo(chestX - 1f * unit, chestY - 2.2f * unit)
                lineTo(headX - 2.5f * unit, headY - 1.2f * unit)
                lineTo(headX - 0.5f * unit, headY + 2.5f * unit)
                lineTo(chestX + 1.8f * unit, chestY + 2.2f * unit)
                close()
            }
            drawPath(neckPath, color = primaryColor)

            // Snapping Raptor Upper Snout + Crown Feathers
            val jawSnap = ((sin(stridePhase * 1.5f) + 1f) * 0.5f) * 2.2f * unit
            val headPath = Path().apply {
                moveTo(headX - 3.5f * unit, headY - 1.5f * unit)
                lineTo(headX + 2.5f * unit, headY - 2.8f * unit)
                lineTo(headX + 8.5f * unit, headY - 0.6f * unit)
                lineTo(headX + 6.8f * unit, headY + 1.0f * unit)
                lineTo(headX - 1.2f * unit, headY + 1.2f * unit)
                close()
            }
            drawPath(headPath, color = primaryColor)

            // Lower mandible snapping open/closed
            drawLine(
                color = accentColor,
                start = Offset(headX - 1f * unit, headY + 1.4f * unit),
                end = Offset(headX + 6.5f * unit, headY + 1.6f * unit + jawSnap),
                strokeWidth = 1.6f * unit,
                cap = StrokeCap.Round
            )

            // Crown feathers & glowing Raptor eye
            drawLine(
                color = accentColor,
                start = Offset(headX - 1.5f * unit, headY - 2.0f * unit),
                end = Offset(headX - 4.8f * unit, headY - 4.5f * unit),
                strokeWidth = 1.5f * unit,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color.White,
                radius = 1.15f * unit,
                center = Offset(headX + 2.0f * unit, headY - 0.8f * unit)
            )

            // Forearm claw reaching forward
            drawLine(
                color = accentColor,
                start = Offset(chestX + 1.0f * unit, chestY + 1.2f * unit),
                end = Offset(chestX + 4.8f * unit, chestY + 3.4f * unit),
                strokeWidth = 1.5f * unit,
                cap = StrokeCap.Round
            )

            // Near leg (front stride + sickle claw)
            val legAAngle = sin(stridePhase) * 0.78f
            val kneeAX = hipX + sin(legAAngle) * 6.8f * unit
            val kneeAY = hipY + cos(legAAngle) * 6.4f * unit
            val footAX = kneeAX + sin(legAAngle - 0.52f) * 6.6f * unit
            val footAY = (kneeAY + cos(legAAngle - 0.52f) * 6.2f * unit).coerceAtMost(groundY)
            drawLine(accentColor, Offset(hipX, hipY), Offset(kneeAX, kneeAY), strokeWidth = 2.6f * unit, cap = StrokeCap.Round)
            drawLine(accentColor, Offset(kneeAX, kneeAY), Offset(footAX, footAY), strokeWidth = 2.1f * unit, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(footAX, footAY), Offset(footAX + 3.0f * unit, footAY - 1.6f * unit), strokeWidth = 1.7f * unit, cap = StrokeCap.Round)
        }
    }
}
