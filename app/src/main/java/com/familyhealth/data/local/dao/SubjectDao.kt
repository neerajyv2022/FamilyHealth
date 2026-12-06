package com.familyhealth.data.local.dao

import androidx.room.*
import com.familyhealth.data.local.entity.SubjectEntity
import com.familyhealth.data.local.entity.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY createdAt ASC")
    fun observeAll(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE syncStatus = :status")
    suspend fun getPending(status: SyncStatus = SyncStatus.PENDING): List<SubjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subject: SubjectEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(subject: SubjectEntity)

    @Update
    suspend fun update(subject: SubjectEntity)

    @Query("UPDATE subjects SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: SyncStatus)

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun delete(id: String)
}
