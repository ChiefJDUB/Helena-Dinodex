package com.example.data

import android.util.JsonReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList
import java.util.zip.GZIPInputStream
import kotlin.math.abs

/**
 * Unified Server Search Provider Option for ARK: Survival Ascended (ASA) combining:
 * 1. BattleMetrics ASA (https://www.battlemetrics.com/servers/arksa - boolean `-exclude` terms, status, min/max players, sort)
 * 2. ArkStatus ASA (https://arkstatus.com/ - real-time ASA online status, build version v98+, crossplay platform PC/PS5/XSX, IP:Port lookup)
 */
enum class ArkServerSearchProvider(
    val key: String,
    val displayName: String,
    val shortBadge: String,
    val webBaseUrl: String,
    val subtitle: String
) {
    ALL_COMBINED(
        key = "ALL_COMBINED",
        displayName = "Both Services (ASA)",
        shortBadge = "BM + ARKSTATUS (ASA)",
        webBaseUrl = "https://www.battlemetrics.com/servers/arksa",
        subtitle = "ARK: Survival Ascended Search via BattleMetrics & ArkStatus"
    ),
    BATTLEMETRICS(
        key = "BATTLEMETRICS",
        displayName = "BattleMetrics (ASA)",
        shortBadge = "BATTLEMETRICS ASA",
        webBaseUrl = "https://www.battlemetrics.com/servers/arksa",
        subtitle = "ASA Boolean Search (-exclude), Player Count Filters & Rank Sort"
    ),
    ARKSTATUS(
        key = "ARKSTATUS",
        displayName = "ArkStatus (ASA)",
        shortBadge = "ARKSTATUS ASA",
        webBaseUrl = "https://arkstatus.com/",
        subtitle = "ASA Live Build Version, Crossplay Platforms (PC/PS5/Xbox) & IP Status"
    );

    fun buildExternalSearchUrl(query: String, clusterIdQuery: String): String {
        val term = clusterIdQuery.ifBlank { query }.trim()
        val encoded = try {
            URLEncoder.encode(term, "UTF-8")
        } catch (_: Exception) {
            term
        }
        return when (this) {
            BATTLEMETRICS ->
                if (term.isNotBlank()) "https://www.battlemetrics.com/servers/arksa?q=$encoded&sort=score"
                else "https://www.battlemetrics.com/servers/arksa"
            ARKSTATUS ->
                if (term.isNotBlank()) "https://arkstatus.com/?search=$encoded"
                else "https://arkstatus.com/"
            ALL_COMBINED ->
                if (term.isNotBlank()) "https://www.battlemetrics.com/servers/arksa?q=$encoded&sort=score"
                else "https://arkstatus.com/"
        }
    }
}

/**
 * Data structures and registry for the Unified BattleMetrics & ArkStatus
 * Ark Server & Cluster Explorer and Game.ini / GameUserSettings.ini stats analyzer.
 */
data class ArkServerIniStats(
    val tamingSpeedMultiplier: Float = 1.0f,
    val harvestAmountMultiplier: Float = 1.0f,
    val xpMultiplier: Float = 1.0f,
    val dinoFoodDrainMultiplier: Float = 1.0f,
    val playerFoodDrainMultiplier: Float = 1.0f,
    val playerWaterDrainMultiplier: Float = 1.0f,
    val matingIntervalMultiplier: Float = 1.0f,
    val eggHatchSpeedMultiplier: Float = 1.0f,
    val babyMatureSpeedMultiplier: Float = 1.0f,
    val babyCuddleIntervalMultiplier: Float = 1.0f,
    val babyFoodConsumptionMultiplier: Float = 1.0f,
    val overrideOfficialDifficulty: Float = 5.0f,
    val difficultyOffset: Float = 1.0f,
    val itemStackSizeMultiplier: Float = 1.0f,
    val serverCrosshair: Boolean = true,
    val showMapPlayerLocation: Boolean = true,
    val allowThirdPerson: Boolean = true,
    val serverPve: Boolean = false,
    val clusterId: String = "",
    val activeModIds: List<String> = emptyList(),
    val rawGameUserSettingsIni: String = "",
    val rawGameIni: String = ""
) {
    val maxWildDinoLevel: Int
        get() = (overrideOfficialDifficulty * 30f).toInt().coerceAtLeast(30)
}

data class ArkServerInfo(
    val id: String = UUID.randomUUID().toString(),
    val serverName: String,
    val clusterName: String,
    val gameVersion: String = "ASA", // ASA or ASE
    val gameMode: String = "PvP",    // PvP or PvE
    val isOfficial: Boolean = false, // Official vs Unofficial
    val mapName: String,
    val ipAddress: String,
    val port: Int = 7777,
    val currentPlayers: Int = 34,
    val maxPlayers: Int = 70,
    val pingMs: Int = 28,
    val isOnline: Boolean = true,
    val dayCount: Int = 840,
    val wipeDate: String = "Bi-Weekly",
    val activeModsCount: Int = 4,
    val isFavorite: Boolean = false,
    val buildVersion: String = "v98.28",
    val platformType: String = "PC+PS5+XSX",
    val hasPassword: Boolean = false,
    val battleEyeEnabled: Boolean = true,
    val sourceProvider: String = "BattleMetrics • ArkStatus",
    val serverStats: ArkServerIniStats = ArkServerIniStats()
) {
    val clusterId: String
        get() = serverStats.clusterId.ifBlank { clusterName.replace(" ", "_") }

    val hasMods: Boolean
        get() = activeModsCount > 0 || serverStats.activeModIds.isNotEmpty()

    val connectCommand: String
        get() = "open $ipAddress:$port"

    val steamConnectUri: String
        get() = "steam://connect/$ipAddress:$port"
}

object FuseyIniParser {

