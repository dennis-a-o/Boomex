package com.example.boomex.core.player

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.boomex.core.data.database.dao.SongDao
import com.example.boomex.core.data.datastore.PlayerPreferencesDataSource
import com.example.boomex.core.data.mappers.toSong
import com.example.boomex.core.domain.model.PlaybackState
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.repository.MusicRepository
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class PlayerManager @Inject constructor(
	@ApplicationContext private val context: Context,
	private val playerPreferences: PlayerPreferencesDataSource,
	private val songDao: SongDao
) {
	private lateinit var controllerFuture: ListenableFuture<MediaController>
	private lateinit var controller: MediaController

	private val job = SupervisorJob()
	private val playerManagerScope = CoroutineScope(Dispatchers.IO + job)

	private var previousPlayerState = Player.STATE_IDLE
	private var isPlayerStateEndedHandled = false

	private val _nowPlayingSongs = MutableStateFlow(mutableListOf<Song>())
	private val _currentPosition = MutableStateFlow(0L)
	private val _currentSong = MutableStateFlow<Song?>(null)
	private val _isPlaying = MutableStateFlow(false)
	private val _repeatMode = MutableStateFlow(RepeatMode.OFF)
	private val _shuffle = MutableStateFlow(false)
	private val _currentSongBitmap = MutableStateFlow<Bitmap?>(null)

	val nowPlayingSongs = _nowPlayingSongs.asStateFlow()
	val currentPosition = _currentPosition.asStateFlow()
	val currentSong = _currentSong.asStateFlow()
	val repeatMode = _repeatMode.asStateFlow()
	val isPlaying = _isPlaying.asStateFlow()
	val shuffle = _shuffle.asStateFlow()
	val currentSongBitmap= _currentSongBitmap.asStateFlow()

	@OptIn(UnstableApi::class)
	fun start(){
		val sessionToken = SessionToken(context, ComponentName(context, PlayerService::class.java))
		controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
		controllerFuture.addListener(
			{
				if (controllerFuture.isDone) {
					controller = controllerFuture.get()
					initController()
					restorePlaybackState()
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
				_currentSongBitmap.value = BitmapFactory.decodeByteArray(
						it,
						0,
						it.size
					)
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
						if(!isPlayerStateEndedHandled) {
							Log.d(
								"PlayerManager",
								"ON_PLAYBACK_STATE_CHANGED_ENDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDDD"
							)
							isPlayerStateEndedHandled = true
						}
					}

					Player.STATE_IDLE -> {}

					Player.STATE_READY -> {
						previousPlayerState = playbackState
						_isPlaying.value = controller.playWhenReady
					}
				}

				previousPlayerState = playbackState

				if (playbackState == Player.STATE_READY){
					isPlayerStateEndedHandled = false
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

	private fun restorePlaybackState(){
		playerManagerScope.launch {
			val playbackState = playerPreferences.getPlaybackState()

			_repeatMode.value = playbackState.repeat
			_shuffle.value = playbackState.shuffle
			_currentSong.value = songDao.getSong(playbackState.songId)?.toSong()

			_currentSong.value?.let {
				prepare(it)
				controller.seekTo(playbackState.position)
			}

			_nowPlayingSongs.value = songDao
				.getAllSongsInIds(playbackState.nowPlayingSongIds)
				.map { it.toSong() }
				.toMutableList()
		}
	}

	fun pause(){
		controller.pause()
		_isPlaying.value = false
	}

	fun play(){
		if(currentSong.value != null) {
			controller.play()
			_isPlaying.value = true
		}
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

	fun setNowPlayingSongs(
		songs: List<Song>,
		startPosition: Int = -1
	){
		if (startPosition >= 0){
			_currentSong.value = songs[startPosition]
			_currentSong.value?.let {
				prepare(it)
				play()
			}
		}
		_nowPlayingSongs.value = if (_shuffle.value){
			songs.shuffled().toMutableList()
		} else {
			songs.toMutableList()
		}
	}

	fun test(uris: List<Uri>){
		val mis = uris.map {
			MediaItem.fromUri(it)
		}

		controller.setMediaItems(mis)
		controller.repeatMode = Player.REPEAT_MODE_OFF
		controller.prepare()
	}

	fun repeat(){
		val newRepeatMode = when(_repeatMode.value) {
			RepeatMode.OFF -> RepeatMode.ONE
			RepeatMode.ONE -> RepeatMode.ALL
			RepeatMode.ALL -> RepeatMode.OFF
		}
		_repeatMode.value = newRepeatMode
	}

	fun shuffle(){
		if(_shuffle.value){
			_shuffle.value = false
			_nowPlayingSongs.value.sortBy { it.title }
		}else{
			_shuffle.value = true
			_nowPlayingSongs.value = _nowPlayingSongs.value.shuffled().toMutableList()
		}
	}

	fun nextSong(){
		when(_repeatMode.value) {
			RepeatMode.OFF -> {
				val nextSongIndex = (_nowPlayingSongs.value.indexOf(_currentSong.value) + 1)
				if (nextSongIndex < _nowPlayingSongs.value.size) {
					_currentSong.value = _nowPlayingSongs.value[nextSongIndex]
					_currentSong.value?.let {
						prepare(it)
						play()
					}
				}
			}
			RepeatMode.ONE -> {
				_currentSong.value?.let {
					prepare(it)
					play()
				}
			}
			RepeatMode.ALL -> {
				val nextSongIndex = (_nowPlayingSongs.value.indexOf(_currentSong.value) + 1) % _nowPlayingSongs.value.size
				_currentSong.value = _nowPlayingSongs.value.get(nextSongIndex)
				_currentSong.value?.let {
					prepare(it)
					play()
				}
			}
		}
	}

	fun previousSong(){
		val previousSongIndex = (_nowPlayingSongs.value.indexOf(_currentSong.value) + 1) % _nowPlayingSongs.value.size
		_currentSong.value = _nowPlayingSongs.value[previousSongIndex]
		_currentSong.value?.let {
			prepare(it)
			play()
		}
	}

	fun addToQueue(song: Song){
		val currentSongIndex = _nowPlayingSongs.value.indexOf(_currentSong.value)
		val addIndex = (currentSongIndex + 1) % _nowPlayingSongs.value.size

		_nowPlayingSongs.value.add(
			addIndex,
			song
		)
	}

	fun prepare(song: Song){
		val mediaItem = MediaItem.Builder()
			.setUri(song.uri)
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

	fun clearPlayListQueue(){
		_nowPlayingSongs.value = mutableListOf<Song>()
	}

	fun finish(){
		controllerFuture?.let {
			MediaController.releaseFuture(it)
		}

		playerManagerScope.launch {
			playerPreferences.savePlaybackState(
				PlaybackState(
					songId = _currentSong.value?.id ?: -1L,
					position = _currentPosition.value,
					shuffle = _shuffle.value,
					repeat = _repeatMode.value,
					nowPlayingSongIds = _nowPlayingSongs.value.map { it.id }
				)
			)
		}

		job.cancel()
	}
}