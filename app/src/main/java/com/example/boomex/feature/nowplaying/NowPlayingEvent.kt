package com.example.boomex.feature.nowplaying

import com.example.boomex.core.domain.model.Song

sealed class NowPlayingEvent {
	data object PlayPause: NowPlayingEvent()
	data object Next: NowPlayingEvent()
	data object Previous: NowPlayingEvent()
	data object Shuffle: NowPlayingEvent()
	data object RepeatModeChange: NowPlayingEvent()
	data class Seek(val position: Long): NowPlayingEvent()
	data class FavoriteChange(val song: Song): NowPlayingEvent()
}