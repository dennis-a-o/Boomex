package com.example.boomex.feature.playlists

import com.example.boomex.core.domain.model.PlayList

sealed class PlaylistsEvent {
	data class Play(val playList: PlayList): PlaylistsEvent()
	data class Select(val playList: PlayList): PlaylistsEvent()
	data class Delete(val playList: PlayList): PlaylistsEvent()
	data object DeleteSelected: PlaylistsEvent()
	data class PlayNext(val playlist: PlayList): PlaylistsEvent()
	data object PlayNextSelected: PlaylistsEvent()
	data class AddToPlaylist(val playlist: PlayList,val to: PlayList): PlaylistsEvent()
	data class AddToPlaylistSelected(val playlist: PlayList): PlaylistsEvent()
	data class AddPlaylist(val name: String): PlaylistsEvent()
	data class RenamePlaylist(val playList: PlayList,val name: String): PlaylistsEvent()
	data object ClearSelect: PlaylistsEvent()
}