package com.example.boomex.feature.equalizer.presentation

import com.example.boomex.feature.equalizer.domain.EqualizerEffectType

data class EqualizerState(
	val enabled: Boolean = false,
	val bassStrength: Float = 0f,
	val virtualizerStrength: Float = 0f,
	val loudnessLevel: Float = 0f,
	val equalizerEffectType: EqualizerEffectType = EqualizerEffectType.Flat,
)
