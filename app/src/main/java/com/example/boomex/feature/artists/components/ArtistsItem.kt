package com.example.boomex.feature.artists.components

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.boomex.core.domain.model.Artist

@Composable
fun ArtistsItem(
	artist: Artist,
	selected: Boolean,
	modifier: Modifier = Modifier,
	onClick: (Artist) -> Unit,
	onLongClick: (Artist) -> Unit,
) {
	Column(
		modifier = modifier
			.background(
				color = if (selected){
					MaterialTheme.colorScheme.surfaceContainerLow
				}else{
					Color.Transparent
				},
				shape = RoundedCornerShape(16.dp)
			)
			.clip(RoundedCornerShape(16.dp))
			.combinedClickable(
				onClick = {
					onClick(artist)
				},
				onLongClick = {
					onLongClick(artist)
				}
			)
	){
		AsyncImage(
			model = artist.albumId.let {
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
		)
		Spacer(Modifier.height(8.dp))
		Text(
			text = artist.name,
			modifier = Modifier
				.padding(horizontal = 16.dp),
			style = MaterialTheme.typography.titleMedium,
			color = MaterialTheme.colorScheme.onSurface,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis
		)
		Spacer(Modifier.height(4.dp))
		Text(
			text = if (artist.songCount > 1){
				stringResource(R.string.n_songs, artist.songCount)
			}else{
				stringResource(R.string.n_song, artist.songCount)
			},
			modifier = Modifier
				.padding(horizontal = 16.dp),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
			maxLines = 1,
			overflow = TextOverflow.Ellipsis
		)
		Spacer(Modifier.height(16.dp))
	}
}