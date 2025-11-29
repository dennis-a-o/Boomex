package com.example.boomex.feature.albums

import com.example.boomex.core.domain.model.Album
import com.example.boomex.core.domain.model.AlbumSortColumn
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.SortOrder

sealed class AlbumsEvent {
	data class AddToPlaylist(val playList: PlayList): AlbumsEvent()
	data class AddPlaylist(val name: String): AlbumsEvent()
	data object AddToPlayQueue: AlbumsEvent()
	data class Select(val album: Album): AlbumsEvent()
	data object Delete: AlbumsEvent()
	data object ClearSelect: AlbumsEvent()
	data class SortColumnChange(val sortColumn: AlbumSortColumn): AlbumsEvent()
	data class SortOrderChange(val sortOrder: SortOrder): AlbumsEvent()
}