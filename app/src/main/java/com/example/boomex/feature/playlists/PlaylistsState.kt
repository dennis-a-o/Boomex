package com.example.boomex.feature.playlists

import com.example.boomex.core.domain.model.PlayList

data class PlaylistsState(
	val isSelecting: Boolean = false,
	val selectedPlaylists: List<PlayList> = emptyList(),
	val playlists: List<PlayList> = emptyList()
)