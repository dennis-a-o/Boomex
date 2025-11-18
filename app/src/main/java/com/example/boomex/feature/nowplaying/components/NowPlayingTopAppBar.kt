package com.example.boomex.feature.nowplaying.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.presentation.components.SongDetailsDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingTopAppBar(
	song: Song?,
	majorColor: Color,
	minorColor: Color,
	onBackClicked: () -> Unit,
	onPlaybackSpeedClicked: () -> Unit,
	onAddToPlaylistClicked: () -> Unit,
	onEditTagClicked: () -> Unit,
) {
	var expanded by remember { mutableStateOf(false) }
	var showDetailDialog by remember { mutableStateOf(false) }

	if (showDetailDialog){
		song?.let {
			SongDetailsDialog(
				song = it,
				onDismiss = {
					showDetailDialog = false
				}
			)
		}
	}

	TopAppBar(
		title = {},
		navigationIcon = {
			IconButton(
				onClick = onBackClicked,
			) {
				Icon(
					painter = painterResource(R.drawable.ic_arrow_back),
					contentDescription = null
				)
			}
		},
		actions = {
			IconButton(
				onClick = {
					expanded = true
				},
			) {
				Icon(
					painter = painterResource(R.drawable.ic_more_vert),
					contentDescription = null
				)
			}
			DropdownMenu(
				expanded = expanded,
				onDismissRequest = {
					expanded = false
				},
				containerColor = majorColor,
				shape = RoundedCornerShape(16.dp)
			) {
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.add_to_playlist),
							style = MaterialTheme.typography.bodyLarge,
							color = minorColor
						)
					},
					onClick = {
						expanded = false
						onAddToPlaylistClicked()
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.playback_effects),
							style = MaterialTheme.typography.bodyLarge,
							color = minorColor
						)
					},
					onClick = {
						expanded = false
						onPlaybackSpeedClicked()
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.details),
							style = MaterialTheme.typography.bodyLarge,
							color = minorColor
						)
					},
					onClick = {
						expanded = false
						showDetailDialog = true
					}
				)
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(R.string.edit_tag),
							style = MaterialTheme.typography.bodyLarge,
							color = minorColor
						)
					},
					onClick = {
						expanded = false
						onEditTagClicked()
					}
				)
			}
		},
		colors = TopAppBarDefaults.topAppBarColors(
			containerColor = majorColor,
			navigationIconContentColor = minorColor,
			actionIconContentColor = minorColor
		)
	)
}