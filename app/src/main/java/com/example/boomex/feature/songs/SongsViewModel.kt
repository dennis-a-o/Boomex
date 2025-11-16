package com.example.boomex.feature.songs

import android.app.RecoverableSecurityException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.MusicRepository
import com.example.boomex.core.domain.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SongsViewModel @Inject constructor(
	private val musicRepository: MusicRepository,
	private val playerRepository: PlayerRepository
): ViewModel() {
	private val _songsState = MutableStateFlow(SongsState())
	private val _songs = MutableStateFlow(emptyList<Song>())

	val songsState = _songsState.asStateFlow()
	val songs = _songs.asStateFlow()
	val playlists = musicRepository.getPlayLists()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = listOf()
		)

	init {
		getSongs()
	}

	fun onEvent(event: SongsEvent){
		when(event) {
			is SongsEvent.AddToPlaylist -> {
				addToPlaylist(
					songs = listOf(event.song),
					playList = event.playList
				)
			}
			SongsEvent.ClearSelect -> {
				_songsState.update {
					it.copy(
						isSelecting = false,
						selectedSongs = emptyList()
					)
				}
			}
			is SongsEvent.Delete -> {
				delete(listOf(event.song))
			}
			is SongsEvent.PlayNext -> {
				playNext(event.song)
			}
			is SongsEvent.PlayNow -> {
				if(_songsState.value.isSelecting){
					select(event.song)
				}else {
					play(event.song)
				}
			}
			is SongsEvent.Select -> {
				select(event.song)
			}
			is SongsEvent.SelectedEvent.AddToPlaylist -> {
				addToPlaylist(
					songs = _songsState.value.selectedSongs,
					playList = event.playList
				)
			}
			SongsEvent.SelectedEvent.Delete -> {
				delete(_songsState.value.selectedSongs)
			}
			SongsEvent.SelectedEvent.PlayNext -> {
				playNext(*(_songsState.value.selectedSongs.toTypedArray()))
				_songsState.update {
					it.copy(
						isSelecting = false,
						selectedSongs = emptyList()
					)
				}
			}
			is SongsEvent.SelectedEvent.Share -> {
				share(
					context = event.context,
					songs =	_songsState.value.selectedSongs
				)
			}
			is SongsEvent.Share -> {
				share(
					context = event.context,
					songs =	listOf(event.song)
				)
			}
			is SongsEvent.SortColumnChanged -> {
				_songsState.update {
					it.copy(
						sortColumn = event.sortColumn
					)
				}
				getSongs()
			}
			is SongsEvent.SortOrderChanged -> {
				_songsState.update {
					it.copy(
						sortOrder = event.sortOrder
					)
				}
			}

			is SongsEvent.AddNewPlaylist -> {
				addNewPlaylist(event.playlistName)
			}

			SongsEvent.ClearIntentRequest -> {
				_songsState.update {
					it.copy(
						intentRequest = null
					)
				}
			}
		}
	}

	private fun play(song: Song){
		viewModelScope.launch {
			playerRepository.setPlayListSongs(
				songs = _songs.value,
				startPosition = _songs.value.indexOf(song)
			)
		}
	}

	private fun select(song: Song){
		viewModelScope.launch {
			if (song in _songsState.value.selectedSongs){
				_songsState.update {
					it.copy(
						isSelecting = if (it.selectedSongs.size == 1){ false }else{ true },
						selectedSongs = (it.selectedSongs - song)
					)
				}
			}else{
				_songsState.update {
					it.copy(
						isSelecting = true,
						selectedSongs = (it.selectedSongs + song)
					)
				}
			}
		}
	}

	private fun playNext(vararg song: Song){
		viewModelScope.launch {
			playerRepository.addToQueue(*song)
		}
	}

	private fun addToPlaylist(
		songs: List<Song>,
		playList: PlayList
	){
		viewModelScope.launch {
			musicRepository.addSongsToPlayList(
				playList = playList,
				songs = songs,
			)

			if (_songsState.value.isSelecting){
				_songsState.update {
					it.copy(
						isSelecting = false,
						selectedSongs = emptyList()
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

	private fun getSongs(){
		viewModelScope.launch {
			musicRepository.getSongs(
				column = _songsState.value.sortColumn,
				order = _songsState.value.sortOrder
			)
			.collect {
				_songs.value = it
			}
		}
	}

	private fun share(
		context: Context,
		songs: List<Song>
	){
		viewModelScope.launch {
			try {
				val songUris = arrayListOf<Uri>()

				songs.forEach{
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

			if (_songsState.value.isSelecting){
				_songsState.update {
					it.copy(
						isSelecting = false,
						selectedSongs = emptyList()
					)
				}
			}
		}
	}

	private fun delete(songs: List<Song>){
		viewModelScope.launch {
			try {
				musicRepository.deleteSongs(songs)
			}catch(e: SecurityException){
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
					if (e is RecoverableSecurityException) {

						val intentSender = e.userAction.actionIntent.intentSender
						val request = IntentSenderRequest.Builder(intentSender).build()

						_songsState.update {
							it.copy(intentRequest =  request)
						}
					}
				}
			}catch (_: Exception){

			}
			if (_songsState.value.isSelecting){
				_songsState.update {
					it.copy(
						isSelecting = false,
						selectedSongs = emptyList()
					)
				}
			}
		}
	}
}