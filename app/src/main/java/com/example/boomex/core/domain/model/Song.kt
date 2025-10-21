package com.example.boomex.core.domain.model

data class Song(
	val id: Int,
	val title: String,
	val artist: String,
	val album: String,
	val albumId: String?,
	val duration: Long,
	val data: String,
	val createdAt: Long,
	val modifiedAt: Long,
	val isFavorite: Boolean = false,
	val playCount: Long = 0,
	val playedAt: Long = 0
)
