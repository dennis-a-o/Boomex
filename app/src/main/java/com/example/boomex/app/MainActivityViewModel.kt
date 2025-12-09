package com.example.boomex.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boomex.core.domain.model.SettingsConfig
import com.example.boomex.core.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
	settingsRepository: SettingsRepository
): ViewModel() {
	val uiState = settingsRepository.getSettingsConfig()
		.map {
			MainActivityUiState.Success(it)
		}.stateIn(
			scope = viewModelScope,
			initialValue = MainActivityUiState.Loading,
			started = SharingStarted.WhileSubscribed(5_000),
		)
}

sealed class MainActivityUiState{
	data object Loading: MainActivityUiState()
	data class Success(val settingsConfig: SettingsConfig): MainActivityUiState()
}