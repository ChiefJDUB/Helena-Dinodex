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
