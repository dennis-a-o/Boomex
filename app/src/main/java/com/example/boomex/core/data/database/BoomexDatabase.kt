package com.example.boomex.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.boomex.core.data.database.dao.PlayListDao
import com.example.boomex.core.data.database.dao.PlayListSongDao
import com.example.boomex.core.data.database.dao.SongDao
import com.example.boomex.core.data.database.model.PlayListEntity
import com.example.boomex.core.data.database.model.PlayListSongEntity
import com.example.boomex.core.data.database.model.SongEntity

@Database(
	entities = [
		SongEntity::class,
		PlayListEntity::class,
		PlayListSongEntity::class
	],
	version = 1,
	autoMigrations = [],
	exportSchema = false
)
abstract class BoomexDatabase: RoomDatabase() {
	abstract fun songDao(): SongDao
	abstract fun playListDao(): PlayListDao
	abstract fun playListSongDao(): PlayListSongDao
}