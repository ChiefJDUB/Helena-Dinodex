package com.example.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository adhering to the Repository Pattern for abstracting
 * Room database access for Ark creatures and tamed specimens.
 */
class CreatureRepository(private val creatureDao: CreatureDao) {

    val allCreatures: Flow<List<CreatureEntity>> = creatureDao.getAllCreatures()

    fun getCreatureById(id: String): Flow<CreatureEntity?> = creatureDao.getCreatureById(id)

    suspend fun insertCreatures(creatures: List<CreatureEntity>) {
        creatureDao.insertCreatures(creatures)
    }

    suspend fun insertCreature(creature: CreatureEntity) {
        creatureDao.insertCreature(creature)
    }

    suspend fun updateCreature(creature: CreatureEntity) {
        creatureDao.updateCreature(creature)
    }

    suspend fun deleteCreature(creature: CreatureEntity) {
        creatureDao.deleteCreature(creature)
    }

    suspend fun setFavorite(id: String, isFavorite: Boolean) {
        creatureDao.setFavorite(id, isFavorite)
    }

    suspend fun updateLocalImageUri(id: String, localImageUri: String?) {
        creatureDao.updateLocalImageUri(id, localImageUri)
    }

    suspend fun getCreatureCount(): Int = creatureDao.getCreatureCount()

    fun getTamedSpecimens(creatureId: String): Flow<List<TamedSpecimenEntity>> {
        return creatureDao.getTamedSpecimens(creatureId)
    }

    suspend fun insertTamedSpecimen(specimen: TamedSpecimenEntity) {
        creatureDao.insertTamedSpecimen(specimen)
    }

    suspend fun deleteTamedSpecimen(specimen: TamedSpecimenEntity) {
        creatureDao.deleteTamedSpecimen(specimen)
    }

    suspend fun deleteModdedByModName(modName: String) {
        creatureDao.deleteModdedByModName(modName)
    }
}
