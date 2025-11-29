package com.example.boomex.core.data.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.boomex.core.data.database.dao.PlayListDao
import com.example.boomex.core.data.database.model.PlayListEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class BoomexDatabasePlayListDaoTest {
	private lateinit var playListDao: PlayListDao
	private lateinit var db: BoomexDatabase

	@Before
	fun setUp() {
		val context = ApplicationProvider.getApplicationContext<Context>()
		db = Room.inMemoryDatabaseBuilder(
			context,
			BoomexDatabase::class.java,
		).build()

		playListDao = db.playListDao()
	}

	@After
	fun tearDown() {
		db.close()
	}

	@Test
	fun insertAndGetAllPlayList(){
		runBlocking {
			val playlistSize = 4
			val playlists = generatePlayListEntities(playlistSize).toTypedArray()

			playListDao.createPlayList(*playlists)

			val results = playListDao.getAllPlayList().first()

			assertEquals(results.size,  playlistSize)
		}
	}

	@Test
	fun  getPlayListByName(){
		runBlocking {
			val playlists = generatePlayListEntities(4).toTypedArray()

			playListDao.createPlayList(*playlists)

			val  playlist = playListDao.getPlayListByName("playlist 1")

			assertEquals(playlist?.name,"playlist 1")
		}
	}

	@Test
	fun updatePlayList(){
		runBlocking {
			val playlists = generatePlayListEntities(4).toTypedArray()

			playListDao.createPlayList(*playlists)

			val updatedPlayList = playlists.first().copy(name = "updated playlist 1")

			playListDao.updatePlayList(updatedPlayList)

			val  playlist = playListDao.getPlayListByName(updatedPlayList.name)

			assertEquals(playlist?.name, updatedPlayList.name)
		}
	}

	@Test
	fun deletePlayList(){
		runBlocking {
			val playlists = generatePlayListEntities(4).toTypedArray()

			playListDao.createPlayList(*playlists)

			playListDao.deletePlayList(playlists.last()) //delete one

			playListDao.deletePlayLists(playlists.take(2).map{it.id })// delete two

			val results = playListDao.getAllPlayList().first()
			// expect one remaining
			assertEquals(results.size,  1)
		}
	}

	private fun generatePlayListEntities(size: Int): List<PlayListEntity>{
		return (1..size).map {
			PlayListEntity(
				id = it.toLong(),
				name = "playlist $it",
				albumId = it.toLong(),
				songCount = it,
				createdAt = System.currentTimeMillis()

			)
		}
	}
}