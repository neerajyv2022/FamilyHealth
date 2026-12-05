package com.familyhealth.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "glucose_readings", indices = [Index(value = ["syncStatus"])])
data class GlucoseReadingEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val ts: Long,
    val valueMgdl: Float,
    val mealContext: String,
    val source: String = "manual",
    val photoUrl: String? = null,
    val note: String? = null,
    val syncId: String = id,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
)
