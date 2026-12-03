
package com.example.spotwise.data

import android.util.Log
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions

object MapMarkers {

    // Stores markers and their corresponding place IDs
    private val localMarkers = mutableMapOf<Marker, Int>()

    fun addLocalPlaces(
        map: MapLibreMap,
        places: List<PlaceEntity>,
        selectedCategory: String = "All"
    ) {

        // Remove previous place markers
        localMarkers.keys.forEach { marker ->
            map.removeMarker(marker)
        }

        localMarkers.clear()

        // Filter places by category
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
        Log.d("Spotwise", "filtered = ${filteredPlaces.size}")
        filteredPlaces.forEach { place ->
            Log.d("Spotwise", "${place.name} lat=${place.latitude} lng=${place.longitude}")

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

                localMarkers[marker] = place.id
            }
        }
    }

    // Returns the place ID associated with a marker
    fun getPlaceId(marker: Marker): Int? {
        return localMarkers[marker]
    }
}