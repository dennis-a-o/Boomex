package com.example.boomex.feature.nowplaying.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.boomex.core.presentation.util.UiUtil
import com.example.boomex.feature.nowplaying.NowPlayingEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingProgressbar(
	progress: Long,
	totalDuration: Long,
	contentColor: Color,
	modifier: Modifier = Modifier,
	onEvent: (NowPlayingEvent) -> Unit
) {
	Column (
		modifier = modifier
			.fillMaxWidth()
	){
		Slider(
			value = progress.toFloat() / totalDuration,
			onValueChange = {
				val seek = (it * totalDuration).toLong()
				onEvent(NowPlayingEvent.Seek(seek))
			},
			modifier = Modifier
				.fillMaxWidth(),
			thumb = {
				Box(
					modifier = Modifier
						.size(16.dp)
						.clip(CircleShape)
						.background(contentColor)
				) { }
			},
			track = {
				SliderDefaults.Track(
					enabled = true,
					sliderState = it,
					modifier = Modifier
						.height(4.dp),
					colors = SliderDefaults.colors(
						activeTrackColor = contentColor,
						inactiveTrackColor = contentColor.copy(alpha = 0.5f)
					),
					thumbTrackGapSize = 0.dp,
				)
			}
		)
		Row (
			modifier = Modifier
				.padding(horizontal = 8.dp)
				.fillMaxWidth(),
			horizontalArrangement = Arrangement.SpaceBetween
		){
			Text(
				text = UiUtil.formatDuration(progress),
				style = MaterialTheme.typography.bodyMedium,
				color = contentColor,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
			Text(
				text = UiUtil.formatDuration(totalDuration),
				style = MaterialTheme.typography.bodyMedium,
				color = contentColor,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
	}
}