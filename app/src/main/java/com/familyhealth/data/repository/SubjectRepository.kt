package com.familyhealth.data.repository

import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.familyhealth.data.local.dao.SubjectDao
import com.familyhealth.data.local.entity.SubjectEntity
import com.familyhealth.data.local.entity.SyncStatus
import com.familyhealth.data.remote.api.FamilyHealthApi
import com.familyhealth.data.sync.SyncWorker
import com.familyhealth.domain.model.Subject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubjectRepository @Inject constructor(
    private val dao: SubjectDao,
    private val workManager: WorkManager,
    private val api: FamilyHealthApi,
) {
    fun observeAll(): Flow<List<Subject>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun seedFromServer(): List<Subject> {
        val response = api.getSubjects()
        if (!response.isSuccessful) throw SeedRequestException(response.code())
        val subjects = response.body().orEmpty().map { remote ->
            SubjectEntity(
                id = remote.id,
                householdId = remote.householdId,
                name = remote.name,
                dob = remote.dob,
                sex = remote.sex,
                relation = remote.relation,
                avatarUrl = remote.avatarUrl,
                syncStatus = SyncStatus.SYNCED,
            ).also { dao.insertIfAbsent(it) }
        }
        return subjects.map { it.toDomain() }
    }

    suspend fun add(
        name: String,
        dob: String?,
        sex: String?,
        relation: String?,
        avatarUrl: String?,
        householdId: String,
    ): Subject {
        val entity = SubjectEntity(
            id = UUID.randomUUID().toString(),
            householdId = householdId,
            name = name,
            dob = dob,
            sex = sex,
            relation = relation,
            avatarUrl = avatarUrl,
            syncStatus = SyncStatus.PENDING,
        )
        dao.insert(entity)
        enqueueSyncWork()
        return entity.toDomain()
    }

    suspend fun update(subject: Subject) {
        dao.update(
            SubjectEntity(
                id = subject.id,
                householdId = subject.householdId,
                name = subject.name,
                dob = subject.dob,
                sex = subject.sex,
                relation = subject.relation,
                avatarUrl = subject.avatarUrl,
                syncStatus = SyncStatus.PENDING,
            )
        )
        enqueueSyncWork()
    }

    suspend fun archive(id: String) {
        dao.delete(id)
    }

    private fun enqueueSyncWork() {
        workManager.enqueueUniqueWork(
            SyncWorker.WORK_NAME,
            ExistingWorkPolicy.KEEP,
            SyncWorker.buildRequest(),
        )
    }
}

private fun SubjectEntity.toDomain() = Subject(
    id = id,
    householdId = householdId,
    name = name,
    dob = dob,
    sex = sex,
    relation = relation,
    avatarUrl = avatarUrl,
    syncStatus = syncStatus,
)
