package com.chordchart.app.data.parser

import com.chordchart.app.data.model.Song
import com.chordchart.app.data.model.SongSection

/**
 * Parses markdown chord chart files into Song objects.
 *
 * File format:
 *   # Song Title          <- H1: song title
 *   ## Verse              <- H2: section heading
 *   C G Am F              <- chord content (space-separated tokens)
 *   ## Chorus
 *   F C G Am
 *
 * Set list files use the naming convention "setlist_*.md" and contain
 * a plain list of song names (one per line), matched to .md filenames.
 */
object ChordChartParser {

    /**
     * Parse a markdown string into a Song.
     * Returns null if content is empty or unparseable.
     */
    fun parse(content: String, sourceUri: String, fileName: String): Song? {
        val lines = content.lines()
        val meaningful = lines.filter { it.isNotBlank() }
        if (meaningful.isEmpty()) return null

        val title = lines.firstOrNull { it.startsWith("# ") }
            ?.removePrefix("# ")
            ?.trim()
            ?: fileName.removeSuffix(".md")

        val sections = mutableListOf<SongSection>()
        var currentHeading = ""
        val currentChords = StringBuilder()

        for (line in lines) {
            when {
                line.startsWith("## ") -> {
                    // Flush previous section before starting a new one
                    if (currentChords.isNotBlank()) {
                        sections.add(SongSection(currentHeading, currentChords.toString().trim()))
                        currentChords.clear()
                    }
                    currentHeading = line.removePrefix("## ").trim()
                }
                line.startsWith("# ") -> {
                    // Title line — already captured above, skip
                }
                line.isNotBlank() -> {
                    if (currentChords.isNotEmpty()) currentChords.append(" ")
                    currentChords.append(line.trim())
                }
                // Blank lines between chord lines are intentionally ignored
            }
        }

        // Flush the final section
        if (currentChords.isNotBlank()) {
            sections.add(SongSection(currentHeading, currentChords.toString().trim()))
        }

        return Song(title, sections, sourceUri, fileName)
    }

    /**
     * Parse a set list file — returns ordered list of song names (without .md extension).
     * Lines beginning with '#' or blank lines are skipped.
     */
    fun parseSetList(content: String): List<String> {
        return content.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("#") }
    }

    /**
     * Returns true if the given filename follows the set list naming convention.
     * Set list files must be named with the "setlist_" prefix, e.g. "setlist_friday.md".
     */
    fun isSetListFile(fileName: String): Boolean {
        return fileName.startsWith("setlist_", ignoreCase = true)
    }
}
