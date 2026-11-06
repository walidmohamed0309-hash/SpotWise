package com.example.spotwise.data

import retrofit2.http.GET
import retrofit2.http.Query

interface GeoapifyService {

    @GET("v2/places")
    suspend fun getPlaces(
        @Query("categories") categories: String,
        @Query("filter") filter: String,
        @Query("limit") limit: Int = 100,
        @Query("lang") language: String = "en",
        @Query("apiKey") apiKey: String
    ): GeoapifyResponse
}

data class GeoapifyResponse(
    val features: List<GeoapifyFeature>
)

data class GeoapifyFeature(
    val properties: GeoapifyProperties
)

data class GeoapifyProperties(
    val place_id: String?,
    val name: String?,
    val lat: Double?,
    val lon: Double?,
    val categories: List<String>?
)