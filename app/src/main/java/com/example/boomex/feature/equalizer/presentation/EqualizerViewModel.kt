package com.example.boomex.feature.equalizer.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.EqualizerBand
import com.example.boomex.core.domain.model.EqualizerConfig
import com.example.boomex.feature.equalizer.domain.EqualizerEffectType
import com.example.boomex.feature.equalizer.domain.EqualizerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EqualizerViewModel @Inject constructor(
	private val equalizerRepository: EqualizerRepository
): ViewModel() {
	private val _equalizerState = MutableStateFlow(EqualizerState())

	val equalizerState = _equalizerState.asStateFlow()

	init {
		getEqualizerConfig()
	}

	fun onEvent(event: EqualizerEvent){
		when(event) {
			is EqualizerEvent.BandChange -> updateBand(event.band, event.value)
			is EqualizerEvent.BassBoostChange -> updateBassStrength(event.strength)
			is EqualizerEvent.EnabledChange -> updateEnabledState(event.enabled)
			is EqualizerEvent.LoudnessChange -> updateLoudnessLevel(event.level)
			is EqualizerEvent.VirtualizerChange -> updateVirtualizerStrength(event.level)
			EqualizerEvent.ResetEqualizer -> resetEqualizer()
			is EqualizerEvent.EqualizerEffectTypeChange -> updateEqualizerEffectType(event.type)
		}
	}

	private fun getEqualizerConfig(){
		viewModelScope.launch {
			equalizerRepository.getEqualizerConfig()
				.collect { equalizerConfig ->
					_equalizerState.update {
						it.copy(
							enabled = equalizerConfig.enabled,
							bassStrength = equalizerConfig.bassStrength.toFloat(),
							virtualizerStrength = equalizerConfig.virtualizerStrength.toFloat(),
							loudnessLevel = equalizerConfig.loudnessLevel.toFloat(),
							equalizerEffectType = getEqualizerEffectType(equalizerConfig)
						)
					}
					Log.d("eVM","$equalizerConfig")
				}
		}
	}

	private fun updateEqualizerEffectType(type: EqualizerEffectType){
		viewModelScope.launch {
			equalizerRepository.saveEqualizerConfig(
				config = EqualizerConfig(
					enabled = _equalizerState.value.enabled,
					bassStrength = _equalizerState.value.bassStrength.toInt().toShort(),
					virtualizerStrength = _equalizerState.value.virtualizerStrength.toInt().toShort(),
					loudnessLevel = _equalizerState.value.loudnessLevel.toInt(),
					band1 = type.band1,
					band2 = type.band2,
					band3 = type.band3,
					band4 = type.band4,
					band5 = type.band5
				)
			)
		}
	}

	private fun resetEqualizer(){
		viewModelScope.launch {
			equalizerRepository.saveEqualizerConfig(
				config = EqualizerConfig(
					enabled = _equalizerState.value.enabled,
					bassStrength = _equalizerState.value.bassStrength.toInt().toShort(),
					virtualizerStrength = _equalizerState.value.virtualizerStrength.toInt().toShort(),
					loudnessLevel = _equalizerState.value.loudnessLevel.toInt(),
					band1 = 0,
					band2 = 0,
					band3 = 0,
					band4 = 0,
					band5 = 0
				)
			)
		}
	}

	private fun updateBand(band: EqualizerBand, level: Int){
		viewModelScope.launch {
			equalizerRepository.saveEqualizerBand(band, level)
		}
	}

	private fun updateBassStrength(strength: Float){
		viewModelScope.launch {
			equalizerRepository.saveBassStrength(strength.toInt())
		}
	}

	private fun updateEnabledState(enabled: Boolean){
		viewModelScope.launch {
			equalizerRepository.saveEnableEqualizer(enabled)
		}
	}

	private fun updateVirtualizerStrength(strength: Float){
		viewModelScope.launch {
			equalizerRepository.saveVirtualizerStrength(strength.toInt())
		}
	}

	private fun updateLoudnessLevel(level: Float){
		viewModelScope.launch {
			equalizerRepository.saveLoudnessLevel(level.toInt())
		}
	}

	private fun getEqualizerEffectType(config: EqualizerConfig): EqualizerEffectType {
		val  equalizerType = EqualizerEffectType.entries.find { type ->
			type.band1 == config.band1 &&
			type.band2 == config.band2 &&
			type.band3 == config.band3 &&
			type.band4 == config.band4 &&
			type.band5 == config.band5
		}

		return  if (equalizerType != null){
			 equalizerType
		}else{
			EqualizerEffectType.Custom
				.update(
					config.band1,
					config.band2,
					config.band3,
					config.band4,
					config.band5,
				)

			EqualizerEffectType.Custom
		}
	}
}