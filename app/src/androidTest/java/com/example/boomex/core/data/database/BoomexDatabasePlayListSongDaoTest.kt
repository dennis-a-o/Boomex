package com.example.boomex.core.data.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.boomex.core.data.database.dao.PlayListSongDao
import com.example.boomex.core.data.database.model.PlayListSongEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class BoomexDatabasePlayListSongDaoTest {
	private lateinit var playListSongDao: PlayListSongDao
	private lateinit var db: BoomexDatabase

	@Before
	fun setUp() {
		val context = ApplicationProvider.getApplicationContext<Context>()
		db = Room.inMemoryDatabaseBuilder(
			context,
			BoomexDatabase::class.java,
		).build()

		playListSongDao = db.playListSongDao()
	}

	@After
	fun tearDown() {
		db.close()
	}

	@Test
	fun insertAndGetAllPlayListSongs() {
		runBlocking {
			val playListSongs = generatePlayListSong(1)

			playListSongDao.insertPlayListSongs(playListSongs)

			val results = playListSongDao.getPlayListSongs(playListSongs.first().playListId).first()

			assertEquals(results.size,0)
		}
	}

	@Test
	fun getPlayListSongBySongIdAndPlayListId(){
		runBlocking {
			val playListSongs = generatePlayListSong(4)

			playListSongDao.insertPlayListSongs(playListSongs)

			val results = playListSongDao.getPlayListSongByPlayListIdAndSongId(11, 3).first()

			assertEquals(results?.songId ?: 0, 3)
		}
	}

	@Test
	fun deletePlayListSong(){
		runBlocking {
			val playListSongs = generatePlayListSong(4)

			playListSongDao.insertPlayListSongs(playListSongs)

			val songIds = playListSongs.take(2).map{ it.songId }
			val lastPlayListId = playListSongs.last().playListId

			playListSongDao.deletePlayListSongBySongIds(songIds) //delete first  two

			playListSongDao.deleteAllPlayListSongByPlayListIds(listOf(lastPlayListId))// remaining using playlist id

			val results = playListSongDao.getAllPlayListSong().first()
			//expect nothing remaining
			assertEquals(results.size, 0)
		}
	}

	private fun generatePlayListSong(size: Int): List<PlayListSongEntity>{
		return (1..size).map{
			PlayListSongEntity(
				id = it.toLong(),
				playListId = 11,
				songId = it.toLong() + 2
			)
		}
	}
}