package com.example.boomex.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.RoomRawQuery
import com.example.boomex.core.data.database.model.SongEntity
import com.example.boomex.core.domain.model.Album
import com.example.boomex.core.domain.model.Artist
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
	@RawQuery(observedEntities = [SongEntity::class])
	fun getAllSongs(query: RoomRawQuery): Flow<List<SongEntity>>

	@Query("SELECT * FROM songs WHERE id IN (:ids)")
	suspend fun getAllSongsInIds(ids: List<Long>): List<SongEntity>

	@Query("SELECT * FROM songs WHERE id = :songId")
	suspend fun getSong(songId: Long): SongEntity?

	@Query("""
		SELECT * FROM songs 
		WHERE title 
		LIKE '%' || :query || '%' 
		ORDER BY title ASC
	""")
	fun searchSongs(query: String): Flow<List<SongEntity>>

	@RawQuery(observedEntities = [SongEntity::class])
	fun getAllAlbums(query: RoomRawQuery): Flow<List<Album>>

	@Query("""
		SELECT 
			albumId AS id, 
			album AS name, 
			albumId AS albumId,
			artist,
			COUNT(*) AS songCount
		FROM songs 
		WHERE album LIKE '%' || :query || '%'
		GROUP BY album
		ORDER BY album
	""")
	fun searchAlbums(query: String): Flow<List<Album>>

	@RawQuery(observedEntities = [SongEntity::class])
	fun getAllArtist(query: RoomRawQuery):Flow<List<Artist>>

	@Query("""
		SELECT
			artistId AS id, 
			artist AS name, 
			albumId AS albumId,
			COUNT(*) AS songCount
		FROM songs
		WHERE artist LIKE '%' || :query || '%'
		GROUP BY artist
		ORDER BY artist
	""")
	fun searchArtist(query: String):Flow<List<Artist>>

	@Query("""
		SELECT 
			albumId AS id, 
			album AS name, 
			albumId AS albumId,
			artist,
			COUNT(*) AS songCount
		FROM songs 
		WHERE albumId = :albumId
		GROUP BY albumId
		LIMIT 1
	""")
	suspend fun getAlbum(albumId: Long): Album?

	@Query("""
		SELECT
			artistId AS id, 
			artist AS name, 
			albumId AS albumId,
			COUNT(*) AS songCount
		FROM songs
		WHERE artistId = :artistId
		GROUP BY artist
		LIMIT 1
	""")
	suspend fun getArtist(artistId: Long): Artist?

	@RawQuery(observedEntities = [SongEntity::class])
	fun getSongsByArtistId(query: RoomRawQuery):Flow<List<SongEntity>>

	@Query("""
		SELECT * FROM songs
		WHERE artistId = :artistId
		ORDER BY title ASC
	""")
	fun getSongsByArtistId(artistId: Long):Flow<List<SongEntity>>

	@RawQuery(observedEntities = [SongEntity::class])
	fun getSongsByAlbumId(query: RoomRawQuery):Flow<List<SongEntity>>

	@Query("""
		SELECT * FROM songs
		WHERE albumId = :albumId
		ORDER BY title ASC
	""")
	fun getSongsByAlbumId(albumId: Long):Flow<List<SongEntity>>

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun insertSongs(songs: List<SongEntity>)

	@Query("DELETE FROM songs WHERE id IN (:songIds)")
	suspend fun deleteSongs(songIds: List<Long>)

	@Query("DELETE FROM songs WHERE id NOT IN (:songsIds)")
	suspend fun deleteSongsNotInList(songsIds: List<Long>): Int
}