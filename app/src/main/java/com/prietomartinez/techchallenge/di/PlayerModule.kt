package com.prietomartinez.techchallenge.di

import com.prietomartinez.techchallenge.ui.trackplayer.ExoTrackPlayerFactory
import com.prietomartinez.techchallenge.ui.trackplayer.TrackPlayerFactory
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PlayerModule {
    @Binds
    abstract fun bindTrackPlayerFactory(factory: ExoTrackPlayerFactory): TrackPlayerFactory
}
