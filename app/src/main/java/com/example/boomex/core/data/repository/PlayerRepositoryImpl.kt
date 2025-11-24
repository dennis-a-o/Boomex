package com.example.boomex.core.data.repository

import android.graphics.Bitmap
import com.example.boomex.core.domain.model.PlaybackEffects
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.PlayerRepository
import com.example.boomex.core.player.PlayerManager
import com.example.boomex.core.sync.MediaSyncManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PlayerRepositoryImpl @Inject constructor(
	private val playerManager: PlayerManager,
	private val mediaSyncManager: MediaSyncManager
): PlayerRepository {
	private var isStarted = false

	override fun startPlayer() {
		if (!isStarted) {
			playerManager.start()
			mediaSyncManager.startOneTimeSync()
			isStarted = true
		}
		mediaSyncManager.startPeriodicSync()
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

	override fun addToQueue(vararg song: Song) {
		playerManager.addToQueue(*song)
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

	override fun reorder(to: Int, from: Int) {
		playerManager.reorder(to,from)
	}

	override fun removeFromQueue(song: Song) {
		playerManager.removeFromQueue(song)
	}

	override fun playSong(song: Song) {
		playerManager.playSong(song)
	}

	override fun stopPlayer() {
		mediaSyncManager.stopPeriodicSync()
	}

	override suspend fun setPlaybackEffects(playbackEffects: PlaybackEffects) {
		playerManager.setPlaybackEffects(playbackEffects)
	}

	override fun nowPlayingSongs(): Flow<List<Song>> = playerManager.nowPlayingSongs

	override fun currentPosition(): Flow<Long> = playerManager.currentPosition

	override fun currentSong(): Flow<Song?> = playerManager.currentSong

	override fun repeatMode(): Flow<RepeatMode> = playerManager.repeatMode

	override fun isPlaying(): Flow<Boolean> = playerManager.isPlaying

	override fun isShuffle(): Flow<Boolean> = playerManager.shuffle

	override fun currentSongBitmap(): Flow<Bitmap?> = playerManager.currentSongBitmap

	override fun playbackEffects(): Flow<PlaybackEffects> = playerManager.playbackEffects
}