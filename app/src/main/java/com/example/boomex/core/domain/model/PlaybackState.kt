package com.example.boomex.core.domain.model

data class PlaybackState(
	val songId: Long,
	val position:Long,
	val shuffle: Boolean,
	val repeat: RepeatMode,
	val nowPlayingSongIds: List<Long>
)
