package com.example.boomex.feature.search

import com.example.boomex.core.domain.model.Album
import com.example.boomex.core.domain.model.Artist
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.presentation.SearchType

data class SearchState(
	val query: String = "",
	val isSearching: Boolean = true,
	val searchType: SearchType = SearchType.SONGS,
	val songs: List<Song> = emptyList(),
	val playlists: List<PlayList> = emptyList(),
	val artists: List<Artist> = emptyList(),
	val albums: List<Album> = emptyList()
)
