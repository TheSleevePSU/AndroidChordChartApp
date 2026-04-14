package com.chordchart.app.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chordchart.app.data.datastore.SettingsDataStore
import com.chordchart.app.data.model.AppSettings
import com.chordchart.app.data.model.Song
import com.chordchart.app.data.repository.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsDataStore = SettingsDataStore(application)
    private val songRepository = SongRepository(application)

    // --- Settings ---
    val settings: StateFlow<AppSettings> = settingsDataStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    // --- Songs and navigation ---
    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _currentSongIndex = MutableStateFlow(0)
    val currentSongIndex: StateFlow<Int> = _currentSongIndex.asStateFlow()

    val currentSong: StateFlow<Song?> = combine(_songs, _currentSongIndex) { list, idx ->
        list.getOrNull(idx)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // --- Set lists ---
    private val _setListFiles = MutableStateFlow<List<SongRepository.SetListFile>>(emptyList())
    val setListFiles: StateFlow<List<SongRepository.SetListFile>> = _setListFiles.asStateFlow()

    private val _activeSetList = MutableStateFlow<SongRepository.SetListFile?>(null)
    val activeSetList: StateFlow<SongRepository.SetListFile?> = _activeSetList.asStateFlow()

    // All songs loaded from disk (unsorted by set list)
    private var allSongs: List<Song> = emptyList()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            val folderUri = settingsDataStore.folderUriFlow.firstOrNull()
            val lastIndex = settingsDataStore.lastSongIndexFlow.firstOrNull() ?: 0
            val activeSetListName = settingsDataStore.activeSetListFlow.firstOrNull()

            if (folderUri != null) {
                loadFolder(Uri.parse(folderUri), restoreIndex = lastIndex, activeSetListName = activeSetListName)
            }
        }
    }

    fun onFolderSelected(uri: Uri) {
        viewModelScope.launch {
            // Take persistable URI permission — critical for SAF access across app restarts
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            getApplication<Application>().contentResolver
                .takePersistableUriPermission(uri, flags)
            settingsDataStore.saveFolderUri(uri.toString())
            // Clear active set list when opening a new folder
            settingsDataStore.saveActiveSetList(null)
            loadFolder(uri, restoreIndex = 0, activeSetListName = null)
        }
    }

    private suspend fun loadFolder(uri: Uri, restoreIndex: Int, activeSetListName: String?) {
        _isLoading.value = true
        val result = songRepository.loadFromFolder(uri)
        allSongs = result.songs
        _setListFiles.value = result.setListFiles

        // Restore active set list if one was saved
        val setList = result.setListFiles.firstOrNull { it.fileName == activeSetListName }
        _activeSetList.value = setList

        val orderedSongs = if (setList != null) {
            songRepository.applySetList(allSongs, setList)
        } else {
            allSongs
        }

        _songs.value = orderedSongs
        _currentSongIndex.value = restoreIndex.coerceIn(0, (orderedSongs.size - 1).coerceAtLeast(0))
        _isLoading.value = false
    }

    fun navigateNext() {
        val size = _songs.value.size
        if (size == 0) return
        val newIndex = (_currentSongIndex.value + 1) % size
        setCurrentIndex(newIndex)
    }

    fun navigatePrevious() {
        val size = _songs.value.size
        if (size == 0) return
        val newIndex = if (_currentSongIndex.value == 0) size - 1 else _currentSongIndex.value - 1
        setCurrentIndex(newIndex)
    }

    fun jumpToSong(index: Int) {
        val size = _songs.value.size
        if (size == 0) return
        setCurrentIndex(index.coerceIn(0, size - 1))
    }

    fun selectSetList(setList: SongRepository.SetListFile?) {
        _activeSetList.value = setList
        val orderedSongs = if (setList != null) {
            songRepository.applySetList(allSongs, setList)
        } else {
            allSongs
        }
        _songs.value = orderedSongs
        _currentSongIndex.value = 0
        viewModelScope.launch {
            settingsDataStore.saveActiveSetList(setList?.fileName)
            settingsDataStore.saveLastSongIndex(0)
        }
    }

    fun updateSettings(newSettings: AppSettings) {
        viewModelScope.launch { settingsDataStore.saveSettings(newSettings) }
    }

    private fun setCurrentIndex(index: Int) {
        _currentSongIndex.value = index
        viewModelScope.launch { settingsDataStore.saveLastSongIndex(index) }
    }
}
