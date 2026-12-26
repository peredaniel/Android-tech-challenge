package com.prietomartinez.techchallenge.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier

/** The base URL of the iTunes Search API, provided by [ConfigurationModule]. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BaseUrl

/** The app's configuration. UI tests replace this module to point the app at a local mock server. */
@Module
@InstallIn(SingletonComponent::class)
object ConfigurationModule {
    @Provides
    @BaseUrl
    fun provideBaseUrl(): String = "https://itunes.apple.com/"
}
