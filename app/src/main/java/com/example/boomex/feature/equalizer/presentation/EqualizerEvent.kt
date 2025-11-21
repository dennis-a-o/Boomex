package com.example.boomex.feature.equalizer.presentation

import com.example.boomex.core.domain.model.EqualizerBand
import com.example.boomex.feature.equalizer.domain.EqualizerEffectType

sealed class EqualizerEvent {
	data class BandChange(val band: EqualizerBand, val value: Int): EqualizerEvent()
	data class EnabledChange(val enabled: Boolean): EqualizerEvent()
	data class BassBoostChange(val strength: Float): EqualizerEvent()
	data class VirtualizerChange(val level: Float): EqualizerEvent()
	data class LoudnessChange(val level: Float): EqualizerEvent()
	data object ResetEqualizer: EqualizerEvent()
	data class EqualizerEffectTypeChange(val type: EqualizerEffectType): EqualizerEvent()
}