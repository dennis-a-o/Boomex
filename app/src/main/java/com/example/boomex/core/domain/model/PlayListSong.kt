package com.example.boomex.core.domain.model

data class PlayListSong(
	val id: Long,
	val playListId: Long,
	val songId: Long,
	val createdAt: Long = System.currentTimeMillis()
)
