package com.example.boomex.feature.playlistdetail.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.boomex.R
import com.example.boomex.core.presentation.components.DeleteDialog
import com.example.boomex.feature.playlistdetail.PlaylistDetailEvent
import com.example.boomex.feature.playlistdetail.PlaylistDetailState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailSelectTopBar(
	state: PlaylistDetailState,
	modifier: Modifier = Modifier,
	onEvent: (PlaylistDetailEvent) -> Unit,
	onShareClicked: () -> Unit,
	onAddToPlaylist: () -> Unit,
) {
	var showDeleteDialog by remember { mutableStateOf(false) }

	if (showDeleteDialog){
		DeleteDialog(
			title = stringResource(R.string.delete_n_songs, state.selectedSongs.size),
			onDismiss = {
				showDeleteDialog = false
			},
			onDelete = {
				onEvent(PlaylistDetailEvent.RemoveSelected)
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
					onEvent(PlaylistDetailEvent.ClearSelected)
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
				onClick = onShareClicked
			) {
				Icon(
					painter = painterResource(R.drawable.ic_share),
					contentDescription = null
				)
			}
			IconButton(
				onClick = onAddToPlaylist
			) {
				Icon(
					painter = painterResource(R.drawable.ic_playlist_add),
					contentDescription = null
				)
			}
			IconButton(
				onClick = {
					showDeleteDialog = true
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_remove_circle),
					contentDescription = null
				)
			}
		},
		colors = TopAppBarDefaults.topAppBarColors(
			containerColor = Color.Transparent
		)
	)
}