package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CreatureEntity
import com.example.data.CreatureRepository
import com.example.data.DossierSubmissionEntity
import com.example.data.PreloadedDinoData
import com.example.data.ServerModParser
import com.example.data.TamedSpecimenEntity
import com.example.data.toDossier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class JournalFilterState(
    val query: String = "",
    val diet: String = "All",
    val taming: String = "All",
    val modOrigin: String = "All",
    val map: String = "All",
    val favoritesOnly: Boolean = false
)

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = CreatureRepository(db.creatureDao())

    val syncStatus = com.example.data.ArkAscendedCreatureSyncManager.syncStatus
    val parserStatus = com.example.data.ArkWikiSteamParserService.parserStatus
    val autoRefreshStatus = com.example.data.ArkDossierAutoRefreshEngine.refreshStatus
    val communityPreferences = com.example.data.CommunityPreferencesRepository.preferences

    private val _isDatabaseInitialized = MutableStateFlow(false)
    val isDatabaseInitialized: StateFlow<Boolean> = _isDatabaseInitialized

    init {
        com.example.data.CommunityPreferencesRepository.init(application)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1. Always restore all canonical creatures (Vanilla + ASA UE 5.8 + Prehistoric Beasts I-V) first
                val initial = PreloadedDinoData.getAllInitialCreatures()
                val canonicalIds = initial.map { it.id }.toSet()
                val existingById = db.creatureDao().getAllCreaturesList().associateBy { it.id }
                val merged = initial.map { creature ->
                    val exist = existingById[creature.id]
                    when {
                        exist != null && (exist.iconKey == "creator_verified_dossier" || exist.iconKey == "custom_dossier") -> exist
                        exist != null && creature.isBlankDossier() && !exist.isBlankDossier() -> exist
                        exist != null -> creature.copy(
                            isFavorite = exist.isFavorite,
                            localImageUri = exist.localImageUri ?: creature.localImageUri
                        )
                        else -> creature
                    }
                }
                repository.insertCreatures(merged)
                db.creatureDossierDao().insertDossiers(merged.map { it.toDossier() })

                // 2. Prune any duplicate non-canonical dinosaur entries from the Room database
                val allInDb = db.creatureDao().getAllCreaturesList()
                    .sortedByDescending { it.id in canonicalIds }
                val seenKeys = mutableMapOf<String, CreatureEntity>()
                val dupsToDelete = mutableListOf<CreatureEntity>()
                for (creature in allInDb) {
                    val key = PreloadedDinoData.deduplicationKey(creature)
                    if (seenKeys.containsKey(key)) {
                        dupsToDelete.add(creature)
                    } else {
                        seenKeys[key] = creature
                    }
                }
                for (dup in dupsToDelete) {
                    db.creatureDao().deleteCreature(dup)
                }

                _isDatabaseInitialized.value = true
                // Specifically parse official Ark Wiki and Steam Workshop links, override any placeholder data,
                // and map high-resolution dossiers for all dinosaurs in the Room database
                com.example.data.ArkWikiSteamParserService.parseAndOverrideAll(db.creatureDao())
                // Automatically detect newly added official Ark: Survival Ascended creatures
                com.example.data.ArkAscendedCreatureSyncManager.syncWithOfficialGame(db.creatureDao())
                // Automatically refresh dossiers with verified data from Ark Official, Ark Wiki, and Beaconapp
                com.example.data.ArkDossierAutoRefreshEngine.autoRefreshDossiers(db.creatureDao(), db.creatureDossierDao())
            } catch (e: Exception) {
                android.util.Log.e("JournalViewModel", "Failed to seed initial creature database", e)
                _isDatabaseInitialized.value = true
            }
        }
    }

    fun triggerCreatureAutoSync() {
        viewModelScope.launch(Dispatchers.IO) {
            com.example.data.ArkWikiSteamParserService.parseAndOverrideAll(db.creatureDao())
            com.example.data.ArkAscendedCreatureSyncManager.syncWithOfficialGame(db.creatureDao())
            com.example.data.ArkDossierAutoRefreshEngine.autoRefreshDossiers(db.creatureDao(), db.creatureDossierDao())
        }
    }

    fun triggerDossierAutoRefresh(onComplete: (com.example.data.AutoRefreshStatus) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val status = com.example.data.ArkDossierAutoRefreshEngine.autoRefreshDossiers(db.creatureDao(), db.creatureDossierDao())
            onComplete(status)
        }
    }

    fun triggerFullWikiAndSteamOverride(onComplete: (com.example.data.ParseOverrideResult) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = com.example.data.ArkWikiSteamParserService.parseAndOverrideAll(db.creatureDao())
            com.example.data.ArkAscendedCreatureSyncManager.syncWithOfficialGame(db.creatureDao())
            com.example.data.ArkDossierAutoRefreshEngine.autoRefreshDossiers(db.creatureDao(), db.creatureDossierDao())
            onComplete(result)
        }
    }

    fun transmitCurrentDossierToDiscord(onResult: (Result<String>) -> Unit) {
        val creature = currentCreature.value ?: return
        val webhook = communityPreferences.value.discordWebhookUrl
        viewModelScope.launch(Dispatchers.IO) {
            val result = com.example.data.DiscordIntegrationManager.transmitDossierToDiscord(webhook, creature)
            com.example.data.CommunityPreferencesRepository.updateLastDiscordStatus(
                result.getOrElse { it.message ?: "Failed to transmit." }
            )
            onResult(result)
        }
    }

    val allDossierSubmissions: StateFlow<List<DossierSubmissionEntity>> = db.dossierSubmissionDao()
        .getAllSubmissions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingDossierSubmissions: StateFlow<List<DossierSubmissionEntity>> = db.dossierSubmissionDao()
        .getPendingSubmissions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isCreatorUnlocked = MutableStateFlow(false)
    val isCreatorUnlocked: StateFlow<Boolean> = _isCreatorUnlocked

    val allCreatures: StateFlow<List<CreatureEntity>> = repository.allCreatures
        .map { list ->
            PreloadedDinoData.deduplicateCreatures(list)
                .sortedBy { it.listDisplayName().lowercase().trim() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchQuery = MutableStateFlow("")
    val filterDiet = MutableStateFlow("All") // All, Carnivore, Herbivore, Omnivore, Piscivore, Carrion / Scavenger, Mineralvore, Chitin / Insectivore, Blood / Element
    val filterTaming = MutableStateFlow("All") // All, Knockout, Passive, Special
    val filterModOrigin = MutableStateFlow("All") // All, Official Only, Modded Only
    val filterMap = MutableStateFlow("All") // All, The Island, Scorched Earth, etc.
    val filterOnlyFavorites = MutableStateFlow(false)

    // Current page index within the filtered list
    val currentFilteredIndex = MutableStateFlow(0)

    // Taming & Breeding Calculator settings
    val tamingLevel = MutableStateFlow(150)
    val tamingRate = MutableStateFlow(1.0f) // 1x, 2x, 3x, 5x, 10x
    val eggHatchRate = MutableStateFlow(1.0f) // 1x, 2x, 5x, 10x, 25x, 50x
    val babyMatureRate = MutableStateFlow(1.0f) // 1x, 2x, 5x, 10x, 25x, 50x
    val activeServerName = MutableStateFlow<String?>(null)
    val activeServerStats = MutableStateFlow<com.example.data.ArkServerIniStats?>(null)

    private val filterState: Flow<JournalFilterState> = combine(
        searchQuery,
        filterDiet,
        filterTaming,
        filterModOrigin,
        combine(filterMap, filterOnlyFavorites) { map, favoritesOnly -> map to favoritesOnly }
    ) { query, diet, taming, modOrigin, (map, favoritesOnly) ->
        JournalFilterState(query, diet, taming, modOrigin, map, favoritesOnly)
    }

    // Filtered creatures list (always sorted A-Z by default)
    val filteredCreatures: StateFlow<List<CreatureEntity>> = combine(
        allCreatures,
        filterState
    ) { creatures, filters ->
        creatures.filter { creature ->
            val matchesQuery = filters.query.isBlank() ||
                    creature.listDisplayName().contains(filters.query, ignoreCase = true) ||
                    creature.name.contains(filters.query, ignoreCase = true) ||
                    creature.listDisplaySpecies().contains(filters.query, ignoreCase = true) ||
                    creature.speciesName.contains(filters.query, ignoreCase = true) ||
                    creature.modName.contains(filters.query, ignoreCase = true) ||
                    creature.diet.contains(filters.query, ignoreCase = true)

            val matchesDiet = matchesDietFilter(creature, filters.diet)

            val matchesTaming = when (filters.taming) {
                "All" -> true
                "Knockout" -> creature.tamingMethod.contains("Knockout", ignoreCase = true)
                "Passive" -> creature.tamingMethod.contains("Passive", ignoreCase = true)
                "Special" -> creature.tamingMethod.contains("Special", ignoreCase = true)
                else -> true
            }

            val matchesMod = when (filters.modOrigin) {
                "All" -> true
                "Official Only" -> !creature.isModded
                "Modded Only" -> creature.isModded
                else -> true
            }

            val matchesMap = if (filters.map == "All" || filters.map.isBlank()) {
                true
            } else {
                val mapInfo = com.example.data.ArkMapRegistry.getMapById(filters.map)
                val supported = com.example.data.DinosaurSpawnData.getSupportedMapsForCreature(creature)
                supported.any { it.id.equals(mapInfo.id, ignoreCase = true) } ||
                com.example.data.DinosaurSpawnData.getSpawnLocationsForCreatureAndMap(creature, mapInfo.id).isNotEmpty()
            }

            val matchesFav = !filters.favoritesOnly || creature.isFavorite

            matchesQuery && matchesDiet && matchesTaming && matchesMod && matchesMap && matchesFav
        }.sortedBy { it.listDisplayName().lowercase().trim() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently displayed creature
    val currentCreature: StateFlow<CreatureEntity?> = combine(
        filteredCreatures,
        currentFilteredIndex
    ) { list, index ->
        if (list.isNotEmpty()) {
            val safeIndex = index.coerceIn(0, list.lastIndex)
            list[safeIndex]
        } else {
            null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Tamed specimens for currently viewed creature
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentTamedSpecimens: StateFlow<List<TamedSpecimenEntity>> = currentCreature
        .flatMapLatest { creature: CreatureEntity? ->
            if (creature != null) {
                repository.getTamedSpecimens(creature.id)
            } else {
                flowOf(emptyList<TamedSpecimenEntity>())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun nextPage() {
        val list = filteredCreatures.value
        if (list.isNotEmpty()) {
            val next = (currentFilteredIndex.value + 1).coerceAtMost(list.lastIndex)
            currentFilteredIndex.value = next
        }
    }

    fun prevPage() {
        val list = filteredCreatures.value
        if (list.isNotEmpty()) {
            val prev = (currentFilteredIndex.value - 1).coerceAtLeast(0)
            currentFilteredIndex.value = prev
        }
    }

    fun goToIndex(index: Int) {
        val list = filteredCreatures.value
        if (list.isNotEmpty()) {
            currentFilteredIndex.value = index.coerceIn(0, list.lastIndex)
        }
    }

    fun goToLetter(char: Char) {
        val list = filteredCreatures.value
        val targetIndex = list.indexOfFirst { it.listDisplayName().startsWith(char, ignoreCase = true) }
        if (targetIndex != -1) {
            currentFilteredIndex.value = targetIndex
        }
    }

    fun goToRandom() {
        val list = filteredCreatures.value
        if (list.size > 1) {
            val randomIdx = (0..list.lastIndex).random()
            currentFilteredIndex.value = randomIdx
        }
    }

    fun toggleFavorite(creature: CreatureEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.setFavorite(creature.id, !creature.isFavorite)
        }
    }

    fun setTamingLevel(level: Int) {
        tamingLevel.value = level.coerceIn(1, 300)
    }

    fun setTamingRate(rate: Float) {
        tamingRate.value = rate
    }

    fun setEggHatchRate(rate: Float) {
        eggHatchRate.value = rate.coerceAtLeast(0.1f)
    }

    fun setBabyMatureRate(rate: Float) {
        babyMatureRate.value = rate.coerceAtLeast(0.1f)
    }

    fun applyServerRates(stats: com.example.data.ArkServerIniStats, serverTitle: String) {
        tamingRate.value = stats.tamingSpeedMultiplier
        eggHatchRate.value = stats.eggHatchSpeedMultiplier.coerceAtLeast(0.1f)
        babyMatureRate.value = stats.babyMatureSpeedMultiplier.coerceAtLeast(0.1f)
        activeServerName.value = serverTitle
        activeServerStats.value = stats
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
        currentFilteredIndex.value = 0
    }

    fun setDietFilter(diet: String) {
        filterDiet.value = diet
        currentFilteredIndex.value = 0
    }

    fun setTamingFilter(taming: String) {
        filterTaming.value = taming
        currentFilteredIndex.value = 0
    }

    fun setModOriginFilter(modOrigin: String) {
        filterModOrigin.value = modOrigin
        currentFilteredIndex.value = 0
    }

    fun setMapFilter(map: String) {
        filterMap.value = map
        currentFilteredIndex.value = 0
    }

    fun toggleOnlyFavorites() {
        filterOnlyFavorites.value = !filterOnlyFavorites.value
        currentFilteredIndex.value = 0
    }

    fun scanAndImportServerText(rawText: String, defaultModName: String): Int {
        val parsed = ServerModParser.parseServerConfigOrCodes(rawText, defaultModName)
        if (parsed.isNotEmpty()) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertCreatures(parsed)
            }
        }
        return parsed.size
    }

    /**
     * Scans both Game.ini and GameUserSettings.ini simultaneously, extracts all active mods,
     * spawn weights, blueprints, and correlates them with Beaconapp & Ark Wiki databases.
     */
    fun scanAndImportDualIni(
        gameIniText: String,
        gameUserSettingsIniText: String,
        defaultModName: String = "Server Cluster Mod"
    ): ServerModParser.DualIniScanResult {
        val result = ServerModParser.parseDualIniConfigs(gameIniText, gameUserSettingsIniText, defaultModName)
        if (result.allCreatures.isNotEmpty()) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertCreatures(result.allCreatures)
                db.creatureDossierDao().insertDossiers(result.allCreatures.map { it.toDossier() })
            }
        }
        return result
    }

    fun transmitCurrentDossierToCluster(
        cluster: com.example.data.ArkCluster,
        onResult: (Result<String>) -> Unit
    ) {
        val creature = currentCreature.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val authorTag = if (communityPreferences.value.discordProfile.isLoggedIn) {
                communityPreferences.value.discordProfile.displayTag
            } else null
            val result = com.example.data.DiscordIntegrationManager.transmitDossierToCluster(
                cluster = cluster,
                creature = creature,
                senderUsername = authorTag
            )
            com.example.data.CommunityPreferencesRepository.updateLastDiscordStatus(
                result.getOrElse { it.message ?: "Cluster broadcast failed." }
            )
            onResult(result)
        }
    }

    fun loadPresetPack(presetName: String): Int {
        val pack = ServerModParser.getPresetPack(presetName)
        if (pack.isNotEmpty()) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertCreatures(pack)
            }
        }
        return pack.size
    }

    fun importCreatures(creatures: List<CreatureEntity>): Int {
        if (creatures.isNotEmpty()) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertCreatures(creatures)
            }
        }
        return creatures.size
    }

    fun addCustomCreature(creature: CreatureEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertCreature(creature)
            db.creatureDossierDao().insertDossiers(listOf(creature.toDossier()))
        }
    }

    fun saveEditedDossier(updatedCreature: CreatureEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertCreature(updatedCreature)
            db.creatureDossierDao().insertDossiers(listOf(updatedCreature.toDossier()))
        }
    }

    /**
     * Queues a modded dino dossier edit or Creator Submission in PENDING status.
     * The live CreatureEntity is NOT changed until the App Creator accepts it.
     */
    fun submitDossierForCreatorApproval(submission: DossierSubmissionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            db.dossierSubmissionDao().insertSubmission(
                submission.copy(
                    status = DossierSubmissionEntity.STATUS_PENDING,
                    submittedAtMillis = System.currentTimeMillis(),
                    reviewedAtMillis = null,
                    reviewedBy = null
                )
            )
        }
    }

    fun setupCreatorPin(pin: String, creatorName: String = "ChiefJDUB"): Boolean {
        val clean = pin.trim()
        if (clean.length < 4) return false
        com.example.data.CommunityPreferencesRepository.setCreatorPin(clean, creatorName)
        _isCreatorUnlocked.value = true
        return true
    }

    fun unlockCreatorMode(pin: String): Boolean {
        val valid = com.example.data.CommunityPreferencesRepository.verifyCreatorPin(pin)
        if (valid) {
            _isCreatorUnlocked.value = true
        }
        return valid
    }

    fun lockCreatorMode() {
        _isCreatorUnlocked.value = false
    }

    /**
     * App Creator acceptance gate: only applies the pending submission to the modded creature
     * once the App Creator is verified/unlocked and explicitly accepts it.
     */
    fun approveDossierSubmission(submission: DossierSubmissionEntity): Boolean {
        if (!_isCreatorUnlocked.value) return false
        viewModelScope.launch(Dispatchers.IO) {
            val target = db.creatureDao().getAllCreaturesList().firstOrNull { it.id == submission.creatureId }
                ?: return@launch
            val updatedCreature = submission.applyToCreature(target)
            repository.insertCreature(updatedCreature)
            db.creatureDossierDao().insertDossiers(listOf(updatedCreature.toDossier()))
            db.dossierSubmissionDao().updateSubmissionStatus(
                submissionId = submission.submissionId,
                status = DossierSubmissionEntity.STATUS_APPROVED,
                reviewedAtMillis = System.currentTimeMillis(),
                reviewedBy = communityPreferences.value.creatorDisplayName
            )
        }
        return true
    }

    fun rejectDossierSubmission(submission: DossierSubmissionEntity): Boolean {
        if (!_isCreatorUnlocked.value) return false
        viewModelScope.launch(Dispatchers.IO) {
            db.dossierSubmissionDao().updateSubmissionStatus(
                submissionId = submission.submissionId,
                status = DossierSubmissionEntity.STATUS_REJECTED,
                reviewedAtMillis = System.currentTimeMillis(),
                reviewedBy = communityPreferences.value.creatorDisplayName
            )
        }
        return true
    }

    fun updateLocalImageUri(creatureId: String, localImageUri: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateLocalImageUri(creatureId, localImageUri)
        }
    }

    fun deleteCreature(creature: CreatureEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCreature(creature)
            if (currentFilteredIndex.value > 0) {
                currentFilteredIndex.value = currentFilteredIndex.value - 1
            }
        }
    }

    fun logTamedSpecimen(
        creatureId: String,
        nickname: String,
        level: Int,
        gender: String,
        stats: String,
        notes: String
    ) {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val dateStr = dateFormat.format(Date())
        val specimen = TamedSpecimenEntity(
            creatureId = creatureId,
            nickname = nickname.ifBlank { "Wild Tame" },
            level = level,
            gender = gender,
            baseStatSummary = stats.ifBlank { "Unspecified" },
            tamedDate = dateStr,
            notes = notes
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertTamedSpecimen(specimen)
        }
    }

    fun deleteTamedSpecimen(specimen: TamedSpecimenEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTamedSpecimen(specimen)
        }
    }

    fun updateCustomApkDownloadUrl(url: String) {
        com.example.data.CommunityPreferencesRepository.updateCustomApkDownloadUrl(url)
    }

    companion object {
        val ALL_DIET_FILTERS = listOf(
            "All",
            "Carnivore",
            "Herbivore",
            "Omnivore",
            "Piscivore",
            "Carrion / Scavenger",
            "Mineralvore",
            "Chitin / Insectivore",
            "Blood / Element"
        )

        fun matchesDietFilter(creature: CreatureEntity, selectedDiet: String): Boolean {
            val d = creature.diet.lowercase()
            val food = creature.preferredFood.lowercase()
            val id = creature.id.lowercase()
            return when (selectedDiet) {
                "All" -> true
                "Carnivore" -> d.contains("carnivore")
                "Herbivore" -> d.contains("herbivore")
                "Omnivore" -> d.contains("omnivore")
                "Piscivore" -> d.contains("piscivore") || d.contains("jellyfish") ||
                        id in setOf("baryonyx", "pelagornis", "ichthyornis", "otter", "megalodon", "xiphactinus", "mod_xiphactinus", "archelon", "mod_archelon")
                "Carrion / Scavenger" -> d.contains("carrion") || d.contains("scavenger") ||
                        food.contains("spoiled meat") || food.contains("corpse") || food.contains("carrion")
                "Mineralvore" -> d.contains("mineral") || d.contains("lithovore") ||
                        food.contains("sulfur") || food.contains("stone") || food.contains("crystal") || food.contains("metal") || food.contains("ambergris") ||
                        id in setOf("rock_elemental", "magmasaur", "gacha", "phoenix", "dunkleosteus", "doedicurus", "ankylosaurus")
                "Chitin / Insectivore" -> d.contains("chitin") || d.contains("insect") ||
                        food.contains("chitin") || food.contains("bug") ||
                        id in setOf("beelzebufo", "megatherium", "sinomacrops", "cosmo", "pulmonoscorpius", "araneo", "arthropleura")
                "Blood / Element" -> d.contains("blood") || d.contains("element") || d.contains("cosmic") || d.contains("flame") ||
                        food.contains("blood") || food.contains("element") || food.contains("nameless venom") ||
                        id in setOf("bloodstalker", "desmodus", "ferox", "enforcer", "voidwyrm", "astrodelphis", "astrocetus", "pyromane")
                else -> d.contains(selectedDiet.lowercase())
            }
        }
    }
}
