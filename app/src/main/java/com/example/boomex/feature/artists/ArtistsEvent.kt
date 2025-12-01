package com.example.boomex.feature.artists

import com.example.boomex.core.domain.model.Artist
import com.example.boomex.core.domain.model.ArtistSortColumn
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.SortOrder

sealed class ArtistsEvent {
	data class AddToPlaylist(val playList: PlayList): ArtistsEvent()
	data class AddPlaylist(val name: String): ArtistsEvent()
	data object AddToPlayQueue: ArtistsEvent()
	data class Select(val artist: Artist): ArtistsEvent()
	data object Delete: ArtistsEvent()
	data object ClearSelect: ArtistsEvent()
	data class SortColumnChange(val sortColumn: ArtistSortColumn): ArtistsEvent()
	data class SortOrderChange(val sortOrder: SortOrder): ArtistsEvent()
}