package dk.jsdfj.droidbooru.data.repositories

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserPreferencesRepository(
    val dataStore: DataStore<Preferences>
) {
    companion object {
        val API_KEY_KEY = stringPreferencesKey("api_key")
        const val API_KEY_DEFAULT = ""
        val WEBSITE_KEY = stringPreferencesKey("website")
        const val WEBSITE_DEFAULT = "https://gelbooru.com"
        val DEFAULT_SEARCH_KEY = stringPreferencesKey("defaults_search")
        const val DEFAULT_SEARCH_DEFAULT = "roxy_migurdia sitting rating:general"
    }

    fun apiKeyFlow(): Flow<String> = dataStore.data.map { preferences ->
        preferences[API_KEY_KEY] ?: API_KEY_DEFAULT
    }
    suspend fun setApiKey(apiKey: String) {
        dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[API_KEY_KEY] = apiKey
            }
        }
    }

    fun websiteFlow(): Flow<String> = dataStore.data.map { preferences ->
        preferences[WEBSITE_KEY] ?: WEBSITE_DEFAULT
    }
    suspend fun setWebsite(website: String) {
        dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[WEBSITE_KEY] = website
            }
        }
    }

    fun defaultSearchFlow(): Flow<String> = dataStore.data.map { preferences ->
        preferences[DEFAULT_SEARCH_KEY] ?: DEFAULT_SEARCH_DEFAULT
    }
    suspend fun setDefaultSearch(defaultSearch: String) {
        dataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[DEFAULT_SEARCH_KEY] = defaultSearch
            }
        }
    }
}