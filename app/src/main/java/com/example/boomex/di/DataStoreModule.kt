package com.example.boomex.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

	@Provides
	@Singleton
	@Named("player")
	fun providesPlayerPreferences(
		@ApplicationContext context: Context
	): DataStore<Preferences>{
		return PreferenceDataStoreFactory.create(
			corruptionHandler = ReplaceFileCorruptionHandler{
				emptyPreferences()
			},
			scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
			produceFile = {
				File(context.filesDir, "player.preferences_pb")
			}
		)
	}

	@Provides
	@Singleton
	@Named("settings")
	fun providesSettingsPreferences(
		@ApplicationContext context: Context
	): DataStore<Preferences>{
		return PreferenceDataStoreFactory.create(
			corruptionHandler = ReplaceFileCorruptionHandler{
				emptyPreferences()
			},
			scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
			produceFile = {
				File(context.filesDir, "settings.preferences_pb")
			}
		)
	}

	@Provides
	@Singleton
	@Named("equalizer")
	fun providesEqualizerPreferences(
		@ApplicationContext context: Context
	): DataStore<Preferences>{
		return PreferenceDataStoreFactory.create(
			corruptionHandler = ReplaceFileCorruptionHandler{
				emptyPreferences()
			},
			scope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
			produceFile = {
				File(context.filesDir, "equalizer.preferences_pb")
			}
		)
	}
}