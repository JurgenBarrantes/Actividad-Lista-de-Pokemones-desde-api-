package com.example.listapokemon.services

import com.example.listapokemon.entities.PokemonListApiResponse
import retrofit2.http.GET

interface ApiService {
    @GET("pokemon")
    suspend fun getPokemons(): PokemonListApiResponse
}
