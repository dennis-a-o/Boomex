package com.example.boomex.feature.songs.components

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.presentation.components.DeleteDialog
import com.example.boomex.core.presentation.components.SongDetailsDialog
import com.example.boomex.feature.songs.SongsEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongItem(
	song: Song,
	selected: Boolean,
	isPlaying: Boolean,
	modifier: Modifier = Modifier,
	onAddToPlaylist: (Song) -> Unit,
	onShare: (Song) -> Unit,
	onEditTag: (Song) -> Unit,
	onEvent: (SongsEvent) -> Unit,
	onDelete: (Song) ->  Unit
){
	var expanded by remember { mutableStateOf(false) }
	var showDeleteDialog by remember { mutableStateOf(false) }
	var showShowDetailDialog  by remember { mutableStateOf(false) }

	if (showDeleteDialog){
		DeleteDialog(
			onDismiss = {
				showDeleteDialog = false
			},
			onDelete = {
				onDelete(song)
			}
		)
	}

	if(showShowDetailDialog){
		SongDetailsDialog(
			song = song,
			onDismiss = {
				showShowDetailDialog = false
			}
		)
	}

	Row (
		modifier = modifier
			.background(
				color = if (selected){
					MaterialTheme.colorScheme.inversePrimary
				}else{
					Color.Transparent
				},
				shape = RoundedCornerShape(16.dp)
			)
			.combinedClickable(
				onClick = {
					onEvent(SongsEvent.PlayNow(song))
				},
				onLongClick = {
					onEvent(SongsEvent.Select(song))
				}
			)
			.padding(horizontal = 16.dp, vertical = 8.dp)
			.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically,
	){
		AsyncImage(
			model = song.albumId.let {
				ContentUris.withAppendedId(
						MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
				it
				)
			},
			contentDescription = null,
			modifier = Modifier
				.shadow(1.dp, RoundedCornerShape(16.dp))
				.size(50.dp)
				.clip(RoundedCornerShape(16.dp)),
			error = painterResource(R.drawable.default_music_art),
			contentScale = ContentScale.Crop
		)
		Spacer(Modifier.width(16.dp))
		Column (
			modifier = Modifier
				.weight(1f)
		){
			Text(
				text = song.title,
				color = if (isPlaying){
					MaterialTheme.colorScheme.primary
				}else {
					MaterialTheme.colorScheme.onSurface
				},
				style = MaterialTheme.typography.bodyLarge,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
			Text(
				text = song.artist,
				style = MaterialTheme.typography.bodyMedium,
				color = if (isPlaying){
					MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
				}else {
					MaterialTheme.colorScheme.outline
				},
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
		Spacer(Modifier.width(16.dp))
		Column {
			IconButton(
				onClick = { expanded = true }
			) {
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
					.widthIn(150.dp,600.dp),
				shape = RoundedCornerShape(16.dp),
			) {
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.play),
							style = MaterialTheme.typography.bodyLarge
						)
					},
					onClick = {
						onEvent(SongsEvent.PlayNow(song))
						expanded = false
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.play_next),
							style = MaterialTheme.typography.bodyLarge)
					},
					onClick = {
						onEvent(SongsEvent.PlayNext(song))
						expanded = false
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.add_to_playlist),
							style = MaterialTheme.typography.bodyLarge)
					},
					onClick = {
						onAddToPlaylist(song)
						expanded = false
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.share),
							style = MaterialTheme.typography.bodyLarge
						)
					},
					onClick = {
						onShare(song)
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
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.details),
							style = MaterialTheme.typography.bodyLarge
						)
					},
					onClick = {
						showShowDetailDialog = true
						expanded = false
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.tag_editor),
							style = MaterialTheme.typography.bodyLarge
						)
					},
					onClick = {
						onEditTag(song)
						expanded = false
					}
				)
			}
		}
	}
}