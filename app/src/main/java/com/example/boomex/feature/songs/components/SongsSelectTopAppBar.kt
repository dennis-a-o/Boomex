package com.example.boomex.feature.songs.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.core.presentation.components.DeleteDialog
import com.example.boomex.feature.songs.SongsEvent
import com.example.boomex.feature.songs.SongsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongsSelectTopAppBar(
	state: SongsState,
	modifier: Modifier = Modifier,
	onEvent: (SongsEvent) -> Unit,
	onShareClicked: () -> Unit,
	onAddToPlaylist: () -> Unit,
	onDeleteClicked: () -> Unit
) {
	var expanded by remember { mutableStateOf(false) }
	var showDeleteDialog by remember { mutableStateOf(false) }

	if (showDeleteDialog){
		DeleteDialog(
			title = stringResource(R.string.delete_n_songs, state.selectedSongs.size),
			onDismiss = {
				showDeleteDialog = false
			},
			onDelete = {
				onDeleteClicked()
			}
		)
	}

	TopAppBar(
		title = {
			Text(stringResource(R.string.selected,state.selectedSongs.size))
		},
		modifier = modifier,
		navigationIcon = {
			IconButton(
				onClick = {
					onEvent(SongsEvent.ClearSelect)
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_close),
					contentDescription = null
				)
			}
		},
		actions = {
			IconButton(
				onClick = {
					onShareClicked()
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_share),
					contentDescription = null
				)
			}
			IconButton(
				onClick = {
					showDeleteDialog = true
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_delete_outline),
					contentDescription = null
				)
			}
			Row {
				IconButton(
					onClick = {
						expanded = true
					}
				) {
					Icon(
						painter = painterResource(R.drawable.ic_more_vert),
						contentDescription = null
					)
				}
				DropdownMenu(
					expanded = expanded,
					onDismissRequest = { expanded = false },
					modifier = Modifier
						.widthIn(150.dp,600.dp),
					shape = RoundedCornerShape(16.dp)

				) {
					DropdownMenuItem(
						text = {
							Text(
								text = stringResource(R.string.play_next),
								style = MaterialTheme.typography.bodyLarge
							)
						},
						onClick = {
							onEvent(SongsEvent.SelectedEvent.PlayNext)
							expanded = false
						}
					)
					DropdownMenuItem(
						text = {
							Text(
								text = stringResource(R.string.add_to_playlist),
								style = MaterialTheme.typography.bodyLarge
							)
						},
						onClick = {
							onAddToPlaylist()
							expanded = false
						}
					)
				}
			}
		},
		colors = TopAppBarDefaults.topAppBarColors(
			containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
		)
	)
}