package com.example.lab11

import com.example.lab11.data.local.Character

object CharacterDb {
    private val characters: List<Character> = listOf(
        Character(
            1,
            "Ricardo Sanchez",
            "Alive",
            "Human",
            "Male",
            "https://rickandmortyapi.com/api/character/avatar/1.jpeg"
        ),
        Character(
            2,
            "Morty Smith",
            "Alive",
            "Human",
            "Male",
            "https://rickandmortyapi.com/api/character/avatar/2.jpeg"
        ),
        Character(
            3,
            "Summer Smith",
            "Alive",
            "Human",
            "Female",
            "https://rickandmortyapi.com/api/character/avatar/3.jpeg"
        ),
        Character(
            4,
            "Beth Smith",
            "Alive",
            "Human",
            "Female",
            "https://rickandmortyapi.com/api/character/avatar/4.jpeg"
        ),
        Character(
            5,
            "Jerry Smith",
            "Alive",
            "Human",
            "Male",
            "https://rickandmortyapi.com/api/character/avatar/5.jpeg"
        ),
        Character(
            6,
            "Abadango Cluster Princess",
            "Alive",
            "Alien",
            "Female",
            "https://rickandmortyapi.com/api/character/avatar/6.jpeg"
        ),
    )

    fun getAllCharacters(): List<Character> {
        return characters
    }

    fun getCharacterById(id: Int): Character? {
        return characters.firstOrNull { it.id == id }
    }
}