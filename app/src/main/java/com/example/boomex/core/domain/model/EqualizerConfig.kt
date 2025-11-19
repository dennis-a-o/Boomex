package com.example.boomex.core.domain.model

data class EqualizerConfig(
	val enabled: Boolean,
	val bassStrength: Short,
	val virtualizerStrength: Short,
	val loudnessLevel: Int,
	val band1: Short,
	val band2: Short,
	val band3: Short,
	val band4: Short,
	val band5: Short,
)
