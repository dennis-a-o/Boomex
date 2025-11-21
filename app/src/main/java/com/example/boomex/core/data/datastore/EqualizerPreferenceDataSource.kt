package com.example.boomex.core.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.example.boomex.core.domain.model.EqualizerBand
import com.example.boomex.core.domain.model.EqualizerConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class EqualizerPreferenceDataSource @Inject constructor(
	@Named("equalizer")
	private val equalizerDataStore: DataStore<Preferences>
) {
	companion object {
		val KEY_ENABLED = booleanPreferencesKey("enabled")
		val KEY_BASS_STRENGTH = intPreferencesKey("bass_strength")
		val KEY_LOUDNESS_LEVEL = intPreferencesKey("loudness_gain")
		val KEY_VIRTUALIZER_STRENGTH = intPreferencesKey("virtualizer_strength")
		val KEY_BAND1 = intPreferencesKey("band1")
		val KEY_BAND2 = intPreferencesKey("band2")
		val KEY_BAND3 = intPreferencesKey("band3")
		val KEY_BAND4 = intPreferencesKey("band4")
		val KEY_BAND5 = intPreferencesKey("band5")
	}

	suspend fun saveEqualizerConfig(equalizerConfig: EqualizerConfig) {
		equalizerDataStore.edit { prefs ->
			prefs[KEY_ENABLED] = equalizerConfig.enabled
			prefs[KEY_BASS_STRENGTH] = equalizerConfig.bassStrength.toInt()
			prefs[KEY_LOUDNESS_LEVEL] = equalizerConfig.loudnessLevel
			prefs[KEY_VIRTUALIZER_STRENGTH] = equalizerConfig.virtualizerStrength.toInt()
			prefs[KEY_BAND1] = equalizerConfig.band1.toInt()
			prefs[KEY_BAND2] = equalizerConfig.band2.toInt()
			prefs[KEY_BAND3] = equalizerConfig.band3.toInt()
			prefs[KEY_BAND4] = equalizerConfig.band4.toInt()
			prefs[KEY_BAND5] = equalizerConfig.band5.toInt()
		}
	}

	fun getEqualizerConfig(): Flow<EqualizerConfig> {
		return equalizerDataStore.data.map { prefs ->
			EqualizerConfig(
				enabled = prefs[KEY_ENABLED] ?: false,
				bassStrength = prefs[KEY_BASS_STRENGTH]?.toShort() ?: 0,
				loudnessLevel = prefs[KEY_LOUDNESS_LEVEL] ?: 0,
				virtualizerStrength = prefs[KEY_VIRTUALIZER_STRENGTH]?.toShort() ?: 0,
				band1 = prefs[KEY_BAND1]?.toShort() ?: 0,
				band2 = prefs[KEY_BAND2]?.toShort() ?: 0,
				band3 = prefs[KEY_BAND3]?.toShort() ?: 0,
				band4 = prefs[KEY_BAND4]?.toShort() ?: 0,
				band5 = prefs[KEY_BAND5]?.toShort() ?: 0,
			)
		}
	}

	suspend fun saveEqualizerBand(
		equalizerBand: EqualizerBand,
		level: Int
	) {
		equalizerDataStore.edit { prefs ->
			when (equalizerBand) {
				EqualizerBand.BAND1 -> prefs[KEY_BAND1] = level
				EqualizerBand.BAND2 -> prefs[KEY_BAND2] = level
				EqualizerBand.BAND3 -> prefs[KEY_BAND3] = level
				EqualizerBand.BAND4 -> prefs[KEY_BAND4] = level
				EqualizerBand.BAND5 -> prefs[KEY_BAND5] = level
			}
		}
	}

	suspend fun saveEnableEqualizer(
		enabled: Boolean,
	) {
		equalizerDataStore.edit { prefs ->
			prefs[KEY_ENABLED] = enabled
		}
	}

	suspend fun saveBassStrength(strength: Int) {
		equalizerDataStore.edit { prefs ->
			prefs[KEY_BASS_STRENGTH] = strength
		}
	}

	suspend fun saveVirtualizerStrength(strength: Int) {
		equalizerDataStore.edit { prefs ->
			prefs[KEY_VIRTUALIZER_STRENGTH] = strength
		}
	}

	suspend fun saveLoudnessLevel(level: Int) {
		equalizerDataStore.edit { prefs ->
			prefs[KEY_LOUDNESS_LEVEL] = level
		}
	}
}