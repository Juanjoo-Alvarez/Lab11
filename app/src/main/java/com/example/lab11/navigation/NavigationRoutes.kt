package com.example.lab11.navigation

import kotlinx.serialization.Serializable

// Rutas principales
@Serializable
object SplashRoute

@Serializable
object LoginRoute

@Serializable
object MainRoute

// Bottom Navigation Graphs
@Serializable
object CharactersGraph

@Serializable
object LocationsGraph

@Serializable
object ProfileGraph

@Serializable
object ProfileRoute

// Characters Routes
@Serializable
object CharactersListRoute

@Serializable
data class CharacterDetailRoute(val characterId: Int)

// Locations Routes
@Serializable
object LocationsListRoute

@Serializable
data class LocationDetailRoute(val locationId: Int)