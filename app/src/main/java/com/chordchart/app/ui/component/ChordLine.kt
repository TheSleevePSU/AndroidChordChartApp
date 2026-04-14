package com.chordchart.app.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

/**
 * Renders chord tokens with wrapping that NEVER breaks a token across lines.
 *
 * Each space-separated chord (e.g. "Emadd9", "F#m7", "Bb/D") is treated as an
 * atomic unit. FlowRow places each token on the next row as a whole when it doesn't
 * fit — softWrap=false on each Text ensures the token itself is never split internally.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChordLine(
    chords: String,
    textStyle: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val tokens = chords.split(" ").filter { it.isNotBlank() }

    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy((textStyle.fontSize.value * 0.6f).dp)
    ) {
        tokens.forEach { chord ->
            Text(
                text = chord,
                style = textStyle,
                color = color,
                softWrap = false  // CRITICAL: prevents this token from wrapping internally
            )
        }
    }
}
