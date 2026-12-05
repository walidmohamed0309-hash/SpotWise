
package com.example.spotwise

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.spotwise.data.MapMarkers
import com.example.spotwise.data.PlaceEntity
import com.example.spotwise.data.PlaceRepository
import com.example.spotwise.data.SpotWiseDatabase
import com.example.spotwise.ui.theme.SpotwiseTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import java.io.File

private val SpotWiseGreen = ComposeColor(0xFF12372A)
private val SpotWiseGray = ComposeColor(0xFF9BA99F)
private val SpotWiseCream = ComposeColor(0xFFF5F1E8)
private val SpotWiseLime = ComposeColor(0xFFC5E86C)

class MainActivity : ComponentActivity() {

    private var mapView: MapView? = null
    private var mapLibreMap: MapLibreMap? = null
    private var userLocationMarker: Marker? = null

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var localPlaceRepository: PlaceRepository

    private var savedPlaces by mutableStateOf<List<PlaceEntity>>(emptyList())
    private var selectedCategory by mutableStateOf("All")
    private var searchQuery by mutableStateOf("")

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

        val database = SpotWiseDatabase.getDatabase(applicationContext)
        localPlaceRepository = PlaceRepository(database.placeDao())

        MapLibre.getInstance(this)

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        setContent {
            SpotwiseTheme {

                LaunchedEffect(
                    selectedCategory,
                    savedPlaces,
                    searchQuery
                ) {
                    val filteredPlaces = savedPlaces.filter { place ->

                        val matchesSearch =
                            searchQuery.isBlank() ||
                                    place.name.orEmpty().contains(
                                        searchQuery,
                                        ignoreCase = true
                                    ) ||
                                    place.category.orEmpty().contains(
                                        searchQuery,
                                        ignoreCase = true
                                    ) ||
                                    place.address.orEmpty().contains(
                                        searchQuery,
                                        ignoreCase = true
                                    )

                        matchesSearch
                    }

                    mapLibreMap?.let { map ->
                        MapMarkers.addLocalPlaces(
                            map = map,
                            places = filteredPlaces,
                            selectedCategory = selectedCategory
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {

                    // Map background
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { context ->
                            MapView(context).also { view ->

                                mapView = view
                                view.onCreate(savedInstanceState)

                                view.getMapAsync { map ->

                                    mapLibreMap = map

                                    map.setStyle(
                                        "https://tiles.openfreemap.org/styles/liberty"
                                    ) {

                                        // Set the initial camera position to Mansoura
                                        val mansouraCamera =
                                            CameraPosition.Builder()
                                                .target(LatLng(31.0409, 31.3785))
                                                .zoom(12.4)
                                                .build()

                                        map.moveCamera(
                                            CameraUpdateFactory.newCameraPosition(
                                                mansouraCamera
                                            )
                                        )

                                        // Handle place marker clicks
                                        map.setOnMarkerClickListener { marker ->

                                            val placeId =
                                                MapMarkers.getPlaceId(marker)

                                            if (placeId != null) {

                                                val intent = Intent(
                                                    this@MainActivity,
                                                    PlaceDetailsActivity::class.java
                                                )

                                                intent.putExtra("PLACE_ID", placeId)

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

                                                    fusedLocationClient.lastLocation
                                                        .addOnSuccessListener { location ->

                                                            if (location != null) {
                                                                intent.putExtra(
                                                                    "USER_LAT",
                                                                    location.latitude
                                                                )
                                                                intent.putExtra(
                                                                    "USER_LON",
                                                                    location.longitude
                                                                )
                                                            }

                                                            startActivity(intent)
                                                        }
                                                        .addOnFailureListener {
                                                            startActivity(intent)
                                                        }

                                                } else {
                                                    startActivity(intent)
                                                }

                                                true

                                            } else {
                                                false
                                            }
                                        }

                                        loadSavedPlaces()
                                    }
                                }
                            }
                        }
                    )

                    // Premium Top Section
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth(),
                        color = SpotWiseGreen,
                        shadowElevation = 8.dp,
                        shape = RoundedCornerShape(
                            bottomStart = 26.dp,
                            bottomEnd = 26.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .padding(top = 16.dp, bottom = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            // Brand Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    Text(
                                        text = "SPOTWISE",
                                        color = SpotWiseCream,
                                        fontSize = 22.sp,
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                }
                            }

                            // Search Bar
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = {
                                    searchQuery = it
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                placeholder = {
                                    Text(
                                        "Search your perfect place...",
                                        color = ComposeColor(0xFF777D76),
                                        fontSize = 11.sp
                                    )
                                },
                                leadingIcon = {
                                    Text(
                                        text = "⌕",
                                        fontSize = 22.sp,
                                        color = SpotWiseGreen
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(15.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SpotWiseLime,
                                    unfocusedBorderColor = ComposeColor.Transparent,
                                    focusedContainerColor = SpotWiseCream,
                                    unfocusedContainerColor = SpotWiseCream,
                                    cursorColor = SpotWiseGreen
                                )
                            )

                            // Category Filters
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val categories = listOf(
                                    "All",
                                    "Cafe",
                                    "Library",
                                    "Club",
                                    "Workspace"
                                )

                                categories.forEach { category ->

                                    val label = when (category) {
                                        "All" -> "All"
                                        "Cafe" -> "☕ Cafe"
                                        "Library" -> "📚 Library"
                                        "Club" -> "🏢 Club"
                                        "Workspace" -> "💻 Workspace"
                                        else -> category
                                    }

                                    FilterChip(
                                        selected = selectedCategory == category,
                                        onClick = {
                                            selectedCategory = category
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 11.sp
                                            )
                                        },
                                        shape = RoundedCornerShape(50.dp),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = SpotWiseLime,
                                            selectedLabelColor = SpotWiseGreen,
                                            containerColor = ComposeColor(0xFF294B3B),
                                            labelColor = SpotWiseCream
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selectedCategory == category,
                                            borderColor = ComposeColor(0xFF42604F),
                                            selectedBorderColor = SpotWiseLime
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Premium Current Location Button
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
                            .padding(
                                end = 18.dp,
                                bottom = 105.dp
                            )
                            .size(54.dp),
                        shape = CircleShape,
                        containerColor = SpotWiseGreen,
                        contentColor = SpotWiseCream,
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = 8.dp,
                            pressedElevation = 12.dp
                        )
                    ) {

                        // Custom location target icon
                        Canvas(
                            modifier = Modifier.size(25.dp)
                        ) {
                            val center = this.center
                            val radius = size.minDimension * 0.32f

                            drawCircle(
                                color = SpotWiseCream,
                                radius = radius,
                                center = center,
                                style = Stroke(width = 2.dp.toPx())
                            )

                            drawCircle(
                                color = SpotWiseLime,
                                radius = 3.dp.toPx(),
                                center = center
                            )

                            val lineStart = radius + 3.dp.toPx()
                            val lineEnd = size.minDimension / 2

                            drawLine(
                                color = SpotWiseCream,
                                start = androidx.compose.ui.geometry.Offset(
                                    center.x,
                                    center.y - lineStart
                                ),
                                end = androidx.compose.ui.geometry.Offset(
                                    center.x,
                                    center.y - lineEnd
                                ),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            drawLine(
                                color = SpotWiseCream,
                                start = androidx.compose.ui.geometry.Offset(
                                    center.x,
                                    center.y + lineStart
                                ),
                                end = androidx.compose.ui.geometry.Offset(
                                    center.x,
                                    center.y + lineEnd
                                ),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            drawLine(
                                color = SpotWiseCream,
                                start = androidx.compose.ui.geometry.Offset(
                                    center.x - lineStart,
                                    center.y
                                ),
                                end = androidx.compose.ui.geometry.Offset(
                                    center.x - lineEnd,
                                    center.y
                                ),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )

                            drawLine(
                                color = SpotWiseCream,
                                start = androidx.compose.ui.geometry.Offset(
                                    center.x + lineStart,
                                    center.y
                                ),
                                end = androidx.compose.ui.geometry.Offset(
                                    center.x + lineEnd,
                                    center.y
                                ),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Bottom Navigation
                    NavigationBar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                        containerColor = SpotWiseGreen,
                        contentColor = SpotWiseCream,
                        tonalElevation = 0.dp
                    ) {

                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SpotWiseGreen,
                            selectedTextColor = SpotWiseLime,
                            unselectedIconColor = SpotWiseGray,
                            unselectedTextColor = SpotWiseGray,
                            indicatorColor = SpotWiseLime
                        )

                        // Home
                        NavigationBarItem(
                            selected = true,
                            onClick = {},
                            icon = {
                                Text("⌂", fontSize = 25.sp)
                            },
                            label = {
                                Text("Home", fontSize = 11.sp)
                            },
                            colors = navColors
                        )

                        // Favorites
                        NavigationBarItem(
                            selected = false,
                            onClick = {
                                startActivity(
                                    Intent(
                                        this@MainActivity,
                                        FavoritesActivity::class.java
                                    )
                                )
                            },
                            icon = {
                                Text("♡", fontSize = 23.sp)
                            },
                            label = {
                                Text("Favorites", fontSize = 11.sp)
                            },
                            colors = navColors
                        )

                        // Profile
                        NavigationBarItem(
                            selected = false,
                            onClick = {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Profile will be available soon",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            icon = {
                                Text("♙", fontSize = 23.sp)
                            },
                            label = {
                                Text("Profile", fontSize = 11.sp)
                            },
                            colors = navColors
                        )
                    }
                }
            }
        }
    }

    // Creates the user's blue location marker
    private fun createUserLocationIcon():
            org.maplibre.android.annotations.Icon {

        val size = 100

        val bitmap = Bitmap.createBitmap(
            size,
            size,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        paint.color = Color.argb(70, 33, 150, 243)
        canvas.drawCircle(50f, 50f, 48f, paint)

        paint.color = Color.WHITE
        canvas.drawCircle(50f, 50f, 25f, paint)

        paint.color = Color.rgb(33, 150, 243)
        canvas.drawCircle(50f, 50f, 19f, paint)

        return IconFactory.getInstance(this).fromBitmap(bitmap)
    }

    private suspend fun copyPlaceImages() {
        withContext(Dispatchers.IO) {

            val places = localPlaceRepository.getAllPlaces()
            Log.d("Spotwise", "places count = ${places.size}")

            places.forEach { place ->
                if (!place.name.isNullOrBlank()) {

                    val imageFile = File(filesDir, "place_${place.id}.img")

                    if (!imageFile.exists()) {
                        assets.open("places/place_${place.id}.img").use { input ->
                            imageFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                    }

                    localPlaceRepository.updatePlace(
                        place.copy(imagePath = imageFile.absolutePath)
                    )
                }
            }
        }
    }

    // Loads saved places from Room
    private fun loadSavedPlaces() {
        lifecycleScope.launch {
            try {
                localPlaceRepository.initializeSlots()

                // Import the seeded places automatically
                localPlaceRepository.importSeedPlaces(applicationContext)
                copyPlaceImages()

                val places = localPlaceRepository.getAllPlaces()
                savedPlaces = places

                Log.d(
                    "SpotWise_ROOM",
                    "Loaded ${places.count { !it.name.isNullOrBlank() }} saved places"
                )

            } catch (e: Exception) {
                Log.e(
                    "SpotWise_ROOM",
                    "Failed to load saved places",
                    e
                )
            }
        }
    }

    // Gets the user's current location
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

        if (!fineLocation && !coarseLocation) return

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->

                if (location != null) {

                    val userLocation = LatLng(
                        location.latitude,
                        location.longitude
                    )

                    mapLibreMap?.let { map ->

                        map.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(
                                userLocation,
                                15.0
                            )
                        )

                        if (userLocationMarker == null) {

                            userLocationMarker = map.addMarker(
                                MarkerOptions()
                                    .position(userLocation)
                                    .icon(createUserLocationIcon())
                                    .title("You are here")
                            )

                        } else {
                            userLocationMarker?.position = userLocation
                        }
                    }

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

    // MapView lifecycle management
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
