package com.example.boomex.feature.playlistdetail

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.boomex.app.navigation.Route
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.MusicRepository
import com.example.boomex.core.domain.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistDetailViewModel @Inject constructor(
	private val musicRepository: MusicRepository,
	private val playerRepository: PlayerRepository,
	savedStateHandle: SavedStateHandle
): ViewModel() {
	private val playlistId = savedStateHandle.toRoute< Route.PlaylistDetail>().id

	private val _state = MutableStateFlow(PlaylistDetailState())

	val state = _state.asStateFlow()

	init {
		getPlaylist()
		getPlaylistSongs()
		getPlaylists()
		getCurrentPlayingSong()
	}

	fun onEvent(event: PlaylistDetailEvent){
		when(event) {
			is PlaylistDetailEvent.AddPlaylist -> addPlaylist(event.name)
			is PlaylistDetailEvent.AddToPlaylistSelected -> addToPlaylist(event.playList)
			PlaylistDetailEvent.ClearSelected -> clearSelected()
			PlaylistDetailEvent.Delete -> delete()
			PlaylistDetailEvent.Play -> play()
			is PlaylistDetailEvent.PlaySong -> playSong(event.song)
			PlaylistDetailEvent.RemoveSelected -> removeSelected()
			is PlaylistDetailEvent.RenamePlaylist -> rename(event.name)
			is PlaylistDetailEvent.ShareSelected -> share(event.context)
			PlaylistDetailEvent.Shuffle -> play()
			is PlaylistDetailEvent.Select -> select(event.song)
		}
	}

	private fun getPlaylist(){
		viewModelScope.launch {
			musicRepository.getPlayList(playlistId).collect { playlist ->
				_state.update {
					it.copy(playlist = playlist)
				}
			}
		}
	}

	private fun getPlaylistSongs(){
		viewModelScope.launch {
			musicRepository.getSongsByPlayListId(playlistId)
				.collect { songs ->
					_state.update {
						it.copy(songs = songs)
					}
				}
		}
	}

	private fun getPlaylists(){
		viewModelScope.launch {
			musicRepository.getPlayLists().collect { playlists ->
				_state.update {
					it.copy(playlists = playlists)
				}
			}
		}
	}

	private fun getCurrentPlayingSong(){
		viewModelScope.launch {
			playerRepository.currentSong()
				.collect { song ->
					_state.update {
						it.copy(currentPlayingSong = song)
					}
				}
		}
	}

	private fun addPlaylist(name: String){
		viewModelScope.launch {
			musicRepository.addPlayList(
				PlayList(name = name)
			)
		}
	}

	private fun addToPlaylist(playList: PlayList){
		viewModelScope.launch {
			musicRepository.addSongsToPlayList(
				playList = playList,
				songs = _state.value.selectedSongs
			)
		}
		clearSelected()
	}

	private fun clearSelected(){
		viewModelScope.launch {
			_state.update {
				it.copy(
					isSelecting = false,
					selectedSongs = emptyList()
				)
			}
		}
	}

	private fun delete(){
		viewModelScope.launch {
			_state.value.playlist?.let {
				musicRepository.deletePlayList(it)

				_state.update { state ->
					state.copy(
						isDeleted = true
					)
				}
			}
		}
	}

	private fun play(){
		viewModelScope.launch {
			playerRepository.setPlayListSongs(
				songs = _state.value.songs,
				0
			)
		}
	}

	private fun playSong(song: Song){
		viewModelScope.launch {
			playerRepository.playSong(song)
		}
	}

	private fun removeSelected(){
		viewModelScope.launch {
			musicRepository.deletePlaylistSongs(
				playlistId = playlistId,
				songs = _state.value.selectedSongs
			)
		}
		clearSelected()
	}

	private fun rename(name: String){
		viewModelScope.launch {
			_state.value.playlist?.let {
				musicRepository.updatePlayList(
					it.copy(name = name)
				)
			}
		}
	}

	private fun share(context: Context) {
		viewModelScope.launch {
			try {
				val songUris = arrayListOf<Uri>()

				_state.value.selectedSongs.forEach {
					val uri = ContentUris.withAppendedId(
						MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
						it.id
					)
					songUris.add(uri)
				}

				val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
					type =  "audio/*"
					putParcelableArrayListExtra(Intent.EXTRA_STREAM, songUris)
					flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
					addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
				}

				context.startActivity(Intent.createChooser(intent, "Share songs"))
			}catch (e: Exception){ }
		}

		clearSelected()
	}

	private fun select(song: Song){
		viewModelScope.launch {
			if (song in _state.value.selectedSongs){
				_state.update {
					it.copy(
						isSelecting = it.selectedSongs.size > 1,
						selectedSongs = it.selectedSongs  - song
					)
				}
			}else{
				_state.update {
					it.copy(
						isSelecting = true,
						selectedSongs = it.selectedSongs + song
					)
				}
			}
		}
	}
}