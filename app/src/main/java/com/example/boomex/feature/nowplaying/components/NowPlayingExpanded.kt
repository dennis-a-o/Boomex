package com.example.boomex.feature.nowplaying.components

import android.content.ContentUris
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.boomex.R
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.core.domain.model.Song
import com.example.boomex.feature.nowplaying.NowPlayingEvent
import kotlin.math.roundToInt

@Composable
fun NowPlayingExpanded(
	isPlaying: Boolean,
	isShuffle:Boolean,
	repeatMode: RepeatMode,
	currentPosition: Long,
	isFavorite: Boolean,
	song: Song?,
	containerColor: Color,
	contentColor: Color,
	onEvent: (NowPlayingEvent) -> Unit,
	onEqualizerClicked: () -> Unit,
	onTimerClicked: () -> Unit,
	onPlaylistQueueClicked: () -> Unit
){
	var offsetX by remember { mutableFloatStateOf(0f) }
	var width by remember { mutableFloatStateOf(250f) }

	Row (
		modifier = Modifier
			.background(containerColor)
			.fillMaxHeight()
			.padding(horizontal = 16.dp)
			.windowInsetsPadding(WindowInsets.navigationBars)
			.verticalScroll(rememberScrollState()),
		horizontalArrangement = Arrangement.SpaceBetween
	){
		AsyncImage(
			model = song?.albumId.let {
				ContentUris.withAppendedId(
					MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
					it ?: -1
				)
			},
			contentDescription = null,
			modifier = Modifier
				.offset{IntOffset(offsetX.roundToInt(), 0)}
				.shadow(
					elevation = 4.dp,
					shape = RoundedCornerShape(
						topStart = 64.dp,
						bottomEnd = 64.dp
					)
				)
				.size(250.dp)
				.clip(RoundedCornerShape(topStart = 64.dp, bottomEnd = 64.dp))
				.pointerInput(Unit){
					detectHorizontalDragGestures(
						onDragEnd = {
							if (offsetX > 100){
								onEvent(NowPlayingEvent.Next)
								offsetX = 0f
							}else if (offsetX <  -100){
								onEvent(NowPlayingEvent.Previous)
								offsetX = 0f
							}
						},
						onHorizontalDrag = { _, dragAmount ->
							val originalX = offsetX
							val newValue = (originalX + dragAmount).coerceIn(-300f, width - 50.dp.toPx())
							offsetX = newValue
						}
					)
				},
			error = painterResource(R.drawable.default_music_art),
			contentScale = ContentScale.Crop
		)
		Spacer(Modifier.width(32.dp))
		Column {
			Text(
				text = "${song?.title}",
				style = MaterialTheme.typography.titleLarge,
				color = contentColor,
				fontWeight = FontWeight.Bold,
				textAlign = TextAlign.Center,
				maxLines = 2,
				overflow = TextOverflow.Ellipsis
			)
			Spacer(Modifier.height(16.dp))
			Text(
				text = "${song?.artist}",
				style = MaterialTheme.typography.bodyLarge,
				color = contentColor,
				textAlign = TextAlign.Center,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
			Spacer(Modifier.height(32.dp))
			NowPlayingProgressbar(
				progress = currentPosition,
				totalDuration = song?.duration ?: -1L,
				contentColor = contentColor,
				onEvent = {
					onEvent(it)
				}
			)
			Spacer(Modifier.height(32.dp))
			NowPlayingControl(
				isPlaying = isPlaying,
				isShuffle = isShuffle,
				repeatMode = repeatMode,
				contentColor = contentColor,
				onEvent = {
					onEvent(it)
				}
			)
			Spacer(Modifier.weight(1f))
			NowPlayingFooter(
				isFavorite = isFavorite,
				song = song,
				contentColor = contentColor,
				onEvent = {
					onEvent(it)
				},
				onEqualizerClicked = onEqualizerClicked,
				onTimerClicked = onTimerClicked,
				onPlaylistQueueClicked = onPlaylistQueueClicked
			)
		}
	}
}