package com.example.boomex.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.boomex.app.presentation.BoomexApp
import com.example.boomex.app.presentation.rememberBoomexAppState
import com.example.boomex.core.domain.repository.PlayerRepository
import com.example.boomex.core.presentation.theme.BoomexTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
	@Inject
	lateinit var playerRepository: PlayerRepository


	@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()

		playerRepository.startPlayer()

		setContent {
			//val windowSizeClass = calculateWindowSizeClass(this@MainActivity)
			val darkTheme = isSystemInDarkTheme()
			window.navigationBarColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.05f).toArgb()

			val appState = rememberBoomexAppState(
				playerRepository = playerRepository
			)

			BoomexTheme(
				darkTheme = darkTheme
			) {
				BoomexApp(
					appState= appState
				)
			}
		}
	}

	override fun onDestroy() {
		super.onDestroy()
		playerRepository.stopPlayer()
	}
}