package com.example.boomex.feature.nowplaying.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.feature.nowplaying.NowPlayingEvent

@Composable
fun NowPlayingControl(
	isPlaying: Boolean,
	isShuffle: Boolean,
	repeatMode: RepeatMode,
	contentColor: Color,
	modifier: Modifier = Modifier,
	onEvent: (NowPlayingEvent) -> Unit
) {
	Row (
		modifier = modifier
			.fillMaxWidth(),
		horizontalArrangement = Arrangement.Center,
		verticalAlignment = Alignment.CenterVertically
	){
		IconButton(
			onClick = {
				onEvent(NowPlayingEvent.Shuffle)
			}
		) {
			Icon(
				painter = painterResource(R.drawable.ic_shuffle),
				contentDescription = null,
				tint = if(isShuffle){
					contentColor
				}else{
					contentColor.copy(0.3f)
				}
			)
		}
		Spacer(Modifier.width(32.dp))
		IconButton(
			onClick = {
				onEvent(NowPlayingEvent.Previous)
			}
		) {
			Icon(
				painter = painterResource(R.drawable.ic_skip_previous),
				contentDescription = null,
				tint = contentColor
			)
		}
		Spacer(Modifier.width(8.dp))
		IconButton(
			onClick = {
				onEvent(NowPlayingEvent.PlayPause)
			},
			modifier = Modifier
				.size(60.dp)
		) {
			Icon(
				painter = painterResource(
					id = if (isPlaying){
						R.drawable.ic_pause
					}else{
						R.drawable.ic_play
					}
				),
				contentDescription = null,
				tint = contentColor,
				modifier = Modifier
					.size(60.dp)
			)
		}
		Spacer(Modifier.width(8.dp))
		IconButton(
			onClick = {
				onEvent(NowPlayingEvent.Next)
			}
		) {
			Icon(
				painter = painterResource(R.drawable.ic_skip_next),
				contentDescription = null,
				tint = contentColor
			)
		}
		Spacer(Modifier.width(32.dp))
		IconButton(
			onClick = {
				onEvent(NowPlayingEvent.RepeatModeChange)
			}
		) {
			Icon(
				painter = painterResource(
					id = when(repeatMode) {
						RepeatMode.ONE -> R.drawable.ic_repeat_one
						else -> R.drawable.ic_repeat
					}
				),
				contentDescription = null,
				tint = when (repeatMode) {
					RepeatMode.OFF -> contentColor.copy(0.3f)
					else -> contentColor
				}
			)
		}
	}
}