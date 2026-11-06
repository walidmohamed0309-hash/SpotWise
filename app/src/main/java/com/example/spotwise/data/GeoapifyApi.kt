package com.example.spotwise.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object GeoapifyApi {

    private const val BASE_URL = "https://api.geoapify.com/"

    val service: GeoapifyService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeoapifyService::class.java)
    }
}