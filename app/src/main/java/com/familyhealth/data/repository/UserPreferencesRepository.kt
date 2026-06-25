package com.familyhealth.data.repository

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    var userId: String
        get() = prefs.getString("user_id", "") ?: ""
        set(v) = prefs.edit { putString("user_id", v) }

    var householdId: String
        get() = prefs.getString("household_id", "") ?: ""
        set(v) = prefs.edit { putString("household_id", v) }

    var householdType: String
        get() = prefs.getString("household_type", "family") ?: "family"
        set(v) = prefs.edit { putString("household_type", v) }

    val isIndividual: Boolean get() = householdType == "individual"

    fun clear() = prefs.edit { clear() }
}
