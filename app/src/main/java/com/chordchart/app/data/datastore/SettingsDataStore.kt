package com.chordchart.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chordchart.app.data.model.AppSettings
import com.chordchart.app.data.model.FontChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chord_chart_prefs")

class SettingsDataStore(private val context: Context) {

    companion object {
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_LABEL_FONT = floatPreferencesKey("label_font_sp")
        val KEY_MIN_FONT = floatPreferencesKey("min_font_sp")
        val KEY_MAX_FONT = floatPreferencesKey("max_font_sp")
        val KEY_FONT_CHOICE = stringPreferencesKey("font_choice")
        val KEY_FOLDER_URI = stringPreferencesKey("folder_uri")
        val KEY_LAST_SONG_INDEX = intPreferencesKey("last_song_index")
        val KEY_ACTIVE_SET_LIST = stringPreferencesKey("active_set_list")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            isDarkMode = prefs[KEY_DARK_MODE] ?: false,
            labelFontSizeSp = prefs[KEY_LABEL_FONT] ?: 14f,
            minFontSizeSp = prefs[KEY_MIN_FONT] ?: 12f,
            maxFontSizeSp = prefs[KEY_MAX_FONT] ?: 120f,
            fontChoice = runCatching {
                FontChoice.valueOf(prefs[KEY_FONT_CHOICE] ?: FontChoice.SYSTEM.name)
            }.getOrDefault(FontChoice.SYSTEM)
        )
    }

    val folderUriFlow: Flow<String?> = context.dataStore.data.map { it[KEY_FOLDER_URI] }

    val lastSongIndexFlow: Flow<Int> = context.dataStore.data.map { it[KEY_LAST_SONG_INDEX] ?: 0 }

    val activeSetListFlow: Flow<String?> = context.dataStore.data.map { it[KEY_ACTIVE_SET_LIST] }

    suspend fun saveSettings(settings: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = settings.isDarkMode
            prefs[KEY_LABEL_FONT] = settings.labelFontSizeSp
            prefs[KEY_MIN_FONT] = settings.minFontSizeSp
            prefs[KEY_MAX_FONT] = settings.maxFontSizeSp
            prefs[KEY_FONT_CHOICE] = settings.fontChoice.name
        }
    }

    suspend fun saveFolderUri(uri: String) {
        context.dataStore.edit { it[KEY_FOLDER_URI] = uri }
    }

    suspend fun saveLastSongIndex(index: Int) {
        context.dataStore.edit { it[KEY_LAST_SONG_INDEX] = index }
    }

    suspend fun saveActiveSetList(fileName: String?) {
        context.dataStore.edit { prefs ->
            if (fileName == null) {
                prefs.remove(KEY_ACTIVE_SET_LIST)
            } else {
                prefs[KEY_ACTIVE_SET_LIST] = fileName
            }
        }
    }
}
