package com.example.boomex.core.player

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.boomex.core.data.database.dao.SongDao
import com.example.boomex.core.data.datastore.EqualizerPreferenceDataSource
import com.example.boomex.core.data.datastore.PlayerPreferencesDataSource
import com.example.boomex.core.data.mappers.toSong
import com.example.boomex.core.domain.model.PlaybackEffects
import com.example.boomex.core.domain.model.PlaybackState
import com.example.boomex.core.domain.model.RepeatMode
import com.example.boomex.core.domain.model.Song
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerManager @Inject constructor(
	private val context: Context,
	private val playerPreferences: PlayerPreferencesDataSource,
	private val equalizerPreferences: EqualizerPreferenceDataSource,
	private val songDao: SongDao
) {
	private lateinit var controllerFuture: ListenableFuture<MediaController>
	private lateinit var controller: MediaController

	private var audioSessionId = 0

	private var equalizer: Equalizer? = null
	private var bassBoost: BassBoost? = null
	private var virtualizer: Virtualizer? = null
	private var loudnessEnhancer: LoudnessEnhancer? = null

	private val job = SupervisorJob()
	private val playerManagerScope = CoroutineScope(Dispatchers.IO + job)

	private var previousPlayerState = Player.STATE_IDLE
	private var isPlayerStateEndedHandled = false

	private val _nowPlayingSongs = MutableStateFlow(listOf<Song>())
	private val _currentPosition = MutableStateFlow(0L)
	private val _currentSong = MutableStateFlow<Song?>(null)
	private val _isPlaying = MutableStateFlow(false)
	private val _repeatMode = MutableStateFlow(RepeatMode.ALL)
	private val _shuffle = MutableStateFlow(false)
	private val _currentSongBitmap = MutableStateFlow<Bitmap?>(null)
	private val _playbackEffects = MutableStateFlow(PlaybackEffects())

	val nowPlayingSongs = _nowPlayingSongs.asStateFlow()
	val currentPosition = _currentPosition.asStateFlow()
	val currentSong = _currentSong.asStateFlow()
	val repeatMode = _repeatMode.asStateFlow()
	val isPlaying = _isPlaying.asStateFlow()
	val shuffle = _shuffle.asStateFlow()
	val currentSongBitmap  = _currentSongBitmap.asStateFlow()
	val playbackEffects = _playbackEffects.asStateFlow()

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
					initEqualizer()
					observePlaybackParameters()
				}
			},
			 MoreExecutors.directExecutor()
		)
	}

	@OptIn(UnstableApi::class)
	private fun initController(){
		controller.addListener(object : Player.Listener{
			override fun onPlayerError(error: PlaybackException) {
				super.onPlayerError(error)
				nextSong()
			}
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
							nextSong()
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
				handler.postDelayed(this, 1_000)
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
				withContext(Dispatchers.Main) {
					prepare(it)
					controller.seekTo(0,playbackState.position)
				}
			}

			val iDsChunks = playbackState.nowPlayingSongIds.chunked(900)

			iDsChunks.forEach { chunksIds ->
				val songs = songDao.getAllSongsInIds(chunksIds).map { it.toSong() }.apply {
					if (_shuffle.value){
						this.shuffled()
					}
				}

				_nowPlayingSongs.value +=  songs
			}
		}
	}

	private fun initEqualizer(){
		equalizer = Equalizer(0, audioSessionId)
		bassBoost = BassBoost(0, audioSessionId)
		virtualizer = Virtualizer(0, audioSessionId)
		loudnessEnhancer =  LoudnessEnhancer(audioSessionId)

		restoreEqualizerSettingAndObserve()
	}

	private fun restoreEqualizerSettingAndObserve(){
		playerManagerScope.launch {
			equalizerPreferences.getEqualizerConfig().collect { equalizerConfig ->
				withContext(Dispatchers.Main){
					equalizer?.setEnabled(equalizerConfig.enabled)
					bassBoost?.setEnabled(equalizerConfig.enabled)
					virtualizer?.setEnabled(equalizerConfig.enabled)
					loudnessEnhancer?.setEnabled(equalizerConfig.enabled)

					bassBoost?.setStrength(equalizerConfig.bassStrength)
					virtualizer?.setStrength(equalizerConfig.virtualizerStrength)
					loudnessEnhancer?.setTargetGain(equalizerConfig.loudnessLevel)

					equalizer?.setBandLevel(0,equalizerConfig.band1)
					equalizer?.setBandLevel(1,equalizerConfig.band2)
					equalizer?.setBandLevel(2,equalizerConfig.band3)
					equalizer?.setBandLevel(3,equalizerConfig.band4)
					equalizer?.setBandLevel(4,equalizerConfig.band5)
				}
			}
		}
	}

	private fun observePlaybackParameters(){
		playerManagerScope.launch {
			playerPreferences.getPlaybackEffects()
				.collect { playbackEffects ->
					_playbackEffects.value = playbackEffects

					withContext(Dispatchers.Main) {
						controller.playbackParameters = PlaybackParameters(
							playbackEffects.speed,
							playbackEffects.pitch
						)
					}
				}
		}
	}

	suspend fun setPlaybackEffects(
		playbackEffects: PlaybackEffects
	){
		playerPreferences.savePlaybackEffects(playbackEffects)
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
			_nowPlayingSongs.value = _nowPlayingSongs.value.sortedBy { it.title }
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
				_currentSong.value = _nowPlayingSongs.value[nextSongIndex]
				_currentSong.value?.let {
					prepare(it)
					play()
				}
			}
		}
	}

	fun previousSong(){
		val previousSongIndex = (_nowPlayingSongs.value.indexOf(_currentSong.value) - 1)

		val index =  if (previousSongIndex >= 0){
			previousSongIndex
		} else {
			(_nowPlayingSongs.value.size -1)
		}

		_currentSong.value = _nowPlayingSongs.value[index]

		_currentSong.value?.let {
			prepare(it)
			play()
		}
	}

	fun addToQueue(vararg song: Song){
		val currentSongIndex = _nowPlayingSongs.value.indexOf(_currentSong.value)
		val addIndex = if(_nowPlayingSongs.value.isNotEmpty()) {
			(currentSongIndex + 1) % _nowPlayingSongs.value.size
		} else 0

		_nowPlayingSongs.value = _nowPlayingSongs.value.toMutableList().apply {
			removeAll(song.toList())
			addAll(addIndex, song.toList())
		}.toList()
	}

	fun prepare(song: Song){
		val mediaItem = MediaItem.fromUri(song.uri)

		controller.repeatMode = Player.REPEAT_MODE_OFF
		controller.setMediaItem(mediaItem)
		controller.prepare()
	}

	fun clearPlayListQueue(){
		_nowPlayingSongs.value = emptyList()
		_currentSong.value = null
		controller.stop()
		controller.clearMediaItems()
	}

	fun setAudioSessionId(id: Int){
		audioSessionId = id
	}

	fun reorder(to: Int,from: Int){
		_nowPlayingSongs.value = _nowPlayingSongs.value.toMutableList().apply {
			add(to,removeAt(from))
		}.toList()
	}

	fun removeFromQueue(song: Song){
		_nowPlayingSongs.value = _nowPlayingSongs.value - song
	}

	fun playSong(song: Song){
		_currentSong.value = song
		prepare(song)
		controller.play()
	}

	fun releaseEqualizer(){
		equalizer?.apply {
			enabled = false
			release()
		}

		bassBoost?.apply {
			enabled = false
			release()
		}

		virtualizer?.apply {
			enabled = false
			release()
		}

		loudnessEnhancer?.apply {
			enabled = false
			release()
		}

		equalizer = null
		bassBoost = null
		virtualizer = null
		loudnessEnhancer = null
	}

	fun finish(){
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

		releaseEqualizer()

		controllerFuture.let {
			MediaController.releaseFuture(it)
		}
	}
}