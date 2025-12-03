package com.example.boomex.feature.playlistdetail.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.boomex.R
import com.example.boomex.core.domain.model.Song

@Composable
fun PlaylistDetailSongItem(
	song: Song,
	selected: Boolean,
	isPlaying: Boolean,
	modifier: Modifier = Modifier,
	onSelect: (Song) -> Unit,
	onLongSelect: (Song) -> Unit
) {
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
					onSelect(song)
				},
				onLongClick = {
					onLongSelect(song)
				}
			)
			.padding(horizontal = 16.dp, vertical = 8.dp)
			.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically,
	) {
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
		Column(
			modifier = Modifier
				.weight(1f)
		) {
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
					MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
				},
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
	}
}