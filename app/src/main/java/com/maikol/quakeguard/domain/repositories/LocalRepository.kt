package com.maikol.quakeguard.domain.repositories

import com.maikol.quakeguard.domain.model.Earthquake

interface LocalRepository {

    suspend fun saveFeed(data: List<Earthquake>)
    suspend fun saveAsBookmark(quake: Earthquake)
    suspend fun getAll(minMagnitude: Int): List<Earthquake>
    suspend fun save(data: List<Earthquake>)
    suspend fun clear()

    suspend fun getByIds(ids: List<Long>): List<Earthquake>

}