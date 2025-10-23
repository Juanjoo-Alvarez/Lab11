package com.example.lab11.data.repository

import com.example.lab11.data.local.Character
import com.example.lab11.CharacterDb
import com.example.lab11.data.local.CharacterDao
import com.example.lab11.data.local.CharacterEntity
import com.example.lab11.data.remote.CharacterDto
import com.example.lab11.data.remote.RetrofitInstance

class CharacterRepository(private val characterDao: CharacterDao) {

    // Sincronización inicial desde CharacterDb (backup local)
    suspend fun syncCharacters() {
        val characters = CharacterDb.getAllCharacters()
        val entities = characters.map { character ->
            CharacterEntity(
                id = character.id,
                name = character.name,
                status = character.status,
                species = character.species,
                gender = character.gender,
                image = character.image
            )
        }
        characterDao.insertAll(entities)
    }

    // Obtener personajes: Offline First Pattern
    suspend fun getAllCharacters(): List<Character> {
        // 1. Intentar obtener de Room primero
        val localCharacters = characterDao.getAllCharacters()

        return if (localCharacters.isNotEmpty()) {
            // Si hay datos locales, retornarlos
            localCharacters.map { entity ->
                Character(
                    id = entity.id,
                    name = entity.name,
                    status = entity.status,
                    species = entity.species,
                    gender = entity.gender,
                    image = entity.image
                )
            }
        } else {
            // 2. Si no hay datos locales, llamar al API
            try {
                val response = RetrofitInstance.api.getCharacters()
                val characters = response.results

                // 3. Mapear DTOs a Entities y guardar en Room
                val entities = characters.map { dto ->
                    CharacterEntity(
                        id = dto.id,
                        name = dto.name,
                        status = dto.status,
                        species = dto.species,
                        gender = dto.gender,
                        image = dto.image
                    )
                }
                characterDao.insertAll(entities)

                // 4. Retornar los personajes
                entities.map { entity ->
                    Character(
                        id = entity.id,
                        name = entity.name,
                        status = entity.status,
                        species = entity.species,
                        gender = entity.gender,
                        image = entity.image
                    )
                }
            } catch (e: Exception) {
                // Si falla el API, retornar lista vacía o lanzar excepción
                e.printStackTrace()
                emptyList()
            }
        }
    }

    // Obtener personaje por ID desde Room
    suspend fun getCharacterById(id: Int): Character? {
        return characterDao.getCharacterById(id)?.let { entity ->
            Character(
                id = entity.id,
                name = entity.name,
                status = entity.status,
                species = entity.species,
                gender = entity.gender,
                image = entity.image
            )
        }
    }
}