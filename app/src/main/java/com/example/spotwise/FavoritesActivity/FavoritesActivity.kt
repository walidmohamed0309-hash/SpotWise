package com.example.spotwise

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.spotwise.data.PlaceEntity
import com.example.spotwise.data.SpotWiseDatabase
import com.example.spotwise.ui.theme.SpotwiseTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalContext

private val FavBg = Color(0xFFF1F8F4)
private val FavGreen = Color(0xFF0D4A38)
private val FavMuted = Color(0xFF4F6B5F)
private val FavTint = Color(0xFFBFE8D6)
private val FavPill = Color(0xFFE3F1EA)
private val FavFont = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

// بيحفظ أرقام الأماكن المفضلة على الجهاز
object FavoritesStore {
    private fun prefs(c: Context) =
        c.getSharedPreferences("spotwise_favorites", Context.MODE_PRIVATE)

    private fun read(c: Context): Set<String> =
        prefs(c).getStringSet("ids", emptySet()) ?: emptySet()

    fun getIds(c: Context): List<Int> = read(c).mapNotNull { it.toIntOrNull() }.sorted()

    fun isFavorite(c: Context, id: Int): Boolean = read(c).contains(id.toString())

    fun toggle(c: Context, id: Int): Boolean {
        val set = read(c).toMutableSet()
        val added = set.add(id.toString())
        if (!added) set.remove(id.toString())
        prefs(c).edit().putStringSet("ids", set).apply()
        return added
    }

    fun remove(c: Context, id: Int) {
        val set = read(c).toMutableSet()
        set.remove(id.toString())
        prefs(c).edit().putStringSet("ids", set).apply()
    }
}

class FavoritesActivity : ComponentActivity() {

    private var places by mutableStateOf<List<PlaceEntity>>(emptyList())
    private var isLoading by mutableStateOf(true)

    private val database by lazy { SpotWiseDatabase.getDatabase(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SpotwiseTheme {
                FavoritesScreen(
                    places = places,
                    isLoading = isLoading,
                    onBack = { finish() },
                    onOpenPlace = { place -> openDetails(place) },
                    onRemove = { place ->
                        FavoritesStore.remove(applicationContext, place.id)
                        places = places.filter { it.id != place.id }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        lifecycleScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                FavoritesStore.getIds(applicationContext).mapNotNull { id ->
                    try {
                        database.placeDao().getPlaceById(id)
                    } catch (e: Exception) {
                        null
                    }
                }
            }
            places = loaded
            isLoading = false
        }
    }

    private fun openDetails(place: PlaceEntity) {
        val intent = Intent(this, PlaceDetailsActivity::class.java)
        intent.putExtra("PLACE_ID", place.id)
        startActivity(intent)
    }
}

@Composable
private fun FavoritesScreen(

    places: List<PlaceEntity>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onOpenPlace: (PlaceEntity) -> Unit,
    onRemove: (PlaceEntity) -> Unit
) {
    val filters = listOf("All", "Cafe", "Club", "Workspace")

    val context = LocalContext.current

    var selected by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val shown = places.filter { place ->

        val matchesCategory =
            selected == "All" ||
                    (place.category ?: "").trim()
                        .equals(selected.trim(), ignoreCase = true)

        val query = searchQuery.trim()

        val matchesSearch =
            query.isEmpty() ||
                    place.name.orEmpty().contains(query, ignoreCase = true) ||
                    place.category.orEmpty().contains(query, ignoreCase = true) ||
                    place.address.orEmpty().contains(query, ignoreCase = true)

        matchesCategory && matchesSearch
    }

    Column(Modifier.fillMaxSize().background(FavBg)) {

        Row(
            modifier = Modifier.statusBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("‹", fontSize = 28.sp, color = FavGreen, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Favorites", fontFamily = FavFont, fontWeight = FontWeight.Bold,
                    fontSize = 28.sp, color = FavGreen)
                Text("${places.size} saved places", fontFamily = FavFont,
                    fontSize = 14.sp, color = FavMuted)
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            filters.forEach { f ->
                val on = f == selected
                Surface(
                    onClick = { selected = f },
                    shape = RoundedCornerShape(50.dp),
                    color = if (on) FavGreen else Color.White
                ) {
                    Text(
                        f,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        fontFamily = FavFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                        color = if (on) Color.White else FavGreen
                    )
                }
            }
        }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            placeholder = {
                Text("Search your favorites...")
            },
            leadingIcon = {
                Text("⌕", fontSize = 25.sp, color = FavMuted)
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = FavGreen,
                unfocusedBorderColor = FavTint,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = FavGreen
            )
        )

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center), color = FavGreen
                )
                shown.isEmpty() -> Text(
                    if (places.isEmpty()) {
                        "No favorite places yet"
                    } else {
                        "No matching places found"
                    },
                    modifier = Modifier.align(Alignment.Center),
                    fontFamily = FavFont, fontSize = 15.sp, color = FavMuted
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(24.dp, 12.dp, 24.dp, 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(shown, key = { it.id }) { place ->
                        SwipeToDelete(
                            onDelete = { onRemove(place) }
                        ) {
                            FavoriteCard(
                                place = place,
                                onOpen = { onOpenPlace(place) },
                                onRemove = { onRemove(place) }
                            )
                        }
                    }
                    }
                }
            }
        SpotWiseBottomBar(
            selectedTab = SpotWiseTab.FAVORITES,
            onTabSelected = { tab ->
                when (tab) {
                    SpotWiseTab.PROFILE -> {
                        context.startActivity(
                            Intent(context, ProfileActivity::class.java)
                        )
                    }

                    SpotWiseTab.HOME -> {
                        context.startActivity(
                            Intent(context, MainActivity::class.java)
                        )
                    }

                    SpotWiseTab.FAVORITES -> Unit
                }
            }
        )
        }


    }
