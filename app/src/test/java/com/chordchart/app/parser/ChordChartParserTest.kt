package com.chordchart.app.parser

import com.chordchart.app.data.parser.ChordChartParser
import org.junit.Assert.*
import org.junit.Test

class ChordChartParserTest {

    @Test
    fun `parse simple song with title and sections`() {
        val md = """
            # My Song

            ## Verse
            C G Am F

            ## Chorus
            F C G Am
        """.trimIndent()

        val song = ChordChartParser.parse(md, "uri://test", "mysong.md")

        assertNotNull(song)
        assertEquals("My Song", song!!.title)
        assertEquals(2, song.sections.size)
        assertEquals("Verse", song.sections[0].heading)
        assertEquals("C G Am F", song.sections[0].chords)
        assertEquals("Chorus", song.sections[1].heading)
        assertEquals("F C G Am", song.sections[1].chords)
    }

    @Test
    fun `song with no explicit title uses filename without extension`() {
        val md = """
            ## Verse
            C G
        """.trimIndent()

        val song = ChordChartParser.parse(md, "uri://test", "untitled_song.md")

        assertNotNull(song)
        assertEquals("untitled_song", song!!.title)
    }

    @Test
    fun `chord content spanning multiple lines in same section is joined`() {
        val md = """
            # Multi Line

            ## Verse
            C G
            Am F
            G C
        """.trimIndent()

        val song = ChordChartParser.parse(md, "uri://test", "test.md")

        assertNotNull(song)
        assertEquals(1, song!!.sections.size)
        assertEquals("C G Am F G C", song.sections[0].chords)
    }

    @Test
    fun `complex chord names are preserved as single tokens`() {
        val md = """
            # Complex Chords

            ## Verse
            Emadd9 F#m7 Bb/D Gsus4
        """.trimIndent()

        val song = ChordChartParser.parse(md, "uri://test", "test.md")

        assertNotNull(song)
        val chords = song!!.sections[0].chords
        assertTrue("Emadd9 should be a single token", chords.contains("Emadd9"))
        assertTrue("F#m7 should be a single token", chords.contains("F#m7"))
        assertTrue("Bb/D should be a single token", chords.contains("Bb/D"))
    }

    @Test
    fun `section with no heading is allowed`() {
        val md = """
            # Song Title
            C G Am F
        """.trimIndent()

        val song = ChordChartParser.parse(md, "uri://test", "test.md")

        assertNotNull(song)
        assertEquals(1, song!!.sections.size)
        assertEquals("", song.sections[0].heading)
        assertEquals("C G Am F", song.sections[0].chords)
    }

    @Test
    fun `empty content returns null`() {
        val song = ChordChartParser.parse("", "uri://test", "empty.md")
        assertNull(song)
    }

    @Test
    fun `blank lines only returns null`() {
        val song = ChordChartParser.parse("   \n\n   \n", "uri://test", "blank.md")
        assertNull(song)
    }

    @Test
    fun `parse set list returns ordered song names`() {
        val md = """
            Song Two
            Song One
            Amazing Grace
        """.trimIndent()

        val order = ChordChartParser.parseSetList(md)
        assertEquals(listOf("Song Two", "Song One", "Amazing Grace"), order)
    }

    @Test
    fun `parse set list ignores blank lines and comment lines`() {
        val md = """
            # This is a comment

            Song One

            Song Two
        """.trimIndent()

        val order = ChordChartParser.parseSetList(md)
        assertEquals(listOf("Song One", "Song Two"), order)
    }

    @Test
    fun `isSetListFile detects setlist_ prefix`() {
        assertTrue(ChordChartParser.isSetListFile("setlist_friday.md"))
        assertTrue(ChordChartParser.isSetListFile("setlist_saturday_night.md"))
        assertTrue(ChordChartParser.isSetListFile("SETLIST_main.md"))
        assertFalse(ChordChartParser.isSetListFile("amazing_grace.md"))
        assertFalse(ChordChartParser.isSetListFile("my_setlist.md"))
    }

    @Test
    fun `song title is trimmed of whitespace`() {
        val md = "# My Song   \n## Verse\nC G"
        val song = ChordChartParser.parse(md, "uri://test", "test.md")
        assertEquals("My Song", song!!.title)
    }
}
