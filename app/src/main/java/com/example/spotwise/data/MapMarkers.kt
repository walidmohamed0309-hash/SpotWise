package com.example.spotwise.data

import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions

object MapMarkers {

    private val markers = mutableListOf<Marker>()

    fun addPlaces(map: MapLibreMap, places: List<Place>) {

        // Remove old markers
        markers.forEach { map.removeMarker(it) }
        markers.clear()

        // Add new markers
        places.forEach { place ->

            val latitude = place.lat ?: place.center?.lat
            val longitude = place.lon ?: place.center?.lon

            if (latitude != null && longitude != null) {

                val name = place.tags?.get("name") ?: "Study Place"

                val marker = map.addMarker(
                    MarkerOptions()
                        .position(LatLng(latitude, longitude))
                        .title(name)
                )

                markers.add(marker)
            }
        }
    }
}