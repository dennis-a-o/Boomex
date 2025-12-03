package com.example.boomex.core.data.repository

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.util.Log
import androidx.documentfile.provider.DocumentFile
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
import com.example.boomex.core.domain.model.SongMetaData
import com.example.boomex.core.domain.model.SongSortColumn
import com.example.boomex.core.domain.model.SortOrder
import com.example.boomex.core.domain.repository.MusicRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MusicRepositoryImpl @Inject constructor(
	private val musicFileSource: MusicFileSource,
	private val songDao: SongDao,
	private val playListDao: PlayListDao,
	private val playListSongDao: PlayListSongDao,
	private val context: Context
): MusicRepository {
	companion object{
		const val FAVORITES = "Favorites"
	}

	override suspend fun syncSongs() {
		val songs = musicFileSource.scanMusic()

		val songIdChucks = songs.map { it.id }.chunked(900)

		songIdChucks.forEach { songIds ->
			songDao.deleteSongsNotInList(songIds)
		}

		songDao.insertSongs(songs.map { it.toSongEntity() })
	}

	override suspend fun getSong(songId: Long): Song? {
		return songDao.getSong(songId)?.toSong()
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

	override fun getSongsByAlbum(
		albumId: Long,
	): Flow<List<Song>> {
		return songDao.getSongsByAlbumId(albumId).map { entities ->
			entities.map { it.toSong() }
		}
	}

	override fun getSongsByAlbum(
		albumId: Long,
		column: SongSortColumn,
		order: SortOrder
	): Flow<List<Song>> {
		val query = RoomRawQuery(
			sql = "SELECT * FROM songs WHERE albumId = $albumId ORDER BY ${column.value.lowercase()} ${order.name.uppercase()} ",
			onBindStatement = {  }
		)

		return songDao.getSongsByAlbumId(query).map { entities ->
			entities.map { it.toSong() }
		}
	}

	override fun getSongsByArtist(
		artistId: Long
	): Flow<List<Song>> {
		return songDao.getSongsByArtistId(artistId).map { entities ->
			entities.map { it.toSong() }
		}
	}

	override fun getSongsByArtist(
		artistId: Long,
		column: SongSortColumn,
		order: SortOrder
	): Flow<List<Song>> {
		val query = RoomRawQuery(
			sql = "SELECT * FROM songs WHERE artistId = $artistId ORDER BY ${column.value.lowercase()} ${order.name.uppercase()} ",
			onBindStatement = {  }
		)

		return songDao.getSongsByArtistId(query).map { entities ->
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
	): Flow<List<Album>> {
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
	): Flow<List<Artist>> {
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

	override fun searchPlaylists(query: String): Flow<List<PlayList>>{
		return playListDao.searchPlayList(query).map {entities ->
			entities.map { it.toPlayList() }
		}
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

	override fun getPlayList(id: Long):Flow<PlayList?>{
		return playListDao.getPlayList(id).map {
			it?.toPlayList()
		}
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

	override suspend fun deletePlaylistSongs(
		playlistId: Long,
		songs: List<Song>
	){
		playListSongDao.deletePlaylistSongWithPlaylistIdAndSongIds(
			playListId = playlistId,
			songIds = songs.map { it.id }
		)
	}

	override fun isSongFavorite(songId: Long): Flow<Boolean> {
		return flow {
			val playListId = playListDao.getPlayListByName(FAVORITES)?.id ?: 0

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

	override suspend fun getOrCreateFavoritePlaylist(name: String): PlayList? {
		val  favoritePlayList = playListDao.getPlayListByName(name)
		return if (favoritePlayList != null) {
			favoritePlayList.toPlayList()
		}else{
			playListDao.createPlayList(
				PlayList(
					id = 0,
					name = name,
					albumId = 0,
					songCount = 0
				).toPlayListEntity()
			)

			playListDao.getPlayListByName("Favorites")?.toPlayList()
		}
	}

	override suspend fun toggleFavorite(song: Song) {
		val  favoritePlayList = playListDao.getPlayListByName(FAVORITES)

		val playList = if (favoritePlayList != null) {
			favoritePlayList.toPlayList()
		}else{
			playListDao.createPlayList(
				PlayList(
					id = 0,
					name = FAVORITES,
					albumId = 0,
					songCount = 0
				).toPlayListEntity()
			)

			playListDao.getPlayListByName("Favorites")?.toPlayList()
		}

		val isInFavorite = playListSongDao.getPlayListSongByPlayListIdAndSongId(
			playListId = playList?.id ?: 0,
			songId = song.id
		).first()  != null

		if (isInFavorite){
			playList?.let {
				playListSongDao.deletePlayListSongBySongIdAndPlaylistId(
					songId = song.id,
					playListId = it.id
				)
			}
		}else{
			playList?.let {
				playListSongDao.createPlayListSong(
					PlayListSong(
						id = 0,
						playListId = it.id,
						songId = song.id
					).toPlayListSongEntity()
				)
			}
		}
	}

	override suspend fun updateSongMetaData(
		songMetaData: SongMetaData
	){
		val collection = if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
			MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
		}else{
			MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
		}

		val values = ContentValues().apply {
			put(MediaStore.Audio.AudioColumns.TITLE, songMetaData.title)
			put(MediaStore.Audio.AudioColumns.ARTIST, songMetaData.artist)
			put(MediaStore.Audio.AudioColumns.ALBUM, songMetaData.album)
			put(MediaStore.Audio.AudioColumns.YEAR, songMetaData.year)
		}

		val where =  "${MediaStore.Audio.AudioColumns._ID} = ?"
		val selectionArgs = arrayOf("${songMetaData.song.id}")

		context.contentResolver.update(collection, values, where,selectionArgs)
	}

	override suspend fun deleteAlbums(albums: List<Album>){
		withContext(Dispatchers.IO) {
			albums.forEach { album ->
				val songs = songDao.getSongsByAlbumId(album.albumId).first().map { it.toSong() }
				deleteSongs(songs)
			}
		}
	}

	override suspend fun deleteArtists(artists: List<Artist>){
		withContext(Dispatchers.IO) {
			artists.forEach { artist ->
				val songs = songDao.getSongsByArtistId(artist.id).first().map { it.toSong() }
				deleteSongs(songs)
			}
		}
	}

	override suspend fun deleteSongs(
		songs: List<Song>,
	): Result<Unit> {
		return withContext(Dispatchers.IO) {
			 try {
				songs.forEach { song ->
					context.contentResolver.persistedUriPermissions.forEach { permission ->
						val root = DocumentFile.fromTreeUri(context, permission.uri)
						var targetDir = root
						song.relativePath.split("/")
							.filter { it.isNotEmpty() }
							.forEach {
								targetDir = targetDir?.findFile(it)
							}

						val fileToDelete = targetDir?.findFile(song.fileName)

						if (fileToDelete != null && fileToDelete.exists()) {
							fileToDelete.delete()
						}
					}
				}
				val songIds = songs.map { it.id }

				playListSongDao.deletePlayListSongBySongIds(songIds)
				songDao.deleteSongs(songIds)
				Result.success(Unit)
			} catch (e: Exception) {
				Result.failure(e)
			}
		}
	}
}