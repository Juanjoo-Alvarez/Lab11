package com.example.lab11

data class Location(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String
)

object LocationsDb {
    private val locations: List<Location> = listOf(
        Location(1, "Earth (C-137)", "Planet", "Dimension C-137"),
        Location(2, "Abadango", "Cluster", "Replacement Dimension"),
        Location(3, "Citadel of Ricks", "Space station", "Unknown"),
        Location(4, "Worldender's lair", "Planet", "Replacement Dimension"),
        Location(5, "Anatomy Park", "Microverse", "Dimension C-137"),
        Location(6, "Interdimensional Cable", "TV", "Unknown")
    )

    fun getAllLocations(): List<Location> {
        return locations
    }

    fun getLocationById(id: Int): Location? {
        return locations.firstOrNull { it.id == id }
    }
}