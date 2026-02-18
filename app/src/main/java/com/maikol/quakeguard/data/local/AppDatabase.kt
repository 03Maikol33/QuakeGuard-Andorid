package com.maikol.quakeguard.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.maikol.quakeguard.data.local.entities.EarthquakeEntity

@Database(entities = [EarthquakeEntity::class], version = 1) //NOTA: la version serve per migrare il database quando cambia lo schema [Rimanere a versione 1]
abstract class AppDatabase : RoomDatabase() { //astratta perchè dobbiamo implementarlo con RoomDatabase
    abstract fun earthquakeDao(): EarthquakeDao
}
