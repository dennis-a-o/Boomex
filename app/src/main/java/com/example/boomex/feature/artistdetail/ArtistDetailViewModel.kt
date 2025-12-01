package com.example.boomex.feature.artistdetail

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArtistDetailViewModel @Inject constructor(
	private val musicRepository: MusicRepository,
	private val playerRepository: PlayerRepository,
	savedStateHandle: SavedStateHandle
): ViewModel() {
	private val artistId = savedStateHandle.toRoute<Route.ArtistDetail>().id

	private var songsJob: Job? = null

	private val _state = MutableStateFlow(ArtistDetailState())

	init {
		getArtist()
		songsJob?.cancel()
		songsJob = getArtistSongs()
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

	fun onEvent(event: ArtistDetailEvent){
		when(event) {
			is ArtistDetailEvent.AddPlaylist -> addPlaylist(event.name)
			is ArtistDetailEvent.AddToPlaylist -> addToPlaylist(event.playList)
			ArtistDetailEvent.ClearSelection -> clearSelection()
			ArtistDetailEvent.DeleteArtist -> deleteArtist()
			ArtistDetailEvent.DeleteArtistSong -> deleteArtistSong()
			ArtistDetailEvent.PlayArtist -> playArtist()
			is ArtistDetailEvent.PlaySong -> playSong(event.song)
			is ArtistDetailEvent.Select -> select(event.song)
			is ArtistDetailEvent.Share -> share(event.context)
			ArtistDetailEvent.ShuffleArtist -> playArtist()
			is ArtistDetailEvent.SortColumnChange -> onSortColumnChange(event.column)
			is ArtistDetailEvent.SortOrderChange -> onSortOrderChange(event.order)
		}
	}

	private fun getArtist(){
		viewModelScope.launch {
			musicRepository.getArtist(artistId).let { artist ->
				_state.update {
					it.copy(artist = artist)
				}
			}
		}
	}

	private fun getArtistSongs() = viewModelScope.launch {
		musicRepository.getSongsByArtist(
			artistId = artistId,
			column = _state.value.sortColumn,
			order = _state.value.sortOrder
		).collect { songs ->
			_state.update {
				it.copy(songs = songs)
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

	private fun addToPlaylist(playList: PlayList) {
		viewModelScope.launch {
			musicRepository.addSongsToPlayList(
				playList = playList,
				songs = _state.value.selectedSongs,
			)

			_state.update {
				it.copy(
					isSelecting = false,
					selectedSongs = emptyList()
				)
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

	private fun deleteArtist() {
		viewModelScope.launch {
			_state.update {
				it.copy(isDeleting = true)
			}

			val result = musicRepository.deleteSongs(_state.value.songs)

			if (result.isSuccess){
				_state.update {
					it.copy(isDeleted = true)
				}
			}
		}
	}

	private fun deleteArtistSong() {
		viewModelScope.launch {
			_state.update {
				it.copy(isDeleting = true)
			}

			musicRepository.deleteSongs(_state.value.selectedSongs)

			_state.update {
				it.copy(
					isDeleting = false,
					isSelecting = false,
					selectedSongs = emptyList()
				)
			}
		}
	}

	private fun playArtist() {
		viewModelScope.launch {
			playerRepository.setPlayListSongs(
				songs = _state.value.songs,
				startPosition = 0
			)
		}
	}

	private fun playSong(song: Song) {
		viewModelScope.launch {
			playerRepository.playSong(song)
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

		getArtistSongs()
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

			_state.update {
				it.copy(
					isSelecting = false,
					selectedSongs = emptyList()
				)
			}
		}
	}
}