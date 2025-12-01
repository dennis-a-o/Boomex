package com.example.boomex.feature.artistdetail

import android.content.Context
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder

sealed class ArtistDetailEvent {
	data class PlaySong(val song: Song): ArtistDetailEvent()
	data object PlayArtist: ArtistDetailEvent()
	data object DeleteArtist: ArtistDetailEvent()
	data object DeleteArtistSong: ArtistDetailEvent()
	data object ShuffleArtist: ArtistDetailEvent()
	data class Share(val context: Context): ArtistDetailEvent()
	data class AddPlaylist(val name: String): ArtistDetailEvent()
	data class AddToPlaylist(val playList: PlayList): ArtistDetailEvent()
	data object ClearSelection: ArtistDetailEvent()
	data class SortColumnChange(val column: SongSortColumn): ArtistDetailEvent()
	data class SortOrderChange(val order: SortOrder): ArtistDetailEvent()
	data class Select(val song: Song): ArtistDetailEvent()
}