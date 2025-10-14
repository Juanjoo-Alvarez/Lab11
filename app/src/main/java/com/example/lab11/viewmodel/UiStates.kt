package com.example.lab11.viewmodel

import com.example.lab11.data.local.Character
import com.example.lab11.Location

// Estado para la lista de personajes
data class CharactersListState(
    val isLoading: Boolean = true,
    val data: List<Character> = emptyList(),
    val hasError: Boolean = false
)

// Estado para el detalle de un personaje
data class CharacterDetailState(
    val isLoading: Boolean = true,
    val data: Character? = null,
    val hasError: Boolean = false
)

// Estado para la lista de ubicaciones
data class LocationsListState(
    val isLoading: Boolean = true,
    val data: List<Location> = emptyList(),
    val hasError: Boolean = false
)

// Estado para el detalle de una ubicación
data class LocationDetailState(
    val isLoading: Boolean = true,
    val data: Location? = null,
    val hasError: Boolean = false
)