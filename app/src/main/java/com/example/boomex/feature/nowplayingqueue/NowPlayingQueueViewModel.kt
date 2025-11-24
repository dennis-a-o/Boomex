package com.example.boomex.feature.nowplayingqueue

import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NowPlayingQueueViewModel @Inject constructor(
	private val playerRepository: PlayerRepository
): ViewModel() {
	val totalDuration = mutableLongStateOf(0L)

	val currentSong = playerRepository.currentSong()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = null
		)

	val nowPlayingSongs = playerRepository.nowPlayingSongs()
		.stateIn(
			scope = viewModelScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = emptyList()
		).onEach {
			sumDuration(it)
			it
		}

	fun onEvent(event: NowPlayingQueueEvent){
		when(event) {
			NowPlayingQueueEvent.ClearQueue -> clearQueue()
			is NowPlayingQueueEvent.RemoveFromQueue -> removeFromQueue(event.song)
			is NowPlayingQueueEvent.Reorder -> reorder(event.to,event.from)
			is NowPlayingQueueEvent.Play -> play(event.song)
		}
	}

	private fun clearQueue(){
		viewModelScope.launch {
			playerRepository.clearPlayListQueue()
		}
	}

	private fun removeFromQueue(song: Song){
		viewModelScope.launch {
			playerRepository.removeFromQueue(song)
		}
	}

	private fun reorder(to: Int, from: Int){
		viewModelScope.launch {
			playerRepository.reorder(to, from)
		}
	}

	private fun play(song: Song){
		viewModelScope.launch {
			playerRepository.playSong(song)
		}
	}

	private fun sumDuration(songs: List<Song>){
		viewModelScope.launch {
			totalDuration.value = songs.sumOf { it.duration }
		}
	}
}