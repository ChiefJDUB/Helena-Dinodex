package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Represents a pending, approved, or rejected edited dossier / creator submission
 * for a modded creature. Every modded dino edit enters PENDING status and requires
 * explicit acceptance by the App Creator before updating the live CreatureEntity.
 */
@Entity(tableName = "dossier_submissions")
data class DossierSubmissionEntity(
    @PrimaryKey
    val submissionId: String = UUID.randomUUID().toString(),
    val creatureId: String,
    val creatureName: String,
    val modName: String,
    val modId: String,
    val submissionType: String = "SURVIVOR_STUDY", // "CREATOR_SUBMISSION" or "SURVIVOR_STUDY"
    val submittedBy: String = "Survivor",
    val submitterNote: String = "",
    val creatorVersionTag: String = "",
    val markCreatorVerified: Boolean = false,
    val speciesName: String = "",
    val timePeriod: String = "",
    val diet: String = "",
    val temperament: String = "",
    val tamingMethod: String = "",
    val preferredFood: String = "",
    val baseHealth: Int = 0,
    val baseStamina: Int = 0,
    val baseWeight: Int = 0,
    val baseMelee: Int = 0,
    val baseTorpor: Int = 0,
    val saddleLevel: Int = 0,
    val wildNotes: String = "",
    val domesticatedNotes: String = "",
    val tamingStrategy: String = "",
    val specialAbilities: String = "",
    val spawnCommand: String = "",
    val localImageUri: String? = null,
    val dossierUrl: String? = null,
    val status: String = STATUS_PENDING, // PENDING, APPROVED, REJECTED
    val submittedAtMillis: Long = System.currentTimeMillis(),
    val reviewedAtMillis: Long? = null,
    val reviewedBy: String? = null
) {
    fun applyToCreature(existing: CreatureEntity): CreatureEntity {
        val trimmedUrl = dossierUrl?.trim().orEmpty()
        val hasPopulatedDetails = speciesName.isNotBlank() ||
            wildNotes.isNotBlank() ||
            domesticatedNotes.isNotBlank() ||
            tamingStrategy.isNotBlank() ||
            specialAbilities.isNotBlank() ||
            spawnCommand.isNotBlank() ||
            preferredFood.isNotBlank() ||
            baseHealth > 0 ||
            baseTorpor > 0 ||
            (trimmedUrl.isNotBlank() && trimmedUrl != CreatureEntity.BLANK_DOSSIER_URL) ||
            !localImageUri.isNullOrBlank()

        val resolvedUrl = when {
            trimmedUrl.isNotBlank() -> trimmedUrl
            !localImageUri.isNullOrBlank() -> existing.dossierUrl?.takeIf { it != CreatureEntity.BLANK_DOSSIER_URL } ?: ""
            hasPopulatedDetails -> existing.dossierUrl?.takeIf { it != CreatureEntity.BLANK_DOSSIER_URL } ?: ""
            else -> CreatureEntity.BLANK_DOSSIER_URL
        }

        val resolvedIconKey = when {
            markCreatorVerified || submissionType == TYPE_CREATOR_SUBMISSION -> "creator_verified_dossier"
            hasPopulatedDetails && existing.iconKey == "blank_dossier" -> "custom_dossier"
            else -> existing.iconKey
        }

        return existing.copy(
            speciesName = speciesName.ifBlank { existing.speciesName },
            timePeriod = timePeriod.ifBlank { existing.timePeriod.ifBlank { if (hasPopulatedDetails) "Prehistoric" else "TBD" } },
            diet = diet.ifBlank { existing.diet.ifBlank { if (hasPopulatedDetails) "Carnivore" else "TBD" } },
            temperament = temperament.ifBlank { existing.temperament.ifBlank { if (hasPopulatedDetails) "Territorial" else "TBD" } },
            tamingMethod = tamingMethod.ifBlank { existing.tamingMethod.ifBlank { if (hasPopulatedDetails) "Knockout" else "TBD" } },
            preferredFood = preferredFood.ifBlank { existing.preferredFood },
            baseHealth = if (baseHealth > 0) baseHealth else existing.baseHealth,
            baseStamina = if (baseStamina > 0) baseStamina else existing.baseStamina,
            baseWeight = if (baseWeight > 0) baseWeight else existing.baseWeight,
            baseMelee = if (baseMelee > 0) baseMelee else existing.baseMelee,
            baseTorpor = if (baseTorpor > 0) baseTorpor else existing.baseTorpor,
            saddleLevel = if (saddleLevel > 0) saddleLevel else existing.saddleLevel,
            wildNotes = wildNotes.ifBlank { existing.wildNotes },
            domesticatedNotes = domesticatedNotes.ifBlank { existing.domesticatedNotes },
            tamingStrategy = tamingStrategy.ifBlank { existing.tamingStrategy },
            specialAbilities = specialAbilities.ifBlank { existing.specialAbilities },
            spawnCommand = spawnCommand.ifBlank { existing.spawnCommand },
            localImageUri = localImageUri ?: existing.localImageUri,
            dossierUrl = resolvedUrl,
            iconKey = resolvedIconKey,
            modName = submittedBy.takeIf { submissionType == TYPE_CREATOR_SUBMISSION && it.isNotBlank() } ?: existing.modName
        )
    }

    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_APPROVED = "APPROVED"
        const val STATUS_REJECTED = "REJECTED"

        const val TYPE_CREATOR_SUBMISSION = "CREATOR_SUBMISSION"
        const val TYPE_SURVIVOR_STUDY = "SURVIVOR_STUDY"
    }
}
