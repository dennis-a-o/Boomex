package com.example.boomex.feature.songs.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder
import com.example.boomex.feature.songs.SongsEvent
import com.example.boomex.feature.songs.SongsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongsTopAppBar(
	state: SongsState,
	modifier: Modifier = Modifier,
	onEvent: (SongsEvent) -> Unit,
	onSearchClicked: () -> Unit,
	onSettingClicked: () -> Unit,
) {
	var expanded by remember { mutableStateOf(false) }

	TopAppBar(
		title = {
			Text(stringResource(R.string.songs))
		},
		modifier = modifier,
		actions = {
			IconButton(
				onClick = {
					onSearchClicked()
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_search),
					contentDescription = stringResource(R.string.search)
				)
			}
			IconButton(
				onClick = {
					expanded = true
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_sort),
					contentDescription = stringResource(R.string.sort)
				)
			}
			IconButton(
				onClick = {
					onSettingClicked()
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_settings_outlined),
					contentDescription = stringResource(R.string.settings)
				)
			}
				DropdownMenu(
					expanded = expanded,
					onDismissRequest = {
						expanded = false
					},
					modifier = Modifier
						.widthIn(150.dp, 600.dp),
					shape = RoundedCornerShape(16.dp),
					containerColor = MaterialTheme.colorScheme.surface
				) {
					DropdownMenuItem(
						text = {
							Text(text = stringResource(R.string.sort_by))
						},
						onClick = {},
						enabled = false
					)
					SongSortColumn.entries.forEach { sortColumn ->
						DropdownMenuItem(
							text = {
								Text(
									text = "${sortColumn.value} ${stringResource(R.string.ascending)}",
									style = MaterialTheme.typography.bodyLarge
								)
							},
							onClick = {
								onEvent(SongsEvent.SortOrderChanged(SortOrder.ASC))
								onEvent(SongsEvent.SortColumnChanged(sortColumn))
								expanded = false
							},
							leadingIcon = {
								if (sortColumn == state.sortColumn && state.sortOrder == SortOrder.ASC){
									Icon(
										painter = painterResource(R.drawable.ic_radio_button_checked),
										contentDescription = null,
										tint = MaterialTheme.colorScheme.primary
									)
								}else{
									Icon(
										painter = painterResource(R.drawable.ic_radio_button),
										contentDescription = null,
									)
								}
							}
						)
						DropdownMenuItem(
							text = {
								Text(
									text = "${sortColumn.value} ${stringResource(R.string.descending)}",
									style = MaterialTheme.typography.bodyLarge
								)
							},
							onClick = {
								onEvent(SongsEvent.SortOrderChanged(SortOrder.DESC))
								onEvent(SongsEvent.SortColumnChanged(sortColumn))
								expanded = false
							},
							leadingIcon = {
								if (sortColumn == state.sortColumn && state.sortOrder == SortOrder.DESC){
									Icon(
										painter = painterResource(R.drawable.ic_radio_button_checked),
										contentDescription = null,
										tint = MaterialTheme.colorScheme.primary
									)
								}else{
									Icon(
										painter = painterResource(R.drawable.ic_radio_button),
										contentDescription = null,
									)
								}
							}
						)
					}
				}

		},
		colors = TopAppBarDefaults.topAppBarColors(
			containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
		)
	)
}