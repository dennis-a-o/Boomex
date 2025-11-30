package com.example.boomex.feature.albumdetail

import com.example.boomex.core.domain.model.Album
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder

data class AlbumDetailState(
	val album: Album? = null,
	val sortColumn: SongSortColumn = SongSortColumn.TITLE,
	val sortOrder: SortOrder = SortOrder.ASC,
	val songs: List<Song> = emptyList(),
	val isSelecting:Boolean = false,
	val selectedSongs: List<Song> = emptyList(),
	val isDeleted: Boolean = false
)
