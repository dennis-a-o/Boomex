package com.example.boomex.feature.artists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.Artist
import com.example.boomex.core.domain.model.ArtistSortColumn
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.model.SortOrder
import com.example.boomex.core.domain.repository.MusicRepository
import com.example.boomex.core.domain.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArtistsViewModel @Inject constructor(
	private val musicRepository: MusicRepository,
	private val playerRepository: PlayerRepository,
): ViewModel() {
	private var artistsJob: Job? = null

	private val _state = MutableStateFlow(ArtistsState())
	private val _artists = MutableStateFlow(emptyList<Artist>())

	val state = _state.asStateFlow()
	val artists = _artists.asStateFlow()

	val playlists = musicRepository.getPlayLists()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = listOf()
		)

	init {
		artistsJob?.cancel()
		artistsJob = getArtists()
	}

	fun onEvent(event: ArtistsEvent){
		when(event) {
			is ArtistsEvent.AddPlaylist -> addPlaylist(event.name)
			ArtistsEvent.AddToPlayQueue -> addToQueue()
			is ArtistsEvent.AddToPlaylist -> addToPlaylist(event.playList)
			ArtistsEvent.ClearSelect -> clearSelect()
			ArtistsEvent.Delete -> delete()
			is ArtistsEvent.Select -> select(event.artist)
			is ArtistsEvent.SortColumnChange -> updateSortColumn(event.sortColumn)
			is ArtistsEvent.SortOrderChange -> updateSortOrder(event.sortOrder)
		}
	}

	private fun updateSortOrder(sortOrder: SortOrder){
		viewModelScope.launch {
			_state.update {
				it.copy(sortOrder = sortOrder)
			}
		}
	}

	private fun updateSortColumn(sortColumn: ArtistSortColumn) {
		viewModelScope.launch {
			_state.update {
				it.copy(sortColumn = sortColumn)
			}
		}

		artistsJob?.cancel()
		artistsJob = getArtists()
	}

	private fun select(artist: Artist) {
		viewModelScope.launch {
			if (artist in _state.value.selectedArtists){
				_state.update {
					it.copy(
						isSelecting = it.selectedArtists.size > 1,
						selectedArtists = it.selectedArtists - artist
					)
				}
			}else{
				_state.update {
					it.copy(
						isSelecting = true,
						selectedArtists = it.selectedArtists + artist
					)
				}
			}
		}
	}

	private fun delete() {
		viewModelScope.launch {
			_state.update {
				it.copy(isDeleting = true)
			}

			musicRepository.deleteArtists(_state.value.selectedArtists)

			_state.update {
				it.copy(
					isSelecting = false,
					isDeleting = false,
					selectedArtists = emptyList()
				)
			}
		}
	}

	private fun clearSelect() {
		viewModelScope.launch {
			_state.update {
				it.copy(
					isSelecting = false,
					selectedArtists = emptyList()
				)
			}
		}
	}

	private fun addToPlaylist(playList: PlayList) {
		viewModelScope.launch {
			val songs = mutableListOf<Song>()

			_state.value.selectedArtists.forEach { artist ->
				val result = musicRepository.getSongsByArtist(artist.id).first()
				songs.addAll(result)
			}

			musicRepository.addSongsToPlayList(
				playList = playList,
				songs = songs,
			)

			if (_state.value.isSelecting){
				_state.update {
					it.copy(
						isSelecting = false,
						selectedArtists = emptyList()
					)
				}
			}
		}
	}

	private fun addToQueue() {
		viewModelScope.launch {
			_state.value.selectedArtists.forEach { artist ->
				val songs = musicRepository.getSongsByArtist(artist.id).first()
				playerRepository.addToQueue(*songs.toTypedArray())
			}

			if (_state.value.isSelecting){
				_state.update {
					it.copy(
						isSelecting = false,
						selectedArtists = emptyList()
					)
				}
			}
		}
	}

	private fun addPlaylist(name: String) {
		viewModelScope.launch {
			musicRepository.addPlayList(
				PlayList(
					id = 0,
					name = name,
					albumId = 0,
					songCount = 0
				)
			)
		}
	}

	private fun getArtists() = viewModelScope.launch {
		musicRepository.getArtists(
			column = _state.value.sortColumn,
			order = _state.value.sortOrder
		).collect {
			_artists.value = it
		}
	}
}