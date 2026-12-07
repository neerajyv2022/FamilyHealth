package com.familyhealth.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.familyhealth.data.remote.api.FamilyHealthApi
import com.familyhealth.data.sync.SeedWorker
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed interface BootstrapResult {
    data object Ready : BootstrapResult
    data object NeedsOnboarding : BootstrapResult
    data object SignedOut : BootstrapResult
    data object Offline : BootstrapResult
    data class Failed(val code: Int?) : BootstrapResult
}

@Singleton
class SessionRepository @Inject constructor(
    private val api: FamilyHealthApi,
    private val prefs: UserPreferencesRepository,
    private val workManager: WorkManager,
    @ApplicationContext context: Context,
) {
    private val bootstrapMutex = Mutex()
    private val connectivityManager = context.getSystemService(ConnectivityManager::class.java)

    val seedState: Flow<SeedState> = workManager
        .getWorkInfosForUniqueWorkFlow(SeedWorker.WORK_NAME)
        .map { workInfos ->
            val work = workInfos.firstOrNull {
                it.state == WorkInfo.State.ENQUEUED ||
                    it.state == WorkInfo.State.BLOCKED ||
                    it.state == WorkInfo.State.RUNNING
            } ?: workInfos.lastOrNull() ?: return@map SeedState.Idle
            when (work.state) {
                WorkInfo.State.ENQUEUED,
                WorkInfo.State.BLOCKED -> if (hasValidatedInternet()) SeedState.Running else SeedState.Failed(SeedFailure.Offline)
                WorkInfo.State.RUNNING -> SeedState.Running
                WorkInfo.State.SUCCEEDED -> SeedState.Done
                WorkInfo.State.FAILED,
                WorkInfo.State.CANCELLED -> when (work.outputData.getString(SeedWorker.OUTPUT_FAILURE)) {
                    SeedWorker.FAILURE_OFFLINE -> SeedState.Failed(SeedFailure.Offline)
                    SeedWorker.FAILURE_AUTH -> SeedState.Failed(SeedFailure.Auth)
                    else -> SeedState.Failed(SeedFailure.Server)
                }
            }
        }

    private fun hasValidatedInternet(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun retrySeed() {
        workManager.enqueueUniqueWork(
            SeedWorker.WORK_NAME,
            ExistingWorkPolicy.KEEP,
            SeedWorker.buildRequest(),
        )
    }

    suspend fun bootstrap(): BootstrapResult = bootstrapMutex.withLock {
        try {
            val response = api.getMe()
            when {
                response.isSuccessful -> {
                    val session = response.body() ?: return@withLock BootstrapResult.Failed(null)
                    prefs.userId = session.userId
                    prefs.householdId = session.householdId
                    prefs.householdType = session.householdType
                    retrySeed()
                    BootstrapResult.Ready
                }
                response.code() == 404 -> BootstrapResult.NeedsOnboarding
                response.code() == 401 -> {
                    FirebaseAuth.getInstance().signOut()
                    prefs.clear()
                    BootstrapResult.SignedOut
                }
                else -> BootstrapResult.Failed(response.code())
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IOException) {
            BootstrapResult.Offline
        } catch (_: Exception) {
            BootstrapResult.Failed(null)
        }
    }
}

sealed interface SeedState {
    data object Idle : SeedState
    data object Running : SeedState
    data object Done : SeedState
    data class Failed(val reason: SeedFailure) : SeedState
}

enum class SeedFailure { Offline, Server, Auth }
