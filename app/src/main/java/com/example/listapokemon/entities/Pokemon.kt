package com.example.listapokemon.entities

import com.google.gson.annotations.SerializedName

data class Pokemon (val name: String, val url: String) {
}

data class PokemonListApiResponse(
    @SerializedName("count")
    val count: Int,

    @SerializedName("next")
    val next: String?, // El '?' indica que puede ser null, como en el JSON de ejemplo

    @SerializedName("previous")
    val previous: String?, // El '?' indica que puede ser null

    @SerializedName("results")
    val results: List<Pokemon> // Aquí usamos tu clase Pokemon existente
)
