package com.maikol.quakeguard.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "earthquakes")
data class EarthquakeEntity(
    @PrimaryKey val id : Long,
    val time: String,
    val magnitude: Double,
    val place: String,
    val latitude: Double,
    val longitude: Double,
    val depth: Double?,
    val isBookmark: Boolean = false //di default non è un bookmark ma fa parte del fedd recente
)
