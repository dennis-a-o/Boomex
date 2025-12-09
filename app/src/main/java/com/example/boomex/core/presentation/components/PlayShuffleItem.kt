package com.example.boomex.core.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R

@Composable
fun  PlayShuffleItem(
	contentColor: Color = MaterialTheme.colorScheme.primary,
	containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
	modifier: Modifier = Modifier,
	onPlayClicked: () -> Unit,
	onShuffleClicked: () -> Unit,
) {
	Row (
		modifier = modifier
			.fillMaxWidth(),
		horizontalArrangement = Arrangement.SpaceBetween
	){
		OutlinedButton(
			onClick = onPlayClicked,
			modifier = Modifier
				.weight(1f),
			border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
			colors = ButtonDefaults.outlinedButtonColors(
				contentColor = contentColor,
			)
		) {
			Icon(
				painterResource(R.drawable.ic_play),
				contentDescription = null
			)
			Spacer(Modifier.width(16.dp))
			Text(stringResource(R.string.play))
		}
		Spacer(Modifier.width(16.dp))
		Button(
			onClick = onShuffleClicked,
			modifier = Modifier
				.weight(1f),
			colors = ButtonDefaults.buttonColors(
				containerColor = contentColor
			)
		) {
			Icon(
				painterResource(R.drawable.ic_shuffle),
				contentDescription = null
			)
			Spacer(Modifier.width(16.dp))
			Text(stringResource(R.string.shuffle))
		}
	}
}