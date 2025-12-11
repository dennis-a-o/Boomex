package com.example.boomex.feature.playlists.components

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.boomex.R
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.presentation.components.DeleteDialog
import com.example.boomex.core.presentation.components.RenamePlayListDialog
import com.example.boomex.feature.playlists.PlaylistsEvent

@Composable
fun PlaylistsItem(
	playList: PlayList,
	selected: Boolean,
	modifier: Modifier = Modifier,
	onClick: (PlayList) -> Unit,
	onLongClick: (PlayList) -> Unit,
	onEvent: (PlaylistsEvent) -> Unit,
	onAddToPlaylist: (PlayList) -> Unit
) {
	var expanded by remember { mutableStateOf(false) }
	var showDeleteDialog by remember { mutableStateOf(false) }
	var showRenameDialog by remember { mutableStateOf(false) }

	if (showDeleteDialog){
		DeleteDialog(
			onDismiss = {
				showDeleteDialog = false
			},
			onDelete = {
				onEvent(PlaylistsEvent.Delete(playList))
			}
		)
	}

	if (showRenameDialog){
		RenamePlayListDialog(
			playlistName = playList.name,
			onDismiss = {
				showRenameDialog = false
			},
			onRename = {
				onEvent(
					PlaylistsEvent.RenamePlaylist(
						playList = playList,
						name =  it
					)
				)
			}
		)
	}

	Column(
		modifier = modifier
			.background(
				color = if (selected){
					MaterialTheme.colorScheme.inversePrimary
				}else{
					Color.Transparent
				},
				shape = RoundedCornerShape(16.dp)
			)
			.clip(RoundedCornerShape(16.dp))
			.combinedClickable(
				onClick = {
					onClick(playList)
				},
				onLongClick = {
					onLongClick(playList)
				}
			)
	){
		/*AsyncImage(
			model = playList.albumId.let {
				ContentUris.withAppendedId(
					MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
					it
				)
			},
			contentDescription = null,
			modifier = Modifier
				.background(MaterialTheme.colorScheme.surfaceContainerLowest)
				.shadow(1.dp, RoundedCornerShape(16.dp))
				.height(150.dp)
				.fillMaxWidth()
				.clip(RoundedCornerShape(16.dp)),
			error = painterResource(R.drawable.default_music_art),
			contentScale = ContentScale.Crop
		)*/
		PlaylistsArtGrid(
			playList = playList
		)
		Spacer(Modifier.height(8.dp))
		Row (
			modifier = Modifier
				.fillMaxWidth(),
			horizontalArrangement = Arrangement.SpaceBetween
		){
			Column {
				Text(
					text = playList.name,
					modifier = Modifier
						.padding(horizontal = 16.dp),
					style = MaterialTheme.typography.titleMedium,
					color = MaterialTheme.colorScheme.onSurface,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
				Spacer(Modifier.height(4.dp))
				Text(
					text = if (playList.songCount > 1) {
						stringResource(R.string.n_songs, playList.songCount)
					} else {
						stringResource(R.string.n_song, playList.songCount)
					},
					modifier = Modifier
						.padding(horizontal = 16.dp),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.outline,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
			}
			IconButton({ expanded = true }) {
				Icon(
					painter = painterResource(R.drawable.ic_more_vert),
					contentDescription = null
				)
			}
			DropdownMenu(
				expanded = expanded,
				onDismissRequest = {
					expanded = false
				},
				modifier = Modifier
					.widthIn(150.dp, 600.dp),
				shape = RoundedCornerShape(16.dp),
				containerColor = MaterialTheme.colorScheme.surface
			) {
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.play),
							style = MaterialTheme.typography.bodyLarge
						)
					},
					onClick = {
						onEvent(PlaylistsEvent.Play(playList))
						expanded = false
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.play_next),
							style = MaterialTheme.typography.bodyLarge
						)
					},
					onClick = {
						onEvent(PlaylistsEvent.PlayNext(playList))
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
						onAddToPlaylist(playList)
						expanded = false
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.rename),
							style = MaterialTheme.typography.bodyLarge
						)
					},
					onClick = {
						showRenameDialog = true
						expanded = false
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.delete),
							style = MaterialTheme.typography.bodyLarge
						)
					},
					onClick = {
						showDeleteDialog = true
						expanded = false
					}
				)
			}
		}
		Spacer(Modifier.height(16.dp))
	}
}