package com.example.boomex.feature.artistdetail.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.boomex.R
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder
import com.example.boomex.core.presentation.components.DeleteDialog
import com.example.boomex.feature.artistdetail.ArtistDetailEvent
import com.example.boomex.feature.artistdetail.ArtistDetailState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistDetailTopBar (
	state: ArtistDetailState,
	expandedMode: Boolean,
	showTitle: Boolean,
	modifier: Modifier = Modifier,
	onBackClicked: () -> Unit,
	onDeleteClicked: () -> Unit,
	onEvent: (ArtistDetailEvent) -> Unit
) {
	var expanded by remember { mutableStateOf(false) }
	var showDeleteDialog by remember { mutableStateOf(false) }

	if (showDeleteDialog){
		DeleteDialog(
			title = stringResource(R.string.delete_artist),
			onDismiss = {
				showDeleteDialog = false
			},
			onDelete = {
				onDeleteClicked()
			}
		)
	}

	TopAppBar(
		title = {
			if (showTitle || expandedMode){
				state.artist?.name?.let {
					Text(
						text = it,
						maxLines = 1,
						overflow = TextOverflow.Ellipsis,
					)
				}
			}
		},
		modifier = modifier,
		navigationIcon = {
			IconButton(onClick = onBackClicked) {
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
				}
			) {
				Icon(
					painter = painterResource(R.drawable.ic_sort),
					contentDescription = null
				)
			}
			if (state.isDeleting){
				CircularProgressIndicator(Modifier.size(20.dp))
			}else {
				IconButton(
					onClick = {
						showDeleteDialog = true
					}
				) {
					Icon(
						painter = painterResource(R.drawable.ic_delete_outline),
						contentDescription = null
					)
				}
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
							onEvent(ArtistDetailEvent.SortOrderChange(SortOrder.ASC))
							onEvent(ArtistDetailEvent.SortColumnChange(sortColumn))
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
							onEvent(ArtistDetailEvent.SortOrderChange(SortOrder.DESC))
							onEvent(ArtistDetailEvent.SortColumnChange(sortColumn))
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
			containerColor = Color.Transparent
		)
	)
}