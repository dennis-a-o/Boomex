package com.example.boomex.core.data.database.di

import com.example.boomex.core.data.database.BoomexDatabase
import com.example.boomex.core.data.database.dao.PlayListDao
import com.example.boomex.core.data.database.dao.PlayListSongDao
import com.example.boomex.core.data.database.dao.SongDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DaoModule {

	@Provides
	@Singleton
	fun providesSongDao(
		boomexDatabase: BoomexDatabase
	): SongDao = boomexDatabase.songDao()

	@Provides
	@Singleton
	fun providesPlayListDao(
		boomexDatabase: BoomexDatabase
	): PlayListDao = boomexDatabase.playListDao()

	@Provides
	@Singleton
	fun providesPlayListSongDao(
		boomexDatabase: BoomexDatabase
	): PlayListSongDao = boomexDatabase.playListSongDao()
}