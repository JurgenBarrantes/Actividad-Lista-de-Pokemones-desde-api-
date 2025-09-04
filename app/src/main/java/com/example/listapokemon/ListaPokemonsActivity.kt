package com.example.listapokemon

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.listapokemon.entities.Pokemon
import com.example.listapokemon.entities.PokemonListApiResponse
import com.example.listapokemon.services.ApiService
import com.example.listapokemon.ui.theme.ListaPokemonTheme
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


class ListaPokemonsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()



        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY}
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")//
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val apiService = retrofit.create(ApiService::class.java)

        setContent {
            ListaPokemonTheme {

                var pokemons by remember { mutableStateOf(listOf<Pokemon>()) }
                var hasError by remember { mutableStateOf(false) }
                var isLoading by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    try {
                        hasError = false
                        // isLoading = true // Ya está inicializado
                        Log.d("MAIN_APP", "Iniciando carga de pokemons...")

                        // 1. Obtener la respuesta completa de la API
                        val apiResponse: PokemonListApiResponse = apiService.getPokemons()

                        // 2. Extraer la lista de Pokemon del campo 'results'
                        pokemons = apiResponse.results // <--- CAMBIO CLAVE AQUÍ

                        Log.i("MAIN_APP", "Pokemons cargados: ${pokemons.size}")
                        if (pokemons.isEmpty()) {
                            Log.w("MAIN_APP", "La lista de pokemons está vacía después de la llamada.")
                        }
                    } catch (e: Exception) {
                        hasError = true
                        Log.e("MAIN_APP", "Error al cargar pokemons: ${e.message}", e)
                    } finally {
                        isLoading = false
                        Log.d("MAIN_APP", "Carga de pokemons finalizada. isLoading: $isLoading, hasError: $hasError")
                    }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier
                        .padding(innerPadding)
                        .padding(8.dp)) {
                        if (isLoading) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        } else {
                            if (!hasError) {
                                Column {
                                    Button(
                                        onClick = {
                                            pokemons += Pokemon("Pikachu de prueba", "urlprueva")
                                            Log.i("MAIN_APP", "Pokemons: ${pokemons.size}")
                                        },
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    ) {
                                        Text(text = "Añadir Pokemon")
                                    }
                                    LazyColumn {
                                        items(pokemons) { pokemon ->
                                            val context = LocalContext.current
                                            Card(
                                                modifier = Modifier.fillMaxWidth()
                                                    .padding(vertical = 10.dp, horizontal = 4.dp)
                                                    .clickable {
                                                        Toast.makeText(
                                                            context,
                                                            "Seleccionó: ${pokemon.name}",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    },
                                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                            ) {
                                                Column (modifier = Modifier.padding(8.dp)){
                                                    Text(
                                                        text = pokemon.name,
                                                        modifier = Modifier.padding(4.dp)
                                                    )
                                                    Text(
                                                        text = pokemon.url,
                                                        modifier = Modifier.padding(4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text(text = "Ocurrió un error al cargar los datos")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting2(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview2() {
    ListaPokemonTheme {
        Greeting2("Android")
    }
}