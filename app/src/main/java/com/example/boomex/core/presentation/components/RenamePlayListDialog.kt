package com.example.boomex.core.presentation.components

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenamePlayListDialog(
	playlistName: String,
	modifier: Modifier = Modifier,
	onRename: (String) -> Unit,
	onDismiss: () -> Unit
) {
	var name by remember { mutableStateOf(playlistName) }

	BasicAlertDialog(
		onDismissRequest = onDismiss
	) {
		Column (
			modifier = modifier
				.wrapContentSize()
				.clip(RoundedCornerShape(32.dp))
				.background(
					MaterialTheme.colorScheme.surface,
					RoundedCornerShape(32.dp)
				)
				.padding(16.dp)
		){
			Text(
				text = stringResource(R.string.rename_playlist),
				style = MaterialTheme.typography.titleLarge
			)
			Spacer(Modifier.height(16.dp))
			OutlinedTextField(
				value = name,
				onValueChange = {
					name = it
				},
				label = {
					Text(stringResource(R.string.playlist_name))
				},
				placeholder = {
					Text(
						text = stringResource(R.string.playlist_name),
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
					)
				},
				shape = RoundedCornerShape(16.dp)
			)
			Spacer(Modifier.height(32.dp))
			Row (
				modifier = Modifier
					.fillMaxWidth(),
				horizontalArrangement = Arrangement.End
			){
				TextButton(
					onClick = {
						onDismiss()
					}
				) {
					Text(stringResource(R.string.cancel))
				}
				Spacer(Modifier.width(16.dp))
				TextButton(
					onClick = {
						if (name.isNotEmpty()) {
							onRename(name)
						}
						onDismiss()
					},
					enabled = name.isNotEmpty()
				) {
					Text(stringResource(R.string.rename))
				}
			}
		}
	}
}