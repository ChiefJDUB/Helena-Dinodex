package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CreatureDao {
    @Query("SELECT * FROM creatures ORDER BY name COLLATE NOCASE ASC")
    fun getAllCreatures(): Flow<List<CreatureEntity>>

    @Query("SELECT * FROM creatures ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAllCreaturesList(): List<CreatureEntity>

    @Query("SELECT * FROM creatures WHERE id = :id LIMIT 1")
    fun getCreatureById(id: String): Flow<CreatureEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreatures(creatures: List<CreatureEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreature(creature: CreatureEntity)

    @Update
    suspend fun updateCreature(creature: CreatureEntity)

    @Delete
    suspend fun deleteCreature(creature: CreatureEntity)

    @Query("UPDATE creatures SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("UPDATE creatures SET localImageUri = :localImageUri WHERE id = :id")
    suspend fun updateLocalImageUri(id: String, localImageUri: String?)

    @Query("SELECT COUNT(*) FROM creatures")
    suspend fun getCreatureCount(): Int

    @Query("SELECT * FROM tamed_specimens WHERE creatureId = :creatureId ORDER BY id DESC")
    fun getTamedSpecimens(creatureId: String): Flow<List<TamedSpecimenEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTamedSpecimen(specimen: TamedSpecimenEntity)

    @Delete
    suspend fun deleteTamedSpecimen(specimen: TamedSpecimenEntity)

    @Query("DELETE FROM creatures WHERE isModded = 1 AND modName = :modName")
    suspend fun deleteModdedByModName(modName: String)

    @Query("DELETE FROM creatures WHERE id IN (:ids)")
    suspend fun deleteCreaturesByIds(ids: List<String>)
}
