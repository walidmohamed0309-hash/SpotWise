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

private val Background = Color(0xFFF8FAF7)
private val DarkGreen = Color(0xFF12372A)
private val LimeGreen = Color(0xFFC5E86C)
private val MainText = Color(0xFF17251E)
private val SecondaryText = Color(0xFF7A877F)
private val LightGreen = Color(0xFFEAF1E7)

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
                        isLoading -> Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = DarkGreen)
                        }

                        place == null -> Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Place not found", color = MainText)
                                TextButton(onClick = { finish() }) {
                                    Text("Go Back", color = DarkGreen)
                                }
                            }
                        }

                        else -> {
                            val currentPlace = place!!

                            PlaceDetailsContent(
                                place = currentPlace,
                                distance = calculateDistance(currentPlace),
                                onBackClick = { finish() },
                                onShareClick = {
                                    val shareIntent =
                                        Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "${currentPlace.name}\n${currentPlace.address ?: ""}"
                                            )
                                        }

                                    startActivity(
                                        Intent.createChooser(
                                            shareIntent,
                                            "Share place"
                                        )
                                    )
                                },
                                onDirectionsClick = {
                                    openGoogleMaps(currentPlace)
                                },
                                onFavoriteClick = {
                                    togglePlaceFavorite(currentPlace.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun togglePlaceFavorite(placeId: Int) {
        lifecycleScope.launch {
            try {
                val updatedPlace = withContext(Dispatchers.IO) {
                    database.placeDao().toggleFavorite(placeId)
                    database.placeDao().getPlaceById(placeId)
                }

                place = updatedPlace

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun calculateDistance(place: PlaceEntity): String {
        val userLat = intent.getDoubleExtra("USER_LAT", -1.0)
        val userLon = intent.getDoubleExtra("USER_LON", -1.0)

        val lat = place.latitude
        val lon = place.longitude

        if (userLat == -1.0 || userLon == -1.0 || lat == null || lon == null) {
            return "Location unavailable"
        }

        val results = FloatArray(1)
        Location.distanceBetween(userLat, userLon, lat, lon, results)

        return if (results[0] < 1000) {
            "${results[0].toInt()} m"
        } else {
            String.format(
                Locale.getDefault(),
                "%.1f km",
                results[0] / 1000
            )
        }
    }

    private fun openGoogleMaps(place: PlaceEntity) {
        val lat = place.latitude ?: return
        val lon = place.longitude ?: return

        val uri = Uri.parse("google.navigation:q=$lat,$lon&mode=d")

        val mapsIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }

        try {
            startActivity(mapsIntent)
        } catch (e: Exception) {
            val browserUri = Uri.parse(
                "https://www.google.com/maps/dir/?api=1&destination=$lat,$lon"
            )

            startActivity(Intent(Intent.ACTION_VIEW, browserUri))
        }
    }
}

@Composable
private fun PlaceDetailsContent(
    place: PlaceEntity,
    distance: String,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    onDirectionsClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val bitmap = remember(place.imagePath) {
        place.imagePath?.let {
            BitmapFactory.decodeFile(it)?.asImageBitmap()
        }
    }

    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            Surface(
                color = Background,
                shadowElevation = 10.dp
            ) {
                Button(
                    onClick = onDirectionsClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(58.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkGreen
                    )
                ) {
                    Text(
                        "↗  Get Directions",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // Hero image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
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
                        Text("📍", fontSize = 55.sp)

                        Text(
                            "SPOTWISE",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CircleAction("‹", onBackClick)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircleAction("↗", onShareClick)

                        CircleAction(
                            if (place.isFavorite) "♥" else "♡",
                            onFavoriteClick
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp),
                    shape = RoundedCornerShape(50.dp),
                    color = DarkGreen.copy(alpha = 0.88f)
                ) {
                    Text(
                        "SPOTWISE PLACE",
                        modifier = Modifier.padding(
                            horizontal = 15.dp,
                            vertical = 9.dp
                        ),
                        color = LimeGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(Modifier.height(23.dp))

                Text(
                    place.name ?: "Unknown Place",
                    fontSize = 28.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainText
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        "★ 4.7",
                        color = DarkGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text("•", color = SecondaryText)

                    Text(
                        "1.2k reviews",
                        color = SecondaryText,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.weight(1f))

                    Surface(
                        color = LightGreen,
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            "● Open Now",
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 7.dp
                            ),
                            color = DarkGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(17.dp))

                Surface(
                    color = LightGreen,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        place.category ?: "Place",
                        modifier = Modifier.padding(
                            horizontal = 14.dp,
                            vertical = 8.dp
                        ),
                        color = DarkGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Information cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    InfoCard(
                        modifier = Modifier.weight(1f),
                        icon = "◷",
                        title = "WORKING DAYS",
                        value = "Daily"
                    )

                    InfoCard(
                        modifier = Modifier.weight(1f),
                        icon = "✓",
                        title = "MEMBERSHIP",
                        value = "Not Required"
                    )

                    InfoCard(
                        modifier = Modifier.weight(1f),
                        icon = "₤",
                        title = "STARTING BUDGET",
                        value = "100 EGP+"
                    )
                }

                Spacer(Modifier.height(28.dp))

                SectionTitle("LOCATION")

                Spacer(Modifier.height(13.dp))

                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📍", fontSize = 24.sp)

                            Spacer(Modifier.width(12.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Address",
                                    color = SecondaryText,
                                    fontSize = 12.sp
                                )

                                Text(
                                    place.address ?: "Address not available",
                                    color = MainText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 21.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🚶", fontSize = 23.sp)

                            Spacer(Modifier.width(12.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Distance from you",
                                    color = SecondaryText,
                                    fontSize = 12.sp
                                )

                                Text(
                                    distance,
                                    color = DarkGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(27.dp))

                SectionTitle("ABOUT THIS PLACE")

                Spacer(Modifier.height(12.dp))

                val description = place.description
                    ?: "No description available for this place."

                Text(
                    text = if (expanded || description.length <= 120) {
                        description
                    } else {
                        description.take(120).trimEnd() + "..."
                    },
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    color = MainText
                )

                if (description.length > 120) {
                    TextButton(
                        onClick = { expanded = !expanded },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            if (expanded) "Read Less ↑" else "Read More ↓",
                            color = DarkGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(25.dp))
            }
        }
    }
}

@Composable
private fun CircleAction(
    symbol: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 3.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                symbol,
                fontSize = 25.sp,
                color = DarkGreen,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun InfoCard(
    modifier: Modifier = Modifier,
    icon: String,
    title: String,
    value: String
) {
    Surface(
        modifier = modifier.height(112.dp),
        color = Color.White,
        shape = RoundedCornerShape(17.dp),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                icon,
                color = DarkGreen,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(7.dp))

            Text(
                title,
                color = SecondaryText,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 11.sp
            )

            Spacer(Modifier.height(4.dp))

            Text(
                value,
                color = MainText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = SecondaryText,
        letterSpacing = 1.5.sp
    )
}