package com.chordchart.app.data.repository

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.chordchart.app.data.model.Song
import com.chordchart.app.data.parser.ChordChartParser

/**
 * Loads songs from a SAF (Storage Access Framework) folder URI.
 *
 * Set list files are identified by the "setlist_" prefix in their filename.
 * When a set list is active, songs are ordered according to that set list.
 * Songs not mentioned in the set list appear alphabetically after set list songs.
 */
class SongRepository(private val context: Context) {

    data class LoadResult(
        val songs: List<Song>,
        val setListFiles: List<SetListFile>
    )

    data class SetListFile(
        val fileName: String,
        val displayName: String,
        val orderedSongNames: List<String>
    )

    /**
     * Load all songs and set list files from the given folder URI.
     * Songs are sorted alphabetically by default.
     */
    fun loadFromFolder(folderUri: Uri): LoadResult {
        val folder = DocumentFile.fromTreeUri(context, folderUri) ?: return LoadResult(emptyList(), emptyList())

        val mdFiles = folder.listFiles()
            .filter { it.isFile && it.name?.endsWith(".md", ignoreCase = true) == true }

        val setListFiles = mutableListOf<SetListFile>()
        val songs = mutableListOf<Song>()

        for (file in mdFiles) {
            val fileName = file.name ?: continue
            val content = readContent(file.uri) ?: continue

            if (ChordChartParser.isSetListFile(fileName)) {
                val names = ChordChartParser.parseSetList(content)
                setListFiles.add(
                    SetListFile(
                        fileName = fileName,
                        displayName = fileName
                            .removePrefix("setlist_")
                            .removeSuffix(".md")
                            .replace('_', ' ')
                            .replaceFirstChar { it.uppercase() },
                        orderedSongNames = names
                    )
                )
            } else {
                val song = ChordChartParser.parse(content, file.uri.toString(), fileName)
                if (song != null) songs.add(song)
            }
        }

        songs.sortBy { it.fileName.lowercase() }

        return LoadResult(songs, setListFiles.sortedBy { it.fileName.lowercase() })
    }

    /**
     * Apply a set list ordering to a list of songs.
     * Songs mentioned in the set list come first in that order.
     * Remaining songs follow alphabetically.
     */
    fun applySetList(songs: List<Song>, setList: SetListFile): List<Song> {
        val songsByName = songs.associateBy { it.fileName.removeSuffix(".md").lowercase() }
        val ordered = setList.orderedSongNames.mapNotNull { name ->
            songsByName[name.lowercase()]
        }
        val orderedKeys = ordered.map { it.fileName.lowercase() }.toSet()
        val remaining = songs.filter { it.fileName.lowercase() !in orderedKeys }
        return ordered + remaining
    }

    private fun readContent(uri: Uri): String? {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() }
        }.getOrNull()
    }
}
