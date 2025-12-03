package com.example.boomex.feature.playlistdetail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.boomex.core.presentation.WindowSizeClass
import com.example.boomex.core.presentation.components.AddToPlaylistBottomSheet
import com.example.boomex.core.presentation.components.NewPlayListDialog
import com.example.boomex.feature.playlistdetail.components.PlaylistDetailCompact
import com.example.boomex.feature.playlistdetail.components.PlaylistDetailExpanded
import com.example.boomex.feature.playlistdetail.components.PlaylistDetailSelectTopBar
import com.example.boomex.feature.playlistdetail.components.PlaylistDetailTopBar

@Composable
fun PlaylistDetailScreen(
	viewModel: PlaylistDetailViewModel = hiltViewModel(),
	windowSizeClass: WindowSizeClass,
	onBackClicked: () -> Unit,
) {
	val state by viewModel.state.collectAsState()

	val context = LocalContext.current

	BackHandler(state.isSelecting){
		if (state.isSelecting){
			viewModel.onEvent(PlaylistDetailEvent.ClearSelected)
		}
	}

	LaunchedEffect(state.isDeleted) {
		if (state.isDeleted){
			onBackClicked()
		}
	}

	var openAddToPlaylistBottomSheet by remember { mutableStateOf(false) }
	var openNewPlaylistDialog by remember { mutableStateOf(false) }

	if (openAddToPlaylistBottomSheet){
		AddToPlaylistBottomSheet(
			playLists = state.playlists,
			onSelect = { playlist ->
				viewModel.onEvent(PlaylistDetailEvent.AddToPlaylistSelected(playlist))
			},
			onNewPlayList = {
				openNewPlaylistDialog = true
			},
			onDismiss = {
				openAddToPlaylistBottomSheet = false
			}
		)
	}

	if (openNewPlaylistDialog){
		NewPlayListDialog(
			onCreate = { name->
				viewModel.onEvent(PlaylistDetailEvent.AddPlaylist(name))
			},
			onDismiss = {
				openNewPlaylistDialog = false
			}
		)
	}

	val lazyListState = rememberLazyListState()

	val firstItemVisible by remember {
		derivedStateOf {
			with(lazyListState){
				firstVisibleItemIndex > 0
			}

		}
	}

	Column (
		modifier = Modifier
			.fillMaxSize()
	){
		if (state.isSelecting){
			PlaylistDetailSelectTopBar(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				},
				onAddToPlaylist = {
					openAddToPlaylistBottomSheet = true
				},
				onShareClicked = {
					viewModel.onEvent(PlaylistDetailEvent.ShareSelected(context))
				}
			)
		}else{
			PlaylistDetailTopBar(
				state = state,
				expandedMode = windowSizeClass != WindowSizeClass.Compact,
				showTitle = firstItemVisible,
				onBackClicked = onBackClicked,
				onEvent = {
					viewModel.onEvent(it)
				}
			)
		}

		if (windowSizeClass == WindowSizeClass.Compact){
			PlaylistDetailCompact(
				state = state,
				scrollState = lazyListState,
				onEvent = {
					viewModel.onEvent(it)
				}
			)
		}else{
			PlaylistDetailExpanded(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				}
			)
		}
	}
}