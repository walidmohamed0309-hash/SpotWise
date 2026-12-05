
package com.example.spotwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.spotwise.data.SpotWiseDatabase
import com.example.spotwise.data.PlaceEntity
import com.example.spotwise.ui.theme.SpotwiseTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesActivity : ComponentActivity() {

    private val favorites = mutableStateOf<List<PlaceEntity>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        loadFavorites()

        setContent {
            SpotwiseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF5F1E8)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "♡ Favorites",
                            fontSize = 28.sp,
                            color = Color(0xFF12372A)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        if (favorites.value.isEmpty()) {
                            Text(
                                text = "No favorite places yet.",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(favorites.value) { place ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color.White
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp)
                                        ) {
                                            Text(
                                                text = place.name.orEmpty(),
                                                fontSize = 18.sp,
                                                color = Color(0xFF12372A)
                                            )

                                            Spacer(modifier = Modifier.height(5.dp))

                                            Text(
                                                text = place.category.orEmpty(),
                                                color = Color.Gray
                                            )

                                            Text(
                                                text = place.address.orEmpty(),
                                                color = Color.Gray,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun loadFavorites() {
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    SpotWiseDatabase.getDatabase(applicationContext)
                        .placeDao()
                        .getFavoritePlaces()
                }

                favorites.value = result

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}