package com.example.tableapplication.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.tableapplication.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object Keys {
        val serverUrl = stringPreferencesKey("server_url")
        val readKey = stringPreferencesKey("read_key")
        val writeKey = stringPreferencesKey("write_key")
        val selectedGroup = stringPreferencesKey("selected_group")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            serverUrl = prefs[Keys.serverUrl] ?: BuildConfig.DEFAULT_SERVER_URL,
            readKey = prefs[Keys.readKey] ?: BuildConfig.DEFAULT_READ_KEY,
            writeKey = prefs[Keys.writeKey] ?: BuildConfig.DEFAULT_WRITE_KEY,
            selectedGroup = prefs[Keys.selectedGroup].orEmpty()
        )
    }

    fun blockingSettings(): UserSettings = runBlocking {
        settingsFlow.first()
    }

    suspend fun saveAll(
        serverUrl: String,
        readKey: String,
        writeKey: String,
        selectedGroup: String
    ) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.serverUrl] = serverUrl
            prefs[Keys.readKey] = readKey
            prefs[Keys.writeKey] = writeKey
            prefs[Keys.selectedGroup] = selectedGroup
        }
    }

    suspend fun saveSelectedGroup(group: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.selectedGroup] = group
        }
    }

    suspend fun withSettingsUpdate(block: suspend (UserSettings) -> UserSettings) {
        val current = settingsFlow.first()
        val updated = block(current)
        saveAll(
            serverUrl = updated.serverUrl,
            readKey = updated.readKey,
            writeKey = updated.writeKey,
            selectedGroup = updated.selectedGroup
        )
    }
}
