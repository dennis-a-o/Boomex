package com.example.boomex.core.domain.repository

import android.graphics.Bitmap
import com.example.boomex.core.domain.model.PlaybackEffects
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.core.domain.model.Song
import kotlinx.coroutines.flow.Flow

interface PlayerRepository {
	fun startPlayer()
	fun playPause()
	fun next()
	fun previous()
	fun shuffle()
	fun repeat()
	fun seekTo(position: Long)
	fun addToQueue(vararg song: Song)
	fun setPlayListSongs(songs:List<Song>,startPosition: Int)
	fun clearPlayListQueue()
	fun reorder(to: Int, from: Int)
	fun removeFromQueue(song: Song)
	fun playSong(song: Song)
	fun stopPlayer()
	suspend fun setPlaybackEffects(playbackEffects: PlaybackEffects)
	fun nowPlayingSongs(): Flow<List<Song>>
	fun currentPosition(): Flow<Long>
	fun currentSong(): Flow<Song?>
	fun repeatMode(): Flow<RepeatMode>
	fun isPlaying(): Flow<Boolean>
	fun isShuffle(): Flow<Boolean>
	fun currentSongBitmap(): Flow<Bitmap?>
	fun playbackEffects(): Flow<PlaybackEffects>
}