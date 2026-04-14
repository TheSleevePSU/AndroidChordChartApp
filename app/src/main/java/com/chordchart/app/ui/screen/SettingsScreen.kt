package com.chordchart.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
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
                        // Clamp all font sizes to valid ranges before saving
                        val clamped = local.copy(
                            labelFontSizeSp = local.labelFontSizeSp.coerceIn(10f, 30f),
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

            FontSizeField(
                label = "Labels (title & sections)",
                value = local.labelFontSizeSp,
                onValueChange = { local = local.copy(labelFontSizeSp = it) }
            )

            Spacer(Modifier.height(8.dp))

            FontSizeField(
                label = "Chords minimum",
                value = local.minFontSizeSp,
                onValueChange = { local = local.copy(minFontSizeSp = it) }
            )

            Spacer(Modifier.height(8.dp))

            FontSizeField(
                label = "Chords maximum",
                value = local.maxFontSizeSp,
                onValueChange = { local = local.copy(maxFontSizeSp = it) }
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

/**
 * A label + numeric text field row for entering a font size in sp.
 * Tracks raw text locally so mid-edit state (e.g. "1" while typing "14")
 * doesn't get clobbered. Only valid integer inputs update the parent value.
 */
@Composable
private fun FontSizeField(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    // Initialize from value once; don't reset on every recomposition
    var text by remember { mutableStateOf(value.roundToInt().toString()) }

    SettingRow(label = label) {
        OutlinedTextField(
            value = text,
            onValueChange = { input ->
                // Only allow digits, max 3 characters
                val filtered = input.filter { it.isDigit() }.take(3)
                text = filtered
                filtered.toFloatOrNull()?.let { onValueChange(it) }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            suffix = { Text("sp") },
            singleLine = true,
            modifier = Modifier.width(90.dp)
        )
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
