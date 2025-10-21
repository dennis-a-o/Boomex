package com.example.boomex.core.player

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.boomex.core.domain.model.Song
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.URI
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerManager @Inject constructor(
	@ApplicationContext private val context: Context
) {
	private lateinit var controllerFuture: ListenableFuture<MediaController>
	private lateinit var controller: MediaController

	private val queueSongs = mutableListOf<Song>()

	private val _playListQueue = MutableStateFlow(listOf<Song>())
	private val _currentPosition = MutableStateFlow(0L)
	private val _currentSong = MutableStateFlow<Song?>(null)
	private val _isPlaying = MutableStateFlow(false)
	private val _repeatAll = MutableStateFlow(false)
	private val _repeatCurrent = MutableStateFlow(false)
	private val _shuffle = MutableStateFlow(false)
	private val _artData = MutableStateFlow<ByteArray?>(null)

	val playListQueue = _playListQueue.asStateFlow()
	val currentPosition = _currentPosition.asStateFlow()
	val currentSong = _currentSong.asStateFlow()
	val isPlaying = _isPlaying.asStateFlow()
	val artData = _artData.asStateFlow()

	@OptIn(UnstableApi::class)
	fun start(){
		val sessionToken = SessionToken(context, ComponentName(context, PlayerService::class.java))
		controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
		controllerFuture.addListener(
			{
				if (controllerFuture.isDone) {
					controller = controllerFuture.get()
					initController()
				}
			},
			 MoreExecutors.directExecutor()
		)
	}

	private fun initController(){
		controller.addListener(object : Player.Listener{
			override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
				val artData = mediaMetadata.artworkData
				artData?.let {
					_artData.value = artData
				}
			}

			override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
				super.onMediaItemTransition(mediaItem, reason)
				when(reason){
					Player.MEDIA_ITEM_TRANSITION_REASON_SEEK -> {
						Log.d("PlayerManager","onMediaItemTransition MEDIA_ITEM_TRANSITION_REASON_SEEK")
					}
					Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT -> {
						Log.d("PlayerManager","onMediaItemTransition MEDIA_ITEM_TRANSITION_REASON_REPEAT")
					}
				}
			}


			override fun onPositionDiscontinuity(
				oldPosition: Player.PositionInfo,
				newPosition: Player.PositionInfo,
				reason: Int
			) {
				super.onPositionDiscontinuity(oldPosition, newPosition, reason)
				_currentPosition.value = controller.currentPosition
			}

			override fun onIsPlayingChanged(isPlaying: Boolean) {
				super.onIsPlayingChanged(isPlaying)
				_isPlaying.value = isPlaying
			}

			override fun onPlaybackStateChanged(playbackState: Int) {
				super.onPlaybackStateChanged(playbackState)
				when(playbackState){
					Player.STATE_BUFFERING -> {}

					Player.STATE_ENDED -> {
						// change nextSong
					}

					Player.STATE_IDLE -> {}

					Player.STATE_READY -> {
						_isPlaying.value = controller.playWhenReady
					}
				}
			}

		})

		val handler = Handler(Looper.getMainLooper())
		handler.post (object : Runnable {
			override fun run() {
				_currentPosition.value = controller.currentPosition
				handler.postDelayed(this,1_000)
			}
		})
	}

	fun pause(){
		controller.pause()
		_isPlaying.value = false
	}

	fun play(){
		//if(currentSong.value != null) {
			controller.play()
			_isPlaying.value = true
		//}
	}

	fun playPause(){
		if (controller.isPlaying){
			pause()
		}else{
			play()
		}
	}

	fun seekTo(position: Long){
		controller.seekTo(position)
	}

	fun setPlayListQueue(songs:List<Song>, startPosition: Int = 0){

	}

	fun setSongs(songs: List<Song>){

	}

	fun updatePlayList(){

	}

	fun test(uris: List<Uri>){
		val mis = uris.map {
			MediaItem.fromUri(it)
		}

		controller.setMediaItems(mis)
		controller.repeatMode = Player.REPEAT_MODE_OFF
		controller.prepare()
		controller.play()
	}

	fun nextSong(){
		controller.seekTo(100_000L)
		/*if(_repeatCurrent.value){
			currentSong.value?.let { prepare(it) }
		}else {
			if (queueSongs.isNotEmpty()){
			    val song = queueSongs.first()
				_currentSong.value = song
				queueSongs.remove(song)
				prepare(song)
				play()
		    }else {
				if (_playListQueue.value.isNotEmpty()) {

				}
			}
		}*/
	}

	fun previousSong(){
		controller.seekToPrevious()
	}

	fun addToPlayQueue(song: Song,front: Boolean = true){

	}

	fun addToPlayQueue(songs: List<Song>){

	}

	fun prepare(song: Song){
		val mediaItem = MediaItem.Builder()
			.setUri(song.data)
			.setMediaId(song.id.toString())
			.setMediaMetadata(
				MediaMetadata.Builder()
					.setTitle(song.title)
					.setArtist(song.artist)
					.setAlbumTitle(song.album)
					.setArtworkUri(null)
					.build()
			)
			.build()
		controller.setMediaItem(mediaItem)
		controller.prepare()
	}

	fun finish(){
		controllerFuture?.let {
			MediaController.releaseFuture(it)
		}
	}
}