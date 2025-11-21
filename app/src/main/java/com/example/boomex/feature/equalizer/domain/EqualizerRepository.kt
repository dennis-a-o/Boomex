package com.example.boomex.feature.equalizer.domain

import com.example.boomex.core.domain.model.EqualizerBand
import com.example.boomex.core.domain.model.EqualizerConfig
import kotlinx.coroutines.flow.Flow

interface EqualizerRepository {
	suspend fun saveEqualizerConfig(config: EqualizerConfig)
	fun getEqualizerConfig(): Flow<EqualizerConfig>
	suspend fun saveEqualizerBand(
		equalizerBand: EqualizerBand,
		level: Int
	)
	suspend fun saveEnableEqualizer(enabled: Boolean)
	suspend fun saveBassStrength(strength: Int)
	suspend fun saveVirtualizerStrength(strength: Int)
	suspend fun saveLoudnessLevel(level: Int)
}