package com.maikol.quakeguard.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.maikol.quakeguard.data.local.entities.EarthquakeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EarthquakeDao {

    // Cancella solo i terremoti che NON sono stati salvati dall'utente
    @Query("DELETE FROM earthquakes WHERE isBookmark = 0")
    suspend fun clearFeed()

    // Solo il feed
    @Query("SELECT * FROM earthquakes WHERE isBookmark = 0")
    fun getFeed(): Flow<List<EarthquakeEntity>>

    // Prendi solo i salvati
    @Query("SELECT * FROM earthquakes WHERE isBookmark = 1")
    fun getBookmarks(): Flow<List<EarthquakeEntity>>

    //salvataggio
    @Upsert //se esiste già, lo aggiorna (Utile nel caso di miglioramento precisione della magnitudo del terremoto)
    suspend fun insert(earthquakes: List<EarthquakeEntity>)//funziona pure con insert singola (non lista), se ne occupa Room Database

    @Query("SELECT * FROM earthquakes WHERE magnitude >= :minMagnitude AND isBookmark=0 ORDER BY time DESC")
    suspend fun getAll(minMagnitude: Int): List<EarthquakeEntity>

    @Query("DELETE FROM earthquakes") 
    suspend fun clear()


    //recupero singolo tramite id
    @Query("SELECT * FROM earthquakes WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<EarthquakeEntity>

}