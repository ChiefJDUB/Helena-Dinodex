package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DossierSubmissionDao {
    @Query("SELECT * FROM dossier_submissions ORDER BY submittedAtMillis DESC")
    fun getAllSubmissions(): Flow<List<DossierSubmissionEntity>>

    @Query("SELECT * FROM dossier_submissions WHERE status = 'PENDING' ORDER BY submittedAtMillis DESC")
    fun getPendingSubmissions(): Flow<List<DossierSubmissionEntity>>

    @Query("SELECT * FROM dossier_submissions WHERE status = 'PENDING' ORDER BY submittedAtMillis DESC")
    suspend fun getPendingSubmissionsList(): List<DossierSubmissionEntity>

    @Query("SELECT * FROM dossier_submissions WHERE creatureId = :creatureId AND status = 'PENDING' ORDER BY submittedAtMillis DESC")
    fun getPendingForCreature(creatureId: String): Flow<List<DossierSubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: DossierSubmissionEntity)

    @Query("UPDATE dossier_submissions SET status = :status, reviewedAtMillis = :reviewedAtMillis, reviewedBy = :reviewedBy WHERE submissionId = :submissionId")
    suspend fun updateSubmissionStatus(
        submissionId: String,
        status: String,
        reviewedAtMillis: Long,
        reviewedBy: String
    )

    @Query("SELECT * FROM dossier_submissions WHERE submissionId = :submissionId LIMIT 1")
    suspend fun getSubmissionById(submissionId: String): DossierSubmissionEntity?
}
