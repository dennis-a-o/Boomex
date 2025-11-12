package com.example.boomex.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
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

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()

		setContent {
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

		playerRepository.startPlayer()
	}

	override fun onDestroy() {
		super.onDestroy()
		playerRepository.stopPlayer()
	}
}

