package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Status of the Helena Dex Dossier Auto-Refresh Engine.
 * Reports live status as creature data and dossiers are synchronized across:
 * 1. Official Ark: Survival Ascended releases & updates
 * 2. Official ARK Wiki (ark.wiki.gg) MediaWiki dossiers & high-res artwork
 * 3. Beaconapp (usebeacon.app) mod intelligence, blueprint classes & saddles
 */
data class AutoRefreshStatus(
    val isRefreshing: Boolean = false,
    val lastRefreshedTime: String = "Auto-Synced on launch",
    val totalDossiersScanned: Int = 0,
    val totalDossiersUpdated: Int = 0,
    val arkOfficialCreaturesChecked: Int = 0,
    val wikiDossiersUpgraded: Int = 0,
    val beaconAppModsParsed: Int = 0,
    val sources: List<String> = listOf("Ark: Survival Ascended", "ARK Wiki (ark.wiki.gg)", "Beaconapp"),
    val statusMessage: String = "Helena Dex is auto-synchronized with Ark, Wiki, and Beaconapp",
    val lastRefreshedTimestampMillis: Long = 0L
)

/**
 * ArkDossierAutoRefreshEngine
 * Automatically keeps all dinosaur dossiers up-to-date by continuously pulling fresh,
 * verified information from the official ARK game, the ARK Wiki, and Beaconapp.
 */
object ArkDossierAutoRefreshEngine {

    private const val TAG = "DossierAutoRefresh"

    private val _refreshStatus = MutableStateFlow(AutoRefreshStatus())
    val refreshStatus: StateFlow<AutoRefreshStatus> = _refreshStatus.asStateFlow()

    /**
     * Executes a full auto-refresh pipeline pulling and unifying data from Ark, Wiki, and Beaconapp:
     * 1. Official Ark: Survival Ascended creature discovery (Enigmasaur, ARK Additions, Aquaria, Dragontopia, Tides of Fortune)
     * 2. ARK Wiki high-resolution dossier illustrations & field notes
     * 3. Beaconapp mod intelligence (CurseForge IDs, blueprint paths, saddles, kibble tiers)
     *
     * Persists all refreshed and enriched dossiers into Room database (both CreatureDao and CreatureDossierDao).
     */
    suspend fun autoRefreshDossiers(
        creatureDao: CreatureDao,
        dossierDao: CreatureDossierDao? = null
    ): AutoRefreshStatus = withContext(Dispatchers.IO) {
        _refreshStatus.value = _refreshStatus.value.copy(
            isRefreshing = true,
            statusMessage = "Auto-refreshing dossiers from Ark, Wiki, and Beaconapp..."
        )

        var arkOfficialCount = 0
        var wikiUpgradedCount = 0
        var beaconModCount = 0
        var totalUpdated = 0

        try {
            // STEP 1: Pull official game additions & updates
            _refreshStatus.value = _refreshStatus.value.copy(
                statusMessage = "Pulling official ARK: Survival Ascended updates..."
            )
            val newOfficialCount = ArkAscendedCreatureSyncManager.syncWithOfficialGame(creatureDao)
            arkOfficialCount = newOfficialCount

            // STEP 2: Query Beaconapp mod intelligence for blueprints, saddles, and modded taxonomy
            _refreshStatus.value = _refreshStatus.value.copy(
                statusMessage = "Syncing Beaconapp mod intelligence & saddle blueprints..."
            )
            val knownBeaconMods = BeaconModRegistry.getAllKnownMods()
            beaconModCount = knownBeaconMods.size

            val currentCreatures = creatureDao.getAllCreaturesList()
            val totalScanned = currentCreatures.size

            // STEP 3: Enrich & Upgrade all dossiers with canonical ARK Wiki & Beaconapp data
            val refreshedList = mutableListOf<CreatureEntity>()

            for ((idx, creature) in currentCreatures.withIndex()) {
                if (idx % 25 == 0) {
                    _refreshStatus.value = _refreshStatus.value.copy(
                        statusMessage = "Enriching dossiers with Wiki & Beaconapp (${idx + 1}/$totalScanned)..."
                    )
                }

                if (creature.isBlankDossier()) {
                    continue
                }

                // Check Beaconapp registry match strictly against matching id or modId+name
                val beaconCreature = if (creature.isModded) {
                    knownBeaconMods.asSequence()
                        .flatMap { it.creatures.asSequence() }
                        .firstOrNull {
                            it.id.equals(creature.id, ignoreCase = true) ||
                                (it.modId.isNotBlank() &&
                                    it.modId.equals(creature.modId, ignoreCase = true) &&
                                    it.name.equals(creature.name, ignoreCase = true))
                        }
                } else null

                // Check Wiki & Steam parser
                val authenticCreature = ArkWikiSteamParserService.resolveAuthenticCreature(creature)

                var merged = authenticCreature

                // If Beacon has enriched saddle or blueprint info, incorporate it
                if (beaconCreature != null) {
                    val mergedSaddle = if (merged.saddleCrafting.isBlank() || merged.saddleCrafting == "None") {
                        beaconCreature.saddleCrafting
                    } else merged.saddleCrafting

                    val mergedSpawn = if (merged.spawnCommand.isBlank()) {
                        beaconCreature.spawnCommand
                    } else merged.spawnCommand

                    merged = merged.copy(
                        saddleCrafting = mergedSaddle,
                        spawnCommand = mergedSpawn,
                        saddleLevel = if (merged.saddleLevel <= 0) beaconCreature.saddleLevel else merged.saddleLevel
                    )
                }

                // Determine if dossier was improved or updated
                val wasUpgraded = merged.dossierUrl != creature.dossierUrl ||
                        merged.name != creature.name ||
                        merged.speciesName != creature.speciesName ||
                        merged.wildNotes != creature.wildNotes ||
                        merged.saddleCrafting != creature.saddleCrafting

                if (wasUpgraded) {
                    wikiUpgradedCount++
                    totalUpdated++
                    refreshedList.add(merged)
                }
            }

            if (refreshedList.isNotEmpty()) {
                creatureDao.insertCreatures(refreshedList)
                dossierDao?.insertDossiers(refreshedList.map { it.toDossier() })
                Log.i(TAG, "Successfully auto-refreshed ${refreshedList.size} dossiers in Room database.")
            }

            val timestamp = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            val summaryMsg = if (totalUpdated > 0 || arkOfficialCount > 0) {
                "Auto-refreshed: $totalUpdated dossiers enriched from Ark, Wiki & Beaconapp ($timestamp)"
            } else {
                "Dossiers fully synchronized with Ark, Wiki & Beaconapp ($timestamp)"
            }

            val nowMillis = System.currentTimeMillis()
            val result = AutoRefreshStatus(
                isRefreshing = false,
                lastRefreshedTime = timestamp,
                totalDossiersScanned = totalScanned,
                totalDossiersUpdated = totalUpdated + arkOfficialCount,
                arkOfficialCreaturesChecked = arkOfficialCount,
                wikiDossiersUpgraded = wikiUpgradedCount,
                beaconAppModsParsed = beaconModCount,
                statusMessage = summaryMsg,
                lastRefreshedTimestampMillis = nowMillis
            )

            _refreshStatus.value = result
            result
        } catch (e: Exception) {
            Log.e(TAG, "Error during dossier auto-refresh", e)
            val errStatus = AutoRefreshStatus(
                isRefreshing = false,
                statusMessage = "Offline cache: Using bundled Ark, Wiki & Beaconapp records."
            )
            _refreshStatus.value = errStatus
            errStatus
        }
    }
}
