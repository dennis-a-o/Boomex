package com.example.boomex.feature.nowplaying

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.MusicRepository
import com.example.boomex.core.domain.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NowPlayingViewModel @Inject constructor(
	private val playerRepository: PlayerRepository,
	private val musicRepository: MusicRepository
): ViewModel() {

	private var currentGetFavoriteStateJob: Job? = null

	val isPlaying = playerRepository.isPlaying()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = false
		)

	val currentSong = playerRepository.currentSong()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = null
		).map { song ->
			song?.let { it ->
				currentGetFavoriteStateJob?.cancel()
				getFavoriteState(it.id)
			}
			song
		}

	val currentPosition = playerRepository.currentPosition()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = 0
		)

	val isShuffle = playerRepository.isShuffle()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = false
		)

	val repeatMode =  playerRepository.repeatMode()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = RepeatMode.ALL
		)

	val currentSongBitmap =  playerRepository.currentSongBitmap()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = null
		)

	val isFavorite = mutableStateOf(false)

	fun onEvent(event: NowPlayingEvent){
		when(event) {
			is NowPlayingEvent.FavoriteChange -> favoriteChange(event.song)
			NowPlayingEvent.Next -> playNext()
			NowPlayingEvent.PlayPause -> playPause()
			NowPlayingEvent.Previous -> playPrevious()
			NowPlayingEvent.RepeatModeChange -> repeatModeChange()
			is NowPlayingEvent.Seek -> seekTo(event.position)
			NowPlayingEvent.Shuffle -> shuffle()
		}
	}

	private fun getFavoriteState(songId: Long){
		currentGetFavoriteStateJob = viewModelScope.launch {
			musicRepository.isSongFavorite(songId)
				.collect {
					isFavorite.value = it
				}
		}
	}

	private fun playPause(){
		viewModelScope.launch {
			playerRepository.playPause()
		}
	}

	private fun playNext(){
		viewModelScope.launch {
			playerRepository.next()
		}
	}

	private fun playPrevious(){
		viewModelScope.launch {
			playerRepository.previous()
		}
	}

	private fun seekTo(position: Long){
		viewModelScope.launch {
			playerRepository.seekTo(position)
		}
	}

	private fun shuffle(){
		viewModelScope.launch {
			playerRepository.shuffle()
		}
	}

	private fun repeatModeChange(){
		viewModelScope.launch {
			playerRepository.repeat()
		}
	}

	private fun favoriteChange(song: Song){
		viewModelScope.launch {
			musicRepository.toggleFavorite(song)
		}
	}
}