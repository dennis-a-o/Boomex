package com.example.boomex.feature.equalizer.data

import com.example.boomex.core.data.datastore.EqualizerPreferenceDataSource
import com.example.boomex.core.domain.model.EqualizerBand
import com.example.boomex.core.domain.model.EqualizerConfig
import com.example.boomex.feature.equalizer.domain.EqualizerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class EqualizerRepositoryImpl @Inject constructor(
	private val preference: EqualizerPreferenceDataSource
): EqualizerRepository {
	override suspend fun saveEqualizerConfig(config: EqualizerConfig) {
		preference.saveEqualizerConfig(config)
	}

	override fun getEqualizerConfig(): Flow<EqualizerConfig> {
		return preference.getEqualizerConfig()
	}

	override suspend fun saveEqualizerBand(
		equalizerBand: EqualizerBand,
		level: Int
	) {
		preference.saveEqualizerBand(equalizerBand,level)
	}

	override suspend fun saveEnableEqualizer(enabled: Boolean) {
		preference.saveEnableEqualizer(enabled)
	}

	override suspend fun saveBassStrength(strength: Int) {
		preference.saveBassStrength(strength)
	}

	override suspend fun saveVirtualizerStrength(strength: Int) {
		preference.saveVirtualizerStrength(strength)
	}

	override suspend fun saveLoudnessLevel(level: Int) {
		preference.saveLoudnessLevel(level)
	}
}