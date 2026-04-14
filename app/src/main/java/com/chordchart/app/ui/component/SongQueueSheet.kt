package com.chordchart.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chordchart.app.data.model.Song
import com.chordchart.app.data.repository.SongRepository

/**
 * Bottom sheet showing the song queue and set list selector.
 *
 * Layout:
 *   [Set Lists section — shown only if set list files exist]
 *     • "All Songs (alphabetical)" option to clear set list
 *     • One row per set list file
 *   [Songs section]
 *     • One row per song in current order, current song highlighted
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongQueueSheet(
    songs: List<Song>,
    currentIndex: Int,
    setListFiles: List<SongRepository.SetListFile>,
    activeSetList: SongRepository.SetListFile?,
    onSongSelected: (Int) -> Unit,
    onSetListSelected: (SongRepository.SetListFile?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val listState = rememberLazyListState()

    // Scroll to current song when sheet opens
    val setListSectionHeight = if (setListFiles.isNotEmpty()) setListFiles.size + 2 else 0
    LaunchedEffect(Unit) {
        val targetItem = setListSectionHeight + currentIndex
        if (targetItem < songs.size + setListSectionHeight) {
            listState.scrollToItem(targetItem)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth()
        ) {

            // --- Set list section ---
            if (setListFiles.isNotEmpty()) {
                item {
                    Text(
                        text = "SET LISTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // "All Songs" option to clear set list ordering
                item {
                    val isActive = activeSetList == null
                    ListItem(
                        headlineContent = {
                            Text(
                                text = "All Songs (alphabetical)",
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = if (isActive)
                            ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        else
                            ListItemDefaults.colors(),
                        modifier = Modifier.clickable { onSetListSelected(null) }
                    )
                    HorizontalDivider()
                }

                // One row per set list file
                itemsIndexed(setListFiles) { _, setList ->
                    val isActive = activeSetList?.fileName == setList.fileName
                    ListItem(
                        headlineContent = {
                            Text(
                                text = setList.displayName,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        supportingContent = {
                            Text("${setList.orderedSongNames.size} songs")
                        },
                        colors = if (isActive)
                            ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        else
                            ListItemDefaults.colors(),
                        modifier = Modifier.clickable { onSetListSelected(setList) }
                    )
                    HorizontalDivider()
                }

                item {
                    Text(
                        text = "SONGS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            // --- Song list ---
            itemsIndexed(songs) { index, song ->
                val isCurrent = index == currentIndex
                ListItem(
                    headlineContent = {
                        Text(
                            text = song.title,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    supportingContent = {
                        Text(
                            text = "${index + 1} / ${songs.size}",
                            fontSize = 12.sp
                        )
                    },
                    colors = if (isCurrent)
                        ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    else
                        ListItemDefaults.colors(),
                    modifier = Modifier.clickable { onSongSelected(index) }
                )
                HorizontalDivider()
            }
        }
    }
}
