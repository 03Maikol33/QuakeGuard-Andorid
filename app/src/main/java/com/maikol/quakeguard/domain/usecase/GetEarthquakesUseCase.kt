package com.maikol.quakeguard.domain.usecase

import com.maikol.quakeguard.common.Result
import com.maikol.quakeguard.domain.repositories.LocalRepository
import com.maikol.quakeguard.domain.repositories.RemoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import com.maikol.quakeguard.domain.model.Earthquake

class GetEarthquakesUseCase @Inject constructor(
    private val remoteRepository: RemoteRepository,
    private val localRepository: LocalRepository
){
    operator fun invoke(minMagnitude: Int): Flow<Result<List<Earthquake>>> = flow { // flusso perchè voglio monitorare il caricamento dei dati

        emit(Result.Loading("Caricamento in corso..."))

        runCatching {
            /*
            var localData = localRepository.getAll(minMagnitude)
            if (localData.isEmpty()) {
                val remoteData = remoteRepository.downloadData()//OTTENGO I DATI REMOTI
                localRepository.save(remoteData)//SALVO I DATI REMOTI

                localData = localRepository.getAll(minMagnitude)//OTTENGO I DATI LOCALI AGGIORNATI
            }*/
            val remoteData = remoteRepository.downloadData()//OTTENGO I DATI REMOTI
            localRepository.saveFeed(remoteData)
        }.onFailure {
            emit(Result.Error(it.message ?: "Errore sconosciuto"))
        }

        val localData = localRepository.getAll(minMagnitude)
        if (localData.isEmpty()) {
            emit(Result.Error("Nessun dato offline disponibile"))
        }else{
            emit(Result.Success(localData))
        }
    }
}