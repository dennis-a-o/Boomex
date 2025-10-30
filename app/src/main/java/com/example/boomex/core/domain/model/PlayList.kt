package com.example.boomex.core.domain.model

data class PlayList(
	val id: Long,
	val name: String,
	val coverUri: String,
	val songCount: Int,
	val createdAt: Long = System.currentTimeMillis()
)
