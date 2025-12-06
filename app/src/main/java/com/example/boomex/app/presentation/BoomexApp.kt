package com.example.boomex.app.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldLayout
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.example.boomex.app.navigation.BoomexBottomBar
import com.example.boomex.app.navigation.BoomexNavHost
import com.example.boomex.app.navigation.BoomexNavigationRail
import com.example.boomex.app.navigation.Route
import com.example.boomex.core.presentation.WindowSizeClass

@Composable
fun BoomexApp(
	appState: BoomexAppState,
	modifier: Modifier = Modifier
) {
	val configuration = LocalConfiguration.current
	val widthDp = configuration.screenWidthDp.dp

	val windowSizeClass = remember(widthDp) {
		when {
			widthDp < 600.dp -> WindowSizeClass.Compact
			widthDp < 1200.dp -> WindowSizeClass.Medium
			else -> WindowSizeClass.Expanded
		}
	}

	val topDestination = appState.currentTopLevelDestination

	val currentSong by appState.currentSong.collectAsStateWithLifecycle()
	val isPlaying by appState.isPlaying.collectAsStateWithLifecycle()
	val currentSongProgress by appState.currentSongProgress.collectAsStateWithLifecycle()

	NavigationSuiteScaffoldLayout(
		navigationSuite = {
			when (windowSizeClass) {
				WindowSizeClass.Compact -> {
					Column(
						Modifier
							.background(MaterialTheme.colorScheme.surface)
							.background(
								MaterialTheme.colorScheme.primary.copy(0.2f),
								RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
							)
					) {
						if (!excludedFromMiniPlayer(appState.currentDestination)) {
							currentSong?.let {
								BoomexMinPlayer(
									song = it,
									currentSongProgress = currentSongProgress,
									isPLaying = isPlaying,
									modifier = Modifier
										.windowInsetsPadding(
											insets = if (topDestination != null) {
												WindowInsets()
											} else {
												WindowInsets.navigationBars
											}
										),
									onClick = { appState.navController.navigate(Route.NowPlaying) },
									onPlayPause = { appState.onPlayPause() }
								)
							}
						}
						if (topDestination != null) {
							BoomexBottomBar(
								currentDestination = appState.currentDestination,
								navigateToTopLevelDestination = {
									appState.navigateToTopLevelDestination(it)
								}
							)
						}
					}
				}

				else -> {
					if(topDestination != null) {
						BoomexNavigationRail(
							currentDestination = appState.currentDestination,
							navigateToTopLevelDestination = {
								appState.navigateToTopLevelDestination(it)
							}
						)
					}
				}
			}
		},
		navigationSuiteType = when (windowSizeClass) {
			WindowSizeClass.Compact -> NavigationSuiteType.NavigationBar
			else ->NavigationSuiteType.NavigationRail
		},
	) {
		Scaffold(
			modifier = modifier,
			containerColor = MaterialTheme.colorScheme.surface,
			contentColor = MaterialTheme.colorScheme.onBackground,
			contentWindowInsets = WindowInsets(),
			bottomBar = {
				if (
					!excludedFromMiniPlayer(appState.currentDestination) &&
					windowSizeClass != WindowSizeClass.Compact
				) {
					currentSong?.let {
						BoomexMinPlayer(
							song = it,
							currentSongProgress = currentSongProgress,
							isPLaying = isPlaying,
							modifier = Modifier
								.background(
									MaterialTheme.colorScheme.surfaceContainerLow,
									RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
								)
								.windowInsetsPadding(
									insets = if (topDestination != null) {
										WindowInsets()
									} else {
										WindowInsets.navigationBars
									}
								),
							onClick = { appState.navController.navigate(Route.NowPlaying) },
							onPlayPause = { appState.onPlayPause() }
						)
					}
				}
			}
		) { paddingValues ->
			BoomexNavHost(
				appState = appState,
				windowSizeClass = windowSizeClass,
				modifier = Modifier
					.padding(paddingValues)
			)
		}
	}
}

@Composable
private fun excludedFromMiniPlayer( currentDestination: NavDestination?): Boolean{

	return currentDestination?.hasRoute(Route.NowPlaying::class) ?: false ||
			currentDestination?.hasRoute(Route.TagEditor::class) ?: false ||
			currentDestination?.hasRoute(Route.Settings::class) ?: false ||
			currentDestination?.hasRoute(Route.About::class) ?: false
}
