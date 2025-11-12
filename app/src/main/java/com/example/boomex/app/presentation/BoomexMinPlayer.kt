package com.example.boomex.app.presentation

import android.annotation.SuppressLint
import android.content.ContentUris
import android.graphics.Bitmap
import android.provider.MediaStore
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.boomex.R
import com.example.boomex.core.domain.model.Song

@SuppressLint("ResourceType")
@Composable
fun BoomexMinPlayer(
	song: Song,
	currentSongProgress: Long,
	isPLaying: Boolean,
	modifier: Modifier = Modifier,
	onClick:() -> Unit,
	onPlayPause:  () -> Unit
) {
	val interactionSource = remember { MutableInteractionSource() }

	Row (
		modifier = modifier
			.fillMaxWidth()
			.clickable(
				interactionSource = interactionSource,
				indication = null
			){
				onClick()
			}
			.background(Color.Transparent)
			.padding(horizontal = 16.dp, vertical = 8.dp),
		verticalAlignment = Alignment.CenterVertically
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
				.size(45.dp)
				.clip(RoundedCornerShape(16.dp)),
			error = painterResource(R.raw.demo),
			contentScale = ContentScale.Crop
		)
		Spacer(Modifier.width(8.dp))
		Column(
			modifier = Modifier
				.weight(1f)
		) {
			Text(
				text = song.title,
				style = MaterialTheme.typography.bodyLarge,
				color = MaterialTheme.colorScheme.onSurface,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
			Text(
				text = song.artist,
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
		Spacer(Modifier.width(8.dp))
		Box (
			modifier = Modifier
				.weight(0.2f),
			contentAlignment = Alignment.Center
		){
			CircularProgressIndicator(
				progress = {
					(currentSongProgress/song.duration.toFloat())
				},
				gapSize = 0.dp
			)
			IconButton(
				onClick = onPlayPause
			) {
				Icon(
					painter = painterResource(
						id = if(isPLaying){
							R.drawable.ic_pause
						}else {
							R.drawable.ic_play
						}
					),
					contentDescription = null
				)
			}
		}
	}
}