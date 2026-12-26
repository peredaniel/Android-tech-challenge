package com.prietomartinez.techchallenge.di

import com.prietomartinez.techchallenge.repository.DefaultSearchRepository
import com.prietomartinez.techchallenge.repository.SearchRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindSearchRepository(repository: DefaultSearchRepository): SearchRepository
}
