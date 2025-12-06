package com.example.boomex.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.example.boomex.app.presentation.BoomexAppState
import com.example.boomex.core.presentation.WindowSizeClass
import com.example.boomex.feature.about.AboutScreen
import com.example.boomex.feature.albumdetail.AlbumDetailScreen
import com.example.boomex.feature.albums.AlbumsScreen
import com.example.boomex.feature.artistdetail.ArtistDetailScreen
import com.example.boomex.feature.artists.ArtistsScreen
import com.example.boomex.feature.equalizer.presentation.EqualizerScreen
import com.example.boomex.feature.nowplaying.NowPlayingScreen
import com.example.boomex.feature.nowplayingqueue.NowPlayingQueueScreen
import com.example.boomex.feature.playlistdetail.PlaylistDetailScreen
import com.example.boomex.feature.playlists.PlaylistsScreen
import com.example.boomex.feature.search.SearchScreen
import com.example.boomex.feature.settings.SettingsScreen
import com.example.boomex.feature.songs.SongsScreen
import com.example.boomex.feature.tageditor.TagEditorScreen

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
			SongsScreen(
				onSearchClicked = {
					navController.navigate(Route.Search(it.name))
				},
				onSettingsClicked = {
					navController.navigate(Route.Settings)
				},
				onEditTagClicked = {
					navController.navigate(Route.TagEditor(it))
				}
			)
		}

		composable<Route.Albums> {
			AlbumsScreen(
				windowSizeClass = windowSizeClass,
				onAlbumClicked = {
					navController.navigate(Route.AlbumDetail(it.albumId))
				},
				onSearchClicked = {
					navController.navigate(Route.Search(it.name))
				},
				onSettingsClicked = {
					navController.navigate(Route.Settings)
				}
			)
		}

		composable<Route.AlbumDetail> {
			AlbumDetailScreen(
				windowSizeClass = windowSizeClass,
				onBackClicked = {
					navController.navigateUp()
				},
				onAlbumDeleted = {
					navController.popBackStack()
				}
			)
		}

		composable<Route.Artists> {
			ArtistsScreen(
				windowSizeClass = windowSizeClass,
				onArtistClicked = {
					navController.navigate(Route.ArtistDetail(it.id))
				},
				onSearchClicked = {
					navController.navigate(Route.Search(it.name))
				},
				onSettingsClicked = {
					navController.navigate(Route.Settings)
				}
			)
		}

		composable<Route.ArtistDetail> {
			ArtistDetailScreen(
				windowSizeClass = windowSizeClass,
				onBackClicked = {
					navController.navigateUp()
				}
			)
		}

		composable<Route.Playlists> {
			PlaylistsScreen(
				windowSizeClass = windowSizeClass,
				onSearchClicked = {
					navController.navigate(Route.Search(it.name))
				},
				onPlaylistClicked = {
					navController.navigate(Route.PlaylistDetail(it.id))
				},
				onSettingsClicked = {
					navController.navigate(Route.Settings)
				}
			)
		}
		composable<Route.PlaylistDetail> {
			PlaylistDetailScreen(
				windowSizeClass = windowSizeClass,
				onBackClicked = {
					navController.navigateUp()
				}
			)
		}

		composable<Route.NowPlaying> (
			deepLinks = listOf(
				navDeepLink{
					uriPattern = "app://com.example.boomex/NowPlaying"
				}
			)
		){
			NowPlayingScreen(
				windowSizeClass = windowSizeClass,
				onBackClicked = {
					navController.navigateUp()
				},
				onNowPlayingQueueClicked = {
					navController.navigate(Route.NowPlayingQueue)
				},
				onEqualizerClicked = {
					navController.navigate(Route.Equalizer)
				},
				onEditTagClicked = {
					navController.navigate(Route.TagEditor(it))
				}
			)
		}

		composable<Route.NowPlayingQueue>{
			NowPlayingQueueScreen(
				onBackClicked = {
					navController.navigateUp()
				},
				onQueueCleared = {
					navController.popBackStack(Route.Songs, false)
				}
			)
		}

		composable<Route.Equalizer> {
			EqualizerScreen(
				onBackClicked = {
					navController.navigateUp()
				}
			)
		}

		composable <Route.TagEditor>{
			TagEditorScreen(
				onBackClicked = {
					navController.navigateUp()
				}
			)
		}

		composable <Route.Search>{
			SearchScreen(
				onBackClicked = {
					navController.navigateUp()
				},
				onAlbumClicked = {
					navController.navigate(Route.AlbumDetail(it))
				},
				onArtistClicked = {
					navController.navigate(Route.ArtistDetail(it))
				},
				onPlaylistClicked = {
					navController.navigate(Route.PlaylistDetail(it))
				}
			)
		}

		composable<Route.Settings>{
			SettingsScreen(
				onBackClicked = {
					navController.popBackStack()
				},
				onAppearanceClicked = {},
				onAboutClicked = {
					navController.navigate(Route.About)
				}
			)
		}

		composable<Route.About> {
			AboutScreen(onBackClicked = navController::navigateUp)
		}
	}
}