package com.example.boomex.feature.artists.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.boomex.feature.artists.ArtistsEvent
import com.example.boomex.feature.artists.ArtistsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistsSelectTopBar(
	state: ArtistsState,
	modifier: Modifier = Modifier,
	onEvent: (ArtistsEvent) -> Unit,
	onDeleteClicked: () -> Unit,
	onAddToPlaylist: () -> Unit,
) {
	var showDeleteDialog by remember { mutableStateOf(false) }

	if (showDeleteDialog){
		DeleteDialog(
			title = stringResource(R.string.delete_n_artists, state.selectedArtists.size),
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
			Text(stringResource(R.string.selected,state.selectedArtists.size))
		},
		modifier = modifier,
		navigationIcon = {
			IconButton(
				onClick = {
					onEvent(ArtistsEvent.ClearSelect)
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_close),
					contentDescription = null
				)
			}
		},
		actions = {
			if (state.isDeleting){
				CircularProgressIndicator(
					Modifier.size(20.dp)
				)
			}else {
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
			}
			IconButton(
				onClick = {
					onEvent(ArtistsEvent.AddToPlayQueue)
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