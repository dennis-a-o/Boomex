package com.example.boomex.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.boomex.core.data.database.model.PlayListEntity
import com.example.boomex.core.data.database.model.PlayListSongEntity
import com.example.boomex.core.data.database.model.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayListSongDao {
	@Query("""
		SELECT
			songs.*
		FROM playListSong
		JOIN songs ON playListSong.songId = songs.id
		WHERE playListSong.playListId = :playListId
		GROUP BY playListSong.id
		ORDER BY playListSong.id ASC
		
	""")
	fun getPlayListSongs(playListId: Long): Flow<List<SongEntity>>

	@Query("SELECT * FROM playListSong")
	fun getAllPlayListSong(): Flow<List<PlayListSongEntity>>

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun createPlayListSong(playListSongEntity: PlayListSongEntity): Long

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun insertPlayListSongs(playListSongEntities: List<PlayListSongEntity>): LongArray

	@Query("SELECT * FROM playListSong WHERE playListId = :playListId AND songId = :songId")
	fun getPlayListSongByPlayListIdAndSongId(playListId: Long,songId: Long): Flow<PlayListSongEntity?>

	@Query("DELETE FROM playListSong WHERE songId In (:songIds)")
	suspend fun deletePlayListSongBySongIds(songIds: List<Long>)

	@Query("DELETE FROM playListSong WHERE playListId IN (:playListIds)")
	suspend fun deleteAllPlayListSongByPlayListIds(playListIds: List<Long>)

	@Query("DELETE FROM playListSong WHERE playListId = :playListId AND songId = :songId")
	suspend fun deletePlayListSongBySongIdAndPlaylistId(songId:Long, playListId: Long)

	@Query("DELETE FROM playListSong WHERE playListId = :playListId AND songId IN (:songIds)")
	suspend fun deletePlaylistSongWithPlaylistIdAndSongIds(playListId: Long, songIds: List<Long>)
}