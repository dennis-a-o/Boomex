package com.example.boomex.feature.nowplaying

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.PlaybackEffects
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.MusicRepository
import com.example.boomex.core.domain.repository.PlayerRepository
import com.example.boomex.feature.nowplaying.models.SleepTimerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NowPlayingViewModel @Inject constructor(
	private val playerRepository: PlayerRepository,
	private val musicRepository: MusicRepository
): ViewModel() {

	private var currentGetFavoriteStateJob: Job? = null
	private var sleepTimerJob: Job? = null

	private val _sleepTimerState = MutableStateFlow(SleepTimerState())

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

	val playbackEffects = playerRepository.playbackEffects()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = PlaybackEffects()
		)

	val playlists = musicRepository.getPlayLists()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = listOf()
		)

	val isFavorite = mutableStateOf(false)

	val sleepTimerState = _sleepTimerState.asStateFlow()

	fun onEvent(event: NowPlayingEvent){
		when(event) {
			is NowPlayingEvent.FavoriteChange -> favoriteChange(event.song)
			NowPlayingEvent.Next -> playNext()
			NowPlayingEvent.PlayPause -> playPause()
			NowPlayingEvent.Previous -> playPrevious()
			NowPlayingEvent.RepeatModeChange -> repeatModeChange()
			is NowPlayingEvent.Seek -> seekTo(event.position)
			NowPlayingEvent.Shuffle -> shuffle()
			is NowPlayingEvent.AddNewPlaylist -> {
				addNewPlaylist(event.name)
			}
			is NowPlayingEvent.AddToPlaylist -> {
				addToPlaylist(event.song,event.playList)
			}

			is NowPlayingEvent.SleepTimerDurationChange -> {
				_sleepTimerState.update {
					it.copy(duration = event.duration)
				}
			}
			NowPlayingEvent.StartSleepTimer -> {
				startSleepTimer()
				startSleepTimerCountDown()
			}
			NowPlayingEvent.StopSleepTimer -> stopSleepTimer()
			is NowPlayingEvent.PitchChange -> {
				applyPlaybackEffect(playbackEffects.value.copy(pitch = event.pitch))
			}
			NowPlayingEvent.PlaybackEffectsReset -> {
				applyPlaybackEffect(PlaybackEffects(1f,1f))
			}
			is NowPlayingEvent.SpeedChange -> {
				applyPlaybackEffect(playbackEffects.value.copy(speed = event.speed))
			}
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

	private fun addToPlaylist(
		song: Song,
		playList: PlayList
	) {
		viewModelScope.launch {
			musicRepository.addSongsToPlayList(
				playList = playList,
				songs = listOf(song),
			)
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

	private fun startSleepTimer(){
		sleepTimerJob?.cancel()

		_sleepTimerState.update {
			it.copy(isActive = true)
		}

		sleepTimerJob = viewModelScope.launch {
			try {
				delay(_sleepTimerState.value.duration)
				playerRepository.playPause()
				_sleepTimerState.update {
					it.copy(isActive = false)
				}
			}catch (e: Exception){
				_sleepTimerState.update {
					it.copy(isActive = false)
				}
			}
		}
	}

	private fun startSleepTimerCountDown(){
		viewModelScope.launch {
			var remaining = _sleepTimerState.value.duration
			while (remaining > 0 && sleepTimerJob?.isActive == true){
				delay(1000)
				remaining -= 1000
				_sleepTimerState.update {
					it.copy(remaining = remaining)
				}
			}
		}
	}

	private fun stopSleepTimer(){
		sleepTimerJob?.cancel()
		_sleepTimerState.update {
			it.copy(isActive = false)
		}
	}

	private fun applyPlaybackEffect(playbackEffects: PlaybackEffects){
		viewModelScope.launch {
			playerRepository.setPlaybackEffects(playbackEffects)
		}
	}
}