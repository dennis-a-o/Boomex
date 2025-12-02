package com.example.boomex.core.domain.model

data class PlayList(
	val id: Long,
	val name: String,
	val albumId: Long,
	val albumsIds: List<Long>? = null,
	val songCount: Int,
	val createdAt: Long = System.currentTimeMillis()
)
