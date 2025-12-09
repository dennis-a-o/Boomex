package com.example.boomex.core.data.repository

import com.example.boomex.core.data.datastore.SettingsPreferencesDataStore
import com.example.boomex.core.domain.model.SettingsConfig
import com.example.boomex.core.domain.model.ThemeAccentColor
import com.example.boomex.core.domain.model.ThemeMode
import com.example.boomex.core.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
	private val settingsPreferencesDataStore: SettingsPreferencesDataStore
): SettingsRepository {
	override fun getSettingsConfig(): Flow<SettingsConfig> = settingsPreferencesDataStore.settingsConfig

	override suspend fun setThemeMode(themeMode: ThemeMode) {
		settingsPreferencesDataStore.setThemeMode(themeMode)
	}

	override suspend fun setThemeAccentColor(themeAccentColor: ThemeAccentColor) {
		settingsPreferencesDataStore.setThemeAccentColor(themeAccentColor)
	}
}