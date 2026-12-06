package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "creatures")
data class CreatureEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val speciesName: String,
    val timePeriod: String = "Late Cretaceous",
    val diet: String, // Carnivore, Herbivore, Omnivore, Piscivore
    val temperament: String, // Aggressive, Docile, Territorial, Skittish, Opportunistic
    val tamingMethod: String, // Knockout, Passive, Special Mechanic, Untameable
    val preferredFood: String,
    val tamingStrategy: String = "",
    val wildNotes: String = "",
    val domesticatedNotes: String = "",
    val baseHealth: Int = 1000,
    val baseStamina: Int = 300,
    val baseOxygen: Int = 150,
    val baseFood: Int = 2000,
    val baseWeight: Int = 400,
    val baseMelee: Int = 100,
    val baseTorpor: Int = 800,
    val torporDepletionRate: String = "Medium", // Very Slow, Slow, Medium, Fast, Extreme
    val saddleLevel: Int = 0,
    val saddleCrafting: String = "",
    val specialAbilities: String = "",
    val harvestingRatings: String = "", // Formatted summary of harvesting proficiencies
    val spawnCommand: String = "",
    val isModded: Boolean = false,
    val modName: String = "",
    val modId: String = "",
    val pageNumber: Int = 1,
    val isFavorite: Boolean = false,
    val iconKey: String = "default",
    // Local URI path to dossier images (content:// or file:// or app-internal URI)
    val localImageUri: String? = null,
    // Remote dossier image URL
    val dossierUrl: String? = null,
    // Dododex integration data
    val kibbleType: String = "",
    val dododexTamingFood: String = "",
    val tranqDartsRequired150: Int = 0,
    val tranqArrowsRequired150: Int = 0,
    val tamingTimeMinutes150: Int = 0,
    val carryableBy: String = "",
    val fitsThrough: String = "",
    val rideable: Boolean = true,
    val breedable: Boolean = true
) {
    val dossierImageUri: String?
        get() = dossierUrl ?: localImageUri

    val baseDamage: Int
        get() = baseMelee

    val carryWeight: Int
        get() = baseWeight

    /**
     * Returns true when this creature is an unpopulated blank dossier (e.g. a TBD mod entry
     * awaiting official mod documentation or user-created dossier notes/stats).
     */
    fun isBlankDossier(): Boolean {
        if (!localImageUri.isNullOrBlank()) return false
        return dossierUrl == BLANK_DOSSIER_URL ||
            (speciesName.isBlank() && wildNotes.isBlank() && domesticatedNotes.isBlank() &&
                tamingStrategy.isBlank() && spawnCommand.isBlank() &&
                preferredFood.isBlank() && specialAbilities.isBlank() &&
                baseHealth == 0 && baseTorpor == 0)
    }

    /**
     * Returns only the creature's name with any mod name prefix or suffix removed,
     * for display in lists, grids, indexes, and scanners before clicking into a dossier.
     */
    fun listDisplayName(): String = formatCreatureNameWithoutMod(name, modName, isModded)

    /**
     * Returns the scientific species name without trailing mod pack tags,
     * for display on list cards and index rows before clicking into a dossier.
     */
    fun listDisplaySpecies(): String = formatSpeciesWithoutMod(speciesName, modName, isModded)

    companion object {
        const val BLANK_DOSSIER_URL = "blank://dossier"

        fun blankTbdDossier(
            id: String,
            name: String,
            modName: String,
            modId: String,
            pageNumber: Int
        ): CreatureEntity {
            return CreatureEntity(
                id = id,
                name = name,
                speciesName = "",
                timePeriod = "TBD",
                diet = "TBD",
                temperament = "TBD",
                tamingMethod = "TBD",
                preferredFood = "",
                tamingStrategy = "",
                wildNotes = "",
                domesticatedNotes = "",
                baseHealth = 0,
                baseStamina = 0,
                baseOxygen = 0,
                baseFood = 0,
                baseWeight = 0,
                baseMelee = 0,
                baseTorpor = 0,
                torporDepletionRate = "TBD",
                saddleLevel = 0,
                saddleCrafting = "",
                specialAbilities = "",
                harvestingRatings = "",
                spawnCommand = "",
                isModded = true,
                modName = modName,
                modId = modId,
                pageNumber = pageNumber,
                iconKey = "blank_dossier",
                dossierUrl = BLANK_DOSSIER_URL,
                kibbleType = "",
                dododexTamingFood = "",
                tranqDartsRequired150 = 0,
                tranqArrowsRequired150 = 0,
                tamingTimeMinutes150 = 0,
                carryableBy = "",
                fitsThrough = "",
                rideable = false,
                breedable = false
            )
        }

        private val KNOWN_MOD_PREFIXES = listOf(
            "birdwatcher's collection ",
            "birdwatcher's ",
            "birdwatchers ",
            "birdwatcher ",
            "bc ",
            "guishan's collection ",
            "guishan's ",
            "guishans ",
            "guishan ",
            "gsc ",
            "additional creatures: wild ark ",
            "additional creatures: ",
            "additional creatures ",
            "wild ark ",
            "moro's ",
            "moros ",
            "moro ",
            "paleo ark: ascended ",
            "paleo ark: ",
            "paleo ark ",
            "paleo ",
            "pyria standalones: ",
            "pyria ",
            "cyrus' dragons: ",
            "cyrus' ",
            "cyrus ",
            "ark additions: the ascended ",
            "ark additions: ",
            "ark additions ",
            "kami's feral critters: ",
            "kami's ",
            "kamis ",
            "kami ",
            "marniimods: ",
            "marnii mods: ",
            "marnii ",
            "prehistoric beasts ",
            "dragontopia ",
            "aquaria ",
            "modded "
        )

        private val KNOWN_MOD_TAG_KEYWORDS = listOf(
            "birdwatcher",
            "gsc",
            "guishan",
            "wild ark",
            "pyria",
            "moro",
            "paleo",
            "cyrus",
            "sparky",
            "s-series",
            "s-dinos",
            "ark additions",
            "kami",
            "marnii",
            "dragontopia",
            "aquaria",
            "prehistoric beasts",
            "modded",
            "server mod"
        )

        fun formatCreatureNameWithoutMod(
            rawName: String,
            modName: String = "",
            isModded: Boolean = false
        ): String {
            var current = rawName.trim()
            if (current.isEmpty()) return current

            // Handle "S-Stegosaurus & S-Dinos" style pack labels
            if (current.equals("S-Stegosaurus & S-Dinos", ignoreCase = true)) {
                return "Stegosaurus"
            }

            // Build dynamic candidate prefixes from creature's own modName
            val dynamicPrefixes = mutableListOf<String>()
            val trimmedMod = modName.trim()
            if (isModded && trimmedMod.isNotBlank() &&
                !trimmedMod.contains("Official", ignoreCase = true)
            ) {
                val modCandidates = linkedSetOf<String>()
                modCandidates.add(trimmedMod)
                trimmedMod.substringBefore(":").trim().takeIf { it.length >= 3 }?.let { modCandidates.add(it) }
                trimmedMod.substringAfter(":", "").trim().takeIf { it.length >= 3 }?.let { modCandidates.add(it) }
                trimmedMod.substringBefore("(").trim().takeIf { it.length >= 3 }?.let { modCandidates.add(it) }
                val firstWord = trimmedMod.split(" ", ":", "-").firstOrNull()?.trim().orEmpty()
                if (firstWord.length >= 3) {
                    modCandidates.add(firstWord)
                    if (firstWord.endsWith("'s", ignoreCase = true)) {
                        val root = firstWord.dropLast(2)
                        if (root.length >= 3) {
                            modCandidates.add(root)
                            modCandidates.add("${root}s")
                        }
                    }
                }
                for (candidate in modCandidates) {
                    dynamicPrefixes.add("$candidate ")
                    dynamicPrefixes.add("$candidate: ")
                    dynamicPrefixes.add("$candidate - ")
                }
            }

            val allPrefixes = (dynamicPrefixes + KNOWN_MOD_PREFIXES)
                .distinctBy { it.lowercase() }
                .sortedByDescending { it.length }

            var changed = true
            while (changed) {
                changed = false
                for (prefix in allPrefixes) {
                    if (current.startsWith(prefix, ignoreCase = true)) {
                        val stripped = current.substring(prefix.length).trim()
                        if (stripped.isNotBlank()) {
                            current = stripped
                            changed = true
                            break
                        }
                    }
                }
                if (!changed && isModded && (current.startsWith("S-", ignoreCase = true) || current.startsWith("X-", ignoreCase = true))) {
                    if (trimmedMod.contains("S-Dinos", ignoreCase = true)) {
                        val stripped = current.substring(2).trim()
                        if (stripped.isNotBlank()) {
                            current = stripped
                            changed = true
                        }
                    }
                }
            }

            // Strip any trailing "(ModName)" or "[ModName]" attached to the creature name
            val trailingParenRegex = Regex("\\s*[\\(\\[]([^\\)\\]]+)[\\)\\]]\\s*$")
            val match = trailingParenRegex.find(current)
            if (match != null) {
                val inner = match.groupValues[1].trim()
                val modMatch = isModReference(inner, trimmedMod)
                if (modMatch) {
                    val stripped = current.removeRange(match.range).trim()
                    if (stripped.isNotBlank()) {
                        current = stripped
                    }
                }
            }

            return current.ifBlank { rawName.trim() }
        }

        fun formatSpeciesWithoutMod(
            rawSpecies: String,
            modName: String = "",
            isModded: Boolean = false
        ): String {
            var current = rawSpecies.trim()
            if (current.isEmpty()) return current

            val trailingParenRegex = Regex("\\s*\\(([^)]+)\\)\\s*$")
            val match = trailingParenRegex.find(current)
            if (match != null) {
                val inner = match.groupValues[1].trim()
                if (isModReference(inner, modName)) {
                    val stripped = current.removeRange(match.range).trim()
                    if (stripped.isNotBlank()) {
                        current = stripped
                    }
                }
            }

            if (isModded && (modName.contains("Paleo", ignoreCase = true) || current.endsWith(" paleo", ignoreCase = true))) {
                val stripped = current.replace(Regex("\\s+paleo$", RegexOption.IGNORE_CASE), "").trim()
                if (stripped.isNotBlank()) {
                    current = stripped
                }
            }

            return current.ifBlank { rawSpecies.trim() }
        }

        private fun isModReference(text: String, modName: String): Boolean {
            val lower = text.lowercase()
            if (KNOWN_MOD_TAG_KEYWORDS.any { lower.contains(it) }) return true
            val trimmedMod = modName.trim()
            if (trimmedMod.isNotBlank() && !trimmedMod.contains("Official", ignoreCase = true)) {
                val modTokens = trimmedMod.lowercase()
                    .split(" ", ":", "-", "(", ")")
                    .map { it.trim().removeSuffix("'s") }
                    .filter { it.length >= 3 && it !in setOf("the", "ark", "and", "pack", "ascended", "collection", "standalones", "freemium") }
                if (modTokens.any { token -> lower.contains(token) }) {
                    return true
                }
            }
            return false
        }
    }
}

@Entity(tableName = "tamed_specimens")
data class TamedSpecimenEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val creatureId: String,
    val nickname: String,
    val level: Int,
    val gender: String, // Male, Female, Unknown
    val baseStatSummary: String,
    val tamedDate: String,
    val notes: String
)
