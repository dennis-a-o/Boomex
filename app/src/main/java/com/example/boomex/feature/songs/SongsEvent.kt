package com.example.boomex.feature.songs

import android.content.Context
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder

sealed class SongsEvent {
	data class SortOrderChanged(val sortOrder: SortOrder): SongsEvent()
	data class SortColumnChanged(val sortColumn: SongSortColumn): SongsEvent()
	data class Delete(val song: Song): SongsEvent()
	data class Select(val song: Song): SongsEvent()
	data object ClearSelect: SongsEvent()
	data class AddToPlaylist(val song: Song, val playList: PlayList): SongsEvent()
	data class AddNewPlaylist(val playlistName: String): SongsEvent()
	data class PlayNext(val song: Song): SongsEvent()
	data class PlayNow(val song: Song): SongsEvent()
	data class Share(val song: Song, val context: Context): SongsEvent()
	data object ClearIntentRequest: SongsEvent()
	sealed class SelectedEvent: SongsEvent() {
		data object Delete: SelectedEvent()
		data class AddToPlaylist(val playList: PlayList): SelectedEvent()
		data class Share(val context: Context): SelectedEvent()
		data object PlayNext: SelectedEvent()
	}
}