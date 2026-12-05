package com.familyhealth.data.local.db

import androidx.room.Database
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun bpReadingDao(): BpReadingDao
    abstract fun glucoseReadingDao(): GlucoseReadingDao

    companion object {
        const val NAME = "familyhealth.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_subjects_syncStatus ON subjects(syncStatus)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_bp_readings_syncStatus ON bp_readings(syncStatus)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_glucose_readings_syncStatus ON glucose_readings(syncStatus)")
            }
        }
    }
}
