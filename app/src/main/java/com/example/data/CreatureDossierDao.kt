package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for persisting and querying CreatureDossier entities in Room.
 */
@Dao
interface CreatureDossierDao {
    @Query("SELECT * FROM creature_dossiers ORDER BY pageNumber ASC, name ASC")
    fun getAllDossiers(): Flow<List<CreatureDossier>>

    @Query("SELECT * FROM creature_dossiers WHERE id = :id LIMIT 1")
    fun getDossierById(id: String): Flow<CreatureDossier?>

    @Query("SELECT * FROM creature_dossiers WHERE diet LIKE '%' || :diet || '%'")
    fun getDossiersByDiet(diet: String): Flow<List<CreatureDossier>>

    @Query("SELECT * FROM creature_dossiers WHERE isFavorite = 1")
    fun getFavoriteDossiers(): Flow<List<CreatureDossier>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDossier(dossier: CreatureDossier)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDossiers(dossiers: List<CreatureDossier>)

    @Update
    suspend fun updateDossier(dossier: CreatureDossier)

    @Delete
    suspend fun deleteDossier(dossier: CreatureDossier)

    @Query("UPDATE creature_dossiers SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("SELECT COUNT(*) FROM creature_dossiers")
    suspend fun getDossierCount(): Int

    @Query("DELETE FROM creature_dossiers WHERE isModded = 1 AND modName = :modName")
    suspend fun deleteModdedByModName(modName: String)
}
