package com.example.spotwise.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object OverpassApi {

    private const val BASE_URL =
        "https://maps.mail.ru/osm/tools/overpass/api/"

    val service: OverpassService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OverpassService::class.java)
    }
}