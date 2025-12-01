package com.example.boomex.feature.albumdetail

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
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder
import com.example.boomex.core.domain.repository.MusicRepository
import com.example.boomex.core.domain.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AlbumDetailViewModel @Inject constructor(
	private val musicRepository: MusicRepository,
	private val playerRepository: PlayerRepository,
	savedStateHandle: SavedStateHandle
): ViewModel() {
	private val albumId = savedStateHandle.toRoute<Route.AlbumDetail>().id

	private var songsJob: Job? = null

	private val _state = MutableStateFlow(AlbumDetailState())

	init {
		getAlbum()
		songsJob?.cancel()
		songsJob = getAlbumSongs()
	}

	val playlists = musicRepository.getPlayLists()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = listOf()
		)

	val currentPlayingSong = playerRepository.currentSong()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = null
		)

	val state = _state.asStateFlow()

	fun onEvent(event: AlbumDetailEvent){
		when(event) {
			is AlbumDetailEvent.AddPlaylist -> addPlaylist(event.name)
			is AlbumDetailEvent.AddToPlaylist -> addToPlaylist(event.playList)
			AlbumDetailEvent.ClearSelection -> clearSelection()
			AlbumDetailEvent.DeleteAlbum -> deleteAlbum()
			AlbumDetailEvent.DeleteAlbumSong -> deleteAlbumSong()
			AlbumDetailEvent.PlayAlbum -> playAlbum()
			is AlbumDetailEvent.PlaySong -> playSong(event.song)
			is AlbumDetailEvent.Share -> share(event.context)
			AlbumDetailEvent.ShuffleAlbum -> playAlbum()
			is AlbumDetailEvent.SortColumnChange -> onSortColumnChange(event.column)
			is AlbumDetailEvent.SortOrderChange -> onSortOrderChange(event.order)
			is AlbumDetailEvent.Select -> select(event.song)
		}
	}

	private fun select(song: Song) {
		viewModelScope.launch {
			if (song in _state.value.selectedSongs){
				_state.update {
					it.copy(
						isSelecting = it.selectedSongs.size > 1,
						selectedSongs = it.selectedSongs - song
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

	private fun onSortOrderChange(order: SortOrder) {
		viewModelScope.launch {
			_state.update {
				it.copy(sortOrder = order)
			}
		}
	}

	private fun onSortColumnChange(column: SongSortColumn) {
		viewModelScope.launch {
			_state.update {
				it.copy(sortColumn = column)
			}
		}

		getAlbumSongs()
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

			if (_state.value.isSelecting){
				_state.update {
					it.copy(
						isSelecting = false,
						selectedSongs = emptyList()
					)
				}
			}
		}
	}

	private fun playSong(song: Song) {
		viewModelScope.launch {
			playerRepository.playSong(song)
		}
	}

	private fun playAlbum() {
		viewModelScope.launch {
			playerRepository.setPlayListSongs(
				songs = _state.value.songs,
				startPosition = 0
			)
		}
	}

	private fun deleteAlbumSong() {
		viewModelScope.launch {
			musicRepository.deleteSongs(_state.value.selectedSongs)

			if (_state.value.isSelecting){
				_state.update {
					it.copy(
						isSelecting = false,
						selectedSongs = emptyList()
					)
				}
			}
		}
	}

	private fun deleteAlbum() {
		viewModelScope.launch {
			val result = musicRepository.deleteSongs(_state.value.songs)
			if (result.isSuccess){
				_state.update {
					it.copy(isDeleted = true)
				}
			}
		}
	}

	private fun clearSelection() {
		viewModelScope.launch {
			_state.update {
				it.copy(
					isSelecting = false,
					selectedSongs = emptyList()
				)
			}
		}
	}

	private fun addToPlaylist(playList: PlayList) {
		viewModelScope.launch {
			musicRepository.addSongsToPlayList(
				playList = playList,
				songs = _state.value.selectedSongs,
			)

			if (_state.value.isSelecting){
				_state.update {
					it.copy(
						isSelecting = false,
						selectedSongs = emptyList()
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

	private fun getAlbum(){
		viewModelScope.launch {
			musicRepository.getAlbum(albumId).let { album ->
				_state.update {
					it.copy(album = album)
				}
			}
		}
	}

	private fun getAlbumSongs() = viewModelScope.launch {
		musicRepository.getSongsByAlbum(
			albumId = albumId,
			column = _state.value.sortColumn,
			order = _state.value.sortOrder
		).collect { songs ->
			_state.update {
				it.copy(songs = songs)
			}
		}
	}

}