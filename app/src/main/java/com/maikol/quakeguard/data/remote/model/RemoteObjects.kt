package com.maikol.quakeguard.data.remote.model
//tutti i model sono nello stesso file, Kotlin permette di farlo al contrario di Java

//risposta dell'api
/*
{
  "type": "FeatureCollection",
  "features": [
    {
      "type": "Feature",
      "properties": {
        "eventId": 863301,
        "originId": 5900411,
        "time": "2012-05-29T23:58:58.770000",
        "author": "REMO-INGV",
        "magType": "ML",
        "mag": 2.1,
        "magAuthor": "--",
        "type": "earthquake",
        "place": "3 km E San Possidonio (MO)",
        "version": 1000,
        "geojson_creationTime": "2026-01-30T16:33:55"
      },
      "geometry": {
        "type": "Point",
        "coordinates": [11.0305, 44.8797, 8.1]
      }
    },
    {
      "type": "Feature",
      "properties": {
        "eventId": 863291,
        "originId": 5900401,
        "time": "2012-05-29T23:58:43.190000",
        "author": "REMO-INGV",
        "magType": "ML",
        "mag": 2.9,
        "magAuthor": "--",
        "type": "earthquake",
        "place": "1 km E Novi di Modena (MO)",
        "version": 1000,
        "geojson_creationTime": "2026-01-30T16:33:55"
      },
      "geometry": {
        "type": "Point",
        "coordinates": [10.9168, 44.8993, 5.5]
      }
    },
    {
      "type": "Feature",
      "properties": {
        "eventId": 863211,
        "originId": 5900391,
        "time": "2012-05-29T23:57:05.840000",
        "author": "REMO-INGV",
        "magType": "ML",
        "mag": 2,
        "magAuthor": "--",
        "type": "earthquake",
        "place": "4 km SW San Possidonio (MO)",
        "version": 1000,
        "geojson_creationTime": "2026-01-30T16:33:55"
      },
      "geometry": {
        "type": "Point",
        "coordinates": [10.9793, 44.8588, 4.2]
      }
    }
  ]
}
 */

// oggetto response
data class RemoteEarthquakeResponse(
    val type: String,
    val features: List<RemoteFeature> //lista di terremoti
)

// singolo elemento della lista
data class RemoteFeature(
    val type: String,
    val properties: RemoteProperties,
    val geometry: RemoteGeometry
)

// dettagli del terremoto
data class RemoteProperties(
    val eventId: Long,
    val time: String,
    val mag: Double,
    val place: String,
    val magType: String
)

// coordinate del terremoto
data class RemoteGeometry(
    val type: String,
    val coordinates: List<Double>
    // Nota: coordinates è una lista: [0]=Longitudine, [1]=Latitudine, [2]=Profondità
)
