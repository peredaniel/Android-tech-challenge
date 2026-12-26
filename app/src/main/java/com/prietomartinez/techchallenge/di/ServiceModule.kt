package com.prietomartinez.techchallenge.di

import com.prietomartinez.techchallenge.service.DefaultSearchService
import com.prietomartinez.techchallenge.service.SearchService
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ServiceModule {
    @Binds
    abstract fun bindSearchService(service: DefaultSearchService): SearchService
}
