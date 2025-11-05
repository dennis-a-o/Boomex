package com.example.boomex.app.presentation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.example.boomex.app.navigation.Route
import com.example.boomex.app.navigation.TopLevelDestination
import com.example.boomex.core.domain.repository.PlayerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

@Composable
fun rememberBoomexAppState(
	navController: NavHostController = rememberNavController(),
	coroutineScope: CoroutineScope = rememberCoroutineScope(),
	playerRepository: PlayerRepository,
): BoomexAppState{
	return remember (
		navController,
		coroutineScope,
		playerRepository
	){
		BoomexAppState(
			navController = navController,
			coroutineScope = coroutineScope,
			playerRepository = playerRepository
		)
	}
}

class BoomexAppState(
	val navController: NavHostController,
	coroutineScope: CoroutineScope,
	playerRepository: PlayerRepository
) {
	val currentDestination: NavDestination?
		@Composable get() = navController
			.currentBackStackEntryAsState().value?.destination

	val currentTopLevelDestination: TopLevelDestination?
		@Composable get() = when (currentDestination?.route?.substringAfterLast(".")) {
			Route.Songs.toString() -> TopLevelDestination.SONGS
			Route.Albums.toString() -> TopLevelDestination.ALBUMS
			Route.Artists.toString() -> TopLevelDestination.ARTISTS
			Route.Playlists.toString() -> TopLevelDestination.PLAYLISTS
			else -> null
		}

	val currentSong = playerRepository.currentSong()
		.stateIn(
			scope = coroutineScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = null
		)
	val isPlaying = playerRepository.isPlaying()
		.stateIn(
			scope = coroutineScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = false
		)

	val currentSongBitmap = playerRepository.currentSongBitMap()
		.stateIn(
			scope = coroutineScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = null
		)

	val currentSongProgress = playerRepository.currentPosition()
		.stateIn(
			scope = coroutineScope,
			started = SharingStarted.WhileSubscribed(5_000),
			initialValue = 0L
		)

	val topLevelDestination = TopLevelDestination.entries

	val onPlayPause = { playerRepository.playPause() }


	fun navigateToTopLevelDestination(topLevelDestination: TopLevelDestination) {
		val topLevelNavOptions = navOptions {
			// Pop up to the start destination of the graph to
			// avoid building up a large stack of destinations
			// on the back stack as users select items
			popUpTo(navController.graph.findStartDestination().id) {
				saveState = true
			}
			// Avoid multiple copies of the same destination when
			// reselecting the same item
			launchSingleTop = true
			// Restore state when reselecting a previously selected item
			restoreState = true
		}

		when (topLevelDestination) {
			TopLevelDestination.SONGS -> navController.navigate(Route.Songs, topLevelNavOptions)
			TopLevelDestination.ALBUMS -> navController.navigate(Route.Albums, topLevelNavOptions)
			TopLevelDestination.ARTISTS -> navController.navigate(Route.Artists, topLevelNavOptions)
			TopLevelDestination.PLAYLISTS -> navController.navigate(
				Route.Playlists,
				topLevelNavOptions
			)
		}
	}
}