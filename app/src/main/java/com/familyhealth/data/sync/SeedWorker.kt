package com.familyhealth.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkerParameters
import com.familyhealth.data.repository.BpRepository
import com.familyhealth.data.repository.GlucoseRepository
import com.familyhealth.data.repository.SeedRequestException
import com.familyhealth.data.repository.SubjectRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException

@HiltWorker
class SeedWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val subjectRepository: SubjectRepository,
    private val bpRepository: BpRepository,
    private val glucoseRepository: GlucoseRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        subjectRepository.seedFromServer().forEach { subject ->
            bpRepository.seedFromServer(subject.id)
            glucoseRepository.seedFromServer(subject.id)
        }
        Result.success()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: SeedRequestException) {
        val failure = if (error.statusCode == 401 || error.statusCode == 403) FAILURE_AUTH else FAILURE_SERVER
        Result.failure(Data.Builder().putString(OUTPUT_FAILURE, failure).build())
    } catch (_: IOException) {
        Result.failure(Data.Builder().putString(OUTPUT_FAILURE, FAILURE_OFFLINE).build())
    } catch (_: Exception) {
        Result.failure(Data.Builder().putString(OUTPUT_FAILURE, FAILURE_SERVER).build())
    }

    companion object {
        const val WORK_NAME = "seed"
        const val OUTPUT_FAILURE = "failure"
        const val FAILURE_OFFLINE = "offline"
        const val FAILURE_SERVER = "server"
        const val FAILURE_AUTH = "auth"

        fun buildRequest(): OneTimeWorkRequest = OneTimeWorkRequestBuilder<SeedWorker>()
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
    }
}
