package com.example.lab11.data.repository

import com.example.lab11.Location
import com.example.lab11.LocationsDb
import com.example.lab11.data.local.LocationDao
import com.example.lab11.data.local.LocationEntity

class LocationRepository(private val locationDao: LocationDao) {

    suspend fun syncLocations() {
        val locations = LocationsDb.getAllLocations()
        val entities = locations.map { location ->
            LocationEntity(
                id = location.id,
                name = location.name,
                type = location.type,
                dimension = location.dimension
            )
        }
        locationDao.insertAll(entities)
    }

    suspend fun getAllLocations(): List<Location> {
        return locationDao.getAllLocations().map { entity ->
            Location(
                id = entity.id,
                name = entity.name,
                type = entity.type,
                dimension = entity.dimension
            )
        }
    }

    suspend fun getLocationById(id: Int): Location? {
        return locationDao.getLocationById(id)?.let { entity ->
            Location(
                id = entity.id,
                name = entity.name,
                type = entity.type,
                dimension = entity.dimension
            )
        }
    }
}