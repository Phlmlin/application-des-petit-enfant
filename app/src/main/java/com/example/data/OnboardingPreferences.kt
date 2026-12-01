package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.onboardingDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "petits_genies_prefs"
)

class OnboardingPreferences(private val context: Context) {
    private val keyOnboardingDone = booleanPreferencesKey("onboarding_completed")

    val onboardingCompletedFlow: Flow<Boolean> = context.applicationContext.onboardingDataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs -> prefs[keyOnboardingDone] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.applicationContext.onboardingDataStore.edit { prefs ->
            prefs[keyOnboardingDone] = completed
        }
    }
}
