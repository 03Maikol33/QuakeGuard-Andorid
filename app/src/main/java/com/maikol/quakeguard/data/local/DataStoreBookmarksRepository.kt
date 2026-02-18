package com.maikol.quakeguard.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.maikol.quakeguard.domain.repositories.BookmarksRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// Estensione per delegare la creazione del DataStore
private val Context.dataStore by preferencesDataStore(name = "bookmarks_prefs")

class DataStoreBookmarksRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : BookmarksRepository {

    private val BOOKMARKS_KEY = stringSetPreferencesKey("bookmark_earthquake_ids")

    override fun getBookmarksIds(): Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[BOOKMARKS_KEY] ?: emptySet()
        }

    override suspend fun toggleBookmark(id: String) {
        context.dataStore.edit { preferences ->
            val currentIds = preferences[BOOKMARKS_KEY] ?: emptySet()
            val newIds = currentIds.toMutableSet()

            if (newIds.contains(id)) {
                newIds.remove(id)
            } else {
                newIds.add(id)
            }

            preferences[BOOKMARKS_KEY] = newIds
        }
    }
}