package edu.istu.achipiga.lb5.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.searchDataStore by preferencesDataStore("flight_search_prefs")

private val departureIataKey = stringPreferencesKey("departure_iata")

class SearchPreferences(context: Context) {
    private val appContext = context.applicationContext

    fun lastSavedDepartureIata(): Flow<String?> {
        return appContext.searchDataStore.data.map { prefs ->
            prefs[departureIataKey]?.takeIf { it.isNotBlank() }
        }
    }

    suspend fun saveLastDepartureIata(iata: String?) {
        appContext.searchDataStore.edit { prefs ->
            if (iata.isNullOrBlank()) {
                prefs.remove(departureIataKey)
            } else {
                prefs[departureIataKey] = iata
            }
        }
    }
}