@Composable
private fun SwipeToDelete(
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val offsetX = remember {
        Animatable(0f)
    }

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {
        val widthPx = with(density) {
            maxWidth.toPx()
        }

        val threshold = with(density) {
            110.dp.toPx()
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFFFE5E5)),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                "Delete",
                modifier = Modifier.padding(end = 24.dp),
                color = Color(0xFFE5484D),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset {
                    IntOffset(
                        offsetX.value.roundToInt(),
                        0
                    )
                }
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        scope.launch {
                            offsetX.snapTo(
                                (offsetX.value + delta)
                                    .coerceIn(-widthPx, 0f)
                            )
                        }
                    },
                    onDragStopped = {
                        scope.launch {
                            if (offsetX.value <= -threshold) {
                                offsetX.animateTo(
                                    -widthPx,
                                    animationSpec = tween(180)
                                )
                                onDelete()
                            } else {
                                offsetX.animateTo(
                                    0f,
                                    animationSpec = tween(180)
                                )
                            }
                        }
                    }
                )
        ) {
            content()
        }
    }
}

@Composable
private fun FavoriteCard(place: PlaceEntity, onOpen: () -> Unit, onRemove: () -> Unit) {
    val bitmap = remember(place.imagePath) {
        place.imagePath?.let {
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            BitmapFactory.decodeFile(it, opts)?.asImageBitmap()
        }
    }

    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpen),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(88.dp).clip(RoundedCornerShape(16.dp)).background(FavTint),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(bitmap, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Text("📍", fontSize = 30.sp)
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(place.name ?: "Unknown Place", fontFamily = FavFont,
                        fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = FavGreen)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(50.dp), color = FavPill) {
                            Text(place.category ?: "Place",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                fontFamily = FavFont, fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp, color = FavGreen)
                        }
                        Spacer(Modifier.width(8.dp))
                        // تقييم مؤقت زي صفحة التفاصيل، لحد ما يبقى في قاعدة البيانات
                        Text("★ 4.7", fontFamily = FavFont, fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp, color = FavGreen)
                    }
                    Text(place.address ?: "El Mansoura", fontFamily = FavFont,
                        fontSize = 12.sp, color = FavMuted, maxLines = 1)
                }
                Text("›", fontSize = 24.sp, color = FavMuted)
            }

            Spacer(Modifier.width(6.dp))
            Surface(
                onClick = onRemove,
                shape = CircleShape,
                color = FavBg,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("♥", fontSize = 22.sp, color = Color(0xFFE5484D))
                }
            }
        }
    }
}

@Composable
private fun NavItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(width = 24.dp, height = 4.dp).clip(CircleShape)
                .background(if (selected) FavGreen else Color.Transparent)
        )
        Spacer(Modifier.height(6.dp))
        Text(label, fontFamily = FavFont, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
            color = if (selected) FavGreen else Color(0xFF6B8378))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FavoritesPreview() {
    SpotwiseTheme {
        FavoritesScreen(
            places = emptyList(),
            isLoading = false,
            onBack = {},
            onOpenPlace = {},
            onRemove = {}
        )
    }
}