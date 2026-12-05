package com.familyhealth.data.repository

import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.familyhealth.data.local.dao.GlucoseReadingDao
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.data.local.entity.SyncStatus
import com.familyhealth.data.sync.SyncWorker
import com.familyhealth.domain.model.GlucoseReading
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GlucoseRepository @Inject constructor(
    private val dao: GlucoseReadingDao,
    private val workManager: WorkManager,
) {
    fun observeForSubject(subjectId: String): Flow<List<GlucoseReading>> =
        dao.observeForSubject(subjectId).map { list -> list.map { it.toDomain() } }

    suspend fun add(
        subjectId: String,
        ts: Long,
        valueMgdl: Float,
        mealContext: String,
        photoUrl: String?,
        note: String?,
    ): GlucoseReading {
        val entity = GlucoseReadingEntity(
            id = UUID.randomUUID().toString(),
            subjectId = subjectId,
            ts = ts,
            valueMgdl = valueMgdl,
            mealContext = mealContext,
            source = "manual",
            photoUrl = photoUrl,
            note = note,
            syncStatus = SyncStatus.PENDING,
        )
        dao.insert(entity)
        workManager.enqueueUniqueWork(
            SyncWorker.WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            SyncWorker.buildRequest(),
        )
        return entity.toDomain()
    }
}

private fun GlucoseReadingEntity.toDomain() = GlucoseReading(
    id = id,
    subjectId = subjectId,
    ts = ts,
    valueMgdl = valueMgdl,
    mealContext = mealContext,
    source = source,
    photoUrl = photoUrl,
    note = note,
    syncStatus = syncStatus,
)
