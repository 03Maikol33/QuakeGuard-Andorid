package com.maikol.quakeguard.domain.model
//model di un terremoto
/*
Solo i dati che effettivamente mi interessano per l'app
 */
data class Earthquake (
    val eventId: Long, //vengono mappati con lo stesso id univoco fornito dall'API
    val time: String,
    val magnitude: Double,
    val place: String,
    val latitude: Double,
    val longitude: Double,
    val depth: Double?
)