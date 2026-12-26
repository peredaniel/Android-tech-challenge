package com.prietomartinez.techchallenge.testing

import com.prietomartinez.techchallenge.di.BaseUrl
import com.prietomartinez.techchallenge.di.ConfigurationModule
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

/** Points the app at the UI tests' mock server, like the iOS `AppConfiguration_UITests.json`. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ConfigurationModule::class])
object TestConfigurationModule {
    @Provides
    @BaseUrl
    fun provideBaseUrl(): String = checkNotNull(SearchServerRule.baseUrl) { "The mock search server isn't running." }
}
