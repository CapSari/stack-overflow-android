package com.dvesari.stackoverflow.di

import com.dvesari.stackoverflow.data.repository.SearchHistoryRepositoryImpl
import com.dvesari.stackoverflow.data.repository.StackOverflowRepositoryImpl
import com.dvesari.stackoverflow.data.repository.ThemePreferenceRepositoryImpl
import com.dvesari.stackoverflow.domain.repository.SearchHistoryRepository
import com.dvesari.stackoverflow.domain.repository.StackOverflowRepository
import com.dvesari.stackoverflow.domain.repository.ThemePreferenceRepository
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
    abstract fun bindStackOverflowRepository(
        impl: StackOverflowRepositoryImpl
    ): StackOverflowRepository

    @Binds
    @Singleton
    abstract fun bindThemePreferenceRepository(
        impl: ThemePreferenceRepositoryImpl
    ): ThemePreferenceRepository

    @Binds
    @Singleton
    abstract fun bindSearchHistoryRepository(
        impl: SearchHistoryRepositoryImpl
    ): SearchHistoryRepository
}
