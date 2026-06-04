package com.example.dragonballxml.network

import com.example.dragonballxml.models.Character
import com.example.dragonballxml.models.CharactersResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface DragonBallApiService {

    @GET("characters")
    suspend fun getCharacters(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<CharactersResponse>

    // Recibe ResponseBody crudo para manejarlo manualmente
    @GET("characters")
    suspend fun searchCharacterByName(
        @Query("name") name: String
    ): Response<ResponseBody>

    @GET("characters/{id}")
    suspend fun getCharacterById(
        @Path("id") id: Int
    ): Response<Character>
}