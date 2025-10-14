package com.example.lab11.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab11.data.repository.CharacterRepository
import com.example.lab11.data.repository.LocationRepository
import com.example.lab11.data.repository.UserPreferencesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userPrefsRepository: UserPreferencesRepository,
    private val characterRepository: CharacterRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _nameInput = MutableStateFlow("")
    val nameInput: StateFlow<String> = _nameInput.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val userName = userPrefsRepository.userNameFlow

    fun onNameChange(newName: String) {
        _nameInput.value = newName
    }

    fun login(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true

            // Guardar el nombre en DataStore
            userPrefsRepository.saveUserName(_nameInput.value)

            // Sincronizar datos (con delay de 4 segundos)
            delay(4000)
            characterRepository.syncCharacters()
            locationRepository.syncLocations()

            _isLoading.value = false
            onSuccess()
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            userPrefsRepository.clearUserName()
            onSuccess()
        }
    }
}

class LoginViewModelFactory(
    private val userPrefsRepository: UserPreferencesRepository,
    private val characterRepository: CharacterRepository,
    private val locationRepository: LocationRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(userPrefsRepository, characterRepository, locationRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}