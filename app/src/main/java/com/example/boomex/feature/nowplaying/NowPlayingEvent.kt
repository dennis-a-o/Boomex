package com.example.boomex.feature.nowplaying

import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song

sealed class NowPlayingEvent {
	data object PlayPause: NowPlayingEvent()
	data object Next: NowPlayingEvent()
	data object Previous: NowPlayingEvent()
	data object Shuffle: NowPlayingEvent()
	data object RepeatModeChange: NowPlayingEvent()
	data class Seek(val position: Long): NowPlayingEvent()
	data class FavoriteChange(val song: Song): NowPlayingEvent()
	data class AddToPlaylist(val song: Song,val playList: PlayList): NowPlayingEvent()
	data class AddNewPlaylist(val name:String): NowPlayingEvent()
	data class SleepTimerDurationChange(val duration:Long): NowPlayingEvent()
	data object StartSleepTimer: NowPlayingEvent()
	data object StopSleepTimer: NowPlayingEvent()
	data class SpeedChange(val speed: Float): NowPlayingEvent()
	data class PitchChange(val pitch: Float): NowPlayingEvent()
	data object PlaybackEffectsReset: NowPlayingEvent()
}