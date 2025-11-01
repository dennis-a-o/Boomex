package com.example.boomex.core.data.repository

import android.graphics.Bitmap
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.PlayerRepository
import com.example.boomex.core.player.PlayerManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PlayerRepositoryImpl @Inject constructor(
	private val playerManager: PlayerManager
): PlayerRepository {
	override fun startPlayer() {
		playerManager.playPause()
	}

	override fun playPause() {
		playerManager.playPause()
	}

	override fun next() {
		playerManager.nextSong()
	}

	override fun previous() {
		playerManager.previousSong()
	}

	override fun shuffle() {
		playerManager.shuffle()
	}

	override fun repeat() {
		playerManager.repeat()
	}

	override fun seekTo(position: Long) {
		playerManager.seekTo(position)
	}

	override fun addToQueue(song: Song) {
		playerManager.addToQueue(song)
	}

	override fun setPlayListSongs(
		songs: List<Song>,
		startPosition: Int
	) {
		playerManager.setNowPlayingSongs(songs, startPosition)
	}

	override fun clearPlayListQueue() {
		playerManager.clearPlayListQueue()
	}

	override fun stopPlayer() {
		playerManager.finish()
	}

	override fun nowPlayingSongs(): Flow<List<Song>> = playerManager.nowPlayingSongs

	override fun currentPosition(): Flow<Long> = playerManager.currentPosition

	override fun currentSong(): Flow<Song?> = playerManager.currentSong

	override fun repeatMode(): Flow<RepeatMode> = playerManager.repeatMode

	override fun isPlaying(): Flow<Boolean> = playerManager.isPlaying

	override fun isShuffle(): Flow<Boolean> = playerManager.shuffle

	override fun currentSongBitMap(): Flow<Bitmap?> = playerManager.currentSongBitmap
}