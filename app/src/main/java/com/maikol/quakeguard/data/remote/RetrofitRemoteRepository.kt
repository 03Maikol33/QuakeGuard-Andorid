package com.maikol.quakeguard.data.remote

import com.maikol.quakeguard.data.remote.model.RemoteFeature
import com.maikol.quakeguard.data.remote.service.EndpointService
import com.maikol.quakeguard.domain.model.Earthquake
import com.maikol.quakeguard.domain.repositories.RemoteRepository
import retrofit2.Retrofit
import javax.inject.Inject

//import per la data, compativili con versioni più vecchie di android >=24
import java.util.Calendar
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale

private fun RemoteFeature.toDomain() = Earthquake(
    eventId = properties.eventId,
    time = properties.time,
    magnitude = properties.mag,
    place = properties.place,
    latitude = geometry.coordinates[1].toDouble(),
    longitude = geometry.coordinates[0].toDouble(),
    depth = geometry.coordinates[2].toDouble()
)

//implementazione del remote repository (interfaccia) --> implementare i metodi astratti
class RetrofitRemoteRepository @Inject constructor(
    private val service: EndpointService //inietta l'istanza del service creata da Retrofit grazie a RemoteModule : @Provides @Singleton fun service(client: Retrofit) = client.create(EndpointService::class.java)
) : RemoteRepository {

    //utilizza l'istanza del client di retrofit (per richieste internet) fornita tramite dependecy injection (Hilt)
    /*override suspend fun downloadData(): List<Earthquake> {
        val dataInizio = getYesterdayDate() // ottengo la data di ieri con la funzione di ausilio privata
        return service.earthquakes(startTime = dataInizio).features.map { it.toDomain() }
    }*/
    override suspend fun downloadData(
        startTime: String?,
        endTime: String?,
        minMag: Double?,
        maxMag: Double?
    ): List<Earthquake> {
        val response = service.earthquakes(
            startTime = startTime ?: getYesterdayDate(),
            endTime = endTime,
            minMag = minMag,
            maxMag = maxMag
        )
        // Trasformiamo i dati remoti in oggetti di dominio (Earthquake)
        return response.features.map { it.toDomain() }
    }

    // Questa funzione calcola la data di 24 ore fa formattata per l'INGV
    private fun getYesterdayDate(): String {
        //Ottengo un'istanza del calendario con l'ora attuale
        val calendar = Calendar.getInstance()

        //Sottraggo 1 giorno
        calendar.add(Calendar.DAY_OF_YEAR, -1)

        //Definisco il formato richiesto dall'INGV
        // Nota: Locale.US è importante per assicurarsi che i numeri siano formattati in modo standard
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)

        //Restituisco la stringa formattata
        return formatter.format(calendar.time)
    }

}