package com.maikol.quakeguard.ui.screen.map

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


data class MapUiState(
    val items: List<Earthquake> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    var location: LatLng? = null,
    var minMagnitude: Int = 0 //magnitudo minima
)
//opzioni che puoi fare dall'interfaccia, la location viene data solo quando l'interfaccia della mappa è visibile
sealed class MapUiEvent{
    data object  StartLocation : MapUiEvent()
    data object  StopLocation : MapUiEvent()
}

@HiltViewModel //per injection di istanze
class MapViewModel @Inject constructor(
    private val getEarthquakesUseCase: GetEarthquakesUseCase,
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
        load(minMagnitude = 0)
    }

    //aggiorno la magnitudo minima
    fun updateMinMagnitude(newMag: Int) {
        uiState = uiState.copy(minMagnitude = newMag)
        load(newMag) // Ricarichiamo i dati applicando il nuovo filtro
    }

    fun onEvent(event: MapUiEvent) { //quando arriva un evento dall'interfaccia
        when (event) {
            is MapUiEvent.StartLocation -> locationHelper.start(locationCallback) //se l'evento è di start
            is MapUiEvent.StopLocation -> locationHelper.stop(locationCallback)
        }
    }

    private fun load(minMagnitude:Int){//li deve caricare sia da db che da remoto
        viewModelScope.launch { //nel data layer gli ho detto di andare sulla coroutine di i/o
            getEarthquakesUseCase(minMagnitude).collect {
                uiState = when(it) {
                    is Result.Loading -> uiState.copy(isLoading = true)
                    is Result.Success -> uiState.copy(items = it.data, isLoading = false)
                    is Result.Error -> uiState.copy(error = it.message, isLoading = false)
                }
            }
        }

    }

}