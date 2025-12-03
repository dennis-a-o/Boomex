package com.example.boomex.feature.playlistdetail.components

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.boomex.R
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.presentation.components.PlayShuffleItem
import com.example.boomex.feature.playlistdetail.PlaylistDetailEvent
import com.example.boomex.feature.playlistdetail.PlaylistDetailState

@Composable
fun PlaylistDetailExpanded (
	state: PlaylistDetailState,
	modifier: Modifier = Modifier,
	onEvent: (PlaylistDetailEvent) -> Unit
) {
	Row (
		modifier = modifier
			.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(16.dp)
	){
		Column (
			modifier = Modifier
				.padding(16.dp)
				.verticalScroll(rememberScrollState())
		){
			AsyncImage(
				model = state.playlist?.albumId.let {
					ContentUris.withAppendedId(
						MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
						it ?: -1
					)
				},
				contentDescription = null,
				modifier = Modifier
					.shadow(
						elevation = 4.dp,
						shape = RoundedCornerShape(
							topStart = 64.dp,
							bottomEnd = 64.dp
						)
					)
					.size(250.dp)
					.clip(RoundedCornerShape(topStart = 64.dp, bottomEnd = 64.dp))
				,
				error = painterResource(R.drawable.default_music_art),
				contentScale = ContentScale.Crop
			)
		}
		LazyColumn (
			modifier = Modifier
				.padding(16.dp)
		){
			item {
				Text(
					text = "${state.playlist?.name}",
					modifier = Modifier
						.padding(horizontal = 16.dp),
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.Bold,
					textAlign = TextAlign.Center,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis
				)
				Spacer(Modifier.height(16.dp))
				Text(
					text = stringResource(R.string.n_songs, state.songs.size),
					modifier = Modifier
						.padding(horizontal = 16.dp),
					style = MaterialTheme.typography.bodyLarge,
					textAlign = TextAlign.Center,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
				Spacer(Modifier.height(32.dp))
				PlayShuffleItem(
					modifier = Modifier
						.padding(horizontal = 16.dp),
					onPlayClicked = {
						onEvent(PlaylistDetailEvent.Play)
					},
					onShuffleClicked = {
						onEvent(PlaylistDetailEvent.Shuffle)
					}
				)
				Spacer(Modifier.height(32.dp))
			}
			state.songs.forEach { song ->
				item {
					PlaylistDetailSongItem(
						song = song,
						modifier = Modifier
							.fillMaxWidth(),
						selected = song in state.selectedSongs,
						isPlaying = song == state.currentPlayingSong,
						onSelect = {
							if (state.isSelecting) {
								onEvent(PlaylistDetailEvent.Select(song))
							} else {
								onEvent(PlaylistDetailEvent.PlaySong(it))
							}
						},
						onLongSelect = {
							onEvent(PlaylistDetailEvent.Select(song))
						}
					)
				}
			}
		}
	}
}