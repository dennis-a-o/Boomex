package com.example.boomex.di

import android.content.Context
import com.example.boomex.core.sync.MediaSyncManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SyncModule {
	@Provides
	@Singleton
	fun providesContext(
		@ApplicationContext context: Context
	): Context = context

	@Provides
	@Singleton
	fun provideMediaSyncManager(
		context: Context
	): MediaSyncManager = MediaSyncManager(context)
}