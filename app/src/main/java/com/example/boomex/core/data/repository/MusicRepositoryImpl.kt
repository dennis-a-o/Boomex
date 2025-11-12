package com.example.boomex.core.data.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import androidx.room.RoomRawQuery
import com.example.boomex.core.data.database.dao.PlayListDao
import com.example.boomex.core.data.database.dao.PlayListSongDao
import com.example.boomex.core.data.database.dao.SongDao
import com.example.boomex.core.data.mappers.toPlayList
import com.example.boomex.core.data.mappers.toPlayListEntity
import com.example.boomex.core.data.mappers.toPlayListSongEntity
import com.example.boomex.core.data.mappers.toSong
import com.example.boomex.core.data.mappers.toSongEntity
import com.example.boomex.core.data.mediastore.MusicFileSource
import com.example.boomex.core.domain.model.Album
import com.example.boomex.core.domain.model.AlbumSortColumn
import com.example.boomex.core.domain.model.Artist
import com.example.boomex.core.domain.model.ArtistSortColumn
import com.example.boomex.core.domain.model.PlayList
import com.example.boomex.core.domain.model.PlayListSong
import com.example.boomex.core.domain.model.Song
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder
import com.example.boomex.core.domain.repository.MusicRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MusicRepositoryImpl @Inject constructor(
	private val musicFileSource: MusicFileSource,
	private val songDao: SongDao,
	private val playListDao: PlayListDao,
	private val playListSongDao: PlayListSongDao,
	private val context: Context
): MusicRepository {
	override suspend fun syncSongs() {
		val songs = musicFileSource.scanMusic()

		val songIdChucks = songs.map { it.id }.chunked(900)

		songIdChucks.forEach { songIds ->
			songDao.deleteSongsNotInList(songIds)
		}

		songDao.insertSongs(songs.map { it.toSongEntity() })
	}

	override fun getSongs(
		column: SongSortColumn,
		order: SortOrder
	): Flow<List<Song>> {

		val query = RoomRawQuery(
			sql = "SELECT * FROM songs ORDER BY ${column.value.lowercase()} ${order.name.uppercase()} ",
			onBindStatement = {  }
		)
		return songDao.getAllSongs(query).map { entities ->
			entities.map { it.toSong() }
		}
	}

	override fun getSongsByAlbum(albumId: Long): Flow<List<Song>> {
		return songDao.getSongsByAlbumId(albumId).map { entities ->
			entities.map { it.toSong() }
		}
	}

	override fun getSongsByArtist(artistId: Long): Flow<List<Song>> {
		return songDao.getSongsByArtistId(artistId).map { entities ->
			entities.map { it.toSong() }
		}
	}

	override suspend fun getAlbum(albumId: Long): Album? {
		return songDao.getAlbum(albumId)
	}

	override suspend fun getArtist(artistId: Long): Artist? {
		return songDao.getArtist(artistId)
	}

	override fun getAlbums(
		column: AlbumSortColumn,
		order: SortOrder
	): List<Album> {
		val sortColumn = when(column) {
			AlbumSortColumn.ARTIST -> "artist"
			AlbumSortColumn.ALBUM -> "album"
			AlbumSortColumn.SONG_COUNT -> "songCount"
			AlbumSortColumn.YEAR -> "year"
		}

		val query = RoomRawQuery(
			sql = """
				SELECT 
					albumId AS id, 
					album AS name, 
					albumId AS albumId,
					artist,
					COUNT(*) AS songCount
				FROM songs 
				GROUP BY album
				ORDER BY $sortColumn ${order.name}
			""".trimIndent(),
			onBindStatement = {  }
		)

		return songDao.getAllAlbums(query)
	}

	override fun getArtists(
		column: ArtistSortColumn,
		order: SortOrder
	): List<Artist> {
		val sortColumn = when(column) {
			ArtistSortColumn.ARTIST -> "artist"
			ArtistSortColumn.SONG_COUNT -> "songCount"
			ArtistSortColumn.YEAR -> "year"
		}
		val query = RoomRawQuery(
			sql = """
				SELECT
					artistId AS id, 
					artist AS name, 
					albumId,
					COUNT(*) AS songCount
				FROM songs
				GROUP BY artist
				ORDER BY $sortColumn ${order.name}
			""".trimIndent(),
			onBindStatement = {  }
		)
		return songDao.getAllArtist(query)
	}

	override fun searchSongs(query: String): Flow<List<Song>> {
		return songDao.searchSongs(query).map { entities ->
			entities.map { it.toSong() }
		}
	}

	override fun searchAlbums(query: String): Flow<List<Album>> {
		return songDao.searchAlbums(query)
	}

	override fun searchArtists(query: String): Flow<List<Artist>> {
		return songDao.searchArtist(query)
	}

	override suspend fun addPlayList(playList: PlayList) {
		playListDao.createPlayList(playList.toPlayListEntity())
	}

	override suspend fun addSongsToPlayList(
		playList: PlayList,
		songs: List<Song>,

	) {
		val playListSongEntities = songs.map {
			PlayListSong(
				id = 0,
				playListId = playList.id,
				songId = it.id
			).toPlayListSongEntity()
		}

		playListSongDao.insertPlayListSongs(playListSongEntities)
	}

	override fun getPlayLists(): Flow<List<PlayList>> {
		return playListDao.getAllPlayList().map { entities ->
			entities.map { it.toPlayList() }
		}
	}

	override fun getSongsByPlayListId(playListId: Long): Flow<List<Song>> {
		return playListSongDao.getPlayListSongs(playListId).map { entities ->
			entities.map { it.toSong() }
		}
	}

	override suspend fun updatePlayList(playList: PlayList) {
		playListDao.updatePlayList(playList.toPlayListEntity())
	}

	override suspend fun deletePlayList(playList: PlayList) {
		playListSongDao.deleteAllPlayListSongByPlayListIds(listOf(playList.id))
		playListDao.deletePlayList(playList.toPlayListEntity())
	}

	override suspend fun deletePlayLists(playListIds: List<Long>) {
		playListSongDao.deleteAllPlayListSongByPlayListIds(playListIds)
		playListDao.deletePlayLists(playListIds)
	}

	override suspend fun deletePlayListSongBySongIds(songIds: List<Long>) {
		playListSongDao.deletePlayListSongBySongIds(songIds)
	}

	override fun isSongFavorite(songId: Long): Flow<Boolean> {
		return flow {
			val playListId = playListDao.getPlayListByName("Favorite")?.id ?: 0

			playListSongDao.getPlayListSongByPlayListIdAndSongId(
				playListId = playListId,
				songId = songId
			).collect {
				emit(it != null)
			}
		}
	}

	override suspend fun getPlayListByName(name: String): PlayList? {
		return playListDao.getPlayListByName(name)?.toPlayList()
	}

	override suspend fun deleteSongs(songs: List<Song>) {

			songs.forEach { song ->
				val uri = ContentUris.withAppendedId(
					MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
					song.id
				)

				context.contentResolver.delete(uri, null, null)
			}
			val songIds = songs.map { it.id }

			playListSongDao.deletePlayListSongBySongIds(songIds)
			songDao.deleteSongs(songIds)
	}
}