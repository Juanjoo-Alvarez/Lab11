package com.example.lab11.data.repository

import com.example.lab11.Location
import com.example.lab11.LocationsDb
import com.example.lab11.data.local.LocationDao
import com.example.lab11.data.local.LocationEntity
import com.example.lab11.data.remote.RetrofitInstance

class LocationRepository(private val locationDao: LocationDao) {

    // Sincronización inicial desde LocationsDb (backup local)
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

    // Obtener locations: Offline First Pattern
    suspend fun getAllLocations(): List<Location> {
        // 1. Intentar obtener de Room primero
        val localLocations = locationDao.getAllLocations()

        return if (localLocations.isNotEmpty()) {
            // Si hay datos locales, retornarlos
            localLocations.map { entity ->
                Location(
                    id = entity.id,
                    name = entity.name,
                    type = entity.type,
                    dimension = entity.dimension
                )
            }
        } else {
            // 2. Si no hay datos locales, llamar al API
            try {
                val response = RetrofitInstance.api.getLocations()
                val locations = response.results

                // 3. Mapear DTOs a Entities y guardar en Room
                val entities = locations.map { dto ->
                    LocationEntity(
                        id = dto.id,
                        name = dto.name,
                        type = dto.type,
                        dimension = dto.dimension
                    )
                }
                locationDao.insertAll(entities)

                // 4. Retornar las locations
                entities.map { entity ->
                    Location(
                        id = entity.id,
                        name = entity.name,
                        type = entity.type,
                        dimension = entity.dimension
                    )
                }
            } catch (e: Exception) {
                // Si falla el API, retornar lista vacía
                e.printStackTrace()
                emptyList()
            }
        }
    }

    // Obtener location por ID desde Room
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