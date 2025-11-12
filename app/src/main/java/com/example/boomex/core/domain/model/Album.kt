package com.example.boomex.core.domain.model

data class Album(
	val id: Long,
	val name: String,
	val artist: String,
	val albumId: Long,
	val songCount: Int,
)
