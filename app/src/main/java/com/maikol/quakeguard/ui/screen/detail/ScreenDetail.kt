package com.maikol.quakeguard.ui.screen.detail

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.maikol.quakeguard.common.getFormattedTime
import com.maikol.quakeguard.domain.model.Earthquake
import com.maikol.quakeguard.ui.common.PermissionGate
import com.maikol.quakeguard.ui.common.getColorForMagnitude
import com.maikol.quakeguard.ui.common.getDescriptorFromVector
import com.maikol.quakeguard.ui.screen.map.MapUiEvent
import com.maikol.quakeguard.R

@Composable
fun ScreenDetail(
    earthquake: Earthquake,
    viewModel: DetailViewModel = hiltViewModel() //iniettiamo il view model
) {

    var mapType by remember { mutableStateOf(MapType.NORMAL) }

    var showMapTypeMenu by remember { mutableStateOf(false) }
    val uiState = viewModel.uiState
    //posizionare la mappa sulla posizione del terremoto
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(earthquake.latitude, earthquake.longitude),
            10f // Zoom adeguato per vedere l'area
        )
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = earthquake.place,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Magnitudo: " + earthquake.magnitude + " Ml",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "Profondità: " + earthquake.depth + " Km",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = earthquake.getFormattedTime(),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState, // posizione dela camera sulla mappa,
                properties = MapProperties(mapType = mapType)
            ) {
                val context = LocalContext.current
                val quakeColor = getColorForMagnitude(earthquake.magnitude)
                val quakeIcon = remember(quakeColor) {
                    getDescriptorFromVector(
                        context = context,
                        vectorResId = R.drawable.ic_pin,
                        color = quakeColor
                    )
                }
                Marker(
                    state = rememberUpdatedMarkerState(
                        LatLng(
                            earthquake.latitude,
                            earthquake.longitude
                        )
                    ),
                    title = earthquake.place,
                    icon = quakeIcon,
                    snippet = "Magnitudo: " + earthquake.magnitude.toString() + " Ml",
                )
                PermissionGate(
                    permission = listOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                ) {

                    val localLifecycle = LocalLifecycleOwner.current
                    //DisposableEffect(localLifecycle.lifecycle.currentState) {
                    DisposableEffect(localLifecycle) {
                        val observer = LifecycleEventObserver { _, event ->
                            when (event) {
                                Lifecycle.Event.ON_RESUME -> viewModel.onEvent(MapUiEvent.StartLocation) //quando apro la schermata
                                Lifecycle.Event.ON_PAUSE -> viewModel.onEvent(MapUiEvent.StopLocation) //quando cambio schermata
                                else -> {}
                            }
                        }
                        localLifecycle.lifecycle.addObserver(observer)

                        onDispose {
                            localLifecycle.lifecycle.removeObserver(observer)
                        }
                    }
                    uiState.location?.let {
                        //significa che lo la mia posizione
                        Marker(
                            state = rememberUpdatedMarkerState(it),
                            title = "La tua posizione",
                            icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                FloatingActionButton(
                    onClick = { showMapTypeMenu = true },
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Layers, contentDescription = "Cambia Mappa")
                }

                DropdownMenu(
                    expanded = showMapTypeMenu,
                    onDismissRequest = { showMapTypeMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Normale") },
                        onClick = { mapType = MapType.NORMAL; showMapTypeMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Satellite") },
                        onClick = { mapType = MapType.SATELLITE; showMapTypeMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Ibrida") },
                        onClick = { mapType = MapType.HYBRID; showMapTypeMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text("Terreno") },
                        onClick = { mapType = MapType.TERRAIN; showMapTypeMenu = false }
                    )
                }
            }
        }
    }
}