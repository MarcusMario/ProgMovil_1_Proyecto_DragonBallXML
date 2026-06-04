package com.example.dragonballxml.repository

import android.util.Log
import com.example.dragonballxml.models.Character
import com.example.dragonballxml.models.CharactersResponse
import com.example.dragonballxml.network.RetrofitClient
import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.google.gson.Gson

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

class DragonBallRepository {

    private val api = RetrofitClient.apiService
    private val gson = Gson()

    suspend fun searchCharacter(name: String): Result<List<Character>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.searchCharacterByName(name)
                val rawString = response.body()?.string() ?: response.errorBody()?.string() ?: ""

                Log.d("API_RAW", "Respuesta cruda: $rawString")

                if (rawString.isBlank()) {
                    return@withContext Result.Error("Respuesta vacía del servidor")
                }

                val trimmed = rawString.trim()

                when {
                    // Caso 1: es un array [...]
                    trimmed.startsWith("[") -> {
                        val type = object : TypeToken<List<Character>>() {}.type
                        val list: List<Character> = gson.fromJson(trimmed, type)
                        if (list.isEmpty()) {
                            Result.Error("No se encontró el personaje \"$name\"")
                        } else {
                            Result.Success(list)
                        }
                    }
                    // Caso 2: es un objeto con items {...}
                    trimmed.startsWith("{") -> {
                        // Puede ser { items: [...] } o un objeto de error
                        try {
                            val jsonObj = gson.fromJson(trimmed, com.google.gson.JsonObject::class.java)
                            if (jsonObj.has("items")) {
                                val type = object : TypeToken<List<Character>>() {}.type
                                val list: List<Character> = gson.fromJson(jsonObj.getAsJsonArray("items"), type)
                                if (list.isEmpty()) {
                                    Result.Error("No se encontró el personaje \"$name\"")
                                } else {
                                    Result.Success(list)
                                }
                            } else {
                                Result.Error("Respuesta inesperada: $trimmed")
                            }
                        } catch (e: Exception) {
                            Result.Error("Error parseando respuesta: ${e.message}")
                        }
                    }
                    // Caso 3: es un string u otro texto
                    else -> {
                        Log.e("API_RAW", "Respuesta no es JSON: $trimmed")
                        Result.Error("El servidor respondió: $trimmed")
                    }
                }
            } catch (e: Exception) {
                Log.e("API", "Excepción: ${e.message}", e)
                Result.Error("Error: ${e.message}")
            }
        }
    }

    suspend fun getCharacterById(id: Int): Result<Character> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getCharacterById(id)
                if (response.isSuccessful && response.body() != null) {
                    Result.Success(response.body()!!)
                } else {
                    Result.Error("Personaje no encontrado: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("API", "Excepción detalle: ${e.message}", e)
                Result.Error("Error: ${e.message}")
            }
        }
    }
}