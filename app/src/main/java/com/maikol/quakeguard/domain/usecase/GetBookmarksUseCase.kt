package com.maikol.quakeguard.domain.usecase

import com.maikol.quakeguard.domain.model.Earthquake
import com.maikol.quakeguard.domain.repositories.BookmarksRepository
import com.maikol.quakeguard.domain.repositories.LocalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import com.maikol.quakeguard.common.Result

class GetBookmarksUseCase @Inject constructor(
    private val bookmarksRepository: BookmarksRepository,
    private val localRepository: LocalRepository
) {
    operator fun invoke(): Flow<Result<List<Earthquake>>> = flow {
        emit(Result.Loading(message = "Caricamento dei dati..."))
        bookmarksRepository.getBookmarksIds().collect { ids ->
            // Convertiamo le stringhe del DataStore in Long per il database
            val longIds = ids.mapNotNull { it.toLongOrNull() }
            val bookmarkedQuakes = localRepository.getByIds(longIds)
            emit(Result.Success(bookmarkedQuakes))
        }
    }
}