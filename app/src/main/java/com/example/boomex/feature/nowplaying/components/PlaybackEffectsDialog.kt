package com.example.boomex.feature.nowplaying.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.core.domain.model.PlaybackEffects
import com.example.boomex.feature.nowplaying.NowPlayingEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackEffectsDialog(
	playbackEffects: PlaybackEffects,
	modifier: Modifier = Modifier,
	onEvent: (NowPlayingEvent) -> Unit,
	onDismiss: () -> Unit
) {
	BasicAlertDialog(
		onDismissRequest = onDismiss,
		modifier = modifier
	) {
		Column (
			modifier = Modifier
				.wrapContentSize()
				.clip(RoundedCornerShape(32.dp))
				.background(
					MaterialTheme.colorScheme.surface,
					RoundedCornerShape(32.dp)
				)
				.padding(16.dp)
		){
			Text(
				text = stringResource(R.string.playback_effects),
				style = MaterialTheme.typography.titleLarge
			)
			Spacer(Modifier.height(32.dp))
			Text(
				text = stringResource(R.string.speed) + String.format(" %.2f", playbackEffects.speed),
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurface
			)
			Spacer(Modifier.height(8.dp))
			Slider(
				value = playbackEffects.speed,
				onValueChange = {
					onEvent(NowPlayingEvent.SpeedChange(it))
				},
				valueRange = 0.1f..3f
			)
			Spacer(Modifier.height(16.dp))
			Text(
				text = stringResource(R.string.pitch) + String.format(" %.2f", playbackEffects.pitch),
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurface
			)
			Spacer(Modifier.height(8.dp))
			Slider(
				value = playbackEffects.pitch,
				onValueChange = {
					onEvent(NowPlayingEvent.PitchChange(it))
				},
				valueRange = 0.1f..2f
			)
			Spacer(Modifier.height(32.dp))
			Row (
				modifier = Modifier
					.fillMaxWidth(),
				horizontalArrangement = Arrangement.End
			){
				TextButton(
					onClick = {
						onEvent(NowPlayingEvent.PlaybackEffectsReset)
					}
				) {
					Text(stringResource(R.string.reset))
				}
				TextButton(
					onClick = onDismiss
				) {
					Text(stringResource(R.string.ok),)
				}
			}
		}
	}
}