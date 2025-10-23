package com.example.lab11.data.remote

import com.google.gson.annotations.SerializedName

// Response para la lista de personajes
data class CharacterResponse(
    @SerializedName("results")
    val results: List<CharacterDto>
)

// DTO de Character
data class CharacterDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("species")
    val species: String,
    @SerializedName("gender")
    val gender: String,
    @SerializedName("image")
    val image: String
)

// Response para la lista de locations
data class LocationResponse(
    @SerializedName("results")
    val results: List<LocationDto>
)

// DTO de Location
data class LocationDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("dimension")
    val dimension: String
)