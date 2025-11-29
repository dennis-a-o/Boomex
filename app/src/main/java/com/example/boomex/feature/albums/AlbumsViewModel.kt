package com.example.boomex.feature.albums

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.Album
import com.example.boomex.core.domain.model.AlbumSortColumn
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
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
class AlbumsViewModel @Inject constructor(
	private val musicRepository: MusicRepository,
	private val playerRepository: PlayerRepository,
): ViewModel() {
	private var albumsJob: Job? = null

	private val _state = MutableStateFlow(AlbumsState())
	private val _albums = MutableStateFlow(emptyList<Album>())

	val state = _state.asStateFlow()
	val albums = _albums.asStateFlow()

	val playlists = musicRepository.getPlayLists()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = listOf()
		)

	init {
		albumsJob?.cancel()
		albumsJob = getAlbums()
	}

	fun onEvent(event: AlbumsEvent){
		when(event) {
			AlbumsEvent.AddToPlayQueue -> addToQueue()
			is AlbumsEvent.AddToPlaylist -> addToPlaylist(event.playList)
			AlbumsEvent.ClearSelect -> clearSelection()
			AlbumsEvent.Delete -> delete()
			is AlbumsEvent.Select -> select(event.album)
			is AlbumsEvent.SortColumnChange ->updateSortColumn(event.sortColumn)
			is AlbumsEvent.SortOrderChange -> {
				_state.update {
					it.copy(
						sortOrder = event.sortOrder
					)
				}
			}
			is AlbumsEvent.AddPlaylist -> addNewPlaylist(event.name)
		}
	}


	private fun addToQueue(){
		viewModelScope.launch {
			_state.value.selectedAlbums.forEach { album ->
				val songs = musicRepository.getSongsByAlbum(album.albumId).first()
				playerRepository.addToQueue(*songs.toTypedArray())
			}

			if (_state.value.isSelecting){
				_state.update {
					it.copy(
						isSelecting = false,
						selectedAlbums = emptyList()
					)
				}
			}
		}
	}

	private fun addToPlaylist(
		playList: PlayList
	){
		viewModelScope.launch {
			val songs = mutableListOf<Song>()

			_state.value.selectedAlbums.forEach { album ->
				val result = musicRepository.getSongsByAlbum(album.albumId).first()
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
						selectedAlbums = emptyList()
					)
				}
			}
		}
	}

	private fun clearSelection(){
		viewModelScope.launch {
			_state.update {
				it.copy(
					isSelecting = false,
					selectedAlbums = emptyList()
				)
			}
		}
	}

	private fun select(album: Album){
		viewModelScope.launch {
			if (album in _state.value.selectedAlbums){
				_state.update {
					it.copy(
						isSelecting = it.selectedAlbums.size > 1,
						selectedAlbums =  it.selectedAlbums - album
					)
				}
			}else{
				_state.update {
					it.copy(
						isSelecting = true,
						selectedAlbums =  it.selectedAlbums + album
					)
				}
			}
		}
	}

	private fun addNewPlaylist(
		playListName: String
	) {
		viewModelScope.launch {
			musicRepository.addPlayList(
				playList = PlayList(
					id = 0,
					name = playListName,
					albumId = 0,
					songCount = 0
				)
			)
		}
	}

	private fun getAlbums() = viewModelScope.launch {
		musicRepository.getAlbums(
			column = _state.value.sortColumn,
			order = _state.value.sortOrder
		).collect {
			_albums.value = it
		}
	}

	private fun updateSortColumn(sortColumn: AlbumSortColumn){
		_state.update {
			it.copy(
				sortColumn = sortColumn
			)
		}

		albumsJob?.cancel()
		albumsJob = getAlbums()
	}

	fun delete(){
		viewModelScope.launch {
			if (_state.value.isSelecting){
				_state.update {
					it.copy(
						isSelecting = false,
						selectedAlbums = emptyList()
					)
				}
			}
			musicRepository.deleteAlbums(_state.value.selectedAlbums)
		}
	}
}