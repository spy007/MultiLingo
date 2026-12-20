package com.kirillex.multilingo.di

import com.kirillex.multilingo.data.local.dao.FavoriteDao
import com.kirillex.multilingo.data.repository.TranslationRepositoryImpl
import com.kirillex.multilingo.domain.repository.TranslationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideTranslationRepository(favoriteDao: FavoriteDao): TranslationRepository {
        return TranslationRepositoryImpl(favoriteDao = favoriteDao)
    }
}
