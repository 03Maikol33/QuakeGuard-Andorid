package com.maikol.quakeguard.ui.screen.detail

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import com.google.android.gms.maps.model.LatLng
import com.maikol.quakeguard.common.LocationHelper
import com.maikol.quakeguard.domain.model.Earthquake
import com.maikol.quakeguard.domain.usecase.GetEarthquakesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.maikol.quakeguard.common.Result
import com.maikol.quakeguard.ui.screen.map.MapUiEvent


data class MapUiState(
    var location: LatLng? = null,
    val isLoading: Boolean = false
)
//opzioni che puoi fare dall'interfaccia, la location viene data solo quando l'interfaccia della mappa è visibile
/*sealed class MapUiEvent{
    data object  StartLocation : MapUiEvent()
    data object  StopLocation : MapUiEvent()
}*/

@HiltViewModel //per injection di istanze
class DetailViewModel @Inject constructor(
    private val locationHelper: LocationHelper
) : ViewModel() {

    var uiState  by mutableStateOf(MapUiState())
        private set

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult){
            var location = result.lastLocation ?: return //se non c'è la posizione mi fermo qui

            uiState = uiState.copy(location = LatLng(location.latitude, location.longitude))
        }
    }

    init{
        //nulla
    }

    fun onEvent(event: MapUiEvent) { //quando arriva un evento dall'interfaccia
        when (event) {
            is MapUiEvent.StartLocation -> locationHelper.start(locationCallback) //se l'evento è di start
            is MapUiEvent.StopLocation -> locationHelper.stop(locationCallback)
        }
    }

}