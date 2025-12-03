package com.example.boomex.core.domain.model

data class PlayList(
	val id: Long = 0,
	val name: String,
	val albumId: Long = 0,
	val albumsIds: List<Long>? = null,
	val songCount: Int = 0,
	val createdAt: Long = System.currentTimeMillis()
)
