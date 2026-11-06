package com.example.spotwise.data

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface OverpassService {

    @FormUrlEncoded
    @POST("interpreter")
    suspend fun getPlaces(
        @Field("data") query: String
    ): PlaceResponse
}