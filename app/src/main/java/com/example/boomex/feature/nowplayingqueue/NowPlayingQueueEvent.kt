package com.example.boomex.feature.nowplayingqueue

import com.example.boomex.core.domain.model.Song

sealed class NowPlayingQueueEvent {
	data object ClearQueue: NowPlayingQueueEvent()
	data class Reorder(val to: Int, val from: Int): NowPlayingQueueEvent()
	data class RemoveFromQueue(val song: Song): NowPlayingQueueEvent()
	data class Play(val song: Song): NowPlayingQueueEvent()
}