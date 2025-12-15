package com.example.boomex.feature.songs

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.presentation.SearchType
import com.example.boomex.core.presentation.components.AddToPlaylistBottomSheet
import com.example.boomex.core.presentation.components.NewPlayListDialog
import com.example.boomex.feature.songs.components.SongItem
import com.example.boomex.feature.songs.components.SongsSelectTopAppBar
import com.example.boomex.feature.songs.components.SongsTopAppBar


@Composable
fun SongsScreen(
	viewModel: SongsViewModel = hiltViewModel(),
	onSearchClicked: (SearchType) -> Unit,
	onSettingsClicked: () -> Unit,
	onEditTagClicked: (Long) -> Unit
) {
	val songs by viewModel.songs.collectAsState()
	val state by viewModel.songsState.collectAsState()
	val playlists by viewModel.playlists.collectAsState()
	val currentSong by viewModel.currentSong.collectAsState()

	val context = LocalContext.current

	BackHandler(state.isSelecting){
		if (state.isSelecting){
			viewModel.onEvent(SongsEvent.ClearSelect)
		}
	}

	var openAddToPlaylistBottomSheet by remember { mutableStateOf(false) }
	var openNewPlaylistDialog by remember { mutableStateOf(false) }
	var songToAddToPlaylist by remember { mutableStateOf<Song?>(null) }


	if (openAddToPlaylistBottomSheet){
		AddToPlaylistBottomSheet(
			playLists = playlists,
			onSelect = { playlist ->
				if (state.isSelecting) {
					viewModel.onEvent(SongsEvent.SelectedEvent.AddToPlaylist(playlist))
				}else{
					songToAddToPlaylist?.let {
						viewModel.onEvent(SongsEvent.AddToPlaylist(it,playlist ))
						songToAddToPlaylist = null
					}
				}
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
			onCreate = { newPlaylistName->
				viewModel.onEvent(SongsEvent.AddNewPlaylist(newPlaylistName))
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

	val currentSongIndex by remember(currentSong) {
		derivedStateOf { songs.indexOf(currentSong) }
	}

	LaunchedEffect(currentSongIndex) {
		if (currentSongIndex >= 0) {
			lazyListState.scrollToItem(currentSongIndex)
		}
	}

	Column (
		modifier = Modifier
			.fillMaxSize()
	){
		if (state.isSelecting){
			SongsSelectTopAppBar(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				},
				onShareClicked ={
					viewModel.onEvent(SongsEvent.SelectedEvent.Share(context))
				},
				onAddToPlaylist = {
					openAddToPlaylistBottomSheet = true
				},
				onDeleteClicked = {
					if(context.contentResolver.persistedUriPermissions.isEmpty()){
						folderLauncher.launch(null)
					}else{
						viewModel.onEvent(SongsEvent.SelectedEvent.Delete)
					}
				}
			)
		}else {
			SongsTopAppBar(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				},
				onSearchClicked = { onSearchClicked(SearchType.SONGS) },
				onSettingClicked = onSettingsClicked
			)
		}
		LazyColumn(
			state = lazyListState
		) {
			items(songs, key = { it.id }){ song ->
				SongItem(
					song = song,
					selected = song in state.selectedSongs,
					isPlaying = song  == currentSong,
					onAddToPlaylist = { song ->
						songToAddToPlaylist = song
						openAddToPlaylistBottomSheet = true
					},
					onShare = { song ->
						viewModel.onEvent(SongsEvent.Share(song, context))
					},
					onEditTag = { song ->
						onEditTagClicked(song.id)
					},
					onEvent = { event ->
						viewModel.onEvent(event)
					},
					onDelete = { song ->
						if(context.contentResolver.persistedUriPermissions.isEmpty()){
							folderLauncher.launch(null)
						}else{
							viewModel.onEvent(SongsEvent.Delete(song))
						}
					}
				)
				Spacer(Modifier.height(2.dp))
			}
		}
	}
}
