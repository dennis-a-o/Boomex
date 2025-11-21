package com.example.boomex.feature.equalizer.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp

@Composable
fun EqualizerEffectItem(
	name: String,
	value: Float,
	enabled: Boolean,
	range: ClosedFloatingPointRange<Float> =  0f..1_000f,
	modifier: Modifier = Modifier,
	onValueChange: (Float) -> Unit,

) {
	var valueRemember by remember (value){ mutableFloatStateOf(value) }

	Column (
		modifier= modifier
			.fillMaxWidth()
	){
		Text(
			text = name,
			style = MaterialTheme.typography.bodyLarge
		)
		Spacer(Modifier.height(8.dp))
		Row (
			verticalAlignment = Alignment.CenterVertically
		){
			Box(
				modifier = Modifier
					.weight(0.8f)
			) {
				Slider(
					value = valueRemember,
					onValueChange = {
						valueRemember = it
					},
					onValueChangeFinished = {
						onValueChange(valueRemember)
					},
					enabled = enabled,
					valueRange = range
				)
			}
			Spacer(Modifier.width(16.dp))
			Text(
				text = "${((valueRemember/1_000) * 100).toInt()}%",
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurface.copy(0.7f)
			)
		}
	}
}