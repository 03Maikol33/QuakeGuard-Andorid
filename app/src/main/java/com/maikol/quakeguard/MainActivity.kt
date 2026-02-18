package com.maikol.quakeguard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.maikol.quakeguard.domain.model.Earthquake
import com.maikol.quakeguard.ui.screen.detail.ScreenDetail
import com.maikol.quakeguard.ui.screen.list.ScreenList
import androidx.hilt.navigation.compose.hiltViewModel
import com.maikol.quakeguard.ui.MainViewModel
import com.maikol.quakeguard.ui.screen.bookmarks.ScreenBookmarks
import com.maikol.quakeguard.ui.screen.map.ScreenMap
import com.maikol.quakeguard.ui.screen.search.ScreenSearch
import com.maikol.quakeguard.ui.theme.QuakeGuardTheme
import dagger.hilt.android.AndroidEntryPoint

//schermata iniziale (è datata object perché non ha parametri in ingresso, altrimenti data class)
data object ListScreen

//mappa
data object MapScreen

//dettagli
data class DetailScreen(val earthquake: Earthquake) // è una data class perché dobbiamo passargli il terremoto specifico

data object BookmarksScreen
data object SearchScreen

//impostazioni
//data object SettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuakeGuardTheme {
                val options = listOf(0, 2, 4) //valori variabili di magnitudo
                val viewModel: MainViewModel = hiltViewModel() //viewModel della lista
                val uiState = viewModel.uiState
                var backStack = remember { mutableStateListOf<Any>(ListScreen) } //imposto la ListScreen come schermata iniziale

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    //barra superiore
                    topBar = {
                        TopAppBar(
                            title = { Text("QuakeGuard.it") },
                            actions = {
                                SingleChoiceSegmentedButtonRow(
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    options.forEachIndexed { index, label ->
                                        SegmentedButton(
                                            shape = SegmentedButtonDefaults.itemShape(
                                                index = index,
                                                count = options.size
                                            ),
                                            onClick = { viewModel.updateMinMagnitude(label) },
                                            selected = uiState.minMagnitude == label,
                                            label = { Text(label.toString()) }
                                        )
                                    }
                                }
                            }
                        )
                    },
                    //barra di navigazione inferiore
                    bottomBar = { //barra inferiore di navigazione
                        NavigationBar{ //al massimo 5 elementi nella bottom bar
                            NavigationBarItem(
                                selected = backStack.last() == ListScreen, //sarà evidenziato il pulsante ListScreen se l'oggetto corrente della lista è priprio quella sezione
                                onClick = {
                                    if(backStack.lastOrNull() != ListScreen)
                                        backStack.add(ListScreen)
                                },
                                icon = {
                                    Icon(Icons.Default.List, contentDescription = "Icona schermata lista")
                                },
                                label = { Text("Lista") }
                            )

                            NavigationBarItem(
                                selected = backStack.last() == MapScreen,
                                onClick = {
                                    if(backStack.lastOrNull() != MapScreen)
                                        backStack.add(MapScreen)
                                },
                                icon = {
                                    Icon(Icons.Default.Place, contentDescription = "Icona schermata mappa")
                                },
                                label = { Text("Mappa") }
                            )

                            NavigationBarItem(
                                selected = backStack.last() == BookmarksScreen,
                                onClick = {
                                    if(backStack.lastOrNull() != BookmarksScreen)
                                        backStack.add(BookmarksScreen)
                                },
                                icon = {
                                    Icon(Icons.Default.Bookmarks, contentDescription = "Icona schermata segnalibri")
                                },
                                label = { Text("Segnalibri") }
                            )

                            NavigationBarItem(
                                selected = backStack.last() == SearchScreen,
                                onClick = {
                                    if(backStack.lastOrNull() != SearchScreen)
                                        backStack.add(SearchScreen)
                                },
                                icon = {
                                    Icon(Icons.Default.Search, contentDescription = "Icona schermata cerca")
                                },
                                label = { Text("Cerca") }
                            )
                        }
                    }
                ) { innerPadding ->
                    //navigazione dell'app
                    //navbar
                    NavDisplay(
                        modifier = Modifier.padding(innerPadding),
                        //dobbiamo anche definire lo stack delle schermate per cambiare pagina
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() }, //quando vado indietro rimuovo una schermata dallo stack
                        entryProvider = entryProvider {
                            entry<ListScreen> {
                                ScreenList(
                                    minMagnitude = uiState.minMagnitude,
                                    onItemClick = {
                                        backStack.add(DetailScreen(it))
                                    }
                                )
                            } //se la entry è ListScreen visualizza il suo composable
                            entry<MapScreen> {
                                ScreenMap(
                                    minMagnitude = uiState.minMagnitude,
                                    onItemClick = {
                                        backStack.add(DetailScreen(it))
                                    }
                                )
                            } //...
                            entry<DetailScreen> {
                                val earthquake = it.earthquake
                                ScreenDetail(earthquake)
                            }
                            entry<BookmarksScreen> {
                                ScreenBookmarks(
                                    onItemClick = {
                                        backStack.add(DetailScreen(it))
                                    }
                                )
                            }
                            entry<SearchScreen> {
                                ScreenSearch(
                                    onItemClick = {
                                        backStack.add(DetailScreen(it))
                                    }
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
