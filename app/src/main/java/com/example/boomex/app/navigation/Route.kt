package com.example.boomex.app.navigation

import com.example.boomex.core.presentation.SearchType
import kotlinx.serialization.Serializable

sealed interface Route {
	@Serializable
	data object Songs: Route

	@Serializable
	data object Albums: Route

	@Serializable
	data object Artists: Route

	@Serializable
	data object Playlists: Route

	@Serializable
	data object NowPlaying: Route

	@Serializable
	data object NowPlayingQueue: Route

	@Serializable
	data object Settings: Route

	@Serializable
	data class TagEditor(val songId: Long): Route

	@Serializable
	data class Search(val searchType: String): Route

	@Serializable
	data class AlbumDetail(val id: Long): Route

	@Serializable
	data class ArtistDetail(val id: Long): Route

	@Serializable
	data class PlaylistDetail(val id: Long): Route

	@Serializable
	data object Equalizer: Route

	@Serializable
	data object Appearance: Route

	@Serializable
	data object About: Route

}