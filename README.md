# QuakeGuard 🌍

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-blue.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack_Compose-Material3-green.svg)](https://developer.android.com/jetpack/compose)
[![Hilt](https://img.shields.io/badge/Dagger_Hilt-Dependency_Injection-orange.svg)](https://dagger.dev/hilt/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**QuakeGuard** è un'applicazione Android nativa progettata per il monitoraggio sismico in tempo reale sul territorio italiano. L'app utilizza i dati ufficiali forniti dalle API dell'**INGV** (Istituto Nazionale di Geofisica e Vulcanologia) per offrire informazioni precise, tempestive e dettagliate.

## ✨ Funzionalità

- **Monitoraggio Real-time**: Visualizzazione degli ultimi eventi sismici con aggiornamenti costanti.
- **Mappa Interattiva**: Integrazione con Google Maps per localizzare l'epicentro, la profondità e l'intensità di ogni scossa.
- **Ricerca Avanzata**: Filtri personalizzabili per intervallo di date, magnitudo minima e massima.
- **Sistema di Segnalibri**: Possibilità di salvare eventi sismici d'interesse in un database locale per la consultazione offline.
- **Feedback Visivo**: UI moderna basata su Material 3 con temi dinamici e notifiche di stato.

## 🛠 Tech Stack

- **Linguaggio**: [Kotlin](https://kotlinlang.org/) + Coroutines & Flow per la gestione asincrona dei flussi di dati.
- **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Dichiarativa, Material 3).
- **Architettura**: Clean Architecture con pattern MVVM (Model-View-ViewModel).
- **Dependency Injection**: [Hilt (Dagger)](https://dagger.dev/hilt/).
- **Networking**: [Retrofit 2](https://square.github.io/retrofit/) + OkHttp per le chiamate API REST.
- **Database**: [Room](https://developer.android.com/training/data-storage/room) per la persistenza dei dati dei terremoti.
- **Local Storage**: [Preferences DataStore](https://developer.android.com/topic/libraries/architecture/datastore) per la gestione degli ID dei segnalibri.
- **Maps**: Google Maps SDK for Android.

## 🏗️ Architettura

Il progetto segue i principi della **Clean Architecture**, suddiviso in tre layer principali:

1.  **Data Layer**: Implementazione dei Repository, sorgenti dati (Retrofit Service e Room DAO) e Mapper.
2.  **Domain Layer**: Logica di business pura, contenente i Modelli di dominio e gli Use Cases (Interactors).
3.  **UI Layer**: ViewModels e componenti UI (Composable functions) che osservano lo stato.

## 🚀 Installazione e Configurazione

Per compilare ed eseguire il progetto localmente, segui questi passaggi:

### 1. Clonare la repository
```bash
git clone [https://github.com/03Maikol33/QuakeGuard-Andorid.git](https://github.com/03Maikol33/QuakeGuard-Andorid.git)
