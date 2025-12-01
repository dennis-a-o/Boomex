package com.example.boomex.feature.artists

import com.example.boomex.core.domain.model.Artist
import com.example.boomex.core.domain.model.ArtistSortColumn
import com.example.boomex.core.domain.model.SortOrder

data class ArtistsState(
	val sortColumn: ArtistSortColumn = ArtistSortColumn.ARTIST,
	val sortOrder: SortOrder = SortOrder.ASC,
	val isSelecting: Boolean = false,
	val selectedArtists: List<Artist> = emptyList(),
	val isDeleting: Boolean = false
)