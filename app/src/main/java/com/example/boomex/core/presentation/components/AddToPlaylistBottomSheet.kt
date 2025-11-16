package com.example.boomex.core.presentation.components

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.boomex.R
import com.example.boomex.core.domain.model.PlayList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistBottomSheet(
	playLists: List<PlayList>,
	onSelect: (PlayList) -> Unit,
	onNewPlayList: () -> Unit,
	onDismiss: () -> Unit
) {
	ModalBottomSheet(
		onDismissRequest = onDismiss,
		containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
	) {
		Column (
			modifier = Modifier
				.fillMaxSize()
		){
			Text(
				text = stringResource(R.string.add_to_playlist),
				style = MaterialTheme.typography.titleLarge,
				modifier = Modifier
					.padding(horizontal = 16.dp)
			)
			Spacer(Modifier.height(16.dp))
			LazyColumn {
				item{
					PlaylistItemNew {
						onNewPlayList()
					}
				}
				items(playLists.size){ index ->
					PlaylistItem(
						playList = playLists[index],
						onClick = {
							onSelect(it)
							onDismiss()
						}
					)
				}
			}
		}
	}
}

@Composable
private fun PlaylistItem(
	playList: PlayList,
	modifier: Modifier = Modifier,
	onClick: (PlayList) -> Unit
){
	Row(
		modifier = modifier
			.padding(horizontal = 16.dp, vertical = 8.dp)
			.clickable{
				onClick(playList)
			},
		verticalAlignment = Alignment.CenterVertically
	) {
		AsyncImage(
			model = playList.albumId.let {
				ContentUris.withAppendedId(
					MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
					it
				)
			},
			contentDescription = null,
			modifier = Modifier
				.shadow(1.dp, RoundedCornerShape(16.dp))
				.size(45.dp)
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
				text = playList.name,
				color = MaterialTheme.colorScheme.onSurface,
				style = MaterialTheme.typography.bodyLarge,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
			Text(
				text = if(playList.songCount > 1){
					"${playList.songCount} songs"
				}else{
					"${playList.songCount} song"
				},
				style = MaterialTheme.typography.bodyMedium.copy(
					color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
				),
			)
		}
	}
}

@Composable
private fun PlaylistItemNew(
	modifier: Modifier = Modifier,
	onClick: () -> Unit
){
	Row(
		modifier = modifier
			.clickable{
				onClick()
			}
			.padding(horizontal = 16.dp, vertical = 8.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		Box(
			modifier = modifier
				.shadow(1.dp, RoundedCornerShape(16.dp))
				.size(45.dp)
				.background(
					color = MaterialTheme.colorScheme.surfaceContainerLow,
					shape = RoundedCornerShape(16.dp)
				),
			contentAlignment = Alignment.Center
		){
			Icon(
				painter = painterResource(R.drawable.ic_add),
				contentDescription = null,
				tint = MaterialTheme.colorScheme.onSurface.copy(0.7f)
			)
		}
		Spacer(Modifier.width(16.dp))
		Column (
			modifier = Modifier
				.weight(1f)
		){
			Text(
				text = stringResource(R.string.new_playlist),
				color = MaterialTheme.colorScheme.onSurface,
				style = MaterialTheme.typography.bodyLarge,
			)
			Text(
				text = stringResource(R.string.o_songs),
				style = MaterialTheme.typography.bodyMedium.copy(
					color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
				),
			)
		}
	}
}