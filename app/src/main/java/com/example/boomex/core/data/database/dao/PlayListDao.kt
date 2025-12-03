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
			playList.name AS name,
			songs.albumId,
			COUNT(playListSong.id) AS songCount,
			playList.createdAt,
			GROUP_CONCAT(songs.albumId, ",") AS albumsIds
		FROM playList
		LEFT JOIN playListSong ON playList.id = playListSong.playListId
		LEFT JOIN songs ON playListSong.songId = songs.id
		GROUP BY playList.id
		ORDER BY playList.id
	""")
	fun getAllPlayList(): Flow<List<PlayListEntity>>

	@Query("""
		SELECT
		 	playList.id,
			playList.name AS name,
			songs.albumId,
			COUNT(playListSong.id) AS songCount,
			playList.createdAt
		FROM playList
		LEFT JOIN playListSong ON playList.id = playListSong.playListId
		LEFT JOIN songs ON playListSong.songId = songs.id
		WHERE playList.name LIKE '%' || :query || '%'
		GROUP BY playList.id
		ORDER BY playList.id
	""")
	fun searchPlayList(query: String): Flow<List<PlayListEntity>>

	@Query("""
		SELECT
		 	playList.id,
			playList.name AS name,
			songs.albumId,
			COUNT(playListSong.id) AS songCount,
			playList.createdAt,
			GROUP_CONCAT(songs.albumId, ",") AS albumsIds
		FROM playList
		LEFT JOIN playListSong ON playList.id = playListSong.playListId
		LEFT JOIN songs ON playListSong.songId = songs.id
		WHERE playList.id = :id 
		GROUP BY playList.id
		ORDER BY playList.id
	""")
	fun getPlayList(id: Long): Flow<PlayListEntity?>

	@Query("SELECT * FROM playList WHERE name = :name")
	suspend fun getPlayListByName(name:String): PlayListEntity?

	@Insert(onConflict = OnConflictStrategy.IGNORE)
	suspend fun createPlayList(vararg playList: PlayListEntity): LongArray

	@Update
	suspend fun updatePlayList(playList: PlayListEntity)

	@Delete
	suspend fun deletePlayList(playList: PlayListEntity)

	@Query("DELETE FROM playList WHERE id IN (:playListIds)")
	suspend fun deletePlayLists(playListIds: List<Long>)
}