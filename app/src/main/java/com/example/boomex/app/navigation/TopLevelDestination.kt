package com.example.boomex.app.navigation

import com.example.boomex.R

enum class TopLevelDestination(
	val route: Route,
	val selectedIconId: Int,
	val unselectedIconId: Int,
	val iconTextId: Int,
	val titleTextId: Int
) {
	SONGS(
		route = Route.Songs,
		selectedIconId = R.drawable.ic_library_music_filled,
		unselectedIconId = R.drawable.ic_library_music,
		iconTextId = R.string.songs,
		titleTextId = R.string.songs
	),
	ALBUMS(
		route = Route.Albums,
		selectedIconId = R.drawable.ic_album_filled,
		unselectedIconId = R.drawable.ic_album,
		iconTextId = R.string.albums,
		titleTextId = R.string.albums
	),
	ARTISTS(
		route = Route.Artists,
		selectedIconId = R.drawable.ic_person,
		unselectedIconId = R.drawable.ic_person_outline,
		iconTextId = R.string.artists,
		titleTextId = R.string.artists
	),
	PLAYLISTS(
		route = Route.Playlists,
		selectedIconId = R.drawable.ic_playlist_play,
		unselectedIconId = R.drawable.ic_playlist_play,
		iconTextId = R.string.playlists,
		titleTextId = R.string.playlists
	)
}