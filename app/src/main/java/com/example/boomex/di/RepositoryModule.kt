package com.example.boomex.di

import com.example.boomex.core.data.repository.MusicRepositoryImpl
import com.example.boomex.core.data.repository.PlayerRepositoryImpl
import com.example.boomex.core.data.repository.SettingsRepositoryImpl
import com.example.boomex.core.domain.repository.MusicRepository
import com.example.boomex.core.domain.repository.PlayerRepository
import com.example.boomex.core.domain.repository.SettingsRepository
import com.example.boomex.feature.equalizer.data.EqualizerRepositoryImpl
import com.example.boomex.feature.equalizer.domain.EqualizerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

	@Binds
	@Singleton
	abstract fun bindsMusicRepositoryImpl(
		musicRepositoryImpl: MusicRepositoryImpl
	): MusicRepository

	@Binds
	@Singleton
	abstract fun bindsPlayerRepositoryImpl(
		playerRepositoryImpl: PlayerRepositoryImpl
	): PlayerRepository

	@Binds
	@Singleton
	abstract fun bindsEqualizerRepositoryImpl(
		equalizerRepositoryImpl: EqualizerRepositoryImpl
	): EqualizerRepository

	@Binds
	@Singleton
	abstract fun bindsSettingsRepositoryImpl(
		settingsRepositoryImpl: SettingsRepositoryImpl
	): SettingsRepository
}