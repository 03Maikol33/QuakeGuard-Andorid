package com.maikol.quakeguard.domain.repositories

import com.maikol.quakeguard.domain.model.Earthquake

//si occupa di gestire le richieste all'API e scaricare i dati

interface RemoteRepository {

    suspend fun downloadData(
        startTime: String? = null,
        endTime: String? = null,
        minMag: Double? = null,
        maxMag: Double? = null
    ): List<Earthquake>
    //suspend: viene gestita su un'altra coroutine, non blocca tutta l'app

}