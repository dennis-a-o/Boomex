package com.example.boomex.core.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomRawQuery
import androidx.test.core.app.ApplicationProvider
import com.example.boomex.core.data.database.dao.SongDao
import com.example.boomex.core.data.database.model.SongEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test

class BoomexDatabaseSongDaoTest {
	private lateinit var songDao: SongDao
	private lateinit var db: BoomexDatabase

	@Before
	fun setUp() {
		val context = ApplicationProvider.getApplicationContext<Context>()
		db = Room.inMemoryDatabaseBuilder(
			context,
			BoomexDatabase::class.java,
		).build()

		songDao = db.songDao()
	}

	@After
	fun tearDown() {
		db.close()
	}

	@Test
	fun insertAndGetAllSongs(){
		runBlocking {
			val expectedSongs = generateSongEntities(4)

			songDao.insertSongs(expectedSongs)

			val query = RoomRawQuery(
				sql = "SELECT * FROM songs ORDER BY title ASC ",
				onBindStatement = {  }
			)

			val songs = songDao.getAllSongs(query).first()

			assertEquals(expectedSongs.size, songs.size)
			assertNotEquals(songs[0].title,"song 9")
		}
	}

	@Test
	fun searchSongs(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val results = songDao.searchSongs("song 1").first()

			assertEquals(results.size, 1)
			assertEquals(results.first().title, "song 1")
		}
	}

	@Test
	fun getAllAlbums(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val query = RoomRawQuery(
				sql = """
				SELECT 
					albumId AS id, 
					album AS name, 
					uri AS coverUri,
					artist,
					COUNT(*) AS songCount
				FROM songs 
				GROUP BY album
				ORDER BY id ASC 
			""".trimIndent(),
				onBindStatement = {  }
			)

			val albums = songDao.getAllAlbums(query).first()

			assertEquals(albums.size, 4)
			assertEquals(albums[0].name, "album 1")
		}
	}

	@Test
	fun searchAlbums(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val albums = songDao.searchAlbums("album 2").first()

			assertEquals(albums.size, 1)
			assertEquals(albums[0].name, "album 2")
		}
	}

	@Test
	fun getAllArtists(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val query = RoomRawQuery(
				sql = """
				SELECT
					artistId AS id, 
					artist AS name, 
					uri AS coverUri,
					COUNT(*) AS songCount
				FROM songs
				GROUP BY artist
				ORDER BY id ASC 
			""".trimIndent(),
				onBindStatement = {  }
			)

			val artists = songDao.getAllArtist(query).first()

			assertEquals(artists.size, 4)
			assertEquals(artists[0].name, "artist 1")
		}
	}

	@Test
	fun searchArtists(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val artists = songDao.searchArtist("artist").first()

			assertEquals(artists.size, 4)
		}
	}

	@Test
	fun getArtist(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val artistId = 2L

			val artist = songDao.getArtist(artistId)

			assert(artist != null)
			assertEquals(artist?.id ?: 0L, artistId)
		}
	}

	@Test
	fun getSongsByArtist(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val artistId = 2L

			val results = songDao.getSongsByArtistId(artistId).first()

			assertEquals(results[0].artistId, artistId)
		}
	}

	@Test
	fun getAlbum(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val albumId = 12L

			val album = songDao.getAlbum(albumId)

			assert(album != null)
			assertEquals(album?.id ?: 0L, albumId)
		}
	}

	@Test
	fun getSongsByAlbum(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val albumId = 12L

			val results = songDao.getSongsByAlbumId(albumId).first()

			assertEquals(results[0].albumId, albumId)
		}
	}

	@Test
	fun deleteSongs(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val songIds = songs.map { it.id }

			 songDao.deleteSongs(songIds)

			val query = RoomRawQuery(
				sql = "SELECT * FROM songs ORDER BY title ASC ",
				onBindStatement = {  }
			)

			val results = songDao.getAllSongs(query).first()

			assertEquals(results.size,0)
		}
	}

	@Test
	fun deleteSongsExclusive(){
		runBlocking {
			val songs = generateSongEntities(4)

			songDao.insertSongs(songs)

			val exclusiveIds =listOf(3L,4L)

			songDao.deleteSongsNotInList(exclusiveIds)

			val query = RoomRawQuery(
				sql = "SELECT * FROM songs ORDER BY title ASC ",
				onBindStatement = {  }
			)

			val results = songDao.getAllSongs(query).first()

			assertEquals(results.size,2)
		}
	}



	private fun generateSongEntities(size: Int): List<SongEntity>{
		return (1..size).map {
			SongEntity(
				id = it.toLong(),
				title = "song $it",
				artist = "artist $it",
				artistId = 1 + it.toLong(),
				album = "album $it",
				albumId = 11 + it.toLong(),
				duration = 10000+it.toLong(),
				relativePath = "path$it",
				uri = "storage/song$it.mp3"
			)
		}
	}
}