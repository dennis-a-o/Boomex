package com.example.boomex.feature.albumdetail

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import com.example.boomex.feature.albumdetail.components.AlbumDetailCompact
import com.example.boomex.feature.albumdetail.components.AlbumDetailExpanded
import com.example.boomex.feature.albumdetail.components.AlbumDetailSelectTopBar
import com.example.boomex.feature.albumdetail.components.AlbumDetailTopBar

@Composable
fun AlbumDetailScreen(
	windowSizeClass: WindowSizeClass,
	viewModel: AlbumDetailViewModel = hiltViewModel(),
	onBackClicked: () -> Unit,
	onAlbumDeleted: () -> Unit
) {
	val state by viewModel.state.collectAsState()
	val playlists by viewModel.playlists.collectAsState()
	val currentPlayingSong by viewModel.currentPlayingSong.collectAsState(null)

	val context = LocalContext.current

	BackHandler(state.isSelecting){
		if (state.isSelecting){
			viewModel.onEvent(AlbumDetailEvent.ClearSelection)
		}
	}

	LaunchedEffect(state.isDeleted) {
		if (state.isDeleted){
			onAlbumDeleted()
		}
	}

	var openAddToPlaylistBottomSheet by remember { mutableStateOf(false) }
	var openNewPlaylistDialog by remember { mutableStateOf(false) }

	if (openAddToPlaylistBottomSheet){
		AddToPlaylistBottomSheet(
			playLists = playlists,
			onSelect = { playlist ->
				viewModel.onEvent(AlbumDetailEvent.AddToPlaylist(playlist))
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
				viewModel.onEvent(AlbumDetailEvent.AddPlaylist(name))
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
	val scrollState =  rememberScrollState()

	Column (
		modifier = Modifier
			.fillMaxSize()
	){
		if (state.isSelecting){
			AlbumDetailSelectTopBar(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				},
				onShareClicked = {
					viewModel.onEvent(AlbumDetailEvent.Share(context))
				},
				onAddToPlaylist = {
					openAddToPlaylistBottomSheet = true
				},
				onDeleteClicked = {
					if (context.contentResolver.persistedUriPermissions.isEmpty()){
						folderLauncher.launch(null)
					}else{
						viewModel.onEvent(AlbumDetailEvent.DeleteAlbumSong)
					}
				}
			)
		}else{
			AlbumDetailTopBar(
				state = state,
				expandedMode = windowSizeClass != WindowSizeClass.Compact,
				scrollState = scrollState,
				onEvent = {
					viewModel.onEvent(it)
				},
				onBackClicked = onBackClicked,
				onDeleteClicked = {
					if (context.contentResolver.persistedUriPermissions.isEmpty()){
						folderLauncher.launch(null)
					}else{
						viewModel.onEvent(AlbumDetailEvent.DeleteAlbum)
					}
				}
			)
		}

		if (windowSizeClass == WindowSizeClass.Compact){
			Column (
				modifier = Modifier
					.fillMaxSize()
					.verticalScroll(scrollState)
			){
				AlbumDetailCompact(
					state = state,
					currentPlayingSong = currentPlayingSong,
					onEvent = {
						viewModel.onEvent(it)
					}
				)
			}
		}else{
			AlbumDetailExpanded(
				state = state,
				currentPlayingSong = currentPlayingSong,
				onEvent = {
					viewModel.onEvent(it)
				}
			)
		}
	}
}