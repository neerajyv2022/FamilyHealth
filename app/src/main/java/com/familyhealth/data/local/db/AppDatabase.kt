package com.familyhealth.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.familyhealth.data.local.dao.BpReadingDao
import com.familyhealth.data.local.dao.GlucoseReadingDao
import com.familyhealth.data.local.dao.SubjectDao
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.data.local.entity.SubjectEntity

@Database(
    entities = [
        SubjectEntity::class,
        BpReadingEntity::class,
        GlucoseReadingEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun bpReadingDao(): BpReadingDao
    abstract fun glucoseReadingDao(): GlucoseReadingDao

    companion object {
        const val NAME = "familyhealth.db"
    }
}
