package com.example.boomex.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.boomex.app.navigation.Route
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.MusicRepository
import com.example.boomex.core.domain.repository.PlayerRepository
import com.example.boomex.core.presentation.SearchType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
	private val musicRepository: MusicRepository,
	private val playerRepository: PlayerRepository,
	savedStateHandle: SavedStateHandle
): ViewModel() {
	private val searchType = SearchType.valueOf(savedStateHandle.toRoute<Route.Search>().searchType)

	private val _state = MutableStateFlow(SearchState(searchType = searchType))

	val state = _state.asStateFlow()

	init {
		search()
	}

	fun onEvent(event: SearchEvent){
		when(event) {
			is SearchEvent.QueryChange -> updateQuery(event.query)
			SearchEvent.Search -> search()
			is SearchEvent.SearchTypeChange -> updateSearchType(event.searchType)
			is SearchEvent.SongClicked -> play(event.song)
		}
	}

	private fun search(){
		_state.update { it.copy(isSearching = true) }
		if (_state.value.query.isEmpty()){
			_state.update {
				it.copy(
					songs = emptyList(),
					albums = emptyList(),
					artists = emptyList(),
					playlists = emptyList()
				)
			}
		}else {
			when (_state.value.searchType) {
				SearchType.SONGS -> searchSongs()
				SearchType.ARTISTS -> searchArtists()
				SearchType.ALBUMS -> searchAlbums()
				SearchType.PLAYLISTS -> searchPlaylists()
			}
		}
	}

	private fun updateSearchType(searchType: SearchType){
		viewModelScope.launch {
			_state.update {
				it.copy(
					searchType = searchType,
					songs = emptyList(),
					albums = emptyList(),
					artists = emptyList(),
					playlists = emptyList()
				)
			}
		}
		search()
	}

	private fun updateQuery(query: String){
		viewModelScope.launch {
			_state.update {
				it.copy(query = query)
			}
		}
		search()
	}

	private fun searchSongs(){
		viewModelScope.launch {
			val result = musicRepository.searchSongs(_state.value.query).first()
			_state.update {
				it.copy(
					isSearching = false,
					songs = result
				)
			}
		}
	}

	private fun searchArtists(){
		viewModelScope.launch {
			val result = musicRepository.searchArtists(_state.value.query).first()
			_state.update {
				it.copy(
					isSearching = false,
					artists = result
				)
			}
		}
	}
	private fun searchAlbums(){
		viewModelScope.launch {
			val result = musicRepository.searchAlbums(_state.value.query).first()
			_state.update {
				it.copy(
					isSearching = false,
					albums = result
				)
			}
		}
	}
	private fun searchPlaylists(){
		viewModelScope.launch {
			val result = musicRepository.searchPlaylists(_state.value.query).first()
			_state.update {
				it.copy(
					isSearching = false,
					playlists = result
				)
			}
		}
	}

	private fun play(song: Song){
		viewModelScope.launch {
			playerRepository.setPlayListSongs(
				songs = _state.value.songs,
				startPosition = _state.value.songs.indexOf(song)
			)
		}
	}
}