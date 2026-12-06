package com.familyhealth.data.local.dao

import androidx.room.*
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface BpReadingDao {
    @Query("SELECT * FROM bp_readings WHERE subjectId = :subjectId ORDER BY ts DESC")
    fun observeForSubject(subjectId: String): Flow<List<BpReadingEntity>>

    @Query("SELECT * FROM bp_readings WHERE subjectId = :subjectId ORDER BY ts DESC LIMIT 1")
    suspend fun getLatestForSubject(subjectId: String): BpReadingEntity?

    @Query("SELECT * FROM bp_readings WHERE syncStatus = :status")
    suspend fun getPending(status: SyncStatus = SyncStatus.PENDING): List<BpReadingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reading: BpReadingEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(reading: BpReadingEntity)

    @Query("UPDATE bp_readings SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: SyncStatus)
}
