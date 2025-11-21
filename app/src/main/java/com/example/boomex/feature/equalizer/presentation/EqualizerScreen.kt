package com.example.boomex.feature.equalizer.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.boomex.R
import com.example.boomex.feature.equalizer.presentation.components.EqualizerControl
import com.example.boomex.feature.equalizer.presentation.components.EqualizerEffectItem
import com.example.boomex.feature.equalizer.presentation.components.EqualizerSelectSection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerScreen(
	viewModel: EqualizerViewModel = hiltViewModel(),
	onBackClicked: () -> Unit
) {
	val state by viewModel.equalizerState.collectAsState()

	Column(
		modifier = Modifier
			.fillMaxSize()
	) {
		TopAppBar(
			title = {
				Text(stringResource(R.string.equalizer))
			},
			navigationIcon = {
				IconButton(
					onClick = onBackClicked
				) {
					Icon(
						painter = painterResource(R.drawable.ic_arrow_back),
						contentDescription = null
					)
				}
			},
			colors = TopAppBarDefaults.topAppBarColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
			)
		)
		Column(
			modifier = Modifier
				.fillMaxSize()
				.verticalScroll(rememberScrollState())
				.padding(horizontal = 16.dp)
		) {
			Spacer(Modifier.height(16.dp))
			Row(
				modifier = Modifier
					.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween,
				verticalAlignment = Alignment.CenterVertically
			) {
				Text(
					text = stringResource(R.string.enabled),
					style = MaterialTheme.typography.bodyLarge
				)
				Switch(
					checked = state.enabled,
					onCheckedChange = {
						viewModel.onEvent(EqualizerEvent.EnabledChange(it))
					}
				)
			}
			Spacer(Modifier.height(16.dp))
			EqualizerSelectSection(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				}
			)
			Spacer(Modifier.height(32.dp))
			EqualizerControl(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				}
			)
			Spacer(Modifier.height(32.dp))
			EqualizerEffectItem(
				name = stringResource(R.string.virtualizer),
				value = state.virtualizerStrength,
				enabled = state.enabled,
				onValueChange = {
					viewModel.onEvent(EqualizerEvent.VirtualizerChange(it))
				}
			)
			Spacer(Modifier.height(32.dp))
			EqualizerEffectItem(
				name = stringResource(R.string.bass_booster),
				value = state.bassStrength,
				enabled = state.enabled,
				onValueChange = {
					viewModel.onEvent(EqualizerEvent.BassBoostChange(it))
				}
			)
			Spacer(Modifier.height(32.dp))
			EqualizerEffectItem(
				name = stringResource(R.string.loudness),
				value = state.loudnessLevel,
				enabled = state.enabled,
				range = 0f..10_000f,
				onValueChange = {
					viewModel.onEvent(EqualizerEvent.LoudnessChange(it))
				}
			)
			Spacer(Modifier.height(32.dp))
		}
	}
}