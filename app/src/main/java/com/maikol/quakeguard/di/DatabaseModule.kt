package com.maikol.quakeguard.di

import android.content.Context
import androidx.room.Room
import com.maikol.quakeguard.data.local.AppDatabase
import com.maikol.quakeguard.data.local.DataStoreBookmarksRepository
import com.maikol.quakeguard.data.local.RoomLocalRepository
import com.maikol.quakeguard.domain.repositories.BookmarksRepository
import com.maikol.quakeguard.domain.repositories.LocalRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context) //gli passiamo il contesto dell'app
        = Room.databaseBuilder(
            context, //contesto dell'app
            AppDatabase::class.java, //La classe che implementa il database
            "app_database" //nome del file in cui salvare il db sql
        ).build()

    @Provides
    @Singleton
    fun provideEarthquakeDao(database: AppDatabase) = database.earthquakeDao()

}

@Module
@InstallIn(SingletonComponent::class)
abstract class  DatabaseRepositoryModule{

    @Binds
    @Singleton
    abstract fun bindLocalRepository(
        roomLocalRepository: RoomLocalRepository // la mappa con un' istanza di RoomLocalRepository
    ): LocalRepository

    @Binds
    @Singleton
    abstract fun bindBookmarksRepository(
        dataStoreBookmarksRepository: DataStoreBookmarksRepository
    ): BookmarksRepository

}