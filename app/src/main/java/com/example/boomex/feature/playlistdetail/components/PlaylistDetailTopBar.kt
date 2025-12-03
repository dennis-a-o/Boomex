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
import androidx.compose.ui.text.style.TextOverflow
import com.example.boomex.R
import com.example.boomex.core.presentation.components.DeleteDialog
import com.example.boomex.core.presentation.components.RenamePlayListDialog
import com.example.boomex.feature.playlistdetail.PlaylistDetailEvent
import com.example.boomex.feature.playlistdetail.PlaylistDetailState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailTopBar(
	state: PlaylistDetailState,
	expandedMode: Boolean,
	showTitle: Boolean,
	modifier: Modifier = Modifier,
	onBackClicked: () -> Unit,
	onEvent: (PlaylistDetailEvent) -> Unit
) {
	var showRenameDialog by remember { mutableStateOf(false) }
	var showDeleteDialog by remember { mutableStateOf(false) }

	if (showDeleteDialog){
		DeleteDialog(
			title = stringResource(R.string.delete_artist),
			onDismiss = {
				showDeleteDialog = false
			},
			onDelete = {
				onEvent(PlaylistDetailEvent.Delete)
			}
		)
	}

	if (showRenameDialog){
		state.playlist?.let { playList ->
			RenamePlayListDialog(
				playlistName = playList.name,
				onDismiss = {
					showRenameDialog = false
				},
				onRename = {
					onEvent(PlaylistDetailEvent.RenamePlaylist(it))
				}
			)
		}
	}

	TopAppBar(
		title = {
			if (showTitle || expandedMode){
				state.playlist?.name?.let {
					Text(
						text = it,
						maxLines = 1,
						overflow = TextOverflow.Ellipsis,
					)
				}
			}
		},
		modifier = modifier,
		navigationIcon = {
			IconButton(onClick = onBackClicked) {
				Icon(
					painter = painterResource(R.drawable.ic_arrow_back),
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
					contentDescription = null
				)
			}
			IconButton(
				onClick = {
					showRenameDialog = true
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_edit),
					contentDescription = null
				)
			}
		},
		colors = TopAppBarDefaults.topAppBarColors(
			containerColor = Color.Transparent
		)
	)
}