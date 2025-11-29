package com.example.boomex.feature.albums

import com.example.boomex.core.domain.model.Album
import com.example.boomex.core.domain.model.AlbumSortColumn
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.SortOrder

data class AlbumsState(
	val sortColumn: AlbumSortColumn = AlbumSortColumn.ALBUM,
	val sortOrder: SortOrder = SortOrder.ASC,
	val isSelecting: Boolean = false,
	val selectedAlbums: List<Album> = emptyList(),
	val albums: List<Album> = emptyList(),
	val playlists: List<PlayList> = emptyList()
)
