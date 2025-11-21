package com.example.boomex.feature.equalizer.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.core.domain.model.EqualizerBand
import com.example.boomex.feature.equalizer.presentation.EqualizerEvent
import com.example.boomex.feature.equalizer.presentation.EqualizerState
import java.util.Locale

@Composable
fun EqualizerControl(
	state: EqualizerState,
	modifier: Modifier = Modifier,
	onEvent: (EqualizerEvent) -> Unit
) {
	Row (
		modifier = modifier
			.fillMaxHeight(0.4f)
			.fillMaxWidth(),
		horizontalArrangement = Arrangement.SpaceBetween
	){
		EqualizerSliderItem(
			level = state.equalizerEffectType.band1,
			frequency = stringResource(R.string.f_60_hz),
			enabled = state.enabled,
			onSliderChange = {
				onEvent(EqualizerEvent.BandChange(EqualizerBand.BAND1, it))
			},
		)
		EqualizerSliderItem(
			level = state.equalizerEffectType.band2,
			frequency = stringResource(R.string.f_230_hz),
			enabled = state.enabled,
			onSliderChange = {
				onEvent(EqualizerEvent.BandChange(EqualizerBand.BAND2, it))
			}
		)
		EqualizerSliderItem(
			level = state.equalizerEffectType.band3,
			frequency = stringResource(R.string.f_910_hz),
			enabled = state.enabled,
			onSliderChange = {
				onEvent(EqualizerEvent.BandChange(EqualizerBand.BAND3, it))
			}
		)
		EqualizerSliderItem(
			level = state.equalizerEffectType.band4,
			frequency = stringResource(R.string.f_3_6_khz),
			enabled = state.enabled,
			onSliderChange = {
				onEvent(EqualizerEvent.BandChange(EqualizerBand.BAND4, it))
			}
		)
		EqualizerSliderItem(
			level = state.equalizerEffectType.band5,
			frequency = stringResource(R.string.f_14_khz),
			enabled = state.enabled,
			onSliderChange = {
				onEvent(EqualizerEvent.BandChange(EqualizerBand.BAND5, it))
			}
		)
	}
}

@Composable
private fun EqualizerSliderItem(
	level: Short,
	frequency: String,
	enabled: Boolean,
	modifier: Modifier = Modifier,
	onSliderChange: (Int) -> Unit
){
	var bandLevel by remember(level) { mutableFloatStateOf(level.toFloat()) }

	Column (
		modifier = modifier
			.height(300.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
	){
		Text(
			text = String.format(Locale.getDefault(),"%.1f dB", bandLevel/100),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
		)
		Spacer(Modifier.height(16.dp))
		Column (
			modifier = Modifier
				.wrapContentWidth()
				.weight(1f)
		){
			Slider(
				value = bandLevel,
				onValueChange = {
					bandLevel = it
				},
				onValueChangeFinished = {
					onSliderChange(bandLevel.toInt())
				},
				modifier = Modifier
					.graphicsLayer {
						rotationZ = -90f
						transformOrigin = TransformOrigin(0f, 0f)
					}
					.layout { measurable, constraints ->
						val placeable = measurable.measure(
							Constraints(
								minWidth = constraints.minHeight,
								maxWidth = constraints.maxHeight,
								minHeight = constraints.minWidth,
								maxHeight = constraints.maxHeight
							)
						)
						layout(placeable.height, placeable.width) {
							placeable.place(-placeable.width,0)
						}
					}
					.weight(1f)
					.wrapContentHeight(),
				enabled = enabled,
				valueRange = -1500f..1500f
			)
		}
		Spacer(Modifier.height(16.dp))
		Text(
			text = frequency,
			style = MaterialTheme.typography.bodyMedium,
		)
	}
}