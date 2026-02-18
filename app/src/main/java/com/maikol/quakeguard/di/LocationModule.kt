package com.maikol.quakeguard.di

import android.content.Context
import com.maikol.quakeguard.common.LocationHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object LocationModule {

    @Provides
    @Singleton
    fun provideLocation(@ApplicationContext context: Context) = LocationHelper(context)
}