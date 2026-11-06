package com.example.spotwise.data

import android.util.Log

class PlacesRepository {

    suspend fun getPlaces(
        latitude: Double,
        longitude: Double,
        radius: Int = 50000
    ): List<Place> {

        val response = GeoapifyApi.service.getPlaces(
            categories = "catering.cafe,education.library,education.university,leisure.park",
            filter = "circle:$longitude,$latitude,$radius",
            limit = 100,
            apiKey = GeoapifyConfig.API_KEY
        )

        Log.d(
            "SpotWise_API",
            "Geoapify returned ${response.features.size} features"
        )

        return response.features.mapIndexedNotNull { index, feature ->
            val properties = feature.properties

            if (properties.lat == null || properties.lon == null) {
                return@mapIndexedNotNull null
            }

            Place(
                id = properties.place_id?.hashCode()?.toLong()
                    ?: index.toLong(),
                lat = properties.lat,
                lon = properties.lon,
                tags = mapOf(
                    "name" to (properties.name ?: "Study Place")
                )
            )
        }
    }
}