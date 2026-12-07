package com.familyhealth.data.repository

import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.familyhealth.data.local.dao.GlucoseReadingDao
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.data.local.entity.SyncStatus
import com.familyhealth.data.remote.api.FamilyHealthApi
import com.familyhealth.data.sync.SyncWorker
import com.familyhealth.domain.model.GlucoseReading
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GlucoseRepository @Inject constructor(
    private val dao: GlucoseReadingDao,
    private val workManager: WorkManager,
    private val api: FamilyHealthApi,
) {
    fun observeForSubject(subjectId: String): Flow<List<GlucoseReading>> =
        dao.observeForSubject(subjectId).map { list -> list.map { it.toDomain() } }

    suspend fun seedFromServer(subjectId: String) {
        val response = api.getGlucoseReadings(subjectId)
        if (!response.isSuccessful) throw SeedRequestException(response.code())
        response.body().orEmpty().forEach { remote ->
            dao.insertIfAbsent(
                GlucoseReadingEntity(
                    id = remote.id,
                    subjectId = remote.subjectId,
                    ts = Instant.parse(remote.ts).toEpochMilli(),
                    valueMgdl = remote.valueMgdl,
                    mealContext = remote.mealContext,
                    source = remote.source,
                    photoUrl = remote.photoUrl,
                    note = remote.note,
                    syncStatus = SyncStatus.SYNCED,
                )
            )
        }
    }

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
            ExistingWorkPolicy.KEEP,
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
