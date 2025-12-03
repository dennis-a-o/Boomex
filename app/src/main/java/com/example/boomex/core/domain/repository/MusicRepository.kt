package com.example.boomex.core.domain.repository

import com.example.boomex.core.domain.model.Album
import com.example.boomex.core.domain.model.AlbumSortColumn
import com.example.boomex.core.domain.model.Artist
import com.example.boomex.core.domain.model.ArtistSortColumn
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.model.SongMetaData
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow

interface MusicRepository {
	suspend fun syncSongs()
	fun getSongs(column: SongSortColumn, order: SortOrder): Flow<List<Song>>
	fun getSongsByAlbum(albumId: Long,column: SongSortColumn, order: SortOrder): Flow<List<Song>>
	fun getSongsByArtist(artistId: Long, column: SongSortColumn, order: SortOrder): Flow<List<Song>>
	suspend fun getAlbum(albumId: Long): Album?
	suspend fun getArtist(artistId: Long): Artist?
	fun getAlbums(column: AlbumSortColumn, order: SortOrder): Flow<List<Album>>
	fun getArtists(column: ArtistSortColumn, order: SortOrder): Flow<List<Artist>>
	fun searchSongs(query: String): Flow<List<Song>>
	fun searchAlbums(query: String): Flow<List<Album>>
	fun searchArtists(query: String): Flow<List<Artist>>
	suspend fun addPlayList(playList: PlayList)
	suspend fun addSongsToPlayList(playList: PlayList, songs: List<Song>)
	fun getPlayLists(): Flow<List<PlayList>>
	fun getSongsByPlayListId(playListId: Long): Flow<List<Song>>
	suspend fun updatePlayList(playList: PlayList)
	suspend fun deletePlayList(playList: PlayList)
	suspend fun deletePlayLists(playListIds: List<Long>)
	suspend fun deletePlayListSongBySongIds(songIds: List<Long>)
	fun isSongFavorite(songId: Long): Flow<Boolean>
	suspend fun getPlayListByName(name: String): PlayList?
	suspend fun deleteSongs(songs: List<Song>): Result<Unit>
	suspend fun getOrCreateFavoritePlaylist(name: String = "Favorites"): PlayList?
	suspend fun toggleFavorite(song: Song)
	suspend fun getSong(songId: Long): Song?
	suspend fun updateSongMetaData(songMetaData: SongMetaData)
	fun searchPlaylists(query: String): Flow<List<PlayList>>
	suspend fun deleteAlbums(albums: List<Album>)
	suspend fun deleteArtists(artists: List<Artist>)
	fun getSongsByAlbum(albumId: Long): Flow<List<Song>>
	fun getSongsByArtist(artistId: Long): Flow<List<Song>>
	fun getPlayList(id: Long): Flow<PlayList?>
	suspend fun deletePlaylistSongs(playlistId: Long, songs: List<Song>)
}

