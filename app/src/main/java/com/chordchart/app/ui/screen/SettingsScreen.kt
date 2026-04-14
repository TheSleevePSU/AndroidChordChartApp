package com.chordchart.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chordchart.app.data.model.AppSettings
import com.chordchart.app.data.model.FontChoice
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onDismiss: () -> Unit
) {
    // Keep local editable copy; save on back-press
    var local by remember { mutableStateOf(settings) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = {
                        // Validate and clamp: min must be < max
                        val clamped = local.copy(
                            minFontSizeSp = local.minFontSizeSp.coerceAtMost(local.maxFontSizeSp - 4f),
                            maxFontSizeSp = local.maxFontSizeSp.coerceAtLeast(local.minFontSizeSp + 4f)
                        )
                        onSettingsChanged(clamped)
                        onDismiss()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // --- Display ---
            SectionLabel("Display")

            SettingRow(label = "Dark Mode") {
                Switch(
                    checked = local.isDarkMode,
                    onCheckedChange = { local = local.copy(isDarkMode = it) }
                )
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))

            // --- Font Size ---
            SectionLabel("Font Size")

            Text(
                text = "Minimum: ${local.minFontSizeSp.roundToInt()}sp",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Slider(
                value = local.minFontSizeSp,
                onValueChange = { local = local.copy(minFontSizeSp = it) },
                valueRange = 8f..60f,
                steps = 51
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Maximum: ${local.maxFontSizeSp.roundToInt()}sp",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Slider(
                value = local.maxFontSizeSp,
                onValueChange = { local = local.copy(maxFontSizeSp = it) },
                valueRange = 40f..200f,
                steps = 159
            )

            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))

            // --- Font ---
            SectionLabel("Font")

            FontChoice.entries.forEach { choice ->
                SettingRow(label = choice.displayName()) {
                    RadioButton(
                        selected = local.fontChoice == choice,
                        onClick = { local = local.copy(fontChoice = choice) }
                    )
                }
                // Show a preview of the font
                Text(
                    text = "C  G  Am  F  |  Emadd9  Bb/D",
                    fontFamily = choice.previewFontFamily(),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun SettingRow(label: String, control: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        control()
    }
}

private fun FontChoice.displayName(): String = when (this) {
    FontChoice.SYSTEM -> "System Default"
    FontChoice.SERIF -> "Serif"
    FontChoice.MONOSPACE -> "Monospace"
    FontChoice.SANS_SERIF -> "Sans-Serif"
}

private fun FontChoice.previewFontFamily(): FontFamily = when (this) {
    FontChoice.SYSTEM -> FontFamily.Default
    FontChoice.SERIF -> FontFamily.Serif
    FontChoice.MONOSPACE -> FontFamily.Monospace
    FontChoice.SANS_SERIF -> FontFamily.SansSerif
}
