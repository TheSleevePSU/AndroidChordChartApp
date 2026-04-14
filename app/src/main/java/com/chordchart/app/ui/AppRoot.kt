package com.chordchart.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chordchart.app.ui.screen.ChordChartScreen
import com.chordchart.app.ui.screen.SettingsScreen
import com.chordchart.app.ui.theme.ChordChartTheme
import com.chordchart.app.viewmodel.MainViewModel

@Composable
fun AppRoot(vm: MainViewModel = viewModel()) {
    val settings by vm.settings.collectAsState()
    var showSettings by remember { mutableStateOf(false) }

    // SAF folder picker — takes persistable permission inside the ViewModel
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let { vm.onFolderSelected(it) }
    }

    ChordChartTheme(darkTheme = settings.isDarkMode) {
        Surface(modifier = Modifier.fillMaxSize()) {
            if (showSettings) {
                SettingsScreen(
                    settings = settings,
                    onSettingsChanged = { vm.updateSettings(it) },
                    onDismiss = { showSettings = false }
                )
            } else {
                ChordChartScreen(
                    onOpenFolder = { folderPickerLauncher.launch(null) },
                    onOpenSettings = { showSettings = true }
                )
            }
        }
    }
}
