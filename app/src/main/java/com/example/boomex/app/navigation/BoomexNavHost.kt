package com.example.boomex.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.boomex.app.presentation.BoomexAppState
import com.example.boomex.core.presentation.WindowSizeClass

@Composable
fun BoomexNavHost(
	appState: BoomexAppState,
	windowSizeClass: WindowSizeClass,
	modifier: Modifier,
	startDestination: Route = Route.Songs
) {
	val navController = appState.navController

	NavHost(
		navController = navController,
		startDestination = startDestination,
		modifier = modifier
	) {
		composable<Route.Songs> {
			Column(
				modifier = Modifier
					.fillMaxSize()
					.background(MaterialTheme.colorScheme.surfaceContainerLowest)
					.padding(40.dp),
			) {
				Text("Songs")
				Button(onClick = { appState.navigateToTopLevelDestination(TopLevelDestination.ALBUMS) }) {
					Text("Albums")
				}
				Button(onClick = {  appState.navigateToTopLevelDestination(TopLevelDestination.ARTISTS) }) {
					Text("Artist")
				}
				Button(onClick = {  appState.navigateToTopLevelDestination(TopLevelDestination.PLAYLISTS) }) {
					Text("Playlists")
				}
				Button(onClick = { navController.navigate(Route.Settings) }) {
					Text("Settings")
				}
			}

		}

		composable<Route.Albums> {
			Column(
				modifier = Modifier
					.fillMaxSize()
					.background(MaterialTheme.colorScheme.surfaceContainerLowest)
					.padding(40.dp),
			) {
				Text("Albums")
			}
		}

		composable<Route.Artists> {
			Column(
				modifier = Modifier
					.fillMaxSize()
					.background(MaterialTheme.colorScheme.surfaceContainerLowest)
					.padding(40.dp),
			) {
				Text("Artists")
			}
		}

		composable<Route.Playlists> {
			LazyColumn (
				modifier = Modifier
					.fillMaxSize()
					.background(MaterialTheme.colorScheme.surfaceContainerLowest)
					.padding(40.dp)
			){
				items(10){
					Text("Playlist ${it+1}")
					Spacer(Modifier.height(8.dp))
				}
			}
		}

		composable<Route.NowPlaying> {
			Column (
				modifier = Modifier
					.fillMaxSize()
					.background(Color.Green.copy(alpha = 0.2f))
					.padding(40.dp)
			){
				Text("Now playing")
			}
		}

		composable<Route.Settings>{
			LazyColumn (
				modifier = Modifier
					.fillMaxSize()
					.background(Color.Green.copy(alpha = 0.2f))
					.padding(40.dp)
			){
				items(30){
					Text("Playlist ${it+1}")
					Spacer(Modifier.height(8.dp))
				}
			}
		}
	}
}