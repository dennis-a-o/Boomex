package com.example.boomex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.boomex.app.presentation.BoomexApp
import com.example.boomex.app.presentation.rememberBoomexAppState
import com.example.boomex.core.domain.model.ThemeAccentColor
import com.example.boomex.core.domain.model.ThemeMode
import com.example.boomex.core.domain.repository.PlayerRepository
import com.example.boomex.core.presentation.theme.BoomexTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
	@Inject
	lateinit var playerRepository: PlayerRepository

	val viewModel: MainActivityViewModel by viewModels()

	override fun onCreate(savedInstanceState: Bundle?) {
		val splashScreen = installSplashScreen()

		super.onCreate(savedInstanceState)

		var uiState: MainActivityUiState by mutableStateOf(MainActivityUiState.Loading)

		lifecycleScope.launch {
			lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED){
				viewModel.uiState.collect {
					uiState = it
				}
			}
		}

		splashScreen.setKeepOnScreenCondition {
			when(uiState) {
				MainActivityUiState.Loading -> true
				is MainActivityUiState.Success -> false
			}
		}

		enableEdgeToEdge()
		WindowCompat.enableEdgeToEdge(window)

		setContent {
			val darkTheme = shouldUseDarkTheme(uiState)
			val themeAccentColor = getThemeAccentColor(uiState)

			val appState = rememberBoomexAppState(
				playerRepository = playerRepository
			)

			BoomexTheme(
				darkTheme = darkTheme,
				themeAccentColor = themeAccentColor
			) {
				BoomexApp(appState = appState)
			}
		}

		playerRepository.startPlayer()
	}

	override fun onDestroy() {
		super.onDestroy()
		playerRepository.stopPlayer()
	}
}

@Composable
private fun shouldUseDarkTheme(state: MainActivityUiState): Boolean {
	return when(state) {
		MainActivityUiState.Loading -> isSystemInDarkTheme()
		is MainActivityUiState.Success -> when(state.settingsConfig.themeMode) {
			ThemeMode.SYSTEM_DEFAULT -> isSystemInDarkTheme()
			ThemeMode.DARK -> true
			ThemeMode.LIGHT -> false
		}
	}
}

@Composable
private fun getThemeAccentColor(state: MainActivityUiState): ThemeAccentColor {
	return when(state) {
		MainActivityUiState.Loading -> ThemeAccentColor.DEFAULT
		is MainActivityUiState.Success -> state.settingsConfig.themeAccentColor
	}
}

