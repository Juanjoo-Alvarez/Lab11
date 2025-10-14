package com.example.lab11.data.repository


import com.example.lab11.data.local.Character
import com.example.lab11.CharacterDb
import com.example.lab11.data.local.CharacterDao
import com.example.lab11.data.local.CharacterEntity

class CharacterRepository(private val characterDao: CharacterDao) {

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

    suspend fun getAllCharacters(): List<Character> {
        return characterDao.getAllCharacters().map { entity ->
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