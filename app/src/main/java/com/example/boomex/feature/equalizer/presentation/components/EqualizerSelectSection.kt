package com.example.boomex.feature.equalizer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.feature.equalizer.domain.EqualizerEffectType
import com.example.boomex.feature.equalizer.presentation.EqualizerEvent
import com.example.boomex.feature.equalizer.presentation.EqualizerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerSelectSection(
	state: EqualizerState,
	modifier: Modifier = Modifier,
	onEvent: (EqualizerEvent) -> Unit
) {
	var expanded by remember { mutableStateOf(false) }

	Row(
		modifier = modifier
			.shadow(
				1.dp,
				RoundedCornerShape(16.dp)
			)
			.background(
				MaterialTheme.colorScheme.surfaceContainerLow,
				RoundedCornerShape(16.dp)
			),
		verticalAlignment = Alignment.CenterVertically
	) {
		ExposedDropdownMenuBox(
			expanded = expanded,
			onExpandedChange = {
				if(state.enabled) {
					expanded = it
				}
			},
		) {
			TextField(
				value = state.equalizerEffectType.name,
				onValueChange = {},
				modifier = Modifier
					.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
					.padding(horizontal = 0.dp)
					.wrapContentWidth(),
				readOnly = true,
				enabled = state.enabled,
				maxLines = 1,
				trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
				colors = ExposedDropdownMenuDefaults.textFieldColors(
					unfocusedContainerColor = Color.Transparent,
					focusedContainerColor = Color.Transparent,
					disabledContainerColor = Color.Transparent,
					unfocusedIndicatorColor = Color.Transparent,
					focusedIndicatorColor = Color.Transparent,
					disabledIndicatorColor = Color.Transparent,
				),
			)
			ExposedDropdownMenu(
				expanded = expanded,
				onDismissRequest = {
					expanded = false
				}
			) {
				EqualizerEffectType.entries.forEach { equalizerEffectType ->
					DropdownMenuItem(
						text = {
							Text(
								text = equalizerEffectType.name,
								style = MaterialTheme.typography.bodyLarge
							)
						},
						onClick = {
							onEvent(
								EqualizerEvent.EqualizerEffectTypeChange(
									equalizerEffectType
								)
							)
							expanded = false
						}
					)
				}
			}
		}
		IconButton(
			onClick = {
				onEvent(EqualizerEvent.ResetEqualizer)
			},
			enabled = state.enabled
		) {
			Icon(
				painter = painterResource(R.drawable.ic_settings_backup_restore),
				contentDescription = null,
				tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
			)
		}
	}
}