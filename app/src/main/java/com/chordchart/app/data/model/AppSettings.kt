package com.chordchart.app.data.model

import androidx.compose.ui.text.font.FontFamily

data class AppSettings(
    val isDarkMode: Boolean = false,
    val labelFontSizeSp: Float = 14f,
    val minFontSizeSp: Float = 12f,
    val maxFontSizeSp: Float = 120f,
    val fontChoice: FontChoice = FontChoice.SYSTEM
)

enum class FontChoice {
    SYSTEM,
    SERIF,
    MONOSPACE,
    SANS_SERIF
}

fun FontChoice.toFontFamily(): FontFamily = when (this) {
    FontChoice.SYSTEM -> FontFamily.Default
    FontChoice.SERIF -> FontFamily.Serif
    FontChoice.MONOSPACE -> FontFamily.Monospace
    FontChoice.SANS_SERIF -> FontFamily.SansSerif
}
