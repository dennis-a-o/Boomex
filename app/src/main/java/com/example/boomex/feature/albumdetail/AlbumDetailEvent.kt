package com.example.boomex.feature.albumdetail

import android.content.Context
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder

sealed class AlbumDetailEvent {
	data class PlaySong(val song: Song): AlbumDetailEvent()
	data object PlayAlbum: AlbumDetailEvent()
	data object DeleteAlbum: AlbumDetailEvent()
	data object DeleteAlbumSong: AlbumDetailEvent()
	data object ShuffleAlbum: AlbumDetailEvent()
	data class Share(val context: Context): AlbumDetailEvent()
	data class AddPlaylist(val name: String): AlbumDetailEvent()
	data class AddToPlaylist(val playList: PlayList): AlbumDetailEvent()
	data object ClearSelection: AlbumDetailEvent()
	data class SortColumnChange(val column: SongSortColumn): AlbumDetailEvent()
	data class SortOrderChange(val order: SortOrder): AlbumDetailEvent()
	data class Select(val song: Song): AlbumDetailEvent()
}