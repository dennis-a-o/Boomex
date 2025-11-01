package com.example.boomex.di

import android.content.Context
import androidx.room.Room
import com.example.boomex.core.data.database.BoomexDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

	@Provides
	@Singleton
	fun providesBoomexDatabase(
		@ApplicationContext context: Context
	): BoomexDatabase {
		return Room.databaseBuilder(
			context = context,
			klass = BoomexDatabase::class.java,
			name = "boomex-database"
		).build()
	}
}