package com.example.boomex.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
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

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun createPlayListSong(playListSongEntity: PlayListSongEntity)

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun insertPlayListSongs(playListSongEntities: List<PlayListSongEntity>)

	@Query("DELETE FROM playListSong WHERE songId = :songId")
	suspend fun deletePlayListSongBySongId(songId: Long)

	@Query("DELETE FROM playListSong WHERE playListId = :playListId")
	suspend fun deleteAllPlayListSongByPlayListId(playListId: Long)
}