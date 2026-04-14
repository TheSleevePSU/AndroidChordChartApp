package com.chordchart.app.data.model

data class Song(
    val title: String,
    val sections: List<SongSection>,
    val sourceUri: String,
    val fileName: String
)

data class SongSection(
    val heading: String,
    val chords: String
)
