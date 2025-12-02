package com.example.boomex.feature.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.MusicRepository
import com.example.boomex.core.domain.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistsViewModel @Inject constructor(
	private val musicRepository: MusicRepository,
	private val playerRepository: PlayerRepository
): ViewModel() {
	private val _state = MutableStateFlow(PlaylistsState())

	val state = _state.asStateFlow()

	init {
		getPlaylists()
	}

	fun onEvent(event: PlaylistsEvent){
		when(event) {
			is PlaylistsEvent.AddPlaylist -> addPlaylist(event.name)
			is PlaylistsEvent.AddToPlaylist -> addToPlaylist(event.playlist,event.to)
			is PlaylistsEvent.AddToPlaylistSelected -> addToPlaylist(event.playlist)
			PlaylistsEvent.ClearSelect -> clearSelect()
			is PlaylistsEvent.Delete -> delete(event.playList)
			PlaylistsEvent.DeleteSelected -> deletePlaylists()
			is PlaylistsEvent.Play -> play(event.playList)
			is PlaylistsEvent.PlayNext -> addToQueue(event.playlist)
			PlaylistsEvent.PlayNextSelected -> addToQueue()
			is PlaylistsEvent.RenamePlaylist -> renamePlaylist(event.playList, event.name)
			is PlaylistsEvent.Select ->  select(event.playList)
		}
	}

	private fun getPlaylists(){
		viewModelScope.launch {
			musicRepository.getPlayLists()
				.collect { playLists ->
					_state.update {
						it.copy(
							playlists = playLists
						)
					}
				}
		}
	}

	private fun addPlaylist(name: String){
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

	private fun addToPlaylist(
		playList: PlayList,
		to: PlayList
	) {
		viewModelScope.launch {
			val songs = musicRepository.getSongsByPlayListId(playList.id)
				.first()

			if (songs.isNotEmpty()){
				musicRepository.addSongsToPlayList(
					playList = to,
					songs = songs
				)
			}
		}
	}

	private fun addToPlaylist(to: PlayList) {
		viewModelScope.launch {
			val songs = mutableListOf<Song>()
			_state.value.selectedPlaylists.forEach { playList ->
				val result = musicRepository.getSongsByPlayListId(playList.id)
					.first()

				songs.addAll(result)
			}


			if (songs.isNotEmpty()){
				musicRepository.addSongsToPlayList(
					playList = to,
					songs = songs
				)
			}
		}

		clearSelect()
	}

	private fun clearSelect(){
		viewModelScope.launch {
			_state.update {
				it.copy(
					isSelecting = false,
					selectedPlaylists = emptyList()
				)
			}
		}
	}

	private fun delete(playList: PlayList){
		viewModelScope.launch {
			musicRepository.deletePlayList(playList)
		}
	}

	private fun deletePlaylists(){
		viewModelScope.launch {
			musicRepository.deletePlayLists(
				_state.value.selectedPlaylists.map {
					it.id
				}
			)
		}
		clearSelect()
	}

	private fun play(playList: PlayList){
		viewModelScope.launch {
			val songs = musicRepository.getSongsByPlayListId(playList.id).first()

			if (songs.isNotEmpty()) {
				playerRepository.setPlayListSongs(songs, 0)
			}
		}
	}

	private fun addToQueue(playList: PlayList){
		viewModelScope.launch {
			val songs = musicRepository.getSongsByPlayListId(playList.id).first()

			if (songs.isNotEmpty()) {
				playerRepository.addToQueue(*songs.toTypedArray())
			}
		}
	}

	private fun addToQueue(){
		viewModelScope.launch {
			val songs = mutableListOf<Song>()
			_state.value.selectedPlaylists.forEach { playList ->
				val result = musicRepository.getSongsByPlayListId(playList.id)
					.first()

				songs.addAll(result)
			}

			if (songs.isNotEmpty()) {
				playerRepository.addToQueue(*songs.toTypedArray())
			}
		}

		clearSelect()
	}

	private fun renamePlaylist(
		playList: PlayList,
		name: String
	){
		viewModelScope.launch {
			musicRepository.updatePlayList(
				playList.copy(name = name)
			)
		}
	}

	private fun select(playList: PlayList) {
		viewModelScope.launch {
			if (playList in _state.value.selectedPlaylists){
				_state.update {
					it.copy(
						isSelecting = it.selectedPlaylists.size > 1,
						selectedPlaylists = it.selectedPlaylists - playList
					)
				}
			}else{
				_state.update {
					it.copy(
						isSelecting = true,
						selectedPlaylists = it.selectedPlaylists + playList
					)
				}
			}
		}
	}
}