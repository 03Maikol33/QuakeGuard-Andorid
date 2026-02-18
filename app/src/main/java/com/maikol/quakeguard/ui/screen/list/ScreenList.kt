package com.maikol.quakeguard.ui.screen.list

    import androidx.compose.foundation.BorderStroke
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Box
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.Bookmark
    import androidx.compose.material.icons.filled.BookmarkBorder
    import androidx.compose.material.icons.filled.IosShare
    import androidx.compose.material3.Button
    import androidx.compose.material3.ButtonDefaults
    import androidx.compose.material3.ElevatedCard
    import androidx.compose.material3.Icon
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.MaterialTheme.typography
    import androidx.compose.material3.Scaffold
    import androidx.compose.material3.SnackbarDuration
    import androidx.compose.material3.SnackbarHost
    import androidx.compose.material3.SnackbarHostState
    import androidx.compose.material3.Text
    import androidx.compose.material3.TextButton
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.remember
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.tooling.preview.Preview
    import androidx.compose.ui.unit.dp
    import androidx.hilt.navigation.compose.hiltViewModel
    import com.maikol.quakeguard.common.getFormattedTime
    import com.maikol.quakeguard.domain.model.Earthquake

    @Composable
    fun ScreenList(
        minMagnitude: Int,
        viewModel: ListViewModel = hiltViewModel(), //ci da l'istanza del nostro viewmodel
        onItemClick: (Earthquake) -> Unit = {} //lo passiamo alla main activity
    ) {
        val uiState = viewModel.uiState
        val snackbarHostState = remember { SnackbarHostState() }
        //monitoro il cambiamento del messaggio
        LaunchedEffect(uiState.userMessage) {
            uiState.userMessage?.let { msg ->
                snackbarHostState.showSnackbar(
                    message = msg,
                    actionLabel = "OK",
                    duration = SnackbarDuration.Short
                )
                viewModel.dismissMessage() // Puliamo lo stato
            }
        }

        //quando la magnitudo cambia deve ricaricare la lista
        LaunchedEffect(minMagnitude) {
            viewModel.updateMinMagnitude(minMagnitude)
        }

        Scaffold (
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent
        ) { paddingValues ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = "Ultimi terremoti",
                        style = typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Terremoti visualizzati: ${viewModel.uiState.items.size}")
                            Button(
                                onClick = { viewModel.refresh() },
                                border = BorderStroke(2.dp, Color.Black),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text("Aggiorna")
                            }
                        }
                    }
                }

                ListContent(
                    items = uiState.items,
                    bookmarkIds = uiState.bookmarkIds,
                    onBookmarkClick = { id -> viewModel.toggleBookmark(id) },
                    onItemClick = onItemClick
                )
            }
        }
    }

    @Composable //composable del contenuto della lista --> così posso vedere la preview
    private fun ListContent(
        items : List<Earthquake> = emptyList(),
        bookmarkIds: Set<String> = emptySet(),
        onBookmarkClick: (String) -> Unit = {},
        onItemClick: (Earthquake) -> Unit = {}
    ){
        if(items.isEmpty()){//se la lista è vuota
            Box(
                modifier = Modifier.fillMaxSize(), //un box a tutto schermo
                contentAlignment = Alignment.Center //contenuto centrato
            ){
                Text(text = "Nessun terremoto trovato") //testo
            }
            return
        }
        //se invece non è vuoto uso una lista DINAMICA
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(count = items.size){ index ->
                val quake = items[index]
                val idStr = quake.eventId.toString()

                ListItem(
                    place = quake.place,
                    magnitude = quake.magnitude,
                    depth = quake.depth,
                    date = quake.getFormattedTime(),
                    onItemClick = { onItemClick(quake) },
                    isBookmarked = bookmarkIds.contains(idStr),
                    onBookmarkClick = { onBookmarkClick(idStr) }
                )
            }
        }
    }

    @Preview //preview della lista
    @Composable
    private fun ListContentPreview(){
        ListContent()
    }

    @Preview
    @Composable
    private fun ListItem(
        place: String = "Luogo",
        magnitude: Double = 0.0,
        depth: Double? = 0.0,
        date: String = "30/12/3000",
        isBookmarked: Boolean = false,
        onBookmarkClick: () -> Unit = {},
        onItemClick: () -> Unit = {}
    ){
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(3.dp)
                .clickable(onClick = onItemClick )
        ) {
            ElevatedCard (
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp), // Spazio esterno tra le card
                onClick = onItemClick
            ){
                Column (
                    modifier = Modifier.padding(16.dp)
                ){
                    Text(
                        text = place,
                        modifier = Modifier.fillMaxWidth(),
                        style = typography.titleMedium
                    )
                    Text(
                        text = "Magnitudo: $magnitude Ml",
                        modifier = Modifier.fillMaxWidth(),
                        style = typography.titleSmall
                    )
                    Text(
                        text = "Profondità: ${depth ?: "Sconosciuta"} Km",
                        modifier = Modifier.fillMaxWidth(),
                        style = typography.titleSmall
                    )
                    Text(
                        text = date,
                        modifier = Modifier.fillMaxWidth(),
                        style = typography.labelSmall
                    )
                    Row (
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ){
                        TextButton(onClick = onBookmarkClick) {
                            Icon(
                                imageVector = if(isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Salva",
                                tint = Color.Black,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                            )
                        }
                        TextButton(onClick = {}) {
                            Icon(
                                imageVector = Icons.Default.IosShare,
                                contentDescription = "Salva",
                                tint = Color.Black,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }