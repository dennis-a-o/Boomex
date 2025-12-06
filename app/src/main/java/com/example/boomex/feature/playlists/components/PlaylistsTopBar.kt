package com.example.boomex.feature.playlists.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.boomex.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsTopBar(
	modifier: Modifier = Modifier,
	onSearchClicked: () -> Unit,
	onAddClicked: () -> Unit,
	onSettingsClicked: () -> Unit
) {

	TopAppBar(
		title = {
			Text(stringResource(R.string.playlists))
		},
		modifier = modifier,
		actions = {
			IconButton(
				onClick = onSearchClicked
			) {
				Icon(
					painter = painterResource(R.drawable.ic_search),
					contentDescription = stringResource(R.string.search)
				)
			}
			IconButton(
				onClick = onAddClicked
			) {
				Icon(
					painter = painterResource(R.drawable.ic_add_box),
					contentDescription = stringResource(R.string.sort)
				)
			}
			IconButton(
				onClick = onSettingsClicked
			) {
				Icon(
					painter = painterResource(R.drawable.ic_settings_outlined),
					contentDescription = stringResource(R.string.sort)
				)
			}
		}
	)
}