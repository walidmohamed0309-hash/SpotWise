package com.example.spotwise

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.spotwise.ui.theme.SpotwiseTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView

class MainActivity : ComponentActivity() {

    private var mapView: MapView? = null
    private var mapLibreMap: MapLibreMap? = null

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Check the result after asking for location permission
    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                getUserLocation()
            } else {
                Toast.makeText(
                    this,
                    "Location permission denied",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize MapLibre
        MapLibre.getInstance(this)

        // Initialize the location provider
        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        setContent {
            SpotwiseTheme {

                // Box allows us to put the button over the map
                Box(modifier = Modifier.fillMaxSize()) {

                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->

                            MapView(context).also { view ->
                                mapView = view

                                view.onCreate(savedInstanceState)

                                view.getMapAsync { map ->

                                    mapLibreMap = map

                                    // Load the map style
                                    map.setStyle(
                                        "https://tiles.openfreemap.org/styles/liberty"
                                    )

                                    // Show Egypt when the app starts
                                    map.cameraPosition =
                                        CameraPosition.Builder()
                                            .target(LatLng(26.8206, 30.8025))
                                            .zoom(5.5)
                                            .build()
                                }
                            }
                        }
                    )

                    // Button to find the user's current location
                    FloatingActionButton(
                        onClick = {

                            val fineLocation =
                                ContextCompat.checkSelfPermission(
                                    this@MainActivity,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED

                            val coarseLocation =
                                ContextCompat.checkSelfPermission(
                                    this@MainActivity,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED

                            if (fineLocation || coarseLocation) {
                                getUserLocation()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(20.dp)
                    ) {
                        Text("📍")
                    }
                }
            }
        }
    }

    // Get the last known location of the user
    private fun getUserLocation() {

        val fineLocation =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation =
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (!fineLocation && !coarseLocation) {
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->

                if (location != null) {

                    val userLocation = LatLng(
                        location.latitude,
                        location.longitude
                    )

                    // Move the camera to the user's location
                    mapLibreMap?.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(
                            userLocation,
                            15.0
                        )
                    )

                } else {
                    Toast.makeText(
                        this,
                        "Location not available. Try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Could not get your location",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    override fun onStart() {
        super.onStart()
        mapView?.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
    }

    override fun onPause() {
        mapView?.onPause()
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
        mapView?.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView?.onLowMemory()
    }

    override fun onDestroy() {
        mapView?.onDestroy()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView?.onSaveInstanceState(outState)
    }
}