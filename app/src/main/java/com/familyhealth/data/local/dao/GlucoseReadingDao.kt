package com.familyhealth.data.local.dao

import androidx.room.*
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface GlucoseReadingDao {
    @Query("SELECT * FROM glucose_readings WHERE subjectId = :subjectId ORDER BY ts DESC")
    fun observeForSubject(subjectId: String): Flow<List<GlucoseReadingEntity>>

    @Query("SELECT * FROM glucose_readings WHERE subjectId = :subjectId ORDER BY ts DESC LIMIT 1")
    suspend fun getLatestForSubject(subjectId: String): GlucoseReadingEntity?

    @Query("SELECT * FROM glucose_readings WHERE syncStatus = :status")
    suspend fun getPending(status: SyncStatus = SyncStatus.PENDING): List<GlucoseReadingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reading: GlucoseReadingEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(reading: GlucoseReadingEntity)

    @Query("UPDATE glucose_readings SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: SyncStatus)
}
