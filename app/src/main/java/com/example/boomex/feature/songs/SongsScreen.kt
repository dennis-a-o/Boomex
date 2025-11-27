package com.example.boomex.feature.songs

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.presentation.SearchType
import com.example.boomex.core.presentation.WindowSizeClass
import com.example.boomex.core.presentation.components.AddToPlaylistBottomSheet
import com.example.boomex.core.presentation.components.NewPlayListDialog
import com.example.boomex.core.presentation.components.SongDetailsDialog
import com.example.boomex.feature.search.SearchEvent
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
	val playlists by viewModel.playlists.collectAsStateWithLifecycle()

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

	val deleteLauncher = rememberLauncherForActivityResult(
		ActivityResultContracts.StartIntentSenderForResult()
	) { result ->
		if (result.resultCode != Activity.RESULT_OK){
			Toast.makeText(context,"Permission denied",Toast.LENGTH_LONG).show()
		}
	}

	state.intentRequest?.let { intentSenderRequest ->
		LaunchedEffect(intentSenderRequest) {
			deleteLauncher.launch(intentSenderRequest)
			viewModel.onEvent(SongsEvent.ClearIntentRequest)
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
		LazyColumn {
			items(songs.size){
				SongItem(
					song = songs[it],
					selected = songs[it] in state.selectedSongs,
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
					}
				)
				Spacer(Modifier.height(2.dp))
			}
		}
	}
}
