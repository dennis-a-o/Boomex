package com.example.boomex.feature.artists

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.boomex.core.domain.model.Artist
import com.example.boomex.core.presentation.SearchType
import com.example.boomex.core.presentation.WindowSizeClass
import com.example.boomex.core.presentation.components.AddToPlaylistBottomSheet
import com.example.boomex.core.presentation.components.NewPlayListDialog
import com.example.boomex.feature.artists.components.ArtistsItem
import com.example.boomex.feature.artists.components.ArtistsSelectTopBar
import com.example.boomex.feature.artists.components.ArtistsTopBar

@Composable
fun ArtistsScreen(
	windowSizeClass: WindowSizeClass,
	viewModel: ArtistsViewModel = hiltViewModel(),
	onArtistClicked: (Artist) -> Unit,
	onSearchClicked: (SearchType) -> Unit,
	onSettingsClicked: () -> Unit
) {
	val artists by viewModel.artists.collectAsState()
	val state by viewModel.state.collectAsState()
	val playlists by viewModel.playlists.collectAsStateWithLifecycle()

	val context = LocalContext.current

	BackHandler(state.isSelecting){
		if (state.isSelecting){
			viewModel.onEvent(ArtistsEvent.ClearSelect)
		}
	}

	var openAddToPlaylistBottomSheet by remember { mutableStateOf(false) }
	var openNewPlaylistDialog by remember { mutableStateOf(false) }


	if (openAddToPlaylistBottomSheet){
		AddToPlaylistBottomSheet(
			playLists = playlists,
			onSelect = { playlist ->
				viewModel.onEvent(ArtistsEvent.AddToPlaylist(playlist))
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
				viewModel.onEvent(ArtistsEvent.AddPlaylist(newPlaylistName))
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
			context.contentResolver.takePersistableUriPermission(uri, flags)
		}
	}

	Column (
		modifier = Modifier
			.fillMaxSize()
	){
		if (state.isSelecting){
			ArtistsSelectTopBar(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				},
				onDeleteClicked = {
					if (context.contentResolver.persistedUriPermissions.isNotEmpty()){
						viewModel.onEvent(ArtistsEvent.Delete)
					}else{
						folderLauncher.launch(null)
					}
				},
				onAddToPlaylist = {
					openAddToPlaylistBottomSheet = true
				}
			)
		}else{
			ArtistsTopBar(
				state = state,
				onEvent = {
					viewModel.onEvent(it)
				},
				onSearchClicked = {
					onSearchClicked(SearchType.ARTISTS)
				},
				onSettingClicked = onSettingsClicked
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
			items(artists.size){ index ->
				ArtistsItem(
					artist = artists[index],
					selected = artists[index] in state.selectedArtists,
					onClick = {
						if (state.isSelecting){
							viewModel.onEvent(ArtistsEvent.Select(it))
						}else{
							onArtistClicked(it)
						}
					},
					onLongClick = {
						viewModel.onEvent(ArtistsEvent.Select(it))
					}
				)
			}
		}
	}
}