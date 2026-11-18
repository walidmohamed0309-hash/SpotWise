package com.example.spotwise

import android.content.Intent
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.spotwise.data.PlaceEntity
import com.example.spotwise.data.SpotWiseDatabase
import com.example.spotwise.ui.theme.SpotwiseTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val Background = Color(0xFFF8F8F3)
private val DarGreen = Color(0xFF12372A)
private val LimeGreen = Color(0xFFC5E86C)
private val MainText = Color(0xFF17251E)
private val SecondaryText = Color(0xFF7A877F)

class PlaceDetailsActivity : ComponentActivity() {

    private var place by mutableStateOf<PlaceEntity?>(null)
    private var isLoading by mutableStateOf(true)

    private val database by lazy {
        SpotWiseDatabase.getDatabase(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val placeId = intent.getIntExtra("PLACE_ID", -1)

        if (placeId == -1) {
            finish()
            return
        }

        lifecycleScope.launch {
            try {
                place = withContext(Dispatchers.IO) {
                    database.placeDao().getPlaceById(placeId)
                }
            } catch (e: Exception) {
                place = null
            } finally {
                isLoading = false
            }
        }

        setContent {
            SpotwiseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background
                ) {
                    when {
                        isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = DarkGreen
                                )
                            }
                        }

                        place == null -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Place not found",
                                        color = MainText,
                                        fontSize = 20.sp
                                    )

                                    TextButton(
                                        onClick = { finish() }
                                    ) {
                                        Text(
                                            "Go Back",
                                            color = DarkGreen
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            PlaceDetailsContent(
                                place = place!!,
                                distance = calculateDistance(place!!),
                                onBackClick = { finish() },
                                onDirectionsClick = {
                                    openGoogleMaps(place!!)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun calculateDistance(place: PlaceEntity): String {

        val userLatitude = intent.getDoubleExtra("USER_LAT", -1.0)
        val userLongitude = intent.getDoubleExtra("USER_LON", -1.0)

        val placeLatitude = place.latitude
        val placeLongitude = place.longitude

        if (
            userLatitude == -1.0 ||
            userLongitude == -1.0 ||
            placeLatitude == null ||
            placeLongitude == null
        ) {
            return "Location unavailable"
        }

        val results = FloatArray(1)

        Location.distanceBetween(
            userLatitude,
            userLongitude,
            placeLatitude,
            placeLongitude,
            results
        )

        val distanceInMeters = results[0]

        return if (distanceInMeters < 1000) {
            "${distanceInMeters.toInt()} m"
        } else {
            String.format(
                Locale.getDefault(),
                "%.1f km",
                distanceInMeters / 1000
            )
        }
    }

    private fun openGoogleMaps(place: PlaceEntity) {

        val latitude = place.latitude ?: return
        val longitude = place.longitude ?: return

        val uri = Uri.parse(
            "google.navigation:q=$latitude,$longitude&mode=d"
        )

        val mapsIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }

        try {
            startActivity(mapsIntent)
        } catch (e: Exception) {

            val browserUri = Uri.parse(
                "https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude"
            )

            startActivity(
                Intent(Intent.ACTION_VIEW, browserUri)
            )
        }
    }
}

@Composable
private fun PlaceDetailsContent(
    place: PlaceEntity,
    distance: String,
    onBackClick: () -> Unit,
    onDirectionsClick: () -> Unit
) {

    val bitmap = remember(place.imagePath) {
        place.imagePath?.let { path ->
            BitmapFactory.decodeFile(path)?.asImageBitmap()
        }
    }

    Scaffold(
        containerColor = Background,

        bottomBar = {
            Surface(
                color = Background,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = onDirectionsClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 14.dp
                        )
                        .height(58.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkGreen
                    )
                ) {
                    Text(
                        text = "↗  Get Directions",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {

            // Main place image

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .clip(
                        RoundedCornerShape(
                            bottomStart = 30.dp,
                            bottomEnd = 30.dp
                        )
                    )
                    .background(DarkGreen)
            ) {

                if (bitmap != null) {

                    Image(
                        bitmap = bitmap,
                        contentDescription = "Place photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                } else {

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📍",
                            fontSize = 55.sp
                        )

                        Text(
                            text = "SPOTWISE",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp
                        )
                    }
                }

                // Back button

                Surface(
                    onClick = onBackClick,
                    modifier = Modifier
                        .padding(20.dp)
                        .size(46.dp)
                        .align(Alignment.TopStart),
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "‹",
                            fontSize = 34.sp,
                            color = Color.White
                        )
                    }
                }

                // Image label

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp),
                    shape = RoundedCornerShape(50.dp),
                    color = DarkGreen.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = "SPOTWISE PLACE",
                        modifier = Modifier.padding(
                            horizontal = 15.dp,
                            vertical = 9.dp
                        ),
                        color = LimeGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 23.dp)
            ) {

                Spacer(modifier = Modifier.height(25.dp))

                // Place name

                Text(
                    text = place.name ?: "Unknown Place",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainText,
                    lineHeight = 38.sp
                )

                Spacer(modifier = Modifier.height(13.dp))

                // Category

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = Color(0xFFE8EEDC)
                ) {
                    Text(
                        text = place.category ?: "Study Place",
                        modifier = Modifier.padding(
                            horizontal = 15.dp,
                            vertical = 8.dp
                        ),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkGreen
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Location

                Text(
                    text = "LOCATION",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryText,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(13.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "📍",
                        fontSize = 23.sp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Address",
                            fontSize = 12.sp,
                            color = SecondaryText
                        )

                        Text(
                            text = place.address
                                ?: "Address not available",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MainText,
                            lineHeight = 22.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Distance

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "🚶",
                        fontSize = 23.sp
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Distance from you",
                            fontSize = 12.sp,
                            color = SecondaryText
                        )

                        Text(
                            text = distance,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // About section

                Text(
                    text = "ABOUT THIS PLACE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryText,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(13.dp))

                Text(
                    text = place.description
                        ?: "No description available for this place.",
                    fontSize = 15.sp,
                    lineHeight = 26.sp,
                    color = MainText
                )

                Spacer(modifier = Modifier.height(35.dp))

            }
        }
    }
}