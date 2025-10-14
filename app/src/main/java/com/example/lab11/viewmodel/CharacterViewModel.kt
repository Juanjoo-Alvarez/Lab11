package com.example.lab11.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewModelScope
import com.example.lab11.data.repository.CharacterRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class CharacterViewModel(
    private val characterRepository: CharacterRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Estado para la lista de personajes
    private val _charactersListState = MutableStateFlow(CharactersListState())
    val charactersListState: StateFlow<CharactersListState> = _charactersListState.asStateFlow()

    // Estado para el detalle de personaje
    private val _characterDetailState = MutableStateFlow(CharacterDetailState())
    val characterDetailState: StateFlow<CharacterDetailState> = _characterDetailState.asStateFlow()

    fun loadCharacters() {
        viewModelScope.launch {
            _charactersListState.value = CharactersListState(isLoading = true)

            // Simular delay de 4 segundos
            delay(4000)

            // Generar número aleatorio de 1 a 10
            val randomNumber = Random.nextInt(1, 11)

            if (randomNumber % 2 == 0) {
                // Número par - mostrar datos
                val characters = characterRepository.getAllCharacters()
                _charactersListState.value = CharactersListState(
                    isLoading = false,
                    data = characters,
                    hasError = false
                )
            } else {
                // Número impar - mostrar error
                _charactersListState.value = CharactersListState(
                    isLoading = false,
                    data = emptyList(),
                    hasError = true
                )
            }
        }
    }

    fun loadCharacterById(characterId: Int) {
        viewModelScope.launch {
            _characterDetailState.value = CharacterDetailState(isLoading = true)

            // Simular delay de 2 segundos
            delay(2000)

            // Generar número aleatorio de 1 a 10
            val randomNumber = Random.nextInt(1, 11)

            if (randomNumber % 2 == 0) {
                // Número par - mostrar datos
                val character = characterRepository.getCharacterById(characterId)
                _characterDetailState.value = CharacterDetailState(
                    isLoading = false,
                    data = character,
                    hasError = false
                )
            } else {
                // Número impar - mostrar error
                _characterDetailState.value = CharacterDetailState(
                    isLoading = false,
                    data = null,
                    hasError = true
                )
            }
        }
    }

    fun retryLoadCharacters() {
        loadCharacters()
    }

    fun retryLoadCharacterDetail(characterId: Int) {
        loadCharacterById(characterId)
    }
}

class CharacterViewModelFactory(
    private val characterRepository: CharacterRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val savedStateHandle = extras.createSavedStateHandle()
        if (modelClass.isAssignableFrom(CharacterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CharacterViewModel(characterRepository, savedStateHandle) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}