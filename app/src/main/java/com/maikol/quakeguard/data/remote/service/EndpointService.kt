package com.maikol.quakeguard.data.remote.service

import com.maikol.quakeguard.data.remote.model.RemoteEarthquakeResponse
import retrofit2.http.GET
import retrofit2.http.Query

//interfaccia di endpoint che serve a Retrofit per fornire i servizi per le richieste internet

interface EndpointService {

    @GET("query")
    suspend fun earthquakes(
        //parametri
        @Query("format") format: String = "geojson",
        @Query("starttime") startTime: String? = null,
        @Query("endtime") endTime: String? = null,
        @Query("minmagnitude") minMag: Double? = null,
        @Query("maxmagnitude") maxMag: Double? = null,
        @Query("orderby") orderBy: String = "time",
        @Query("limit") limit: Int = 100             // Opzionale: quanti scaricarne
    ) : RemoteEarthquakeResponse //oggetto ritornato dall'api che incapsula la lista dei terremoti
    //per ottenere i singoli terremoti basta fare response.features (dato che nel json sono features)

}