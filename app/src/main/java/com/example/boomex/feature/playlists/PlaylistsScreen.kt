package com.example.boomex.feature.playlists

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.presentation.SearchType
import com.example.boomex.core.presentation.WindowSizeClass
import com.example.boomex.core.presentation.components.AddToPlaylistBottomSheet
import com.example.boomex.core.presentation.components.NewPlayListDialog
import com.example.boomex.feature.playlists.components.PlaylistsItem
import com.example.boomex.feature.playlists.components.PlaylistsSelectTopBar
import com.example.boomex.feature.playlists.components.PlaylistsTopBar

@Composable
fun PlaylistsScreen(
	viewModel: PlaylistsViewModel = hiltViewModel(),
	windowSizeClass: WindowSizeClass,
	onPlaylistClicked: (PlayList) -> Unit,
	onSearchClicked: (SearchType) -> Unit,
	onSettingsClicked: () -> Unit,
) {
	val state by viewModel.state.collectAsState()

	BackHandler(state.isSelecting) {
		if (state.isSelecting) {
			viewModel.onEvent(PlaylistsEvent.ClearSelect)
		}
	}

	var openAddToPlaylistBottomSheet by remember { mutableStateOf(false) }
	var openNewPlaylistDialog by remember { mutableStateOf(false) }
	var currentPlaylistClicked by remember { mutableStateOf<PlayList?>(null) }

	if (openAddToPlaylistBottomSheet) {
		AddToPlaylistBottomSheet(
			playLists = state.playlists,
			onSelect = { playlist ->
				if (state.isSelecting) {
					viewModel.onEvent(PlaylistsEvent.AddToPlaylistSelected(playlist))
				} else {
					currentPlaylistClicked?.let {
						viewModel.onEvent(PlaylistsEvent.AddToPlaylist(it, playlist))
						currentPlaylistClicked = null
					}
				}
			},
			onNewPlayList = {
				openNewPlaylistDialog = true
			},
			onDismiss = {
				openAddToPlaylistBottomSheet = false
				currentPlaylistClicked = null
			}
		)
	}

	if (openNewPlaylistDialog) {
		NewPlayListDialog(
			onCreate = { newPlaylistName ->
				viewModel.onEvent(PlaylistsEvent.AddPlaylist(newPlaylistName))
			},
			onDismiss = {
				openNewPlaylistDialog = false
			}
		)
	}

	Column (
		modifier = Modifier
			.fillMaxSize()
	){
		if (state.isSelecting) {
			PlaylistsSelectTopBar(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				},
				onAddToPlaylist = {
					openAddToPlaylistBottomSheet = true
				}
			)
		}else{
			PlaylistsTopBar(
				onSearchClicked = {
					onSearchClicked(SearchType.PLAYLISTS)
				},
				onAddClicked = {
					openNewPlaylistDialog = true
				},
				onSettingsClicked = onSettingsClicked
			)
		}

		LazyVerticalStaggeredGrid(
			columns = if (windowSizeClass == WindowSizeClass.Compact){
				StaggeredGridCells.Fixed(2)
			}else {
				StaggeredGridCells.Fixed(4)
			},
			contentPadding = PaddingValues(16.dp),
			horizontalArrangement = Arrangement.spacedBy(16.dp),
			verticalItemSpacing = 16.dp,
		) {
			items(state.playlists){ playlist ->
				PlaylistsItem(
					playList = playlist,
					selected = playlist in state.selectedPlaylists,
					onClick = {
						if (state.isSelecting){
							viewModel.onEvent(PlaylistsEvent.Select(it))
						}else{
							onPlaylistClicked(it)
						}
					},
					onLongClick = {
						viewModel.onEvent(PlaylistsEvent.Select(it))
					},
					onEvent = {
						viewModel.onEvent(it)
					},
					onAddToPlaylist = {
						currentPlaylistClicked = it
						openAddToPlaylistBottomSheet = true
					}
				)
			}
		}
	}
}