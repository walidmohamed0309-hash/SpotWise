package com.example.spotwise.data

data class PlaceResponse(
    val elements: List<Place>
)

data class Place(
    val id: Long,
    val lat: Double? = null,
    val lon: Double? = null,
    val center: Center? = null,
    val tags: Map<String, String>? = null
)

data class Center(
    val lat: Double,
    val lon: Double
)