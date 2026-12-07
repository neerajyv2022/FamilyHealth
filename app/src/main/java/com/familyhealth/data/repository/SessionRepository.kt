package com.familyhealth.data.repository

import com.familyhealth.data.remote.api.FamilyHealthApi
import com.google.firebase.auth.FirebaseAuth
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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
) {
    private val bootstrapMutex = Mutex()

    suspend fun bootstrap(): BootstrapResult = bootstrapMutex.withLock {
        try {
            val response = api.getMe()
            when {
                response.isSuccessful -> {
                    val session = response.body() ?: return@withLock BootstrapResult.Failed(null)
                    prefs.userId = session.userId
                    prefs.householdId = session.householdId
                    prefs.householdType = session.householdType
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
