package com.chordchart.app.ui.screen

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chordchart.app.ui.component.ChordChartContent
import com.chordchart.app.ui.component.SongQueueSheet
import com.chordchart.app.viewmodel.MainViewModel

private const val SWIPE_THRESHOLD_PX = 60f

@Composable
fun ChordChartScreen(
    onOpenFolder: () -> Unit,
    onOpenSettings: () -> Unit,
    vm: MainViewModel = viewModel()
) {
    val songs by vm.songs.collectAsState()
    val currentSong by vm.currentSong.collectAsState()
    val currentIndex by vm.currentSongIndex.collectAsState()
    val settings by vm.settings.collectAsState()
    val setListFiles by vm.setListFiles.collectAsState()
    val activeSetList by vm.activeSetList.collectAsState()

    var showQueue by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(songs.size) {
                // Tap left/right halves to navigate
                detectTapGestures { offset ->
                    if (songs.size <= 1) return@detectTapGestures
                    // Avoid tapping the corner buttons (top-right, bottom-right)
                    val isTopRight = offset.x > size.width * 0.75f && offset.y < size.height * 0.15f
                    val isBottomRight = offset.x > size.width * 0.75f && offset.y > size.height * 0.85f
                    if (isTopRight || isBottomRight) return@detectTapGestures

                    if (offset.x > size.width / 2f) {
                        vm.navigateNext()
                    } else {
                        vm.navigatePrevious()
                    }
                }
            }
            .pointerInput(songs.size) {
                // Swipe left/right to navigate
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (songs.size > 1) {
                            when {
                                dragAccumulator > SWIPE_THRESHOLD_PX -> vm.navigatePrevious()
                                dragAccumulator < -SWIPE_THRESHOLD_PX -> vm.navigateNext()
                            }
                        }
                        dragAccumulator = 0f
                    },
                    onDragCancel = { dragAccumulator = 0f }
                ) { _, dragAmount ->
                    dragAccumulator += dragAmount
                }
            }
    ) {
        // Main content area
        if (songs.isEmpty()) {
            EmptyState()
        } else {
            currentSong?.let { song ->
                ChordChartContent(
                    song = song,
                    settings = settings,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 3-dot overflow menu — top right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
        ) {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Menu",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Open Folder") },
                    onClick = {
                        menuExpanded = false
                        onOpenFolder()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Settings") },
                    onClick = {
                        menuExpanded = false
                        onOpenSettings()
                    }
                )
            }
        }

        // Queue / playlist button — bottom right
        IconButton(
            onClick = { showQueue = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                contentDescription = "Song Queue",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }

    // Song queue bottom sheet
    if (showQueue) {
        SongQueueSheet(
            songs = songs,
            currentIndex = currentIndex,
            setListFiles = setListFiles,
            activeSetList = activeSetList,
            onSongSelected = { idx ->
                vm.jumpToSong(idx)
                showQueue = false
            },
            onSetListSelected = { setList ->
                vm.selectSetList(setList)
                showQueue = false
            },
            onDismiss = { showQueue = false }
        )
    }
}
