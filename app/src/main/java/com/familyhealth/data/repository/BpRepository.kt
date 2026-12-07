package com.familyhealth.data.repository

import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.familyhealth.data.local.dao.BpReadingDao
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.SyncStatus
import com.familyhealth.data.remote.api.FamilyHealthApi
import com.familyhealth.data.sync.SyncWorker
import com.familyhealth.domain.model.BpReading
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BpRepository @Inject constructor(
    private val dao: BpReadingDao,
    private val workManager: WorkManager,
    private val api: FamilyHealthApi,
) {
    fun observeForSubject(subjectId: String): Flow<List<BpReading>> =
        dao.observeForSubject(subjectId).map { list -> list.map { it.toDomain() } }

    suspend fun seedFromServer(subjectId: String) {
        val response = api.getBpReadings(subjectId)
        if (!response.isSuccessful) throw SeedRequestException(response.code())
        response.body().orEmpty().forEach { remote ->
            dao.insertIfAbsent(
                BpReadingEntity(
                    id = remote.id,
                    subjectId = remote.subjectId,
                    ts = Instant.parse(remote.ts).toEpochMilli(),
                    systolic = remote.systolic,
                    diastolic = remote.diastolic,
                    pulse = remote.pulse,
                    arm = remote.arm,
                    position = remote.position,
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
        systolic: Int,
        diastolic: Int,
        pulse: Int?,
        arm: String?,
        position: String?,
        photoUrl: String?,
        note: String?,
    ): BpReading {
        val entity = BpReadingEntity(
            id = UUID.randomUUID().toString(),
            subjectId = subjectId,
            ts = ts,
            systolic = systolic,
            diastolic = diastolic,
            pulse = pulse,
            arm = arm,
            position = position,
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

private fun BpReadingEntity.toDomain() = BpReading(
    id = id,
    subjectId = subjectId,
    ts = ts,
    systolic = systolic,
    diastolic = diastolic,
    pulse = pulse,
    arm = arm,
    position = position,
    source = source,
    photoUrl = photoUrl,
    note = note,
    syncStatus = syncStatus,
)
