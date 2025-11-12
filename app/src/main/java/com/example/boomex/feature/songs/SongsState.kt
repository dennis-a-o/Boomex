package com.example.boomex.feature.songs

import androidx.activity.result.IntentSenderRequest
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder

data class SongsState(
	val sortColumn: SongSortColumn = SongSortColumn.TITLE,
	val sortOrder: SortOrder = SortOrder.ASC,
	val isSelecting: Boolean = false,
	val selectedSongs: List<Song> = emptyList(),
	val intentRequest: IntentSenderRequest? = null
)