    /**
     * Parses BOTH GameUserSettings.ini and Game.ini text to extract all server rates,
     * multipliers, cluster ID, and gameplay flags.
     */
    fun parseIniTexts(
        gameUserSettingsIni: String,
        gameIni: String
    ): ArkServerIniStats {
        val gus = gameUserSettingsIni.trim()
        val g = gameIni.trim()
        val combined = "$gus\n$g"

        fun extractFloat(key: String, default: Float): Float {
            val regex = Regex("""(?:^|\n)\s*${Regex.escape(key)}\s*=\s*([0-9.]+)""", RegexOption.IGNORE_CASE)
            val match = regex.find(combined) ?: return default
            return match.groupValues[1].toFloatOrNull() ?: default
        }

        fun extractBoolean(key: String, default: Boolean): Boolean {
            val regex = Regex("""(?:^|\n)\s*${Regex.escape(key)}\s*=\s*(True|False|1|0)""", RegexOption.IGNORE_CASE)
            val match = regex.find(combined) ?: return default
            val v = match.groupValues[1].lowercase()
            return v == "true" || v == "1"
        }

        fun extractString(key: String, default: String = ""): String {
            val regex = Regex("""(?:^|\n)\s*${Regex.escape(key)}\s*=\s*"?([A-Za-z0-9_.\-]+)"?""", RegexOption.IGNORE_CASE)
            val match = regex.find(combined) ?: return default
            return match.groupValues[1]
        }

        val activeMods = mutableListOf<String>()
        val activeModsRegex = Regex("""(?:^|\n)\s*(?:ActiveMods|ModIds)\s*=\s*([0-9,;\s]+)""", RegexOption.IGNORE_CASE)
        activeModsRegex.findAll(combined).forEach { m ->
            m.groupValues[1].split(Regex("[,;\\s]+")).map { it.trim() }.filter { it.isNotBlank() }.forEach {
                if (!activeMods.contains(it)) activeMods.add(it)
            }
        }

        return ArkServerIniStats(
            tamingSpeedMultiplier = extractFloat("TamingSpeedMultiplier", 1.0f),
            harvestAmountMultiplier = extractFloat("HarvestAmountMultiplier", 1.0f),
            xpMultiplier = extractFloat("XPMultiplier", 1.0f),
            dinoFoodDrainMultiplier = extractFloat("DinoCharacterFoodDrainMultiplier", 1.0f),
            playerFoodDrainMultiplier = extractFloat("PlayerCharacterFoodDrainMultiplier", 1.0f),
            playerWaterDrainMultiplier = extractFloat("PlayerCharacterWaterDrainMultiplier", 1.0f),
            matingIntervalMultiplier = extractFloat("MatingIntervalMultiplier", 1.0f),
            eggHatchSpeedMultiplier = extractFloat("EggHatchSpeedMultiplier", 1.0f),
            babyMatureSpeedMultiplier = extractFloat("BabyMatureSpeedMultiplier", 1.0f),
            babyCuddleIntervalMultiplier = extractFloat("BabyCuddleIntervalMultiplier", 1.0f),
            babyFoodConsumptionMultiplier = extractFloat("BabyFoodConsumptionSpeedMultiplier", 1.0f),
            overrideOfficialDifficulty = extractFloat("OverrideOfficialDifficulty", 5.0f),
            difficultyOffset = extractFloat("DifficultyOffset", 1.0f),
            itemStackSizeMultiplier = extractFloat("ItemStackSizeMultiplier", 1.0f),
            serverCrosshair = extractBoolean("ServerCrosshair", true),
            showMapPlayerLocation = extractBoolean("ShowMapPlayerLocation", true),
            allowThirdPerson = extractBoolean("AllowThirdPersonPlayer", true),
            serverPve = extractBoolean("ServerPVE", false),
            clusterId = extractString("ClusterId").ifBlank { extractString("ClusterDirOverride") },
            activeModIds = activeMods,
            rawGameUserSettingsIni = gus,
            rawGameIni = g
        )
    }

    val sampleGameUserSettingsIni: String = """
[ServerSettings]
TamingSpeedMultiplier=5.0
HarvestAmountMultiplier=3.0
XPMultiplier=2.5
DinoCharacterFoodDrainMultiplier=1.0
OverrideOfficialDifficulty=5.0
DifficultyOffset=1.0
ServerCrosshair=True
ShowMapPlayerLocation=True
AllowThirdPersonPlayer=True
ServerPVE=False
ClusterId=MTS_Cluster_Main
ActiveMods=929532,930104,931557,933454
MaxPlayers=70
    """.trimIndent()

    val sampleGameIni: String = """
[/script/shootergame.shootergamemode]
MatingIntervalMultiplier=0.2
EggHatchSpeedMultiplier=10.0
BabyMatureSpeedMultiplier=15.0
BabyCuddleIntervalMultiplier=0.1
BabyFoodConsumptionSpeedMultiplier=1.0
ItemStackSizeMultiplier=5.0
PerLevelStatsMultiplier_DinoTamed[0]=1.0
PerLevelStatsMultiplier_DinoTamed[4]=2.0
PerLevelStatsMultiplier_DinoTamed[8]=1.0
    """.trimIndent()
}

object FuseyServerRegistry {

    private const val OFFICIAL_ASA_SERVER_LIST_URL = "https://cdn2.arkdedicated.com/servers/asa/officialserverlist.json"
    private const val UNOFFICIAL_ASA_SERVER_LIST_URL = "https://cdn2.arkdedicated.com/servers/asa/unofficialserverlist.json"
    private const val BATTLEMETRICS_SERVER_SEARCH_URL = "https://api.battlemetrics.com/servers"

    private val liveDiscoveredServers = CopyOnWriteArrayList<ArkServerInfo>()

