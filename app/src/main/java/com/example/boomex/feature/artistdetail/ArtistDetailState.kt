package com.example.boomex.feature.artistdetail

import com.example.boomex.core.domain.model.Artist
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder

data class ArtistDetailState(
	val artist: Artist? = null,
	val sortColumn: SongSortColumn = SongSortColumn.TITLE,
	val sortOrder: SortOrder = SortOrder.ASC,
	val songs: List<Song> = emptyList(),
	val isSelecting:Boolean = false,
	val selectedSongs: List<Song> = emptyList(),
	val isDeleted: Boolean = false,
	val isDeleting: Boolean = false
)