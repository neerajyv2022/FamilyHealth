package com.familyhealth.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "bp_readings", indices = [Index(value = ["syncStatus"])])
data class BpReadingEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val ts: Long,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int? = null,
    val arm: String? = null,
    val position: String? = null,
    val source: String = "manual",
    val photoUrl: String? = null,
    val note: String? = null,
    val syncId: String = id,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
)