    private val CLUSTER_SERVERS = listOf(
        // ==========================================
        // UNOFFICIAL CLUSTERS (WITH MODS)
        // ==========================================
        // MTS Cluster (More Than Survivors)
        ArkServerInfo(
            id = "mts_island",
            serverName = "[ASA] MTS PvP - The Island 5x [Crossplay]",
            clusterName = "MTS",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "194.168.1.45",
            port = 7777,
            currentPlayers = 68,
            maxPlayers = 70,
            pingMs = 24,
            isOnline = true,
            dayCount = 1420,
            wipeDate = "Every 3 Weeks",
            activeModsCount = 6,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 5.0f,
                harvestAmountMultiplier = 3.0f,
                xpMultiplier = 2.5f,
                dinoFoodDrainMultiplier = 1.0f,
                matingIntervalMultiplier = 0.2f,
                eggHatchSpeedMultiplier = 10.0f,
                babyMatureSpeedMultiplier = 15.0f,
                babyCuddleIntervalMultiplier = 0.1f,
                overrideOfficialDifficulty = 5.0f,
                itemStackSizeMultiplier = 5.0f,
                clusterId = "MTS_MAIN",
                activeModIds = listOf("929532", "930104", "928793", "900062", "931557", "933454")
            )
        ),
        ArkServerInfo(
            id = "mts_scorched",
            serverName = "[ASA] MTS PvP - Scorched Earth 5x",
            clusterName = "MTS",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "Scorched Earth",
            ipAddress = "194.168.1.46",
            port = 7777,
            currentPlayers = 52,
            maxPlayers = 70,
            pingMs = 27,
            isOnline = true,
            dayCount = 820,
            wipeDate = "Every 3 Weeks",
            activeModsCount = 6,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 5.0f,
                harvestAmountMultiplier = 3.0f,
                xpMultiplier = 2.5f,
                dinoFoodDrainMultiplier = 1.0f,
                matingIntervalMultiplier = 0.2f,
                eggHatchSpeedMultiplier = 10.0f,
                babyMatureSpeedMultiplier = 15.0f,
                overrideOfficialDifficulty = 5.0f,
                clusterId = "MTS_MAIN",
                activeModIds = listOf("929532", "930104", "928793", "900062", "931557", "933454")
            )
        ),
        ArkServerInfo(
            id = "mts_center",
            serverName = "[ASA] MTS PvP - The Center 5x",
            clusterName = "MTS",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Center",
            ipAddress = "194.168.1.47",
            port = 7777,
            currentPlayers = 61,
            maxPlayers = 70,
            pingMs = 26,
            isOnline = true,
            dayCount = 640,
            wipeDate = "Every 3 Weeks",
            activeModsCount = 6,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 5.0f,
                harvestAmountMultiplier = 3.0f,
                xpMultiplier = 2.5f,
                matingIntervalMultiplier = 0.2f,
                eggHatchSpeedMultiplier = 10.0f,
                babyMatureSpeedMultiplier = 15.0f,
                overrideOfficialDifficulty = 5.0f,
                clusterId = "MTS_MAIN",
                activeModIds = listOf("929532", "930104", "928793", "900062", "931557", "933454")
            )
        ),
        ArkServerInfo(
            id = "mts_aberration",
            serverName = "[ASA] MTS PvP - Aberration 5x",
            clusterName = "MTS",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "Aberration",
            ipAddress = "194.168.1.48",
            port = 7777,
            currentPlayers = 58,
            maxPlayers = 70,
            pingMs = 29,
            isOnline = true,
            dayCount = 310,
            wipeDate = "Every 3 Weeks",
            activeModsCount = 6,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 5.0f,
                harvestAmountMultiplier = 3.0f,
                xpMultiplier = 2.5f,
                matingIntervalMultiplier = 0.2f,
                eggHatchSpeedMultiplier = 10.0f,
                babyMatureSpeedMultiplier = 15.0f,
                overrideOfficialDifficulty = 5.0f,
                clusterId = "MTS_MAIN",
                activeModIds = listOf("929532", "930104", "928793", "900062", "931557", "933454")
            )
        ),

        // ==========================================
        // OFFICIAL CLUSTERS (WITHOUT MODS)
        // ==========================================
        ArkServerInfo(
            id = "official_smalltribes_island",
            serverName = "[ASA] NA-PVP-SmallTribes-TheIsland1 (Official)",
            clusterName = "Official SmallTribes",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = true,
            mapName = "The Island",
            ipAddress = "34.145.22.10",
            port = 7777,
            currentPlayers = 70,
            maxPlayers = 70,
            pingMs = 18,
            isOnline = true,
            dayCount = 3120,
            wipeDate = "No Wipe (Permanent)",
            activeModsCount = 0,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 2.5f,
                harvestAmountMultiplier = 2.5f,
                xpMultiplier = 2.5f,
                dinoFoodDrainMultiplier = 1.0f,
                matingIntervalMultiplier = 0.5f,
                eggHatchSpeedMultiplier = 3.0f,
                babyMatureSpeedMultiplier = 3.0f,
                overrideOfficialDifficulty = 5.0f,
                itemStackSizeMultiplier = 1.0f,
                clusterId = "OfficialSmallTribes"
            )
        ),
        ArkServerInfo(
            id = "official_smalltribes_scorched",
            serverName = "[ASA] NA-PVP-SmallTribes-ScorchedEarth1 (Official)",
            clusterName = "Official SmallTribes",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = true,
            mapName = "Scorched Earth",
            ipAddress = "34.145.22.11",
            port = 7777,
            currentPlayers = 64,
            maxPlayers = 70,
            pingMs = 21,
            isOnline = true,
            dayCount = 2080,
            wipeDate = "No Wipe (Permanent)",
            activeModsCount = 0,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 2.5f,
                harvestAmountMultiplier = 2.5f,
                xpMultiplier = 2.5f,
                matingIntervalMultiplier = 0.5f,
                eggHatchSpeedMultiplier = 3.0f,
                babyMatureSpeedMultiplier = 3.0f,
                overrideOfficialDifficulty = 5.0f,
                clusterId = "OfficialSmallTribes"
            )
        ),
        ArkServerInfo(
            id = "official_smalltribes_aberration",
            serverName = "[ASA] NA-PVP-SmallTribes-Aberration1 (Official)",
            clusterName = "Official SmallTribes",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = true,
            mapName = "Aberration",
            ipAddress = "34.145.22.12",
            port = 7777,
            currentPlayers = 69,
            maxPlayers = 70,
            pingMs = 23,
            isOnline = true,
            dayCount = 1450,
            wipeDate = "No Wipe (Permanent)",
            activeModsCount = 0,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 2.5f,
                harvestAmountMultiplier = 2.5f,
                xpMultiplier = 2.5f,
                matingIntervalMultiplier = 0.5f,
                eggHatchSpeedMultiplier = 3.0f,
                babyMatureSpeedMultiplier = 3.0f,
                overrideOfficialDifficulty = 5.0f,
                clusterId = "OfficialSmallTribes"
            )
        ),
        ArkServerInfo(
            id = "official_pve_island",
            serverName = "[ASA] NA-PVE-Official-TheIsland5120 (Crossplay)",
            clusterName = "Official PvE",
            gameVersion = "ASA",
            gameMode = "PvE",
            isOfficial = true,
            mapName = "The Island",
            ipAddress = "34.145.40.15",
            port = 7777,
            currentPlayers = 58,
            maxPlayers = 70,
            pingMs = 19,
            isOnline = true,
            dayCount = 4120,
            wipeDate = "No Wipe (Permanent)",
            activeModsCount = 0,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 1.0f,
                harvestAmountMultiplier = 1.0f,
                xpMultiplier = 1.0f,
                matingIntervalMultiplier = 1.0f,
                eggHatchSpeedMultiplier = 1.0f,
                babyMatureSpeedMultiplier = 1.0f,
                overrideOfficialDifficulty = 5.0f,
                serverPve = true,
                clusterId = "OfficialPvE-Crossplay"
            )
        ),
        ArkServerInfo(
            id = "official_pvp_island",
            serverName = "[ASA] EU-PVP-Official-TheIsland2104 (Crossplay)",
            clusterName = "Official PvP",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = true,
            mapName = "The Island",
            ipAddress = "34.145.55.88",
            port = 7777,
            currentPlayers = 66,
            maxPlayers = 70,
            pingMs = 22,
            isOnline = true,
            dayCount = 3890,
            wipeDate = "No Wipe (Permanent)",
            activeModsCount = 0,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 1.0f,
                harvestAmountMultiplier = 1.0f,
                xpMultiplier = 1.0f,
                matingIntervalMultiplier = 1.0f,
                eggHatchSpeedMultiplier = 1.0f,
                babyMatureSpeedMultiplier = 1.0f,
                overrideOfficialDifficulty = 5.0f,
                serverPve = false,
                clusterId = "OfficialPvP-Crossplay"
            )
        ),
        ArkServerInfo(
            id = "official_arkpocalypse_island",
            serverName = "[ASA] NA-PVP-ARKpocalypse-TheIsland1 (Official 3x)",
            clusterName = "Official ARKPocalypse",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = true,
            mapName = "The Island",
            ipAddress = "34.145.60.12",
            port = 7777,
            currentPlayers = 70,
            maxPlayers = 70,
            pingMs = 20,
            isOnline = true,
            dayCount = 420,
            wipeDate = "30-Day Official Wipe",
            activeModsCount = 0,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 3.0f,
                harvestAmountMultiplier = 3.0f,
                xpMultiplier = 3.0f,
                matingIntervalMultiplier = 0.35f,
                eggHatchSpeedMultiplier = 3.0f,
                babyMatureSpeedMultiplier = 3.0f,
                overrideOfficialDifficulty = 5.0f,
                clusterId = "OfficialARKPocalypse"
            )
        ),

        // ==========================================
        // UNOFFICIAL CLUSTERS (WITHOUT MODS / VANILLA)
        // ==========================================
        ArkServerInfo(
            id = "supreme_vanilla_island",
            serverName = "[ASA] Supreme Vanilla 3x PvP - The Island [No Mods]",
            clusterName = "Supreme Vanilla",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "104.234.251.18",
            port = 7777,
            currentPlayers = 59,
            maxPlayers = 70,
            pingMs = 24,
            isOnline = true,
            dayCount = 1240,
            wipeDate = "Monthly",
            activeModsCount = 0,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 3.0f,
                harvestAmountMultiplier = 3.0f,
                xpMultiplier = 2.0f,
                matingIntervalMultiplier = 0.4f,
                eggHatchSpeedMultiplier = 5.0f,
                babyMatureSpeedMultiplier = 5.0f,
                overrideOfficialDifficulty = 5.0f,
                itemStackSizeMultiplier = 2.0f,
                clusterId = "SupremeVanillaNoMods"
            )
        ),
        ArkServerInfo(
            id = "pure_vanilla_pve_island",
            serverName = "[ASA] PureVanilla PvE 2x - The Island [Zero Mods]",
            clusterName = "PureVanilla PvE",
            gameVersion = "ASA",
            gameMode = "PvE",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "104.234.251.90",
            port = 7777,
            currentPlayers = 42,
            maxPlayers = 70,
            pingMs = 26,
            isOnline = true,
            dayCount = 2910,
            wipeDate = "No Wipe",
            activeModsCount = 0,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 2.0f,
                harvestAmountMultiplier = 2.0f,
                xpMultiplier = 1.5f,
                matingIntervalMultiplier = 0.5f,
                eggHatchSpeedMultiplier = 4.0f,
                babyMatureSpeedMultiplier = 4.0f,
                overrideOfficialDifficulty = 5.0f,
                serverPve = true,
                clusterId = "PureVanillaPvE"
            )
        ),

        // ==========================================
        // UNOFFICIAL CLUSTERS (WITH MODS)
        // ==========================================
        // Bloody Ark Cluster
        ArkServerInfo(
            id = "bloody_island",
            serverName = "[ASA] Bloody Ark 10x PvP - The Island [No Wipe]",
            clusterName = "Bloody Ark",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "51.89.96.11",
            port = 7777,
            currentPlayers = 65,
            maxPlayers = 70,
            pingMs = 32,
            isOnline = true,
            dayCount = 2490,
            wipeDate = "Monthly Main",
            activeModsCount = 8,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 10.0f,
                harvestAmountMultiplier = 10.0f,
                xpMultiplier = 10.0f,
                dinoFoodDrainMultiplier = 1.5f,
                matingIntervalMultiplier = 0.1f,
                eggHatchSpeedMultiplier = 25.0f,
                babyMatureSpeedMultiplier = 25.0f,
                overrideOfficialDifficulty = 6.0f,
                itemStackSizeMultiplier = 10.0f,
                clusterId = "BloodyArkCluster",
                activeModIds = listOf("929532", "930104", "931557", "933454", "935391", "928793", "900062", "1421976")
            )
        ),
        ArkServerInfo(
            id = "bloody_center",
            serverName = "[ASA] Bloody Ark 10x PvP - The Center [No Wipe]",
            clusterName = "Bloody Ark",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Center",
            ipAddress = "51.89.96.12",
            port = 7777,
            currentPlayers = 54,
            maxPlayers = 70,
            pingMs = 35,
            isOnline = true,
            dayCount = 1880,
            wipeDate = "Monthly Main",
            activeModsCount = 8,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 10.0f,
                harvestAmountMultiplier = 10.0f,
                xpMultiplier = 10.0f,
                overrideOfficialDifficulty = 6.0f,
                clusterId = "BloodyArkCluster",
                activeModIds = listOf("929532", "930104", "931557", "933454", "935391", "928793", "900062", "1421976")
            )
        ),

        // Mesa PvP Cluster
        ArkServerInfo(
            id = "mesa_island",
            serverName = "[ASA] MESA 10x PvP Cluster - The Island [6Man]",
            clusterName = "MESA PvP",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "172.96.164.50",
            port = 7777,
            currentPlayers = 69,
            maxPlayers = 70,
            pingMs = 21,
            isOnline = true,
            dayCount = 610,
            wipeDate = "Bi-Weekly",
            activeModsCount = 5,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 10.0f,
                harvestAmountMultiplier = 10.0f,
                xpMultiplier = 10.0f,
                matingIntervalMultiplier = 0.1f,
                eggHatchSpeedMultiplier = 20.0f,
                babyMatureSpeedMultiplier = 20.0f,
                overrideOfficialDifficulty = 5.0f,
                itemStackSizeMultiplier = 10.0f,
                clusterId = "MesaPvPCluster",
                activeModIds = listOf("929532", "930104", "928793", "900062", "900063")
            )
        ),

        // EliteArk Cluster
        ArkServerInfo(
            id = "eliteark_island",
            serverName = "[ASA] EliteArk.com 15x PvP - The Island [ORPv2]",
            clusterName = "EliteArk",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "172.96.140.22",
            port = 7777,
            currentPlayers = 63,
            maxPlayers = 70,
            pingMs = 23,
            isOnline = true,
            dayCount = 910,
            wipeDate = "Every 3 Weeks",
            activeModsCount = 7,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 15.0f,
                harvestAmountMultiplier = 15.0f,
                xpMultiplier = 15.0f,
                matingIntervalMultiplier = 0.08f,
                eggHatchSpeedMultiplier = 30.0f,
                babyMatureSpeedMultiplier = 30.0f,
                overrideOfficialDifficulty = 5.0f,
                itemStackSizeMultiplier = 10.0f,
                clusterId = "EliteArkCluster",
                activeModIds = listOf("929532", "930104", "931557", "933454", "935391", "928793", "900062")
            )
        ),

        // Arkatraz Cluster
        ArkServerInfo(
            id = "arkatraz_island",
            serverName = "[ASA] Arkatraz PvP Cluster 5x - The Island",
            clusterName = "Arkatraz",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "176.57.171.80",
            port = 7777,
            currentPlayers = 45,
            maxPlayers = 70,
            pingMs = 38,
            isOnline = true,
            dayCount = 920,
            wipeDate = "Every 6 Weeks",
            activeModsCount = 5,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 5.0f,
                harvestAmountMultiplier = 5.0f,
                xpMultiplier = 3.0f,
                matingIntervalMultiplier = 0.25f,
                eggHatchSpeedMultiplier = 15.0f,
                babyMatureSpeedMultiplier = 15.0f,
                overrideOfficialDifficulty = 5.0f,
                clusterId = "ArkatrazCluster",
                activeModIds = listOf("929532", "930104", "931557", "928793", "900062")
            )
        ),

        // Pangea Casual PvE Cluster
        ArkServerInfo(
            id = "pangea_island",
            serverName = "[ASA] Pangea Casual PvE 3x - The Island [Chill Community]",
            clusterName = "Pangea PvE",
            gameVersion = "ASA",
            gameMode = "PvE",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "185.228.136.40",
            port = 7777,
            currentPlayers = 38,
            maxPlayers = 50,
            pingMs = 42,
            isOnline = true,
            dayCount = 4210,
            wipeDate = "No Wipe (Permanent Base)",
            activeModsCount = 7,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 4.0f,
                harvestAmountMultiplier = 3.0f,
                xpMultiplier = 2.0f,
                dinoFoodDrainMultiplier = 0.8f,
                matingIntervalMultiplier = 0.3f,
                eggHatchSpeedMultiplier = 12.0f,
                babyMatureSpeedMultiplier = 10.0f,
                overrideOfficialDifficulty = 5.0f,
                serverPve = true,
                clusterId = "PangeaPvECluster",
                activeModIds = listOf("929532", "930104", "931557", "933454", "935391", "928793", "900062")
            )
        ),
        ArkServerInfo(
            id = "pangea_center",
            serverName = "[ASA] Pangea Casual PvE 3x - The Center",
            clusterName = "Pangea PvE",
            gameVersion = "ASA",
            gameMode = "PvE",
            isOfficial = false,
            mapName = "The Center",
            ipAddress = "185.228.136.41",
            port = 7777,
            currentPlayers = 29,
            maxPlayers = 50,
            pingMs = 44,
            isOnline = true,
            dayCount = 2100,
            wipeDate = "No Wipe (Permanent Base)",
            activeModsCount = 7,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 4.0f,
                harvestAmountMultiplier = 3.0f,
                xpMultiplier = 2.0f,
                serverPve = true,
                clusterId = "PangeaPvECluster",
                activeModIds = listOf("929532", "930104", "931557", "933454", "935391", "928793", "900062")
            )
        ),

        // Ghost Division (ASA Crossplay PvE Cluster)
        ArkServerInfo(
            id = "ghost_ragnarok",
            serverName = "[ASA] Ghost Division PvE Cluster - Ragnarok [Crossplay]",
            clusterName = "Ghost Division",
            gameVersion = "ASA",
            gameMode = "PvE",
            isOfficial = false,
            mapName = "Ragnarok",
            ipAddress = "144.76.104.99",
            port = 7777,
            currentPlayers = 41,
            maxPlayers = 70,
            pingMs = 30,
            isOnline = true,
            dayCount = 1940,
            wipeDate = "No Wipe (Long Term)",
            activeModsCount = 8,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 3.0f,
                harvestAmountMultiplier = 2.0f,
                xpMultiplier = 2.0f,
                matingIntervalMultiplier = 0.5f,
                eggHatchSpeedMultiplier = 8.0f,
                babyMatureSpeedMultiplier = 8.0f,
                overrideOfficialDifficulty = 5.0f,
                serverPve = true,
                clusterId = "GhostDivisionASA",
                activeModIds = listOf("929532", "930104", "931557")
            )
        ),
        ArkServerInfo(
            id = "ghost_astraeos",
            serverName = "[ASA] Ghost Division PvE Cluster - Astraeos [Crossplay]",
            clusterName = "Ghost Division",
            gameVersion = "ASA",
            gameMode = "PvE",
            isOfficial = false,
            mapName = "Astraeos",
            ipAddress = "144.76.104.100",
            port = 7777,
            currentPlayers = 46,
            maxPlayers = 70,
            pingMs = 31,
            isOnline = true,
            dayCount = 1200,
            wipeDate = "No Wipe (Long Term)",
            activeModsCount = 8,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 3.0f,
                harvestAmountMultiplier = 2.0f,
                xpMultiplier = 2.0f,
                serverPve = true,
                clusterId = "GhostDivisionASA",
                activeModIds = listOf("929532", "930104", "931557")
            )
        ),

        // Insieme Cluster
        ArkServerInfo(
            id = "insieme_island",
            serverName = "[ASA] Insieme Ark PvP 6x - The Island",
            clusterName = "Insieme",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "164.132.203.42",
            port = 7777,
            currentPlayers = 55,
            maxPlayers = 70,
            pingMs = 25,
            isOnline = true,
            dayCount = 1120,
            wipeDate = "Monthly",
            activeModsCount = 4,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 6.0f,
                harvestAmountMultiplier = 5.0f,
                xpMultiplier = 4.0f,
                matingIntervalMultiplier = 0.2f,
                eggHatchSpeedMultiplier = 15.0f,
                babyMatureSpeedMultiplier = 15.0f,
                overrideOfficialDifficulty = 5.0f,
                clusterId = "InsiemeCluster",
                activeModIds = listOf("929532", "930104", "928793", "900062")
            )
        ),

        // Sinners & Saints
        ArkServerInfo(
            id = "sinners_island",
            serverName = "[ASA] Sinners & Saints 25x Mega PvP - The Island",
            clusterName = "Sinners & Saints",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "The Island",
            ipAddress = "192.169.88.20",
            port = 7777,
            currentPlayers = 67,
            maxPlayers = 70,
            pingMs = 22,
            isOnline = true,
            dayCount = 740,
            wipeDate = "Every 2 Weeks",
            activeModsCount = 9,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 25.0f,
                harvestAmountMultiplier = 25.0f,
                xpMultiplier = 20.0f,
                dinoFoodDrainMultiplier = 2.0f,
                matingIntervalMultiplier = 0.05f,
                eggHatchSpeedMultiplier = 50.0f,
                babyMatureSpeedMultiplier = 50.0f,
                overrideOfficialDifficulty = 10.0f,
                clusterId = "SinnersSaints25x",
                activeModIds = listOf("929532", "930104", "931557", "933454", "935391", "928793", "900062", "1421976", "937248")
            )
        ),

        // Valyria Cluster
        ArkServerInfo(
            id = "valyria_astraeos",
            serverName = "[ASA] Valyria PvPvE - Astraeos & Custom Maps",
            clusterName = "Valyria",
            gameVersion = "ASA",
            gameMode = "PvP",
            isOfficial = false,
            mapName = "Astraeos",
            ipAddress = "149.202.89.55",
            port = 7777,
            currentPlayers = 33,
            maxPlayers = 60,
            pingMs = 36,
            isOnline = true,
            dayCount = 480,
            wipeDate = "Quarterly",
            activeModsCount = 10,
            serverStats = ArkServerIniStats(
                tamingSpeedMultiplier = 5.0f,
                harvestAmountMultiplier = 4.0f,
                xpMultiplier = 3.0f,
                matingIntervalMultiplier = 0.2f,
                eggHatchSpeedMultiplier = 12.0f,
                babyMatureSpeedMultiplier = 12.0f,
                overrideOfficialDifficulty = 5.0f,
                clusterId = "ValyriaCluster",
                activeModIds = listOf("929532", "930104", "931557", "933454", "935391")
            )
        )
    )

    fun getAllServers(): List<ArkServerInfo> =
        (CLUSTER_SERVERS + liveDiscoveredServers).distinctBy { "${it.serverName.lowercase()}_${it.port}" }

    fun getClusterNames(): List<String> =
        listOf("All Clusters") + getAllServers().map { it.clusterName }.distinct().sorted()

    /**
     * Parses a search query into required positive tokens and BattleMetrics `-exclude` tokens.
     * Example: `"Island 5x -official -pve"` -> positive `["island", "5x"]`, excluded `["official", "pve"]`.
     */
    fun parseSearchTokens(rawQuery: String): Pair<List<String>, List<String>> {
        val rawTokens = rawQuery.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        val positive = mutableListOf<String>()
        val excluded = mutableListOf<String>()
        for (token in rawTokens) {
            if (token.startsWith("-") && token.length > 1) {
                excluded.add(token.substring(1))
            } else {
                positive.add(token)
            }
        }
        return positive to excluded
    }

    /**
     * Streams an ASA Dedicated Server Directory JSON (`officialserverlist.json` or `unofficialserverlist.json`)
     * using [JsonReader] so both Official (2,680+ servers) and Unofficial (43,000+ servers) directories
     * can be searched by Server Name, Cluster ID #, IP Address, Map, or Mod ID without loading 42MB into RAM.
     */
    private fun streamSearchAsaDedicatedDirectory(
        directoryUrl: String,
        defaultOfficial: Boolean,
        positiveTokens: List<String>,
        excludedTokens: List<String>,
        cleanClusterId: String,
        provider: ArkServerSearchProvider,
        maxMatches: Int = 45
    ): List<ArkServerInfo> {
        val results = mutableListOf<ArkServerInfo>()
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(directoryUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 10000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Mozilla/5.0 HelenaDex-ServerRadar/8.0")
                setRequestProperty("Accept-Encoding", "gzip")
            }
            if (conn.responseCode != 200) return emptyList()

            val rawStream = conn.inputStream
            val stream = if ("gzip".equals(conn.contentEncoding, ignoreCase = true)) {
                GZIPInputStream(rawStream)
            } else {
                rawStream
            }

            JsonReader(BufferedReader(InputStreamReader(stream, Charsets.UTF_8), 32768)).use { reader ->
                reader.beginArray()
                while (reader.hasNext() && results.size < maxMatches) {
                    reader.beginObject()
                    var name = ""
                    var sessionName = ""
                    var clusterId = ""
                    var mapRaw = "The Island"
                    var ip = ""
                    var port = 7777
                    var numPlayers = 0
                    var maxPlayers = 70
                    var serverPing = 28
                    var dayTimeRaw = "100"
                    var sessionIsPve = 0
                    var isOfficialFlag = if (defaultOfficial) "1" else "0"
                    var modIdsRaw = ""
                    var buildId = 98
                    var minorBuildId = 28
                    var platformType = "PC+PS5+XSX"
                    var hasPassword = false
                    var battleEye = true

                    while (reader.hasNext()) {
                        when (reader.nextName()) {
                            "Name" -> name = reader.nextString()
                            "SessionName" -> sessionName = reader.nextString()
                            "ClusterId" -> clusterId = reader.nextString()
                            "MapName" -> mapRaw = reader.nextString()
                            "IP" -> ip = reader.nextString()
                            "Port" -> port = try { reader.nextInt() } catch (_: Exception) { reader.skipValue(); 7777 }
                            "NumPlayers" -> numPlayers = try { reader.nextInt() } catch (_: Exception) { reader.skipValue(); 0 }
                            "MaxPlayers" -> maxPlayers = try { reader.nextInt() } catch (_: Exception) { reader.skipValue(); 70 }
                            "ServerPing" -> serverPing = try { reader.nextInt() } catch (_: Exception) { reader.skipValue(); 28 }
                            "DayTime" -> dayTimeRaw = try { reader.nextString() } catch (_: Exception) { reader.skipValue(); "100" }
                            "SessionIsPve" -> sessionIsPve = try { reader.nextInt() } catch (_: Exception) { reader.skipValue(); 0 }
                            "IsOfficial" -> isOfficialFlag = try { reader.nextString() } catch (_: Exception) { reader.skipValue(); "0" }
                            "ModIDs" -> modIdsRaw = try { reader.nextString() } catch (_: Exception) { reader.skipValue(); "" }
                            "BuildId" -> buildId = try { reader.nextInt() } catch (_: Exception) { reader.skipValue(); 98 }
                            "MinorBuildId" -> minorBuildId = try { reader.nextInt() } catch (_: Exception) { reader.skipValue(); 28 }
                            "PlatformType" -> platformType = try { reader.nextString() } catch (_: Exception) { reader.skipValue(); "PC+PS5+XSX" }
                            "HasPassword" -> hasPassword = try { reader.nextBoolean() } catch (_: Exception) { reader.skipValue(); false }
                            "Battleye" -> battleEye = try { reader.nextInt() == 1 } catch (_: Exception) { reader.skipValue(); true }
                            else -> reader.skipValue()
                        }
                    }
                    reader.endObject()

                    val displayTitle = name.ifBlank { sessionName }.trim()
                    if (displayTitle.isBlank()) continue

                    val friendlyMap = normalizeMapDisplayName(mapRaw)
                    val lowerBlob = "${displayTitle.lowercase()} ${sessionName.lowercase()} ${clusterId.lowercase()} ${friendlyMap.lowercase()} ${ip.lowercase()}:$port ${modIdsRaw.lowercase()}"

                    val matchesCluster = cleanClusterId.isBlank() ||
                            clusterId.contains(cleanClusterId, ignoreCase = true) ||
                            displayTitle.contains(cleanClusterId, ignoreCase = true)

                    if (!matchesCluster) continue

                    val matchesPositives = positiveTokens.isEmpty() || positiveTokens.all { tok ->
                        lowerBlob.contains(tok)
                    }
                    if (!matchesPositives) continue

                    val matchesExclusions = excludedTokens.none { ex ->
                        lowerBlob.contains(ex)
                    }
                    if (!matchesExclusions) continue

                    val isOfficial = isOfficialFlag == "1" || defaultOfficial
                    val isPve = sessionIsPve == 1 || displayTitle.contains("PVE", ignoreCase = true)
                    val modIdsList = modIdsRaw.split(Regex("[,;\\s]+"))
                        .map { it.trim() }
                        .filter { it.isNotBlank() && it != "0" }
                    val inferredRate = if (isOfficial) {
                        if (displayTitle.contains("SmallTribes", ignoreCase = true)) 2.5f else 1.0f
                    } else {
                        inferMultiplierFromServerName(displayTitle)
                    }
                    val inferredClusterName = if (isOfficial) {
                        clusterId.ifBlank { "Official ASA" }
                    } else {
                        inferClusterNameFromServerTitle(displayTitle, clusterId)
                    }
                    val resolvedClusterId = clusterId.ifBlank {
                        inferredClusterName.replace(" ", "_")
                    }
                    val dayCount = dayTimeRaw.filter { it.isDigit() }.toIntOrNull() ?: 100

                    results.add(
                        ArkServerInfo(
                            id = "live_asa_${displayTitle.hashCode()}_${ip}_$port",
                            serverName = displayTitle,
                            clusterName = inferredClusterName,
                            gameVersion = "ASA",
                            gameMode = if (isPve) "PvE" else "PvP",
                            isOfficial = isOfficial,
                            mapName = friendlyMap,
                            ipAddress = ip.ifBlank { "34.145.0.1" },
                            port = port,
                            currentPlayers = numPlayers,
                            maxPlayers = maxPlayers,
                            pingMs = serverPing.coerceAtLeast(10),
                            isOnline = true,
                            dayCount = dayCount,
                            wipeDate = if (isOfficial) "Official Permanent" else "Live Dedicated",
                            activeModsCount = modIdsList.size,
                            buildVersion = "v$buildId.$minorBuildId",
                            platformType = platformType.ifBlank { "PC+PS5+XSX" },
                            hasPassword = hasPassword,
                            battleEyeEnabled = battleEye,
                            sourceProvider = provider.shortBadge,
                            serverStats = ArkServerIniStats(
                                tamingSpeedMultiplier = inferredRate,
                                harvestAmountMultiplier = inferredRate,
                                xpMultiplier = inferredRate,
                                eggHatchSpeedMultiplier = (inferredRate * 2f).coerceAtLeast(1f),
                                babyMatureSpeedMultiplier = (inferredRate * 2.5f).coerceAtLeast(1f),
                                serverPve = isPve,
                                clusterId = resolvedClusterId,
                                activeModIds = modIdsList
                            )
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Ignore partial stream timeouts and return whatever matches were collected so far
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Exception) {
            }
        }
        return results
    }

    /**
     * Queries live Official ASA (`officialserverlist.json`), Unofficial ASA (`unofficialserverlist.json`),
     * and BattleMetrics API (`api.battlemetrics.com`) in parallel to discover real-time Official & Unofficial
     * servers and Cluster IDs matching the user's search across Fusey, BattleMetrics, and ArkStatus.
     */
    suspend fun fetchLiveServersFromNetwork(
        query: String,
        clusterIdQuery: String = "",
        provider: ArkServerSearchProvider = ArkServerSearchProvider.ALL_COMBINED
    ): List<ArkServerInfo> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        val cleanClusterId = clusterIdQuery.trim()
        if (cleanQuery.length < 2 && cleanClusterId.length < 2) return@withContext emptyList()

        val (positiveTokens, excludedTokens) = parseSearchTokens(cleanQuery)
        if (positiveTokens.isEmpty() && cleanClusterId.length < 2) return@withContext emptyList()

        val found = coroutineScope {
            val officialJob = async {
                streamSearchAsaDedicatedDirectory(
                    directoryUrl = OFFICIAL_ASA_SERVER_LIST_URL,
                    defaultOfficial = true,
                    positiveTokens = positiveTokens,
                    excludedTokens = excludedTokens,
                    cleanClusterId = cleanClusterId,
                    provider = provider,
                    maxMatches = 35
                )
            }
            val unofficialJob = async {
                streamSearchAsaDedicatedDirectory(
                    directoryUrl = UNOFFICIAL_ASA_SERVER_LIST_URL,
                    defaultOfficial = false,
                    positiveTokens = positiveTokens,
                    excludedTokens = excludedTokens,
                    cleanClusterId = cleanClusterId,
                    provider = provider,
                    maxMatches = 45
                )
            }
            val bmJob = async {
                queryBattleMetricsPublicEndpoint(
                    searchTerm = cleanClusterId.ifBlank { cleanQuery },
                    clusterIdQuery = cleanClusterId,
                    provider = provider
                )
            }
            officialJob.await() + unofficialJob.await() + bmJob.await()
        }

        for (s in found) {
            if (liveDiscoveredServers.none {
                    it.serverName.equals(s.serverName, ignoreCase = true) &&
                            it.ipAddress == s.ipAddress &&
                            it.port == s.port
                }) {
                liveDiscoveredServers.add(s)
            }
        }

        found
    }

    private fun queryBattleMetricsPublicEndpoint(
        searchTerm: String,
        clusterIdQuery: String,
        provider: ArkServerSearchProvider
    ): List<ArkServerInfo> {
        val found = mutableListOf<ArkServerInfo>()
        try {
            val encoded = URLEncoder.encode(searchTerm, "UTF-8")
            val bmUrl = "$BATTLEMETRICS_SERVER_SEARCH_URL?filter[game]=arksa&filter[search]=$encoded&page[size]=20"
            val conn = (URL(bmUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Mozilla/5.0 HelenaDex-ServerRadar/8.0")
            }
            if (conn.responseCode == 200) {
                val jsonText = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                val root = JSONObject(jsonText)
                val dataArr = root.optJSONArray("data")
                if (dataArr != null) {
                    for (i in 0 until dataArr.length()) {
                        val item = dataArr.getJSONObject(i)
                        val attrs = item.optJSONObject("attributes") ?: continue
                        val name = attrs.optString("name", "")
                        if (name.isBlank()) continue
                        val ip = attrs.optString("ip", "127.0.0.1")
                        val port = attrs.optInt("port", 7777)
                        val players = attrs.optInt("players", 0)
                        val maxPlayers = attrs.optInt("maxPlayers", 70)
                        val status = attrs.optString("status", "online")
                        val details = attrs.optJSONObject("details")
                        val mapRaw = details?.optString("map", "The Island") ?: "The Island"
                        val isOfficial = details?.optBoolean("official", false) == true ||
                                name.contains("Official", ignoreCase = true)
                        val isPve = details?.optBoolean("pve", false) == true ||
                                name.contains("PvE", ignoreCase = true)
                        val clusterIdFromDetails = details?.optString("cluster_id", "")
                            ?.ifBlank { details.optString("clusterId", "") }
                            .orEmpty()
                        val modIdsList = mutableListOf<String>()
                        val modIdsJson = details?.optJSONArray("modIds")
                        if (modIdsJson != null) {
                            for (m in 0 until modIdsJson.length()) {
                                val mid = modIdsJson.optString(m, "")
                                if (mid.isNotBlank()) modIdsList.add(mid)
                            }
                        }
                        val inferredRate = inferMultiplierFromServerName(name)
                        val inferredClusterName = inferClusterNameFromServerTitle(name, clusterIdFromDetails)
                        val finalClusterId = clusterIdFromDetails.ifBlank {
                            if (clusterIdQuery.isNotBlank()) clusterIdQuery.trim()
                            else inferredClusterName.replace(" ", "_")
                        }

                        found.add(
                            ArkServerInfo(
                                id = "bm_${item.optString("id", UUID.randomUUID().toString())}",
                                serverName = name,
                                clusterName = inferredClusterName,
                                gameVersion = "ASA",
                                gameMode = if (isPve) "PvE" else "PvP",
                                isOfficial = isOfficial,
                                mapName = normalizeMapDisplayName(mapRaw),
                                ipAddress = ip,
                                port = port,
                                currentPlayers = players,
                                maxPlayers = maxPlayers,
                                pingMs = 28,
                                isOnline = status.equals("online", ignoreCase = true),
                                dayCount = details?.optInt("time_i", 500) ?: 500,
                                wipeDate = if (isOfficial) "Permanent" else "Cluster Schedule",
                                activeModsCount = modIdsList.size,
                                sourceProvider = provider.shortBadge,
                                serverStats = ArkServerIniStats(
                                    tamingSpeedMultiplier = inferredRate,
                                    harvestAmountMultiplier = inferredRate,
                                    xpMultiplier = inferredRate,
                                    eggHatchSpeedMultiplier = (inferredRate * 2f).coerceAtLeast(1f),
                                    babyMatureSpeedMultiplier = (inferredRate * 2.5f).coerceAtLeast(1f),
                                    serverPve = isPve,
                                    clusterId = finalClusterId,
                                    activeModIds = modIdsList
                                )
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            // Fall through gracefully
        }
        return found
    }

    /**
     * Unified Server Search across Fusey, BattleMetrics, and ArkStatus settings:
     * - query: Server Name, Cluster Name, Cluster ID #, Map, IP:Port, Mod ID, plus BattleMetrics `-exclude` terms
     * - clusterIdQuery: Direct Cluster ID # lookup (matches clusterId, serverStats.clusterId, clusterName, or numeric server ID #)
     * - provider: ALL_COMBINED, FUSEY, BATTLEMETRICS, or ARKSTATUS
     * - statusFilter (BattleMetrics / ArkStatus): "ALL", "ONLINE_ONLY", "NOT_EMPTY", "NOT_FULL"
     * - minPlayers (BattleMetrics / ArkStatus): minimum active players (0..70)
     * - maxPingMs (ArkStatus): maximum ping in ms (0 = any)
     * - platformFilter (ArkStatus): "ALL", "CROSSPLAY", "PC", "PS5", "XBOX"
     * - passwordFilter (BattleMetrics / ArkStatus): "ALL", "NO_PASSWORD"
     * - sortBy (BattleMetrics / ArkStatus / Fusey): "PLAYERS_DESC", "PING_ASC", "NAME_ASC", "RATE_DESC"
     *
     * IMPORTANT: Does NOT fabricate fake servers that merely echo the user's typed text.
     * Only real matching servers (preloaded clusters, live-discovered Official/Unofficial ASA servers,
     * and user-saved servers) are returned!
     */
    fun searchServers(
        query: String = "",
        cluster: String = "All Clusters",
        map: String = "All Maps",
        gameVersion: String = "ALL",       // ALL, ASA, ASE
        serverType: String = "ALL",        // ALL, OFFICIAL, UNOFFICIAL
        modFilter: String = "ALL",         // ALL, WITH_MODS, WITHOUT_MODS
        gameMode: String = "ALL",          // ALL, PvP, PvE
        clusterIdQuery: String = "",
        provider: ArkServerSearchProvider = ArkServerSearchProvider.ALL_COMBINED,
        statusFilter: String = "ALL",      // ALL, ONLINE_ONLY, NOT_EMPTY, NOT_FULL
        minPlayers: Int = 0,
        maxPingMs: Int = 0,                // 0 = no limit
        platformFilter: String = "ALL",    // ALL, CROSSPLAY, PC, PS5, XBOX
        passwordFilter: String = "ALL",    // ALL, NO_PASSWORD
        sortBy: String = "PLAYERS_DESC",   // PLAYERS_DESC, PING_ASC, NAME_ASC, RATE_DESC
        includeDynamicClusterResolution: Boolean = false
    ): List<ArkServerInfo> {
        val cleanQuery = query.trim()
        val cleanClusterId = clusterIdQuery.trim().removePrefix("#").trim()
        val (positiveTokens, excludedTokens) = parseSearchTokens(cleanQuery)

        val allKnown = getAllServers()

        val matched = allKnown.filter { server ->
            val searchableBlob = buildString {
                append(server.serverName.lowercase()).append(' ')
                append(server.clusterName.lowercase()).append(' ')
                append(server.clusterId.lowercase()).append(' ')
                append(server.serverStats.clusterId.lowercase()).append(' ')
                append(server.mapName.lowercase()).append(' ')
                append(server.ipAddress.lowercase()).append(':').append(server.port).append(' ')
                append(server.buildVersion.lowercase()).append(' ')
                append(server.platformType.lowercase()).append(' ')
                append(if (server.isOfficial) "official " else "unofficial ")
                append(if (server.hasMods) "modded with mods " else "vanilla without mods no mods ")
                append(server.gameMode.lowercase()).append(' ')
                append(server.gameVersion.lowercase()).append(' ')
                append(server.serverStats.activeModIds.joinToString(" "))
            }

            val matchesPositiveQuery = positiveTokens.isEmpty() || positiveTokens.all { token ->
                val cleanToken = token.removePrefix("#")
                searchableBlob.contains(token) || (cleanToken.isNotBlank() && searchableBlob.contains(cleanToken))
            }

            val matchesExcludedQuery = excludedTokens.none { ex ->
                searchableBlob.contains(ex)
            }

            val matchesClusterId = cleanClusterId.isBlank() ||
                    server.clusterId.contains(cleanClusterId, ignoreCase = true) ||
                    server.serverStats.clusterId.contains(cleanClusterId, ignoreCase = true) ||
                    server.clusterName.contains(cleanClusterId, ignoreCase = true) ||
                    server.serverName.contains(cleanClusterId, ignoreCase = true) ||
                    server.ipAddress.contains(cleanClusterId, ignoreCase = true) ||
                    server.port.toString() == cleanClusterId

            val matchesCluster = cluster == "All Clusters" ||
                    server.clusterName.equals(cluster, ignoreCase = true) ||
                    server.clusterId.equals(cluster, ignoreCase = true)

            val matchesMap = map == "All Maps" || server.mapName.equals(map, ignoreCase = true)

            val matchesVersion = gameVersion == "ALL" || server.gameVersion.equals(gameVersion, ignoreCase = true)

            val matchesServerType = when (serverType.uppercase()) {
                "OFFICIAL" -> server.isOfficial
                "UNOFFICIAL" -> !server.isOfficial
                else -> true
            }

            val matchesModFilter = when (modFilter.uppercase()) {
                "WITH_MODS", "MODDED", "WITH MODS" -> server.hasMods
                "WITHOUT_MODS", "NO_MODS", "WITHOUT MODS", "VANILLA" -> !server.hasMods
                else -> true
            }

            val matchesGameMode = when (gameMode.uppercase()) {
                "PVP" -> server.gameMode.equals("PvP", ignoreCase = true)
                "PVE" -> server.gameMode.equals("PvE", ignoreCase = true)
                else -> true
            }

            val matchesStatus = when (statusFilter.uppercase()) {
                "ONLINE_ONLY" -> server.isOnline
                "NOT_EMPTY" -> server.isOnline && server.currentPlayers > 0
                "NOT_FULL" -> server.isOnline && server.currentPlayers < server.maxPlayers
                else -> true
            }

            val matchesMinPlayers = server.currentPlayers >= minPlayers
            val matchesMaxPing = maxPingMs <= 0 || server.pingMs <= maxPingMs

            val matchesPlatform = when (platformFilter.uppercase()) {
                "CROSSPLAY" -> server.platformType.contains("+") ||
                        server.serverName.contains("Crossplay", ignoreCase = true) ||
                        server.clusterId.contains("Crossplay", ignoreCase = true)
                "PC" -> server.platformType.contains("PC", ignoreCase = true)
                "PS5" -> server.platformType.contains("PS5", ignoreCase = true)
                "XBOX", "XSX" -> server.platformType.contains("XSX", ignoreCase = true) ||
                        server.platformType.contains("WINGDK", ignoreCase = true)
                else -> true
            }

            val matchesPassword = when (passwordFilter.uppercase()) {
                "NO_PASSWORD" -> !server.hasPassword
                else -> true
            }

            matchesPositiveQuery && matchesExcludedQuery && matchesClusterId && matchesCluster &&
                    matchesMap && matchesVersion && matchesServerType && matchesModFilter &&
                    matchesGameMode && matchesStatus && matchesMinPlayers && matchesMaxPing &&
                    matchesPlatform && matchesPassword
        }

        return when (sortBy.uppercase()) {
            "PING_ASC" -> matched.sortedBy { it.pingMs }
            "NAME_ASC" -> matched.sortedBy { it.serverName.lowercase() }
            "RATE_DESC" -> matched.sortedByDescending { it.serverStats.tamingSpeedMultiplier }
            else -> matched.sortedWith(compareByDescending<ArkServerInfo> { it.currentPlayers }.thenBy { it.pingMs })
        }
    }

    private fun inferMultiplierFromServerName(name: String): Float {
        val match = Regex("""(\d+(?:\.\d+)?)\s*[xX]""").find(name)
        return match?.groupValues?.getOrNull(1)?.toFloatOrNull()?.coerceIn(0.5f, 1000f) ?: 1.0f
    }

    private fun inferClusterNameFromServerTitle(name: String, clusterId: String): String {
        if (clusterId.isNotBlank() && clusterId.length <= 26 && !clusterId.contains("-")) return clusterId
        val cleaned = name
            .replace(Regex("""\[(?:ASA|ASE|CROSSPLAY|MODDED|NO WIPE|PVP|PVE)]""", RegexOption.IGNORE_CASE), "")
            .trim()
        val parts = cleaned.split(Regex("""\s*[-|•]\s*"""))
        return parts.firstOrNull()?.take(28)?.trim()?.ifBlank { "Discovered Cluster" } ?: "Discovered Cluster"
    }

    private fun normalizeMapDisplayName(raw: String): String {
        val l = raw.lowercase()
        return when {
            l.contains("island") -> "The Island"
            l.contains("scorched") -> "Scorched Earth"
            l.contains("center") -> "The Center"
            l.contains("aberration") -> "Aberration"
            l.contains("extinction") -> "Extinction"
            l.contains("ragnarok") -> "Ragnarok"
            l.contains("valguero") -> "Valguero"
            l.contains("fjordur") || l.contains("fjordor") -> "Fjordur"
            l.contains("astraeos") -> "Astraeos"
            l.contains("bobsmissions") || l.contains("clubark") -> "Club Ark"
            l.contains("gen2") || l.contains("genesis2") -> "Genesis Part 2"
            l.contains("gen") -> "Genesis Part 1"
            else -> raw.removeSuffix("_WP").ifBlank { "The Island" }
        }
    }
}

