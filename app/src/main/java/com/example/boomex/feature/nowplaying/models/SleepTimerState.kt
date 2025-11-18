package com.example.boomex.feature.nowplaying.models

data class SleepTimerState(
	val isActive: Boolean = false,
	val duration: Long = 60_000L,
	val remaining: Long= 0
)