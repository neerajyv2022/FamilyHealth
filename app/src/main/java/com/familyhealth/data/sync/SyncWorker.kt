package com.familyhealth.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.familyhealth.data.local.dao.BpReadingDao
import com.familyhealth.data.local.dao.GlucoseReadingDao
import com.familyhealth.data.local.dao.SubjectDao
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.data.local.entity.SubjectEntity
import com.familyhealth.data.local.entity.SyncStatus
import com.familyhealth.data.remote.api.FamilyHealthApi
import com.familyhealth.data.remote.dto.CreateBpReadingRequest
import com.familyhealth.data.remote.dto.CreateGlucoseReadingRequest
import com.familyhealth.data.remote.dto.CreateSubjectRequest
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val api: FamilyHealthApi,
    private val subjectDao: SubjectDao,
    private val bpDao: BpReadingDao,
    private val glucoseDao: GlucoseReadingDao,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        var anyFailed = false

        // Subjects must sync before readings (FK dependency on server)
        for (subject in subjectDao.getPending()) {
            if (!syncSubject(subject)) anyFailed = true
        }

        for (bp in bpDao.getPending()) {
            if (!syncBp(bp)) anyFailed = true
        }

        for (glucose in glucoseDao.getPending()) {
            if (!syncGlucose(glucose)) anyFailed = true
        }

        return if (anyFailed) Result.retry() else Result.success()
    }

    private suspend fun syncSubject(s: SubjectEntity): Boolean {
        return try {
            val res = api.createSubject(
                CreateSubjectRequest(
                    name = s.name,
                    dob = s.dob,
                    sex = s.sex,
                    relation = s.relation,
                    avatarUrl = s.avatarUrl,
                    syncId = s.syncId,
                )
            )
            if (res.isSuccessful || res.code() == 409) {
                subjectDao.updateSyncStatus(s.id, SyncStatus.SYNCED)
                true
            } else {
                subjectDao.updateSyncStatus(s.id, SyncStatus.FAILED)
                false
            }
        } catch (e: Exception) {
            subjectDao.updateSyncStatus(s.id, SyncStatus.FAILED)
            false
        }
    }

    private suspend fun syncBp(bp: BpReadingEntity): Boolean {
        return try {
            val res = api.createBpReading(
                CreateBpReadingRequest(
                    subjectId = bp.subjectId,
                    ts = epochMillisToIso(bp.ts),
                    systolic = bp.systolic,
                    diastolic = bp.diastolic,
                    pulse = bp.pulse,
                    arm = bp.arm,
                    position = bp.position,
                    source = bp.source,
                    photoUrl = bp.photoUrl,
                    note = bp.note,
                    syncId = bp.syncId,
                )
            )
            if (res.isSuccessful || res.code() == 409) {
                bpDao.updateSyncStatus(bp.id, SyncStatus.SYNCED)
                true
            } else {
                bpDao.updateSyncStatus(bp.id, SyncStatus.FAILED)
                false
            }
        } catch (e: Exception) {
            bpDao.updateSyncStatus(bp.id, SyncStatus.FAILED)
            false
        }
    }

    private suspend fun syncGlucose(g: GlucoseReadingEntity): Boolean {
        return try {
            val res = api.createGlucoseReading(
                CreateGlucoseReadingRequest(
                    subjectId = g.subjectId,
                    ts = epochMillisToIso(g.ts),
                    valueMgdl = g.valueMgdl,
                    mealContext = g.mealContext,
                    source = g.source,
                    photoUrl = g.photoUrl,
                    note = g.note,
                    syncId = g.syncId,
                )
            )
            if (res.isSuccessful || res.code() == 409) {
                glucoseDao.updateSyncStatus(g.id, SyncStatus.SYNCED)
                true
            } else {
                glucoseDao.updateSyncStatus(g.id, SyncStatus.FAILED)
                false
            }
        } catch (e: Exception) {
            glucoseDao.updateSyncStatus(g.id, SyncStatus.FAILED)
            false
        }
    }

    private fun epochMillisToIso(millis: Long): String =
        DateTimeFormatter.ISO_INSTANT.format(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC))

    companion object {
        const val WORK_NAME = "SyncWorker"
        const val PERIODIC_WORK_NAME = "SyncWorkerPeriodic"

        fun buildRequest(): OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, java.util.concurrent.TimeUnit.SECONDS)
                .build()

        fun buildPeriodicRequest(): PeriodicWorkRequest =
            PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                .build()
    }
}
