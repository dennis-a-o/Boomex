package com.example.boomex.feature.artistdetail

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.example.boomex.feature.artistdetail.components.ArtistDetailCompact
import com.example.boomex.feature.artistdetail.components.ArtistDetailExpanded
import com.example.boomex.feature.artistdetail.components.ArtistDetailSelectTopBar
import com.example.boomex.feature.artistdetail.components.ArtistDetailTopBar

@Composable
fun ArtistDetailScreen(
	viewModel: ArtistDetailViewModel = hiltViewModel(),
	windowSizeClass: WindowSizeClass,
	onBackClicked: () -> Unit,
) {
	val state by viewModel.state.collectAsState()
	val playlists by viewModel.playlists.collectAsState()
	val currentPlayingSong by viewModel.currentPlayingSong.collectAsState(null)

	val context = LocalContext.current

	BackHandler(state.isSelecting){
		if (state.isSelecting){
			viewModel.onEvent(ArtistDetailEvent.ClearSelection)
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
			playLists = playlists,
			onSelect = { playlist ->
				viewModel.onEvent(ArtistDetailEvent.AddToPlaylist(playlist))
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
				viewModel.onEvent(ArtistDetailEvent.AddPlaylist(name))
			},
			onDismiss = {
				openNewPlaylistDialog = false
			}
		)
	}

	val folderLauncher = rememberLauncherForActivityResult(
		ActivityResultContracts.OpenDocumentTree()
	) { result ->
		result?.let { uri ->
			val flags = Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION
			context.contentResolver.takePersistableUriPermission(uri,flags)
		}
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
			ArtistDetailSelectTopBar(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				},
				onShareClicked = {
					viewModel.onEvent(ArtistDetailEvent.Share(context))
				},
				onAddToPlaylist = {
					openAddToPlaylistBottomSheet = true
				},
				onDeleteClicked = {
					if (context.contentResolver.persistedUriPermissions.isEmpty()){
						folderLauncher.launch(null)
					}else{
						viewModel.onEvent(ArtistDetailEvent.DeleteArtistSong)
					}
				}
			)
		}else{
			ArtistDetailTopBar(
				state = state,
				expandedMode = windowSizeClass != WindowSizeClass.Compact,
				showTitle = firstItemVisible,
				onEvent = {
					viewModel.onEvent(it)
				},
				onBackClicked = onBackClicked,
				onDeleteClicked = {
					if (context.contentResolver.persistedUriPermissions.isEmpty()){
						folderLauncher.launch(null)
					}else{
						viewModel.onEvent(ArtistDetailEvent.DeleteArtist)
					}
				}
			)
		}

		if (windowSizeClass == WindowSizeClass.Compact){
			ArtistDetailCompact(
				state = state,
				scrollState = lazyListState,
				currentPlayingSong = currentPlayingSong,
				onEvent = {
					viewModel.onEvent(it)
				}
			)
		}else{
			ArtistDetailExpanded(
				state = state,
				currentPlayingSong = currentPlayingSong,
				onEvent = {
					viewModel.onEvent(it)
				}
			)
		}
	}
}