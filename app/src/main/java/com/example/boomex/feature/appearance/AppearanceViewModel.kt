package com.example.boomex.feature.appearance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.SettingsConfig
import com.example.boomex.core.domain.model.ThemeAccentColor
import com.example.boomex.core.domain.model.ThemeMode
import com.example.boomex.core.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppearanceViewModel @Inject constructor(
	private val settingsRepository: SettingsRepository
): ViewModel() {
	val state = settingsRepository.getSettingsConfig()
		.stateIn(
			scope = viewModelScope,
			initialValue = SettingsConfig(),
			started = SharingStarted.WhileSubscribed(5_000)
		)

	fun updateThemeMode(themeMode: ThemeMode){
		viewModelScope.launch {
			settingsRepository.setThemeMode(themeMode)
		}
	}

	fun updateThemeAccentColor(themeAccentColor: ThemeAccentColor){
		viewModelScope.launch {
			settingsRepository.setThemeAccentColor(themeAccentColor)
		}
	}
}