package com.example.lab11.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import com.example.lab11.data.repository.LocationRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class LocationViewModel(
    private val locationRepository: LocationRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Estado para la lista de ubicaciones
    private val _locationsListState = MutableStateFlow(LocationsListState())
    val locationsListState: StateFlow<LocationsListState> = _locationsListState.asStateFlow()

    // Estado para el detalle de ubicación
    private val _locationDetailState = MutableStateFlow(LocationDetailState())
    val locationDetailState: StateFlow<LocationDetailState> = _locationDetailState.asStateFlow()

    fun loadLocations() {
        viewModelScope.launch {
            _locationsListState.value = LocationsListState(isLoading = true)

            // Simular delay de 4 segundos
            delay(4000)

            // Generar número aleatorio de 1 a 10
            val randomNumber = Random.nextInt(1, 11)

            if (randomNumber % 2 == 0) {
                // Número par - mostrar datos
                val locations = locationRepository.getAllLocations()
                _locationsListState.value = LocationsListState(
                    isLoading = false,
                    data = locations,
                    hasError = false
                )
            } else {
                // Número impar - mostrar error
                _locationsListState.value = LocationsListState(
                    isLoading = false,
                    data = emptyList(),
                    hasError = true
                )
            }
        }
    }

    fun loadLocationById(locationId: Int) {
        viewModelScope.launch {
            _locationDetailState.value = LocationDetailState(isLoading = true)

            // Simular delay de 2 segundos
            delay(2000)

            // Generar número aleatorio de 1 a 10
            val randomNumber = Random.nextInt(1, 11)

            if (randomNumber % 2 == 0) {
                // Número par - mostrar datos
                val location = locationRepository.getLocationById(locationId)
                _locationDetailState.value = LocationDetailState(
                    isLoading = false,
                    data = location,
                    hasError = false
                )
            } else {
                // Número impar - mostrar error
                _locationDetailState.value = LocationDetailState(
                    isLoading = false,
                    data = null,
                    hasError = true
                )
            }
        }
    }

    fun retryLoadLocations() {
        loadLocations()
    }

    fun retryLoadLocationDetail(locationId: Int) {
        loadLocationById(locationId)
    }
}

class LocationViewModelFactory(
    private val locationRepository: LocationRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val savedStateHandle = extras.createSavedStateHandle()
        if (modelClass.isAssignableFrom(LocationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LocationViewModel(locationRepository, savedStateHandle) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}