package com.example.boomex.core.domain.repository

import com.example.boomex.core.domain.model.SettingsConfig
import com.example.boomex.core.domain.model.ThemeAccentColor
import com.example.boomex.core.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
	fun getSettingsConfig(): Flow<SettingsConfig>
	suspend fun setThemeMode(themeMode: ThemeMode)
	suspend fun setThemeAccentColor(themeAccentColor: ThemeAccentColor)
}