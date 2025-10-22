package com.example.boomex.core.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.boomex.core.data.database.model.PlayListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayListDao {
	@Query("""
		SELECT
		 	playList.id,
			playList.name,
			COUNT(playListSong.id) AS songCount
		FROM playList
		LEFT JOIN playListSong ON playList.id = playListSong.playListId
		GROUP BY playList.id
		ORDER BY playList.id
	""")
	fun getAllPlayList(): Flow<List<PlayListEntity>>

	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun createPlayList(playList: PlayListEntity)

	@Update
	suspend fun updatePlayList(playList: PlayListEntity)

	@Delete
	suspend fun deletePlayList(playList: PlayListEntity)

	@Delete
	suspend fun deletePlayLists(playlists:List<PlayListEntity>)
}