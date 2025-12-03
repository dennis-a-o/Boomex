package com.example.boomex.feature.playlistdetail

import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song

data class PlaylistDetailState(
	val playlist: PlayList? = null,
	val isSelecting: Boolean = false,
	val songs: List<Song> = emptyList(),
	val selectedSongs: List<Song> = emptyList(),
	val playlists: List<PlayList> = emptyList(),
	val currentPlayingSong: Song? = null,
	val isDeleted: Boolean = false,
)
