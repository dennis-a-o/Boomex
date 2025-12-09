package com.example.boomex.core.domain.model

data class SettingsConfig(
	val themeMode: ThemeMode = ThemeMode.SYSTEM_DEFAULT,
	val themeAccentColor: ThemeAccentColor = ThemeAccentColor.DEFAULT
)
