package com.example.boomex.core.domain.model

data class PlayList(
	val id: Long,
	val name: String,
	val songCount: Int = 0,
	val createdAt: Long = System.currentTimeMillis()
)
