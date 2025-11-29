package com.example.boomex.feature.albums.components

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
import com.example.boomex.R
import com.example.boomex.core.presentation.components.DeleteDialog
import com.example.boomex.feature.albums.AlbumsEvent
import com.example.boomex.feature.albums.AlbumsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumsSelectTopBar(
	state: AlbumsState,
	modifier: Modifier = Modifier,
	onEvent: (AlbumsEvent) -> Unit,
	onDeleteClicked: () -> Unit,
	onAddToPlaylist: () -> Unit,
) {
	var showDeleteDialog by remember { mutableStateOf(false) }

	if (showDeleteDialog){
		DeleteDialog(
			title = stringResource(R.string.delete_n_albums, state.selectedAlbums.size),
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
			Text(stringResource(R.string.selected,state.selectedAlbums.size))
		},
		modifier = modifier,
		navigationIcon = {
			IconButton(
				onClick = {
					onEvent(AlbumsEvent.ClearSelect)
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
					showDeleteDialog = true
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_delete_outline),
					contentDescription = stringResource(R.string.delete)
				)
			}
			IconButton(
				onClick = {
					onEvent(AlbumsEvent.AddToPlayQueue)
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_queue_play_next),
					contentDescription = stringResource(R.string.play_next)
				)
			}
			IconButton(
				onClick = onAddToPlaylist
			) {
				Icon(
					painter = painterResource(R.drawable.ic_playlist_add),
					contentDescription = stringResource(R.string.add_to_playlist)
				)
			}
		},
		colors = TopAppBarDefaults.topAppBarColors(
			containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
		)
	)
}