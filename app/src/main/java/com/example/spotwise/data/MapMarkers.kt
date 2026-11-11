package com.example.spotwise.data

import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions

object MapMarkers {

    // Stores markers for places displayed on the map
    private val localMarkers = mutableListOf<Marker>()

    // Adds places to the map based on the selected category
    fun addLocalPlaces(
        map: MapLibreMap,
        places: List<PlaceEntity>,
        selectedCategory: String = "All"
    ) {

        // Remove previous place markers before adding new ones
        localMarkers.forEach { marker ->
            map.removeMarker(marker)
        }
        localMarkers.clear()

        // Filter places by category, or show all places
        val filteredPlaces = if (selectedCategory.equals("All", ignoreCase = true)) {
            places
        } else {
            places.filter { place ->
                place.category?.trim()?.equals(
                    selectedCategory,
                    ignoreCase = true
                ) == true
            }
        }

        // Add valid places to the map
        filteredPlaces.forEach { place ->

            val latitude = place.latitude
            val longitude = place.longitude

            if (
                !place.name.isNullOrBlank() &&
                latitude != null &&
                longitude != null
            ) {

                val marker = map.addMarker(
                    MarkerOptions()
                        .position(LatLng(latitude, longitude))
                        .title(place.name)
                        .snippet(place.category ?: "Study Place")
                )

                localMarkers.add(marker)
            }
        }
    }
}