package com.example.boomex.core.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.example.boomex.core.domain.model.SettingsConfig
import com.example.boomex.core.domain.model.ThemeAccentColor
import com.example.boomex.core.domain.model.ThemeMode
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class SettingsPreferencesDataStore @Inject constructor(
	@Named("settings")
	private val settingsDataStore: DataStore<Preferences>
) {
	companion object{
		val KEY_THEME_MODE = intPreferencesKey("theme_mode")
		val KEY_THEME_ACCENT_COLOR = intPreferencesKey("them_accent_color")
	}

	val settingsConfig = settingsDataStore.data.map { preferences ->
		SettingsConfig(
			themeMode = when(preferences[KEY_THEME_MODE]){
				1 -> ThemeMode.DARK
				2 -> ThemeMode.LIGHT
				else -> ThemeMode.SYSTEM_DEFAULT
			},
			themeAccentColor = when(preferences[KEY_THEME_ACCENT_COLOR]){
				1 -> ThemeAccentColor.PURPLE
				2 -> ThemeAccentColor.BLUE
				3 -> ThemeAccentColor.GREEN
				4 -> ThemeAccentColor.PINK
				5 -> ThemeAccentColor.ORANGE
				else -> ThemeAccentColor.DEFAULT
			}
		)
	}

	suspend fun setThemeMode(themeMode: ThemeMode){
		settingsDataStore.edit { preferences ->
			preferences[KEY_THEME_MODE] = when(themeMode){
					ThemeMode.SYSTEM_DEFAULT -> 0
					ThemeMode.DARK -> 1
					ThemeMode.LIGHT -> 2
				}
		}
	}

	suspend fun setThemeAccentColor(themeAccentColor: ThemeAccentColor){
		settingsDataStore.edit { preferences ->
			preferences[KEY_THEME_ACCENT_COLOR] = when(themeAccentColor) {
				ThemeAccentColor.DEFAULT -> 0
				ThemeAccentColor.PURPLE -> 1
				ThemeAccentColor.BLUE -> 2
				ThemeAccentColor.GREEN -> 3
				ThemeAccentColor.PINK -> 4
				ThemeAccentColor.ORANGE -> 5
			}
		}
	}
}