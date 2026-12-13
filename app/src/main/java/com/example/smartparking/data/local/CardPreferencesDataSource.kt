package com.example.smartparking.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the resident's personal RFID card UID locally using Jetpack Preferences DataStore.
 */
@Singleton
class CardPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    val savedCardUid: Flow<String?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[SAVED_CARD_UID_KEY]?.takeIf { it.isNotBlank() }
        }

    suspend fun saveCardUid(uid: String) {
        dataStore.edit { preferences ->
            preferences[SAVED_CARD_UID_KEY] = uid.trim()
        }
    }

    suspend fun clearCardUid() {
        dataStore.edit { preferences ->
            preferences.remove(SAVED_CARD_UID_KEY)
        }
    }

    private companion object {
        val SAVED_CARD_UID_KEY = stringPreferencesKey("saved_card_uid")
    }
}
