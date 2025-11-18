package com.example.boomex.feature.nowplaying.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.example.boomex.core.presentation.util.UiUtil
import com.example.boomex.feature.nowplaying.models.SleepTimerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerDialog(
	state: SleepTimerState,
	modifier: Modifier = Modifier,
	onDurationChange: (Long) -> Unit,
	onStart: () -> Unit,
	onStop: () -> Unit,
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
				text = stringResource(R.string.sleep_timer),
				style = MaterialTheme.typography.titleLarge
			)
			Spacer(Modifier.height(16.dp))
			if (state.isActive){
				Text(
					text = UiUtil.formatDuration(state.remaining),
					style = MaterialTheme.typography.headlineLarge,
					color = MaterialTheme.colorScheme.onSurface
				)
				Text(
					text = stringResource(R.string.remaining),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurface
				)
			}else{
				Text(
					text = "${state.duration/(60 * 1000)} minutes",
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurface
				)
				Spacer(Modifier.height(8.dp))
				Slider(
					value = (state.duration/(60 * 1000f)),
					onValueChange = {
						val millis = (it * 60 * 1000).toLong()
						onDurationChange(millis)
					},
					valueRange = 1f..240f
				)
			}
			Spacer(Modifier.height(32.dp))
			Row (
				modifier = Modifier
					.fillMaxWidth(),
				horizontalArrangement = Arrangement.End
			){
				TextButton(
					onClick = onDismiss
				) {
					Text(stringResource(R.string.close))
				}
				Spacer(Modifier.width(16.dp))
				if (state.isActive){
					TextButton(
						onClick = onStop
					) {
						Text(stringResource(R.string.stop))
					}
				}else{
					TextButton(
						onClick = onStart
					) {
						Text(stringResource(R.string.start),)
					}
				}
			}
		}
	}
}