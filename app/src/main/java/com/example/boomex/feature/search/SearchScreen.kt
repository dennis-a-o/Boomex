package com.example.boomex.feature.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.boomex.R
import com.example.boomex.feature.search.components.SearchAlbumItem
import com.example.boomex.feature.search.components.SearchArtistItem
import com.example.boomex.feature.search.components.SearchPlaylistItem
import com.example.boomex.feature.search.components.SearchSongItem
import com.example.boomex.feature.search.components.SearchTopBar
import com.example.boomex.feature.search.components.SearchTypeSection

@Composable
fun SearchScreen(
	viewModel: SearchViewModel = hiltViewModel(),
	onBackClicked: () -> Unit,
	onAlbumClicked: (Long) -> Unit,
	onArtistClicked: (Long) -> Unit,
	onPlaylistClicked: (Long) -> Unit
) {
	val state by viewModel.state.collectAsState()

	var searchBarExpanded by rememberSaveable { mutableStateOf(true) }

	Column(
		modifier = Modifier
			.fillMaxSize()
	) {
		SearchTopBar(
			query = state.query,
			expanded = searchBarExpanded,
			onQueryChange = {
				viewModel.onEvent(SearchEvent.QueryChange(it))
			},
			onExpandChange = {
				searchBarExpanded = it
			},
			onBackClicked = onBackClicked,
			onSearchClicked = {
				viewModel.onEvent(SearchEvent.Search)
			}
		)
		Spacer(Modifier.height(16.dp))
		SearchTypeSection(
			selectedSearchType = state.searchType,
			onSelect = {
				viewModel.onEvent(SearchEvent.SearchTypeChange(it))
			}
		)
		Spacer(Modifier.height(16.dp))
		if (state.songs.isEmpty() && state.albums.isEmpty() && state.artists.isEmpty() && state.playlists.isEmpty()) {
			Box(
				modifier = Modifier.fillMaxSize(),
				contentAlignment = Alignment.Center
			) {
				Text(
					text = stringResource(R.string.no_results),
					style = MaterialTheme.typography.titleLarge
				)
			}
		}else if (state.isSearching){
			Box(
				modifier = Modifier.fillMaxSize(),
				contentAlignment = Alignment.Center
			) {
				CircularProgressIndicator()
			}
		}else {
			LazyColumn(
				modifier = Modifier
			) {
				state.songs.forEach { song ->
					item {
						SearchSongItem(
							song = song,
							onClick = {
								viewModel.onEvent(SearchEvent.SongClicked(it))
							}
						)
					}
				}
				state.albums.forEach { album ->
					item {
						SearchAlbumItem(
							album = album,
							onClick = {
								onAlbumClicked(it.albumId)
							}
						)
					}
				}
				state.artists.forEach { artist ->
					item {
						SearchArtistItem(
							artist = artist,
							onClick = {
								onArtistClicked(it.id)
							}
						)
					}
				}
				state.playlists.forEach { playList ->
					item {
						SearchPlaylistItem(
							playList = playList,
							onClick = {
								onPlaylistClicked(it.id)
							}
						)
					}
				}
			}
		}
	}
}