package com.maikol.quakeguard.di

import com.maikol.quakeguard.data.remote.RetrofitRemoteRepository
import com.maikol.quakeguard.data.remote.service.EndpointService
import com.maikol.quakeguard.domain.repositories.RemoteRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

//questo modulo ci serve per dire a Hilt come costruire oggetti RetroFit
//Hilt legge l'annotazione @Inject sopra il costruttore delle classi che scrivo e sa automaticamente come istanziarle
//Non sa però come istanziare oggetti Retrofit

//modulo remoto
@Module //annotazione di dagger che indica che è un modulo
@InstallIn(SingletonComponent::class) //indica che tutto ciò che sta nel componente è SingletonComponent e sono
                                              //disponibili per tutta la durata dell'app, non solo di una schermata
object RemoteModule {

    @Provides
    @Singleton //fornisce in singleton un'istanza del client di retrofit per fare richieste internet
    fun provideClient() = Retrofit.Builder()
        .baseUrl("https://webservices.ingv.it/fdsnws/event/1/")
        .addConverterFactory(GsonConverterFactory.create()) //converte il json in oggetti Kotlin automaticamente
        .build()

    @Provides
    @Singleton
    fun service(client: Retrofit) = client.create(EndpointService::class.java)
}


//Qundo un utente chiede una RetrofitRemoteRepository ottiene una RemoteRepository
@Module @InstallIn(SingletonComponent::class)
abstract class RemoteRepositoryModule{
    @Binds @Singleton
    abstract fun bindRemoteRepository(
        retrofitRemoteRepository: RetrofitRemoteRepository
    ) : RemoteRepository
}
