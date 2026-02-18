package com.maikol.quakeguard.domain.repositories

import kotlinx.coroutines.flow.Flow

interface BookmarksRepository {
    fun getBookmarksIds(): Flow<Set<String>>
    suspend fun toggleBookmark(id: String)
}