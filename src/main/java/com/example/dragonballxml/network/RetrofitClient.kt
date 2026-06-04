package com.example.dragonballxml.network

import android.util.Log
import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL = "https://dragonball-api.com/api/"

    // Interceptor que imprime la respuesta cruda antes de parsear
    private val rawInterceptor = Interceptor { chain ->
        val request = chain.request()
        Log.d("API_URL", "Request URL: ${request.url}")
        val response: Response = chain.proceed(request)
        val bodyString = response.peekBody(Long.MAX_VALUE).string()
        Log.d("API_RAW", "Respuesta cruda: $bodyString")
        response
    }
    private val gson = GsonBuilder()
        .setLenient()
        .create()

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    val apiService: DragonBallApiService = retrofit.create(DragonBallApiService::class.java)
}