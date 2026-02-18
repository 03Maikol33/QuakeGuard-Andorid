package com.maikol.quakeguard.data.local

import com.maikol.quakeguard.data.local.entities.EarthquakeEntity
import com.maikol.quakeguard.domain.model.Earthquake
import com.maikol.quakeguard.domain.repositories.LocalRepository
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject


private fun Earthquake.toEntity(isBookmark: Boolean = false) = EarthquakeEntity(
    id = eventId,
    time = time,
    magnitude = magnitude,
    place = place,
    latitude = latitude,
    longitude = longitude,
    depth = depth,
    isBookmark = isBookmark
)

private fun EarthquakeEntity.toDomain() = Earthquake(
    eventId = id,
    time = time,
    magnitude = magnitude,
    place = place,
    latitude = latitude,
    longitude = longitude,
    depth = depth
)

class RoomLocalRepository @Inject constructor(
    private val earthquakeDao: EarthquakeDao
): LocalRepository {

    override suspend fun saveFeed(data: List<Earthquake>) {
        with(Dispatchers.IO) {
            earthquakeDao.clearFeed()
            // Usiamo il parametro della funzione toEntity
            earthquakeDao.insert(data.map { it.toEntity(isBookmark = false) })
        }
    }

    override suspend fun saveAsBookmark(quake: Earthquake) {
        with(Dispatchers.IO) {
            earthquakeDao.insert(listOf(quake.toEntity(isBookmark = true)))
        }
    }

    override suspend fun save(data: List<Earthquake>) {
        with(Dispatchers.IO) { // lo mando nella coroutine di i/o direttamente dal datalayer (qui)
            //clear()
            earthquakeDao.insert(data.map { it.toEntity() })
        }
    }

    override suspend fun getAll(minMagnitude: Int): List<Earthquake> {
        return earthquakeDao.getAll(minMagnitude).map { it.toDomain() }
    }

    override suspend fun clear() {
        earthquakeDao.clear()
    }

    override suspend fun getByIds(ids: List<Long>): List<Earthquake> {
        return earthquakeDao.getByIds(ids).map { it.toDomain() }
    }
}