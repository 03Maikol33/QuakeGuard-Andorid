package com.maikol.quakeguard.domain.usecase

import com.maikol.quakeguard.domain.repositories.BookmarksRepository
import com.maikol.quakeguard.domain.repositories.LocalRepository
import javax.inject.Inject

class ToggleBookmarkUseCase @Inject constructor(
    private val repository: BookmarksRepository,
    private val localRepository: LocalRepository
) {
    suspend operator fun invoke(id: String) = repository.toggleBookmark(id)

}