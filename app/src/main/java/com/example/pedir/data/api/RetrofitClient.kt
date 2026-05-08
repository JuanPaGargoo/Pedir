package com.example.pedir.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Puerto 5001 para esta app (diferente al IMC que usa 5000)
    private const val BASE_URL = "http://10.0.2.2:5001/"

    val apiService: PedirApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PedirApiService::class.java)
    }
}
