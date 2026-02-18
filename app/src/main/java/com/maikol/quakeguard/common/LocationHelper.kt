package com.maikol.quakeguard.common

import android.content.Context
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import android.os.Looper

class LocationHelper(context: Context) {
    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val locationRequest = LocationRequest.Builder(0)
        .setPriority(Priority.PRIORITY_BALANCED_POWER_ACCURACY) //Non mi serve la posizione precisissima
        .build()

    //non cìè errore, questa funzione viene chiamata solo dal PermissionGate quando sono certo di aver consetito la posizione
    fun start(callback: LocationCallback) {
        fusedLocationClient.requestLocationUpdates(
            locationRequest, callback, Looper.getMainLooper() //la mandiamo al main loop dell'interfaccia
        )
    }

    fun stop(callback: LocationCallback) {
        fusedLocationClient.removeLocationUpdates(callback)
    }
}