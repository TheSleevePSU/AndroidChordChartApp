package com.chordchart.app.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chordchart.app.data.model.AppSettings
import com.chordchart.app.data.model.Song
import com.chordchart.app.data.model.toFontFamily

/**
 * Displays a chord chart, auto-sizing the font to fill the available screen space.
 *
 * Uses SubcomposeLayout to binary-search (8 iterations) for the largest font size
 * where all content fits without scrolling. Falls back to vertical scrolling if
 * content can't fit even at the minimum font size.
 */
@Composable
fun ChordChartContent(
    song: Song,
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val fontFamily = settings.fontChoice.toFontFamily()

    val labelFontSizeSp = settings.labelFontSizeSp

    var optimalFontSp by remember(song, settings.minFontSizeSp, settings.maxFontSizeSp, settings.fontChoice, labelFontSizeSp) {
        mutableFloatStateOf(settings.maxFontSizeSp)
    }
    var needsScrolling by remember(song, settings.minFontSizeSp, settings.maxFontSizeSp, settings.fontChoice, labelFontSizeSp) {
        mutableStateOf(false)
    }

    SubcomposeLayout(modifier = modifier) { constraints ->
        val availableHeight = constraints.maxHeight
        val availableWidth = constraints.maxWidth

        // Binary search for the optimal chord font size over 8 iterations.
        // Label (title + headings) font is fixed; only chord text grows/shrinks.
        // 8 iterations gives < 0.5sp resolution across any range up to 200sp wide.
        var lo = settings.minFontSizeSp
        var hi = settings.maxFontSizeSp
        var bestFit = lo
        var fitsAtBest = false

        repeat(8) {
            val mid = (lo + hi) / 2f
            val probe = subcompose("probe_$mid") {
                ChordChartBody(song = song, fontSizeSp = mid, labelFontSizeSp = labelFontSizeSp, fontFamily = fontFamily)
            }.first()
            val measured = probe.measure(
                Constraints(maxWidth = availableWidth, maxHeight = Int.MAX_VALUE)
            )
            if (measured.height <= availableHeight) {
                bestFit = mid
                fitsAtBest = true
                lo = mid
            } else {
                hi = mid
            }
        }

        optimalFontSp = bestFit
        needsScrolling = !fitsAtBest

        // Render the final content at the selected font size
        val content = subcompose("final") {
            val scrollMod = if (needsScrolling) {
                Modifier.verticalScroll(rememberScrollState())
            } else {
                Modifier
            }
            ChordChartBody(
                song = song,
                fontSizeSp = optimalFontSp,
                labelFontSizeSp = labelFontSizeSp,
                fontFamily = fontFamily,
                modifier = scrollMod
            )
        }.first()

        val placed = content.measure(constraints)
        layout(placed.width, placed.height) {
            placed.place(0, 0)
        }
    }
}

@Composable
private fun ChordChartBody(
    song: Song,
    fontSizeSp: Float,
    labelFontSizeSp: Float,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    val chordColor = MaterialTheme.colorScheme.onBackground
    val labelColor = chordColor.copy(alpha = 0.9f)
    val dividerColor = chordColor.copy(alpha = 0.35f)
    val chordStyle = TextStyle(fontSize = fontSizeSp.sp, fontFamily = fontFamily)
    val titleStyle = TextStyle(fontSize = labelFontSizeSp.sp, fontFamily = fontFamily)
    val headingStyle = TextStyle(fontSize = labelFontSizeSp.sp, fontFamily = fontFamily)
    val verticalPad = (fontSizeSp * 0.25f).dp.coerceAtLeast(4.dp)
    val dividerThickness = (fontSizeSp * 0.05f).dp.coerceAtLeast(1.dp)

    Column(modifier = modifier.fillMaxWidth()) {

        // Song title — fixed label font size
        Text(
            text = song.title,
            style = titleStyle,
            color = labelColor,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = verticalPad)
        )

        // Divider below title
        HorizontalDivider(color = chordColor, thickness = dividerThickness)

        song.sections.forEachIndexed { index, section ->

            // Divider between sections (lighter)
            if (index > 0) {
                HorizontalDivider(
                    color = dividerColor,
                    thickness = dividerThickness,
                    modifier = Modifier.padding(vertical = verticalPad / 2)
                )
            }

            // Section heading (e.g. "Verse", "Chorus") — fixed label font size, omitted if blank
            if (section.heading.isNotBlank()) {
                Text(
                    text = section.heading,
                    style = headingStyle,
                    color = labelColor,
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = verticalPad / 2,
                        bottom = verticalPad / 4
                    )
                )
            }

            // Chord tokens — dynamic font size, pure color
            ChordLine(
                chords = section.chords,
                textStyle = chordStyle,
                color = chordColor
            )
        }
    }
}
