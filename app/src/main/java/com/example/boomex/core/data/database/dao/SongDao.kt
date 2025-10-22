package com.example.boomex.core.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.boomex.core.data.database.model.SongEntity
import com.example.boomex.core.domain.model.Album
import com.example.boomex.core.domain.model.Artist
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
	@Query("""
		SELECT * FROM songs 
		ORDER BY :sortField :sortOrder
	""")
	fun getAllSongs(
		sortField:String = "title",
		sortOrder:String = "ASC"
	): Flow<List<SongEntity>>

	@Query("""
		SELECT * FROM songs 
		WHERE title 
		LIKE '%' || :query || '%' 
		ORDER BY title ASC
	""")
	fun searchSongs(query: String): Flow<List<SongEntity>>

	@Query("""
		SELECT 
			albumId AS id, 
			album AS name, 
			uri AS coverUri,
			artist,
			COUNT(*) AS songCount
		FROM songs 
		GROUP BY albumId
		ORDER BY :sortField :sortOrder
	""")
	fun getAllAlbums(
		sortField:String = "album",
		sortOrder:String = "ASC"
	): Flow<List<Album>>

	@Query("""
		SELECT 
			albumId AS id, 
			album AS name, 
			uri AS coverUri,
			artist,
			COUNT(*) AS songCount
		FROM songs 
		WHERE album LIKE '%' || :query || '%'
		GROUP BY albumId
		ORDER BY album
	""")
	fun searchAlbums(query: String): Flow<List<Album>>

	@Query("""
		SELECT
			artistId AS id, 
			artist AS name, 
			uri AS coverUri,
			COUNT(*) AS songCount
		FROM songs
		GROUP BY artist
	""")
	fun getAllArtist():Flow<List<Artist>>

	@Query("""
		SELECT
			artistId AS id, 
			artist AS name, 
			uri AS coverUri
		FROM songs
		WHERE artist LIKE '%' || :query || '%'
		GROUP BY artist
	""")
	fun searchArtist(query: String):Flow<List<Artist>>

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun insertSongs(songs: List<SongEntity>)

	@Delete
	suspend fun deleteSong(song: SongEntity)

	@Delete
	suspend fun deleteSongs(songs: List<SongEntity>)

	@Query("DELETE FROM songs WHERE id NOT IN (:songsIds)")
	suspend fun deleteSongsNotInList(songsIds: List<Long>): Int
}