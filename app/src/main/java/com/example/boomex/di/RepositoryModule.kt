package com.example.boomex.di

import com.example.boomex.core.data.repository.MusicRepositoryImpl
import com.example.boomex.core.domain.repository.MusicRepository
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
}