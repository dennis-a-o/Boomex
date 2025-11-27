package com.example.boomex.feature.search

import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.presentation.SearchType

sealed class SearchEvent {
	data class QueryChange(val query: String): SearchEvent()
	data object Search: SearchEvent()
	data class SongClicked(val song: Song): SearchEvent()
	data class SearchTypeChange(val searchType: SearchType): SearchEvent()
}