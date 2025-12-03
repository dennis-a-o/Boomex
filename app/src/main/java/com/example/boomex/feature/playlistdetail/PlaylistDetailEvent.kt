package com.example.boomex.feature.playlistdetail

import android.content.Context
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song

sealed class PlaylistDetailEvent {
	data object Play: PlaylistDetailEvent()
	data object Shuffle: PlaylistDetailEvent()
	data class PlaySong(val song: Song): PlaylistDetailEvent()
	data object Delete: PlaylistDetailEvent()
	data class Select(val song: Song): PlaylistDetailEvent()
	data class RenamePlaylist(val name: String): PlaylistDetailEvent()
	data object ClearSelected: PlaylistDetailEvent()
	data class AddPlaylist(val name: String): PlaylistDetailEvent()
	data object RemoveSelected: PlaylistDetailEvent()
	data class AddToPlaylistSelected(val playList: PlayList): PlaylistDetailEvent()
	data class ShareSelected(val context: Context): PlaylistDetailEvent()
}