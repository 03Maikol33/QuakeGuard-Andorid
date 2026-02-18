package com.maikol.quakeguard.domain.usecase

import com.maikol.quakeguard.common.Result
import com.maikol.quakeguard.domain.model.Earthquake
import com.maikol.quakeguard.domain.repositories.RemoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class SearchEarthquakesUseCase @Inject constructor(
    private val remoteRepository: RemoteRepository
) {
    operator fun invoke(
        minMagnitude: Double,
        maxMagnitude: Double,
        startDate: Long?,
        endDate: Long?
    ): Flow<Result<List<Earthquake>>> = flow {

        emit(Result.Loading("Ricerca in corso..."))

        runCatching {
            // Conversione date per l'API INGV
            val startStr = formatDateForApi(startDate)
            val endStr = formatDateForApi(endDate)

            // Chiamata diretta al repository remoto con i parametri
            val results = remoteRepository.downloadData(
                startTime = startStr,
                endTime = endStr,
                minMag = minMagnitude,
                maxMag = maxMagnitude
            )

            emit(Result.Success(results))
        }.onFailure {
            emit(Result.Error(it.message ?: "Errore nella ricerca remota"))
        }
    }

    private fun formatDateForApi(millis: Long?): String? {
        if (millis == null) return null
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date(millis))
    }
}