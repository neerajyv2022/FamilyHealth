package com.familyhealth.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "subjects", indices = [Index(value = ["syncStatus"])])
data class SubjectEntity(
    @PrimaryKey val id: String,
    val householdId: String,
    val name: String,
    val dob: String? = null,
    val sex: String? = null,
    val relation: String? = null,
    val avatarUrl: String? = null,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val syncId: String = id,
    val createdAt: Long = System.currentTimeMillis(),
)
