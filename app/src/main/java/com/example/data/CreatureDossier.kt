package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity representing an Ark creature dossier entry.
 * Stores comprehensive species classification, behavior, taming food preferences,
 * base telemetry, saddle requirements, and Helena Walker lore.
 */
@Entity(tableName = "creature_dossiers")
data class CreatureDossier(
    @PrimaryKey
    val id: String,
    val name: String,
    val speciesName: String,
    val timePeriod: String,
    val diet: String, // Carnivore, Herbivore, Omnivore, Piscivore
    val temperament: String, // Aggressive, Docile, Territorial, Skittish, Opportunistic
    val tamingMethod: String, // Knockout, Passive, Special Mechanic, Untameable
    val preferredFood: String, // e.g. Exceptional Kibble, Raw Mutton, Crops
    val tamingStrategy: String,
    val wildNotes: String,
    val domesticatedNotes: String,
    val baseHealth: Int,
    val baseStamina: Int,
    val baseOxygen: Int,
    val baseFood: Int,
    val baseWeight: Int,
    val baseMelee: Int,
    val baseTorpor: Int,
    val torporDepletionRate: String,
    val saddleLevel: Int,
    val saddleCrafting: String,
    val specialAbilities: String,
    val harvestingRatings: String,
    val spawnCommand: String,
    val isModded: Boolean = false,
    val modName: String = "",
    val modId: String = "",
    val pageNumber: Int = 1,
    val isFavorite: Boolean = false,
    val iconKey: String = "default",
    val localImageUri: String? = null,
    val dossierUrl: String? = null,
    val kibbleType: String = "",
    val dododexTamingFood: String = "",
    val tranqDartsRequired150: Int = 0,
    val tranqArrowsRequired150: Int = 0,
    val tamingTimeMinutes150: Int = 0,
    val carryableBy: String = "",
    val fitsThrough: String = "",
    val rideable: Boolean = true,
    val breedable: Boolean = true
)

/**
 * Helper mapper to convert CreatureEntity to CreatureDossier
 */
fun CreatureEntity.toDossier(): CreatureDossier = CreatureDossier(
    id = id,
    name = name,
    speciesName = speciesName,
    timePeriod = timePeriod,
    diet = diet,
    temperament = temperament,
    tamingMethod = tamingMethod,
    preferredFood = preferredFood,
    tamingStrategy = tamingStrategy,
    wildNotes = wildNotes,
    domesticatedNotes = domesticatedNotes,
    baseHealth = baseHealth,
    baseStamina = baseStamina,
    baseOxygen = baseOxygen,
    baseFood = baseFood,
    baseWeight = baseWeight,
    baseMelee = baseMelee,
    baseTorpor = baseTorpor,
    torporDepletionRate = torporDepletionRate,
    saddleLevel = saddleLevel,
    saddleCrafting = saddleCrafting,
    specialAbilities = specialAbilities,
    harvestingRatings = harvestingRatings,
    spawnCommand = spawnCommand,
    isModded = isModded,
    modName = modName,
    modId = modId,
    pageNumber = pageNumber,
    isFavorite = isFavorite,
    iconKey = iconKey,
    localImageUri = localImageUri,
    dossierUrl = dossierUrl,
    kibbleType = kibbleType,
    dododexTamingFood = dododexTamingFood,
    tranqDartsRequired150 = tranqDartsRequired150,
    tranqArrowsRequired150 = tranqArrowsRequired150,
    tamingTimeMinutes150 = tamingTimeMinutes150,
    carryableBy = carryableBy,
    fitsThrough = fitsThrough,
    rideable = rideable,
    breedable = breedable
)

/**
 * Helper mapper to convert CreatureDossier to CreatureEntity
 */
fun CreatureDossier.toEntity(): CreatureEntity = CreatureEntity(
    id = id,
    name = name,
    speciesName = speciesName,
    timePeriod = timePeriod,
    diet = diet,
    temperament = temperament,
    tamingMethod = tamingMethod,
    preferredFood = preferredFood,
    tamingStrategy = tamingStrategy,
    wildNotes = wildNotes,
    domesticatedNotes = domesticatedNotes,
    baseHealth = baseHealth,
    baseStamina = baseStamina,
    baseOxygen = baseOxygen,
    baseFood = baseFood,
    baseWeight = baseWeight,
    baseMelee = baseMelee,
    baseTorpor = baseTorpor,
    torporDepletionRate = torporDepletionRate,
    saddleLevel = saddleLevel,
    saddleCrafting = saddleCrafting,
    specialAbilities = specialAbilities,
    harvestingRatings = harvestingRatings,
    spawnCommand = spawnCommand,
    isModded = isModded,
    modName = modName,
    modId = modId,
    pageNumber = pageNumber,
    isFavorite = isFavorite,
    iconKey = iconKey,
    localImageUri = localImageUri,
    dossierUrl = dossierUrl,
    kibbleType = kibbleType,
    dododexTamingFood = dododexTamingFood,
    tranqDartsRequired150 = tranqDartsRequired150,
    tranqArrowsRequired150 = tranqArrowsRequired150,
    tamingTimeMinutes150 = tamingTimeMinutes150,
    carryableBy = carryableBy,
    fitsThrough = fitsThrough,
    rideable = rideable,
    breedable = breedable
)
