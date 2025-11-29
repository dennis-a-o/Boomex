package com.example.boomex.core.domain.model

data class Song(
	val id: Long,
	val title: String,
	val artist: String,
	val artistId: Long,
	val album: String,
	val albumId: Long,
	val duration: Long,
	val uri: String,
	val bitrate: Long,
	val year: Long,
	val size: Long,
	val relativePath: String,
	val fileName: String,
	val lastModified: Long,
	val createdAt: Long = System.currentTimeMillis(),
	val modifiedAt: Long = System.currentTimeMillis(),
	val isFavorite: Boolean = false,
	val playCount: Long = 0,
	val playedAt: Long = 0
)
